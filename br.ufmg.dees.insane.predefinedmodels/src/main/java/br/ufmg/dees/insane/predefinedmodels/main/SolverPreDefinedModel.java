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

package br.ufmg.dees.insane.predefinedmodels.main;

import br.ufmg.dees.insane.analysismodel.BemHeatTransfer2D;
import br.ufmg.dees.insane.analysismodel.BemPlateReissnerMindlin;
import br.ufmg.dees.insane.assembler.BemAssembler;
import br.ufmg.dees.insane.assembler.BemAssemblerPotential;
import br.ufmg.dees.insane.assembler.BemExplicit;
import br.ufmg.dees.insane.assembler.BemImplicit;
import br.ufmg.dees.insane.assembler.NonLocalBemImplicit;
import br.ufmg.dees.insane.assembler.bemdiagonalevaluation.BemImplicitAdapterFlame;
import br.ufmg.dees.insane.assembler.bemdiagonalevaluation.BemImplicitAdapterMukherjee;
import br.ufmg.dees.insane.assembler.bemdiagonalevaluation.BemImplicitAdapterStandard;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.selectors.AnalysisSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.ConstitutiveModelSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.ShapeTypeSelector;

/**
 * Class Solver.
 */
public class SolverPreDefinedModel {

  // -------------------------------------------------------------------------------

  public static final String MAIN_FOLDER = "C:\\Insane\\files\\";
  //public static final String MAIN_FOLDER = "/home/ramon/Documents/peixoto/insane/";
  //public static final String MAIN_FOLDER = "/home/ramonpsilva/insane/";  // google cloud
  //public static final String MAIN_FOLDER = "H:\\Insane\\files\\";  

  // -------------------------------------------------------------------------------

  private static boolean solve = true;
  
  //private static ModelSelector problem = ModelSelector.BEM_CSDA_3D_BAR;
  //private static ModelSelector problem = ModelSelector.BEM_CSDA_3D_BAR2;
  //private static ModelSelector problem = ModelSelector.BEM_CSDA_3D_SIMPLE_BEAM_1;
  //private static ModelSelector problem = ModelSelector.BEM_CSDA_SIMPLE_BEAM_1;
  //private static ModelSelector problem = ModelSelector.BEM_CSDA_3D_PETERSSON_2;
  //private static ModelSelector problem = ModelSelector.BEM_CSDA_3D_KORMELING;
  //private static ModelSelector problem = ModelSelector.BEM_CSDA_3D_KORMELING2;
  //private static ModelSelector problem = ModelSelector.BEM_CSDA_3D_KORMELING3;
  //private static ModelSelector problem = ModelSelector.BEM_CSDA_3D_CORNER_CRACK_2;
  //private static ModelSelector problem = ModelSelector.BEM_CSDA_3D_ECHAVES2003;
  //private static ModelSelector problem = ModelSelector.BEM_CSDA_3D_AREIAS_BELYTSCHKO2005;
  //private static ModelSelector problem = ModelSelector.BEM_CSDA_3D_PETERSSON_2;
  private static ModelSelector problem = ModelSelector.BEM_CSDA_3D_PETERSSON_3;
  //private static ModelSelector problem = ModelSelector.BEM_CSDA_AREIAS_BELYTSCHKO2005;
  //private static ModelSelector problem = ModelSelector.BEM_CSDA_ECHAVES2003;
  //private static ModelSelector problem = ModelSelector.BEM_CSDA_PETERSSON1981;
  //private static ModelSelector problem = ModelSelector.BEM_CSDA_RECTANGULAR_STRIP_4;
  //private static ModelSelector problem = ModelSelector.BEM_3D_PERFORATED_STRIP_4;
  //private static ModelSelector problem = ModelSelector.BEM_CSDA_SIMPLE_BAR;
  //private static ModelSelector problem = ModelSelector.BEM_3D_PERFORATED_STRIP_8;
  //private static ModelSelector problem = ModelSelector.BEM_3D_PRESSURIZED_CYLINDER_4;
  //private static ModelSelector problem = ModelSelector.BEM_3D_THREE_POINT_BENDING;
  //private static ModelSelector problem = ModelSelector.BEM_CSDA_3D_SKEW_CRACK_BEND;
     
  private static MethodSelector method = MethodSelector.AUTO;
  private static AssemblerSelector assembler = AssemblerSelector.IMPLICIT_FLAME;    // IMPLICIT_FLAME

  private static int threadsToAssembly = 8;  //@ default = 8;  

  private static String material = MaterialSelector.M_OLIVER_WITH_STRONG_DISCONT;    // M_OLIVER_WITH_STRONG_DISCONT
  private static String constitutiveModel = ConstitutiveModelSelector.AUTO;
  
  private static ConstModelType cmt = ConstModelType.LOCAL;
  private static DistributionFunction df = DistributionFunction.GAUSSIAN;
  private static double nonLocalDimL = 30.;
  private static double nonLocalConst = 0.5;
  
  private static String analysis = AnalysisSelector.AUTO;

  private static String solverType = AnalysisSelector.FLAME;

  private static String iterativeStrategy = IterativeStrategySelector.DISPLACEMENT_CONTROL; // UPDATE_ORTHOGONAL_ARC_LENGTH_CONTROL; //GENERALIZED_DISPLACEMENT_CONTROL; //ARC_LENGTH_CYLINDRICAL; // DISPLACEMENT_CONTROL

  private static int maxNumberOfIterations = 30000; //30000;
  private static double convergenceTolerance = 1E-3; // convergenceType = 1 -> 1e-4; convergenceType = 2 -> 1e-6
  private static int convergenceType = 1; // 1 = force; 2 = displacement; 3 = both

  private static boolean toleranceControl = false;
  private static int numberOfIterationsToChangeTolerance = 30;
  private static double toleranceIncrementFactor = 1.05;
  private static double toleranceLimit = 5E-3;

  private static boolean jumpStartLoad = false;

  private static FirstBieSelector firstBie = FirstBieSelector.SBIE;
  private static FirstBieFormulation firstBieBoundaryFormulation = FirstBieFormulation.ICPV;  // ICPV
  private static FirstBieFormulation firstBieDomainFormulation = FirstBieFormulation.C;  // C

  private static SecondBieSelector secondBie = SecondBieSelector.IVBIE;
  private static SecondBieFormulation secondBieBoundaryFormulation = SecondBieFormulation.NONE;  // NONE
  private static SecondBieFormulation secondBieDomainFormulation = SecondBieFormulation.C;   // C

  private static String nonLinearInitialField = Degeneration.IVAR;

  private static Integer discretizationFactorInitial = 1;  //  0 linear;  1 quadrat
  private static Integer discretizationFactorFinal = 1;    //  0 linear;  1 quadrat
  private static Integer discretizationFactorStep = 1;

  private static Integer numberOfStepsInitial = 100;   //100
  private static Integer numberOfStepsFinal = 100;     //100
  private static Integer numberOfStepsStep = 10;      //40

  private static Integer sizeFactorInitial = 1;
  private static Integer sizeFactorFinal = 1;
  private static Integer sizeFactorStep = 1;

  // OBS: Internal 2D elements generation code in need of revision
  // since the disassociation of 1D and 2D approximation order.
  // For it to work properly, in some cases it is needed to set the
  // same approximation.

  private static String shapeType1D = ShapeTypeSelector.QUADRATIC;  // LINEAR, QUADRATIC
  private static String shapeType2D = ShapeTypeSelector.QUADRATIC;  // 2d: CONSTANT, CONSTANT_Q, CELL_WITH_EMBEDDED_DISCONT,CELL_WITH_EMBEDDED_DISCONT_Q
  private static String shapeType3D = ShapeTypeSelector.CELL_WITH_EMBEDDED_DISCONT_Q;  //  2d: NONE; 3d: CONSTANT, CONSTANT_Q, CELL_WITH_EMBEDDED_DISCONT,CELL_WITH_EMBEDDED_DISCONT_Q

  private static ElementsGeometry2DSelector elementsGeometry2D = ElementsGeometry2DSelector.QUADRILATERAL;

  private static ElementsGeometry3DSelector elementsGeometry3D = ElementsGeometry3DSelector.HEXAHEDRAL;

  private static boolean domainDiscretization = true;    // true

  private static boolean progressiveCellActivation = false;    // true

  private static boolean allowStrayNodes = false;
  
  private static boolean internalPoints = true;

  private static BoundaryContinuity boundaryElementsContinuity = BoundaryContinuity.IMPOSE_CONTINUITY;  //. AS_DEFINED_BY_MODEL 
  private static Double boundaryLambda = 0.0;     //* valor 0.0 -> elemento convencional, com traction discont. localizadas 
  private static Double boundaryDeltaTheta = Math.PI / 8.0;   //. limite para considerar "corner node" em 2D

  private static DomainContinuity domainElementsContinuity = DomainContinuity.IMPOSE_CONTINUITY;
  private static Double domainLambda = 1.0;

  private static boolean print = true;

  private static boolean write = true;
  private static boolean folderWithModelParameters = false;
  private static boolean folderWithLoadParameters = false;

  private static BemAnalysis bemAnalysis = null;

  private static FemAnalysis femAnalysis = null;

  /**
   * main method.
   * @param args The arguments.
   */
  public static void main(String[] args) {


    //Wait 1 minute until I get ready to setup the profiling tool

//    try {
//      System.out.println("Start..." + new Date());
//      TimeUnit.MINUTES.sleep(1);
//      System.out.println("End....." + new Date());
//    } catch (InterruptedException ie) {
//    Thread.currentThread().interrupt();
//    System.err.format("IOException: %s%n", ie);
//    }
    
    SolverPreDefinedModel.execute();

  }

  /**
   * A method to execute.
   */
  public static void execute() {

    if (startUpConsistencyChecks()) {

      if (method.equals(MethodSelector.BEM)) {
        bemAnalysis = new BemAnalysis();
        bemAnalysis.execute();
        return;
      }

      if (method.equals(MethodSelector.FEM)) {
        femAnalysis = new FemAnalysis();
        femAnalysis.execute();
        return;
      }

    }

  }

  /**
   * getCurrentBemAnalysis.
   * @return The bemAnalysis.
   */
  public static BemAnalysis getCurrentBemAnalysis() {
    return bemAnalysis;
  }

  /**
   * getCurrentFemAnalysis.
   * @return The femAnalysis.
   */
  public static FemAnalysis getCurrentFemAnalysis() {
    return femAnalysis;
  }

  /**
   * getCurrentFemAnalysis.
   * @return A boolean.
   */
  private static boolean startUpConsistencyChecks() {

    AnalysisSelector.checkMethodType();
    AnalysisSelector.checkAnalysisType();
    ConstitutiveModelSelector.checkConstitutiveModelType();
    
    if (!getBemAssembler().equals(AssemblerSelector.NONLOCAL_IMPLICIT) 
        && getConstitutiveModelType().equals(ConstModelType.NON_LOCAL)) {
      System.out.print("\nA non-local constitutive model requires "
          + "a non-local assembler. \n\n");
      throw new UnsupportedOperationException();
    }
    
    if (getBemAssembler().equals(AssemblerSelector.NONLOCAL_IMPLICIT) 
        && !getConstitutiveModelType().equals(ConstModelType.NON_LOCAL)) {
      System.out.print("\nA non-local assembler is not compatible "
          + "with local constitutive models. \n\n");
      throw new UnsupportedOperationException();
    }

    if (!getFirstBieDomainFormulation().equals(FirstBieFormulation.C) && !getFirstBieDomainFormulation().equals(FirstBieFormulation.SR) && getDomainDiscretization()) {
      System.out.print("\nSelect an adequate first BIE formulation for domain " + "evaluation (CLASSICAL or SELFREGULAR). \n\n");
      throw new UnsupportedOperationException();
    }

    if (!getSecondBieBoundaryFormulation().equals(SecondBieFormulation.BR) && !getSecondBieBoundaryFormulation().equals(SecondBieFormulation.SR)
        && !getSecondBieBoundaryFormulation().equals(SecondBieFormulation.NONE)) {
      System.out.print("\nSelect an adequate second BIE formulation for boundary " + "evaluation (SELFREGULAR, BOUNDARY_RECOVERY or NONE). \n\n");
      throw new UnsupportedOperationException();
    }

    if (getDiscretizationFactorInitial() > getDiscretizationFactorFinal() || getDiscretizationFactorInitial() < 0 || getDiscretizationFactorStep() < 1) {
      System.out.print("\nDiscretization factor definitions are completly unacceptable. \n\n");
      throw new UnsupportedOperationException();
    }

    if (getSizeFactorInitial() > getSizeFactorFinal() || getSizeFactorInitial() < 0 || getSizeFactorStep() < 1) {
      System.out.print("\nSize factor definitions are completly unacceptable. \n\n");
      throw new UnsupportedOperationException();
    }

    if (getNumberOfStepsInitial() > getNumberOfStepsFinal() || getNumberOfStepsInitial() < 0 || getNumberOfStepsStep() < 1) {
      System.out.print("\nNon-linear step definitions are completly unacceptable. \n\n");
      throw new UnsupportedOperationException();
    }

    if (getNumberOfStepsInitial() != getNumberOfStepsFinal() && getAnalysis().equals(AnalysisSelector.STEADY_STATE)) {
      System.out.print("\nSet equal number of initial and final steps " + "when performing a linear analysis. \n\n");
      throw new UnsupportedOperationException();
    }

    if (getShapeType1D().equals(Mesh.QUADRATIC) && getDiscretizationFactorInitial() == 0) {
      System.out.print("\n\nAn overall discretization factor " + "equal to ZERO together with QUADRATIC\n" + "SHAPES for models with geometric entities using number of factorless\n"
          + "elements equal to ONE are incompatible. \n\n");
      throw new UnsupportedOperationException();
    }

    if (getShapeType2D().equals(Mesh.QUADRATIC) && getDiscretizationFactorInitial() == 0) {
      System.out.print("\n\nAn overall discretization factor " + "equal to ZERO together with QUADRATIC\n" + "SHAPES for models with geometric entities using number of factorless\n"
          + "elements equal to ONE are incompatible. \n\n");
      throw new UnsupportedOperationException();
    }

    if (getShapeType3D().equals(Mesh.QUADRATIC) && getDiscretizationFactorInitial() == 0) {
      System.out.print("\n\nAn overall discretization factor " + "equal to ZERO together with QUADRATIC\n" + "SHAPES for models with geometric entities using number of factorless\n"
          + "elements equal to ONE are incompatible. \n\n");
      throw new UnsupportedOperationException();
    }

    if (getBemAssembler().equals(AssemblerSelector.IMPLICIT) && getSecondBie().equals(SecondBieFormulation.NONE)) {
      System.out.print("\n\nA second BIE is needed for implicit assembly. \n\n");
      throw new UnsupportedOperationException();
    }

    if (getDomainDiscretization()) {

      if (getAllowStrayNodes()) {
        System.out.print("\nAllowing domain and stray nodes discretization can cause problems.\n" + "Set either DOMAIN_DISCRETIZATION or ALLOW_STRAY_NODES option to FALSE. \n\n");
        throw new UnsupportedOperationException();
      }

//      if (!getBoundaryElementsContinuity().equals(BoundaryContinuity.IMPOSE_CONTINUITY)) {
//        System.out.print("\n\nYou better not allow DOMAIN_DISCRETIZATION " + "and BOUNDARY ELEMENTS DISCONTINUITY. (?) \n");
//        throw new UnsupportedOperationException();
//      }

      if (getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_DISCONTINUITY_ONLY_AT_BOUNDARIES) && !getSecondBieBoundaryFormulation().equals(SecondBieFormulation.NONE)) {
        System.out.print("\n You better not IMPOSE_DOMAIN_DISCONTINUITY_ONLY_AT_BOUNDARIES " + "and not select NONE as SECOND_BIE_BOUNDARY_FORMULATION. \n\n");
        throw new UnsupportedOperationException();
      }

      if (getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_DISCONTINUITY_ONLY_AT_BOUNDARIES) && getSecondBieDomainFormulation().equals(SecondBieFormulation.SR)) {
        System.out.print("\n You better not IMPOSE_DOMAIN_DISCONTINUITY_ONLY_AT_BOUNDARIES " + "and select SR as SECOND_BIE_DOMAIN_FORMULATION. Yet to check why. \n\n");
        throw new UnsupportedOperationException();
      }

      if (getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_DISCONTINUITY) && !getSecondBieBoundaryFormulation().equals(SecondBieFormulation.NONE)) {
        System.out.print("\n You better not IMPOSE_DOMAIN_DISCONTINUITY " + "and not select NONE as SECOND_BIE_BOUNDARY_FORMULATION. \n\n");
        throw new UnsupportedOperationException();
      }

      if (getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_DISCONTINUITY) && getSecondBieDomainFormulation().equals(SecondBieFormulation.SR)) {
        System.out.print("\n You better not IMPOSE_DOMAIN_DISCONTINUITY " + "and select SR as SECOND_BIE_DOMAIN_FORMULATION. \n\n");
        throw new UnsupportedOperationException();
      }

      if (getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_DISCONTINUITY_ONLY_IN_DOMAIN) && getSecondBieBoundaryFormulation().equals(SecondBieFormulation.NONE)) {
        System.out.print("\n You better not IMPOSE_DISCONTINUITY_ONLY_IN_DOMAIN " + "and select NONE as SECOND_BIE_BOUNDARY_FORMULATION. \n\n");
        throw new UnsupportedOperationException();
      }

    }

    if (getAnalysis().equals(AnalysisSelector.STATIC_EQUILIBRIUM_PATH) && getMethod().equals(MethodSelector.BEM)) {

      if (!getDomainDiscretization()) {
        System.out.print("\nYou should allow domain discretization for non-linear analysis. \n\n");
        throw new UnsupportedOperationException();
      }

      if (getBemAssembler().equals(AssemblerSelector.EXPLICIT)) {
        System.out.print("\nThe explicit assembler may not be ready " + "for this non-linear analysis. \n\n");
        throw new UnsupportedOperationException();
      }

      if (getIterativeStrategy().equals(IterativeStrategySelector.NONE)) {
        System.out.print("\nYou should choose an iterative strategy for non-linear analysis. \n\n");
        throw new UnsupportedOperationException();
      }

    }

    if (!getNonLinearInitialField().equals(Degeneration.IVAR) && !getNonLinearInitialField().equals(Degeneration.DIVAR)) {
      System.out.print("\nUnknown initial field for non-linear analysis. \n\n");
      throw new UnsupportedOperationException();
    }

    return true;

  }

  /**
   * solveConsistencyChecks.
   * @param model A BemModel.
   * @return A boolean.
   */
  public static boolean solveConsistencyChecks(Model model) {

    if (model.getGlobalAnalysisModel() instanceof BemHeatTransfer2D) {

      if (!getSecondBie().equals(BemProblemDriver.NONE)) {
        System.out.print("\n BemHeatTransfer2D supports NONE second BIE. \n\n");
        throw new UnsupportedOperationException();
      }

    }

    if (model.getGlobalAnalysisModel() instanceof BemPlateReissnerMindlin) {

      if (!getSecondBie().equals(SecondBieSelector.NONE) && !getSecondBie().equals(SecondBieSelector.DIVBIE)) {
        System.out.print("\n BemPlateReissnerMindlin, for now, should have NONE " + "or DUAL_INTERNAL_VARIABLE as second BIE. \n\n");
        throw new UnsupportedOperationException();
      }

      if (!getSecondBie().equals(SecondBieSelector.NONE)
          && !(getSecondBieBoundaryFormulation().equals(SecondBieFormulation.NONE) || getSecondBieBoundaryFormulation().equals(SecondBieFormulation.BR))) {
        System.out.print("\n BemPlateReissnerMindlin, for now, should have NONE " + "as second BIE boundary formulation. \n\n");
        throw new UnsupportedOperationException();
      }

      if (!getSecondBie().equals(SecondBieSelector.NONE) && !(getSecondBieDomainFormulation().equals(SecondBieFormulation.NONE) || getSecondBieDomainFormulation().equals(SecondBieFormulation.C))) {
        System.out.print("\n BemPlateReissnerMindlin, for now, should have CLASSICAL " + "as second BIE domain formulation. \n\n");
        throw new UnsupportedOperationException();
      }

      if (!getFirstBieBoundaryFormulation().equals(FirstBieFormulation.ICPV)) {
        System.out.print("\n BemPlateReissnerMindlin, for now, should be solved only with INDIRECTCPV " + "as first BIE formulation for boundary evaluation. \n\n");
        throw new UnsupportedOperationException();
      }

      if (!getFirstBieDomainFormulation().equals(FirstBieFormulation.C)) {
        System.out.print("\n BemPlateReissnerMindlin, for now, should be solved only with CLASSICAL " + "as first BIE formulation for domain evaluation. \n\n");
        throw new UnsupportedOperationException();
      }

      if (!getElementsGeometry2D().equals(ElementsGeometry2DSelector.QUADRILATERAL)) {
        System.out.print("\n BemPlateReissnerMindlin, for now, should be solved only with QUADRILATERAL " + "as elements geometry 2D. \n\n");
        throw new UnsupportedOperationException();
      }
    }

    return true;

  }

  /**
   * setMaterialType.
   * @param parMaterial A String.
   * @param parConstitutiveModel A String.
   */
  public static void setMaterialType(String parMaterial, String parConstitutiveModel) {

    material = parMaterial;
    constitutiveModel = parConstitutiveModel;

  }

  /**
   * setConstitutiveModelType.
   * @param parConstitutiveModel A String.
   */
  public static void setConstitutiveModelType(String parConstitutiveModel) {

    constitutiveModel = parConstitutiveModel;

  }

  /**
   * setAnalysisTypeAndParameters.
   * @param parAnalysis A String.
   * @param parIterativeStrategy A String.
   * @param parMaxNumberOfIterations A int.
   * @param parConvergenceTolerance A double.
   * @param parConvergenceType A int.
   * @param parJumpStartLoad A boolean.
   */
  public static void setAnalysisTypeAndParameters(String parAnalysis, String parIterativeStrategy, int parMaxNumberOfIterations, double parConvergenceTolerance, int parConvergenceType,
      boolean parJumpStartLoad) {

    analysis = parAnalysis;

    iterativeStrategy = parIterativeStrategy;
    maxNumberOfIterations = parMaxNumberOfIterations;
    convergenceTolerance = parConvergenceTolerance;
    convergenceType = parConvergenceType;

    jumpStartLoad = parJumpStartLoad;

  }

  /**
   * setToleranceControlParameters.
   * @param parToleranceControl A String.
   * @param parNumberOfIterationsToChangeTolerance A String.
   * @param parToleranceIncrementFactor A double.
   * @param parToleranceLimit A int.
   */
  public static void setToleranceControlParameters(boolean parToleranceControl, int parNumberOfIterationsToChangeTolerance, double parToleranceIncrementFactor, double parToleranceLimit) {

    toleranceControl = parToleranceControl;
    numberOfIterationsToChangeTolerance = parNumberOfIterationsToChangeTolerance;
    toleranceIncrementFactor = parToleranceIncrementFactor;
    toleranceLimit = parToleranceLimit;

  }

  /**
   * setAnalysisType.
   * @param parAnalysis A String.
   */
  public static void setAnalysisType(String parAnalysis) {

    analysis = parAnalysis;

  }

  /**
   * setSolverType.
   * @param parSolver A String.
   */
  public static void setSolverType(String parSolver) {

    solverType = parSolver;

  }

  /**
   * getMaterial.
   * @return The material.
   */
  public static String getMaterial() {
    return material;
  }

  /**
   * getConstitutiveModel.
   * @return The constitutiveModel.
   */
  public static String getConstitutiveModel() {
    return constitutiveModel;
  }

  /**
   * getAnalysis.
   * @return The analysis.
   */
  public static String getAnalysis() {
    return analysis;
  }

  /**
   * getSolverType.
   * @return The solver type for algebraic systems of equations evaluation.
   */
  public static String getSolverType() {
    return solverType;
  }

  /**
   * getIterativeStrategy.
   * @return The iterativeStrategy.
   */
  public static String getIterativeStrategy() {
    return iterativeStrategy;
  }

  /**
   * getConvergenceTolerance.
   * @return The convergenceTolerance.
   */
  public static double getConvergenceTolerance() {
    return convergenceTolerance;
  }

  /**
   * getConvergenceType.
   * @return The convergenceType.
   */
  public static int getConvergenceType() {
    return convergenceType;
  }

  /**
   * getMaxNumberOfIterations.
   * @return The maxNumberOfIterations.
   */
  public static int getMaxNumberOfIterations() {
    return maxNumberOfIterations;
  }

  /**
   * getToleranceControl.
   * @return The toleranceControl.
   */
  public static boolean getToleranceControl() {
    return toleranceControl;
  }

  /**
   * getToleranceIncrementFactor.
   * @return The toleranceIncrementFactor.
   */
  public static double getToleranceIncrementFactor() {
    return toleranceIncrementFactor;
  }

  /**
   * getToleranceLimit.
   * @return The toleranceLimit.
   */
  public static double getToleranceLimit() {
    return toleranceLimit;
  }

  /**
   * getNumberOfIterationsToChangeTolerance.
   * @return The numberOfIterationsToChangeTolerance.
   */
  public static int getNumberOfIterationsToChangeTolerance() {
    return numberOfIterationsToChangeTolerance;
  }

  /**
   * getJumpStartLoad.
   * @return The jumpStartLoad.
   */
  public static boolean getJumpStartLoad() {
    return jumpStartLoad;
  }
  
  /**
   * getNonLocalDimL.
   * @return The L dimension for non-local constitutive models distribution.
   */
  public static double getNonLocalDimL() {
    return nonLocalDimL;
  }
  
  /**
   * getNonLocalConstant.
   * @return The constant for non-local constitutive models distribution.
   */
  public static double getNonLocalConstant() {
    return nonLocalConst;
  }

  /**
   * setBemAssembler.
   * @param parAssembler A AssemblerSelector.
   * @param parThreadsToAssembly A int.
   */
  public static void setBemAssembler(AssemblerSelector parAssembler, int parThreadsToAssembly) {

    assembler = parAssembler;
    threadsToAssembly = parThreadsToAssembly;

  }

  /**
   * getBemAssembler.
   * @return The assembler.
   */
  public static AssemblerSelector getBemAssembler() {
    return assembler;
  }

  /**
   * getThreadsToAssembly.
   * @return The threadsToAssembly.
   */
  public static int getThreadsToAssembly() {
    return threadsToAssembly;
  }

  /**
   * setSolveMethodProblem.
   * @param parSolve A boolean.
   * @param parMethod A MethodSelector.
   * @param parProblem A ModelSelector.
   */
  public static void setSolveMethodProblem(boolean parSolve, MethodSelector parMethod, ModelSelector parProblem) {

    solve = parSolve;
    method = parMethod;
    problem = parProblem;

  }

  /**
   * setMethod.
   * @param parMethod A MethodSelector.
   */
  public static void setMethod(MethodSelector parMethod) {

    method = parMethod;

  }

  /**
   * getSolve.
   * @return The solve.
   */
  public static boolean getSolve() {
    return solve;
  }

  /**
   * getMethod.
   * @return The method.
   */
  public static MethodSelector getMethod() {
    return method;
  }

  /**
   * getProblem.
   * @return The problem.
   */
  public static ModelSelector getProblem() {
    return problem;
  }
  
  /**
   * getConstitutiveModelType.
   * @return The constitutive model type (local x non-local).
   * */
  public static ConstModelType getConstitutiveModelType() {
    return cmt;
  }
  
  /**
   * getDistributionFunction.
   * @return The distribution function for non-local constitutive models.
   * */
  public static DistributionFunction getDistributionFunction() {
    return df;
  }

  /**
   * setPrintAndWriteParameters.
   * @param parPrint A boolean.
   * @param parWrite A boolean.
   * @param parFolderWithModelParameters A boolean.
   * @param parFolderWithLoadParameters A boolean.
   */
  public static void setPrintAndWriteParameters(boolean parPrint, boolean parWrite, boolean parFolderWithModelParameters, boolean parFolderWithLoadParameters) {

    print = parPrint;
    write = parWrite;
    folderWithModelParameters = parFolderWithModelParameters;
    folderWithLoadParameters = parFolderWithLoadParameters;

  }

  /**
   * getPrint.
   * @return The print.
   */
  public static boolean getPrint() {
    return print;
  }

  /**
   * getWrite.
   * @return The write.
   */
  public static boolean getWrite() {
    return write;
  }

  /**
   * getFolderWithModelParameters.
   * @return The folderWithModelParameters.
   */
  public static boolean getFolderWithModelParameters() {
    return folderWithModelParameters;
  }

  /**
   * getFolderWithLoadParameters.
   * @return The folderWithLoadParameters.
   */
  public static boolean getFolderWithLoadParameters() {
    return folderWithLoadParameters;
  }

  /**
   * setElementsContinuity.
   * @param parBoundaryElementsContinuity A BoundaryContinuity.
   * @param parBoundaryLambda A double.
   * @param parBoundaryDeltaTheta A double.
   * @param parDomainElementsContinuity A DomainContinuity.
   * @param parDomainLambda A double.
   */
  public static void setElementsContinuity(BoundaryContinuity parBoundaryElementsContinuity, double parBoundaryLambda, double parBoundaryDeltaTheta, DomainContinuity parDomainElementsContinuity,
      double parDomainLambda) {

    boundaryElementsContinuity = parBoundaryElementsContinuity;
    boundaryLambda = parBoundaryLambda;
    boundaryDeltaTheta = parBoundaryDeltaTheta;
    domainElementsContinuity = parDomainElementsContinuity;
    domainLambda = parDomainLambda;

  }

  /**
   * getBoundaryElementsContinuity.
   * @return The boundaryElementsContinuity.
   */
  public static BoundaryContinuity getBoundaryElementsContinuity() {
    return boundaryElementsContinuity;
  }

  /**
   * getBoundaryLambda.
   * @return The boundaryLambda.
   */
  public static double getBoundaryLambda() {
    return boundaryLambda;
  }

  /**
   * getBoundaryDeltaTheta.
   * @return The boundaryDeltaTheta.
   */
  public static double getBoundaryDeltaTheta() {
    return boundaryDeltaTheta;
  }

  /**
   * getDomainElementsContinuity.
   * @return The domainElementsContinuity.
   */
  public static DomainContinuity getDomainElementsContinuity() {
    return domainElementsContinuity;
  }

  /**
   * getDomainLambda.
   * @return The domainLambda.
   */
  public static double getDomainLambda() {
    return domainLambda;
  }

  /**
   * setElementsShapesTypes.
   * @param parShapeType1D A String.
   * @param parShapeType2D A String.
   * @param parShapeType3D A String.
   */
  public static void setElementsShapesTypes(String parShapeType1D, String parShapeType2D, String parShapeType3D) {

    shapeType1D = parShapeType1D;
    shapeType2D = parShapeType2D;
    shapeType3D = parShapeType3D;

  }

  /**
   * setElementsGeometries.
   * @param parElementsGeometry2D A ElementsGeometry2DSelector.
   * @param parElementsGeometry3D A ElementsGeometry3DSelector.
   */
  public static void setElementsGeometries(ElementsGeometry2DSelector parElementsGeometry2D, ElementsGeometry3DSelector parElementsGeometry3D) {

    elementsGeometry2D = parElementsGeometry2D;
    elementsGeometry3D = parElementsGeometry3D;

  }

  /**
   * setDomainDiscretization.
   * @param parDomainDiscretization A boolean.
   * @param parAllowStrayNodes A boolean.
   */
  public static void setDomainDiscretization(boolean parDomainDiscretization, boolean parAllowStrayNodes) {

    domainDiscretization = parDomainDiscretization;
    allowStrayNodes = parAllowStrayNodes;

  }

  /**
   * setDomainDiscretization.
   * @param parDomainDiscretization A boolean.
   * @param parProgressiveCellActivation A boolean.
   * @param parAllowStrayNodes A boolean.
   */
  public static void setDomainDiscretization(boolean parDomainDiscretization, boolean parProgressiveCellActivation, boolean parAllowStrayNodes) {

    domainDiscretization = parDomainDiscretization;
    progressiveCellActivation = parProgressiveCellActivation;
    allowStrayNodes = parAllowStrayNodes;

  }

  /**
   * getShapeType1D.
   * @return The shapeType1D.
   */
  public static String getShapeType1D() {
    return shapeType1D;
  }

  /**
   * getShapeType2D.
   * @return The shapeType2D.
   */
  public static String getShapeType2D() {
    return shapeType2D;
  }

  /**
   * getShapeType3D.
   * @return The shapeType3D.
   */
  public static String getShapeType3D() {
    return shapeType3D;
  }

  /**
   * getElementsGeometry2D.
   * @return The elementsGeometry2D.
   */
  public static ElementsGeometry2DSelector getElementsGeometry2D() {
    return elementsGeometry2D;
  }

  /**
   * getElementsGeometry3D.
   * @return The elementsGeometry3D.
   */
  public static ElementsGeometry3DSelector getElementsGeometry3D() {
    return elementsGeometry3D;
  }

  /**
   * getDomainDiscretization.
   * @return The domainDiscretization.
   */
  public static boolean getDomainDiscretization() {
    return domainDiscretization;
  }

  /**
   * getProgressiveCellActivation.
   * @return The progressiveCellActivation.
   */
  public static boolean getProgressiveCellActivation() {
    return progressiveCellActivation;
  }
  
  /**
   * getInternalPoints.
   * @return The internalPoints.
   */
  public static boolean getInternalPoints() {
    return internalPoints;
  }

  /**
   * getAllowStrayNodes.
   * @return The allowStrayNodes.
   */
  public static boolean getAllowStrayNodes() {
    return allowStrayNodes;
  }

  /**
   * setDiscretizationFactors.
   * @param parInitial A int.
   * @param parFinal A int.
   * @param parStep A int.
   */
  public static void setDiscretizationFactors(int parInitial, int parFinal, int parStep) {

    discretizationFactorInitial = parInitial;
    discretizationFactorFinal = parFinal;
    discretizationFactorStep = parStep;

  }

  /**
   * setNumberOfSteps.
   * @param parInitial A int.
   * @param parFinal A int.
   * @param parStep A int.
   */
  public static void setNumberOfSteps(int parInitial, int parFinal, int parStep) {

    numberOfStepsInitial = parInitial;
    numberOfStepsFinal = parFinal;
    numberOfStepsStep = parStep;

  }

  /**
   * setSizeFactors.
   * @param parInitial A int.
   * @param parFinal A int.
   * @param parStep A int.
   */
  public static void setSizeFactors(int parInitial, int parFinal, int parStep) {

    sizeFactorInitial = parInitial;
    sizeFactorFinal = parFinal;
    sizeFactorStep = parStep;

  }

  /**
   * getDiscretizationFactorInitial.
   * getDiscretizationFactorInitial.
   * @return The discretizationFactorInitial.
   */
  public static int getDiscretizationFactorInitial() {
    return discretizationFactorInitial;
  }

  /**
   * getDiscretizationFactorFinal.
   * @return The discretizationFactorFinal.
   */
  public static int getDiscretizationFactorFinal() {
    return discretizationFactorFinal;
  }

  /**
   * getDiscretizationFactorStep.
   * @return The discretizationFactorStep.
   */
  public static int getDiscretizationFactorStep() {
    return discretizationFactorStep;
  }

  /**
   * getNumberOfStepsInitial.
   * @return The numberOfStepsInitial.
   */
  public static int getNumberOfStepsInitial() {
    return numberOfStepsInitial;
  }

  /**
   * getNumberOfStepsFinal.
   * @return The numberOfStepsFinal.
   */
  public static int getNumberOfStepsFinal() {
    return numberOfStepsFinal;
  }

  /**
   * getNumberOfStepsStep.
   * @return The numberOfStepsStep.
   */
  public static int getNumberOfStepsStep() {
    return numberOfStepsStep;
  }

  /**
   * getSizeFactorInitial.
   * @return The sizeFactorInitial.
   */
  public static int getSizeFactorInitial() {
    return sizeFactorInitial;
  }

  /**
   * getSizeFactorFinal.
   * @return The sizeFactorFinal.
   */
  public static int getSizeFactorFinal() {
    return sizeFactorFinal;
  }

  /**
   * getSizeFactorStep.
   * @return The sizeFactorStep.
   */
  public static int getSizeFactorStep() {
    return sizeFactorStep;
  }

  /**
   * setFirstBieFormulations.
   * @param parFirstBie A FirstBIESelector.
   * @param parFirstBieBoundaryFormulation A FirstBIEFormulation.
   * @param parFirstBieDomainFormulation A FirstBIEFormulation.
   */
  public static void setFirstBieFormulations(FirstBieSelector parFirstBie, FirstBieFormulation parFirstBieBoundaryFormulation, FirstBieFormulation parFirstBieDomainFormulation) {

    firstBie = parFirstBie;
    firstBieBoundaryFormulation = parFirstBieBoundaryFormulation;
    firstBieDomainFormulation = parFirstBieDomainFormulation;

  }

  /**
   * setSecondBieFormulations.
   * @param parSecondBie A SecondBIESelector.
   * @param parSecondBieBoundaryFormulation A SecondBIEFormulation.
   * @param parSecondBieDomainFormulation A SecondBIEFormulation.
   */
  public static void setSecondBieFormulations(SecondBieSelector parSecondBie, SecondBieFormulation parSecondBieBoundaryFormulation, SecondBieFormulation parSecondBieDomainFormulation) {

    secondBie = parSecondBie;
    secondBieBoundaryFormulation = parSecondBieBoundaryFormulation;
    secondBieDomainFormulation = parSecondBieDomainFormulation;

  }

  /**
   * setBiesInitialField.
   * @param parNonLinearInitialField A String.
   */
  public static void setBiesInitialField(String parNonLinearInitialField) {
    nonLinearInitialField = parNonLinearInitialField;
  }

  /**
   * getFirstBie.
   * @return The firstBie.
   */
  public static FirstBieSelector getFirstBie() {
    return firstBie;
  }

  /**
   * getFirstBieBoundaryFormulation.
   * @return The firstBieBoundaryFormulation.
   */
  public static FirstBieFormulation getFirstBieBoundaryFormulation() {
    return firstBieBoundaryFormulation;
  }

  /**
   * getFirstBieDomainFormulation.
   * @return The firstBieDomainFormulation.
   */
  public static FirstBieFormulation getFirstBieDomainFormulation() {
    return firstBieDomainFormulation;
  }

  /**
   * getSecondBie.
   * @return The secondBie.
   */
  public static SecondBieSelector getSecondBie() {
    return secondBie;
  }

  /**
   * getSecondBieBoundaryFormulation.
   * @return The secondBieBoundaryFormulation.
   */
  public static SecondBieFormulation getSecondBieBoundaryFormulation() {
    return secondBieBoundaryFormulation;
  }

  /**
   * getSecondBieDomainFormulation.
   * @return The secondBieDomainFormulation.
   */
  public static SecondBieFormulation getSecondBieDomainFormulation() {
    return secondBieDomainFormulation;
  }

  /**
   * getNonLinearInitialField.
   * @return The nonLinearInitialField.
   */
  public static String getNonLinearInitialField() {
    return nonLinearInitialField;
  }

  /**
   * Select numerical method.
   */
  public enum MethodSelector {
    AUTO, BEM, FEM;
  }

  /**
   * Options for first BIE formulation in BEM analysis.
   */
  public enum FirstBieFormulation {
    C, ICPV, SR, NONE;
  }

  /**
   * Options for first BIE in BEM analysis.
   */
  public enum FirstBieSelector {
    SBIE, NONE;
  }

  /**
   * Options for second BIE formulation in BEM analysis.
   */
  public enum SecondBieFormulation {
    C, BR, SR, NONE;
  }

  /**
   * Options for second BIE in BEM analysis.
   */
  public enum SecondBieSelector {
    IVBIE, DIVBIE, NONE;
  }

  /**
   * Options for boundary elements continuity in BEM analysis.
   */
  public enum BoundaryContinuity {
    IMPOSE_CONTINUITY, IMPOSE_DISCONTINUITY, IMPOSE_DISCONTINUITY_ONLY_AT_CORNERS, AS_DEFINED_BY_MODEL;
  }

  /**
   * Options for internal cells continuity in BEM analysis.
   */
  public enum DomainContinuity {
    IMPOSE_CONTINUITY, IMPOSE_DISCONTINUITY, IMPOSE_DISCONTINUITY_ONLY_AT_BOUNDARIES, IMPOSE_DISCONTINUITY_ONLY_IN_DOMAIN, AS_DEFINED_BY_MODEL;
  }

  /**
   * Options for 2D elements geometry.
   */
  public enum ElementsGeometry2DSelector {
    TRIANGULAR, QUADRILATERAL, NONE;
  }

  /**
   * Options for 3D elements geometry.
   */
  public enum ElementsGeometry3DSelector {
    HEXAHEDRAL, NONE;
  }

  /**
   * Options for BEM assembler.
   */
  public enum AssemblerSelector {

    POTENTIAL, EXPLICIT, IMPLICIT, IMPLICITR, NONLOCAL_IMPLICIT, IMPLICIT_FLAME;

    /**
     * create.
     * @return A BemAssembler.
     */
    public static BemAssembler create() {

      if (SolverPreDefinedModel.getBemAssembler().equals(POTENTIAL)) {
        return new BemAssemblerPotential();
      }
      if (SolverPreDefinedModel.getBemAssembler().equals(EXPLICIT)) {
        return new BemExplicit();
      }
      if (SolverPreDefinedModel.getBemAssembler().equals(IMPLICIT)) {
        return new BemImplicit(new BemImplicitAdapterStandard());
      }
      if (SolverPreDefinedModel.getBemAssembler().equals(IMPLICIT_FLAME)) {
        return new BemImplicit(new BemImplicitAdapterFlame());
      }
      if (SolverPreDefinedModel.getBemAssembler().equals(IMPLICITR)) {
        return new BemImplicit(new BemImplicitAdapterMukherjee());
      }
      if (SolverPreDefinedModel.getBemAssembler().equals(NONLOCAL_IMPLICIT)) {
        return new NonLocalBemImplicit();
      }

      System.out.print("\n\nUndefined BemAssembler. \n\n");
      throw new UnsupportedOperationException();

    }

  }
  
  /**
   * A list with constitutive models types (local x non-local).
   */
  public enum ConstModelType {

    LOCAL,
    NON_LOCAL;

  }
  
  /**
   * A list with distribution functions for non-local constitutive models.
   */
  public enum DistributionFunction {

    BELL,
    CONSTANT,
    GAUSSIAN,
    LINEAR,
    STEP,
    NONE;

  }

  /**
   * A list of pre-defined models to be selected.
   */
  public enum ModelSelector {

    // ---------------
    // ----- FEM -----
    // ---------------

    // - 2D Elasticity

    FEM_PERFORATED_STRIP_4, FEM_CIRCULAR_NOTCHED_STRIP_4, FEM_THREE_POINT_BENDING_2, FEM_THREE_POINT_BENDING_TYPE1, FEM_THREE_POINT_BENDING_TYPE2,
    FEM_THREE_POINT_BENDING_TYPE3, FEM_FOUR_POINT_BENDING_TYPE1, FEM_PRESSURIZED_CYLINDER_4, FEM_TENSION_TEST_SPECIMEN_4, FEM_RECTANGULAR_STRIP_1,
    FEM_RECTANGULAR_STRIP_2, FEM_RECTANGULAR_STRIP_4, FEM_DAMAGED_BEAM, FEM_3_POINT_BENDING_NOTCHED_BEAM,

    // ---------------
    // ----- BEM -----
    // ---------------

    // - Plates

    BEM_REISSNER_RECTANGULAR_PLATE, BEM_REISSNER_PSEUDOMUSHROOM_PLATEI, BEM_REISSNER_PSEUDOMUSHROOM_PLATEII, BEM_REISSNER_PSEUDOMUSHROOM_PLATEIII, BEM_REISSNER_PSEUDOMUSHROOM_PLATEIV,

    // - 2D Potential

    BEM_POTENTIAL_RECTANGULAR_STRIP,
    BEM_POTENTIAL_CYLINDER,

    // - 3D Potential

    BEM_POTENTIAL_3D_BAR,

    // - 2D Elasticity

    BEM_PERFORATED_STRIP_1,
    BEM_PERFORATED_STRIP_2_DOMAIN_TYPE_I,
    BEM_PERFORATED_STRIP_2_DOMAIN_TYPE_II,
    BEM_PERFORATED_STRIP_4,
    BEM_RECTANGULAR_STRIP_1,
    BEM_RECTANGULAR_STRIP_2,
    BEM_RECTANGULAR_STRIP_4,
    BEM_NOTCHED_RECTANGULAR_STRIP_4,
    BEM_DAMAGED_BEAM,
    BEM_PRESSURIZED_CYLINDER_4,
    BEM_STRIP_MULTIPLE_HOLES_4,
    BEM_VNOTCHED_STRIP_2,
    BEM_MODELVI,
    BEM_MODELIX,
    BEM_TENSION_TEST_SPECIMEN_4,
    BEM_TWO_NOTCHED_STRIP,
    BEM_TWO_NOTCHED_STRIP_2,
    BEM_CRACK_OPENING_TYPE_I,
    BEM_RECTANGULAR_NOTCHED_STRIP,
    BEM_3_POINT_BENDING_NOTCHED_BEAM,
    BEM_2D_BEAM1,
    BEM_2D_BEAM2,
    BEM_3POINT_BENDING_BEAM,
    BEM_L_PANEL,
    BEM_SIMPLE_BEAM,

    // - 2D Elasticity Infinite Domain

    BEM_I_TUNNEL1, BEM_I_CIRCULAR_TUNNEL, BEM_I_CIRCULAR_TUNNEL_4, BEM_I_CIRCULAR_TUNNEL_REGIONSWELLING,

    // - 3D Elasticity

    BEM_3D_RECTANGULAR_STRIP_8, BEM_3D_PERFORATED_STRIP_8, BEM_3D_PRESSURIZED_CYLINDER_4, BEM_3D_BAR, BEM_3D_SIMPLE_BEAM_1, BEM_3D_THREE_POINT_BENDING,

    // - Strong Discontinuity analysis

    BEM_CSDA_PETERSSON1981, BEM_CSDA_ARREAINGRAFFEA1982, BEM_CSDA_SHI2000,
    BEM_CSDA_RECTANGULAR_STRIP_4,
    BEM_CSDA_3D_RECTANGULAR_STRIP_8,
    BEM_CSDA_3D_BAR,
    BEM_CSDA_EX00,
    BEM_CSDA_3D_SIMPLE_BEAM_1,
    BEM_CSDA_3D_SIMPLE_BEAM_2,
    BEM_CSDA_SIMPLE_BEAM_1,
    BEM_CSDA_3D_PETERSSON_2,
    BEM_CSDA_3D_KORMELING,
    BEM_CSDA_3D_CORNER_CRACK_2,
    BEM_CSDA_3D_BAR2,
    BEM_CSDA_3D_KORMELING2,
    BEM_CSDA_3D_KORMELING3,
    BEM_CSDA_3D_SURFACE_CRACK_1,
    BEM_CSDA_3D_ECHAVES2003,
    BEM_CSDA_3D_AREIAS_BELYTSCHKO2005,
    BEM_CSDA_AREIAS_BELYTSCHKO2005,
    BEM_CSDA_ECHAVES2003,
    BEM_CSDA_SIMPLE_BAR,
    BEM_CSDA_3D_PETERSSON_3,
    BEM_CSDA_3D_SKEW_CRACK_BEND, BEM_3D_PERFORATED_STRIP_4
  }

}