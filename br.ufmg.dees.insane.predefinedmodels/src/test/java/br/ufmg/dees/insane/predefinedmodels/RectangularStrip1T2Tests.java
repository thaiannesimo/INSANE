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

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.bemmodel.integration.BemIntegrationCriterionBeer;
import br.ufmg.dees.insane.model.bemmodel.integration.BemRegularIntegrator;
import br.ufmg.dees.insane.model.bemmodel.integration.Strongly2D3DGaoDavies;
import br.ufmg.dees.insane.model.bemmodel.integration.Weakly1DHuang;
import br.ufmg.dees.insane.model.bemmodel.integration.Weakly2D3DLachatWatson;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel.AssemblerSelector;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel.BoundaryContinuity;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel.DomainContinuity;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel.ElementsGeometry2DSelector;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel.ElementsGeometry3DSelector;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel.FirstBieFormulation;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel.FirstBieSelector;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel.MethodSelector;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel.ModelSelector;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel.SecondBieFormulation;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel.SecondBieSelector;
import br.ufmg.dees.insane.predefinedmodels.modelsbem.BemRectangularStrip1;
import br.ufmg.dees.insane.predefinedmodels.modelsbem.BemRectangularStrip1.RectangularStripLoads;
import br.ufmg.dees.insane.predefinedmodels.selectors.AnalysisSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.ConstitutiveModelSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.ShapeTypeSelector;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import junit.framework.TestCase;

import org.junit.Ignore;

/**
 * A test for the preDefinedModels RectangularStrip1 problem with PURE BENDING boundary conditions. This class tests and
 * compares the results obtained by prescription of: boundary traction, boundary displacements, stress field and strain
 * field. ONLY quadratic elements are used. ONLY continuous boundary and DISCONTINUOUS domain elements.
 * @since September 2014
 */
@Ignore
public class RectangularStrip1T2Tests extends TestCase {

  private static double tol = 1E-8;
  private static boolean printComparisons = true;

  @Override
  public void setUp() {

    SolverPreDefinedModel.setPrintAndWriteParameters(false, false, false, false);

    SolverPreDefinedModel.setDiscretizationFactors(1, 1, 1);
    SolverPreDefinedModel.setSizeFactors(1, 1, 1);
    SolverPreDefinedModel.setNumberOfSteps(1, 1, 1);

    SolverPreDefinedModel.setDomainDiscretization(true, false);

    SolverPreDefinedModel.setElementsContinuity(BoundaryContinuity.IMPOSE_CONTINUITY, 1.0, Math.PI, DomainContinuity.IMPOSE_DISCONTINUITY_ONLY_AT_BOUNDARIES, 0.6);

    SolverPreDefinedModel.setMaterialType(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC, ConstitutiveModelSelector.CM_LINEAR_ELASTIC);
    SolverPreDefinedModel.setAnalysisTypeAndParameters(AnalysisSelector.STEADY_STATE, IterativeStrategySelector.NONE, 0, 1E-8, 1, false);
    SolverPreDefinedModel.setToleranceControlParameters(false, 0, 0, 0);

    SolverPreDefinedModel.setElementsShapesTypes(ShapeTypeSelector.QUADRATIC, ShapeTypeSelector.QUADRATIC, ShapeTypeSelector.NONE);
    SolverPreDefinedModel.setElementsGeometries(ElementsGeometry2DSelector.QUADRILATERAL, ElementsGeometry3DSelector.NONE);

    SolverPreDefinedModel.setSolveMethodProblem(true, MethodSelector.BEM, ModelSelector.BEM_RECTANGULAR_STRIP_1);

    // -------------------------------------------------------------------------------

    BemRectangularStrip1.setModelMaterialParameters(1000000., 0.2, null);
    BemRectangularStrip1.setModelDimensionsParameters(3000., 1000.);
    BemRectangularStrip1.setModelDircretizationParameters(3, 1);
    BemRectangularStrip1.setModelDispCtrlParameters(0, 0, 0);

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

  /**
   * testPrescribedTraction.
   **/
  public void testPrescribedTraction() {
    BemTestsAuxiliaryClass.printTestHeader(printComparisons, (Thread.currentThread().getStackTrace())[1].getMethodName());
    BemRectangularStrip1.setModelLoadParameters(RectangularStripLoads.PURE_BENDING_I, 1000.);
    executeAndCheckNodesSolutionsType1();
  }

  /**
   * testPrescribedDisplacement.
   */
  public void testPrescribedDisplacement() {
    BemTestsAuxiliaryClass.printTestHeader(printComparisons, (Thread.currentThread().getStackTrace())[1].getMethodName());
    BemRectangularStrip1.setModelLoadParameters(RectangularStripLoads.PURE_BENDING_II, 1000.);
    executeAndCheckNodesSolutionsType1();
  }

  /**
   * testPrescribedStressField.
   */
  public void testPrescribedStressField() {
    BemTestsAuxiliaryClass.printTestHeader(printComparisons, (Thread.currentThread().getStackTrace())[1].getMethodName());
    BemRectangularStrip1.setModelLoadParameters(RectangularStripLoads.PURE_BENDING_III, 1000.);
    executeAndCheckNodesSolutionsType2();
  }

  /**
   * testPrescribedStrainField.
   */
  public void testPrescribedStrainField() {
    BemTestsAuxiliaryClass.printTestHeader(printComparisons, (Thread.currentThread().getStackTrace())[1].getMethodName());
    BemRectangularStrip1.setModelLoadParameters(RectangularStripLoads.PURE_BENDING_IV, 1000.);
    executeAndCheckNodesSolutionsType2();
  }

  /**
   * executeAndCheckNodesSolutionsType1.
   */
  private static void executeAndCheckNodesSolutionsType1() {

    for (AssemblerSelector pAssembler : AssemblerSelector.values()) {
      if (pAssembler == AssemblerSelector.EXPLICIT || pAssembler == AssemblerSelector.IMPLICIT) {

        for (FirstBieSelector pFirstBie : FirstBieSelector.values()) {
          if (pFirstBie == FirstBieSelector.SBIE) {

            for (FirstBieFormulation pFirstBieBoundaryFormulation : FirstBieFormulation.values()) {
              if (pFirstBieBoundaryFormulation == FirstBieFormulation.C || pFirstBieBoundaryFormulation == FirstBieFormulation.ICPV || pFirstBieBoundaryFormulation == FirstBieFormulation.SR) {

                for (FirstBieFormulation pFirstBieDomainFormulation : FirstBieFormulation.values()) {
                  if (pFirstBieDomainFormulation == FirstBieFormulation.C || pFirstBieDomainFormulation == FirstBieFormulation.SR) {

                    for (SecondBieSelector pSecondBie : SecondBieSelector.values()) {
                      if (pSecondBie == SecondBieSelector.IVBIE || pSecondBie == SecondBieSelector.DIVBIE) {

                        for (SecondBieFormulation pSecondBieBoundaryFormulation : SecondBieFormulation.values()) {
                          if (pSecondBieBoundaryFormulation == SecondBieFormulation.NONE) {

                            for (SecondBieFormulation pSecondBieDomainFormulation : SecondBieFormulation.values()) {
                              if (pSecondBieDomainFormulation == SecondBieFormulation.C) {

                                SolverPreDefinedModel.setBemAssembler(pAssembler, 4);
                                SolverPreDefinedModel.setFirstBieFormulations(pFirstBie, pFirstBieBoundaryFormulation, pFirstBieDomainFormulation);
                                SolverPreDefinedModel.setSecondBieFormulations(pSecondBie, pSecondBieBoundaryFormulation, pSecondBieDomainFormulation);

                                SolverPreDefinedModel.execute();

                                if (printComparisons) {
                                  System.out.println(SolverPreDefinedModel.getCurrentBemAnalysis().getBemModel().getLabel() + "\t");
                                }

                                IVector displacementBoundarySol = SolverPreDefinedModel.getCurrentBemAnalysis().getBemModel().getBoundaryDisplacementFromNodes();
                                BemTestsAuxiliaryClass.compareTwoVectors(displacementBoundarySolutionVector, displacementBoundarySol, tol, printComparisons);

                                IVector displacementDomainSol = SolverPreDefinedModel.getCurrentBemAnalysis().getBemModel().getInternalDisplacementSolutionFromNodesAsVector();
                                BemTestsAuxiliaryClass.compareTwoVectors(displacementDomainSolutionVector, displacementDomainSol, tol, printComparisons);

                                IVector tractionSol = SolverPreDefinedModel.getCurrentBemAnalysis().getBemModel().getBoundaryTractionFromElmentNodes();
                                BemTestsAuxiliaryClass.compareTwoVectors(tractionSolutionVector, tractionSol, tol, printComparisons);
                                
                                IVector stressSol = SolverPreDefinedModel.getCurrentBemAnalysis().getBemModel().getSecondVariableFromActiveInitialFieldNodes(Degeneration.DIVAR);
                                BemTestsAuxiliaryClass.compareTwoVectors(stressSolutionVector, stressSol, tol, printComparisons);
                                
                                IVector strainSol = SolverPreDefinedModel.getCurrentBemAnalysis().getBemModel().getSecondVariableFromActiveInitialFieldNodes(Degeneration.IVAR);
                                BemTestsAuxiliaryClass.compareTwoVectors(strainSolutionVector, strainSol, tol, printComparisons);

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

  /**
   * executeAndCheckNodesSolutionsType2.
   */
  private static void executeAndCheckNodesSolutionsType2() {

    for (AssemblerSelector pAssembler : AssemblerSelector.values()) {
      if (pAssembler == AssemblerSelector.EXPLICIT || pAssembler == AssemblerSelector.IMPLICIT) {

        for (FirstBieSelector pFirstBie : FirstBieSelector.values()) {
          if (pFirstBie == FirstBieSelector.SBIE) {

            for (FirstBieFormulation pFirstBieBoundaryFormulation : FirstBieFormulation.values()) {
              if (pFirstBieBoundaryFormulation == FirstBieFormulation.C || pFirstBieBoundaryFormulation == FirstBieFormulation.ICPV || pFirstBieBoundaryFormulation == FirstBieFormulation.SR) {

                for (FirstBieFormulation pFirstBieDomainFormulation : FirstBieFormulation.values()) {
                  if (pFirstBieDomainFormulation == FirstBieFormulation.C || pFirstBieDomainFormulation == FirstBieFormulation.SR) {

                    for (SecondBieSelector pSecondBie : SecondBieSelector.values()) {
                      if (pSecondBie == SecondBieSelector.IVBIE || pSecondBie == SecondBieSelector.DIVBIE) {

                        for (SecondBieFormulation pSecondBieBoundaryFormulation : SecondBieFormulation.values()) {
                          if (pSecondBieBoundaryFormulation == SecondBieFormulation.NONE) {

                            for (SecondBieFormulation pSecondBieDomainFormulation : SecondBieFormulation.values()) {
                              if (pSecondBieDomainFormulation == SecondBieFormulation.C) {

                                SolverPreDefinedModel.setBemAssembler(pAssembler, 4);
                                SolverPreDefinedModel.setFirstBieFormulations(pFirstBie, pFirstBieBoundaryFormulation, pFirstBieDomainFormulation);
                                SolverPreDefinedModel.setSecondBieFormulations(pSecondBie, pSecondBieBoundaryFormulation, pSecondBieDomainFormulation);

                                SolverPreDefinedModel.execute();

                                if (printComparisons) {
                                  System.out.println(SolverPreDefinedModel.getCurrentBemAnalysis().getBemModel().getLabel() + "\t");
                                }

                                IVector displacementBoundarySol = SolverPreDefinedModel.getCurrentBemAnalysis().getBemModel().getBoundaryDisplacementFromNodes();
                                BemTestsAuxiliaryClass.compareTwoVectors(displacementBoundarySolutionVector, displacementBoundarySol, tol, printComparisons);

                                IVector displacementDomainSol = SolverPreDefinedModel.getCurrentBemAnalysis().getBemModel().getInternalDisplacementSolutionFromNodesAsVector();
                                BemTestsAuxiliaryClass.compareTwoVectors(displacementDomainSolutionVector, displacementDomainSol, tol, printComparisons);
                                
                                IVector stressSol = SolverPreDefinedModel.getCurrentBemAnalysis().getBemModel().getSecondVariableFromActiveInitialFieldNodes(Degeneration.DIVAR);
                                BemTestsAuxiliaryClass.compareTwoVectors(stressSolutionVector, stressSol, tol, printComparisons);
                                
                                IVector strainSol = SolverPreDefinedModel.getCurrentBemAnalysis().getBemModel().getSecondVariableFromActiveInitialFieldNodes(Degeneration.IVAR);
                                BemTestsAuxiliaryClass.compareTwoVectors(strainSolutionVector, strainSol, tol, printComparisons);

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

  private static IVector displacementBoundarySolutionVector = new IVector(new double[] { -1.5000, +0.0500, +0.0000, -2.2000, +1.5000, +0.0500, +0.0000, +0.0000, -1.5000, +0.0500, +0.0000, -2.2000,
      +1.5000, +0.0500, +0.0000, +0.0000, +0.7500, +0.0125, -0.7500, +0.0125, -1.2500, -0.6375, -1.0000, -1.2000, -0.7500, -1.6375, -0.5000, -1.9500, -0.2500, -2.1375, +0.2500, -2.1375, +0.5000,
      -1.9500, +0.7500, -1.6375, +1.0000, -1.2000, +1.2500, -0.6375, +0.7500, +0.0125, -0.7500, +0.0125, -1.2500, -0.6375, -1.0000, -1.2000, -0.7500, -1.6375, -0.5000, -1.9500, -0.2500, -2.1375,
      +0.2500, -2.1375, +0.5000, -1.9500, +0.7500, -1.6375, +1.0000, -1.2000, +1.2500, -0.6375 });

  private static IVector displacementDomainSolutionVector = new IVector(new double[] { +0.0000, -2.2500, +0.0000, -0.6875, +0.0000, -1.2500, +0.0000, -1.6875, +0.0000, -2.0000, +0.0000, -2.1875,
      +0.0000, -2.1875, +0.0000, -2.0000, +0.0000, -1.6875, +0.0000, -1.2500, +0.0000, -0.6875, +0.0000, -2.2375, +0.0000, -2.2375, -0.5000, -1.2375, -0.2500, -1.9875, +0.2500, -1.9875, +0.5000,
      -1.2375, +0.5000, -1.2375, +0.2500, -1.9875, -0.2500, -1.9875, -0.5000, -1.2375, -1.1200, -0.2580, -0.8000, -1.2180, +0.0000, -0.2900, -1.0000, -0.6555, -0.7000, -0.2775, -0.4000, -1.9680,
      -0.6000, -1.6555, +0.0000, -2.2180, -0.2000, -2.1555, +0.4000, -1.9680, +0.2000, -2.1555, +0.8000, -1.2180, +0.6000, -1.6555, +1.1200, -0.2580, +0.0000, -0.2900, +1.0000, -0.6555, +0.7000,
      -0.2775, +0.8000, -1.2180, +1.1200, -0.2580, +1.0000, -0.6555, +0.7000, -0.2775, +0.4000, -1.9680, +0.6000, -1.6555, +0.0000, -2.2180, +0.2000, -2.1555, -0.4000, -1.9680, -0.2000, -2.1555,
      -0.8000, -1.2180, -0.6000, -1.6555, -1.1200, -0.2580, -0.7000, -0.2775, -1.0000, -0.6555 });

  private static IVector tractionSolutionVector = new IVector(new double[] { +1E+3, +0E+0, +0E+0, +0E+0, +5E+2, +0E+0, +0E+0, +0E+0, -1E+3, +0E+0, -5E+2, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0,
      +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0,
      +0E+0, +0E+0, +0E+0, +0E+0, +1E+3, +0E+0, +0E+0, +0E+0, +5E+2, +0E+0, +0E+0, +0E+0, -1E+3, +0E+0, -5E+2, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0,
      +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0 });

  private static IVector stressSolutionVector = new IVector(
      new double[] { +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0,
          +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +5E+2, +0E+0, +0E+0, -5E+2, +0E+0, +0E+0, +5E+2, +0E+0, +0E+0, +5E+2, +0E+0, +0E+0, +5E+2, +0E+0, +0E+0, +5E+2, +0E+0, +0E+0, -5E+2,
          +0E+0, +0E+0, -5E+2, +0E+0, +0E+0, -5E+2, +0E+0, +0E+0, -5E+2, +0E+0, +0E+0, +8E+2, +0E+0, +0E+0, +8E+2, +0E+0, +0E+0, +0E+0, +0E+0, +0E+0, +8E+2, +0E+0, +0E+0, +5E+2, +0E+0, +0E+0, +8E+2,
          +0E+0, +0E+0, +8E+2, +0E+0, +0E+0, +8E+2, +0E+0, +0E+0, +8E+2, +0E+0, +0E+0, +8E+2, +0E+0, +0E+0, +8E+2, +0E+0, +0E+0, +8E+2, +0E+0, +0E+0, +8E+2, +0E+0, +0E+0, +8E+2, +0E+0, +0E+0, +0E+0,
          +0E+0, +0E+0, +8E+2, +0E+0, +0E+0, +5E+2, +0E+0, +0E+0, -8E+2, +0E+0, +0E+0, -8E+2, +0E+0, +0E+0, -8E+2, +0E+0, +0E+0, -5E+2, +0E+0, +0E+0, -8E+2, +0E+0, +0E+0, -8E+2, +0E+0, +0E+0, -8E+2,
          +0E+0, +0E+0, -8E+2, +0E+0, +0E+0, -8E+2, +0E+0, +0E+0, -8E+2, +0E+0, +0E+0, -8E+2, +0E+0, +0E+0, -8E+2, +0E+0, +0E+0, -8E+2, +0E+0, +0E+0, -5E+2, +0E+0, +0E+0, -8E+2, +0E+0, +0E+0 });

  private static IVector strainSolutionVector = new IVector(new double[] { +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0,
      +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +5.0E-4, -1.0E-4,
      +0.0E+0, -5.0E-4, +1.0E-4, +0.0E+0, +5.0E-4, -1.0E-4, +0.0E+0, +5.0E-4, -1.0E-4, +0.0E+0, +5.0E-4, -1.0E-4, +0.0E+0, +5.0E-4, -1.0E-4, +0.0E+0, -5.0E-4, +1.0E-4, +0.0E+0, -5.0E-4, +1.0E-4,
      +0.0E+0, -5.0E-4, +1.0E-4, +0.0E+0, -5.0E-4, +1.0E-4, +0.0E+0, +8.0E-4, -1.6E-4, +0.0E+0, +8.0E-4, -1.6E-4, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +8.0E-4, -1.6E-4, +0.0E+0, +5.0E-4, -1.0E-4,
      +0.0E+0, +8.0E-4, -1.6E-4, +0.0E+0, +8.0E-4, -1.6E-4, +0.0E+0, +8.0E-4, -1.6E-4, +0.0E+0, +8.0E-4, -1.6E-4, +0.0E+0, +8.0E-4, -1.6E-4, +0.0E+0, +8.0E-4, -1.6E-4, +0.0E+0, +8.0E-4, -1.6E-4,
      +0.0E+0, +8.0E-4, -1.6E-4, +0.0E+0, +8.0E-4, -1.6E-4, +0.0E+0, +0.0E+0, +0.0E+0, +0.0E+0, +8.0E-4, -1.6E-4, +0.0E+0, +5.0E-4, -1.0E-4, +0.0E+0, -8.0E-4, +1.6E-4, +0.0E+0, -8.0E-4, +1.6E-4,
      +0.0E+0, -8.0E-4, +1.6E-4, +0.0E+0, -5.0E-4, +1.0E-4, +0.0E+0, -8.0E-4, +1.6E-4, +0.0E+0, -8.0E-4, +1.6E-4, +0.0E+0, -8.0E-4, +1.6E-4, +0.0E+0, -8.0E-4, +1.6E-4, +0.0E+0, -8.0E-4, +1.6E-4,
      +0.0E+0, -8.0E-4, +1.6E-4, +0.0E+0, -8.0E-4, +1.6E-4, +0.0E+0, -8.0E-4, +1.6E-4, +0.0E+0, -8.0E-4, +1.6E-4, +0.0E+0, -5.0E-4, +1.0E-4, +0.0E+0, -8.0E-4, +1.6E-4, +0.0E+0 });

}