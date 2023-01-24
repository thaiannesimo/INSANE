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

package br.ufmg.dees.insane.model.bemmodel.element;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.IsotropicConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.BemDegenerationForCsda;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.Iterator;

/**
 * A class representing a criterion to activate internal boundary elements for non-linear analysis.
 * @since January 2015
 */
public class CellActivatorCriteria extends CellGenerationCriteria {

  /**
   * Returns a List of inactive internal elements to be activated.
   * @param model A bemModel.
   * @return newbes A list of internal elements to be activated.
   */
  public ArrayList<BemElement> check(BemModel model) {

    ArrayList<BemElement> newbes = new ArrayList<BemElement>();
    ArrayList<BemNode> elNodes = new ArrayList<BemNode>();

    if (model.getGlobalAnalysisModel().getDominion() == 2) {
      
      elNodes = getEligibleNodesList(model);

      for (BemNode node : elNodes) {
        if (checkNode(node)) {
          ArrayList<BemElement> aiie = getAdjacentInactiveInternalElements(model, node);
          for (BemElement be : aiie) {
            if (!newbes.contains(be)) {
              newbes.add(be);
            }
          }
        }
      }
     
    } else if (model.getGlobalAnalysisModel().getDominion() == 3) {
      
      newbes = getNewCellsList(model);
    
    }

    return newbes;
  }

//    ArrayList<BemElement> newbes = new ArrayList<BemElement>();
//    ArrayList<BemElement> activeCells = new ArrayList<BemElement>();
//    ArrayList<BemElement> inactivCells = new ArrayList<BemElement>();
//    ArrayList<ElementNode> elNodes = new ArrayList<ElementNode>();
//    
//    for (int i = 0; i < model.getCellsList().size(); i++) {
//      BemElement cell = model.getCellsList().get(i);
//      if (cell.isActive()) {
//        activeCells.add(cell);
//      } else {
//        inactivCells.add(cell);
//      }
//    }
//    for (BemElement active : activeCells) {
//      for (int i = 0; i < active.getIncidence().size(); i++) {
//        elNodes.add(active.getNode(i));
//      }
//    }
//    for (BemElement inactive : inactivCells) {
//      for (int i = 0; i < inactive.getIncidence().size(); i++) {
//        if (elNodes.contains(inactive.getNode(i))) {
//          newbes.add(inactive);
//        }
//      }
//    }
//    return newbes;    
//  }


  /**
   * Checks if a given node is in the non-linear regime.
   * @param node A BemNode.
   * @return a boolean.
   */
  public static boolean checkNode(BemNode node) {

    if ((node.getDgn().getRepresentation().getCm() instanceof UnifiedConstitutiveModel) && !(node.getDgn() instanceof BemDegenerationForCsda)) {

      if (((UnifiedConstitutiveModel) node.getDgn().getRepresentation().getCm()).getFilter() instanceof ElastoPlasticConstitutiveModelFilter) {
        if (((IVector) node.getDgn().getRepresentation().getConstitutiveVariables(ElastoPlasticConstitutiveModelFilter.ALPHA)).getElement(0) != 0.0) {
          return true;
        }
      } else if (((UnifiedConstitutiveModel) node.getDgn().getRepresentation().getCm()).getFilter() instanceof IsotropicConstitutiveModelFilter) {
        if ((Double) node.getDgn().getRepresentation().getConstitutiveVariables(IsotropicConstitutiveModelFilter.SDAMAGE) != 0.0) {
          return true;
        }
      }

    }

    if (node.getDgn() instanceof BemDegenerationForCsda) {
      return ((BemDegenerationForCsda) node.getDgn()).getDiscontActiveStatus();
    }

    return false;

  }

  /**
   * Returns a list of eligible nodes: nodes to be verified for activate an adjacent internal element.
   * @param model A bemmodel.
   * @return a list of eligible nodes.
   */
  public static ArrayList<BemNode> getEligibleNodesList(BemModel model) {

    ArrayList<BemNode> elNodes = new ArrayList<BemNode>();

    ArrayList<BemElement> activeElems = model.getActiveElementsList();
    ArrayList<BemElement> inactiveCells = model.getInactiveInternalElementsList();

    for (BemElement iie : inactiveCells) {

      IPoint3d[] bpoints = iie.getElementsBoundaryPointsList();

      for (int i = 0; i < bpoints.length; i++) {

        BemNode bn = new BemNode(bpoints[i]);

        for (BemElement ae : activeElems) {

          if (ae.coincidesWithAnElementBoundaryPoint(bn) && !(ae instanceof BemConstantElement)) {
            int incNum = ae.coincidesWithWhichBoundaryPoint(bn);
            if (!elNodes.contains((BemNode) ae.getIncidence().get(incNum).getNode())) {
              elNodes.add((BemNode) ae.getIncidence().get(incNum).getNode());
            }
          }

          if (ae.coincidesWithAnElementBoundaryPoint(bn) && ae instanceof BemConstantElement) {
            if (!elNodes.contains((BemNode) ae.getIncidence().get(0).getNode())) {
              elNodes.add((BemNode) ae.getIncidence().get(0).getNode());
            }
          }

        }

      }

    }

    return elNodes;

  }

  /**
   * Returns a list of Inactive internal elements which are adjacent to an eligible node.
   * @param model A bemmodel.
   * @param node The eligible node.
   * @return a list of elements which can be activated by the node.
   */
  public static ArrayList<BemElement> getAdjacentInactiveInternalElements(BemModel model, BemNode node) {

    ArrayList<BemElement> aiiElems = new ArrayList<BemElement>();

    ArrayList<BemElement> inactiveCells = model.getInactiveInternalElementsList();

    ArrayList<BemElement> ne = model.getNodeElements(node);

    if (node.isActive() && !(node.getDgn() instanceof BemDegenerationForCsda)) {

      for (BemElement be : ne) {

        if (be.isInternal() && !be.isActive() && !aiiElems.contains(be)) {

          aiiElems.add(be);

        } else {

          for (BemElement iie : inactiveCells) {

            IPoint3d[] bpoints = iie.getElementsBoundaryPointsList();

            for (int i = 0; i < bpoints.length; i++) {

              BemNode bn = new BemNode(bpoints[i]);

              if (be.coincidesWithAnElementBoundaryPoint(bn) && !(be instanceof BemConstantElement) && !aiiElems.contains(iie)) {
                if (be.coincidesWithWhichBoundaryPoint(bn) == be.coincidesWithWhichBoundaryPoint(node)) {
                  aiiElems.add(iie);
                }
              }

              if (be.coincidesWithAnElementBoundaryPoint(bn) && be instanceof BemConstantElement && !aiiElems.contains(iie)) {
                aiiElems.add(iie);
              }

            }

          }

        }

      }

    }

    if (node.isActive() && node.getDgn() instanceof BemDegenerationForCsda) {

      for (BemElement be : ne) {
        
        if (be instanceof BemElementWithEmbeddedDiscont) {
          
          ArrayList<ElementNode> beFinalEdge = ((BemElementWithEmbeddedDiscont) be).getGeomIncOfDiscontFinalEdge();
          BemNode n1 = (BemNode) beFinalEdge.get(0).getNode();
          BemNode n2 = (BemNode) beFinalEdge.get(1).getNode();

          for (BemElement iie : inactiveCells) {

            if (iie.coincidesWithAnElementBoundaryPoint(n1) && iie.coincidesWithAnElementBoundaryPoint(n2)) {

              ArrayList<ElementNode> iieInitialEdge = new ArrayList<ElementNode>();
              iieInitialEdge.add(((BemConstantElement) iie).getGeometricIncidences().get(iie.coincidesWithWhichBoundaryPoint(n2)));
              iieInitialEdge.add(((BemConstantElement) iie).getGeometricIncidences().get(iie.coincidesWithWhichBoundaryPoint(n1)));
              ((BemElementWithEmbeddedDiscont) iie).setGeomIncOfDiscontInitialEdge(iieInitialEdge);
              ((BemElementWithEmbeddedDiscont) iie).setInitDiscontPos(1.0 - ((BemElementWithEmbeddedDiscont) be).getFinalDiscontPos());
              aiiElems.add(iie);

            }

          }
          
        }
        
        if (be instanceof Bem3dCellWithEmbeddedDiscont) {
          
          ArrayList<ElementNode> beFinalEdge = ((Bem3dCellWithEmbeddedDiscont) be).getGeomIncOfDiscontFinalFace();
          BemNode n1 = (BemNode) beFinalEdge.get(0).getNode();
          BemNode n2 = (BemNode) beFinalEdge.get(1).getNode();
          BemNode n3 = (BemNode) beFinalEdge.get(2).getNode();
          BemNode n4 = (BemNode) beFinalEdge.get(3).getNode();

          for (BemElement iie : inactiveCells) {

            if (iie.coincidesWithAnElementBoundaryPoint(n1) && iie.coincidesWithAnElementBoundaryPoint(n2)
                && iie.coincidesWithAnElementBoundaryPoint(n3) && iie.coincidesWithAnElementBoundaryPoint(n4)) {

              ArrayList<ElementNode> iieInitialEdge = new ArrayList<ElementNode>();
              iieInitialEdge.add(((BemConstantElement) iie).getGeometricIncidences().get(iie.coincidesWithWhichBoundaryPoint(n4)));
              iieInitialEdge.add(((BemConstantElement) iie).getGeometricIncidences().get(iie.coincidesWithWhichBoundaryPoint(n3)));
              iieInitialEdge.add(((BemConstantElement) iie).getGeometricIncidences().get(iie.coincidesWithWhichBoundaryPoint(n2)));
              iieInitialEdge.add(((BemConstantElement) iie).getGeometricIncidences().get(iie.coincidesWithWhichBoundaryPoint(n1)));
              ((Bem3dCellWithEmbeddedDiscont) iie).setGeomIncOfDiscontInitialFace(iieInitialEdge);
              ((Bem3dCellWithEmbeddedDiscont) iie).setInitDiscontPos(0.5);
              aiiElems.add(iie);

            }

          }
          
        }        

      }

    }

    return aiiElems;

  }
  
  
  /**
   * Returns a list of eligible nodes: nodes to be verified for activate an adjacent internal element.
   * @param model A bemmodel.
   * @return a list of eligible nodes.
   */
  public static ArrayList<BemElement> getNewCellsList(BemModel model) {

    ArrayList<BemElement> newCells = new ArrayList<BemElement>();
    ArrayList<BemElement> activeCells = new ArrayList<BemElement>();
    ArrayList<BemElement> inactiveCells = new ArrayList<BemElement>();
    
    for (BemElement aCell : model.getCellsList()) {
      if (aCell.isActive()) {
        activeCells.add(aCell);
      } else {
        inactiveCells.add(aCell);
      }
    }
   
    for (BemElement aCell : model.getNewActivatedDiscontCellsList()) {    // cada nova célula com descontinuidade ativada

      BemElement neighboorCell = searchNeighborCell(model, aCell, inactiveCells);
      
      if (neighboorCell.getIncidence().size() == 1) {
        newCells.add(neighboorCell);
      }
    }
    
    model.getNewActivatedDiscontCellsList().clear();    // limpa a lista de novas células ativadas
    return newCells;
    
  }
  
  
  /**
   * Return an inactive cell which is neighboring a referenced cell
   * @param model
   * @param oneCell : the reference cell
   * @param inactiveCells : a list of inactive cells of the model
   * @return
   */
  private static BemElement searchNeighborCell(BemModel model, BemElement oneCell, ArrayList<BemElement> inactiveCells) {

    Bem3dCellWithEmbeddedDiscont cell = (Bem3dCellWithEmbeddedDiscont) oneCell;
    BemElement searchedCell = new BemElement();

    ArrayList<ElementNode> nodesOnInitialDiscontFace = cell.getGeomIncOfDiscontInitialFace();
    ArrayList<ElementNode> nodesOutOfInitialDiscontFace = new ArrayList<ElementNode>();
    for (ElementNode affectedNode : cell.getGeometricIncidences()) {
       if (!(nodesOnInitialDiscontFace.contains(affectedNode))) {
         nodesOutOfInitialDiscontFace.add(affectedNode);
       }
    }
    
    for (int k = 0; k < inactiveCells.size(); k++) {
      int numNodes = 0;      
      BemElement aCell = inactiveCells.get(k);
      for (int i = 0; i < 8; i++) {    // only the 8 vertex nodes of an hexahedron
        for (int j = 0; j < nodesOutOfInitialDiscontFace.size(); j++) {
          if (((Bem3dCellWithEmbeddedDiscont) aCell).getGeometricIncidences().get(i).getNode().getLabel() == nodesOutOfInitialDiscontFace.get(j).getNode().getLabel()) {
            numNodes++;   // soma 1, se o nó "i" é um nó "afetado" pelo salto
            j = nodesOutOfInitialDiscontFace.size();
          }
        }   //  loop: nós "afetados" pelo salto
      }     // loop: até 8 vertices de cada célula testada
      
      if (numNodes == 4) {    // 4 vertices comuns => celula vizinha
        searchedCell = aCell;
        k = inactiveCells.size();
      }
    }   // cada célula inativa do modelo
    
    return searchedCell;
  }
 

}