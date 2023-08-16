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

/**
 * A test for the preDefinedModels.
 * @since January 2014
 */
public class RectangularStrip4vonMisesTests extends TestCase {

  private static IVector boundarySolRef = null;
  private static IVector stressSolRef = null;
  private static IVector strainSolRef = null;

  private static double tol = 0.0;

  private static boolean printComparisons = false;

  @Override
  public void setUp() {

    SolverPreDefinedModel.setPrintAndWriteParameters(false, false, false, false);

    SolverPreDefinedModel.setSolveMethodProblem(true, MethodSelector.BEM, ModelSelector.BEM_RECTANGULAR_STRIP_4);

    SolverPreDefinedModel.setMaterialType(MaterialSelector.M_ELASTOPLASTIC_VON_MISES, ConstitutiveModelSelector.CM_UNIFIED_SLF_ELASTOPLASTIC_VON_MISES);

    SolverPreDefinedModel.setDomainDiscretization(true, false);

    SolverPreDefinedModel.setSizeFactors(1, 1, 1);

    BemRectangularStrip4.setModelLoadParameters(RectangularStripLoads.UNIFORM_TRACTION_I, 1.0);
    BemRectangularStrip4.setModelDimensionsParameters(1., 1.);
    BemRectangularStrip4.setModelDircretizationParameters(1, 1);

    SolverPreDefinedModel.setElementsContinuity(BoundaryContinuity.IMPOSE_CONTINUITY, 1.0, Math.PI / 0.5, DomainContinuity.IMPOSE_CONTINUITY, 1.0);

    BemRegularIntegrator.setSubdivisionFactor(1);

    BemIntegrationCriterionBeer.setNumberOfGaussPointsWhenVeryClose(24);
    BemIntegrationCriterionBeer.setNumberOfGaussPointsWhenClose(12);
    BemIntegrationCriterionBeer.setNumberOfGaussPointsWhenDistant(6);

    Weakly1DHuang.setNumberOfGaussPointsRegularPart(25);
    Weakly1DHuang.setNumberOfGaussPointsLogarithmicPart(12);

    Weakly2D3DLachatWatson.setNumberOfGaussPointsWeaklySingPart(20);
    Strongly2D3DGaoDavies.setNumberOfGaussPointsWeaklySingPart(20);
    Strongly2D3DGaoDavies.setNumberOfGaussPointsStronglySingPart(24);

  }

  /**
   * testUniformTractionSofteningQuadrilateralLinear.
   */
  public void testUniformTractionSofteningQuadrilateralLinear() {

    if (printComparisons) {
      System.out.println("\n------------------\n" + (Thread.currentThread().getStackTrace())[1].getMethodName() + "\n------------------");
    }

    BemRegularIntegrator.setSubdivisionFactor(0);

    BemRectangularStrip4.setModelMaterialParameters(20000., 0.2, new double[] { 2., -2000. });
    BemRectangularStrip4.setModelDispCtrlParameters(2, 1, +0.0008);

    SolverPreDefinedModel.setAnalysisTypeAndParameters(AnalysisSelector.STATIC_EQUILIBRIUM_PATH, IterativeStrategySelector.DISPLACEMENT_CONTROL, 100, 1E-5, 1, false);

    SolverPreDefinedModel.setToleranceControlParameters(false, 0, 0, 0);

    SolverPreDefinedModel.setDiscretizationFactors(1, 1, 1);
    SolverPreDefinedModel.setNumberOfSteps(40, 40, 1);
    SolverPreDefinedModel.setElementsShapesTypes(ShapeTypeSelector.LINEAR, ShapeTypeSelector.LINEAR, ShapeTypeSelector.NONE);
    SolverPreDefinedModel.setElementsGeometries(ElementsGeometry2DSelector.QUADRILATERAL, ElementsGeometry3DSelector.NONE);

    boundarySolRef = uniformTractionSofteningTestsBoundarySolution;
    stressSolRef = assembleUniformVector(uniformTractionSofteningTestsStressNodalSolution, 9);
    strainSolRef = assembleUniformVector(uniformTractionSofteningTestsStrainNodalSolution, 9);

    tol = 1E-4;

    //auxUniformTractionVariations();

  }

  /**
   * testUniformTractionHardeningQuadrilateralLinear.
   */
  public void testUniformTractionHardeningQuadrilateralLinear() {

    if (printComparisons) {
      System.out.println("\n------------------\n" + (Thread.currentThread().getStackTrace())[1].getMethodName() + "\n------------------");
    }

    BemRegularIntegrator.setSubdivisionFactor(0);

    BemRectangularStrip4.setModelMaterialParameters(20000., 0.2, new double[] { 2., 2000. });
    BemRectangularStrip4.setModelDispCtrlParameters(2, 1, +0.005);

    SolverPreDefinedModel.setAnalysisTypeAndParameters(AnalysisSelector.STATIC_EQUILIBRIUM_PATH, IterativeStrategySelector.DISPLACEMENT_CONTROL, 100, 1E-5, 1, false);
    SolverPreDefinedModel.setToleranceControlParameters(false, 0, 0, 0);

    SolverPreDefinedModel.setDiscretizationFactors(1, 1, 1);
    SolverPreDefinedModel.setNumberOfSteps(40, 40, 1);
    SolverPreDefinedModel.setElementsShapesTypes(ShapeTypeSelector.LINEAR, ShapeTypeSelector.LINEAR, ShapeTypeSelector.NONE);
    SolverPreDefinedModel.setElementsGeometries(ElementsGeometry2DSelector.QUADRILATERAL, ElementsGeometry3DSelector.NONE);

    boundarySolRef = uniformTractionHardeningTestsBoundarySolution;
    stressSolRef = assembleUniformVector(uniformTractionHardeningTestsStressNodalSolution, 9);
    strainSolRef = assembleUniformVector(uniformTractionHardeningTestsStrainNodalSolution, 9);

    tol = 1E-4;

    //auxUniformTractionVariations();

  }

  /**
   * auxUniformTractionVariations.
   */
  private static void auxUniformTractionVariations() {

    for (AssemblerSelector pAssembler : AssemblerSelector.values()) {
      if (pAssembler != AssemblerSelector.EXPLICIT) {

        SolverPreDefinedModel.setBemAssembler(pAssembler, 4);

        SolverPreDefinedModel.setFirstBieFormulations(FirstBieSelector.SBIE, FirstBieFormulation.C, FirstBieFormulation.C);
        SolverPreDefinedModel.setSecondBieFormulations(SecondBieSelector.IVBIE, SecondBieFormulation.BR, SecondBieFormulation.C);

//        executeAndCheckNodesSolutions();

      }
    }

  }

  /**
   * executeAndCheckNodesSolutions.
   */
  private static void executeAndCheckNodesSolutions() {

//    SolverPreDefinedModel.execute();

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

  /**
   * assembleUniformVector.
   * @param v A IVector.
   * @param n A int.
   * @return A vector.
   */
  private static IVector assembleUniformVector(IVector v, int n) {

    int r = v.getSize();

    IVector toReturn = new IVector(r * n);

    for (int i = 0; i < n; i++) {
      for (int j = 0; j < r; j++) {
        toReturn.setElement(r * i + j, v.getElement(j));
      }
    }

    return toReturn;

  }

  private static IVector uniformTractionSofteningTestsStressNodalSolution = new IVector(new double[] { +4.444543E-01, +1.839471E-05, +0.000000E+00 });
  private static IVector uniformTractionSofteningTestsStrainNodalSolution = new IVector(new double[] { +8.000000E-04, -3.933126E-04, +0.000000E+00 });

  private static IVector uniformTractionSofteningTestsBoundarySolution = new IVector(new double[] { -4.444662E-01, +0.000000E+00, +8.000000E-04, +0.000000E+00, +8.000000E-04, -3.933126E-04,
      -4.444662E-01, -3.933126E-04, -4.444662E-01, -1.966563E-04, +4.000000E-04, +0.000000E+00, +8.000000E-04, -1.966563E-04, +4.000000E-04, -3.933126E-04 });

  private static IVector uniformTractionHardeningTestsStressNodalSolution = new IVector(new double[] { +1.090912E+01, +6.749038E-05, +0.000000E+00 });
  private static IVector uniformTractionHardeningTestsStrainNodalSolution = new IVector(new double[] { +5.000000E-03, -2.336325E-03, +0.000000E+00 });

  private static IVector uniformTractionHardeningTestsBoundarySolution = new IVector(new double[] { -1.090909E+01, +0.000000E+00, +5.000000E-03, +0.000000E+00, +5.000000E-03, -2.336325E-03,
      -1.090909E+01, -2.336325E-03, -1.090909E+01, -1.168162E-03, +2.500000E-03, +0.000000E+00, +5.000000E-03, -1.168162E-03, +2.500000E-03, -2.336325E-03 });

}