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
import br.ufmg.dees.insane.predefinedmodels.modelsbem.BemRectangularStrip1.RectangularStripLoads;
import br.ufmg.dees.insane.predefinedmodels.modelsbem.BemRectangularStrip4;
import br.ufmg.dees.insane.predefinedmodels.selectors.AnalysisSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.ConstitutiveModelSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.ShapeTypeSelector;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import junit.framework.TestCase;

import org.junit.Ignore;

/**
 * A test for the preDefinedModels. This class tests the usage of of multiple formulations and elements types to the
 * solution of a steady state analysis.
 * @since January 2014
 */
@Ignore
public class RectangularStrip4T1Tests extends TestCase {

  private static IVector boundarySolRef = null;
  private static IVector stressSolRef = null;
  private static IVector strainSolRef = null;

  private static double tol = 0.0;

  private static boolean printComparisons = true;

  @Override
  public void setUp() {

    SolverPreDefinedModel.setPrintAndWriteParameters(false, false, false, false);

    SolverPreDefinedModel.setDiscretizationFactors(2, 2, 1);
    SolverPreDefinedModel.setSizeFactors(1, 1, 1);
    SolverPreDefinedModel.setNumberOfSteps(1, 1, 1);

    SolverPreDefinedModel.setElementsContinuity(BoundaryContinuity.IMPOSE_CONTINUITY, 1.0, Math.PI / 0.5, DomainContinuity.IMPOSE_CONTINUITY, 1.0);

    SolverPreDefinedModel.setMaterialType(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC, ConstitutiveModelSelector.CM_LINEAR_ELASTIC);
    SolverPreDefinedModel.setAnalysisTypeAndParameters(AnalysisSelector.STEADY_STATE, IterativeStrategySelector.NONE, 0, 1E-4, 1, false);
    SolverPreDefinedModel.setToleranceControlParameters(false, 0, 0, 0);

    SolverPreDefinedModel.setDomainDiscretization(true, false);

    SolverPreDefinedModel.setSolveMethodProblem(true, MethodSelector.BEM, ModelSelector.BEM_RECTANGULAR_STRIP_4);

    BemRectangularStrip4.setModelMaterialParameters(20000.0, 0.2, null);
    BemRectangularStrip4.setModelDispCtrlParameters(0, 0, 0);

    BemRectangularStrip4.setModelDimensionsParameters(1.0, 1.0);
    BemRectangularStrip4.setModelDircretizationParameters(1, 1);

    BemRegularIntegrator.setSubdivisionFactor(1);

    BemIntegrationCriterionBeer.setNumberOfGaussPointsWhenVeryClose(64);
    BemIntegrationCriterionBeer.setNumberOfGaussPointsWhenClose(16);
    BemIntegrationCriterionBeer.setNumberOfGaussPointsWhenDistant(6);

    Weakly1DHuang.setNumberOfGaussPointsRegularPart(25);
    Weakly1DHuang.setNumberOfGaussPointsLogarithmicPart(12);

    Weakly2D3DLachatWatson.setNumberOfGaussPointsWeaklySingPart(16);
    Strongly2D3DGaoDavies.setNumberOfGaussPointsWeaklySingPart(16);
    Strongly2D3DGaoDavies.setNumberOfGaussPointsStronglySingPart(24);

  }

  /**
   * testUniformTractionQuadrilateralLinear.
   */
  public void testUniformTractionQuadrilateralLinear() {

    BemTestsAuxiliaryClass.printTestHeader(printComparisons, (Thread.currentThread().getStackTrace())[1].getMethodName());

    BemRegularIntegrator.setSubdivisionFactor(0);

    BemRectangularStrip4.setModelLoadParameters(RectangularStripLoads.UNIFORM_TRACTION_I, 1.0);
    SolverPreDefinedModel.setElementsShapesTypes(ShapeTypeSelector.LINEAR, ShapeTypeSelector.LINEAR, ShapeTypeSelector.NONE);
    SolverPreDefinedModel.setElementsGeometries(ElementsGeometry2DSelector.QUADRILATERAL, ElementsGeometry3DSelector.NONE);

    boundarySolRef = uniformTractionTestsBoundarySolution;
    stressSolRef = BemTestsAuxiliaryClass.assembleUniformVector(uniformTractionTestsStressNodalSolution, 25);
    strainSolRef = BemTestsAuxiliaryClass.assembleUniformVector(uniformTractionTestsStrainNodalSolution, 25);

    tol = 1E-10;

    auxUniformTractionVariations();

  }

  /**
   * testUniformTractionQuadrilateralQuadratic.
   */
  public void testUniformTractionQuadrilateralQuadratic() {

    BemTestsAuxiliaryClass.printTestHeader(printComparisons, (Thread.currentThread().getStackTrace())[1].getMethodName());

    BemRegularIntegrator.setSubdivisionFactor(0);

    BemRectangularStrip4.setModelLoadParameters(RectangularStripLoads.UNIFORM_TRACTION_I, 1.0);
    SolverPreDefinedModel.setElementsShapesTypes(ShapeTypeSelector.QUADRATIC, ShapeTypeSelector.QUADRATIC, ShapeTypeSelector.NONE);
    SolverPreDefinedModel.setElementsGeometries(ElementsGeometry2DSelector.QUADRILATERAL, ElementsGeometry3DSelector.NONE);

    boundarySolRef = uniformTractionTestsBoundarySolution;
    stressSolRef = BemTestsAuxiliaryClass.assembleUniformVector(uniformTractionTestsStressNodalSolution, 21);
    strainSolRef = BemTestsAuxiliaryClass.assembleUniformVector(uniformTractionTestsStrainNodalSolution, 21);

    tol = 1E-10;

    auxUniformTractionVariations();

  }

  /**
   * testUniformTractionTriangularLinear.
   */
  public void testUniformTractionTriangularLinear() {

    BemTestsAuxiliaryClass.printTestHeader(printComparisons, (Thread.currentThread().getStackTrace())[1].getMethodName());

    BemRectangularStrip4.setModelLoadParameters(RectangularStripLoads.UNIFORM_TRACTION_I, 1.0);
    SolverPreDefinedModel.setElementsShapesTypes(ShapeTypeSelector.LINEAR, ShapeTypeSelector.LINEAR, ShapeTypeSelector.NONE);
    SolverPreDefinedModel.setElementsGeometries(ElementsGeometry2DSelector.TRIANGULAR, ElementsGeometry3DSelector.NONE);

    boundarySolRef = uniformTractionTestsBoundarySolution;
    stressSolRef = BemTestsAuxiliaryClass.assembleUniformVector(uniformTractionTestsStressNodalSolution, 41);
    strainSolRef = BemTestsAuxiliaryClass.assembleUniformVector(uniformTractionTestsStrainNodalSolution, 41);

    tol = 1E-10;

    auxUniformTractionVariations();

  }

  /**
   * auxUniformTractionVariations.
   */
  private static void auxUniformTractionVariations() {

    for (AssemblerSelector pAssembler : AssemblerSelector.values()) {
      if (pAssembler != AssemblerSelector.IMPLICITR) {

        for (FirstBieSelector pFirstBie : FirstBieSelector.values()) {
          if (pFirstBie != FirstBieSelector.NONE) {

            for (FirstBieFormulation pFirstBieBoundaryFormulation : FirstBieFormulation.values()) {
              if (pFirstBieBoundaryFormulation != FirstBieFormulation.NONE) {

                for (FirstBieFormulation pFirstBieDomainFormulation : FirstBieFormulation.values()) {
                  if (pFirstBieDomainFormulation != FirstBieFormulation.NONE && pFirstBieDomainFormulation != FirstBieFormulation.ICPV) {

                    for (SecondBieSelector pSecondBie : SecondBieSelector.values()) {
                      if (pSecondBie != SecondBieSelector.NONE) {

                        for (SecondBieFormulation pSecondBieBoundaryFormulation : SecondBieFormulation.values()) {
                          if (pSecondBieBoundaryFormulation != SecondBieFormulation.NONE && pSecondBieBoundaryFormulation != SecondBieFormulation.C) {

                            for (SecondBieFormulation pSecondBieDomainFormulation : SecondBieFormulation.values()) {
                              if (pSecondBieDomainFormulation != SecondBieFormulation.NONE && pSecondBieDomainFormulation != SecondBieFormulation.BR) {

                                SolverPreDefinedModel.setBemAssembler(pAssembler, 4);

                                SolverPreDefinedModel.setFirstBieFormulations(pFirstBie, pFirstBieBoundaryFormulation, pFirstBieDomainFormulation);
                                SolverPreDefinedModel.setSecondBieFormulations(pSecondBie, pSecondBieBoundaryFormulation, pSecondBieDomainFormulation);

                                executeAndCheckNodesSolutions();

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
   * testUniformDomainStressQuadrilateralLinear.
   */
  public void testUniformDomainStressQuadrilateralLinear() {

    BemTestsAuxiliaryClass.printTestHeader(printComparisons, (Thread.currentThread().getStackTrace())[1].getMethodName());

    BemRegularIntegrator.setSubdivisionFactor(0);

    BemRectangularStrip4.setModelLoadParameters(RectangularStripLoads.UNIFORM_TRACTION_III, 1.0);
    SolverPreDefinedModel.setElementsShapesTypes(ShapeTypeSelector.LINEAR, ShapeTypeSelector.LINEAR, ShapeTypeSelector.NONE);
    SolverPreDefinedModel.setElementsGeometries(ElementsGeometry2DSelector.QUADRILATERAL, ElementsGeometry3DSelector.NONE);

    boundarySolRef = uniformDomainStressTestsBoundarySolution;
    stressSolRef = BemTestsAuxiliaryClass.assembleUniformVector(uniformDomainStressTestsStressNodalSolution, 25);
    strainSolRef = BemTestsAuxiliaryClass.assembleUniformVector(uniformDomainStressTestsStrainNodalSolution, 25);

    tol = 1E-10;

    auxUniformDomainStressVariations();

  }

  /**
   * testUniformDomainStressQuadrilateralQuadratic.
   */
  public void testUniformDomainStressQuadrilateralQuadratic() {

    BemTestsAuxiliaryClass.printTestHeader(printComparisons, (Thread.currentThread().getStackTrace())[1].getMethodName());

    BemRegularIntegrator.setSubdivisionFactor(0);

    BemRectangularStrip4.setModelLoadParameters(RectangularStripLoads.UNIFORM_TRACTION_III, 1.0);
    SolverPreDefinedModel.setElementsShapesTypes(ShapeTypeSelector.QUADRATIC, ShapeTypeSelector.QUADRATIC, ShapeTypeSelector.NONE);
    SolverPreDefinedModel.setElementsGeometries(ElementsGeometry2DSelector.QUADRILATERAL, ElementsGeometry3DSelector.NONE);

    boundarySolRef = uniformDomainStressTestsBoundarySolution;
    stressSolRef = BemTestsAuxiliaryClass.assembleUniformVector(uniformDomainStressTestsStressNodalSolution, 21);
    strainSolRef = BemTestsAuxiliaryClass.assembleUniformVector(uniformDomainStressTestsStrainNodalSolution, 21);

    tol = 1E-10;

    auxUniformDomainStressVariations();

  }

  /**
   * auxUniformDomainStressVariations.
   */
  private static void auxUniformDomainStressVariations() {

    for (AssemblerSelector pAssembler : AssemblerSelector.values()) {
      if (pAssembler != AssemblerSelector.IMPLICITR) {

        for (FirstBieSelector pFirstBie : FirstBieSelector.values()) {
          if (pFirstBie != FirstBieSelector.NONE) {

            for (FirstBieFormulation pFirstBieBoundaryFormulation : FirstBieFormulation.values()) {
              if (pFirstBieBoundaryFormulation != FirstBieFormulation.NONE) {

                for (FirstBieFormulation pFirstBieDomainFormulation : FirstBieFormulation.values()) {
                  if (pFirstBieDomainFormulation != FirstBieFormulation.NONE && pFirstBieDomainFormulation != FirstBieFormulation.ICPV) {

                    for (SecondBieSelector pSecondBie : SecondBieSelector.values()) {
                      if (pSecondBie != SecondBieSelector.NONE) {

                        for (SecondBieFormulation pSecondBieBoundaryFormulation : SecondBieFormulation.values()) {
                          if (pSecondBieBoundaryFormulation != SecondBieFormulation.NONE && pSecondBieBoundaryFormulation != SecondBieFormulation.C
                              && pSecondBieBoundaryFormulation != SecondBieFormulation.SR) {

                            for (SecondBieFormulation pSecondBieDomainFormulation : SecondBieFormulation.values()) {
                              if (pSecondBieDomainFormulation != SecondBieFormulation.NONE && pSecondBieDomainFormulation != SecondBieFormulation.BR) {

                                SolverPreDefinedModel.setBemAssembler(pAssembler, 4);

                                SolverPreDefinedModel.setFirstBieFormulations(pFirstBie, pFirstBieBoundaryFormulation, pFirstBieDomainFormulation);
                                SolverPreDefinedModel.setSecondBieFormulations(pSecondBie, pSecondBieBoundaryFormulation, pSecondBieDomainFormulation);

                                executeAndCheckNodesSolutions();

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
   * executeAndCheckNodesSolutions.
   */
  private static void executeAndCheckNodesSolutions() {

    SolverPreDefinedModel.execute();

    if (printComparisons) {
      System.out.println(SolverPreDefinedModel.getCurrentBemAnalysis().getBemModel().getLabel() + "\t");
    }

    IVector boundarySol = SolverPreDefinedModel.getCurrentBemAnalysis().getBemModel().getBoundarySolutionFromNodesAsVector();
    BemTestsAuxiliaryClass.compareTwoVectors(boundarySolRef, boundarySol, tol, printComparisons);
    
    IVector stressSol = SolverPreDefinedModel.getCurrentBemAnalysis().getBemModel().getSecondVariableFromActiveInitialFieldNodes(Degeneration.DIVAR);
    BemTestsAuxiliaryClass.compareTwoVectors(stressSolRef, stressSol, tol, printComparisons);
    
    IVector strainSol = SolverPreDefinedModel.getCurrentBemAnalysis().getBemModel().getSecondVariableFromActiveInitialFieldNodes(Degeneration.IVAR);
    BemTestsAuxiliaryClass.compareTwoVectors(strainSolRef, strainSol, tol, printComparisons);

    if (printComparisons) {
      System.out.println();
    }

  }

  private static IVector uniformTractionTestsStressNodalSolution = new IVector(new double[] { 1.0, 0.0, 0.0 });
  private static IVector uniformTractionTestsStrainNodalSolution = new IVector(new double[] { +0.00005, -0.00001, 0.0 });

  private static IVector uniformTractionTestsBoundarySolution = new IVector(new double[] { -1.0000000, +0.0000000, +0.0000500, +0.0000000, +0.0000500, -0.0000100, -1.0000000, -0.0000100, -1.0000000,
      -0.0000075, -1.0000000, -0.0000050, -1.0000000, -0.0000025, +0.0000125, +0.0000000, +0.0000250, +0.0000000, +0.0000375, +0.0000000, +0.0000500, -0.0000025, +0.0000500, -0.0000050, +0.0000500,
      -0.0000075, +0.0000375, -0.0000100, +0.0000250, -0.0000100, +0.0000125, -0.0000100 });

  private static IVector uniformDomainStressTestsStressNodalSolution = new IVector(new double[] { 1.0, 2.0, 0.0 });
  private static IVector uniformDomainStressTestsStrainNodalSolution = new IVector(new double[] { +0.00003, +0.00009, 0.0 });

  private static IVector uniformDomainStressTestsBoundarySolution = new IVector(
      new double[] { 0.0000000, 0.0000000, 0.0000300, 0.0000000, 0.0000300, 0.0000900, 0.0000000, 0.0000900, 0.0000000, 0.0000675, 0.0000000, 0.0000450, 0.0000000, 0.0000225, 0.0000075, 0.0000000,
          0.0000150, 0.0000000, 0.0000225, 0.0000000, 0.0000300, 0.0000225, 0.0000300, 0.0000450, 0.0000300, 0.0000675, 0.0000225, 0.0000900, 0.0000150, 0.0000900, 0.0000075, 0.0000900 });

}