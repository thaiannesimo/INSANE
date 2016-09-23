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
import br.ufmg.dees.insane.predefinedmodels.modelsbem.BEM_RectangularStrip1.RectangularStripLoads;
import br.ufmg.dees.insane.predefinedmodels.modelsbem.BEM_RectangularStrip4;
import br.ufmg.dees.insane.predefinedmodels.selectors.AnalysisSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.ConstitutiveModelSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.ShapeTypeSelector;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import junit.framework.TestCase;

import org.junit.Ignore;

/**
 * A test for the preDefinedModels. This class tests the usage of of multiple
 * formulations and elements types to the solution of a steady state analysis.
 * 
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

    Solver.setPrintAndWriteParameters(false, false, false, false);

    Solver.setDiscretizationFactors(2, 2, 1);
    Solver.setSizeFactors(1, 1, 1);
    Solver.setNumberOfSteps(1, 1, 1);

    Solver.setElementsContinuity(BoundaryContinuity.IMPOSE_CONTINUITY, 1.0, Math.PI / 0.5,
        DomainContinuity.IMPOSE_CONTINUITY, 1.0);

    Solver.setMaterialType(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC,
        ConstitutiveModelSelector.CM_LINEAR_ELASTIC);
    Solver.setAnalysisTypeAndParameters(AnalysisSelector.STEADY_STATE,
        IterativeStrategySelector.NONE, 0, 1E-4, 1, false);
    Solver.setToleranceControlParameters(false, 0, 0, 0);

    Solver.setDomainDiscretization(true, false);

    Solver.setSolveMethodProblem(true, MethodSelector.BEM, ModelSelector.BEM_RECTANGULAR_STRIP_4);

    BEM_RectangularStrip4.setModelMaterialParameters(20000.0, 0.2, null);
    BEM_RectangularStrip4.setModelDispCtrlParameters(0, 0, 0);

    BEM_RectangularStrip4.setModelDimensionsParameters(1.0, 1.0);
    BEM_RectangularStrip4.setModelDircretizationParameters(1, 1);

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

  /**  */
  public void testUniformTractionQuadrilateralLinear() {

    BEMTestsAuxiliaryClass.printTestHeader(printComparisons,
        (Thread.currentThread().getStackTrace())[1].getMethodName());

    BemRegularIntegrator.setSubdivisionFactor(0);

    BEM_RectangularStrip4.setModelLoadParameters(RectangularStripLoads.UNIFORM_TRACTION_I, 1.0);
    Solver.setElementsShapesTypes(ShapeTypeSelector.LINEAR, ShapeTypeSelector.LINEAR,
        ShapeTypeSelector.NONE);
    Solver.setElementsGeometries(ElementsGeometry2DSelector.QUADRILATERAL,
        ElementsGeometry3DSelector.NONE);

    boundarySolRef = uniformTractionTestsBoundarySolution;
    stressSolRef = BEMTestsAuxiliaryClass
        .assembleUniformVector(uniformTractionTestsStressNodalSolution, 25);
    strainSolRef = BEMTestsAuxiliaryClass
        .assembleUniformVector(uniformTractionTestsStrainNodalSolution, 25);

    tol = 1E-10;

    auxUniformTractionVariations();

  }

  /**  */
  public void testUniformTractionQuadrilateralQuadratic() {

    BEMTestsAuxiliaryClass.printTestHeader(printComparisons,
        (Thread.currentThread().getStackTrace())[1].getMethodName());

    BemRegularIntegrator.setSubdivisionFactor(0);

    BEM_RectangularStrip4.setModelLoadParameters(RectangularStripLoads.UNIFORM_TRACTION_I, 1.0);
    Solver.setElementsShapesTypes(ShapeTypeSelector.QUADRATIC, ShapeTypeSelector.QUADRATIC,
        ShapeTypeSelector.NONE);
    Solver.setElementsGeometries(ElementsGeometry2DSelector.QUADRILATERAL,
        ElementsGeometry3DSelector.NONE);

    boundarySolRef = uniformTractionTestsBoundarySolution;
    stressSolRef = BEMTestsAuxiliaryClass
        .assembleUniformVector(uniformTractionTestsStressNodalSolution, 21);
    strainSolRef = BEMTestsAuxiliaryClass
        .assembleUniformVector(uniformTractionTestsStrainNodalSolution, 21);

    tol = 1E-10;

    auxUniformTractionVariations();

  }

  /**  */
  public void testUniformTractionTriangularLinear() {

    BEMTestsAuxiliaryClass.printTestHeader(printComparisons,
        (Thread.currentThread().getStackTrace())[1].getMethodName());

    BEM_RectangularStrip4.setModelLoadParameters(RectangularStripLoads.UNIFORM_TRACTION_I, 1.0);
    Solver.setElementsShapesTypes(ShapeTypeSelector.LINEAR, ShapeTypeSelector.LINEAR,
        ShapeTypeSelector.NONE);
    Solver.setElementsGeometries(ElementsGeometry2DSelector.TRIANGULAR,
        ElementsGeometry3DSelector.NONE);

    boundarySolRef = uniformTractionTestsBoundarySolution;
    stressSolRef = BEMTestsAuxiliaryClass
        .assembleUniformVector(uniformTractionTestsStressNodalSolution, 41);
    strainSolRef = BEMTestsAuxiliaryClass
        .assembleUniformVector(uniformTractionTestsStrainNodalSolution, 41);

    tol = 1E-10;

    auxUniformTractionVariations();

  }

  /**  */
  private static void auxUniformTractionVariations() {

    for (AssemblerSelector pAssembler : AssemblerSelector.values()) {
      if (pAssembler != AssemblerSelector.IMPLICITR) {

        for (FirstBIESelector pFirstBie : FirstBIESelector.values()) {
          if (pFirstBie != FirstBIESelector.NONE) {

            for (FirstBIEFormulation pFirstBieBoundaryFormulation : FirstBIEFormulation.values()) {
              if (pFirstBieBoundaryFormulation != FirstBIEFormulation.NONE) {

                for (FirstBIEFormulation pFirstBieDomainFormulation : FirstBIEFormulation
                    .values()) {
                  if (pFirstBieDomainFormulation != FirstBIEFormulation.NONE
                      && pFirstBieDomainFormulation != FirstBIEFormulation.ICPV) {

                    for (SecondBIESelector pSecondBie : SecondBIESelector.values()) {
                      if (pSecondBie != SecondBIESelector.NONE) {

                        for (SecondBIEFormulation pSecondBieBoundaryFormulation : SecondBIEFormulation
                            .values()) {
                          if (pSecondBieBoundaryFormulation != SecondBIEFormulation.NONE
                              && pSecondBieBoundaryFormulation != SecondBIEFormulation.C) {

                            for (SecondBIEFormulation pSecondBieDomainFormulation : SecondBIEFormulation
                                .values()) {
                              if (pSecondBieDomainFormulation != SecondBIEFormulation.NONE
                                  && pSecondBieDomainFormulation != SecondBIEFormulation.BR) {

                                Solver.setBemAssembler(pAssembler, 4);

                                Solver.setFirstBIEFormulations(pFirstBie,
                                    pFirstBieBoundaryFormulation, pFirstBieDomainFormulation);
                                Solver.setSecondBIEFormulations(pSecondBie,
                                    pSecondBieBoundaryFormulation, pSecondBieDomainFormulation);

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

  /**  */
  public void testUniformDomainStressQuadrilateralLinear() {

    BEMTestsAuxiliaryClass.printTestHeader(printComparisons,
        (Thread.currentThread().getStackTrace())[1].getMethodName());

    BemRegularIntegrator.setSubdivisionFactor(0);

    BEM_RectangularStrip4.setModelLoadParameters(RectangularStripLoads.UNIFORM_TRACTION_III, 1.0);
    Solver.setElementsShapesTypes(ShapeTypeSelector.LINEAR, ShapeTypeSelector.LINEAR,
        ShapeTypeSelector.NONE);
    Solver.setElementsGeometries(ElementsGeometry2DSelector.QUADRILATERAL,
        ElementsGeometry3DSelector.NONE);

    boundarySolRef = uniformDomainStressTestsBoundarySolution;
    stressSolRef = BEMTestsAuxiliaryClass
        .assembleUniformVector(uniformDomainStressTestsStressNodalSolution, 25);
    strainSolRef = BEMTestsAuxiliaryClass
        .assembleUniformVector(uniformDomainStressTestsStrainNodalSolution, 25);

    tol = 1E-10;

    auxUniformDomainStressVariations();

  }

  /**  */
  public void testUniformDomainStressQuadrilateralQuadratic() {

    BEMTestsAuxiliaryClass.printTestHeader(printComparisons,
        (Thread.currentThread().getStackTrace())[1].getMethodName());

    BemRegularIntegrator.setSubdivisionFactor(0);

    BEM_RectangularStrip4.setModelLoadParameters(RectangularStripLoads.UNIFORM_TRACTION_III, 1.0);
    Solver.setElementsShapesTypes(ShapeTypeSelector.QUADRATIC, ShapeTypeSelector.QUADRATIC,
        ShapeTypeSelector.NONE);
    Solver.setElementsGeometries(ElementsGeometry2DSelector.QUADRILATERAL,
        ElementsGeometry3DSelector.NONE);

    boundarySolRef = uniformDomainStressTestsBoundarySolution;
    stressSolRef = BEMTestsAuxiliaryClass
        .assembleUniformVector(uniformDomainStressTestsStressNodalSolution, 21);
    strainSolRef = BEMTestsAuxiliaryClass
        .assembleUniformVector(uniformDomainStressTestsStrainNodalSolution, 21);

    tol = 1E-10;

    auxUniformDomainStressVariations();

  }

  // /** */
  // public void testUniformDomainStressTriangularLinear() {
  //
  // if (printComparisons) { System.out.println("\n------------------\n" +
  // (Thread.currentThread().getStackTrace())[1].getMethodName() +
  // "\n------------------"); }
  //
  // BEM_RectangularStrip4.setModelLoadParameters(RectangularStripLoads.UNIFORM_TRACTION_III,
  // 1.0);
  // Solver.setElementsShapesTypes(ShapeTypeSelector.LINEAR,
  // ShapeTypeSelector.LINEAR, ShapeTypeSelector.NONE);
  // Solver.setElementsGeometries(ElementsGeometry2DSelector.TRIANGULAR,
  // ElementsGeometry3DSelector.NONE);
  //
  // boundarySolRef = uniformDomainStressTestsBoundarySolution;
  // stressSolRef =
  // BEMTestsAuxiliaryClass.assembleUniformVector(uniformDomainStressTestsStressNodalSolution,
  // 41);
  // strainSolRef =
  // BEMTestsAuxiliaryClass.assembleUniformVector(uniformDomainStressTestsStrainNodalSolution,
  // 41);
  //
  // tol = 1E-5;
  //
  // auxUniformDomainStressVariations();
  //
  // }

  /**  */
  private static void auxUniformDomainStressVariations() {

    for (AssemblerSelector pAssembler : AssemblerSelector.values()) {
      if (pAssembler != AssemblerSelector.IMPLICITR) {

        for (FirstBIESelector pFirstBie : FirstBIESelector.values()) {
          if (pFirstBie != FirstBIESelector.NONE) {

            for (FirstBIEFormulation pFirstBieBoundaryFormulation : FirstBIEFormulation.values()) {
              if (pFirstBieBoundaryFormulation != FirstBIEFormulation.NONE) {

                for (FirstBIEFormulation pFirstBieDomainFormulation : FirstBIEFormulation
                    .values()) {
                  if (pFirstBieDomainFormulation != FirstBIEFormulation.NONE
                      && pFirstBieDomainFormulation != FirstBIEFormulation.ICPV) {

                    for (SecondBIESelector pSecondBie : SecondBIESelector.values()) {
                      if (pSecondBie != SecondBIESelector.NONE) {

                        for (SecondBIEFormulation pSecondBieBoundaryFormulation : SecondBIEFormulation
                            .values()) {
                          if (pSecondBieBoundaryFormulation != SecondBIEFormulation.NONE
                              && pSecondBieBoundaryFormulation != SecondBIEFormulation.C
                              && pSecondBieBoundaryFormulation != SecondBIEFormulation.SR) {

                            for (SecondBIEFormulation pSecondBieDomainFormulation : SecondBIEFormulation
                                .values()) {
                              if (pSecondBieDomainFormulation != SecondBIEFormulation.NONE
                                  && pSecondBieDomainFormulation != SecondBIEFormulation.BR) {

                                Solver.setBemAssembler(pAssembler, 4);

                                Solver.setFirstBIEFormulations(pFirstBie,
                                    pFirstBieBoundaryFormulation, pFirstBieDomainFormulation);
                                Solver.setSecondBIEFormulations(pSecondBie,
                                    pSecondBieBoundaryFormulation, pSecondBieDomainFormulation);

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

  /** */
  private static void executeAndCheckNodesSolutions() {

    Solver.execute();

    IVector boundarySol = Solver.getCurrentBemAnalysis().getBemModel()
        .getBoundarySolutionFromNodesAsVector();
    IVector stressSol = Solver.getCurrentBemAnalysis().getBemModel()
        .getSecondVariableFromActiveInitialFieldNodes(Degeneration.DIVAR);
    IVector strainSol = Solver.getCurrentBemAnalysis().getBemModel()
        .getSecondVariableFromActiveInitialFieldNodes(Degeneration.IVAR);

    if (printComparisons) {
      System.out.println(Solver.getCurrentBemAnalysis().getBemModel().getLabel() + "\t");
    }

    BEMTestsAuxiliaryClass.compareTwoVectors(boundarySolRef, boundarySol, tol, printComparisons);
    BEMTestsAuxiliaryClass.compareTwoVectors(stressSolRef, stressSol, tol, printComparisons);
    BEMTestsAuxiliaryClass.compareTwoVectors(strainSolRef, strainSol, tol, printComparisons);

    if (printComparisons) {
      System.out.println();
    }

  }

  private static IVector uniformTractionTestsStressNodalSolution = new IVector(
      new double[] { 1.0, 0.0, 0.0 });
  private static IVector uniformTractionTestsStrainNodalSolution = new IVector(
      new double[] { +0.00005, -0.00001, 0.0 });

  private static IVector uniformTractionTestsBoundarySolution = new IVector(
      new double[] { -1.0000000, +0.0000000, +0.0000500, +0.0000000, +0.0000500, -0.0000100,
          -1.0000000, -0.0000100, -1.0000000, -0.0000075, -1.0000000, -0.0000050, -1.0000000,
          -0.0000025, +0.0000125, +0.0000000, +0.0000250, +0.0000000, +0.0000375, +0.0000000,
          +0.0000500, -0.0000025, +0.0000500, -0.0000050, +0.0000500, -0.0000075, +0.0000375,
          -0.0000100, +0.0000250, -0.0000100, +0.0000125, -0.0000100 });

  private static IVector uniformDomainStressTestsStressNodalSolution = new IVector(
      new double[] { 1.0, 2.0, 0.0 });
  private static IVector uniformDomainStressTestsStrainNodalSolution = new IVector(
      new double[] { +0.00003, +0.00009, 0.0 });

  private static IVector uniformDomainStressTestsBoundarySolution = new IVector(new double[] {
      0.0000000, 0.0000000, 0.0000300, 0.0000000, 0.0000300, 0.0000900, 0.0000000, 0.0000900,
      0.0000000, 0.0000675, 0.0000000, 0.0000450, 0.0000000, 0.0000225, 0.0000075, 0.0000000,
      0.0000150, 0.0000000, 0.0000225, 0.0000000, 0.0000300, 0.0000225, 0.0000300, 0.0000450,
      0.0000300, 0.0000675, 0.0000225, 0.0000900, 0.0000150, 0.0000900, 0.0000075, 0.0000900 });

}