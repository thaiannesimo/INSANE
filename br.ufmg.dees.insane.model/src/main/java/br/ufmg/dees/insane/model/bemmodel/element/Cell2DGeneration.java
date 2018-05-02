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
      
      //OBS: Coloquei aqui dentro, mas estava fora do "if".      
      model.getPseudoBoundaryNodes().remove(node);
      this.actualizeNodePseudoBoundary(model, newInternalElements);      
      
      for (int i = 0; i < newInternalElements.size(); i++) {
        BemElement el = newInternalElements.get(i);
        this.actualizeElementPseudoBoundary(model, el);
      }
      
    } else {
      newInternalElements = createInternalElementsFromInternalNodes(model, node);
    }
    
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
   * Creates internal elements from boundary elements.
   * @param model The BemModel.
   * @param boundaryElements The boundary elements.
   * @return newInternalElements A list with the new cells.
   */
  private ArrayList<BemElement> createInternalElementsFromBoundaryElements(BemModel model, ArrayList<BemElement> boundaryElements) {
    
    ArrayList<BemElement> newInternalElements = new ArrayList<BemElement>();
    
    //Não entendi direito a sintaxe dessa linha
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
   * Creates internal elements from internal nodes.
   * @param model The BemModel.
   * @param node The boundary node from which the cells will be created.
   * @return newInternalElements A list with the new cells.
   */
  private ArrayList<BemElement> createInternalElementsFromInternalNodes(BemModel model, BemNode node) {
    
    ArrayList<BemElement> newInternalElements = new ArrayList<BemElement>();
    ArrayList<BemElement> nodeInternalElements = model.getNodeInternalElements(node);
    ArrayList<BemElement> boundaryElements = model.getNodePseudoBoundaryElements(node);
    ArrayList<BemNode> temporaryNodes = model.getPseudoBoundaryNodes();
    
    // Case 1:
    if (nodeInternalElements.size() == 1) {
      
      if (nodeInternalElements.get(0).coincidesWithWhichIncidence(node) >= 4){
        
        BemElement be1 = getBiggestElement(boundaryElements);
        
//        BemElement be1 = boundaryElements.get(0);
        ArrayList<BemNode> nodesForNewCell1 = new ArrayList<BemNode>();
        initNodesForNewInternalElementList(be1 , nodesForNewCell1);
        
        for (int i = 0; i < be1.getIncidence().size(); i++) {
          BemNode n = (BemNode) be1.getIncidence().get(i).getNode();
          int position = be1.coincidesWithWhichIncidence(n);
          nodesForNewCell1.set(getExistingNodePosition(position, be1), n);
          
          ArrayList<BemElement> provisoryCells = model.getNodeInternalElements(n);
          
          //SubCase 1
          if (provisoryCells.size() == 1) {
            if (n.isInternal()) {
              ArrayList<BemElement> arrayBoundElements = new ArrayList<BemElement>();
              arrayBoundElements.add(be1);
              BemNode newNode = createInternalNodeFromGivenNode(n, arrayBoundElements);
              
              nodesForNewCell1.set(getNewNodePosition(position, be1), newNode);
              
              addOneComplementaryNode(be1, nodesForNewCell1, temporaryNodes, n); 
            } else {
              ArrayList<BemNode> nodess = getOtherNodes(model, be1, n);
              nodesForNewCell1.set(getNewNodePosition(position, be1), nodess.get(0));
              if (be1.getShape() instanceof BL3) {
                nodesForNewCell1.set(getIntermediaryNodePosition(position, be1), nodess.get(1));
              }
            }
          }
          
          //SubCase 2
          if (provisoryCells.size() == 2) {
            ArrayList<BemElement> arrayBoundElements = model.getNodePseudoBoundaryElements(n);
            BemNode newNode = createInternalNodeFromGivenNode(n, arrayBoundElements);
            
            nodesForNewCell1.set(getNewNodePosition(position, be1), newNode);
            
            addOneComplementaryNode(be1, nodesForNewCell1, temporaryNodes, n);  
          }
              
          //SubCase 3
          if (provisoryCells.size() == 3) {
            ArrayList<BemNode> nodess = getOtherNodes(model, be1, n);
            nodesForNewCell1.set(getNewNodePosition(position, be1), nodess.get(0));
            if (be1.getShape() instanceof BL3) {
              nodesForNewCell1.set(getIntermediaryNodePosition(position, be1), nodess.get(1));
            }
          }        
        }
        
        this.setUpNewNodesParametersAndAddToModel(model, nodesForNewCell1);
        
        BemElement newCell1 = this.create2DCell(nodesForNewCell1);
        this.setUpNewCellsParametersAndAddToModel(model, newCell1);
        
        newInternalElements.add(newCell1);
        
        //First cell created.
        
        //Actualize Pseudoboundary.
        ArrayList<BemElement> newCellArray1 = new ArrayList<BemElement>();
        newCellArray1.add(newCell1);
        actualizeNodePseudoBoundary(model, newCellArray1);
        actualizeElementPseudoBoundary(model, newCell1);
          
      } else {
        
        //Creating 1 first cell.
        
        BemElement be1 = getBiggestElement(boundaryElements);
//        BemElement be1 = boundaryElements.get(0);
        
        ArrayList<BemNode> nodesForNewCell1 = new ArrayList<BemNode>();
        initNodesForNewInternalElementList(be1 , nodesForNewCell1);
        
        for (int i = 0; i < be1.getIncidence().size(); i++) {
          BemNode n = (BemNode) be1.getIncidence().get(i).getNode();
          int position = be1.coincidesWithWhichIncidence(n);
          nodesForNewCell1.set(getExistingNodePosition(position, be1), n);
          
          ArrayList<BemElement> provisoryCells = model.getNodeInternalElements(n);
          
          //SubCase 1
          if (provisoryCells.size() == 1) {
            if (n.isInternal()) {
              ArrayList<BemElement> arrayBoundElements = new ArrayList<BemElement>();
              arrayBoundElements.add(be1);
              BemNode newNode = createInternalNodeFromGivenNode(n, arrayBoundElements);
              
              nodesForNewCell1.set(getNewNodePosition(position, be1), newNode);
              
              addOneComplementaryNode(be1, nodesForNewCell1, temporaryNodes, n); 
            } else {
              ArrayList<BemNode> nodess = getOtherNodes(model, be1, n);
              nodesForNewCell1.set(getNewNodePosition(position, be1), nodess.get(0));
              if (be1.getShape() instanceof BL3) {
                nodesForNewCell1.set(getIntermediaryNodePosition(position, be1), nodess.get(1));
              }
            }
          }
          
          //SubCase 2
          if (provisoryCells.size() == 2) {
            ArrayList<BemElement> arrayBoundElements = model.getNodePseudoBoundaryElements(n);
            BemNode newNode = createInternalNodeFromGivenNode(n, arrayBoundElements);
            
            nodesForNewCell1.set(getNewNodePosition(position, be1), newNode);
            
            addOneComplementaryNode(be1, nodesForNewCell1, temporaryNodes, n);  
          }
              
          //SubCase 3
          if (provisoryCells.size() == 3) {
            ArrayList<BemNode> nodess = getOtherNodes(model, be1, n);
            nodesForNewCell1.set(getNewNodePosition(position, be1), nodess.get(0));
            if (be1.getShape() instanceof BL3) {
              nodesForNewCell1.set(getIntermediaryNodePosition(position, be1), nodess.get(1));
            }
          }        
        }
        
        this.setUpNewNodesParametersAndAddToModel(model, nodesForNewCell1);
        
        BemElement newCell1 = this.create2DCell(nodesForNewCell1);
        this.setUpNewCellsParametersAndAddToModel(model, newCell1);
        
        newInternalElements.add(newCell1);
        
        //First cell created.
        
        //Actualize Pseudoboundary.
        ArrayList<BemElement> newCellArray1 = new ArrayList<BemElement>();
        newCellArray1.add(newCell1);
        actualizeNodePseudoBoundary(model, newCellArray1);
        actualizeElementPseudoBoundary(model, newCell1);
        
        //-------------------------
        
        //Creating the 2 new Cells
        
        ArrayList<BemElement> boundaryElements2 = model.getNodeBoundaryElements(node);
        
        for (BemElement be : boundaryElements2) {
          
          ArrayList<BemNode> nodesForNewCell = new ArrayList<BemNode>();
          initNodesForNewInternalElementList(be , nodesForNewCell);
          
          for (int i = 0; i < be.getIncidence().size(); i++) {
            BemNode n = (BemNode) be.getIncidence().get(i).getNode();
            int position = be.coincidesWithWhichIncidence(n);
            nodesForNewCell.set(getExistingNodePosition(position, be), n);
            
            ArrayList<BemElement> provisoryCells = model.getNodeInternalElements(n);
            
            //SubCase 1
            if (provisoryCells.size() == 1) {
              if (n.isInternal()) {
                ArrayList<BemElement> arrayBoundElements = new ArrayList<BemElement>();
                arrayBoundElements.add(be);
                BemNode newNode = createInternalNodeFromGivenNode(n, arrayBoundElements);
                
                nodesForNewCell.set(getNewNodePosition(position, be), newNode);
                
                addOneComplementaryNode(be, nodesForNewCell, temporaryNodes, n); 
              } else {
                ArrayList<BemNode> nodess = getOtherNodes(model, be, n);
                nodesForNewCell.set(getNewNodePosition(position, be), nodess.get(0));
                if (be.getShape() instanceof BL3) {
                  nodesForNewCell.set(getIntermediaryNodePosition(position, be), nodess.get(1));
                }
              }
            }
            
            //SubCase 2
            if (provisoryCells.size() == 2) {
              ArrayList<BemElement> arrayBoundElements = model.getNodePseudoBoundaryElements(n);
              BemNode newNode = createInternalNodeFromGivenNode(n, arrayBoundElements);
              
              nodesForNewCell.set(getNewNodePosition(position, be), newNode);
              
              addOneComplementaryNode(be, nodesForNewCell, temporaryNodes, n);            
            }
            
            //SubCase 3
            if (provisoryCells.size() == 3) {
              ArrayList<BemNode> nodess = getOtherNodes(model, be, n);            
              nodesForNewCell.set(getNewNodePosition(position, be), nodess.get(0));
              if (be.getShape() instanceof BL3) {
                nodesForNewCell.set(getIntermediaryNodePosition(position, be), nodess.get(1));
              }            
            }          
          }
          this.setUpNewNodesParametersAndAddToModel(model, nodesForNewCell);
          
          BemElement newCell = this.create2DCell(nodesForNewCell);
          this.setUpNewCellsParametersAndAddToModel(model, newCell);
          
          newInternalElements.add(newCell);
          
          //Actualize Pseudoboundary.      
          ArrayList<BemElement> newCellArray = new ArrayList<BemElement>();
          newCellArray.add(newCell);
          actualizeNodePseudoBoundary(model, newCellArray);
          actualizeElementPseudoBoundary(model, newCell);
        }      
        
      }
      

    }
    
    //------------------------------------------------------------------------------------------------
    
    // Case 2:
    if (nodeInternalElements.size() == 2) {
      
      for (BemElement be : boundaryElements) {
        
        ArrayList<BemNode> nodesForNewCell = new ArrayList<BemNode>();
        initNodesForNewInternalElementList(be , nodesForNewCell);
        
        for (int i = 0; i < be.getIncidence().size(); i++) {
          BemNode n = (BemNode) be.getIncidence().get(i).getNode();
          int position = be.coincidesWithWhichIncidence(n);
          nodesForNewCell.set(getExistingNodePosition(position, be), n);
          
          ArrayList<BemElement> provisoryCells = model.getNodeInternalElements(n);
          
          //SubCase 1
          if (provisoryCells.size() == 1) {
            if (n.isInternal()) {
              ArrayList<BemElement> arrayBoundElements = new ArrayList<BemElement>();
              arrayBoundElements.add(be);
              BemNode newNode = createInternalNodeFromGivenNode(n, arrayBoundElements);
              
              nodesForNewCell.set(getNewNodePosition(position, be), newNode);
              
              addOneComplementaryNode(be, nodesForNewCell, temporaryNodes, n); 
            } else {
              ArrayList<BemNode> nodess = getOtherNodes(model, be, n);
              nodesForNewCell.set(getNewNodePosition(position, be), nodess.get(0));
              if (be.getShape() instanceof BL3) {
                nodesForNewCell.set(getIntermediaryNodePosition(position, be), nodess.get(1));
              }
            }
          }
          
          //SubCase 2
          if (provisoryCells.size() == 2) {
            ArrayList<BemElement> arrayBoundElements = model.getNodePseudoBoundaryElements(n);
            BemNode newNode = createInternalNodeFromGivenNode(n, arrayBoundElements);
            
            nodesForNewCell.set(getNewNodePosition(position, be), newNode);
            
            addOneComplementaryNode(be, nodesForNewCell, temporaryNodes, n);            
          }
          
          //SubCase 3
          if (provisoryCells.size() == 3) {
            ArrayList<BemNode> nodess = getOtherNodes(model, be, n);            
            nodesForNewCell.set(getNewNodePosition(position, be), nodess.get(0));
            if (be.getShape() instanceof BL3) {
              nodesForNewCell.set(getIntermediaryNodePosition(position, be), nodess.get(1));
            }            
          }
          
        }
        
        this.setUpNewNodesParametersAndAddToModel(model, nodesForNewCell);
        
        BemElement newCell = this.create2DCell(nodesForNewCell);
        this.setUpNewCellsParametersAndAddToModel(model, newCell);
        
        newInternalElements.add(newCell);
        
        //Actualize Pseudoboundary.      
        ArrayList<BemElement> newCellArray = new ArrayList<BemElement>();
        newCellArray.add(newCell);
        actualizeNodePseudoBoundary(model, newCellArray);
        actualizeElementPseudoBoundary(model, newCell);
      }
      
    }
    
    //------------------------------------------------------------------------------------------------
    
    // Case 3:
    if (nodeInternalElements.size() == 3) {
      
      BemElement be1 = getBiggestElement(boundaryElements);
//      BemElement be1 = boundaryElements.get(0);
      
      ArrayList<BemNode> nodesForNewCell = new ArrayList<BemNode>();
      initNodesForNewInternalElementList(be1 , nodesForNewCell);
      
      //Creating and setting new nodes and existing nodes.
      for (int i = 0; i < be1.getIncidence().size(); i++) {
        BemNode n = (BemNode) be1.getIncidence().get(i).getNode();
        int position = be1.coincidesWithWhichIncidence(n);   
        nodesForNewCell.set(getExistingNodePosition(position, be1), n);
          
        ArrayList<BemElement> provisoryInternalElements = model.getNodeInternalElements(n);
        
        //Subcase 1
        if (provisoryInternalElements.size() == 1) {
          ArrayList<BemElement> arrayBoundElements = new ArrayList<BemElement>();
          arrayBoundElements.add(be1);
          BemNode newNode = createInternalNodeFromGivenNode(n, arrayBoundElements);
          
          nodesForNewCell.set(getNewNodePosition(position, be1), newNode);
          
          addOneComplementaryNode(be1, nodesForNewCell, temporaryNodes, n); 
        }
        
        //Subcase 2
        if (provisoryInternalElements.size() == 2) {
          ArrayList<BemElement> arrayBoundElements = model.getNodePseudoBoundaryElements(n);
          BemNode newNode = createInternalNodeFromGivenNode(n, arrayBoundElements);
          nodesForNewCell.set(getNewNodePosition(position, be1), newNode);
          
          addOneComplementaryNode(be1, nodesForNewCell, temporaryNodes, n);
        }
        
        //Subcase 3
        if (provisoryInternalElements.size() == 3) {
          ArrayList<BemNode> nodess = getOtherNodes(model, be1, n);            
          nodesForNewCell.set(getNewNodePosition(position, be1), nodess.get(0));
          if (be1.getShape() instanceof BL3) {
            nodesForNewCell.set(getIntermediaryNodePosition(position, be1), nodess.get(1));
          }            
        }        
      }
      
      this.setUpNewNodesParametersAndAddToModel(model, nodesForNewCell);
      
      BemElement newCell = this.create2DCell(nodesForNewCell);
      this.setUpNewCellsParametersAndAddToModel(model, newCell);
      
      newInternalElements.add(newCell);
      
      //Actualize Pseudoboundary.      
      ArrayList<BemElement> newCellArray = new ArrayList<BemElement>();
      newCellArray.add(newCell);
      actualizeNodePseudoBoundary(model, newCellArray);
      actualizeElementPseudoBoundary(model, newCell);      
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
      IVector normal = elem.getNodeNormal(node);
      internalNormal.add(normal);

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
   * Creates a new 1D element for pseudoboundary from a list of nodes.
   * @param nodesForNewInternalElement The list of nodes.
   * @return The new element.
   */
  private BemElement createElementForPseudoBoundary(BemModel model, ArrayList<BemNode> nodesForNewInternalElement) {
    
    BemElement newElement = new BemElement();
    
    for (BemNode node : nodesForNewInternalElement) {
      newElement.addNode(node);
    }
    this.setNewCellShape(newElement);
    
    //Não tenho certeza
    newElement.setInternal(false);
    newElement.setActive(false);    
    
    return newElement;
    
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
   * Adds complementary nodes for higher order cells.
   * @param be The original boundary element.
   * @param nodesForNewInternalElement A list with nodes to create a new cell.
   * @param temporaryNodes A temporary list of nodes to avoid duplicate nodes generation.
   */
  private void addOneComplementaryNode(BemElement be, ArrayList<BemNode> nodesForNewInternalElement, ArrayList<BemNode> temporaryNodes, BemNode n){
       
    if (be.getShape() instanceof BL3) {
      
      int position = be.coincidesWithWhichIncidence(n);
      
      if (position == 0 || position == 1) {
        
        double x = 0.5 * (nodesForNewInternalElement.get(position).getX() + nodesForNewInternalElement.get(getNewNodePosition(position, be)).getX());
        double y = 0.5 * (nodesForNewInternalElement.get(position).getY() + nodesForNewInternalElement.get(getNewNodePosition(position, be)).getY());
        
        IPoint3d p = new IPoint3d(x, y);
        BemNode testNode = new BemNode(p);
        
        BemNode newNode = this.changeNode(testNode, temporaryNodes, tolerance);
        
        nodesForNewInternalElement.set(getIntermediaryNodePosition(position, be), newNode);
        if (!temporaryNodes.contains(newNode)) {
          temporaryNodes.add(newNode);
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
   * Set up new cell's parameters.
   * @param model The BemModel.
   * @param newCell The new cell.
   */
  private void setUpNewCellsParameter(BemModel model, BemElement newCell) {
    
    newCell.setAnalysisModel(model.getGlobalAnalysisModel());
    newCell.setConstitutiveModel(model.getConstitutiveModelsList().get(0));
    newCell.setProblemDriver(model.getProblemDriver());
    newCell.setLabel("E" + (model.getElementsList().size() + 1));
    newCell.initDefaultLambdaValues();
    newCell.init(model.getGlobalAnalysisModel(), model.getMaterial(model.getMaterialsList().get(0).getLabel()),
            model.getConstitutiveModelsList().get(0));
    newCell.addDegeneration(((BemNode) newCell.getIncidence().get(0).getNode()).getDgn());    
  }
  
  /**
   * Actualizes the model's NodePseudoBoundary (the list of eligible nodes).
   * @param model The BemModel.
   * @param newInternalElements The list of the recently created cells.
   */
  private void actualizeNodePseudoBoundary(BemModel model, ArrayList<BemElement> newInternalElements) {
    
    for (BemElement cell : newInternalElements) {
      
      if (cell.getShape() instanceof BQ4) {        
        for (int i = 0; i < cell.getIncidence().size(); i++) { 
          BemNode node = (BemNode) cell.getIncidence().get(i).getNode();  
          if (node.isInternal() && model.getNodeInternalElements(node).size() < 4 && !model.getPseudoBoundaryNodes().contains(node)) {
            model.getPseudoBoundaryNodes().add(node);
          }
          if (node.isInternal() && model.getNodeInternalElements(node).size() >= 4 && model.getPseudoBoundaryNodes().contains(node)) {
            model.getPseudoBoundaryNodes().remove(node);
          }
          if (!node.isInternal() && model.getNodeInternalElements(node).size() >= 2 && model.getPseudoBoundaryNodes().contains(node)) {
            model.getPseudoBoundaryNodes().remove(node);
          }
        }        
      }
      
      if (cell.getShape() instanceof BQ8) {        
        for (int i = 0; i < cell.getIncidence().size(); i++) {          
          BemNode node = (BemNode) cell.getIncidence().get(i).getNode();
          //Corner Nodes
          if (i < 4 && node.isInternal() && model.getNodeInternalElements(node).size() < 4 && !model.getPseudoBoundaryNodes().contains(node)) {
            model.getPseudoBoundaryNodes().add(node);
          }
          if (i < 4 && node.isInternal() && model.getNodeInternalElements(node).size() >= 4 && model.getPseudoBoundaryNodes().contains(node)) {
            model.getPseudoBoundaryNodes().remove(node);
          }
          if (i < 4 && !node.isInternal() && model.getNodeInternalElements(node).size() >= 2 && model.getPseudoBoundaryNodes().contains(node)) {
            model.getPseudoBoundaryNodes().remove(node);
          }
          
          //Intermediary Nodes
          if (i > 3 && node.isInternal() && model.getNodeInternalElements(node).size() < 2 && !model.getPseudoBoundaryNodes().contains(node)) {
            model.getPseudoBoundaryNodes().add(node);
          }
          if (i > 3 && node.isInternal() && model.getNodeInternalElements(node).size() >= 2 && model.getPseudoBoundaryNodes().contains(node)) {
            model.getPseudoBoundaryNodes().remove(node);
          }
          if (i > 3 && !node.isInternal() && model.getPseudoBoundaryNodes().contains(node)) {
            model.getPseudoBoundaryNodes().remove(node);
          }
        }   
      }     
      
    }
    
  }
  
  /**
   * Actualizes the model's ElementPseudoBoundar (Elements which surround the plastic nodes.
   * @param model The BemModel.
   * @param newInternalElements The list of the recently created cells.
   */

  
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
    
    //Creating bidimensional from unidimensional element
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
    
    //Creating unidimensional from bidimensional element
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
  private BemNode getNodeBetweenNodes(BemElement be, BemNode node1, BemNode node2) {
    
    BemNode node = new BemNode();
    
    if (be.getShape() instanceof BQ8){
      int a = be.coincidesWithWhichIncidence(node1);
      int b = be.coincidesWithWhichIncidence(node2);
      ArrayList<Integer> numbers = putNumbersInCrescentOrder(a, b);
      int s = numbers.get(0);
      int h = numbers.get(1);
      
      int nodePosition = 0;
      
      if ((h - s == 1)) {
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
  
  /**
   * Returns the nodes of the adjacent boundary element others than the given node.
   * @param model BemModel.
   * @param be the boundary element given.
   * @param n given node.
   * @return the nodes of the adjacent boundary element others than the given node.
   */
  private ArrayList<BemNode> getOtherNodes(BemModel model, BemElement be, BemNode n) {
    
    ArrayList<BemNode> finalNodes = new ArrayList<BemNode>();
    
    ArrayList<BemElement> bound = model.getNodePseudoBoundaryElements(n);
    
    BemElement beOther = new BemElement();
    
    for (BemElement beTest : bound) {
      
      for (int i = 0; i < be.getIncidence().size(); i++) {
        BemNode nodeTest1 = (BemNode) beTest.getIncidence().get(i).getNode();
        BemNode nodeTest2 = (BemNode) be.getIncidence().get(i).getNode();;
        if (nodeTest1.coincides(nodeTest2)) {
          
        } else {
          beOther = beTest;
          break;
          
        }        
      }      
    }
    
    for (int i = 0; i < beOther.getIncidence().size(); i++) {
      BemNode no = (BemNode) beOther.getIncidence().get(i).getNode();
      if (!no.coincides(n)) {
        finalNodes.add(no);
      }
    }    
    return finalNodes;    
  }
  
  private BemNode getNextCellCornerNode(BemElement cell, BemNode node) {
    
    BemNode nextNode = new BemNode();
    int position = cell.coincidesWithWhichIncidence(node);
    int newPosition = 0;
    
    if (position == 0 || position == 1 || position == 2) {
      newPosition = position + 1;
      nextNode = (BemNode) cell.getIncidence().get(newPosition).getNode();
    }
    
    nextNode = (BemNode) cell.getIncidence().get(newPosition).getNode();
    
    return nextNode;
  }
  
  /**
   * Actualizes the ElementPseudoBoundary.
   * @param model BemModel.
   * @param cell InternalElement.
   */
  private void actualizeElementPseudoBoundary(BemModel model, BemElement cell) {
           
    //Loop on cell nodes
    for (int i = 0; i < 4 ; i++) {
      
      ArrayList<BemNode> nodesForPseudoBoundaryElement = new ArrayList<BemNode>();
      initNodesForNewInternalElementList(cell, nodesForPseudoBoundaryElement);
      
      BemNode node1 = (BemNode) cell.getIncidence().get(i).getNode();
      BemNode node2 = getNextCellCornerNode(cell, node1);
      
      ArrayList<BemNode> nodes = new ArrayList<BemNode>();      
      nodes.add(node1);
      nodes.add(node2);
      
      ArrayList<BemElement> testElementsList = new ArrayList<BemElement>();
            
      for (int k = 0; k < nodes.size(); k++) {
        ArrayList<BemElement> arrayElements = model.getNodePseudoBoundaryElements(nodes.get(k));
        for (int l = 0; l < arrayElements.size(); l++) {
          BemElement ele = arrayElements.get(l);
          if (!testElementsList.contains(ele)) {
            testElementsList.add(ele);
          }
        }
      }
      
      //Control variable
      int a = 0;
      
      for (int k = 0; k < testElementsList.size() ; k++) {        
        BemElement ele = testElementsList.get(k);
        if (ele.containNodeAsIncidence(node1) && ele.containNodeAsIncidence(node2)) {
          model.getPseudoBoundaryElements().remove(ele);
          a = 1;
        }
      }
      
      //Creating and adding new element for pseudoBoundary.
      if (a == 0) {
        
        nodesForPseudoBoundaryElement.set(1, node1);
        nodesForPseudoBoundaryElement.set(0, node2);
        
        if (cell.getShape() instanceof BQ8) {        
          BemNode node3 = getNodeBetweenNodes(cell, node1, node2);
          nodesForPseudoBoundaryElement.set(2, node3);
        }
        
        //Acho que não precisa dessa linha também
//        this.setUpNewNodesParametersAndAddToModel(model, nodesForPseudoBoundaryElement);
        
        
        BemElement newElement = this.createElementForPseudoBoundary(model, nodesForPseudoBoundaryElement);
        
        this.setUpNewCellsParameter(model, newElement);
        
        model.getPseudoBoundaryElements().add(newElement);        
      }        
    }     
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
  
  private BemElement getBiggestElement(ArrayList<BemElement> elementsList) {
    
    BemElement biggestElement = new BemElement();
    double lenght = 0.0;
    double lenghti = 0.0;    
    
    for (BemElement be : elementsList) {
      
      lenght = be.getElementLength().norm();
      
      if(lenght > lenghti){
        lenghti = be.getElementLength().norm();
        biggestElement = be;        
      }           
    }    
    return biggestElement;
  }

  
}