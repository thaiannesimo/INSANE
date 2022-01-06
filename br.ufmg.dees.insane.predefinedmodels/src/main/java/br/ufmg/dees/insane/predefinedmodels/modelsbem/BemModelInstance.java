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
import br.ufmg.dees.insane.model.bemmodel.element.Bem3dCellWithEmbeddedDiscont;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.loadings.BemLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel.BoundaryContinuity;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel.DomainContinuity;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel.ElementsGeometry2DSelector;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh3D;
import br.ufmg.dees.insane.predefinedmodels.selectors.AnalysisSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.ConstitutiveModelSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.ShapeTypeSelector;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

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

    if (SolverPreDefinedModel.getFolderWithModelParameters()) {
      setModelIdentification(model);
    }

    if (!setUpMaterialParameters(model)) {
      throw new UnsupportedOperationException("\n\nUnable to set material parameters. \nUndefined material for chosen model. \n\n");
    }

    // --------------------------------------------------------------- BOUNDARY

    setUpGeometryAndDiscretizationParameters(model, bemMesh, discretizationFactor);

    for (int i = 0; i < bemMesh.size(); i++) {
      bemMesh.get(i).createBoundaryNodesAndElements();
    }

    setParticularBoundaryConditions(bemMesh);

    // --------------------------------------------------------------- DOMAIN

    if (SolverPreDefinedModel.getDomainDiscretization()) {
      setUpDomainGeometryAndDiscretizationParameters(bemMesh);
      for (int i = 0; i < bemMesh.size(); i++) {
        bemMesh.get(i).createDomainNodesAndElements();
      }
    }
    
    // Remove internal surface elements from a 3D BemModel (keep internal 3d cells)
    if (bemMesh.get(0) instanceof BemMesh3D) {
      for (int i = 0; i < model.getElementsList().size(); i++) {
        BemElement anElement = (BemElement) model.getElementsList().get(i);
        if (anElement.isInternal() && !anElement.isActive()) {
          model.getElementsList().remove(i);
          i--;
        }
      } //-- end for (each elemen)
    } //-- end if (3D)
    

    AnalysisSelector.changeModelDueToChosenSolution(model, SolverPreDefinedModel.getProgressiveCellActivation());

    activateParticularCells(model);
    
    setInternalElementsAsCells(model);
    
    
    // ---------------------------------------------------------------

    BemLoadings.setUpLoadingObjects(model);
    setUpLoadings(bemMesh);

    // ---------------------------------------------------------------

    if (SolverPreDefinedModel.getAllowStrayNodes()) {
      setUpInternalControlNodesForTests(model);
    }
    
    if (SolverPreDefinedModel.getInternalPoints()) { 
      setUpInternalPoints(model); 
    }


    setDifferentMaterialOnNodesDgn(model);

    // ---------------------------------------------------------------

    if (SolverPreDefinedModel.getBoundaryElementsContinuity().equals(BoundaryContinuity.AS_DEFINED_BY_MODEL)) {
      setModelParticularBoundaryDiscontinuity(bemMesh);
    } else {
      for (int i = 0; i < bemMesh.size(); i++) {
        bemMesh.get(i).setImposedElementDiscontinuities();
      }
    }

    if (SolverPreDefinedModel.getDomainElementsContinuity().equals(DomainContinuity.AS_DEFINED_BY_MODEL)) {
      setModelParticularDomainDiscontinuity(bemMesh);
//    } else {
//      for (int i = 0; i < bemMesh.size(); i++) {
//        bemMesh.get(i).setImposedElementDiscontinuities();
//      }
    }

    if (!SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.NONE)) {
      setIterativeStrategy(solution);
    }

    if (SolverPreDefinedModel.getJumpStartLoad()) {
      setIterativeStrategyElasticJumpStart(solution);
    }

    // ---------------------------------------------------------------

    model.setLabel(model.getLabel() + "_" + SolverPreDefinedModel.getAnalysis());

  }

  /**
   * Set internal elements in a list of cells in BemModel
   * @param model a BemModel
   */
  private void setInternalElementsAsCells(BemModel model) {
    ArrayList<BemElement> cells = new ArrayList<BemElement>();
    for (int i = 0; i < model.getElementsList().size(); i++) {
      BemElement e = (BemElement) model.getElementsList().get(i);
      if (e.isInternal()) {
        cells.add(e);
      }
    }    
    model.setCellsList(cells);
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
    if (!SolverPreDefinedModel.getSolve()) {
      // Activating all automatic generated internal cells, if the model has not being solved, for beter visualization.
      String fieldLabel = "field";
      fieldLabel = BemElement.INITIAL_FIELD;
      model.activateAllInternalElements(fieldLabel);
    }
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

      if (SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.LOAD_CONTROL)) {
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

    if (SolverPreDefinedModel.getFolderWithModelParameters()) {
      str += factorLessCode + "_";
    }

    if (SolverPreDefinedModel.getDomainDiscretization()) {
      str += "D_";
      if (model.getGlobalAnalysisModel().getDominion() == 2) {
        if (SolverPreDefinedModel.getElementsGeometry2D().equals(ElementsGeometry2DSelector.QUADRILATERAL)) {
          str += "QuaCe_";
        }
        if (SolverPreDefinedModel.getElementsGeometry2D().equals(ElementsGeometry2DSelector.TRIANGULAR)) {
          str += "TriCe_";
        }
        if (SolverPreDefinedModel.getShapeType2D().equals(ShapeTypeSelector.CONSTANT)) {
          str += "CONSTCell_";
        }
      }
    }

    if (SolverPreDefinedModel.getAllowStrayNodes()) {
      str += "SN_";
    }

    if (model.getGlobalAnalysisModel().getDominion() == 2) {
      str += SolverPreDefinedModel.getShapeType1D() + "_";
    }
    if (model.getGlobalAnalysisModel().getDominion() == 3) {
      str += SolverPreDefinedModel.getShapeType2D() + "_" + SolverPreDefinedModel.getElementsGeometry2D();
    }

    if (SolverPreDefinedModel.getBoundaryElementsContinuity().equals(BoundaryContinuity.IMPOSE_CONTINUITY)) {
      str += "_BImCon";
    } else if (SolverPreDefinedModel.getBoundaryElementsContinuity().equals(BoundaryContinuity.IMPOSE_DISCONTINUITY)) {
      str += "_BImDis" + SolverPreDefinedModel.getBoundaryLambda();
    } else if (SolverPreDefinedModel.getBoundaryElementsContinuity().equals(BoundaryContinuity.IMPOSE_DISCONTINUITY_ONLY_AT_CORNERS)) {
      DecimalFormat exp = new DecimalFormat("0.00");
      str += "_BImDisOaC" + SolverPreDefinedModel.getBoundaryLambda() + "w" + exp.format(SolverPreDefinedModel.getBoundaryDeltaTheta());
    }

    if (SolverPreDefinedModel.getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_CONTINUITY)) {
      str += "_DImCon";
    } else if (SolverPreDefinedModel.getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_DISCONTINUITY)) {
      str += "_DImDis" + SolverPreDefinedModel.getDomainLambda();
    } else if (SolverPreDefinedModel.getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_DISCONTINUITY_ONLY_AT_BOUNDARIES)) {
      str += "_DImDisOaB" + SolverPreDefinedModel.getDomainLambda();
    } else if (SolverPreDefinedModel.getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_DISCONTINUITY_ONLY_IN_DOMAIN)) {
      str += "_DImDisOaD" + SolverPreDefinedModel.getDomainLambda();
    }

    str += "_" + SolverPreDefinedModel.getBemAssembler();

    if (!SolverPreDefinedModel.getFirstBie().equals(BemProblemDriver.NONE)) {
      str += "_[" + SolverPreDefinedModel.getFirstBie() + "-" + SolverPreDefinedModel.getFirstBieBoundaryFormulation() + "-" + SolverPreDefinedModel.getFirstBieDomainFormulation() + "]";
    }

    if (!SolverPreDefinedModel.getSecondBie().equals(BemProblemDriver.NONE)) {
      str += "_[" + SolverPreDefinedModel.getSecondBie() + "-" + SolverPreDefinedModel.getSecondBieBoundaryFormulation() + "-" + SolverPreDefinedModel.getSecondBieDomainFormulation() + "]";
    }

    if (SolverPreDefinedModel.getAnalysis().equals(AnalysisSelector.STATIC_EQUILIBRIUM_PATH)) {

      str += "_" + SolverPreDefinedModel.getNonLinearInitialField();

      str += "_" + SolverPreDefinedModel.getIterativeStrategy();

      if (SolverPreDefinedModel.getJumpStartLoad()) {
        str += "J";
      }

    }

    str += "_" + SolverPreDefinedModel.getMaterial();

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
