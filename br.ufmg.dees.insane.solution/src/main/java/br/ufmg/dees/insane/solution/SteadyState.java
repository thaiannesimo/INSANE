/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.solution;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Observable;
import java.util.Observer;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.Beam;
import br.ufmg.dees.insane.analysismodel.BfsKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.CkzKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.CowperKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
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
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.StressIntensityFactors;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.StressMethod;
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

/**
 * A class representing a Linear Solver.
 * 
 * @author Jamile Fuina, Roque Pitangueira, Flavio Fonseca, Felipe Felix,
 *         Alexandre Lopes
 * @since July 2005, last modified August 2010
 */
public class SteadyState extends Solution implements Observer, Serializable {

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
      sel.setBVector(new IVector(assembler.getSizeOfXu()));
      assembler.addLoading(loadCombination);
      if ((assembler instanceof GFemAssembler) && (this.restraintCombination != null)) {
        ((GFemAssembler) assembler).addRestraints(restraintCombination);
      }
      IVector v = assembler.getNp();
      sel.addToBVector(v);
      sel.addToBVector(assembler.getEp());
      sel.addToBVector(this.getCupXp());

      if (this.assembler.getModel() instanceof MfreeModel || this.assembler.getModel() instanceof HpCloudModel) {
        if (!this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase("")) {
          IVector f = null;
          if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
            f = ((MfreeAssembler) this.assembler).getQlm();
          } else if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.PENALTY_METHOD)) {
            f = ((MfreeAssembler) this.assembler).getRpm();
          } else if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.NITSCHE_METHOD)) {
            f = ((MfreeAssembler) this.assembler).getRNm();
            f.add(((MfreeAssembler) this.assembler).getRNmComplementary());
          }
          sel.addToBVector(f);
        }
      }

      long startTime = System.currentTimeMillis();
      IMatrix cuu = assembler.getCuu();
      long endTime = System.currentTimeMillis();
      System.out.printf("\nAssembling CUU(%6d x %6d) took %d ms\n", cuu.getNumRow(), cuu.getNumRow(),
          (endTime - startTime));
      sel.setAMatrix(cuu);

      // Choice of the solver:
      startTime = System.currentTimeMillis();
      String solverName = new String();
      if (this.getSolverType() == 1) { // Babuska Method with Pre-Conditioned
                                       // Conjugate Gradients
        sel.babuskaSolverWithPCCGDiag(cuu, sel.getBVector());
        solverName = "babuskaSolverWithPCCGDiag";
      } else if (this.getSolverType() == 2) { // Babuska Method with Crout
        sel.babuskaSolverWithCrout(cuu, sel.getBVector());
        solverName = "babuskaSolverWithCrout";

      } else if (this.getSolverType() == 3) { // Babuska Method with Cholesky
        sel.babuskaSolverWithCholesky(cuu, sel.getBVector());
        solverName = "babuskaSolverWithCholesky";

      } else if (this.getSolverType() == 4) { // Babuska Method with with
                                              // Pre-Conditioned Conjugate
                                              // Gradients and Cholesky
        sel.babuskaSolverWithPCCGCholInc(cuu, sel.getBVector());
        solverName = "babuskaSolverWithPCCGCholInc";

      } else if (this.getSolverType() == 5) { // Cholesky Method
        sel.choleskySolver(cuu, sel.getBVector());
        solverName = "Cholesky";

      } else if (this.getSolverType() == 6) { // Crout Method
        sel.croutSolver(cuu, sel.getBVector());
        solverName = "Crout";

      } else if (this.getSolverType() == 7) { // Pre-Conditioned Conjugate
                                              // Gradients Method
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

      endTime = System.currentTimeMillis();
      System.out.println("Solver type: " + solverName + " took " + (endTime - startTime) + "ms");
      
//       Calculating the Condition Number
//      System.out.println("Condition number is:\n" + sel.getAMatrix().cond2norm());
      
//       if (!(cuu instanceof SparseMatrix) && !(cuu instanceof SkylineMatrix))
//       {
//       IConsole.println("\nCondition number is: " + cuu.normInf() *
//       cuu.inverse().normInf());
//       }
//       if (cuu instanceof SparseMatrix) {
//       IConsole.println("Umfpack condition number estimate is: " +
//       ((SparseMatrix) cuu).getConditionNumber());
//       }
      
      IVector xuEn = sel.getXVector();
      assembler.setXu(sel.getXVector());

      // TEMPORARY. It will be discarded after October 2016. // rps
      if (assembler instanceof MfreeAssembler) {
        ((MfreeAssembler) assembler).setXuMd();
        ((MfreeAssembler) assembler).setXuMb();
        // ((MfreeAssembler) assembler).setXu1(sel.getXVector()); // put into
        // the velocity field the mls parameters
      }
      // TEMPORARY. It will be discarded after October 2016. // rps

      // System.out.println("Displacement is:\n" + sel.getXVector());

      sel.setAMatrix(assembler.getCpu());
      sel.setXVector(assembler.getXu());
      sel.solverB();
      sel.subFromBVector(assembler.getEu());
      sel.addToBVector(this.getCppXp());
      // Subtracting possibles dual variables previously set.
      sel.subFromBVector(assembler.getNu());

      assembler.setNu(sel.getBVector());
      assembler.setXp();
      assembler.update();

      // IVector desl = assembler.getX();
      // IVector forc = assembler.getE();
      // double strainEnergy = (desl.dot(forc)) / 2;
      // System.out.println("Strain Energy = " + strainEnergy);
      
      if (this.assembler.getModel() instanceof GFemModel || this.assembler.getModel() instanceof MfreeModel) {
        IVector desl = null;
        IVector desl1 = null;
        if (this.assembler.getModel() instanceof HpCloudModel) {
          desl = xuEn;
          IConsole.println("Displacement parameter = [" + xuEn + "]");
          // System.out.println("Displacement parameter = [" + xuEn + "]");
          desl1 = assembler.getX();
          IConsole.println("Displacement = [" + desl1 + "]");
          // System.out.println("Displacement = [" + desl1 + "]");
        } else {
          desl = assembler.getX();
          // IConsole.println("Displacement = [" + desl + "]");
          // System.out.println("Displacement = [" + desl + "]");
        }
        IVector forc = assembler.getE();
        IConsole.println("Force = [" + forc + "]");
        // System.out.println("Force = [" + forc + "]");

        forc.add(assembler.getN());
        double strainEnergy = (desl.dot(forc)) / 2;
        int nGL = forc.getSize();
        System.out.println("Strain Energy = " + strainEnergy);
        System.out.println("Degrees of freedom = " + nGL);
        // System.out.println(" Strain Energy = " + strainEnergy);
        // System.out.println("Degrees of freedom = " + nGL);
        
        // SIF by JIntegral
//        double thetaCrack = 3.141592653589793; //0.0;
//        IPoint3d crackTipPoint = new IPoint3d();
//        crackTipPoint.setX(3.5);
//        crackTipPoint.setY(8.0);
//        crackTipPoint.setZ(0.0);
//        double integRadius = 4.0;
//        int [] fracModes = {1};
//        StressIntensityFactors sif = new StressIntensityFactors(crackTipPoint, thetaCrack, integRadius, fracModes, this.assembler.getModel());
//        System.out.println("mode I SIF = " + sif.getInteractionIntegral().get(0));
//        System.out.println("mode II SIF = " + sif.getInteractionIntegral().get(1));
////        System.out.println("mode III SIF = " + interacIntegral.getInteractionIntegralPlate().get(2));
//        
//        //SIF by Stress Method
//        StressMethod stressMet = new StressMethod();
//        ArrayList<Element> crackEl = new ArrayList<Element>();
//        crackEl.add(this.assembler.getModel().getElement("E27"));
//        crackEl.add(this.assembler.getModel().getElement("E33"));
//        double radiusMult = 0.20;
//        double deltaTheta = 0.5235987755982988730;
//        stressMet = new StressMethod(crackTipPoint, thetaCrack, crackEl, this.assembler.getModel(), radiusMult, deltaTheta);
//        System.out.println("Mode I SIF = " + stressMet.getK1());
//        System.out.println("Mode II SIF = " + stressMet.getK2());
//        
        System.out.println("\n\nGlobal stresses\n================");
        GFemElement eGlobal = ((GFemElement) assembler.getModel().getElement("E1"));
        double[] b = {0, 0.3, 0};
        double[] a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
        IVector abc = eGlobal.getPointDualInternalVariables(a);
        System.out.println("Stress, y = " + b[1] + " is:---> " + abc);
        
        eGlobal = ((GFemElement) assembler.getModel().getElement("E2"));
        b[1] = 0.9;
        a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
        abc = eGlobal.getPointDualInternalVariables(a);
        System.out.println("Stress, y = " + b[1] + " is:---> " + abc);
        
        eGlobal = ((GFemElement) assembler.getModel().getElement("E3"));
        b[1] = 1.5;
        a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
        abc = eGlobal.getPointDualInternalVariables(a);
        System.out.println("Stress, y = " + b[1] + " is:---> " + abc);
        
        eGlobal = ((GFemElement) assembler.getModel().getElement("E4"));
        b[1] = 2.1;
        a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
        abc = eGlobal.getPointDualInternalVariables(a);
        System.out.println("Stress, y = " + b[1] + " is:---> " + abc);
        
        eGlobal = ((GFemElement) assembler.getModel().getElement("E5"));
        b[1] = 2.30;
        a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
        abc = eGlobal.getPointDualInternalVariables(a);
        System.out.println("Stress, y = " + b[1] + " is:---> " + abc);
        b[1] = 2.45;
        a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
        abc = eGlobal.getPointDualInternalVariables(a);
        System.out.println("Stress, y = " + b[1] + " is:---> " + abc);
        b[1] = 2.60;
        a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
        abc = eGlobal.getPointDualInternalVariables(a);
        System.out.println("Stress, y = " + b[1] + " is:---> " + abc);
        b[1] = 2.75;
        a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
        abc = eGlobal.getPointDualInternalVariables(a);
        System.out.println("Stress, y = " + b[1] + " is:---> " + abc);
        b[1] = 2.90;
        a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
        abc = eGlobal.getPointDualInternalVariables(a);
        System.out.println("Stress, y = " + b[1] + " is:---> " + abc);
        b[1] = 2.95;
        a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
        abc = eGlobal.getPointDualInternalVariables(a);
        System.out.println("Stress, y = " + b[1] + " is:---> " + abc);
        
        
        //To be erased:
        
        double strainEnergy2 = 0.0;
        IMatrix originalDerivedShapeFunction = new IMatrix();
        for (int i = 0; i < this.getAssembler().getModel().getElementsList().size(); i++){
          Element aux = this.getAssembler().getModel().getElementsList().get(i);
          ListIterator<Degeneration> gns = aux.getDegenerations().listIterator();
          GFemAnalysisModel analysisModel = (GFemAnalysisModel) aux.getAnalysisModel();
          IMatrix cartesianNodalCoordsMatrix = aux.getLocalCartesianNodalCoordsMatrix();
          EnrichedShape shape = (EnrichedShape) aux.getShape();
          while (gns.hasNext()) {
            Degeneration degeneration = gns.next();
            double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
            originalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords,
                cartesianNodalCoordsMatrix);
            double integrationFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix,
                degeneration.getGeometricProperties());
            double weight = degeneration.getRepresentation().getWeight();
            double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
            double coeff = aux.getElmCoefficient();
            IVector stresses = aux.getPointDualInternalVariables(naturalCoords);
            IVector strains = aux.getPointInternalVariables(naturalCoords);
            double u = stresses.getElement(0)*strains.getElement(0)+stresses.getElement(1)*strains.getElement(1)+stresses.getElement(2)*strains.getElement(2);
            u = u * 0.5 * jac * weight * coeff * integrationFactor;
            strainEnergy2 += u;
          }
        }
        System.out.println("Strain Energy new = " + strainEnergy2);

        
      }

    } else {
      // Iterator<LoadCombination> it =
      // this.assembler.getModel().getLoadCombinationsList().iterator();
      // while (it.hasNext()) {
      // assembler.initLoading();
      // System.out.println("Solving for Load Combination " +
      // loadCombination.getLabel());

      assembler.addLoading(loadCombination);

      sel.setBVector(new IVector(assembler.getSizeOfXp()));

      // sel.setAMatrix(assembler.getCpu());
      // sel.setXVector(assembler.getXu());
      // sel.solverB();
      sel.subFromBVector(assembler.getEu());
      sel.addToBVector(this.getCppXp());
      // Subtracting possibles dual variables previously set.
      sel.subFromBVector(assembler.getNu());

      assembler.setNu(sel.getBVector());
      assembler.setXp();
      assembler.update();
      // }
    }
  }

  /**
   * Returns the Cup*Xp of this Assembler FemModel.
   * <p>
   * The data is stored in the same order of equations.<br>
   * Ex.: CupXp[0] is related to equation -1.
   * 
   * @return The Cup*Xp of this Assembler FemModel.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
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
   * <p>
   * The data is stored in the same order of equations.<br>
   * Ex.: CppXp[0] is related to equation -1.
   * 
   * @return The Cpp*Xp of this Assembler FemModel.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  private IVector getCppXp() throws Exception {
    IMatrix cpp = assembler.getCpp();
    IVector fed = new IVector(cpp.getNumRow());
    fed.mul(cpp, assembler.getXp());
    return (fed);
  }

  @Override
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

  /**
   * @return the sel
   */
  public LinearEquationSystems getSel() {
    return sel;
  }

  // b is global coordinate and e1 is the element that b lies on it.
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

}