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

import br.ufmg.dees.insane.geometry.geometrictransformations.transformations.RotationInZ;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.ContinuousDiscontinuousApproach;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;



public class NodalDuplicationDataManager extends ModelDataManager implements Cloneable {
   
  /**
 * This boolean reports whether a node is restricted or not.
 */
  boolean restrainedNode = false;
  
  /**
   * List of extra nodes originated of the nodal duplication.
   */
  ArrayList<Node> extraNodeList = new ArrayList<Node>();
  
  /**
   * List of the original nodes that have been duplicated.
   */
  ArrayList<Node> originalDuplicatedNodeList = new ArrayList<Node>();
  
  /**
   * List of nodes that are not part of the model anymore.
   */
  ArrayList<Node> removingNodeList = new ArrayList<Node>();
  
  /**
   * List of elements that at least one node has already gone through the duplication process.
   */
  ArrayList<Element> withDuplicateNodeElementList = new ArrayList<Element>();
  
  /**
   * List of elements that are not part of the model anymore.
   */
  ArrayList<Element> removingElementList = new ArrayList<Element>();
  
  double tolerance = 0.000000009;
  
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
  
  /**
   * This method is responsible to call the processes of nodal duplication and element erosion
   */
  @Override
  public void compute() throws Exception { 
    //Verifying the erosion process
    this.checkingErosion();
    //list of all nodes of the model in the end of a step
    ListIterator<Node> nodeList = this.getModel().getNodesList().listIterator();
    while (nodeList.hasNext()) {
      //current node
      Node referenceNode = nodeList.next();
      //Verifying if the node is restrained or not
      this.checkingRestraints(referenceNode);
      if(this.isRestrainedNode() == false) {
        //Evaluating the duplication process  
        this.isThereDuplication(referenceNode);
      }
    }
  //call the method that analyzes if some nodes that have already been duplicate will pass for another duplication 
  this.extraDuplication();
  //call the method that excludes free nodes
  this.removingNodeList();
  //call the method that update the node list of the model
  this.newNodeList();
  }
  
  /** This method conducts the required tests to inform if a node will be duplicate or not
   * @param referenceNode current node 
   * @throws Exception
   */
  public void isThereDuplication(Node referenceNode) throws Exception { // this boolean marks that the reference node was not duplicated yet
    boolean nodeDuplicated = false;
    //possible new node (if the duplication is needed)
    ElementNode newElementNode = new ElementNode();
    // if the limit crack is reached, it starts the nodal duplication
    if (this.isCracked(referenceNode) && !this.thereAreNodeExceptions(referenceNode)) {
      //setting the boolean that informs this node have been going through the duplication process
      this.settingIsCloned(referenceNode);
      //cloud of elements connected to the reference node
      ArrayList<Element> referenceElementCloud = referenceNode.getArrayNodeElementCloud(Node.ELEMENTS_CLOUD);
      //new cloud of elements that will be connected to the reference node after the duplication 
      ArrayList<Element> referenceElementCloudUpdated = new ArrayList<Element>();
      //Checking all the elements of the element cloud
      ListIterator<Element> referenceElementCloudIterator = referenceElementCloud.listIterator();
       while (referenceElementCloudIterator.hasNext()) {
         // elements that contain the reference node
         Element currentElm = referenceElementCloudIterator.next();
         //setting the current element in a list which contains all the elements with duplicate nodes
         if(this.getWithDuplicateNodeElementList().contains(currentElm) == false) {
           this.getWithDuplicateNodeElementList().add(currentElm);
         }   
         //considering the local system, informs if the element barycenter is on the right or the left
         //of the reference node
         boolean isElementOnTheRight = this.checkingBarycenterPosition(currentElm, referenceNode);
         //if the element barycenter is on the right of reference node, its incidence will be update
         //the reference node will be replaced by the new node created by the duplication process
         if(isElementOnTheRight) { 
           //position of the reference node in the incidence of the current element
          int i = this.getIncidencePosition(currentElm, referenceNode);
          //if its the first time this node is getting into the duplication process
           if (nodeDuplicated == false) { 
             //it informs that this node has already been duplicated
             nodeDuplicated = true;
             //the current element node (this object its similar to a node, but it is related to an element)
             ElementNode currentNode = currentElm.getIncidence().get(i);
             //calling the method that returns a new node based on the currentNode
             newElementNode = this.duplicator(currentNode, currentElm);
             //comments to inform about the duplication process
             System.out.println("Reference node - Label: " + currentNode.getLabel());
             System.out.println("New node - Label: " +  newElementNode.getLabel());
             //calling the method that updates some node lists 
             this.nodeUpdate(currentElm, referenceNode, newElementNode);                   
           } 
           //if another element contains the reference node and its barycenter is on the right, 
           //this element must use the same duplicated node as the the other element in same situation
           //updating incidence
           currentElm.getIncidence().set(i, newElementNode);
         }
         //if the element barycenter is on the left of the reference node, it will keeps the reference node
         else {
           //the current element remains in the elements cloud of the current node
           referenceElementCloudUpdated.add(currentElm);
         }
     }
     //updating the element list of the reference node and the new node
     this.elementListUpdate(referenceElementCloud, referenceElementCloudUpdated, newElementNode, referenceNode);      
  }
    //cleaning the values inside the key NODAL_DAMAGE_CRACK
    referenceNode.setNodeValues(Node.NODAL_DAMAGE_CRACK, new DoublePointValues());
  }
  
  /** This method evaluates if an extra duplication is necessary on not 
   * just the nodes in the extra node list are analyzed (list with the new nodes)
   * and in the  original duplicated node (list that contains nodes that have already been duplicate) 
   * @throws Exception
   */
  public void extraDuplication() throws Exception {
    ArrayList<Node> auxiliarNodeList = new ArrayList<Node>();
    if(this.getExtraNodeList() !=null) {
      ListIterator<Node> extraNodesIterator = this.getExtraNodeList().listIterator();
      // ListIterator<Element> elementListIterator = this.getWithDuplicateNodeElementList().listIterator();
      while(extraNodesIterator.hasNext()) {
        Node currentExtraNode = extraNodesIterator.next();
        if (currentExtraNode.getArrayNodeElementCloud(Node.ELEMENTS_CLOUD).size() == 2) {
          auxiliarNodeList.add(currentExtraNode);
        }
      }
  }
    if(this.getOriginalDuplicatedNodeList() !=null) {
      ListIterator<Node> originalDuplicatedNodesIterator = this.getOriginalDuplicatedNodeList().listIterator();
      // ListIterator<Element> elementListIterator = this.getWithDuplicateNodeElementList().listIterator();
      while(originalDuplicatedNodesIterator.hasNext()) {
        Node currentDuplicatedNode = originalDuplicatedNodesIterator.next();
        if (currentDuplicatedNode.getArrayNodeElementCloud(Node.ELEMENTS_CLOUD).size() == 2) {
          auxiliarNodeList.add(currentDuplicatedNode);
        }
      }
  }
    //já tenho a lista, resta duplicar. %PAREI AQUI
    ListIterator<Node> auxiliarNodeListIterator = auxiliarNodeList.listIterator();
    while(auxiliarNodeListIterator.hasNext()) {
      Node currentAuxNode = auxiliarNodeListIterator.next();
      System.out.println("Extra duplication - Node: " + currentAuxNode.getLabel());
      this.isThereDuplication(currentAuxNode);
    }
  }
  
  //updating the element list of the reference and the new node
  public void nodeUpdate(Element currentElm, Node referenceNode, ElementNode newElementNode) {
    //setting global indexes
    currentElm.setElementGlobalIndexes();
    //filling lists
    this.getExtraNodeList().add(newElementNode.getNode());
    if(!this.getOriginalDuplicatedNodeList().contains(referenceNode)) {
      this.getOriginalDuplicatedNodeList().add(referenceNode);
    }    
  }
  
  public void elementListUpdate(ArrayList<Element> referenceElementCloud, ArrayList<Element> referenceElementCloudUpdated, ElementNode newElementNode, Node referenceNode) {
    if(newElementNode.getNode() != null) { //only get into here if there is a new node
      this.newNodeElementList(referenceElementCloud, referenceElementCloudUpdated, newElementNode.getNode());
      this.connectedNodes(newElementNode.getNode());
      ArrayList<Node> newNodeCloud = newElementNode.getNode().getArrayConnectedNodesList(Node.CONNECTED_NODES);
      if(newNodeCloud.size() == 0) {
        this.getRemovingNodeList().add(newElementNode);
      }
    }             
    referenceNode.setNodeValues(Node.ELEMENTS_CLOUD, referenceElementCloudUpdated);  
    this.connectedNodes(referenceNode);  
    ArrayList<Node> referenceNodeCloud = referenceNode.getArrayConnectedNodesList(Node.CONNECTED_NODES);
    if(referenceNodeCloud.size() == 0) {
      this.getRemovingNodeList().add(referenceNode);
    }
  }
  
  public boolean checkingBarycenterPosition(Element currentElm, Node referenceNode) throws CloneNotSupportedException {
    boolean isElementOnTheRight = false;
    IPoint3d barycenter = (IPoint3d) currentElm.getElementValues(Element.BARYCENTER);
    IPoint3d referencePoint = (IPoint3d) referenceNode.getPoint();
    IPoint3d localReferencePoint = this.localPoint(referenceNode, referencePoint);
   //calculating the barycenter in the local system
    IPoint3d localBarycenter = this.localPoint(referenceNode, barycenter);
    if(localBarycenter.getX() > localReferencePoint.getX()) { 
      isElementOnTheRight = true;
    }
    return isElementOnTheRight;
  }
    
  public void checkingErosion() {
    if(((ContinuousDiscontinuousApproach) this.getModel()).isElementsErosion()) {
      this.removingExcessiveStrainElements();
      this.removingFreeElements();
      this.removingOverLimitElements();
      this.newElementList();
      this.removingNodeList();
    }
  }
  
  public void checkingRestraints(Node referenceNode) {
    this.setRestrainedNode(false);
    //checking for nodal restriction (Restrained nodes must not be duplicated)
    ArrayList<Boolean> nodeRestrains = referenceNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue();
    for (int index = 0; index < nodeRestrains.size(); index++) {
        boolean restrain = nodeRestrains.get(index);
        if (restrain == true) {
          this.setRestrainedNode(true);
        }
    }
  }
  
  public void settingIsCloned(Node referenceNode) {
    BooleanPointValues isCloned = new BooleanPointValues();
    isCloned.addPointValue(true);
    referenceNode.setNodeValues(Node.IS_CLONED, isCloned);
  }
  
  public void removingExcessiveStrainElements() { // percorrer uma lista de elementos auxiliares
    // esses elementos devem ser aqueles cujo um dos nós já sofreu duplicação
    if(this.getWithDuplicateNodeElementList() !=null) {
    //ListIterator<Element> elementListIterator = this.getModel().getElementsList().listIterator();
    ListIterator<Element> elementListIterator = this.getWithDuplicateNodeElementList().listIterator();
    while(elementListIterator.hasNext()) {
      boolean remove = false;
      Element currentElement = elementListIterator.next();
      //if(currentElement.elementEquivalentStrainAverage() >= this.getModel().getMaterialsList().get(0).getMaterialValues(Material.CRITICAL_STRAIN)) {
      if(currentElement.elementFirstInvariantAverage() >= this.getModel().getMaterialsList().get(0).getMaterialValues(Material.CRITICAL_STRAIN)) {
        remove = true;
      }
      if(remove == true) {
        this.getRemovingElementList().add(currentElement);
      }
    }
    }
  }
  
  public void removingFreeElements() {
    if(this.getWithDuplicateNodeElementList() !=null) {
    //ListIterator<Element> elementListIterator = this.getModel().getElementsList().listIterator();
    ListIterator<Element> elementListIterator = this.getWithDuplicateNodeElementList().listIterator();
    while(elementListIterator.hasNext()) {
      boolean remove = false;
      Element currentElement = elementListIterator.next();
      int aux = 0;
      if(currentElement.getLabel().equals("2712")) {
        System.out.println("Get into here!");
      }
      ListIterator<ElementNode> nodeListIterator = currentElement.getIncidence().listIterator();
      while(nodeListIterator.hasNext()) {
        ElementNode currentNode = nodeListIterator.next();
        int size = currentNode.getNode().getArrayNodeElementCloud(Node.ELEMENTS_CLOUD).size();
        if(size == 1) {
          aux = aux + 1;
          if(aux == (currentElement.getIncidence().size() - 1)) {
            remove = true;
          }
        }
      }
      if(remove == true) {
        this.getRemovingElementList().add(currentElement);
        chekingNodesConnectedToRemovedElement(currentElement);
      }
    }
    }
  } 
  
   /**
   * This method removes from the element list the elements whose PF average is bigger that a previously determined limit
   */
   public void removingOverLimitElements() {
     //Analyzing each element
     if(this.getWithDuplicateNodeElementList() !=null) {
     //ListIterator<Element> elementListIterator = this.getModel().getElementsList().listIterator();
     ListIterator<Element> elementListIterator = this.getWithDuplicateNodeElementList().listIterator();
     while(elementListIterator.hasNext()) {
       Element currentElement = elementListIterator.next();
       double variableAverage = 0.0;
       if (((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion() == 1) {
         variableAverage = currentElement.elementPfAverage();
       } else {
         variableAverage = currentElement.elementDamageAverage();
       }
       if(variableAverage >= ((ContinuousDiscontinuousApproach) this.getModel()).getErosionLimit()) {
       //if the PF Average is bigger than the crack limit, we will remove the element from the element list
         this.getRemovingElementList().add(currentElement);
         chekingNodesConnectedToRemovedElement(currentElement);
       }       
     }
      //calling the method responsible to update the element list, removing all the element that is over the crack limit
     }
   }
   
   public void chekingNodesConnectedToRemovedElement(Element currentElement) {
     ListIterator<ElementNode> removingElementNodeIterator = currentElement.getIncidence().listIterator();
     while(removingElementNodeIterator.hasNext()) {
     Node currentNode = removingElementNodeIterator.next().getNode();
     ArrayList<Element> referenceElementCloud = currentNode.getArrayNodeElementCloud(Node.ELEMENTS_CLOUD);
     //If there is a node that only belongs to the removed element, we will also remove this node
     if(referenceElementCloud.size() == 1) {
       this.getRemovingNodeList().add(currentNode);
     } else {
       //if the node belongs to more elements, we need to update the node element cloud, removing the current element
       ListIterator<Element> referenceElementCloudIterator = referenceElementCloud.listIterator();
       ArrayList<Element> newElementCloud = new ArrayList<Element>();
       while(referenceElementCloudIterator.hasNext()) {
         Element currentReferenceElementCloud = referenceElementCloudIterator.next();
         if(currentReferenceElementCloud != currentElement){
           newElementCloud.add(currentReferenceElementCloud);
         }
       }
       //setting the new element cloud of the node inside the hash map
       currentNode.setNodeValues(Node.ELEMENTS_CLOUD, newElementCloud);
     }     
   }
   }     
   
   /** 
    * This method created a new element list, including the original list
    * and subtracting the removing element
    */
   public void newElementList() {
     ListIterator<Element> removingElementList = this.getRemovingElementList().listIterator();
     while (removingElementList.hasNext()) {
       Element removingElement = removingElementList.next();
       System.out.println("Removed element:" +  removingElement.getLabel());
       this.getModel().getElementsList().remove(removingElement);
       if(this.getWithDuplicateNodeElementList().contains(removingElement)) {//test
         this.getWithDuplicateNodeElementList().remove(removingElement);
       }
     }
     this.setRemovingElementList(new ArrayList<Element>());
   }
   
   /** 
    * This method created a new node list, including the original list
    * and the duplicated nodes
    */
   public void removingNodeList() {
     ListIterator<Node> removingNodeList = this.getRemovingNodeList().listIterator();
     while (removingNodeList.hasNext()) {
       Node currrentRemovingNode = removingNodeList.next();
       if(currrentRemovingNode.getLabel().equals("1466")) {
         System.out.println("Get into here!");
       }
       System.out.println("Removed node:" +  currrentRemovingNode.getLabel());
       this.getModel().getNodesList().remove(currrentRemovingNode);
     }
     this.setRemovingNodeList(new ArrayList<Node>());
   }
   
   public boolean isCracked(Node referenceNode) { 
     ElementNode referenceElementNode = this.getModel().getElementNode(referenceNode);
     boolean isCracked = false;
     double limit = ((ContinuousDiscontinuousApproach) this.getModel()).getCrackLimit();
     if(((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion() == 1) {
       if(referenceNode.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE) != null) {
         double phaseField = (Double) referenceNode.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);         
         if(phaseField >= limit) {
           isCracked = true;
         }
       } else {
         System.out.println("Phase-field is not an availabe crack criterion!");
       }
     } else if (((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion() == 2) {
       if(referenceElementNode.getElementNodeValuesObject(Node.NODAL_DEGENERATION) != null) {
         PrescribedDegeneration degeneration = (PrescribedDegeneration) referenceElementNode.getElementNodeValuesObject(Node.NODAL_DEGENERATION);//está certo isso?
         degeneration.update();
         double damage = (Double) degeneration.getRepresentation().getConstitutiveVariables(UnifiedConstitutiveModelFilter.DAMAGE_CRACK);  
         //preciso preencher em cada modelo constitutivo? com o que preencher quando houver mais de uma variável de dano
         //EX.: DANO VOLUMETRICO SEM SER NAO LOCAL (W_P?)
         if(damage >= limit) {
           isCracked = true;
         }
       } else {
         System.out.println("Damage is not an availabe crack criterion!");
       }
     }
     return isCracked;
   }
   
   public boolean isCracked2(Node referenceNode) {
     boolean isCracked = false;
     double limit = ((ContinuousDiscontinuousApproach) this.getModel()).getCrackLimit();
     if(((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion() == 1) {
       if(referenceNode.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE) != null) {
         double phaseField = (Double) referenceNode.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);         
         if(phaseField >= limit) {
           isCracked = true;
         }
       } else {
         System.out.println("Phase-field is not an availabe crack criterion!");
       }
     } else if (((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion() == 2) {
       ArrayList<Element> referenceElementList = referenceNode.getArrayNodeElementCloud(Node.ELEMENTS_CLOUD);
       int elementListSize = referenceElementList.size();
         ListIterator<Element> referenceElementListIterator = referenceElementList.listIterator();
         double totalDamage = 0.0;
         while (referenceElementListIterator.hasNext()) {
             // elements that contain the reference node
           Element currentElm = referenceElementListIterator.next();
             double damage = currentElm.elementDamageAverage();
             totalDamage = totalDamage + damage;
           }
         totalDamage = totalDamage / elementListSize;
       if(totalDamage >= limit) {
         isCracked = true;
       } 
     }
     return isCracked;
   }

   public IPoint3d localPoint(Node referenceNode, IPoint3d globalPoint) {
     IMatrix rotationMatrix = this.rotationMatrix(referenceNode);
     IVector globalVector = globalPoint.toVector();
     IVector localIVector = rotationMatrix.mul(globalVector);
     IPoint3d localPoint = new IPoint3d(localIVector.getElement(0), localIVector.getElement(1), localIVector.getElement(2));
     return localPoint;
   }

   public IMatrix rotationMatrix(Node referenceNode) {
     IMatrix matrixRotZ = new IMatrix(3,3);
     if(((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion() == 1) {
     ArrayList<Node> nodeCloud = referenceNode.getArrayConnectedNodesList(Node.CONNECTED_NODES);
     Node nodeMaxPf = this.getNodeMaxPf(nodeCloud);
     double deltaY = nodeMaxPf.getY() - referenceNode.getY();
     double deltaX = nodeMaxPf.getX() - referenceNode.getX();
     double h = Math.sqrt(deltaX*deltaX + deltaY*deltaY);
     double senTotal = deltaY / h;
     double cosTotal = deltaX / h;
     double sen = - cosTotal;
     double cos = senTotal;
     if(Math.abs(senTotal) < tolerance) {
       sen = 0;
       cos = 1;
     }  
     
     matrixRotZ.setElement(0, 0, cos);
     matrixRotZ.setElement(0, 1, sen);
     matrixRotZ.setElement(1, 0, -sen);
     matrixRotZ.setElement(1, 1, cos);
     matrixRotZ.setElement(2, 2, 1.0);
     } else if (((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion() == 2) {
       ArrayList<Node> nodeCloud = referenceNode.getArrayConnectedNodesList(Node.CONNECTED_NODES);
       Node nodeMaxDamage = this.getNodeMaxDamage(nodeCloud);
       double deltaY = nodeMaxDamage.getY() - referenceNode.getY();
       double deltaX = nodeMaxDamage.getX() - referenceNode.getX();
       double h = Math.sqrt(deltaX*deltaX + deltaY*deltaY);
       double senTotal = deltaY / h;
       double cosTotal = deltaX / h;
       double sen = - cosTotal;
       double cos = senTotal;
       if(Math.abs(senTotal) < tolerance) {
         sen = 0;
         cos = 1;
       }  
       
       matrixRotZ.setElement(0, 0, cos);
       matrixRotZ.setElement(0, 1, sen);
       matrixRotZ.setElement(1, 0, -sen);
       matrixRotZ.setElement(1, 1, cos);
       matrixRotZ.setElement(2, 2, 1.0);
       //matrixRotZ.setIdentity();
     }
     return matrixRotZ;
   }
   
   public Node getNodeMaxPf(ArrayList<Node> nodeCloud) {
     ListIterator<Node> nodeCloudIterator = nodeCloud.listIterator();
     Node nodeMaxPf = nodeCloud.get(0);
     double pF = 0.0;
     while(nodeCloudIterator.hasNext()) {
     Node currentNode = nodeCloudIterator.next();
     double currentPf = (Double) currentNode.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);
     if (currentPf > pF) {
       pF = currentPf;
       nodeMaxPf = currentNode;
     }
     }
     return nodeMaxPf;
 }
   public Node getNodeMaxDamage(ArrayList<Node> nodeCloud) {
     ListIterator<Node> nodeCloudIterator = nodeCloud.listIterator();
     Node nodeMaxDamage = nodeCloud.get(0);
     double damage = 0.0;
     while(nodeCloudIterator.hasNext()) {
     Node currentNode = nodeCloudIterator.next();
     double currentDamage = (Double) currentNode.getNodeValuesObject(Node.DAMAGE_AVERAGE);
     if (currentDamage > damage) {
       damage = currentDamage;
       nodeMaxDamage = currentNode;
     }
     }
     return nodeMaxDamage;
 }
   
	  /** This method is responsible to obtain the rotation matrix of an element degeneration
	  * @param currentElement
	  * @return rotationMatrix 
	  * 0 - the propagation direction is not controlled
	  * 1 - the propagation direction is based on the strain eigenvectors
	  * 2 - the propagation direction is based on the transformation matrix
	  */
	  public IMatrix rotationMatrix(Element currentElement) {
		  IMatrix rotationMatrix = new IMatrix(4, 4);
		  if (((ContinuousDiscontinuousApproach) this.getModel()).getPropagationCriterion() == 0) {
			  rotationMatrix.setIdentity();  
		  }
		  if (((ContinuousDiscontinuousApproach) this.getModel()).getPropagationCriterion() == 1) {
			  rotationMatrix = this.rotationMatrixStrainEigenVectors(currentElement);
		  }
		  if (((ContinuousDiscontinuousApproach) this.getModel()).getPropagationCriterion() == 2) {
			  rotationMatrix = this.rotationMatrixTransformation(currentElement); 
		  }
      if (((ContinuousDiscontinuousApproach) this.getModel()).getPropagationCriterion() == 3) {
        rotationMatrix = this.rotationMatrixStrainEigenValues(currentElement); 
      }
	  	  return rotationMatrix;
	  }
  
	  /** This method is responsible to obtain the rotation angle of an element degeneration
	 * @param currentElement
	 * @return angle 
	 */
	public IMatrix rotationMatrixTransformation(Element currentElement) { 
		  double angle = 0.0;
		  if(currentElement.getDegenerations().get(0).getRepresentation().getConstitutiveVariables(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX) != null) {
			  IMatrix trans = (IMatrix) currentElement.getDegenerations().get(0).getRepresentation().getConstitutiveVariables(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX);
			  angle = trans.getElement(0, 0);
			  angle = Math.abs(Math.sqrt(angle));
			  angle = Math.acos(angle);
			  angle = Math.toDegrees(angle); 
			  //angle = angle + 90;
		  }
		  RotationInZ rotZ = new RotationInZ(angle);
		  IMatrix matrixRotZ = rotZ.getMatrix();
		  return matrixRotZ;
	  }
	
	 /** This method is responsible to obtain the rotation matrix using the strain eigenvalues
   * @param currentElement
   * @return angle 
   */
  public IMatrix rotationMatrixStrainEigenValues(Element currentElement) { 
      double cos = 1.0;
      double sin = 0.0;
      Tensor eigenValues = (Tensor) currentElement.getDegenerations().get(0).getRepresentation().getConstitutiveVariables(UnifiedConstitutiveModelFilter.STRAIN_EIGENVALUES);
      double eps1 = eigenValues.getElement(0, 0);
      double eps2 = eigenValues.getElement(1, 1);
      //double angle = 0.0;
      IMatrix eigenVectors = (IMatrix) currentElement.getDegenerations().get(0).getRepresentation().getConstitutiveVariables(UnifiedConstitutiveModelFilter.STRAIN_EIGENVECTORS);
      //We always selected the perpendicular eigenvector to the crack direction
      //(if a crack is observed, the crack propagation will be the crack perpendicular direction
      if (eps1 > 0 && eps2 < 0) {
        cos = eigenVectors.getElement(1, 0);
        sin = eigenVectors.getElement(1, 1);
      } else if (eps1 < 0 && eps2 > 0) {
        cos = eigenVectors.getElement(0, 0);
        sin = eigenVectors.getElement(0, 1);
      } else if (eps1 >0 && eps2 > 0) {
        if(Math.abs(eps1) >= Math.abs(eps2)) {
          cos = eigenVectors.getElement(1, 0);
          sin = eigenVectors.getElement(1, 1);
        } else {
          cos = eigenVectors.getElement(0, 0);
          sin = eigenVectors.getElement(0, 1);
        }
      }
      //this condition is necessary to set the crack propagation direction in the first and fourth square
      if((sin > 0.0 && cos < 0.0) || (sin < 0.0 && cos < 0.0)) {
        sin = -sin;
        cos = -cos;
      }
      IMatrix rotationMatrix = new IMatrix(4, 4);
      rotationMatrix.setElement(0, 0, cos);
      rotationMatrix.setElement(0, 1, sin);
      rotationMatrix.setElement(1, 0, -sin);
      rotationMatrix.setElement(1, 1, cos);
      rotationMatrix.setElement(2, 2, 1.0);
      rotationMatrix.setElement(3, 3, 1.0);
      System.out.println("Sin: " + sin);
      System.out.println("Cos: " + cos);
      return rotationMatrix;
    }
   
	/** This method is responsible to obtain the rotation matrix of an element degeneration
	* @param currentElement
	* @return rotationMatrix 
	*/
	public IMatrix rotationMatrixStrainEigenVectors(Element currentElement) {
		  double cos = 1.0;
		  double sin = 0.0;
		  IMatrix rotationMatrix = new IMatrix(4, 4);
		  if(currentElement.getDegenerations().get(0).getRepresentation().getConstitutiveVariables(UnifiedConstitutiveModelFilter.STRAIN_EIGENVECTORS) != null) {
			  IMatrix eigenVectors = (IMatrix) currentElement.getDegenerations().get(0).getRepresentation().getConstitutiveVariables(UnifiedConstitutiveModelFilter.STRAIN_EIGENVECTORS);
			  cos = eigenVectors.getElement(0, 0);
			  sin = eigenVectors.getElement(0, 1);
		  }
		  rotationMatrix.setElement(0, 0, cos);
		  rotationMatrix.setElement(0, 1, sin);
		  rotationMatrix.setElement(1, 0, -sin);
		  rotationMatrix.setElement(1, 1, cos);
		  rotationMatrix.setElement(2, 2, 1.0);
		  rotationMatrix.setElement(3, 3, 1.0);
		  double angle = Math.acos(cos);
		  angle = Math.toDegrees(angle);
		  //System.out.println("Angle: " + angle);
		  return rotationMatrix;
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
	
	/** This method is responsible to feel the map ELEMENT_CLOUD of the new node
	  * @param referenceElementList original element list related with the reference node BEFORE the duplication
	  * @param referenceElementListUpdated updated element list related with the reference node AFTER the duplication
	  * @param newNode the new node from the nodal duplication process
	  */
	  public void newNodeElementList(ArrayList<Element> referenceElementCloud, ArrayList<Element> referenceElementCloudUpdated, Node newNode) {
	      ArrayList<Element> newNodeElementCloud = new ArrayList<Element>();
	      ListIterator<Element> referenceElementCloudIterator = referenceElementCloud.listIterator();
	      while (referenceElementCloudIterator.hasNext()) {
	          // elements that contain the reference node
	          Element currentElm = referenceElementCloudIterator.next();
	          if(referenceElementCloudUpdated.contains(currentElm) == false) {
	            newNodeElementCloud.add(currentElm);
	          }
	      }
	      newNode.setNodeValues(Node.ELEMENTS_CLOUD, newNodeElementCloud);
	  }

	/**
	 * This method is responsible to fill the CONNECTED_NODES
	 * which are the nodes connected with the reference node by an edge
	 */
	public void connectedNodes(Node node) {
	    // Loop in the element list
	        node.setNodeValues(Node.CONNECTED_NODES, new ArrayList<Node>());
	        ListIterator<Element> elementsList = node.getArrayNodeElementCloud(Node.ELEMENTS_CLOUD).listIterator();
	        while (elementsList.hasNext()) {
	        Element currentElement = elementsList.next();
	        ArrayList<ElementNode> incidence = currentElement.getIncidence();
	        ListIterator<ElementNode> incidenceIterator = incidence.listIterator();
	        int i = 0;
	        // Loop in the incidence of the current element
	        while(incidenceIterator.hasNext()) {
	          //nodes connected by an edge: current node and  next node
	          Node currentNode = incidenceIterator.next().getNode();
	          Node nextNode = new Node();
	          Node previousNode = new Node();
	          if(node == currentNode) {
	            if(i == 0) {
	              nextNode = incidence.get(i+1).getNode();
	              previousNode = incidence.get(incidence.size() - 1).getNode();
	            }
	            else if (0 < i && i < incidence.size() - 1) {
	              nextNode = incidence.get(i+1).getNode();
	              previousNode = incidence.get(i-1).getNode();
	            } else if (i == incidence.size() - 1){
	              nextNode = incidence.get(0).getNode();
	              previousNode = incidence.get(i-1).getNode();
	            }
	            this.updatingNodeCloud(node, nextNode);
	            this.updatingNodeCloud(node, previousNode);
	          }
	          i = i + 1;
	        }
	   }
	     ArrayList<Node> nodeCloud = node.getArrayConnectedNodesList(Node.CONNECTED_NODES);
	     ListIterator<Node> nodeCloudIterator = nodeCloud.listIterator();
	     String test = ": nodes associated --> ";
	     while(nodeCloudIterator.hasNext()) {
	       test = test + nodeCloudIterator.next().getLabel() + " ;";
	     }       
	     System.out.println("Node " + node.getLabel() + test);
	   }
	
	/** This method is responsible to add a node in the CONNECTED_NODES map
	 * @param referenceNode
	 * @param nodeIntoNodeCloude
	 */
	public void updatingNodeCloud(Node node, Node nodeIntoNodeCloud){
	  if(node.getArrayConnectedNodesList(Node.CONNECTED_NODES).contains(nodeIntoNodeCloud) == false) {
	    node.getArrayConnectedNodesList(Node.CONNECTED_NODES).add(nodeIntoNodeCloud);
	  }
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
	  /*ListIterator<Node> removingNodeList = this.getRemovingNodeList().listIterator();
	  while (removingNodeList.hasNext()) {
	    Node currrentRemovingNode = removingNodeList.next();
	    System.out.println("Removed node:" +  currrentRemovingNode.getLabel());
	    this.getModel().getNodesList().remove(currrentRemovingNode);
	  }*/
	  this.setExtraNodeList(new ArrayList<Node>());
	  //this.setRemovingNodeList(new ArrayList<Node>());
	}	
	
  /**
   * This method is responsible to duplicate an ElementNode
   */
  @SuppressWarnings("unchecked")
  public ElementNode duplicator(ElementNode elementNode, Element currentElement) throws CloneNotSupportedException{
    Node newNode = new Node();
    ElementNode newElementNode = new ElementNode();
    IPoint3d newIPoint3d = new IPoint3d(elementNode.getNode().getPoint().getX(), elementNode.getNode().getPoint().getY(), elementNode.getNode().getPoint().getZ());
    newNode.setPoint(newIPoint3d);
    //int newNodeIdentifier = this.getModel().getNodesList().size() + this.getExtraNodeList().size() + 1;
    int newNodeIdentifier = ((ContinuousDiscontinuousApproach)this.getModel()).getNodeListPreviousSize() + 1;
    ((ContinuousDiscontinuousApproach) this.getModel()).setNodeListPreviousSize(newNodeIdentifier);
    String newNodeLabel = Integer.toString(newNodeIdentifier);
    newNode.setLabel(newNodeLabel);
    //newNode.setNodeValues((HashMap<String, Object>) elementNode.getNode().getNodeValues().clone());
    newElementNode.setNode(newNode);
    newElementNode.setElementNodeValues((HashMap<String, Object>) elementNode.getElementNodeValues().clone()); //is it necessary to clone map for map? like the node values?
    newElementNode.setDofLables(elementNode.getDofLables());
    newElementNode.setGlobalDofIndexes(elementNode.getGlobalDofIndexes());
    BooleanPointValues isCloned = new BooleanPointValues();
    isCloned.addPointValue(true);
    newElementNode.getNode().setNodeValues(Node.IS_CLONED, isCloned);
    //Cloning the traditional hash maps of a node
    if((Double) elementNode.getNode().getNodeValuesObject(Node.DAMAGE_AVERAGE) != null) {
      double damage = (Double) elementNode.getNode().getNodeValuesObject(Node.DAMAGE_AVERAGE);
      newElementNode.getNode().setNodeValues(Node.DAMAGE_AVERAGE, damage);
    }
    if((DoublePointValues) elementNode.getNode().getNodeValues(Node.NODAL_DAMAGE_CRACK) != null) {
      DoublePointValues nodalDamage = new DoublePointValues((DoublePointValues) elementNode.getNode().getNodeValues(Node.NODAL_DAMAGE_CRACK));
      newElementNode.getNode().setNodeValues(Node.NODAL_DAMAGE_CRACK, nodalDamage);
    }
    if((PointValues) elementNode.getNode().getNodeValues(Node.DOF_LABELS) != null) {
      PointValues dofLabels = new StringPointValues((StringPointValues) elementNode.getNode().getNodeValues(Node.DOF_LABELS));
      newElementNode.getNode().setNodeValues(Node.DOF_LABELS, dofLabels);
    }
    if((BooleanPointValues) elementNode.getNode().getNodeValues(Node.RESTRAINTS) != null) {
      BooleanPointValues restraints = new BooleanPointValues((BooleanPointValues) elementNode.getNode().getNodeValues(Node.RESTRAINTS));
      newElementNode.getNode().setNodeValues(Node.RESTRAINTS, restraints);
    }
    if((DoublePointValues) elementNode.getNode().getNodeValues(Node.COEFFICIENTS_C) != null) {
      DoublePointValues stiffness = new DoublePointValues((DoublePointValues) elementNode.getNode().getNodeValues(Node.COEFFICIENTS_C));
      newElementNode.getNode().setNodeValues(Node.COEFFICIENTS_C, stiffness);
    }
    if((DoublePointValues) elementNode.getNode().getNodeValues(Node.STATE_VARIABLE) != null) {
      DoublePointValues stateVar = new DoublePointValues((DoublePointValues) elementNode.getNode().getNodeValues(Node.STATE_VARIABLE));
        newElementNode.getNode().setNodeValues(Node.STATE_VARIABLE, stateVar);
    }
    if((DoublePointValues) elementNode.getNode().getNodeValues(Node.PRE_STATE_VARIABLE) != null) {
        DoublePointValues preStateVar = new DoublePointValues((DoublePointValues) elementNode.getNode().getNodeValues(Node.PRE_STATE_VARIABLE));
        newElementNode.getNode().setNodeValues(Node.PRE_STATE_VARIABLE, preStateVar);
    }
    if((DoublePointValues) elementNode.getNode().getNodeValues(Node.DERIVED_STATE_VARIABLE) != null) {
        DoublePointValues derivedStateVar = new DoublePointValues((DoublePointValues) elementNode.getNode().getNodeValues(Node.DERIVED_STATE_VARIABLE));
        newElementNode.getNode().setNodeValues(Node.DERIVED_STATE_VARIABLE, derivedStateVar);
    } 
    if((DoublePointValues) elementNode.getNode().getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE) != null) {
        DoublePointValues secondDerivedStateVar = new DoublePointValues((DoublePointValues) elementNode.getNode().getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE));
        newElementNode.getNode().setNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE, secondDerivedStateVar);
    } 
    if((DoublePointValues) elementNode.getNode().getNodeValues(Node.UNKNOWN_DUAL_VARIABLE) != null) {
        DoublePointValues unknowDualVar = new DoublePointValues((DoublePointValues) elementNode.getNode().getNodeValues(Node.UNKNOWN_DUAL_VARIABLE));
        newElementNode.getNode().setNodeValues(Node.UNKNOWN_DUAL_VARIABLE, unknowDualVar);
    } 
    if((DoublePointValues) elementNode.getNode().getNodeValues(Node.DUAL_VARIABLE) != null) {
        DoublePointValues dualVar = new DoublePointValues((DoublePointValues) elementNode.getNode().getNodeValues(Node.DUAL_VARIABLE));
        newElementNode.getNode().setNodeValues(Node.DUAL_VARIABLE, dualVar);
    } 
    if((IntPointValues) elementNode.getNode().getNodeValues(Node.EQUATIONS) != null) {
        IntPointValues equations = new IntPointValues((IntPointValues) elementNode.getNode().getNodeValues(Node.EQUATIONS));
        newElementNode.getNode().setNodeValues(Node.EQUATIONS, equations);
    }
    //others maps
    BooleanPointValues dualRestraints = (BooleanPointValues) elementNode.getNode().getNodeValues(Node.DUAL_VARIABLE_RESTRAINT);
    newElementNode.getNode().setNodeValues(Node.DUAL_VARIABLE_RESTRAINT, dualRestraints);
    if((DoublePointValues) elementNode.getNode().getNodeValues(Node.PRE_DERIVED_STATE_VARIABLE) != null) {
        DoublePointValues preDerivedStateVar = new DoublePointValues((DoublePointValues) elementNode.getNode().getNodeValues(Node.PRE_DERIVED_STATE_VARIABLE));
        newElementNode.getNode().setNodeValues(Node.PRE_DERIVED_STATE_VARIABLE, preDerivedStateVar);
    }
    if((DoublePointValues) elementNode.getNode().getNodeValues(Node.PRE_DUAL_VARIABLE) != null) {
      DoublePointValues preDualVar = new DoublePointValues((DoublePointValues) elementNode.getNode().getNodeValues(Node.PRE_DUAL_VARIABLE));
        newElementNode.getNode().setNodeValues(Node.PRE_DUAL_VARIABLE, preDualVar);
    }
    if((DoublePointValues) elementNode.getNode().getNodeValues(Node.COEFFICIENTS_A) != null) {
      DoublePointValues a = new DoublePointValues((DoublePointValues) elementNode.getNode().getNodeValues(Node.COEFFICIENTS_A));
        newElementNode.getNode().setNodeValues(Node.COEFFICIENTS_A, a);
    }
    if((DoublePointValues) elementNode.getNode().getNodeValues(Node.COEFFICIENTS_B) != null) {
      DoublePointValues b = new DoublePointValues((DoublePointValues) elementNode.getNode().getNodeValues(Node.COEFFICIENTS_B));
        newElementNode.getNode().setNodeValues(Node.COEFFICIENTS_B, b);
    }
    if((DoublePointValues) elementNode.getNode().getNodeValues(Node.ENRICHMENT_TYPE) != null) {
      DoublePointValues enrichmentType = new DoublePointValues((DoublePointValues) elementNode.getNode().getNodeValues(Node.ENRICHMENT_TYPE));
        newElementNode.getNode().setNodeValues(Node.ENRICHMENT_TYPE, enrichmentType);
    }
    if((DoublePointValues) elementNode.getNode().getNodeValues(Node.SCALING_FACTOR) != null) {
      DoublePointValues scalingFactor = new DoublePointValues((DoublePointValues) elementNode.getNode().getNodeValues(Node.SCALING_FACTOR));
        newElementNode.getNode().setNodeValues(Node.SCALING_FACTOR, scalingFactor);
    }
    if((StringPointValues) elementNode.getNode().getNodeValues(Node.LOCAL_ENRICHER) != null) {
      StringPointValues localEnricher = new StringPointValues((StringPointValues) elementNode.getNode().getNodeValues(Node.LOCAL_ENRICHER));
        newElementNode.getNode().setNodeValues(Node.LOCAL_ENRICHER, localEnricher);
    }
    if((DoublePointValues) elementNode.getNode().getNodeValues(Node.MFREE_NODAL_STRAINS) != null) {
      DoublePointValues mfreeNodalStrains = new DoublePointValues((DoublePointValues) elementNode.getNode().getNodeValues(Node.MFREE_NODAL_STRAINS));
        newElementNode.getNode().setNodeValues(Node.MFREE_NODAL_STRAINS, mfreeNodalStrains);
    }
    if((DoublePointValues) elementNode.getNode().getNodeValues(Node.MFREE_NODAL_STRESSES) != null) {
      DoublePointValues mfreeNodalStresses = new DoublePointValues((DoublePointValues) elementNode.getNode().getNodeValues(Node.MFREE_NODAL_STRESSES));
        newElementNode.getNode().setNodeValues(Node.MFREE_NODAL_STRESSES, mfreeNodalStresses);
    }
    // Creating the additional keys from Phase-field problems
    if(elementNode.getNode().getNodeValues(Node.ADDITIONAL_RESTRAINTS) != null) {
      BooleanPointValues additionalRestrains = new BooleanPointValues((BooleanPointValues) elementNode.getNode().getNodeValues(Node.ADDITIONAL_RESTRAINTS));
      newElementNode.getNode().setNodeValues(Node.ADDITIONAL_RESTRAINTS, additionalRestrains);
      DoublePointValues additionalPreStateVar = new DoublePointValues((DoublePointValues) elementNode.getNode().getNodeValues(Node.ADDITIONAL_PRE_STATE_VARIABLE));
      newElementNode.getNode().setNodeValues(Node.ADDITIONAL_PRE_STATE_VARIABLE, additionalPreStateVar);
    DoublePointValues additionalStateVar = new DoublePointValues((DoublePointValues) elementNode.getNode().getNodeValues(Node.ADDITIONAL_STATE_VARIABLE));
      newElementNode.getNode().setNodeValues(Node.ADDITIONAL_STATE_VARIABLE, additionalStateVar);
      StringPointValues additionalDofLabels = new StringPointValues((StringPointValues) elementNode.getNode().getNodeValues(Node.ADDITIONAL_DOF_LABELS));
      newElementNode.getNode().setNodeValues(Node.ADDITIONAL_DOF_LABELS, additionalDofLabels);
      IntPointValues additionalEquations = new IntPointValues((IntPointValues) elementNode.getNode().getNodeValues(Node.ADDITIONAL_EQUATIONS));
      newElementNode.getNode().setNodeValues(Node.ADDITIONAL_EQUATIONS,  additionalEquations);
    }
    //nodal degeneration
    if(((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion() == 2 && elementNode.getElementNodeValuesObject(Node.NODAL_DEGENERATION) != null){
      IPoint3d naturalCoordsC = elementNode.getPoint(); 
      double [] coords = naturalCoordsC.getCoords();
      PrescribedDegeneration degeneration = new PrescribedDegeneration();
      Representation representation = new Representation();
      INaturalCoords nc = new INaturalCoords();
      nc.setCsi1(coords[0]);
      nc.setCsi2(coords[1]);
      representation.setNaturalcoords(nc);
      representation.setCartesianCoords(new IPoint3d (elementNode.getPoint().getCoords()));
      representation.setAnalysisModel(currentElement.getAnalysisModel());
      representation.setCm(currentElement.getConstitutiveModel());
      degeneration.setRepresentation(representation);
      degeneration.setMaterial(currentElement.getDegenerations().get(0).getMaterial());
      degeneration.setLabel("ND-" + elementNode.getLabel() + "E" + currentElement.getLabel());
      degeneration.init(); //testar se cv vai ser preenchida//
      degeneration.getRepresentation().getConstitutiveVariables().put(Degeneration.NODAL_DEGENERATION, true);
      //verificar se está sendo atualizada tbm passo a passo;
      elementNode.getElementNodeValues().put(Node.NODAL_DEGENERATION, degeneration);; //como colocar as constitutive variables aqui?
    }
    return newElementNode;
  }


  /** This method informs about the existence of exceptions that unable the nodal duplication.
   * @param referenceNode reference node.
   * @return thereAreExeptions: true or false.
   */
  public boolean thereAreNodeExceptions(Node referenceNode) {
      boolean thereAreExceptions = false;
      if(referenceNode.getArrayNodeElementCloud(Node.ELEMENTS_CLOUD).size() == 1) {//avoid duplication in 
        //elements that have just one element in their ELEMENT_CLOUD
        thereAreExceptions = true;  
      }
      if(referenceNode.getNodeValues(Node.IS_CLONED).getBooleanPointValue(0)) {//avoid duplication in 
        //elements that have already been duplicated
        thereAreExceptions = true;  
      }
      return thereAreExceptions;
  }

  public ArrayList<Node> getExtraNodeList() {
    return extraNodeList;
  }
  
  public void setExtraNodeList(ArrayList<Node> nodeList) {
    this.extraNodeList = nodeList;
  }
    
  public ArrayList<Node> getOriginalDuplicatedNodeList() {
    return originalDuplicatedNodeList;
  }

  public void setOriginalDuplicatedNodeList(ArrayList<Node> originalDuplicatedNodeList) {
    this.originalDuplicatedNodeList = originalDuplicatedNodeList;
  }

  public ArrayList<Node> getRemovingNodeList() {
    return removingNodeList;
  }
  
  public void setRemovingNodeList(ArrayList<Node> removingNodeList) {
    this.removingNodeList = removingNodeList;
  }
  
  public ArrayList<Element> getWithDuplicateNodeElementList() {
    return withDuplicateNodeElementList;
  }

  public void setWithDuplicateNodeElementList(ArrayList<Element> withDuplicateNodeElementList) {
    this.withDuplicateNodeElementList = withDuplicateNodeElementList;
  }

  public ArrayList<Element> getRemovingElementList() {
    return removingElementList;
  }
  
  public void setRemovingElementList(ArrayList<Element> removingElementList) {
    this.removingElementList = removingElementList;
  }
  
  public boolean isRestrainedNode() {
    return restrainedNode;
    }
  
    public void setRestrainedNode(boolean restrainedNode) {
    this.restrainedNode = restrainedNode;
    } 
    
  }