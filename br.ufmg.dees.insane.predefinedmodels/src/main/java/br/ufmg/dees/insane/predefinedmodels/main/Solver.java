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
import br.ufmg.dees.insane.assembler.BemExplicit;
import br.ufmg.dees.insane.assembler.BemImplicit;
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

/** */
public class Solver {

  // -------------------------------------------------------------------------------

  public static final String MAIN_FOLDER = "C:\\INSANE\\ARQUIVOS\\";

  // -------------------------------------------------------------------------------

  private static boolean solve = true;
  private static ModelSelector problem = ModelSelector.BEM_CSDA_EX02;
  private static MethodSelector method = MethodSelector.AUTO;

  // -------------------------------------------------------------------------------

  private static AssemblerSelector assembler = AssemblerSelector.IMPLICIT;
  private static int threadsToAssembly = 8;

  // -------------------------------------------------------------------------------

  private static String material = MaterialSelector.M_OLIVER_WITH_STRONG_DISCONT;
  private static String constitutiveModel = ConstitutiveModelSelector.AUTO;
  private static String analysis = AnalysisSelector.AUTO;

  private static String solverType = AnalysisSelector.CROUT;

  private static String iterativeStrategy = IterativeStrategySelector.DISPLACEMENT_CONTROL;

  private static int maxNumberOfIterations = 50000;
  private static double convergenceTolerance = 1E-4;
  private static int convergenceType = 1;

  private static boolean toleranceControl = false;
  private static int numberOfIterationsToChangeTolerance = 30;
  private static double toleranceIncrementFactor = 1.05;
  private static double toleranceLimit = 5E-3;

  private static boolean jumpStartLoad = false;

  // -------------------------------------------------------------------------------

  private static FirstBIESelector firstBie = FirstBIESelector.SBIE;
  private static FirstBIEFormulation firstBieBoundaryFormulation = FirstBIEFormulation.C;
  private static FirstBIEFormulation firstBieDomainFormulation = FirstBIEFormulation.C;

  private static SecondBIESelector secondBie = SecondBIESelector.IVBIE;
  private static SecondBIEFormulation secondBieBoundaryFormulation = SecondBIEFormulation.NONE;
  private static SecondBIEFormulation secondBieDomainFormulation = SecondBIEFormulation.C;

  private static String nonLinearInitialField = Degeneration.IVAR;

  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------

  private static Integer discretizationFactorInitial = 0;
  private static Integer discretizationFactorFinal = 0;
  private static Integer discretizationFactorStep = 1;

  private static Integer numberOfStepsInitial = 100;
  private static Integer numberOfStepsFinal = 100;
  private static Integer numberOfStepsStep = 40;

  private static Integer sizeFactorInitial = 1;
  private static Integer sizeFactorFinal = 1;
  private static Integer sizeFactorStep = 1;

  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------

  // OBS: Internal 2D elements generation code in need of revision
  // since the disassociation of 1D and 2D approximation order.
  // For it to work properly, in some cases it is needed to set the
  // same approximation.

  private static String shapeType1D = ShapeTypeSelector.LINEAR;
  private static String shapeType2D = ShapeTypeSelector.CELL_WITH_EMBEDDED_DISCONT;
  private static String shapeType3D = ShapeTypeSelector.NONE;

  private static ElementsGeometry2DSelector elementsGeometry2D = ElementsGeometry2DSelector.QUADRILATERAL;
  private static ElementsGeometry3DSelector elementsGeometry3D = ElementsGeometry3DSelector.NONE;

  // -------------------------------------------------------------------------------

  private static boolean domainDiscretization = true;

  private static boolean progressiveCellActivation = true;

  private static boolean allowStrayNodes = false;

  // -------------------------------------------------------------------------------

  private static BoundaryContinuity boundaryElementsContinuity = BoundaryContinuity.IMPOSE_CONTINUITY;
  private static Double boundaryLambda = 0.7;
  private static Double boundaryDeltaTheta = Math.PI / 8.0;

  private static DomainContinuity domainElementsContinuity = DomainContinuity.IMPOSE_CONTINUITY;
  private static Double domainLambda = 0.6;

  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------
  // -------------------------------------------------------------------------------

  private static boolean print = true;

  private static boolean write = true;
  private static boolean folderWithModelParameters = false;
  private static boolean folderWithLoadParameters = false;

  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------

  private static BemAnalysis bemAnalysis = null;

  private static FemAnalysis femAnalysis = null;

  /** @param args The arguments. */
  public static void main(String[] args) {

    Solver.execute();

  }

  /**  */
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

  /** @return The bemAnalysis. */
  public static BemAnalysis getCurrentBemAnalysis() {
    return bemAnalysis;
  }

  /** @return The femAnalysis. */
  public static FemAnalysis getCurrentFemAnalysis() {
    return femAnalysis;
  }

  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------

  /** @return A boolean. */
  private static boolean startUpConsistencyChecks() {

    AnalysisSelector.checkMethodType();
    AnalysisSelector.checkAnalysisType();
    ConstitutiveModelSelector.checkConstitutiveModelType();

    if (!getFirstBieDomainFormulation().equals(FirstBIEFormulation.C)
        && !getFirstBieDomainFormulation().equals(FirstBIEFormulation.SR) && getDomainDiscretization()) {
      System.out
          .print("\nSelect an adequate first BIE formulation for domain evaluation (CLASSICAL or SELFREGULAR). \n\n");
      throw new UnsupportedOperationException();
    }

    if (!getSecondBieBoundaryFormulation().equals(SecondBIEFormulation.BR)
        && !getSecondBieBoundaryFormulation().equals(SecondBIEFormulation.SR)
        && !getSecondBieBoundaryFormulation().equals(SecondBIEFormulation.NONE)) {
      System.out.print(
          "\nSelect an adequate second BIE formulation for boundary evaluation (SELFREGULAR, BOUNDARY_RECOVERY or NONE). \n\n");
      throw new UnsupportedOperationException();
    }

    if (getDiscretizationFactorInitial() > getDiscretizationFactorFinal() || getDiscretizationFactorInitial() < 0
        || getDiscretizationFactorStep() < 1) {
      System.out.print("\nDiscretization factor definitions are completly unacceptable. \n\n");
      throw new UnsupportedOperationException();
    }

    if (getSizeFactorInitial() > getSizeFactorFinal() || getSizeFactorInitial() < 0 || getSizeFactorStep() < 1) {
      System.out.print("\nSize factor definitions are completly unacceptable. \n\n");
      throw new UnsupportedOperationException();
    }

    if (getNumberOfStepsInitial() > getNumberOfStepsFinal() || getNumberOfStepsInitial() < 0
        || getNumberOfStepsStep() < 1) {
      System.out.print("\nNon-linear step definitions are completly unacceptable. \n\n");
      throw new UnsupportedOperationException();
    }

    if (getNumberOfStepsInitial() != getNumberOfStepsFinal() && getAnalysis().equals(AnalysisSelector.STEADY_STATE)) {
      System.out.print("\nSet equal number of initial and final steps when performing a linear analysis. \n\n");
      throw new UnsupportedOperationException();
    }

    if (getShapeType1D().equals(Mesh.QUADRATIC) && getDiscretizationFactorInitial() == 0) {
      System.out.print("\n\nAn overall discretization factor equal to ZERO together with QUADRATIC\n"
          + "SHAPES for models with geometric entities using number of factorless\n"
          + "elements equal to ONE are incompatible. \n\n");
      throw new UnsupportedOperationException();
    }

    if (getShapeType2D().equals(Mesh.QUADRATIC) && getDiscretizationFactorInitial() == 0) {
      System.out.print("\n\nAn overall discretization factor equal to ZERO together with QUADRATIC\n"
          + "SHAPES for models with geometric entities using number of factorless\n"
          + "elements equal to ONE are incompatible. \n\n");
      throw new UnsupportedOperationException();
    }

    if (getShapeType3D().equals(Mesh.QUADRATIC) && getDiscretizationFactorInitial() == 0) {
      System.out.print("\n\nAn overall discretization factor equal to ZERO together with QUADRATIC\n"
          + "SHAPES for models with geometric entities using number of factorless\n"
          + "elements equal to ONE are incompatible. \n\n");
      throw new UnsupportedOperationException();
    }

    if (getBemAssembler().equals(AssemblerSelector.IMPLICIT) && getSecondBie().equals(SecondBIEFormulation.NONE)) {
      System.out.print("\n\nA second BIE is needed for implicit assembly. \n\n");
      throw new UnsupportedOperationException();
    }

    if (getDomainDiscretization()) {

      if (getAllowStrayNodes()) {
        System.out.print("\nAllowing domain and stray nodes discretization can cause problems.\n"
            + "Set either DOMAIN_DISCRETIZATION or ALLOW_STRAY_NODES option to FALSE. \n\n");
        throw new UnsupportedOperationException();
      }

      if (!getBoundaryElementsContinuity().equals(BoundaryContinuity.IMPOSE_CONTINUITY)) {
        System.out.print("\nYou better not allow DOMAIN_DISCRETIZATION and BOUNDARY ELEMENTS DISCONTINUITY. \n\n");
        throw new UnsupportedOperationException();
      }

      if (getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_DISCONTINUITY_ONLY_AT_BOUNDARIES)
          && !getSecondBieBoundaryFormulation().equals(SecondBIEFormulation.NONE)) {
        System.out.print(
            "\n You better not IMPOSE_DOMAIN_DISCONTINUITY_ONLY_AT_BOUNDARIES and not select NONE as SECOND_BIE_BOUNDARY_FORMULATION. \n\n");
        throw new UnsupportedOperationException();
      }

      if (getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_DISCONTINUITY_ONLY_AT_BOUNDARIES)
          && getSecondBieDomainFormulation().equals(SecondBIEFormulation.SR)) {
        System.out.print(
            "\n You better not IMPOSE_DOMAIN_DISCONTINUITY_ONLY_AT_BOUNDARIES and select SR as SECOND_BIE_DOMAIN_FORMULATION. Yet to check why. \n\n");
        throw new UnsupportedOperationException();
      }

      if (getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_DISCONTINUITY)
          && !getSecondBieBoundaryFormulation().equals(SecondBIEFormulation.NONE)) {
        System.out.print(
            "\n You better not IMPOSE_DOMAIN_DISCONTINUITY and not select NONE as SECOND_BIE_BOUNDARY_FORMULATION. \n\n");
        throw new UnsupportedOperationException();
      }

      if (getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_DISCONTINUITY)
          && getSecondBieDomainFormulation().equals(SecondBIEFormulation.SR)) {
        System.out.print(
            "\n You better not IMPOSE_DOMAIN_DISCONTINUITY and select SR as SECOND_BIE_DOMAIN_FORMULATION. \n\n");
        throw new UnsupportedOperationException();
      }

      if (getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_DISCONTINUITY_ONLY_IN_DOMAIN)
          && getSecondBieBoundaryFormulation().equals(SecondBIEFormulation.NONE)) {
        System.out.print(
            "\n You better not IMPOSE_DISCONTINUITY_ONLY_IN_DOMAIN and select NONE as SECOND_BIE_BOUNDARY_FORMULATION. \n\n");
        throw new UnsupportedOperationException();
      }

    }

    if (getAnalysis().equals(AnalysisSelector.STATIC_EQUILIBRIUM_PATH) && getMethod().equals(MethodSelector.BEM)) {

      if (!getDomainDiscretization()) {
        System.out.print("\nYou should allow domain discretization for non-linear analysis. \n\n");
        throw new UnsupportedOperationException();
      }

      if (getBemAssembler().equals(AssemblerSelector.EXPLICIT)) {
        System.out.print("\nThe explicit assembler may not be ready for this non-linear analysis. \n\n");
        throw new UnsupportedOperationException();
      }

      if (getIterativeStrategy().equals(IterativeStrategySelector.NONE)) {
        System.out.print("\nYou should choose an iterative strategy for non-linear analysis. \n\n");
        throw new UnsupportedOperationException();
      }

    }

    if (!getNonLinearInitialField().equals(Degeneration.IVAR)
        && !getNonLinearInitialField().equals(Degeneration.DIVAR)) {
      System.out.print("\nUnknown initial field for non-linear analysis. \n\n");
      throw new UnsupportedOperationException();
    }

    return true;

  }

  /**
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

      if (!getSecondBie().equals(SecondBIESelector.NONE) && !getSecondBie().equals(SecondBIESelector.DIVBIE)) {
        System.out.print(
            "\n BemPlateReissnerMindlin, for now, should have NONE or DUAL_INTERNAL_VARIABLE as second BIE. \n\n");
        throw new UnsupportedOperationException();
      }

      if (!getSecondBie().equals(SecondBIESelector.NONE)
          && !(getSecondBieBoundaryFormulation().equals(SecondBIEFormulation.NONE)
              || getSecondBieBoundaryFormulation().equals(SecondBIEFormulation.BR))) {
        System.out
            .print("\n BemPlateReissnerMindlin, for now, should have NONE as second BIE boundary formulation. \n\n");
        throw new UnsupportedOperationException();
      }

      if (!getSecondBie().equals(SecondBIESelector.NONE)
          && !(getSecondBieDomainFormulation().equals(SecondBIEFormulation.NONE)
              || getSecondBieDomainFormulation().equals(SecondBIEFormulation.C))) {
        System.out
            .print("\n BemPlateReissnerMindlin, for now, should have CLASSICAL as second BIE domain formulation. \n\n");
        throw new UnsupportedOperationException();
      }

      if (!getFirstBieBoundaryFormulation().equals(FirstBIEFormulation.ICPV)) {
        System.out.print(
            "\n BemPlateReissnerMindlin, for now, should be solved only with INDIRECTCPV as first BIE formulation for boundary evaluation. \n\n");
        throw new UnsupportedOperationException();
      }

      if (!getFirstBieDomainFormulation().equals(FirstBIEFormulation.C)) {
        System.out.print(
            "\n BemPlateReissnerMindlin, for now, should be solved only with CLASSICAL as first BIE formulation for domain evaluation. \n\n");
        throw new UnsupportedOperationException();
      }

      if (!getElementsGeometry2D().equals(ElementsGeometry2DSelector.QUADRILATERAL)) {
        System.out.print(
            "\n BemPlateReissnerMindlin, for now, should be solved only with QUADRILATERAL as elements geometry 2D. \n\n");
        throw new UnsupportedOperationException();
      }
    }

    return true;

  }

  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------

  /**
   * @param pMaterial A String.
   * @param pConstitutiveModel A String.
   */
  public static void setMaterialType(String pMaterial, String pConstitutiveModel) {

    material = pMaterial;
    constitutiveModel = pConstitutiveModel;

  }

  /** @param pConstitutiveModel A String. */
  public static void setConstitutiveModelType(String pConstitutiveModel) {

    constitutiveModel = pConstitutiveModel;

  }

  /**
   * @param pAnalysis A String.
   * @param pIterativeStrategy A String.
   * @param pMaxNumberOfIterations A int.
   * @param pConvergenceTolerance A double.
   * @param pConvergenceType A int.
   * @param pJumpStartLoad A boolean.
   */
  public static void setAnalysisTypeAndParameters(String pAnalysis, String pIterativeStrategy,
      int pMaxNumberOfIterations, double pConvergenceTolerance, int pConvergenceType, boolean pJumpStartLoad) {

    analysis = pAnalysis;

    iterativeStrategy = pIterativeStrategy;
    maxNumberOfIterations = pMaxNumberOfIterations;
    convergenceTolerance = pConvergenceTolerance;
    convergenceType = pConvergenceType;

    jumpStartLoad = pJumpStartLoad;

  }

  /**
   * @param pToleranceControl A String.
   * @param pNumberOfIterationsToChangeTolerance A String.
   * @param pToleranceIncrementFactor A double.
   * @param pToleranceLimit A int.
   */
  public static void setToleranceControlParameters(boolean pToleranceControl, int pNumberOfIterationsToChangeTolerance,
      double pToleranceIncrementFactor, double pToleranceLimit) {

    toleranceControl = pToleranceControl;
    numberOfIterationsToChangeTolerance = pNumberOfIterationsToChangeTolerance;
    toleranceIncrementFactor = pToleranceIncrementFactor;
    toleranceLimit = pToleranceLimit;

  }

  /** @param pAnalysis A String. */
  public static void setAnalysisType(String pAnalysis) {

    analysis = pAnalysis;

  }

  /** @param pSolver A String. */
  public static void setSolverType(String pSolver) {

    solverType = pSolver;

  }

  /** @return The material. */
  public static String getMaterial() {
    return material;
  }

  /** @return The constitutiveModel. */
  public static String getConstitutiveModel() {
    return constitutiveModel;
  }

  /** @return The analysis. */
  public static String getAnalysis() {
    return analysis;
  }

  /** @return The solver type for algebraic systems of equations evaluation. */
  public static String getSolverType() {
    return solverType;
  }

  /** @return The iterativeStrategy. */
  public static String getIterativeStrategy() {
    return iterativeStrategy;
  }

  /** @return The convergenceTolerance. */
  public static double getConvergenceTolerance() {
    return convergenceTolerance;
  }

  /** @return The convergenceType. */
  public static int getConvergenceType() {
    return convergenceType;
  }

  /** @return The maxNumberOfIterations. */
  public static int getMaxNumberOfIterations() {
    return maxNumberOfIterations;
  }

  /** @return The toleranceControl. */
  public static boolean getToleranceControl() {
    return toleranceControl;
  }

  /** @return The toleranceIncrementFactor. */
  public static double getToleranceIncrementFactor() {
    return toleranceIncrementFactor;
  }

  /** @return The toleranceLimit. */
  public static double getToleranceLimit() {
    return toleranceLimit;
  }

  /** @return The numberOfIterationsToChangeTolerance. */
  public static int getNumberOfIterationsToChangeTolerance() {
    return numberOfIterationsToChangeTolerance;
  }

  /** @return The jumpStartLoad. */
  public static boolean getJumpStartLoad() {
    return jumpStartLoad;
  }

  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------

  /**
   * @param pAssembler A AssemblerSelector.
   * @param pThreadsToAssembly A int.
   */
  public static void setBemAssembler(AssemblerSelector pAssembler, int pThreadsToAssembly) {

    assembler = pAssembler;
    threadsToAssembly = pThreadsToAssembly;

  }

  /** @return The assembler. */
  public static AssemblerSelector getBemAssembler() {
    return assembler;
  }

  /** @return The threadsToAssembly. */
  public static int getThreadsToAssembly() {
    return threadsToAssembly;
  }

  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------

  /**
   * @param pSolve A boolean.
   * @param pMethod A MethodSelector.
   * @param pProblem A ModelSelector.
   */
  public static void setSolveMethodProblem(boolean pSolve, MethodSelector pMethod, ModelSelector pProblem) {

    solve = pSolve;
    method = pMethod;
    problem = pProblem;

  }

  /** @param pMethod A MethodSelector. */
  public static void setMethod(MethodSelector pMethod) {

    method = pMethod;

  }

  /** @return The solve. */
  public static boolean getSolve() {
    return solve;
  }

  /** @return The method. */
  public static MethodSelector getMethod() {
    return method;
  }

  /** @return The problem. */
  public static ModelSelector getProblem() {
    return problem;
  }

  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------

  /**
   * @param pPrint A boolean.
   * @param pWrite A boolean.
   * @param pFolderWithModelParameters A boolean.
   * @param pFolderWithLoadParameters A boolean.
   */
  public static void setPrintAndWriteParameters(boolean pPrint, boolean pWrite, boolean pFolderWithModelParameters,
      boolean pFolderWithLoadParameters) {

    print = pPrint;
    write = pWrite;
    folderWithModelParameters = pFolderWithModelParameters;
    folderWithLoadParameters = pFolderWithLoadParameters;

  }

  /** @return The print. */
  public static boolean getPrint() {
    return print;
  }

  /** @return The write. */
  public static boolean getWrite() {
    return write;
  }

  /** @return The folderWithModelParameters. */
  public static boolean getFolderWithModelParameters() {
    return folderWithModelParameters;
  }

  /** @return The folderWithLoadParameters. */
  public static boolean getFolderWithLoadParameters() {
    return folderWithLoadParameters;
  }

  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------

  /**
   * @param pBoundaryElementsContinuity A BoundaryContinuity.
   * @param pBoundaryLambda A double.
   * @param pBoundaryDeltaTheta A double.
   * @param pDomainElementsContinuity A DomainContinuity.
   * @param pDomainLambda A double.
   */
  public static void setElementsContinuity(BoundaryContinuity pBoundaryElementsContinuity, double pBoundaryLambda,
      double pBoundaryDeltaTheta, DomainContinuity pDomainElementsContinuity, double pDomainLambda) {

    boundaryElementsContinuity = pBoundaryElementsContinuity;
    boundaryLambda = pBoundaryLambda;
    boundaryDeltaTheta = pBoundaryDeltaTheta;
    domainElementsContinuity = pDomainElementsContinuity;
    domainLambda = pDomainLambda;

  }

  /** @return The boundaryElementsContinuity. */
  public static BoundaryContinuity getBoundaryElementsContinuity() {
    return boundaryElementsContinuity;
  }

  /** @return The boundaryLambda. */
  public static double getBoundaryLambda() {
    return boundaryLambda;
  }

  /** @return The boundaryDeltaTheta. */
  public static double getBoundaryDeltaTheta() {
    return boundaryDeltaTheta;
  }

  /** @return The domainElementsContinuity. */
  public static DomainContinuity getDomainElementsContinuity() {
    return domainElementsContinuity;
  }

  /** @return The domainLambda. */
  public static double getDomainLambda() {
    return domainLambda;
  }

  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------

  /**
   * @param pShapeType1D A String.
   * @param pShapeType2D A String.
   * @param pShapeType3D A String.
   */
  public static void setElementsShapesTypes(String pShapeType1D, String pShapeType2D, String pShapeType3D) {

    shapeType1D = pShapeType1D;
    shapeType2D = pShapeType2D;
    shapeType3D = pShapeType3D;

  }

  /**
   * @param pElementsGeometry2D A ElementsGeometry2DSelector.
   * @param pElementsGeometry3D A ElementsGeometry3DSelector.
   */
  public static void setElementsGeometries(ElementsGeometry2DSelector pElementsGeometry2D,
      ElementsGeometry3DSelector pElementsGeometry3D) {

    elementsGeometry2D = pElementsGeometry2D;
    elementsGeometry3D = pElementsGeometry3D;

  }

  /**
   * @param pDomainDiscretization A boolean.
   * @param pAllowStrayNodes A boolean.
   */
  public static void setDomainDiscretization(boolean pDomainDiscretization, boolean pAllowStrayNodes) {

    domainDiscretization = pDomainDiscretization;
    allowStrayNodes = pAllowStrayNodes;

  }

  /**
   * @param pDomainDiscretization A boolean.
   * @param pProgressiveCellActivation A boolean.
   * @param pAllowStrayNodes A boolean.
   */
  public static void setDomainDiscretization(boolean pDomainDiscretization, boolean pProgressiveCellActivation,
      boolean pAllowStrayNodes) {

    domainDiscretization = pDomainDiscretization;
    progressiveCellActivation = pProgressiveCellActivation;
    allowStrayNodes = pAllowStrayNodes;

  }

  /** @return The shapeType1D. */
  public static String getShapeType1D() {
    return shapeType1D;
  }

  /** @return The shapeType2D. */
  public static String getShapeType2D() {
    return shapeType2D;
  }

  /** @return The shapeType3D. */
  public static String getShapeType3D() {
    return shapeType3D;
  }

  /** @return The elementsGeometry2D. */
  public static ElementsGeometry2DSelector getElementsGeometry2D() {
    return elementsGeometry2D;
  }

  /** @return The elementsGeometry3D. */
  public static ElementsGeometry3DSelector getElementsGeometry3D() {
    return elementsGeometry3D;
  }

  /** @return The domainDiscretization. */
  public static boolean getDomainDiscretization() {
    return domainDiscretization;
  }

  /** @return The progressiveCellActivation. */
  public static boolean getProgressiveCellActivation() {
    return progressiveCellActivation;
  }

  /** @return The allowStrayNodes. */
  public static boolean getAllowStrayNodes() {
    return allowStrayNodes;
  }

  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------

  /**
   * @param pInitial A int.
   * @param pFinal A int.
   * @param pStep A int.
   */
  public static void setDiscretizationFactors(int pInitial, int pFinal, int pStep) {

    discretizationFactorInitial = pInitial;
    discretizationFactorFinal = pFinal;
    discretizationFactorStep = pStep;

  }

  /**
   * @param pInitial A int.
   * @param pFinal A int.
   * @param pStep A int.
   */
  public static void setNumberOfSteps(int pInitial, int pFinal, int pStep) {

    numberOfStepsInitial = pInitial;
    numberOfStepsFinal = pFinal;
    numberOfStepsStep = pStep;

  }

  /**
   * @param pInitial A int.
   * @param pFinal A int.
   * @param pStep A int.
   */
  public static void setSizeFactors(int pInitial, int pFinal, int pStep) {

    sizeFactorInitial = pInitial;
    sizeFactorFinal = pFinal;
    sizeFactorStep = pStep;

  }

  /** @return The discretizationFactorInitial. */
  public static int getDiscretizationFactorInitial() {
    return discretizationFactorInitial;
  }

  /** @return The discretizationFactorFinal. */
  public static int getDiscretizationFactorFinal() {
    return discretizationFactorFinal;
  }

  /** @return The discretizationFactorStep. */
  public static int getDiscretizationFactorStep() {
    return discretizationFactorStep;
  }

  /** @return The numberOfStepsInitial. */
  public static int getNumberOfStepsInitial() {
    return numberOfStepsInitial;
  }

  /** @return The numberOfStepsFinal. */
  public static int getNumberOfStepsFinal() {
    return numberOfStepsFinal;
  }

  /** @return The numberOfStepsStep. */
  public static int getNumberOfStepsStep() {
    return numberOfStepsStep;
  }

  /** @return The sizeFactorInitial. */
  public static int getSizeFactorInitial() {
    return sizeFactorInitial;
  }

  /** @return The sizeFactorFinal. */
  public static int getSizeFactorFinal() {
    return sizeFactorFinal;
  }

  /** @return The sizeFactorStep. */
  public static int getSizeFactorStep() {
    return sizeFactorStep;
  }

  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------

  /**
   * @param pFirstBie A FirstBIESelector.
   * @param pFirstBieBoundaryFormulation A FirstBIEFormulation.
   * @param pFirstBieDomainFormulation A FirstBIEFormulation.
   */
  public static void setFirstBIEFormulations(FirstBIESelector pFirstBie,
      FirstBIEFormulation pFirstBieBoundaryFormulation, FirstBIEFormulation pFirstBieDomainFormulation) {

    firstBie = pFirstBie;
    firstBieBoundaryFormulation = pFirstBieBoundaryFormulation;
    firstBieDomainFormulation = pFirstBieDomainFormulation;

  }

  /**
   * @param pSecondBie A SecondBIESelector.
   * @param pSecondBieBoundaryFormulation A SecondBIEFormulation.
   * @param pSecondBieDomainFormulation A SecondBIEFormulation.
   */
  public static void setSecondBIEFormulations(SecondBIESelector pSecondBie,
      SecondBIEFormulation pSecondBieBoundaryFormulation, SecondBIEFormulation pSecondBieDomainFormulation) {

    secondBie = pSecondBie;
    secondBieBoundaryFormulation = pSecondBieBoundaryFormulation;
    secondBieDomainFormulation = pSecondBieDomainFormulation;

  }

  /** @param pNonLinearInitialField A String. */
  public static void setBIEsInitialField(String pNonLinearInitialField) {

    nonLinearInitialField = pNonLinearInitialField;

  }

  /** @return The firstBie. */
  public static FirstBIESelector getFirstBie() {
    return firstBie;
  }

  /** @return The firstBieBoundaryFormulation. */
  public static FirstBIEFormulation getFirstBieBoundaryFormulation() {
    return firstBieBoundaryFormulation;
  }

  /** @return The firstBieDomainFormulation. */
  public static FirstBIEFormulation getFirstBieDomainFormulation() {
    return firstBieDomainFormulation;
  }

  /** @return The secondBie. */
  public static SecondBIESelector getSecondBie() {
    return secondBie;
  }

  /** @return The secondBieBoundaryFormulation. */
  public static SecondBIEFormulation getSecondBieBoundaryFormulation() {
    return secondBieBoundaryFormulation;
  }

  /** @return The secondBieDomainFormulation. */
  public static SecondBIEFormulation getSecondBieDomainFormulation() {
    return secondBieDomainFormulation;
  }

  /** @return The nonLinearInitialField. */
  public static String getNonLinearInitialField() {
    return nonLinearInitialField;
  }

  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------

  /** */
  public enum MethodSelector {
    AUTO, BEM, FEM;
  }

  /** */
  public enum FirstBIEFormulation {
    C, ICPV, SR, NONE;
  }

  /** */
  public enum FirstBIESelector {
    SBIE, NONE;
  }

  /** */
  public enum SecondBIEFormulation {
    C, BR, SR, NONE;
  }

  /** */
  public enum SecondBIESelector {
    IVBIE, DIVBIE, NONE;
  }

  /** */
  public enum BoundaryContinuity {
    IMPOSE_CONTINUITY, IMPOSE_DISCONTINUITY, IMPOSE_DISCONTINUITY_ONLY_AT_CORNERS, AS_DEFINED_BY_MODEL;
  }

  /** */
  public enum DomainContinuity {
    IMPOSE_CONTINUITY, IMPOSE_DISCONTINUITY, IMPOSE_DISCONTINUITY_ONLY_AT_BOUNDARIES, IMPOSE_DISCONTINUITY_ONLY_IN_DOMAIN, AS_DEFINED_BY_MODEL;
  }

  /** */
  public enum ElementsGeometry2DSelector {
    TRIANGULAR, QUADRILATERAL, NONE;
  }

  /** */
  public enum ElementsGeometry3DSelector {
    NONE;
  }

  /** */
  public enum AssemblerSelector {

    EXPLICIT, IMPLICIT, IMPLICITR;

    /** @return A BemAssembler. */
    public static BemAssembler create() {

      if (Solver.getBemAssembler().equals(EXPLICIT)) {
        return new BemExplicit();
      }
      if (Solver.getBemAssembler().equals(IMPLICIT)) {
        return new BemImplicit(new BemImplicitAdapterStandard());
      }
      if (Solver.getBemAssembler().equals(IMPLICITR)) {
        return new BemImplicit(new BemImplicitAdapterMukherjee());
      }

      System.out.print("\n\nUndefined BemAssembler. \n\n");
      throw new UnsupportedOperationException();

    }

  }

  /** */
  public enum ModelSelector {

    // ---------------
    // ----- FEM -----
    // ---------------

    // - 2D Elasticity

    FEM_PERFORATED_STRIP_4, FEM_CIRCULAR_NOTCHED_STRIP_4, FEM_THREE_POINT_BENDING_2, FEM_THREE_POINT_BENDING_TYPE1, FEM_THREE_POINT_BENDING_TYPE2, FEM_THREE_POINT_BENDING_TYPE3, FEM_FOUR_POINT_BENDING_TYPE1, FEM_PRESSURIZED_CYLINDER_4, FEM_TENSION_TEST_SPECIMEN_4, FEM_RECTANGULAR_STRIP_1, FEM_RECTANGULAR_STRIP_2, FEM_RECTANGULAR_STRIP_4, FEM_DAMAGED_BEAM, FEM_3_POINT_BENDING_NOTCHED_BEAM,

    // ---------------
    // ----- BEM -----
    // ---------------

    // - Plates

    BEM_REISSNER_RECTANGULAR_PLATE, BEM_REISSNER_PSEUDOMUSHROOM_PLATEI, BEM_REISSNER_PSEUDOMUSHROOM_PLATEII, BEM_REISSNER_PSEUDOMUSHROOM_PLATEIII, BEM_REISSNER_PSEUDOMUSHROOM_PLATEIV,

    // - 2D Potential

    BEM_POTENTIAL_RECTANGULAR_STRIP,

    // - 3D Potential

    BEM_POTENTIAL_3D_BAR,

    // - 2D Elasticity

    BEM_PERFORATED_STRIP_1, BEM_PERFORATED_STRIP_2_DOMAIN_TYPE_I, BEM_PERFORATED_STRIP_2_DOMAIN_TYPE_II, BEM_PERFORATED_STRIP_4, BEM_RECTANGULAR_STRIP_1, BEM_RECTANGULAR_STRIP_2, BEM_RECTANGULAR_STRIP_4, BEM_DAMAGED_BEAM, BEM_PRESSURIZED_CYLINDER_4, BEM_STRIP_MULTIPLE_HOLES_4, BEM_VNOTCHED_STRIP_2, BEM_MODELVI, BEM_MODELIX, BEM_TENSION_TEST_SPECIMEN_4, BEM_TWO_NOTCHED_STRIP, BEM_TWO_NOTCHED_STRIP_2, BEM_CRACK_OPENING_TYPE_I, BEM_RECTANGULAR_NOTCHED_STRIP, BEM_3_POINT_BENDING_NOTCHED_BEAM, BEM_CSDA_EX00, BEM_CSDA_EX01, BEM_CSDA_EX02, BEM_CSDA_EX03, BEM_CSDA_EX04, BEM_CSDA_EX05, BEM_CSDA_EX06,

    // - 2D Elasticity Infinite Domain

    BEM_I_TUNNEL1, BEM_I_CIRCULAR_TUNNEL, BEM_I_CIRCULAR_TUNNEL_4, BEM_I_CIRCULAR_TUNNEL_REGIONSWELLING,

    // - 3D Elasticity

    BEM_3D_RECTANGULAR_STRIP_8, BEM_3D_PERFORATED_STRIP_8, BEM_3D_PRESSURIZED_CYLINDER_4,

  }

}