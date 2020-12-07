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

package br.ufmg.dees.insane.model.modeldatamanager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;



public class NodalDuplicationDataManager extends ModelDataManager implements Cloneable {
  
  /**
   * Limit that defines if there is nodal duplication or not.
   */
  private double limitCrack = 0.001;
  
  /**
 * This boolean reports whether a node is restricted or not.
 */
boolean restrainedNode = false;
  
  /**
   * List of extra nodes originated of the nodal duplication.
   */
  ArrayList<Node> extraNodeList = new ArrayList<Node>();
  
  /**
   * The constructor of this class.
   */
  public NodalDuplicationDataManager() {

  }

  public NodalDuplicationDataManager(Model model) {
    this.setModel(model);
  }
  
  

  /**
   * Initialize.
   */
  public void init() {

  }

  @Override
  public void compute() throws Exception {
    //finding the elements that a specific node belong
    //list of all nodes of the model in the end of a step
    ListIterator<Node> nodeList = this.getModel().getNodesList().listIterator();
    while (nodeList.hasNext()) {
      this.setRestrainedNode(false);
      Node referenceNode = nodeList.next();
      //checking for nodal restriction (Restrained nodes must not be duplicated)
      ArrayList<Boolean> nodeRestrains = referenceNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue();
      for (int index = 0; index < nodeRestrains.size(); index++) {
          boolean restrain = nodeRestrains.get(index);
          if (restrain == true) {
        	  this.setRestrainedNode(true);
          }
      }
      if(this.isRestrainedNode() == false) {
    	  String referenceNodeLabel = referenceNode.getLabel();
          //getting the phase field value associated with the reference node
          double phaseField = (Double) referenceNode.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);
          // this boolean marks that the reference node was not duplicated yet
          boolean nodeDuplicated = false;
          //possible new node (if the duplication is needed)
          ElementNode newElementNode = new ElementNode();
          // if the limit crack is reached, it starts the nodal duplication
          if (phaseField >= this.getLimitCrack()) {
            ListIterator<Element> referenceElementList = referenceNode.getArrayNodeElementCloud(Node.ELEMENTS_LIST).listIterator();
             while (referenceElementList.hasNext()) {
               // elements that contain the reference node
               Element currentElm = referenceElementList.next();
               IPoint3d barycenter = (IPoint3d) currentElm.getElementValues(Element.BARYCENTER);
               //the elements which are on the left of the reference node do not suffer modifications
               //the elements which are on the left now has a new node in his incidence that replaces the reference node
                 if(barycenter.getX() > referenceNode.getX()) { 
                int i = this.getIncidencePosition(currentElm, referenceNode);
                 if (nodeDuplicated == false) {
                   //it informs that this node has already been duplicated
                   nodeDuplicated = true;
                   ElementNode currentNode = currentElm.getNode(referenceNodeLabel);
                   newElementNode = this.duplicator(currentNode);
                   System.out.println("Reference node - Label: " + currentNode.getLabel() + "; Code: " +  currentNode.getNode());
                   System.out.println("New node - Label: " +  newElementNode.getLabel() + "; Code: " + newElementNode.getNode());
                   currentElm.getIncidence().set(i, newElementNode);
                   currentElm.setElementGlobalIndexes();//AQUI COLOCAR O setElementGlobalIndexes()
                   this.getExtraNodeList().add(newElementNode.getNode());
                 } else if (nodeDuplicated == true) {
                   /*if another element contains the reference node and its barycenter is on the right, 
                    * this element must use the same duplicated node as the the other element in same situation*/
                   currentElm.getIncidence().set(i, newElementNode);
                 }
               }
             }
          }
      }
    }
    this.newNodeList();
  }

  /**
   * This method is responsible to duplicate an ElementNode
   */
  @SuppressWarnings("unchecked")
  public ElementNode duplicator(ElementNode elementNode) throws CloneNotSupportedException{
    Node newNode = new Node();
    ElementNode newElementNode = new ElementNode();
    newNode.setPoint(elementNode.getNode().getPoint());
    int newNodeIdentifier = this.getModel().getNodesList().size() + this.getExtraNodeList().size() + 1;
    String newNodeLabel = Integer.toString(newNodeIdentifier);
    newNode.setLabel(newNodeLabel);
    newNode.setNodeValues((HashMap<String, Object>) elementNode.getNode().getNodeValues().clone());
    newElementNode.setNode(newNode);
    newElementNode.setElementNodeValues((HashMap<String, Object>) elementNode.getElementNodeValues().clone());
    newElementNode.setDofLables(elementNode.getDofLables());
    newElementNode.setGlobalDofIndexes(elementNode.getGlobalDofIndexes());
    // Creating the additional keys from Phase-field problems
    newElementNode.getNode().setNodeValues(Node.ADDITIONAL_RESTRAINTS, elementNode.getNodeValues(Node.ADDITIONAL_RESTRAINTS));
    newElementNode.getNode().setNodeValues(Node.ADDITIONAL_PRE_STATE_VARIABLE, elementNode.getNodeValues(Node.ADDITIONAL_PRE_STATE_VARIABLE));
    newElementNode.getNode().setNodeValues(Node.ADDITIONAL_STATE_VARIABLE, elementNode.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE));
    newElementNode.getNode().setNodeValues(Node.ADDITIONAL_DOF_LABELS, elementNode.getNodeValues(Node.ADDITIONAL_DOF_LABELS));
    newElementNode.getNode().setNodeValues(Node.ADDITIONAL_EQUATIONS, elementNode.getNodeValues(Node.ADDITIONAL_EQUATIONS));
    return newElementNode;
  }
  
  /** This method informs the index of a node in the element incidence
   * @param element current element
   * @param node node which is necessary to know the position in the incidence
   * @return
   */
  public int getIncidencePosition(Element element, Node node) {
    int position = 0;
    int i = 0;
    ListIterator<ElementNode> elementNodes = element.getIncidence().listIterator();
    while (elementNodes.hasNext()) {
      Node currentNode = elementNodes.next().getNode();
      if(currentNode.getLabel().equals(node.getLabel())) {
        position = i;
        break;
      }
      i = i + 1;
    }
    return position;
    
  }
  
  /** 
   * This method created a new node list, including the original list
   * and the duplicated nodes
   */
  public void newNodeList() {
    ListIterator<Node> newNodeList = this.getExtraNodeList().listIterator();
    while (newNodeList.hasNext()) {
      Node currrentNewNode = newNodeList.next();
      this.getModel().getNodesList().add(currrentNewNode);
    }
    this.setExtraNodeList(new ArrayList<Node>());
  }
  
  public double getLimitCrack() {
    return limitCrack;
  }

  public void setLimitCrack(double limitCrack) {
    this.limitCrack = limitCrack;
  }

  public ArrayList<Node> getExtraNodeList() {
    return extraNodeList;
  }

  public void setExtraNodeList(ArrayList<Node> nodeList) {
    this.extraNodeList = nodeList;
  }

public boolean isRestrainedNode() {
	return restrainedNode;
}

public void setRestrainedNode(boolean restrainedNode) {
	this.restrainedNode = restrainedNode;
}

  
  
}