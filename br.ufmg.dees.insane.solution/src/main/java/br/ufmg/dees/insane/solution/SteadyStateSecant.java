package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.Beam;
import br.ufmg.dees.insane.analysismodel.BfsKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.CkzKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.CowperKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.EulerSpaceFrame;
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
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.hpcloudmodel.model.HpCloudModel;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuper;
import br.ufmg.dees.insane.util.io.IConsole;
import br.ufmg.dees.insane.util.linearalgebra.FlameMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.SkylineMatrix;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;

public class SteadyStateSecant extends Solution {

  private final LinearEquationSystems sel = new LinearEquationSystems();
  private Assembler assembler;
  private LoadCombination loadCombination;
  private ValueCombination restraintCombination;

  @Override
  public void execute() throws Exception {
    if (assembler.getSizeOfXu() != 0) {
      sel.setBVector(new IVector(assembler.getSizeOfXu()));
      assembler.addLoading(loadCombination);
      if ((assembler instanceof GFemAssembler) && (this.restraintCombination != null)) {
        ((GFemAssembler) assembler).addRestraints(restraintCombination);
      }
      IVector v = assembler.getNp();
      sel.addToBVector(v);
      sel.addToBVector(assembler.getEp());
      sel.addToBVector(this.getCupXp());

      IMatrix cuu = assembler.getTotalCuu();
      sel.setAMatrix(cuu);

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

      } else if (this.getSolverType() == 4) { // Babuska Method with with Pre-Conditioned Conjugate
                                              // Gradients and Cholesky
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
      sel.setAMatrix(cuu);

      IVector xuEn = sel.getXVector();
      assembler.setXu(sel.getXVector());
      
      System.out.println("Displacements local: = " + xuEn);
//      System.out.println("No 7: = " + xuEn.getElement(12) + xuEn.getElement(13));
//      System.out.println("No 20: = " + xuEn.getElement(38) + xuEn.getElement(39));
//      System.out.println("No 6: = " + xuEn.getElement(10) + xuEn.getElement(11));
//      System.out.println("No 17: = " + xuEn.getElement(32) + xuEn.getElement(33));
//      System.out.println("No 3: = " + xuEn.getElement(4) + xuEn.getElement(5));
//      System.out.println("No 16: = " + xuEn.getElement(30) + xuEn.getElement(31));
      
//      System.out.println("No 1: = " + xuEn.getElement(0) + xuEn.getElement(1));
//      System.out.println("No 5: = " + xuEn.getElement(8) + xuEn.getElement(9));
//      System.out.println("No 7: = " + xuEn.getElement(12) + xuEn.getElement(13));
//      System.out.println("No 11: = " + xuEn.getElement(20) + xuEn.getElement(21));
//      System.out.println("No 13: = " + xuEn.getElement(24) + xuEn.getElement(25));
//      System.out.println("No 14: = " + xuEn.getElement(26) + xuEn.getElement(27));
      
      // Painel 48 elm polinomial 
//    System.out.println("No 12: = " + xuEn.getElement(66) + xuEn.getElement(67));
//    System.out.println("No 13: = " + xuEn.getElement(72) + xuEn.getElement(73));

//      sel.setAMatrix(assembler.getTotalCpu());
//      sel.setXVector(assembler.getXu());
//      sel.solverB();
//      sel.subFromBVector(assembler.getEu());
//      sel.addToBVector(this.getCppXp());
//      // Subtracting possibles dual variables previously set.
//      sel.subFromBVector(assembler.getNu());
//
//      assembler.setNu(sel.getBVector());
//      assembler.setXp();
//      assembler.update();
//
//      if (this.assembler.getModel() instanceof GFemModel || this.assembler.getModel() instanceof MfreeModel) {
//        IVector desl = null;
//        IVector desl1 = null;
//        if (this.assembler.getModel() instanceof HpCloudModel) {
//          desl = xuEn;
//          IConsole.println("Displacement parameter = [" + xuEn + "]");
//          desl1 = assembler.getX();
//          IConsole.println("Displacement = [" + desl1 + "]");
//        } else {
//          desl = assembler.getX();
//        }
//        IVector forc = assembler.getE();
//        IConsole.println("Force = [" + forc + "]");
//
//        forc.add(assembler.getN());
//        double strainEnergy = (desl.dot(forc)) / 2;
//        int ngl = forc.getSize();
//        System.out.println("Strain Energy = " + strainEnergy);
//        System.out.println("Degrees of freedom = " + ngl);
//      }

    } else {

      assembler.addLoading(loadCombination);

      sel.setBVector(new IVector(assembler.getSizeOfXp()));

      sel.subFromBVector(assembler.getEu());
      sel.addToBVector(this.getCppXp());
      // Subtracting possibles dual variables previously set.
      sel.subFromBVector(assembler.getNu());

      assembler.setNu(sel.getBVector());
      assembler.setXp();
      assembler.update();
    }
  }

  /**
   * Returns the Cup*Xp of this Assembler FemModel.
   * 
   * <p>The data is stored in the same order of equations.<br> Ex.: CupXp[0] is related to equation
   * -1.
   * 
   * @return The Cup*Xp of this Assembler FemModel.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
   *         by web Service - substitution of system.exit)
   */
  private IVector getCupXp() throws Exception {
    IMatrix cup = assembler.getTotalCup();
    IVector fed = new IVector(cup.getNumRow());
    fed.mul(cup, assembler.getXp());
    fed.negate();
    return (fed);
  }

  /**
   * Returns the Cpp*Xp of this Assembler FemModel.
   * 
   * <p>The data is stored in the same order of equations.<br> Ex.: CppXp[0] is related to equation
   * -1.
   * 
   * @return The Cpp*Xp of this Assembler FemModel.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned
   *         by web Service - substitution of system.exit)
   */
  private IVector getCppXp() throws Exception {
    IMatrix cpp = assembler.getTotalCpp();
    IVector fed = new IVector(cpp.getNumRow());
    fed.mul(cpp, assembler.getXp());
    return (fed);
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof Axisymmetric || am instanceof Beam || am instanceof BfsKirchhoffPlate
        || am instanceof CkzKirchhoffPlate || am instanceof CowperKirchhoffPlate || am instanceof EulerSpaceFrame
        || am instanceof Grid || am instanceof Heterosis || am instanceof Line1D || am instanceof Line2D
        || am instanceof Line3D || am instanceof MzcKirchhoffPlate || am instanceof PlaneFrame
        || am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof PlaneTruss
        || am instanceof PolarPlaneStrain || am instanceof PolarPlaneStress || am instanceof ReissnerMindlinPlate
        || am instanceof Solid || am instanceof SpaceFrame || am instanceof SpaceTruss
        || am instanceof TimoshenkoSpaceFrame) {
      return true;
    }
    return false;
  }

  public Assembler getAssembler() {
    return assembler;
  }

  public void setAssembler(Assembler assembler) {
    this.assembler = assembler;
    //assembler.init();
  }

  public LoadCombination getLoadCombination() {
    return loadCombination;
  }

  public void setLoadCombination(LoadCombination lc) {
    this.getAssembler().getModel().setCurrentLoadCombination(lc.getLabel());
    this.loadCombination = lc;
  }

  public ValueCombination getRestraintCombination() {
    return restraintCombination;
  }

  public void setRestraintCombination(ValueCombination lc) {
    ((GFemModel) this.getAssembler().getModel()).setCurrentRestraintCombination(lc.getLabel());
    this.restraintCombination = lc;
  }

  public LinearEquationSystems getSel() {
    return sel;
  }

}
