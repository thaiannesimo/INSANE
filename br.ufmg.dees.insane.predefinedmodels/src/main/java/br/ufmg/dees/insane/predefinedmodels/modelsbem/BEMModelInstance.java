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
import br.ufmg.dees.insane.predefinedmodels.loadings.BEMLoadings;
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

/**  */
public abstract class BEMModelInstance {

  private static Integer sizeFactor = 1;
  private static String factorLessCode = "";
  private static String loadCode = "";
  private static ArrayList<BemMesh> bemMesh;

  /**
   * @param model A BemModel.
   * @param solution A Solution.
   * @param discretizationFactor An integer defining the overall discretization
   *          factor.
   * @param sFactor An integer defining an overall size factor.
   */
  public void create(BemModel model, Solution solution, int discretizationFactor, Integer sFactor) {

    sizeFactor = sFactor;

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
      throw new UnsupportedOperationException(
          "\n\nUnable to set material parameters. \nUndefined material for chosen model. \n\n");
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

    BEMLoadings.setUpLoadingObjects(model);
    setUpLoadings(bemMesh);

    // ---------------------------------------------------------------

    if (Solver.getAllowStrayNodes()) {
      setUpInternalControlNodesForTests(model);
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

  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------

  /** @param model A BemModel. */
  public abstract void setModelIdentification(BemModel model);

  /** @param model A BemModel. */
  public abstract void setUpModelParameters(BemModel model);

  /**
   * @param model A BemModel.
   * @return A boolean.
   */
  public abstract boolean setUpMaterialParameters(BemModel model);

  /**
   * @param model A BemModel.
   * @param bemMesh An ArrayList<BemMeshing>.
   * @param discretizationFactor An integer defining an overall discretization
   *          factor.
   */
  public abstract void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor);

  /** @param bemMesh An ArrayList<BemMeshing>. */
  public abstract void setUpLoadings(ArrayList<BemMesh> bemMesh);

  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------

  /** @param bemMesh An ArrayList<BemMesh>. */
  public void setParticularBoundaryConditions(ArrayList<BemMesh> bemMesh) {
  }

  /** @param bemMesh An ArrayList<BemMesh>. */
  public void setUpDomainGeometryAndDiscretizationParameters(ArrayList<BemMesh> bemMesh) {
  }

  /** @param model A BemModel. */
  public void setUpInternalControlNodesForTests(BemModel model) {
  }

  /** @param model A BemModel. */
  public void setDifferentMaterialOnNodesDgn(BemModel model) {
  }

  /** @param bemMesh An ArrayList<BemMesh>. */
  public void setModelParticularBoundaryDiscontinuity(ArrayList<BemMesh> bemMesh) {
  }

  /** @param bemMesh An ArrayList<BemMesh>. */
  public void setModelParticularDomainDiscontinuity(ArrayList<BemMesh> bemMesh) {
  }

  /**
   * @param solution A Solution.
   * @return A boolean.
   */
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {
    return false;
  }

  /**
   * @param solution A Solution.
   * @return A boolean.
   */
  public boolean setIterativeStrategyElasticJumpStartParameters(StaticEquilibriumPath solution) {
    return false;
  }

  /**
   * A method to activate some chosen internal elements (cells).
   * 
   * @param model A BemModel.
   */
  public void activateParticularCells(BemModel model) {
  }

  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------

  /** @return The sizeFactor model code. */
  public Integer getSizeFactor() {
    return sizeFactor;
  }

  /** @param s A string */
  public void setFactorLessCode(String s) {
    factorLessCode = s;
  }

  /** @param s A string */
  public void setLoadCode(String s) {
    loadCode = s;
  }

  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------

  /** @param solution A Solution. */
  public void setIterativeStrategy(Solution solution) {

    if (solution instanceof StaticEquilibriumPath) {

      if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.LOAD_CONTROL)) {
        IterativeStrategySelector.setUplIterativeStrategy(1.0, (StaticEquilibriumPath) solution);
        return;

      } else if (setIterativeStrategyParameters((StaticEquilibriumPath) solution)) {
        return;

      } else {
        System.out.print("\nUnable to set iterative strategy. \n"
            + "Chosen model does not define chosen strategy. Choose another type of iterative strategy. \n\n");
        throw new UnsupportedOperationException();

      }
    }

  }

  /** @param solution A Solution. */
  public void setIterativeStrategyElasticJumpStart(Solution solution) {

    if (solution instanceof StaticEquilibriumPath) {

      if (setIterativeStrategyElasticJumpStartParameters((StaticEquilibriumPath) solution)) {
        return;

      } else {
        System.out.print("\nUnable to set elastic jump start. \n"
            + "Chosen model does not define elastic jump start for chosen iterative strategy. \n"
            + "Set JUMP_START_LOAD option to false or choose another type of iterative strategy. \n\n");
        throw new UnsupportedOperationException();

      }
    }

    System.out.print(
        "\nUnable to set elastic jump start. \n" + "Chosen solution is incompatible with an elastic jump start. \n"
            + "Set JUMP_START_LOAD to false, or choose another type of solution. \n\n");
    throw new UnsupportedOperationException();

  }

  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------

  /**
   * @param model A BemModel.
   * @return A String.
   */
  public static String getModelLabel(BemModel model) {

    String s = "";

    if (!loadCode.equals("")) {
      s += loadCode + "_";
    }

    if (Solver.getFolderWithModelParameters()) {
      s += factorLessCode + "_";
    }

    if (Solver.getDomainDiscretization()) {
      s += "D_";
      if (model.getGlobalAnalysisModel().getDominion() == 2) {
        if (Solver.getElementsGeometry2D().equals(ElementsGeometry2DSelector.QUADRILATERAL)) {
          s += "QuaCe_";
        }
        if (Solver.getElementsGeometry2D().equals(ElementsGeometry2DSelector.TRIANGULAR)) {
          s += "TriCe_";
        }
        if (Solver.getShapeType2D().equals(ShapeTypeSelector.CONSTANT)) {
          s += "CONSTCell_";
        }
      }
    }

    if (Solver.getAllowStrayNodes()) {
      s += "SN_";
    }

    if (model.getGlobalAnalysisModel().getDominion() == 2) {
      s += Solver.getShapeType1D() + "_";
    }
    if (model.getGlobalAnalysisModel().getDominion() == 3) {
      s += Solver.getShapeType2D() + "_" + Solver.getElementsGeometry2D();
    }

    if (Solver.getBoundaryElementsContinuity().equals(BoundaryContinuity.IMPOSE_CONTINUITY)) {
      s += "_BImCon";
    } else if (Solver.getBoundaryElementsContinuity().equals(BoundaryContinuity.IMPOSE_DISCONTINUITY)) {
      s += "_BImDis" + Solver.getBoundaryLambda();
    } else if (Solver.getBoundaryElementsContinuity().equals(BoundaryContinuity.IMPOSE_DISCONTINUITY_ONLY_AT_CORNERS)) {
      DecimalFormat exp = new DecimalFormat("0.00");
      s += "_BImDisOaC" + Solver.getBoundaryLambda() + "w" + exp.format(Solver.getBoundaryDeltaTheta());
    }

    if (Solver.getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_CONTINUITY)) {
      s += "_DImCon";
    } else if (Solver.getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_DISCONTINUITY)) {
      s += "_DImDis" + Solver.getDomainLambda();
    } else if (Solver.getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_DISCONTINUITY_ONLY_AT_BOUNDARIES)) {
      s += "_DImDisOaB" + Solver.getDomainLambda();
    } else if (Solver.getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_DISCONTINUITY_ONLY_IN_DOMAIN)) {
      s += "_DImDisOaD" + Solver.getDomainLambda();
    }

    s += "_" + Solver.getBemAssembler();

    if (!Solver.getFirstBie().equals(BemProblemDriver.NONE)) {
      s += "_[" + Solver.getFirstBie() + "-" + Solver.getFirstBieBoundaryFormulation() + "-"
          + Solver.getFirstBieDomainFormulation() + "]";
    }

    if (!Solver.getSecondBie().equals(BemProblemDriver.NONE)) {
      s += "_[" + Solver.getSecondBie() + "-" + Solver.getSecondBieBoundaryFormulation() + "-"
          + Solver.getSecondBieDomainFormulation() + "]";
    }

    if (Solver.getAnalysis().equals(AnalysisSelector.STATIC_EQUILIBRIUM_PATH)) {

      s += "_" + Solver.getNonLinearInitialField();

      s += "_" + Solver.getIterativeStrategy();

      if (Solver.getJumpStartLoad()) {
        s += "J";
      }

    }

    s += "_" + Solver.getMaterial();

    return s;

  }

  /** */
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

  /** @param model A BemModel. */
  private static void boundaryNodesReorganization(BemModel model) {

    ArrayList<Node> tempNodesList = new ArrayList<Node>();

    while (model.getNumberOfActiveBoundaryNodes() != 0) {

      BemNode n = getFisrtActiveNode(model);
      double p = n.getNodeValues(GeometryEdge.ETA).getDoublePointValue(0);

      for (Iterator<Node> nl = model.getNodesList().iterator(); nl.hasNext();) {
        BemNode c = (BemNode) nl.next();
        if (!c.isInternal()) {
          if (c.getNodeValues(GeometryEdge.ETA).getDoublePointValue(0) <= p) {
            p = c.getNodeValues(GeometryEdge.ETA).getDoublePointValue(0);
            n = c;
          }
        }
      }

      if (!tempNodesList.contains(n)) {
        tempNodesList.add(n);
        model.getNodesList().remove(n);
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
   * @param model A BemModel.
   * @return A BemNode.
   */
  private static BemNode getFisrtActiveNode(BemModel model) {
    for (Iterator<Node> nl = model.getNodesList().iterator(); nl.hasNext();) {
      BemNode c = (BemNode) nl.next();
      if (c.isActive() && !c.isInternal()) {
        return c;
      }
    }
    throw new UnsupportedOperationException();
  }

}
