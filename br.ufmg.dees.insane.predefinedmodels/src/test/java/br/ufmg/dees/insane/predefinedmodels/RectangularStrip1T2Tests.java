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

package br.ufmg.dees.insane.predefinedmodels;

import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.bemmodel.integration.BemIntegrationCriterionBeer;
import br.ufmg.dees.insane.model.bemmodel.integration.BemRegularIntegrator;
import br.ufmg.dees.insane.model.bemmodel.integration.Strongly2D3DGaoDavies;
import br.ufmg.dees.insane.model.bemmodel.integration.Weakly1DHuang;
import br.ufmg.dees.insane.model.bemmodel.integration.Weakly2D3DLachatWatson;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.AssemblerSelector;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.BoundaryContinuity;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.DomainContinuity;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.ElementsGeometry2DSelector;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.ElementsGeometry3DSelector;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.FirstBIEFormulation;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.FirstBIESelector;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.MethodSelector;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.ModelSelector;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.SecondBIEFormulation;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.SecondBIESelector;
import br.ufmg.dees.insane.predefinedmodels.modelsbem.BEM_RectangularStrip1;
import br.ufmg.dees.insane.predefinedmodels.modelsbem.BEM_RectangularStrip1.RectangularStripLoads;
import br.ufmg.dees.insane.predefinedmodels.selectors.AnalysisSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.ConstitutiveModelSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.ShapeTypeSelector;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import junit.framework.TestCase;

import org.junit.Ignore;

/**
 * A test for the preDefinedModels RectangularStrip1 problem with PURE BENDING
 * boundary conditions. This class tests and compares the results obtained by
 * prescription of: boundary traction, boundary displacements, stress field and
 * strain field. ONLY quadratic elements are used. ONLY continuous boundary and
 * DISCONTINUOUS domain elements.
 * 
 * @since September 2014
 */
@Ignore
public class RectangularStrip1T2Tests extends TestCase {

  private static double tol = 1E-8;
  private static boolean printComparisons = true;

  @Override
  public void setUp() {

    Solver.setPrintAndWriteParameters(false, false, false, false);

    Solver.setDiscretizationFactors(1, 1, 1);
    Solver.setSizeFactors(1, 1, 1);
    Solver.setNumberOfSteps(1, 1, 1);

    Solver.setDomainDiscretization(true, false);

    Solver.setElementsContinuity(BoundaryContinuity.IMPOSE_CONTINUITY, 1.0, Math.PI,
        DomainContinuity.IMPOSE_DISCONTINUITY_ONLY_AT_BOUNDARIES, 0.6);

    Solver.setMaterialType(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC,
        ConstitutiveModelSelector.CM_LINEAR_ELASTIC);
    Solver.setAnalysisTypeAndParameters(AnalysisSelector.STEADY_STATE,
        IterativeStrategySelector.NONE, 0, 1E-8, 1, false);
    Solver.setToleranceControlParameters(false, 0, 0, 0);

    Solver.setElementsShapesTypes(ShapeTypeSelector.QUADRATIC, ShapeTypeSelector.QUADRATIC,
        ShapeTypeSelector.NONE);
    Solver.setElementsGeometries(ElementsGeometry2DSelector.QUADRILATERAL,
        ElementsGeometry3DSelector.NONE);

    Solver.setSolveMethodProblem(true, MethodSelector.BEM, ModelSelector.BEM_RECTANGULAR_STRIP_1);

    // -------------------------------------------------------------------------------

    BEM_RectangularStrip1.setModelMaterialParameters(1000000., 0.2, null);
    BEM_RectangularStrip1.setModelDimensionsParameters(3000., 1000.);
    BEM_RectangularStrip1.setModelDircretizationParameters(3, 1);
    BEM_RectangularStrip1.setModelDispCtrlParameters(0, 0, 0);

    // -------------------------------------------------------------------------------

    BemRegularIntegrator.setSubdivisionFactor(1);

    BemIntegrationCriterionBeer.setNumberOfGaussPointsWhenVeryClose(16);
    BemIntegrationCriterionBeer.setNumberOfGaussPointsWhenClose(8);
    BemIntegrationCriterionBeer.setNumberOfGaussPointsWhenDistant(4);

    Weakly1DHuang.setNumberOfGaussPointsRegularPart(25);
    Weakly1DHuang.setNumberOfGaussPointsLogarithmicPart(12);

    Weakly2D3DLachatWatson.setNumberOfGaussPointsWeaklySingPart(20);
    Strongly2D3DGaoDavies.setNumberOfGaussPointsWeaklySingPart(20);
    Strongly2D3DGaoDavies.setNumberOfGaussPointsStronglySingPart(24);

    // -------------------------------------------------------------------------------

  }

  /**  */
  public void testPrescribedTraction() {
    BEMTestsAuxiliaryClass.printTestHeader(printComparisons,
        (Thread.currentThread().getStackTrace())[1].getMethodName());
    BEM_RectangularStrip1.setModelLoadParameters(RectangularStripLoads.PURE_BENDING_I, 1000.);
    executeAndCheckNodesSolutionsTypeI();
  }

  /**  */
  public void testPrescribedDisplacement() {
    BEMTestsAuxiliaryClass.printTestHeader(printComparisons,
        (Thread.currentThread().getStackTrace())[1].getMethodName());
    BEM_RectangularStrip1.setModelLoadParameters(RectangularStripLoads.PURE_BENDING_II, 1000.);
    executeAndCheckNodesSolutionsTypeI();
  }

  /**  */
  public void testPrescribedStressField() {
    BEMTestsAuxiliaryClass.printTestHeader(printComparisons,
        (Thread.currentThread().getStackTrace())[1].getMethodName());
    BEM_RectangularStrip1.setModelLoadParameters(RectangularStripLoads.PURE_BENDING_III, 1000.);
    executeAndCheckNodesSolutionsTypeII();
  }

  /**  */
  public void testPrescribedStrainField() {
    BEMTestsAuxiliaryClass.printTestHeader(printComparisons,
        (Thread.currentThread().getStackTrace())[1].getMethodName());
    BEM_RectangularStrip1.setModelLoadParameters(RectangularStripLoads.PURE_BENDING_IV, 1000.);
    executeAndCheckNodesSolutionsTypeII();
  }

  /**  */
  private static void executeAndCheckNodesSolutionsTypeI() {

    for (AssemblerSelector pAssembler : AssemblerSelector.values()) {
      if (pAssembler == AssemblerSelector.EXPLICIT || pAssembler == AssemblerSelector.IMPLICIT) {

        for (FirstBIESelector pFirstBie : FirstBIESelector.values()) {
          if (pFirstBie == FirstBIESelector.SBIE) {

            for (FirstBIEFormulation pFirstBieBoundaryFormulation : FirstBIEFormulation.values()) {
              if (pFirstBieBoundaryFormulation == FirstBIEFormulation.C
                  || pFirstBieBoundaryFormulation == FirstBIEFormulation.ICPV
                  || pFirstBieBoundaryFormulation == FirstBIEFormulation.SR) {

                for (FirstBIEFormulation pFirstBieDomainFormulation : FirstBIEFormulation
                    .values()) {
                  if (pFirstBieDomainFormulation == FirstBIEFormulation.C
                      || pFirstBieDomainFormulation == FirstBIEFormulation.SR) {

                    for (SecondBIESelector pSecondBie : SecondBIESelector.values()) {
                      if (pSecondBie == SecondBIESelector.IVBIE
                          || pSecondBie == SecondBIESelector.DIVBIE) {

                        for (SecondBIEFormulation pSecondBieBoundaryFormulation : SecondBIEFormulation
                            .values()) {
                          if (pSecondBieBoundaryFormulation == SecondBIEFormulation.NONE) {

                            for (SecondBIEFormulation pSecondBieDomainFormulation : SecondBIEFormulation
                                .values()) {
                              if (pSecondBieDomainFormulation == SecondBIEFormulation.C) {

                                Solver.setBemAssembler(pAssembler, 4);
                                Solver.setFirstBIEFormulations(pFirstBie,
                                    pFirstBieBoundaryFormulation, pFirstBieDomainFormulation);
                                Solver.setSecondBIEFormulations(pSecondBie,
                                    pSecondBieBoundaryFormulation, pSecondBieDomainFormulation);

                                Solver.execute();

                                IVector displacementBoundarySol = Solver.getCurrentBemAnalysis()
                                    .getBemModel().getBoundaryDisplacementFromNodes();
                                IVector displacementDomainSol = Solver.getCurrentBemAnalysis()
                                    .getBemModel()
                                    .getInternalDisplacementSolutionFromNodesAsVector();
                                IVector tractionSol = Solver.getCurrentBemAnalysis().getBemModel()
                                    .getBoundaryTractionFromElmentNodes();
                                IVector stressSol = Solver.getCurrentBemAnalysis().getBemModel()
                                    .getSecondVariableFromActiveInitialFieldNodes(
                                        Degeneration.DIVAR);
                                IVector strainSol = Solver.getCurrentBemAnalysis().getBemModel()
                                    .getSecondVariableFromActiveInitialFieldNodes(
                                        Degeneration.IVAR);

                                if (printComparisons) {
                                  System.out.println(
                                      Solver.getCurrentBemAnalysis().getBemModel().getLabel()
                                          + "\t");
                                }

                                BEMTestsAuxiliaryClass.compareTwoVectors(
                                    displacementBoundarySolutionVector, displacementBoundarySol,
                                    tol, printComparisons);
                                BEMTestsAuxiliaryClass.compareTwoVectors(
                                    displacementDomainSolutionVector, displacementDomainSol, tol,
                                    printComparisons);
                                BEMTestsAuxiliaryClass.compareTwoVectors(tractionSolutionVector,
                                    tractionSol, tol, printComparisons);
                                BEMTestsAuxiliaryClass.compareTwoVectors(stressSolutionVector,
                                    stressSol, tol, printComparisons);
                                BEMTestsAuxiliaryClass.compareTwoVectors(strainSolutionVector,
                                    strainSol, tol, printComparisons);

                                if (printComparisons) {
                                  System.out.println();
                                }

                              }
                            }
                          }
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  /**  */
  private static void executeAndCheckNodesSolutionsTypeII() {

    for (AssemblerSelector pAssembler : AssemblerSelector.values()) {
      if (pAssembler == AssemblerSelector.EXPLICIT || pAssembler == AssemblerSelector.IMPLICIT) {

        for (FirstBIESelector pFirstBie : FirstBIESelector.values()) {
          if (pFirstBie == FirstBIESelector.SBIE) {

            for (FirstBIEFormulation pFirstBieBoundaryFormulation : FirstBIEFormulation.values()) {
              if (pFirstBieBoundaryFormulation == FirstBIEFormulation.C
                  || pFirstBieBoundaryFormulation == FirstBIEFormulation.ICPV
                  || pFirstBieBoundaryFormulation == FirstBIEFormulation.SR) {

                for (FirstBIEFormulation pFirstBieDomainFormulation : FirstBIEFormulation
                    .values()) {
                  if (pFirstBieDomainFormulation == FirstBIEFormulation.C
                      || pFirstBieDomainFormulation == FirstBIEFormulation.SR) {

                    for (SecondBIESelector pSecondBie : SecondBIESelector.values()) {
                      if (pSecondBie == SecondBIESelector.IVBIE
                          || pSecondBie == SecondBIESelector.DIVBIE) {

                        for (SecondBIEFormulation pSecondBieBoundaryFormulation : SecondBIEFormulation
                            .values()) {
                          if (pSecondBieBoundaryFormulation == SecondBIEFormulation.NONE) {

                            for (SecondBIEFormulation pSecondBieDomainFormulation : SecondBIEFormulation
                                .values()) {
                              if (pSecondBieDomainFormulation == SecondBIEFormulation.C) {

                                Solver.setBemAssembler(pAssembler, 4);
                                Solver.setFirstBIEFormulations(pFirstBie,
                                    pFirstBieBoundaryFormulation, pFirstBieDomainFormulation);
                                Solver.setSecondBIEFormulations(pSecondBie,
                                    pSecondBieBoundaryFormulation, pSecondBieDomainFormulation);

                                Solver.execute();

                                IVector displacementBoundarySol = Solver.getCurrentBemAnalysis()
                                    .getBemModel().getBoundaryDisplacementFromNodes();
                                IVector displacementDomainSol = Solver.getCurrentBemAnalysis()
                                    .getBemModel()
                                    .getInternalDisplacementSolutionFromNodesAsVector();
                                IVector stressSol = Solver.getCurrentBemAnalysis().getBemModel()
                                    .getSecondVariableFromActiveInitialFieldNodes(
                                        Degeneration.DIVAR);
                                IVector strainSol = Solver.getCurrentBemAnalysis().getBemModel()
                                    .getSecondVariableFromActiveInitialFieldNodes(
                                        Degeneration.IVAR);

                                if (printComparisons) {
                                  System.out.println(
                                      Solver.getCurrentBemAnalysis().getBemModel().getLabel()
                                          + "\t");
                                }

                                BEMTestsAuxiliaryClass.compareTwoVectors(
                                    displacementBoundarySolutionVector, displacementBoundarySol,
                                    tol, printComparisons);
                                BEMTestsAuxiliaryClass.compareTwoVectors(
                                    displacementDomainSolutionVector, displacementDomainSol, tol,
                                    printComparisons);
                                BEMTestsAuxiliaryClass.compareTwoVectors(stressSolutionVector,
                                    stressSol, tol, printComparisons);
                                BEMTestsAuxiliaryClass.compareTwoVectors(strainSolutionVector,
                                    strainSol, tol, printComparisons);

                                if (printComparisons) {
                                  System.out.println();
                                }

                              }
                            }
                          }
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  // --------------------------------------------------------------------------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------------------------------------------------------------------------

  private static IVector displacementBoundarySolutionVector = new IVector(
      new double[] { -1.5000, +0.0500, +0.0000, -2.2000, +1.5000, +0.0500, +0.0000, +0.0000,
          -1.5000, +0.0500, +0.0000, -2.2000, +1.5000, +0.0500, +0.0000, +0.0000, +0.7500, +0.0125,
          -0.7500, +0.0125, -1.2500, -0.6375, -1.0000, -1.2000, -0.7500, -1.6375, -0.5000, -1.9500,
          -0.2500, -2.1375, +0.2500, -2.1375, +0.5000, -1.9500, +0.7500, -1.6375, +1.0000, -1.2000,
          +1.2500, -0.6375, +0.7500, +0.0125, -0.7500, +0.0125, -1.2500, -0.6375, -1.0000, -1.2000,
          -0.7500, -1.6375, -0.5000, -1.9500, -0.2500, -2.1375, +0.2500, -2.1375, +0.5000, -1.9500,
          +0.7500, -1.6375, +1.0000, -1.2000, +1.2500, -0.6375 });

  private static IVector displacementDomainSolutionVector = new IVector(
      new double[] { +0.0000, -2.2500, +0.0000, -0.6875, +0.0000, -1.2500, +0.0000, -1.6875,
          +0.0000, -2.0000, +0.0000, -2.1875, +0.0000, -2.1875, +0.0000, -2.0000, +0.0000, -1.6875,
          +0.0000, -1.2500, +0.0000, -0.6875, +0.0000, -2.2375, +0.0000, -2.2375, -0.5000, -1.2375,
          -0.2500, -1.9875, +0.2500, -1.9875, +0.5000, -1.2375, +0.5000, -1.2375, +0.2500, -1.9875,
          -0.2500, -1.9875, -0.5000, -1.2375, -1.1200, -0.2580, -0.8000, -1.2180, +0.0000, -0.2900,
          -1.0000, -0.6555, -0.7000, -0.2775, -0.4000, -1.9680, -0.6000, -1.6555, +0.0000, -2.2180,
          -0.2000, -2.1555, +0.4000, -1.9680, +0.2000, -2.1555, +0.8000, -1.2180, +0.6000, -1.6555,
          +1.1200, -0.2580, +0.0000, -0.2900, +1.0000, -0.6555, +0.7000, -0.2775, +0.8000, -1.2180,
          +1.1200, -0.2580, +1.0000, -0.6555, +0.7000, -0.2775, +0.4000, -1.9680, +0.6000, -1.6555,
          +0.0000, -2.2180, +0.2000, -2.1555, -0.4000, -1.9680, -0.2000, -2.1555, -0.8000, -1.2180,
          -0.6000, -1.6555, -1.1200, -0.2580, -0.7000, -0.2775, -1.0000, -0.6555 });

  private static IVector tractionSolutionVector = new IVector(
      new double[] { +1E+3, +0E+0, +0E+0, +0E+0, +5E+2, +0E+0, +0E+0, +0E+0, -1E+3, +0E+0, -5E+2,
          +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0,
          +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0,
          +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +1E+3, +0E+0,
          +0E+0, +0E+0, +5E+2, +0E+0, +0E+0, +0E+0, -1E+3, +0E+0, -5E+2, +0E+0, +0E+0, +0E+0, +0E+0,
          +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0,
          +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0,
          +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0 });

  private static IVector stressSolutionVector = new IVector(new double[] { +0E+0, +0E+0, +0E+0,
      +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0,
      +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0,
      +0E+0, +0E+0, +0E+0, +0E+0, +5E+2, +0E+0, +0E+0, -5E+2, +0E+0, +0E+0, +5E+2, +0E+0, +0E+0,
      +5E+2, +0E+0, +0E+0, +5E+2, +0E+0, +0E+0, +5E+2, +0E+0, +0E+0, -5E+2, +0E+0, +0E+0, -5E+2,
      +0E+0, +0E+0, -5E+2, +0E+0, +0E+0, -5E+2, +0E+0, +0E+0, +8E+2, +0E+0, +0E+0, +8E+2, +0E+0,
      +0E+0, +0E+0, +0E+0, +0E+0, +8E+2, +0E+0, +0E+0, +5E+2, +0E+0, +0E+0, +8E+2, +0E+0, +0E+0,
      +8E+2, +0E+0, +0E+0, +8E+2, +0E+0, +0E+0, +8E+2, +0E+0, +0E+0, +8E+2, +0E+0, +0E+0, +8E+2,
      +0E+0, +0E+0, +8E+2, +0E+0, +0E+0, +8E+2, +0E+0, +0E+0, +8E+2, +0E+0, +0E+0, +0E+0, +0E+0,
      +0E+0, +8E+2, +0E+0, +0E+0, +5E+2, +0E+0, +0E+0, -8E+2, +0E+0, +0E+0, -8E+2, +0E+0, +0E+0,
      -8E+2, +0E+0, +0E+0, -5E+2, +0E+0, +0E+0, -8E+2, +0E+0, +0E+0, -8E+2, +0E+0, +0E+0, -8E+2,
      +0E+0, +0E+0, -8E+2, +0E+0, +0E+0, -8E+2, +0E+0, +0E+0, -8E+2, +0E+0, +0E+0, -8E+2, +0E+0,
      +0E+0, -8E+2, +0E+0, +0E+0, -8E+2, +0E+0, +0E+0, -5E+2, +0E+0, +0E+0, -8E+2, +0E+0, +0E+0 });

  private static IVector strainSolutionVector = new IVector(new double[] { +0.0E+0, +0.0E+0,
      +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0,
      +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0,
      +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0,
      +0.0E+0, +5.0E-4, -1.0E-4, +0.0E+0, -5.0E-4, +1.0E-4, +0.0E+0, +5.0E-4, -1.0E-4, +0.0E+0,
      +5.0E-4, -1.0E-4, +0.0E+0, +5.0E-4, -1.0E-4, +0.0E+0, +5.0E-4, -1.0E-4, +0.0E+0, -5.0E-4,
      +1.0E-4, +0.0E+0, -5.0E-4, +1.0E-4, +0.0E+0, -5.0E-4, +1.0E-4, +0.0E+0, -5.0E-4, +1.0E-4,
      +0.0E+0, +8.0E-4, -1.6E-4, +0.0E+0, +8.0E-4, -1.6E-4, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0,
      +8.0E-4, -1.6E-4, +0.0E+0, +5.0E-4, -1.0E-4, +0.0E+0, +8.0E-4, -1.6E-4, +0.0E+0, +8.0E-4,
      -1.6E-4, +0.0E+0, +8.0E-4, -1.6E-4, +0.0E+0, +8.0E-4, -1.6E-4, +0.0E+0, +8.0E-4, -1.6E-4,
      +0.0E+0, +8.0E-4, -1.6E-4, +0.0E+0, +8.0E-4, -1.6E-4, +0.0E+0, +8.0E-4, -1.6E-4, +0.0E+0,
      +8.0E-4, -1.6E-4, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +8.0E-4, -1.6E-4, +0.0E+0, +5.0E-4,
      -1.0E-4, +0.0E+0, -8.0E-4, +1.6E-4, +0.0E+0, -8.0E-4, +1.6E-4, +0.0E+0, -8.0E-4, +1.6E-4,
      +0.0E+0, -5.0E-4, +1.0E-4, +0.0E+0, -8.0E-4, +1.6E-4, +0.0E+0, -8.0E-4, +1.6E-4, +0.0E+0,
      -8.0E-4, +1.6E-4, +0.0E+0, -8.0E-4, +1.6E-4, +0.0E+0, -8.0E-4, +1.6E-4, +0.0E+0, -8.0E-4,
      +1.6E-4, +0.0E+0, -8.0E-4, +1.6E-4, +0.0E+0, -8.0E-4, +1.6E-4, +0.0E+0, -8.0E-4, +1.6E-4,
      +0.0E+0, -5.0E-4, +1.0E-4, +0.0E+0, -8.0E-4, +1.6E-4, +0.0E+0 });

}