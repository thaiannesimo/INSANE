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

package br.ufmg.dees.insane.predefinedmodels.modelsfem;

import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.problemdriver.Parametric;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhysicallyNonLinear;
import br.ufmg.dees.insane.predefinedmodels.loadings.FemLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel;
import br.ufmg.dees.insane.predefinedmodels.meshingfem.FemMesh;
import br.ufmg.dees.insane.predefinedmodels.selectors.AnalysisSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.ConstitutiveModelSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;

import java.util.ArrayList;

/**
 * FemModelInstance class.
 **/
public abstract class FemModelInstance {

  private static Integer sizeFactor = 1;
  private static String factorLessCode = "";
  private static ArrayList<FemMesh> femMesh;

  /**
   * create.
   * @param model A BemModel.
   * @param solution A Solution.
   * @param discretizationFactor An integer defining the overall discretization factor.
   * @param sFactor An integer defining an overall size factor.
   */
  public void create(FemModel model, Solution solution, int discretizationFactor, Integer sFactor) {

    sizeFactor = sFactor;

    femMesh = new ArrayList<FemMesh>();

    if (SolverPreDefinedModel.getAnalysis().equals(AnalysisSelector.STEADY_STATE)) {
      model.setProblemDriver(new Parametric());
    }
    if (SolverPreDefinedModel.getAnalysis().equals(AnalysisSelector.STATIC_EQUILIBRIUM_PATH)) {
      model.setProblemDriver(new PhysicallyNonLinear());
    }

    // ---------------------------------------------------------------

    setUpModelParameters(model);
    MaterialSelector.set(model, solution);
    ConstitutiveModelSelector.set(model, solution);

    PrescribedDegeneration dgn = new PrescribedDegeneration();
    dgn.setOriginalLabel("PrescribedDegeneration");
    dgn.setMaterial(model.getMaterialsList().get(0));
    model.add(dgn);

    if (SolverPreDefinedModel.getFolderWithModelParameters()) {
      setModelIdentification(model);
    }

    if (!setUpMaterialParameters(model)) {
      throw new UnsupportedOperationException("\n\nUnable to set material parameters. \nUndefined material for chosen model. \n\n");
    }

    // ---------------------------------------------------------------

    setUpGeometryAndDiscretizationParameters(model, femMesh, discretizationFactor);
    for (int i = 0; i < femMesh.size(); i++) {
      femMesh.get(i).createDomainNodesAndElements();
    }

    setParticularBoundaryConditions(femMesh);

    // ---------------------------------------------------------------

    FemLoadings.setUpLoadingObjects(model);
    setUpLoadings(femMesh);

    // ---------------------------------------------------------------

    setDifferentMaterial(model);

    // ---------------------------------------------------------------

    if (!SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.NONE)) {
      setIterativeStrategy(solution);
    }

    // ---------------------------------------------------------------

    model.setLabel(model.getLabel() + "_" + SolverPreDefinedModel.getAnalysis());

  }

  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------

  /**
   * setModelIdentification.
   * @param model A BemModel.
   **/
  public abstract void setModelIdentification(Model model);

  /**
   * setUpModelParameters.
   * @param model A BemModel.
   **/
  public abstract void setUpModelParameters(Model model);

  /**
   * setUpMaterialParameters.
   * @param model A BemModel.
   * @return A boolean.
   */
  public abstract boolean setUpMaterialParameters(Model model);

  /**
   * setDifferentMaterial.
   * @param model A Model.
   **/
  public void setDifferentMaterial(Model model) {
  }

  /**
   * setUpGeometryAndDiscretizationParameters.
   * @param model A BemModel.
   * @param femMesh An ArrayList of FemMesh.
   * @param discretizationFactor An integer defining an overall discretization factor.
   */
  public abstract void setUpGeometryAndDiscretizationParameters(Model model, ArrayList<FemMesh> femMesh, Integer discretizationFactor);

  /**
   * setUpLoadings.
   * @param femMesh An ArrayList of FemMesh.
   **/
  public abstract void setUpLoadings(ArrayList<FemMesh> femMesh);

  /**
   * setParticularBoundaryConditions.
   * @param femMesh An ArrayList of FemMesh.
   **/
  public void setParticularBoundaryConditions(ArrayList<FemMesh> femMesh) {
  }

  /**
   * setIterativeStrategyParameters.
   * @param solution A Solution.
   * @return A boolean.
   */
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {
    return false;
  }

  /**
   * getSizeFactor.
   * @return The sizeFactor model code.
   **/
  public Integer getSizeFactor() {
    return sizeFactor;
  }

  /**
   * setFactorLessCode.
   * @param s A string.
   **/
  public void setFactorLessCode(String s) {
    factorLessCode = s;
  }

  /**
   * setIterativeStrategy.
   * @param solution A Solution.
   **/
  public void setIterativeStrategy(Solution solution) {

    if (solution instanceof StaticEquilibriumPath) {

      if (SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.LOAD_CONTROL)) {
        IterativeStrategySelector.setUplIterativeStrategy(1.0, (StaticEquilibriumPath) solution);
        return;

      } else if (setIterativeStrategyParameters((StaticEquilibriumPath) solution)) {
        return;

      } else {
        System.out.print("\nUnable to set iterative strategy. \n" + "Chosen model does not define chosen strategy. Choose another type of iterative strategy. \n\n");
        throw new UnsupportedOperationException();

      }
    }

  }

  /**
   * getModelLabel.
   * @param model A FemModel.
   * @return A String.
   */
  public static String getModelLabel(Model model) {

    String s = "";

    if (SolverPreDefinedModel.getFolderWithModelParameters()) {
      s += factorLessCode + "_";
    }

    if (model.getGlobalAnalysisModel().getDominion() == 2) {
      s += SolverPreDefinedModel.getShapeType2D();
    }
    if (model.getGlobalAnalysisModel().getDominion() == 3) {
      s += SolverPreDefinedModel.getShapeType3D();
    }

    if (SolverPreDefinedModel.getAnalysis().equals(AnalysisSelector.STATIC_EQUILIBRIUM_PATH)) {
      s += "_" + SolverPreDefinedModel.getIterativeStrategy();
    }

    s += "_" + SolverPreDefinedModel.getMaterial();

    return s;

  }

}