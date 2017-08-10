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

    ArrayList<BemNode> elNodes = new ArrayList<BemNode>(model.getPseudoBoundaryNodes());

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
    
    model.getPseudoBoundaryNodes().remove(node);
    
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
      
    if (nodeInternalElements.size() == 2) {
      
    } else {
      
    }
    
    return createInternalElementsFromInternalElements(model, nodeInternalElements, node); 
  }
  
  /**
   * Creates Internal elements from a list of Bem Elements and a node.
   * @param model BemModel.
   * @param nodeInternalElements List of BemElements which share the plastic node.
   * @param node plastic node.
   * @return New internal elements created.
   */
  private ArrayList<BemElement> createInternalElementsFromInternalElements(BemModel model, ArrayList<BemElement> nodeInternalElements, BemNode node) {
    
    ArrayList<BemNode> pseudoboundary = new ArrayList<BemNode>(model.getPseudoBoundaryNodes());
    
    // Case 1:
    if (nodeInternalElements.size() == 1) {
      
    }
    // Case 2:
    if (nodeInternalElements.size() == 2) {
      
      int a = 0;
      int b = 0;
      
      for (BemElement be : nodeInternalElements) {
        
        ArrayList<BemNode> nodesForNewInternalElement = new ArrayList<BemNode>();
        initNodesForNewInternalElementList(be, nodesForNewInternalElement);
        
        BemElement principalTemporaryBoundaryElement = new BemElement();
        ArrayList<BemNode> nodesForTemporaryElement = new ArrayList<BemNode>();
        initNodesForNewInternalElementList(be, nodesForTemporaryElement);
        
        ArrayList<BemNode> principalNodes = new ArrayList<BemNode>();        
        
        a = be.coincidesWithWhichIncidence(node);
        ArrayList<BemNode> adjacentCornerNodes = getAdjacentCornerNodes(be, node);
        for (int i = 0; i < adjacentCornerNodes.size(); i++){
          BemNode nodeTest = adjacentCornerNodes.get(i);
          if (model.nodeIsInPseudoBoundary(nodeTest)) {
            b = be.coincidesWithWhichBoundaryPoint(nodeTest);            
          }
        }
        
        
        ArrayList<Integer> numbers = putNumbersInCrescentOrder(a, b);
        int s = numbers.get(0);
        int h = numbers.get(1);
        
        //Acho que é opcional a sequência. Não precisa. 
        //Settando os nós principais 
        if (h - s == 1) {
          principalNodes.add((BemNode) be.getIncidence().get(h).getNode());
          principalNodes.add((BemNode) be.getIncidence().get(s).getNode());
        } else {
          principalNodes.add((BemNode) be.getIncidence().get(s).getNode());
          principalNodes.add((BemNode) be.getIncidence().get(h).getNode());
        }        
        
        principalTemporaryBoundaryElement = createTemporaryElement(be, principalNodes.get(0), principalNodes.get(1));
        //Temporary Element is created.
        //-----------------------------
        
        //Setting temporary element's nodes on Cell.
        for (int i = 0; i < principalTemporaryBoundaryElement.getIncidence().size(); i++) {
          BemNode provisoryNode = (BemNode) principalTemporaryBoundaryElement.getIncidence().get(i).getNode();
          int nodePosition = principalTemporaryBoundaryElement.coincidesWithWhichBoundaryPoint(provisoryNode);
          nodesForNewInternalElement.set(getExistingNodePosition(nodePosition, principalTemporaryBoundaryElement), provisoryNode);
        }
        
        //---------------------------------------------------------------------
        
        for (BemNode n : principalNodes) {
          
          ArrayList<BemElement> temporaryElements = new ArrayList<BemElement>();
          
          ArrayList<BemElement> adjacentInternalElements = model.getNodeBoundaryElements(node);
          
          //SubCase 1
          if (adjacentInternalElements.size() == 1) {
           
            BemElement beInt = adjacentInternalElements.get(0);
            
            BemElement tempElement = createTemporaryElement(beInt, n, node);
            
            temporaryElements.add(tempElement);
            
          }
          
        //SubCase 2
          if (adjacentInternalElements.size() == 2) {
            
            for (int i = 0; i < 2; i++) {
              
              BemElement beInt = adjacentInternalElements.get(i);
              
              ArrayList<BemNode> nodesForTempElement = new ArrayList<BemNode>();
              nodesForTempElement.add(n);              
             
              ArrayList<BemNode> adjacentCornerNodes2 = getAdjacentCornerNodes(beInt, n);
              for (int j = 0; j < adjacentCornerNodes2.size(); j++){
                BemNode nodeTest = adjacentCornerNodes2.get(j);
                if (model.nodeIsInPseudoBoundary(nodeTest)) {
                  BemNode thisNode = nodeTest;
                  nodesForTempElement.add(thisNode);
                }                
              }
              
              BemElement tempElement = createTemporaryElement(beInt, nodesForTempElement.get(0), nodesForTempElement.get(1));
              
              temporaryElements.add(tempElement);
            }            
          }
          
          //AQUI ESTÁ O PROBLEMA.
          //SubCase 3.
          if (adjacentInternalElements.size() == 3) {
            
            
            
          }
          
          //Creating and setting new node on cell.
          BemNode newNode = createInternalNodeFromGivenNode(n, temporaryElements);
          int incidenceNumber = principalTemporaryBoundaryElement.coincidesWithWhichBoundaryPoint(n);
          nodesForNewInternalElement.set(getNewNodePosition(incidenceNumber, principalTemporaryBoundaryElement), newNode);
          
        }
        
        if (principalTemporaryBoundaryElement.getShape() instanceof BL3) {
          
          ArrayList<BemElement> array = new ArrayList<BemElement>();         
          array.add(principalTemporaryBoundaryElement);
          
          BemNode middleNode = (BemNode) principalTemporaryBoundaryElement.getIncidence().get(2).getNode();
          
          BemNode newMiddleNode = createInternalNodeFromGivenNode(middleNode, array);
          nodesForNewInternalElement.set(getNewNodePosition(2, principalTemporaryBoundaryElement), newMiddleNode);
          
          this.addComplementaryNodes(principalTemporaryBoundaryElement, nodesForNewInternalElement, pseudoboundary);
          
        }
        
        this.setUpNewNodesParametersAndAddToModel(model, nodesForNewInternalElement);
        
        BemElement newCell = this.create2DCell(nodesForNewInternalElement);
        this.setUpNewCellsParametersAndAddToModel(model, newCell);
        
        //Não sei se precisa dessa linha.
//      newInternalElements.add(newCell);        

      }      
    }
    
    // Case 3:
    if (nodeInternalElements.size() == 3) {
   
    }
    
    return null;
  }
  
  /**
   * Creates a temporary unidimensional element.
   * @param be Internal element.
   * @param node1 Node from internal element.
   * @param node2 Node from internal element.
   * @return The temporary unidimensional element created.
   */
  private BemElement createTemporaryElement(BemElement be, BemNode node1, BemNode node2){
    
    BemElement temporaryElement = new BemElement();
    
    ArrayList<BemNode> nodesForTemporaryElement = new ArrayList<BemNode>();
    initNodesForNewInternalElementList(be, nodesForTemporaryElement);
    
    int a = be.coincidesWithWhichBoundaryPoint(node1);
    int b = be.coincidesWithWhichBoundaryPoint(node2);
    
    ArrayList<Integer> numbers = putNumbersInCrescentOrder(a, b);
    int s = numbers.get(0);
    int h = numbers.get(1);
    
    if (h - s == 1) {
      nodesForTemporaryElement.add((BemNode) be.getIncidence().get(h).getNode());
      nodesForTemporaryElement.add((BemNode) be.getIncidence().get(s).getNode());
    } else{
      nodesForTemporaryElement.add((BemNode) be.getIncidence().get(s).getNode());
      nodesForTemporaryElement.add((BemNode) be.getIncidence().get(h).getNode());
    }
    
    if (be.getShape() instanceof BQ8) {
      nodesForTemporaryElement.set(2, getNodeBetweenNodes(be, node1, node2));
    }
    
    temporaryElement = this.create2DCell(nodesForTemporaryElement);
    
    return temporaryElement;
    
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
      if (be.coincidesWithWhichBoundaryPoint(node) == 0) {
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(3).getNode());
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(1).getNode());
      }
     
      if (be.coincidesWithWhichBoundaryPoint(node) == 1) {
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(0).getNode());
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(2).getNode());
      }
      
      if (be.coincidesWithWhichBoundaryPoint(node) == 2) {
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(1).getNode());
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(3).getNode());
      }
      
      if (be.coincidesWithWhichBoundaryPoint(node) == 3) {
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(2).getNode());
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(0).getNode());
      }
    }
    
    if (be.getShape() instanceof BQ8) {
      if (be.coincidesWithWhichBoundaryPoint(node) == 0) {
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(3).getNode());
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(1).getNode());
      }
      
      if (be.coincidesWithWhichBoundaryPoint(node) == 1) {
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(0).getNode());
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(2).getNode());
      }
      
      if (be.coincidesWithWhichBoundaryPoint(node) == 2) {
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(1).getNode());
        adjacentCornerNodes.add((BemNode) be.getIncidence().get(3).getNode());
      }
      
      if (be.coincidesWithWhichBoundaryPoint(node) == 3) {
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
    
    ArrayList<BemNode> temporaryNodes = new ArrayList<BemNode>(model.getPseudoBoundaryNodes());
    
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
    
    if (newCell.getIncidence().size() == 2) {
      newCell.setShape(new BL2());
    }
    if (newCell.getIncidence().size() == 3) {
      newCell.setShape(new BL3());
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
          if (node.isInternal() && model.getNodeInternalElements(node).size() < 4 && !model.getPseudoBoundaryNodes().contains(node)) {
            model.getPseudoBoundaryNodes().add(node);
          }          
        }        
      }
      
      if (cell.getShape() instanceof BQ8) {        
        for (int i = 0; i < cell.getIncidence().size(); i++) {          
          BemNode node = (BemNode) cell.getIncidence().get(i).getNode();
          if (i < 4 && node.isInternal() && model.getNodeInternalElements(node).size() < 4 && !model.getPseudoBoundaryNodes().contains(node)) {
            model.getPseudoBoundaryNodes().add(node);
          }
          if (i > 3 && !node.isInternal() && model.getPseudoBoundaryNodes().contains(node)) {
            model.getPseudoBoundaryNodes().remove(node);
          }
          if (i > 3 && node.isInternal() && model.getNodeInternalElements(node).size() < 2 && !model.getPseudoBoundaryNodes().contains(node)) {
            model.getPseudoBoundaryNodes().add(node);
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
    //Add this to create temporary boundary elements 
    
    if (be.getShape() instanceof BQ4) {
      for (int i = 0; i < 2; i++) {
        nodesForNewInternalElement.add(null);
      }
    }
    
    if (be.getShape() instanceof BQ8) {
      for (int i = 0; i < 3; i++) {
        nodesForNewInternalElement.add(null);
      }
    }
    
  }
  
  /**
   * Returns the node between 2 nodes.
   * @param be BemElement.
   * @param node1 Node 1.
   * @param node2 Node 2
   * @return the node between 2 nodes.
   */
  private BemNode getNodeBetweenNodes(BemElement be, BemNode node1, BemNode node2){
    
    BemNode node = new BemNode();
    
    if (be.getShape() instanceof BQ8){
      int a = be.coincidesWithWhichIncidence(node1);
      int b = be.coincidesWithWhichIncidence(node2);
      ArrayList<Integer> numbers = putNumbersInCrescentOrder(a, b);
      int s = numbers.get(0);
      int h = numbers.get(1);
      
      int nodePosition = 0;
      
      if ((h - s == 1)){
        nodePosition = s + 4;
      } else{
        nodePosition = 7;
      }
      
      node = (BemNode) be.getIncidence().get(nodePosition).getNode();
    }
    
    return node;
  }
  
  /**
   * Put 2 integer numbers in crescent order in an array.
   * @param a Number 1.
   * @param b Number 2.
   * @return An array with the numbers in crescent order.
   */
  private ArrayList<Integer> putNumbersInCrescentOrder(int a, int b) {
    
  ArrayList<Integer> numbers = new ArrayList<Integer>();
      
    if (a < b) {
      numbers.add(a);
      numbers.add(b);
    } else {
      numbers.add(b);
      numbers.add(a);
    }
    
    return numbers;
  }

}