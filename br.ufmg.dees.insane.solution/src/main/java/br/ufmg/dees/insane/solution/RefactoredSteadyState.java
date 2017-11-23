package br.ufmg.dees.insane.solution;

import java.io.Serializable;
import java.util.Observable;
import java.util.Observer;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.Beam;
import br.ufmg.dees.insane.analysismodel.BfsKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.CkzKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.CowperKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysismodel.GFemReissnerMindlinPlate;
import br.ufmg.dees.insane.analysismodel.Grid;
import br.ufmg.dees.insane.analysismodel.Heterosis;
import br.ufmg.dees.insane.analysismodel.Line1D;
import br.ufmg.dees.insane.analysismodel.Line2D;
import br.ufmg.dees.insane.analysismodel.Line3D;
import br.ufmg.dees.insane.analysismodel.MzcKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.PlaneFrame;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneTruss;
import br.ufmg.dees.insane.analysismodel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysismodel.PolarPlaneStress;
import br.ufmg.dees.insane.analysismodel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.analysismodel.SpaceFrame;
import br.ufmg.dees.insane.analysismodel.SpaceTruss;
import br.ufmg.dees.insane.analysismodel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.MfreeAssembler;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.hpcloudmodel.model.HpCloudModel;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.io.IConsole;
import br.ufmg.dees.insane.util.linearalgebra.FlameMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.SkylineMatrix;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;

public class RefactoredSteadyState extends Solution implements Observer, Serializable {

  private static final long serialVersionUID = 1L;

  private final LinearEquationSystems sel = new LinearEquationSystems();
  private Assembler assembler;
  private LoadCombination loadCombination;
  private ValueCombination restraintCombination;

  @Override
  public Assembler getAssembler() {
    return this.assembler;
  }

  @Override
  public void setAssembler(Assembler asb) {
    this.assembler = asb;
    asb.init();
  }

  /**
   * Returns keys.
   * @return keys
   */
  public String[] getKeys() {
    String[] keys = new String[1];
    keys[0] = "Not Supported";
    return keys;
  }

  @Override
  public void update(Observable o, Object arg) {
    this.hasChanged();
    this.setChanged();
    this.notifyObservers(this);
  }

  @Override
  public void execute() throws Exception {
    if (assembler.getSizeOfXu() != 0) {    
      setLoadingOnAssembler(assembler, loadCombination, restraintCombination);      
      fillIndependentVector(sel, assembler, this.getCupXp());
      applyConstraintImpositionMethod(assembler, sel);
      IMatrix cuu = mountMatrixA(assembler, sel);
      chooseSolverAndCalculateX(cuu, sel);
      IVector xuEn = calculateXuEn(sel, cuu);
      calculateDualValues(assembler, sel, cuu, this.getCppXp());
      calculateStrainEnergy(xuEn, assembler);    
    } else {
      fillOutput(assembler, this.getCppXp(), loadCombination, sel);
    }
  }

  private void setLoadingOnAssembler(
      Assembler assembler,
      LoadCombination loadCombination,
      ValueCombination restraintCombination) {
    assembler.addLoading(loadCombination);
    if ((assembler instanceof GFemAssembler) && (restraintCombination != null)) {
      ((GFemAssembler) assembler).addRestraints(restraintCombination);
    }
  }

  private void fillIndependentVector(
      LinearEquationSystems sel,
      Assembler assembler,
      IVector cupXp) {
    sel.setBVector(new IVector(assembler.getSizeOfXu()));
    IVector v = assembler.getNp();
    sel.addToBVector(v);
    sel.addToBVector(assembler.getEp());
    sel.addToBVector(cupXp);
  }

  private void applyConstraintImpositionMethod(
      Assembler assembler,
      LinearEquationSystems sel) throws Exception {
    if (assembler.getModel() instanceof MfreeModel || assembler.getModel() instanceof HpCloudModel) {
      if (!assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase("")) {
        IVector f = null;
        if (assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
          f = ((MfreeAssembler) assembler).getQlm();
        } else if (assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.PENALTY_METHOD)) {
          f = ((MfreeAssembler) assembler).getRpm();
        } else if (assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.NITSCHE_METHOD)) {
          f = ((MfreeAssembler) assembler).getRNm();
          f.add(((MfreeAssembler) assembler).getRNmComplementary());
        }
        sel.addToBVector(f);
      }
    }
  }

  private IMatrix mountMatrixA(
      Assembler assembler,
      LinearEquationSystems sel) throws Exception {
    long startTime = System.currentTimeMillis();
    IMatrix cuu = assembler.getCuu();
    long endTime = System.currentTimeMillis();
    System.out.printf("\nAssembling CUU(%6d x %6d) took %d ms\n", cuu.getNumRow(), cuu.getNumRow(), (endTime - startTime));
    sel.setAMatrix(cuu);
    return cuu;
  }

  private void chooseSolverAndCalculateX(
      IMatrix cuu,
      LinearEquationSystems sel) {
    // Choice of the solver:
    String solverName = new String();
    if (this.getSolverType() == 1) { // Babuska Method with Pre-Conditioned Conjugate Gradients
      sel.babuskaSolverWithPccgDiag(cuu, sel.getBVector());
      solverName = "babuskaSolverWithPCCGDiag";
    } else if (this.getSolverType() == 2) { // Babuska Method with Crout
      sel.babuskaSolverWithCrout(cuu, sel.getBVector());
      solverName = "babuskaSolverWithCrout";

    } else if (this.getSolverType() == 3) { // Babuska Method with Cholesky
      sel.babuskaSolverWithCholesky(cuu, sel.getBVector());
      solverName = "babuskaSolverWithCholesky";

    } else if (this.getSolverType() == 4) { // Babuska Method with with Pre-Conditioned Conjugate Gradients and Cholesky
      sel.babuskaSolverWithPccgCholInc(cuu, sel.getBVector());
      solverName = "babuskaSolverWithPCCGCholInc";

    } else if (this.getSolverType() == 5) { // Cholesky Method
      sel.choleskySolver(cuu, sel.getBVector());
      solverName = "Cholesky";

    } else if (this.getSolverType() == 6) { // Crout Method
      sel.croutSolver(cuu, sel.getBVector());
      solverName = "Crout";

    } else if (this.getSolverType() == 7) { // Pre-Conditioned Conjugate Gradients Method
      sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());
      solverName = "preconditionedConjugateGradientsSolver";

    } else if (this.getSolverType() == 9) { // LDL^T Skyline
      sel.setXVector(((SkylineMatrix) cuu).ldltSolver(sel.getBVector(), 3));
      solverName = "LDL^T Skyline";

    } else if (this.getSolverType() == 100) { // Flame
      double[] w = new double[sel.getBVector().getSize()];
      w = ((FlameMatrix) cuu).flameSolve(sel.getBVector().getVector(), w, sel.getBVector().getSize(), 1);
      sel.setXVector(new IVector(w));
      solverName = "Flame";

    } else if (this.getSolverType() == 200) { // SuiteSparse
      double[] w = new double[sel.getBVector().getSize()];
      w = ((SparseMatrix) cuu).sparseSolver2(sel.getBVector().getVector(), w);
      sel.setXVector(new IVector(w));
      solverName = "SuiteSparse/umfpack";

    } else if (this.getSolverType() == 201) { // SuiteSparse + Babuska
      double[] w = new double[sel.getBVector().getSize()];
      w = ((SparseMatrix) cuu).babuskaSparseSolver(sel.getBVector().getVector(), w);
      sel.setXVector(new IVector(w));
      solverName = "SuiteSparse/umfpack (Babuska)";

    } else {
      sel.croutSolver(cuu, sel.getBVector());
      solverName = "Default (Crout)";
    }
    System.out.printf("\nSolver type: ", solverName);

  }

  private IVector calculateXuEn(
      LinearEquationSystems sel,
      IMatrix cuu) {
    sel.setAMatrix(cuu);    
    IVector xuEn = sel.getXVector();
    return xuEn;
  }

  private void calculateDualValues(
      Assembler assembler,
      LinearEquationSystems sel,
      IMatrix cuu,
      IVector cppXp)  throws Exception {

    sel.setAMatrix(cuu);

    IVector xuEn = sel.getXVector();
    assembler.setXu(sel.getXVector());

    sel.setAMatrix(assembler.getCpu());
    sel.setXVector(assembler.getXu());
    sel.solverB();
    sel.subFromBVector(assembler.getEu());
    sel.addToBVector(cppXp);
    // Subtracting possibles dual variables previously set.
    sel.subFromBVector(assembler.getNu());

    assembler.setNu(sel.getBVector());
    assembler.setXp();
    assembler.update();
  }

  private void calculateStrainEnergy(
      IVector xuEn,      
      Assembler assembler) {
    if (assembler.getModel() instanceof GFemModel || assembler.getModel() instanceof MfreeModel) {
      IVector desl = null;
      IVector desl1 = null;
      if (assembler.getModel() instanceof HpCloudModel) {
        desl = xuEn;
        IConsole.println("Displacement parameter = [" + xuEn + "]");
        desl1 = assembler.getX();
        IConsole.println("Displacement = [" + desl1 + "]");
      } else {
        desl = assembler.getX();
      }
      IVector forc = assembler.getE();
      IConsole.println("Force = [" + forc + "]");

      forc.add(assembler.getN());
      double strainEnergy = (desl.dot(forc)) / 2;
      int ngl = forc.getSize();
      System.out.println("Strain Energy = " + strainEnergy);
      System.out.println("Degrees of freedom = " + ngl);
    }
  }

  private void fillOutput(
      Assembler assembler,
      IVector cppXp,
      LoadCombination loadCombination,
      LinearEquationSystems sel) throws Exception {
    assembler.addLoading(loadCombination);
    sel.setBVector(new IVector(assembler.getSizeOfXp()));
    sel.subFromBVector(assembler.getEu());
    sel.addToBVector(cppXp);
    // Subtracting possibles dual variables previously set.
    sel.subFromBVector(assembler.getNu());
    assembler.setNu(sel.getBVector());
    assembler.setXp();
    assembler.update();
  }

  public void addObserver(Observer arg0) {
  }

  @Override
  public LoadCombination getLoadCombination() {
    return loadCombination;
  }

  @Override
  public ValueCombination getRestraintCombination() {
    return restraintCombination;
  }

  @Override
  public void setLoadCombination(LoadCombination lc) {
    this.getAssembler().getModel().setCurrentLoadCombination(lc.getLabel());
    this.loadCombination = lc;
  }

  @Override
  public void setRestraintCombination(ValueCombination lc) {
    ((GFemModel) this.getAssembler().getModel()).setCurrentRestraintCombination(lc.getLabel());
    this.restraintCombination = lc;
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof Axisymmetric || am instanceof Beam || am instanceof BfsKirchhoffPlate || am instanceof CkzKirchhoffPlate || am instanceof CowperKirchhoffPlate || am instanceof EulerSpaceFrame
        || am instanceof Grid || am instanceof Heterosis || am instanceof Line1D || am instanceof Line2D || am instanceof Line3D || am instanceof MzcKirchhoffPlate || am instanceof PlaneFrame
        || am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof PlaneTruss || am instanceof PolarPlaneStrain || am instanceof PolarPlaneStress || am instanceof ReissnerMindlinPlate
        || am instanceof Solid || am instanceof SpaceFrame || am instanceof SpaceTruss || am instanceof TimoshenkoSpaceFrame) {
      return true;
    }
    return false;
  }

  /**
   * @param b global coordinate
   * @param e1 is the element that b lies on it
   * @return Ivector.
   */
  public IVector giveMeDisplacement(double[] b, GFemElement e1) {
    double[] g = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
    double[] nodalDisplacementOnDouble = e1.getStateVariables();
    IVector despilacement = null;
    IMatrix shapeFunction = ((EnrichedShape) e1.getShape()).getShapeFunction(g, e1);
    IMatrix cN = e1.getLocalCartesianNodalCoordsMatrix();
    IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
    IMatrix shapeFunc = e1.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, cN);
    int problemDimension = cN.getNumCol();
    //
    if (problemDimension == 2) {
      if (e1.getAnalysisModel() instanceof GFemReissnerMindlinPlate) {
        IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
        despilacement = shapeFunc.mul(nodalDisplacementOnDoubleVec);
        //
      } else {
        IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
        for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
          nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
          nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
        }
        IMatrix shapeF = ((EnrichedShape) e1.getShape()).getShapeFunction(g, e1);
        despilacement = shapeF.mulDiagonal(nodalDisplacement);
      }
    } else if (problemDimension == 3) {
      IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
      despilacement = shapeFunc.mul(nodalDisplacementOnDoubleVec);
    }
    return despilacement;
  }

  /**
   * Returns the sel.
   * @return the sel
   */
  public LinearEquationSystems getSel() {
    return sel;
  }
  
  /**
   * Returns the Cup*Xp of this Assembler FemModel.
   * 
   * <p>The data is stored in the same order of equations.<br>
   * Ex.: CupXp[0] is related to equation -1.
   * @return The Cup*Xp of this Assembler FemModel.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned by web Service -
   *           substitution of system.exit)
   */
  private IVector getCupXp() throws Exception {
    IMatrix cup = assembler.getCup();
    IVector fed = new IVector(cup.getNumRow());
    fed.mul(cup, assembler.getXp());
    fed.negate();
    return (fed);
  }
  
  /**
   * Returns the Cpp*Xp of this Assembler FemModel.
   * 
   * <p>The data is stored in the same order of equations.<br>
   * Ex.: CppXp[0] is related to equation -1.
   * @return The Cpp*Xp of this Assembler FemModel.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned by web Service -
   *           substitution of system.exit)
   */
  private IVector getCppXp() throws Exception {
    IMatrix cpp = assembler.getCpp();
    IVector fed = new IVector(cpp.getNumRow());
    fed.mul(cpp, assembler.getXp());
    return (fed);
  }

}
