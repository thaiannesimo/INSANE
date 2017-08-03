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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.IsotropicConstitutiveModelFilter;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.BL2;
import br.ufmg.dees.insane.model.femmodel.shape.BL3;
import br.ufmg.dees.insane.model.femmodel.shape.BQ4;
import br.ufmg.dees.insane.model.femmodel.shape.BQ8;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing a criterion to generate internal boundary elements for non-linear analysis.
 * @since June 2017
 */
public class Cell2DGeneration extends CellGenerationCriteria {

  /**
   * A double for scale new cells.
   */
  double beta = 1.0; 
  
  /**
   * A double with the tolerable distance to generate a new node.
   */
  double tolerance = 1.0e-6;
  
  /**
   * A constructor.
   */
  public Cell2DGeneration() {
  }
  
  /**
   * A constructor with given beta parameter.
   * @param b A double: the beta value.
   */
  public Cell2DGeneration(double b) {
    beta = b;
  }
  
  /**
   * A constructor with given beta and tolerance parameters.
   * @param b A double: the beta value.
   * @param tol A double: the tolerance value.
   */
  public Cell2DGeneration(double b, double tol) {
    beta = b;
    tolerance = tol;
  }
  
  /**
   * Get beta parameter.
   * @return beta A double.
   */
  public double getBeta() {
    return beta;
  }

  /**
   * Set beta parameter.
   * @param beta a double.
   */
  public void setBeta(double beta) {
    this.beta = beta;
  }

  /**
   * Returns a List of inactive internal elements to be activated.
   * @param model A bemModel.
   * @return newbes A list of internal elements to be activated.
   */
  public ArrayList<BemElement> check(BemModel model) {

    
    ArrayList<BemElement> newbes = new ArrayList<BemElement>();

    ArrayList<BemNode> elNodes = new ArrayList<BemNode>(model.getPseudoBoundary());

    for (BemNode node : elNodes) {

      if (checkNode(node)) {
        ArrayList<BemElement> naie = createAdjacentInternalElements(model, node);
        for (BemElement be : naie) {
          if (!newbes.contains(be)) {
            newbes.add(be);
          } 
        }
      }

    }

    return newbes;

  }

  /**
   * Checks if a given node is in the non-linear regime.
   * @param node A BemNode.
   * @return a boolean.
   */
  public static boolean checkNode(BemNode node) {

    if ((node.getDgn().getRepresentation().getCm() instanceof UnifiedConstitutiveModel)) {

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

    return false;

  }
  
  //---------------------
  
  /**
   * Returns a list with new internal elements which are adjacent to an eligible node.
   * @param model bemmodel.
   * @param node The eligible node.
   * @return newInternalElements A list of elements which can be activated by the node.
   */
  private ArrayList<BemElement> createAdjacentInternalElements(BemModel model, BemNode node) {

    ArrayList<BemElement> newInternalElements = new ArrayList<BemElement>();
 
    if (!node.isInternal()) {
      newInternalElements = createIntenalElementsFromBoundaryNodes(model, node);
    } else {
      newInternalElements = createInternalElementsFromInternalNodes(model, node);
    }
    
    model.getPseudoBoundary().remove(node);
    
    this.actualizePseudoBoundary(model, newInternalElements);
 
    return newInternalElements;

  }
  
  /**
   * Creates internal elements from boundary nodes.
   * @param model The BemModel.
   * @param node The boundary node from which the cells will be created.
   * @return newInternalElements A list with the new cells.
   */
  private ArrayList<BemElement> createIntenalElementsFromBoundaryNodes(BemModel model, BemNode node) {
       
    ArrayList<BemElement> nodeBoundaryElements = model.getNodeBoundaryElements(node);
    
    return createInternalElementsFromBoundaryElements(model, nodeBoundaryElements);    
  }  

  /**
   * Creates internal elements from internal nodes.
   * @param model The BemModel.
   * @param node The boundary node from which the cells will be created.
   * @return newInternalElements A list with the new cells.
   */
  private ArrayList<BemElement> createInternalElementsFromInternalNodes(BemModel model, BemNode node) {
    
    ArrayList<BemElement> nodeInternalElements = model.getNodeInternalElements(node);        
    
    return createInternalElementsFromInternalElements(model, nodeInternalElements, node); 
  }
  
  /**
   * Creates Internal elements from a list of Bem Elements and a node.
   * @param model BemModel.
   * @param nodeInternalElements List of BemElements.
   * @param node BemNode.
   * @return New internal elements created.
   */
  private ArrayList<BemElement> createInternalElementsFromInternalElements(BemModel model, ArrayList<BemElement> nodeInternalElements, BemNode node) {
    
    // 3 cases: 1º - 1 internal cell shares the plastic node
    //          2º - 2 internal cells share the plastic node
    //          3º - 3 internal cells share the plastic node
    
    // Case 1:
    if (nodeInternalElements.size() == 1) {
      
    }
    // Case 2:
    if (nodeInternalElements.size() == 2) {
      ArrayList<Integer> positions = new ArrayList<Integer>();
      int a = 0;
      int b = 0;
      for (BemElement be : nodeInternalElements) {
        a = getNodePositionInElement(be, node, tolerance);
        ArrayList<BemNode> adjacentCornerNodes = getAdjacentCornerNodes(be, node);
        for (int i = 0; i < adjacentCornerNodes.size(); i++){
          BemNode nodeTest = adjacentCornerNodes.get(i);
          if(model.nodeIsInPseudoBoundary(nodeTest)) {
            b = getNodePositionInElement(be, nodeTest, tolerance);
          }
        }
        //Needs to generalize
        if (a == 2 && b == 3) {
          
        }
      }
      
    }
    // Case 3:
    if (nodeInternalElements.size() == 3) {
   
    }
    
    return null;
  }
  
  /**
   * Returns the node position in the element.
   * @param be Element;
   * @param node Node
   * @param tol Tolerance
   * @return the position of a node in the element.
   */
  private int getNodePositionInElement(BemElement be, BemNode node, double tol) {
    
    int a = 0;
    
    int numberIncidences = be.getIncidence().size();
    
    for (int i = 0 ; i < numberIncidences ; i++) {
      Node nodeTest = be.getIncidence().get(i).getNode();
      
      if (nodeTest.getPoint().distance(node) < tol) {
        a = i;
      }
    }    
    
    return a;
    
  }
  
  /**
   * Returns the adjacent corner nodes to a corner node in the element.
   * @param be Bem element.
   * @param node Bem Node.
   * @return the adjacent corner nodes to a corner node in the element.
   */
  private ArrayList<BemNode> getAdjacentCornerNodes(BemElement be, BemNode node) {
    
    ArrayList<BemNode> adjacentCornerNodes = new ArrayList<BemNode>();
    double tol = 0.00001;
    
    if (be.getShape() instanceof BQ4) {
      if (getNodePositionInElement(be, node, tol) == 0) {
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(3).getNode());
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(1).getNode());
      }
      
      if (getNodePositionInElement(be, node, tol) == 1) {
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(0).getNode());
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(2).getNode());
      }
      
      if (getNodePositionInElement(be, node, tol) == 2) {
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(1).getNode());
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(3).getNode());
      }
      
      if (getNodePositionInElement(be, node, tol) == 3) {
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(2).getNode());
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(0).getNode());
      }
    }
    
    if (be.getShape() instanceof BQ8) {
      if (getNodePositionInElement(be, node, tol) == 0) {
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(3).getNode());
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(1).getNode());
      }
      
      if (getNodePositionInElement(be, node, tol) == 1) {
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(0).getNode());
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(2).getNode());
      }
      
      if (getNodePositionInElement(be, node, tol) == 2) {
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(1).getNode());
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(3).getNode());
      }
      
      if (getNodePositionInElement(be, node, tol) == 3) {
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(2).getNode());
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(0).getNode());
      }
    }
    
    return adjacentCornerNodes;
  }

  /**
   * Creates internal elements from boundary elements.
   * @param model The BemModel.
   * @param boundaryElements The boundary elements.
   * @return newInternalElements A list with the new cells.
   */
  private ArrayList<BemElement> createInternalElementsFromBoundaryElements(BemModel model, ArrayList<BemElement> boundaryElements) {
    
    ArrayList<BemElement> newInternalElements = new ArrayList<BemElement>();
    
    ArrayList<BemNode> temporaryNodes = new ArrayList<BemNode>(model.getPseudoBoundary());
    
    for (BemElement be : boundaryElements) {
      
      if (model.boundaryElementIsInPseudoBoundary(be)) {
      
        ArrayList<BemNode> nodesForNewInternalElement = new ArrayList<BemNode>();
        initNodesForNewInternalElementList(be, nodesForNewInternalElement);
      
        for (int i = 0; i < be.getIncidence().size(); i++) {
        
          nodesForNewInternalElement.set(getExistingNodePosition(i, be), (BemNode) be.getIncidence().get(i).getNode());
        
          ArrayList<BemElement> incidentBoundaryElements = model.getNodeBoundaryElements((BemNode) be.getIncidence().get(i).getNode());
          BemNode internalTestNode = this.createInternalNodeFromGivenNode((BemNode) be.getIncidence().get(i).getNode(), incidentBoundaryElements);
        
          BemNode internalNode = this.changeNode(internalTestNode, temporaryNodes, tolerance);
        
          nodesForNewInternalElement.set(getNewNodePosition(i,be), internalNode);
          if (!temporaryNodes.contains(internalNode)) {
            temporaryNodes.add(internalNode);
          }
                                     
        }
        
        this.addComplementaryNodes(be, nodesForNewInternalElement, temporaryNodes);
        
        this.setUpNewNodesParametersAndAddToModel(model, nodesForNewInternalElement);
        
        BemElement newCell = this.create2DCell(nodesForNewInternalElement);
        this.setUpNewCellsParametersAndAddToModel(model, newCell);
        
        newInternalElements.add(newCell);
        
      }
            
    }      
    
    return newInternalElements;
    
  }

  /**
   * Returns a new internal node from a given node, normally oriented and scaled by factor beta. 
   * @param node The given BemNode.
   * @param nodeBoundaryElements The uni-dimensional elements that share the node.
   * @return A BemNode.
   */
  private BemNode createInternalNodeFromGivenNode(BemNode node, ArrayList<BemElement> nodeBoundaryElements) {
    
    IVector internalNormal = new IVector(2);
    double l = 0.0;
         
    for (int i = 0; i < nodeBoundaryElements.size(); i++) {
      BemElement elem = nodeBoundaryElements.get(i);
      internalNormal.add(elem.getNodeNormal(node));
//???
      l = l + elem.getElementLength().getElement(0) / nodeBoundaryElements.size();
    }
    
    internalNormal.scale(-1.0 * l * beta / internalNormal.norm());
    
    IPoint3d p = new IPoint3d(node.getX() + internalNormal.getElement(0), node.getY() + internalNormal.getElement(1));
  
    BemNode newNode = new BemNode(p);
    
    return newNode;
    
  }
  
  /**
   * Creates a new 2D active cell from a list of nodes.
   * @param nodesForNewInternalElement The list of nodes.
   * @return The new cell.
   */
  private BemElement create2DCell(ArrayList<BemNode> nodesForNewInternalElement) {
    
    BemElement newCell = new BemElement();
    
    for (BemNode node : nodesForNewInternalElement) {
      newCell.addNode(node);
    }
    this.setNewCellShape(newCell);
    newCell.setInternal(true);
    newCell.setActive(true);
    
    return newCell;
    
  }
  
  /**
   * Sets the shape function for a new cell according its number of nodes.
   * @param newCell the new cell.
   */
  private void setNewCellShape(BemElement newCell) {
    
    if (newCell.getIncidence().size() == 4) {
      newCell.setShape(new BQ4());
    }
    if (newCell.getIncidence().size() == 8) {
      newCell.setShape(new BQ8());
    }    
    
  }

  /**
   * Changes a given node by another from a given list if the node already exists in the list.
   * @param node The given node.
   * @param nodesList The given list.
   * @param tol A tolerance to check the nodes distance.
   */
  private BemNode changeNode(BemNode node, ArrayList<BemNode> nodesList, double tol) {
    
    for (BemNode n : nodesList) {
      if (n.getPoint().distance(node.getPoint()) < tol) {
        return n;
      }
    }
    
    return node;
    
  }
  
  /**
   * Adds complementary nodes for higher order cells.
   * @param be The original boundary element.
   * @param nodesForNewInternalElement A list with nodes to create a new cell.
   * @param temporaryNodes A temporary list of nodes to avoid duplicate nodes generation.
   */
  private void addComplementaryNodes(BemElement be, ArrayList<BemNode> nodesForNewInternalElement, ArrayList<BemNode> temporaryNodes) {
    
    if (be.getShape() instanceof BL3) {
      
      for (int i = 0; i < 2; i++) {
        
        double x = 0.5 * (nodesForNewInternalElement.get(i).getX() + nodesForNewInternalElement.get(getNewNodePosition(i, be)).getX());
        double y = 0.5 * (nodesForNewInternalElement.get(i).getY() + nodesForNewInternalElement.get(getNewNodePosition(i, be)).getY());
        IPoint3d p = new IPoint3d(x, y);
        BemNode testNode = new BemNode(p);

        BemNode node = this.changeNode(testNode, temporaryNodes, tolerance);
      
        nodesForNewInternalElement.set(getIntermediaryNodePosition(i,be), node);
        if (!temporaryNodes.contains(node)) {
          temporaryNodes.add(node);
        }      
                
      }
      
    }
    
  }
  
  /**
   * Set up new node's parameters and adds it to the model's nodes list.
   * @param model The BemModel.
   * @param nodesForNewInternalElement A list of BemNodes.
   */
  private void setUpNewNodesParametersAndAddToModel(BemModel model, ArrayList<BemNode> nodesForNewInternalElement) {
    
    for (BemNode node : nodesForNewInternalElement) {
      if (!model.getNodesList().contains(node)) {
        node.setInternal(true);
        node.setActive(true);
        node.setLabel("" + (model.getNodesList().size() + 1));
        node.init(model.getGlobalAnalysisModel(), model.getMaterial(model.getMaterialsList().get(0).getLabel()),
            model.getConstitutiveModelsList().get(0));
        model.getNodesList().add(node);
      }
    }
    
  }
  
  /**
   * Set up new cell's parameters and adds it to the model's elements list.
   * @param model The BemModel.
   * @param newCell The new cell.
   */
  private void setUpNewCellsParametersAndAddToModel(BemModel model, BemElement newCell) {
    
    newCell.setAnalysisModel(model.getGlobalAnalysisModel());
    newCell.setConstitutiveModel(model.getConstitutiveModelsList().get(0));
    newCell.setProblemDriver(model.getProblemDriver());
    newCell.setLabel("E" + (model.getElementsList().size() + 1));
    newCell.initDefaultLambdaValues();
    newCell.init(model.getGlobalAnalysisModel(), model.getMaterial(model.getMaterialsList().get(0).getLabel()),
            model.getConstitutiveModelsList().get(0));
    newCell.addDegeneration(((BemNode) newCell.getIncidence().get(0).getNode()).getDgn());
    model.add(newCell);
    
  }
  
  /**
   * Actualizes the model's pseudoBoundary (the list of eligible nodes).
   * @param model The BemModel.
   * @param newInternalElements The list of the recently created cells.
   */
  private void actualizePseudoBoundary(BemModel model, ArrayList<BemElement> newInternalElements) {
    
    for (BemElement cell : newInternalElements) {
      
      if (cell.getShape() instanceof BQ4) {        
        for (int i = 0; i < cell.getIncidence().size(); i++) { 
          BemNode node = (BemNode) cell.getIncidence().get(i).getNode();  
          if (node.isInternal() && model.getNodeInternalElements(node).size() < 4 && !model.getPseudoBoundary().contains(node)) {
            model.getPseudoBoundary().add(node);
          }          
        }        
      }
      
      if (cell.getShape() instanceof BQ8) {        
        for (int i = 0; i < cell.getIncidence().size(); i++) {          
          BemNode node = (BemNode) cell.getIncidence().get(i).getNode();
          if (i < 4 && node.isInternal() && model.getNodeInternalElements(node).size() < 4 && !model.getPseudoBoundary().contains(node)) {
            model.getPseudoBoundary().add(node);
          }
          if (i > 3 && !node.isInternal() && model.getPseudoBoundary().contains(node)) {
            model.getPseudoBoundary().remove(node);
          }
          if (i > 3 && node.isInternal() && model.getNodeInternalElements(node).size() < 2 && !model.getPseudoBoundary().contains(node)) {
            model.getPseudoBoundary().add(node);
          }
        }   
      }     
      
    }
    
  }
  
  /**
   * Returns the corresponding position of a boundary element node in the new cell, generated from it.
   * @param i The position of the node in the boundary element.
   * @param be The boundary element.
   * @return The corresponding position in the cell.
   */
  private int getExistingNodePosition(int i, BemElement be) {

    if (be.getShape() instanceof BL3 && i == 2) {
      return 4;
    }
    
    return i;
    
  }

  /**
   * Returns the position of a new node (on a corner), created from a boundary element.
   * @param i The position of the original node in the boundary element.
   * @param be The boundary element.
   * @return The position of the new node in the new cell.
   */
  private int getNewNodePosition(int i, BemElement be) {

    if (be.getShape() instanceof BL2 || be.getShape() instanceof BL3) {
      if (i == 0) {
        return 3;
      }
      if (i == 1) {
        return 2;
      }
      if (i == 2) {
        return 6;
      }
    }
    
    return -1;
  
  }
  
  /**
   * Returns the position of a new intermediary node, created from a boundary element.
   * @param i The position of the original node in the boundary element.
   * @param be The boundary element.
   * @return The position of the new node in the new cell.
   */
  private int getIntermediaryNodePosition(int i, BemElement be) {

    if (be.getShape() instanceof BL3) {
      if (i == 0) {
        return 7;
      }
      if (i == 1) {
        return 5;
      }
    }
    
    return -1;
    
  }
  
  /**
   * Initializes the list of nodes for a new cell, to be generated from a boundary element.
   * @param be The boundary element.
   * @param nodesForNewInternalElement the list to be initialized with null entries.
   */
  private void initNodesForNewInternalElementList(BemElement be, ArrayList<BemNode> nodesForNewInternalElement) {
    
    if (be.getShape() instanceof BL2) {
      for (int i = 0; i < 4; i++) {
        nodesForNewInternalElement.add(null);
      }
    }
    
    if (be.getShape() instanceof BL3) {
      for (int i = 0; i < 8; i++) {
        nodesForNewInternalElement.add(null);
      }
    }
    
  }
  
  //---------------------
  
//  /**
//   * Returns a list with new internal elements which are adjacent to an eligible node.
//   * @param model bemmodel.
//   * @param node The eligible node.
//   * @return newInternalElements A list of elements which can be activated by the node.
//   */
//  private ArrayList<BemElement> createAdjacentInternalElements(BemModel model, BemNode node) {
//
//    ArrayList<BemElement> newInternalElements = new ArrayList<BemElement>();
//    
//    if (!node.isInternal()) {
//      newInternalElements = createIntenalElementsFromBoundaryNodes(model, node);
//    } else {
//      newInternalElements = createIntenalElementsFromInternalNodes(model, node);
//    }
//    
//    return newInternalElements;
//  }
//  
//  /**
//   * Creates Internal Elements from boundary nodes.
//   * @param model bemModel.
//   * @param node The eligible node.
//   * @return The new internal elements created.
//   */
//  private ArrayList<BemElement> createIntenalElementsFromBoundaryNodes(BemModel model, BemNode node) {
//    
//    ArrayList<BemElement> newInternalElements = new ArrayList<BemElement>();     
//    
//    ArrayList<BemElement> nodeBoundaryElements = model.getNodeBoundaryElements(node);
//    
//    for (BemElement be : nodeBoundaryElements) {
//      
//      int a = 0;
//      
//      ArrayList<BemNode> nodesForCellGeneration = new ArrayList<BemNode>();
//      
//      //----------------Creating cell from a boundary element-------------------
//      for (int i = 0; i < be.getIncidence().size(); i++) {    
//       
//        BemNode n = (BemNode) be.getIncidence().get(i).getNode();
//            
//        nodesForCellGeneration.add(i, n);
//          
//        ArrayList<BemElement> adjacentInternalElements = model.getNodeInternalElements(n);
//                    
//        if (adjacentInternalElements.size() == 0) {            
//          BemNode nodei = createInternalNodeFromBoundaryNode(model, n);
//          nodesForCellGeneration.add((i + 2), nodei);
//          a++;
//        } else {
//          BemNode nodei = getInternalNodeCreatedFromBoundaryNode(n);
//          nodesForCellGeneration.add((i + 2), nodei);
//        }
//          
//      }
//      
//      if (a != 0) {
//        BemElement newBemElement = generateInternalElementFromNodesList(model, nodesForCellGeneration);
//        newInternalElements.add(newBemElement);
//      }
//      //---------------Cell from a boundary element created--------------------
//    }     
//    
//    return newInternalElements;
//  }
//  
//  /**
//   * Creates an internal Node from a boundary node.
//   * @param m Modelo.
//   * @param n Node.
//   * @return The internal node created.
//   */
//  private BemNode createInternalNodeFromBoundaryNode(BemModel model, BemNode n) {
//    
//    ArrayList<BemElement> adjElems = model.getNodeBoundaryElements(n);
//    
//    IVector[] normals = new IVector[2];    
//    
//    for (int i = 0; i < adjElems.size(); i++) {
//      
//      BemElement elem = adjElems.get(i);
//      
//      for (int j = 0; j < elem.getIncidence().size(); j++) {
//        
//        BemNode nodeTest = (BemNode) elem.getIncidence().get(j).getNode();
//        
//        if (nodeTest.coincides(n)) {          
//          IVector normal = elem.getNodeNormal(n);
//          normals[i] = normal.scale2(-1.0);          
//        }
//        
//      }
//      
//    }
//    
//    //Calculating the average between 2 normal vectors.
//    IVector mediaNormal = normals[0].add2(normals[1]);
//    double norm = mediaNormal.norm();
//    IVector normalNormalized = mediaNormal.scale2(1.0 / norm);
//    
//    double xn = n.getX();
//    double yn = n.getY();
//    
//    double x = xn + normalNormalized.getElement(0) * beta;
//    double y = yn + normalNormalized.getElement(1) * beta;
//    
//    IPoint3d p = new IPoint3d(x, y);
//    
//    BemNode newNode = new BemNode(p);
//    
//    newNode.setInternal(true);
//    newNode.setActive(true);
//    newNode.setLabel("GN" + (model.getNodesList().size() + 1));
//    model.getNodesList().add(newNode);
//
//    newNode.init(model.getGlobalAnalysisModel(), model.getMaterialsList().get(0), model.getConstitutiveModelsList().get(0));
//    
//    return newNode;
//  }
//  
//  /**
//   * Returns the internal node created from a boundary node.
//   * @param n Boundary node
//   * @return Internal node created from Node n.
//   */
//  private BemNode getInternalNodeCreatedFromBoundaryNode(BemNode n) {
//    
//    BemNode internalNode = new BemNode();
//    
//    return internalNode;
//  }
//  
//  /**
//   * Generates an internal BemElement from a nodes list.
//   * @return The internal BemElement created.
//   */
//  private BemElement generateInternalElementFromNodesList(BemModel model, ArrayList<BemNode> nodesForCellGeneration) {
//    
//    BemElement newElem = new BemElement();
//    
//    for (BemNode node : nodesForCellGeneration) {      
//      newElem.addNode(node);      
//    }
//    
//    newElem.setInternal(true);
//    newElem.setAnalysisModel(model.getGlobalAnalysisModel());
//    newElem.setConstitutiveModel(model.getConstitutiveModelsList().get(0));
//    newElem.setProblemDriver(model.getProblemDriver());
//    
//    BemNode bn = nodesForCellGeneration.get(0);
//    if (model.getNodeBoundaryElements(bn).get(0).getShape() instanceof BL2) {
//      newElem.setShape(new BQ4());
//    }
//    if (model.getNodeBoundaryElements(bn).get(0).getShape() instanceof BL3) {
//      newElem.setShape(new BQ8());
//    }
//        
//    newElem.setLabel("E" + (model.getElementsList().size() + 1));
//    newElem.initDefaultLambdaValues();
//    newElem.setActive(true);
//    model.add(newElem);
//    
//    Material mat = Material.createInstance(model.getMaterialsList().get(0).getLabel());
//    mat.setMaterialValues(model.getMaterialsList().get(0).getMaterialValues());
//    model.add(mat);
//    
//    newElem.init(model.getGlobalAnalysisModel(), mat, model.getConstitutiveModelsList().get(0));
//    //((BemNode) newElem.getIncidence().get(0).getNode()).init(model.getGlobalAnalysisModel(), mat, model.getConstitutiveModelsList().get(0));
//    newElem.addDegeneration(((BemNode) newElem.getIncidence().get(0).getNode()).getDgn());
//    model.add(newElem.getIncidence().get(0).getNode());
//    
//    return newElem;
//    
//  }
//  
//   
//  private ArrayList<BemElement> createIntenalElementsFromInternalNodes(BemModel model, BemNode node) {
//    // TODO Auto-generated method stub
//    return null;
//  } 



//  /**
//   * Returns a list of Inactive internal elements which are adjacent to an eligible node.
//   * @param model A bemmodel.
//   * @param node The eligible node.
//   * @return a list of elements which can be activated by the node.
//   */
//  public static ArrayList<BemElement> getAdjacentInactiveInternalElements(BemModel model, BemNode node) {
//
//    ArrayList<BemElement> aiiElems = new ArrayList<BemElement>();
//
//    ArrayList<BemElement> inactiveCells = model.getInactiveInternalElementsList();
//
//    ArrayList<BemElement> ne = model.getNodeElements(node);
//
//    if (node.isActive() && !(node.getDgn() instanceof BemDegenerationForCsda)) {
//
//      for (BemElement be : ne) {
//
//        if (be.isInternal() && !be.isActive() && !aiiElems.contains(be)) {
//
//          aiiElems.add(be);
//
//        } else {
//
//          for (BemElement iie : inactiveCells) {
//
//            IPoint3d[] bpoints = iie.getElementsBoundaryPointsList();
//
//            for (int i = 0; i < bpoints.length; i++) {
//
//              BemNode bn = new BemNode(bpoints[i]);
//
//              if (be.coincidesWithAnElementBoundaryPoint(bn) && !(be instanceof BemConstantElement) && !aiiElems.contains(iie)) {
//                if (be.coincidesWithWhichBoundaryPoint(bn) == be.coincidesWithWhichBoundaryPoint(node)) {
//                  aiiElems.add(iie);
//                }
//              }
//
//              if (be.coincidesWithAnElementBoundaryPoint(bn) && be instanceof BemConstantElement && !aiiElems.contains(iie)) {
//                aiiElems.add(iie);
//              }
//
//            }
//
//          }
//
//        }
//
//      }
//
//    }
//
//    if (node.isActive() && node.getDgn() instanceof BemDegenerationForCsda) {
//
//      for (BemElement be : ne) {
//
//        ArrayList<ElementNode> beFinalEdge = ((BemElementWithEmbeddedDiscont) be).getGeomIncOfDiscontFinalEdge();
//        BemNode n1 = (BemNode) beFinalEdge.get(0).getNode();
//        BemNode n2 = (BemNode) beFinalEdge.get(1).getNode();
//
//        for (BemElement iie : inactiveCells) {
//
//          if (iie.coincidesWithAnElementBoundaryPoint(n1) && iie.coincidesWithAnElementBoundaryPoint(n2)) {
//
//            ArrayList<ElementNode> iieInitialEdge = new ArrayList<ElementNode>();
//            iieInitialEdge.add(((BemConstantElement) iie).getGeometricIncidences().get(iie.coincidesWithWhichBoundaryPoint(n2)));
//            iieInitialEdge.add(((BemConstantElement) iie).getGeometricIncidences().get(iie.coincidesWithWhichBoundaryPoint(n1)));
//            ((BemElementWithEmbeddedDiscont) iie).setGeomIncOfDiscontInitialEdge(iieInitialEdge);
//            ((BemElementWithEmbeddedDiscont) iie).setInitDiscontPos(1.0 - ((BemElementWithEmbeddedDiscont) be).getFinalDiscontPos());
//            aiiElems.add(iie);
//
//          }
//
//        }
//
//      }
//
//    }
//
//    return aiiElems;
//
//  }
  
 

}