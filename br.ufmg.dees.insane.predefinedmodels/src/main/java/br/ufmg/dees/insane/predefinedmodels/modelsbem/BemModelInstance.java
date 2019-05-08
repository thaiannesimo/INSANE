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

package br.ufmg.dees.insane.predefinedmodels.modelsbem;

import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.loadings.BemLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.BoundaryContinuity;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.DomainContinuity;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.ElementsGeometry2DSelector;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.predefinedmodels.selectors.AnalysisSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.ConstitutiveModelSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.ShapeTypeSelector;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * A BEM model instance.
 */
public abstract class BemModelInstance {

  private static Integer sizeFactor = 1;
  private static String factorLessCode = "";
  private static String loadCode = "";
  private static ArrayList<BemMesh> bemMesh;

  /**
   * create.
   * @param model A BemModel.
   * @param solution A Solution.
   * @param discretizationFactor An integer defining the overall discretization factor.
   * @param sfactor An integer defining an overall size factor.
   */
  public void create(BemModel model, Solution solution, int discretizationFactor, Integer sfactor) {

    sizeFactor = sfactor;

    bemMesh = new ArrayList<BemMesh>();
    model.setProblemDriver(new BemProblemDriver());

    // ---------------------------------------------------------------

    setUpModelParameters(model);
    MaterialSelector.set(model, solution);
    ConstitutiveModelSelector.set(model, solution);

    if (Solver.getFolderWithModelParameters()) {
      setModelIdentification(model);
    }

    if (!setUpMaterialParameters(model)) {
      throw new UnsupportedOperationException("\n\nUnable to set material parameters. \nUndefined material for chosen model. \n\n");
    }

    // ---------------------------------------------------------------

    setUpGeometryAndDiscretizationParameters(model, bemMesh, discretizationFactor);

    for (int i = 0; i < bemMesh.size(); i++) {
      bemMesh.get(i).createBoundaryNodesAndElements();
    }

    setParticularBoundaryConditions(bemMesh);

    // ---------------------------------------------------------------

    if (Solver.getDomainDiscretization()) {
      setUpDomainGeometryAndDiscretizationParameters(bemMesh);
      for (int i = 0; i < bemMesh.size(); i++) {
        bemMesh.get(i).createDomainNodesAndElements();
      }
    }

    AnalysisSelector.changeModelDueToChosenSolution(model, Solver.getProgressiveCellActivation());

    activateParticularCells(model);

    // ---------------------------------------------------------------

    BemLoadings.setUpLoadingObjects(model);
    setUpLoadings(bemMesh);

    // ---------------------------------------------------------------

    if (Solver.getAllowStrayNodes()) {
      setUpInternalControlNodesForTests(model);
    }
    
    if (Solver.getInternalPoints()) { 
      setUpInternalPoints(model); 
    }


    setDifferentMaterialOnNodesDgn(model);

    // ---------------------------------------------------------------

    if (Solver.getBoundaryElementsContinuity().equals(BoundaryContinuity.AS_DEFINED_BY_MODEL)) {
      setModelParticularBoundaryDiscontinuity(bemMesh);
    } else {
      for (int i = 0; i < bemMesh.size(); i++) {
        bemMesh.get(i).setImposedElementDiscontinuities();
      }
    }

    if (Solver.getDomainElementsContinuity().equals(DomainContinuity.AS_DEFINED_BY_MODEL)) {
      setModelParticularDomainDiscontinuity(bemMesh);
    } else {
      for (int i = 0; i < bemMesh.size(); i++) {
        bemMesh.get(i).setImposedElementDiscontinuities();
      }
    }

    if (!Solver.getIterativeStrategy().equals(IterativeStrategySelector.NONE)) {
      setIterativeStrategy(solution);
    }

    if (Solver.getJumpStartLoad()) {
      setIterativeStrategyElasticJumpStart(solution);
    }

    // ---------------------------------------------------------------

    model.setLabel(model.getLabel() + "_" + Solver.getAnalysis());

  }

  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------

  /**
   * setModelIdentification.
   * @param model A BemModel.
   */
  public abstract void setModelIdentification(BemModel model);

  /**
   * setUpModelParameters.
   * @param model A BemModel.
   */
  public abstract void setUpModelParameters(BemModel model);

  /**
   * setUpMaterialParameters.
   * @param model A BemModel.
   * @return A boolean.
   */
  public abstract boolean setUpMaterialParameters(BemModel model);

  /**
   * setUpGeometryAndDiscretizationParameters.
   * @param model A BemModel.
   * @param bemMesh An ArrayList.
   * @param discretizationFactor An integer defining an overall discretization factor.
   */
  public abstract void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor);

  /**
   * setUpLoadings.
   * @param bemMesh An ArrayList.
   */
  public abstract void setUpLoadings(ArrayList<BemMesh> bemMesh);

  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------

  /**
   * setParticularBoundaryConditions.
   * @param bemMesh An ArrayList.
   */
  public void setParticularBoundaryConditions(ArrayList<BemMesh> bemMesh) {
  }

  /**
   * setUpDomainGeometryAndDiscretizationParameters.
   * @param bemMesh An ArrayList.
   */
  public void setUpDomainGeometryAndDiscretizationParameters(ArrayList<BemMesh> bemMesh) {
  }

  /**
   * setUpInternalControlNodesForTests.
   * @param model A BemModel.
   */
  public void setUpInternalControlNodesForTests(BemModel model) {
  }
  
  /**
   * setUpInternalPoints.
   * @param model A BemModel.
   */
  public void setUpInternalPoints(BemModel model) {   
  }

  /**
   * setDifferentMaterialOnNodesDgn.
   * @param model A BemModel.
   */
  public void setDifferentMaterialOnNodesDgn(BemModel model) {
  }

  /**
   * setModelParticularBoundaryDiscontinuity.
   * @param bemMesh An ArrayList<.
   */
  public void setModelParticularBoundaryDiscontinuity(ArrayList<BemMesh> bemMesh) {
  }

  /**
   * setModelParticularDomainDiscontinuity.
   * @param bemMesh An ArrayList.
   */
  public void setModelParticularDomainDiscontinuity(ArrayList<BemMesh> bemMesh) {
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
   * setIterativeStrategyElasticJumpStartParameters.
   * @param solution A Solution.
   * @return A boolean.
   */
  public boolean setIterativeStrategyElasticJumpStartParameters(StaticEquilibriumPath solution) {
    return false;
  }

  /**
   * A method to activate some chosen internal elements (cells).
   * @param model A BemModel.
   */
  public void activateParticularCells(BemModel model) {
  }

  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------

  /**
   * getSizeFactor.
   * @return The sizeFactor model code.
   */
  public Integer getSizeFactor() {
    return sizeFactor;
  }

  /**
   * A method to set a string for factorLessCode.
   * @param str A string
   */
  public void setFactorLessCode(String str) {
    factorLessCode = str;
  }

  /**
   * A method to set a string for LoadCode.
   * @param str A string
   */
  public void setLoadCode(String str) {
    loadCode = str;
  }

  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------

  /**
   * setIterativeStrategy.
   * @param solution A Solution.
   */
  public void setIterativeStrategy(Solution solution) {

    if (solution instanceof StaticEquilibriumPath) {

      if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.LOAD_CONTROL)) {
        IterativeStrategySelector.setUplIterativeStrategy(1.0, (StaticEquilibriumPath) solution);
        return;

      } else if (setIterativeStrategyParameters((StaticEquilibriumPath) solution)) {
        return;

      } else {
        System.out.print("\nUnable to set iterative strategy. \n" + "Chosen model does not define chosen strategy. " + "Choose another type of iterative strategy. \n\n");
        throw new UnsupportedOperationException();

      }
    }

  }

  /**
   * setIterativeStrategyElasticJumpStart.
   * @param solution A Solution.
   */
  public void setIterativeStrategyElasticJumpStart(Solution solution) {

    if (solution instanceof StaticEquilibriumPath) {

      if (setIterativeStrategyElasticJumpStartParameters((StaticEquilibriumPath) solution)) {
        return;

      } else {
        System.out.print("\nUnable to set elastic jump start. \n" + "Chosen model does not define elastic jump start for chosen iterative strategy. \n" + "Set JUMP_START_LOAD option to false or "
            + "choose another type of iterative strategy. \n\n");
        throw new UnsupportedOperationException();

      }
    }

    System.out
        .print("\nUnable to set elastic jump start. \n" + "Chosen solution is incompatible with an elastic jump start. \n" + "Set JUMP_START_LOAD to false, or choose another type of solution. \n\n");
    throw new UnsupportedOperationException();

  }

  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------

  /**
   * getModelLabel.
   * @param model A BemModel.
   * @return A String.
   */
  public static String getModelLabel(BemModel model) {

    String str = "";

    if (!loadCode.equals("")) {
      str += loadCode + "_";
    }

    if (Solver.getFolderWithModelParameters()) {
      str += factorLessCode + "_";
    }

    if (Solver.getDomainDiscretization()) {
      str += "D_";
      if (model.getGlobalAnalysisModel().getDominion() == 2) {
        if (Solver.getElementsGeometry2D().equals(ElementsGeometry2DSelector.QUADRILATERAL)) {
          str += "QuaCe_";
        }
        if (Solver.getElementsGeometry2D().equals(ElementsGeometry2DSelector.TRIANGULAR)) {
          str += "TriCe_";
        }
        if (Solver.getShapeType2D().equals(ShapeTypeSelector.CONSTANT)) {
          str += "CONSTCell_";
        }
      }
    }

    if (Solver.getAllowStrayNodes()) {
      str += "SN_";
    }

    if (model.getGlobalAnalysisModel().getDominion() == 2) {
      str += Solver.getShapeType1D() + "_";
    }
    if (model.getGlobalAnalysisModel().getDominion() == 3) {
      str += Solver.getShapeType2D() + "_" + Solver.getElementsGeometry2D();
    }

    if (Solver.getBoundaryElementsContinuity().equals(BoundaryContinuity.IMPOSE_CONTINUITY)) {
      str += "_BImCon";
    } else if (Solver.getBoundaryElementsContinuity().equals(BoundaryContinuity.IMPOSE_DISCONTINUITY)) {
      str += "_BImDis" + Solver.getBoundaryLambda();
    } else if (Solver.getBoundaryElementsContinuity().equals(BoundaryContinuity.IMPOSE_DISCONTINUITY_ONLY_AT_CORNERS)) {
      DecimalFormat exp = new DecimalFormat("0.00");
      str += "_BImDisOaC" + Solver.getBoundaryLambda() + "w" + exp.format(Solver.getBoundaryDeltaTheta());
    }

    if (Solver.getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_CONTINUITY)) {
      str += "_DImCon";
    } else if (Solver.getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_DISCONTINUITY)) {
      str += "_DImDis" + Solver.getDomainLambda();
    } else if (Solver.getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_DISCONTINUITY_ONLY_AT_BOUNDARIES)) {
      str += "_DImDisOaB" + Solver.getDomainLambda();
    } else if (Solver.getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_DISCONTINUITY_ONLY_IN_DOMAIN)) {
      str += "_DImDisOaD" + Solver.getDomainLambda();
    }

    str += "_" + Solver.getBemAssembler();

    if (!Solver.getFirstBie().equals(BemProblemDriver.NONE)) {
      str += "_[" + Solver.getFirstBie() + "-" + Solver.getFirstBieBoundaryFormulation() + "-" + Solver.getFirstBieDomainFormulation() + "]";
    }

    if (!Solver.getSecondBie().equals(BemProblemDriver.NONE)) {
      str += "_[" + Solver.getSecondBie() + "-" + Solver.getSecondBieBoundaryFormulation() + "-" + Solver.getSecondBieDomainFormulation() + "]";
    }

    if (Solver.getAnalysis().equals(AnalysisSelector.STATIC_EQUILIBRIUM_PATH)) {

      str += "_" + Solver.getNonLinearInitialField();

      str += "_" + Solver.getIterativeStrategy();

      if (Solver.getJumpStartLoad()) {
        str += "J";
      }

    }

    str += "_" + Solver.getMaterial();

    return str;

  }

  /**
   * Locate nodes.
   */
  public static void locateAllNodesOnPerimeter() {

    double accumlatedPerimeter = 0.0;

    for (int j = 0; j < bemMesh.size(); j++) {
      accumlatedPerimeter = bemMesh.get(j).locateAllNodesOnPerimeter(accumlatedPerimeter);
    }
    for (int j = 0; j < bemMesh.size(); j++) {
      if (bemMesh.get(j) instanceof BemMesh2D) {
        boundaryNodesReorganization(bemMesh.get(j).getModel());
      }
    }

  }

  /**
   * boundaryNodesReorganization.
   * @param model A BemModel.
   */
  private static void boundaryNodesReorganization(BemModel model) {

    ArrayList<Node> tempNodesList = new ArrayList<Node>();

    while (model.getNumberOfActiveBoundaryNodes() != 0) {

      BemNode bn = getFisrtActiveNode(model);
      double pt = bn.getNodeValues(GeometryEdge.ETA).getDoublePointValue(0);

      for (Iterator<Node> nl = model.getNodesList().iterator(); nl.hasNext();) {
        BemNode cp = (BemNode) nl.next();
        if (!cp.isInternal()) {
          if (cp.getNodeValues(GeometryEdge.ETA).getDoublePointValue(0) <= pt) {
            pt = cp.getNodeValues(GeometryEdge.ETA).getDoublePointValue(0);
            bn = cp;
          }
        }
      }

      if (!tempNodesList.contains(bn)) {
        tempNodesList.add(bn);
        model.getNodesList().remove(bn);
      }
    }

    for (Iterator<Node> nl = model.getNodesList().iterator(); nl.hasNext();) {
      tempNodesList.add(nl.next());
    }

    model.getNodesList().clear();

    for (Iterator<Node> nl = tempNodesList.iterator(); nl.hasNext();) {
      model.getNodesList().add(nl.next());
    }

  }

  /**
   * getFisrtActiveNode.
   * @param model A BemModel.
   * @return A BemNode.
   */
  private static BemNode getFisrtActiveNode(BemModel model) {
    for (Iterator<Node> nl = model.getNodesList().iterator(); nl.hasNext();) {
      BemNode cp = (BemNode) nl.next();
      if (cp.isActive() && !cp.isInternal()) {
        return cp;
      }
    }
    throw new UnsupportedOperationException();
  }

}
