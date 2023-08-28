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
import java.util.ListIterator;

import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.ContinuousDiscontinuousApproach;
import br.ufmg.dees.insane.model.femmodel.DiscreteCrack;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;

public class ErosionDataManager extends ModelDataManager implements Cloneable {
    
  /**
   * This integer indicates the position of a node inside the crack tip node list 
   */
  int nodeListPosition = 0;
 
  /**
   * List of extra nodes originated of the nodal duplication.
   */
  ArrayList<Node> extraNodeList = new ArrayList<Node>();
    
  /**
   * List of nodes that are not part of the model anymore.
   */
  ArrayList<Node> removingNodeList = new ArrayList<Node>();
  
  /**
   * List of elements that are not part of the model anymore.
   */
  ArrayList<Element> removingElementList = new ArrayList<Element>();
    
  double tolerance = 0.000000009;
  
  /**
   * The constructor of this class.
   */
  public ErosionDataManager() {

  }

  /** Constructor of this class
   * @param model 
   */
  public ErosionDataManager(Model model) {
    this.setModel(model);
  }

  /**
   * Initialize.
   */
  public void init() {

  }  
  
  /** This method is responsible to call the processes of nodal duplication and element erosion.
   */
  @Override
  public void compute() throws Exception {   
    //Verifying the erosion process
    this.checkingErosion();
    //call the method that excludes free nodes
    this.removingNodeList();
    //call the method that update the node list of the model
    this.newNodeList();
  }
  
  /** This method evaluates the conditions.
   * that trigger the process of erosion
   */
  public void checkingErosion() {
    //it analyzes if the element erosion is active or not in the current simulation
    //if (((ContinuousDiscontinuousApproach) this.getModel()).isElementsErosion()) {
      //call the method that removes elements with excessive strain from the model
      this.removingExcessiveStrainElements(); //implementar corretamente esse método (calcular o primeiro invariante de deformação atrelando 
      // a um parametro do material --> def crítica) --> ler no xml e setar ou no material ou aqui
      //call the method that removes free elements from the mesh
      this.removingFreeElements();
      ////call the method that removes elements with a high level of degradation
      this.removingOverLimitElements();
      //call the method that updates the element list
      this.newElementList();
      //call the method that removes free nodes 
      this.removingNodeList();
    }
  //}
  
  /** This method removes the elements with excessive strain from the element list.
   * 
   */
  public void removingExcessiveStrainElements() { 
    //analyzing all the elements that have already gone through the duplication process
    if(this.getModel().getMaterialsList().get(0).getMaterialValues(Material.CRITICAL_STRAIN) != null) {
    ListIterator<Element> elementListIterator = ((DiscreteCrack) this.getModel()).getWithDuplicateNodeElementList().listIterator();
    while(elementListIterator.hasNext()) {
      //setting remove as false
      boolean remove = false;
      //current element
      Element currentElement = elementListIterator.next();
      //Comparing a measure of strain with the critical strains
      //if(currentElement.elementEquivalentStrainAverage() >= this.getModel().getMaterialsList().get(0).getMaterialValues(Material.CRITICAL_STRAIN)) {
      if(currentElement.elementFirstInvariantAverage() >= this.getModel().getMaterialsList().get(0).getMaterialValues(Material.CRITICAL_STRAIN)) {
        //if the strain measure is bigger than the critical strain, remove is setting as true
        remove = true;
      }
      if(remove == true) {
        //if remove is true, the current element must be added to the list of elements that will be remove from the model
        this.getRemovingElementList().add(currentElement);
        //checking if the nodes of the removed element should also be removed
        chekingNodesConnectedToRemovedElement(currentElement);
      }
    }
    }
  }
  
  /** This method removes from the model loose elements or elements that are hanging by a node only
   * 
   */
  public void removingFreeElements() {
    //analyzing all the elements that have already gone through the duplication process
    if(((DiscreteCrack) this.getModel()).getWithDuplicateNodeElementList() !=null) {
    ListIterator<Element> elementListIterator = ((DiscreteCrack) this.getModel()).getWithDuplicateNodeElementList().listIterator();
    while(elementListIterator.hasNext()) {
      //setting remove as false
      boolean remove = false;
      //current element
      Element currentElement = elementListIterator.next();
      //auxiliary variable that counts how many nodes of an specific elements have only one element in their clouds
      int aux = 0;
      if(currentElement.getLabel().equals("2712")) {
        System.out.println("Get into here!");
      }
      ListIterator<ElementNode> nodeListIterator = currentElement.getIncidence().listIterator();
      while(nodeListIterator.hasNext()) {
        //current node
        ElementNode currentNode = nodeListIterator.next();
        //size of the element node cloud
        int size = currentNode.getNode().getArrayNodeElementCloud(Node.ELEMENTS_CLOUD).size();
        if(size == 1) {
          aux = aux + 1;
          //if the aux is equal to the incidence size we have a free element: remove = true
          //if the aux is equal to the incidence size minus one we have a hanging element: remove = true
          if(aux >= (currentElement.getIncidence().size() - 1)) {
            //setting remove = true
            remove = true;
          }
        }
      }
      if(remove == true) {
        //if remove is true, the current element must be added to the list of elements that will be removed from the model
        this.getRemovingElementList().add(currentElement);
        //checking if the nodes of the removed element should also be removed
        chekingNodesConnectedToRemovedElement(currentElement);
      }
    }
    }
  } 
    
  /**
  * This method removes from the element list the elements which PF average is bigger that a previously determined limit
  */
  public void removingOverLimitElements() {
    //Analyzing all the elements that have already gone through the duplication process
    if(((DiscreteCrack) this.getModel()).getWithDuplicateNodeElementList() !=null) {
    ListIterator<Element> elementListIterator = ((DiscreteCrack) this.getModel()).getWithDuplicateNodeElementList().listIterator();
    while(elementListIterator.hasNext()) {
      //current element
      Element currentElement = elementListIterator.next();
      //variable avarage setting initialy as zero
      double variableAverage = 0.0;
      if (((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion() == 1) {
        // if the crack criteria is phase-field, the variable average is giving by:
        variableAverage = currentElement.elementPfAverage();
      } else {
     // if the crack criteria is damage, the variable average is giving by:
        variableAverage = currentElement.elementDamageAverage();
      }
      if(variableAverage >= ((ContinuousDiscontinuousApproach) this.getModel()).getErosionLimit()) {
      //if the riable average is bigger than the crack limit, we will remove the element from the element list
        this.getRemovingElementList().add(currentElement);
      //checking if the nodes of the removed element should also be removed
        chekingNodesConnectedToRemovedElement(currentElement);
      }       
    }
    }
  }
  
  /** This method checks if the nodes related to a specific removed element 
   * should also be removed from the model
   * @param currentElement
   */
  public void chekingNodesConnectedToRemovedElement(Element currentElement) {
    //checking all the element nodes of the element incidence
    ListIterator<ElementNode> removingElementNodeIterator = currentElement.getIncidence().listIterator();
    while(removingElementNodeIterator.hasNext()) {
    //current node
    Node currentNode = removingElementNodeIterator.next().getNode();
    //element cloud of the current node
    ArrayList<Element> referenceElementCloud = currentNode.getArrayNodeElementCloud(Node.ELEMENTS_CLOUD);
    //If there is a node that only belongs to the removed element, we will also remove this node
    if(referenceElementCloud.size() == 1) {
      //Adding the current node to the list of elements that will be removed from the model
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
   * This method created a new element list, including the original list,
   * and subtracting the removing element
   */
  public void newElementList() {
    //calling the removing element list with all the elements that we must delete of the model
    ListIterator<Element> removingElementList = this.getRemovingElementList().listIterator();
    while (removingElementList.hasNext()) {
      //current element
      Element removingElement = removingElementList.next();
      System.out.println("Removed element:" +  removingElement.getLabel());
      //removing the current element from the model
      this.getModel().getElementsList().remove(removingElement);
      //removing the current from the duplicated node element list
      if(((DiscreteCrack) this.getModel()).getWithDuplicateNodeElementList().contains(removingElement)) {
    	  ((DiscreteCrack) this.getModel()).getWithDuplicateNodeElementList().remove(removingElement);
      }
    }
    //cleaning the removing element list
    this.setRemovingElementList(new ArrayList<Element>());
  }
  
  /** 
   * This method remove the nodes of the removingNodeList from the model
   */
  public void removingNodeList() {
    ListIterator<Node> removingNodeList = this.getRemovingNodeList().listIterator();
    //getting true each node of the removingNodeList
    while (removingNodeList.hasNext()) {
      Node currrentRemovingNode = removingNodeList.next();
      if(currrentRemovingNode.getLabel().equals("1466")) {
        System.out.println("Get into here!");
      }
      System.out.println("Removed node:" +  currrentRemovingNode.getLabel());
      //removing the current node from the model
      this.getModel().getNodesList().remove(currrentRemovingNode);
    }
    //cleaning the removingNodeList
    this.setRemovingNodeList(new ArrayList<Node>());
  }  
 
  
  /** This method informs the index of a node in the element incidence
   * @param element current element
   * @param node node which is necessary to know the position in the incidence
   * @return position position of the node in the incidence of the element
   */
  public int getIncidencePosition(Element element, Node node) {
    int position = 0;
    int i = 0;
    //evaluating the nodes in the incidence of an element
    ListIterator<ElementNode> elementNodes = element.getIncidence().listIterator();
    while (elementNodes.hasNext()) {
      //current node
      Node currentNode = elementNodes.next().getNode();
      //if the current node is equal to the reference node
      if(currentNode.getLabel().equals(node.getLabel())) {
        position = i;
        break;
      }
      //if the current node is different to the reference node
      i = i + 1;
    }
    //return the position of the reference node in the current element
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
             //if the element does not contain the reference node, it is part of the new node element cloud
             newNodeElementCloud.add(currentElm);
           }
       }
       //setting the element cloud inside the map
       newNode.setNodeValues(Node.ELEMENTS_CLOUD, newNodeElementCloud);
   }
  
  /**
   * This method is responsible to fill the map CONNECTED_NODES
   * which are the nodes connected with the reference node by an edge
   */
  public void connectedNodes(Node node) {
          // Loop in the node cloud element list
          node.setNodeValues(Node.CONNECTED_NODES, new ArrayList<Node>());
          ListIterator<Element> elementsList = node.getArrayNodeElementCloud(Node.ELEMENTS_CLOUD).listIterator();
          while (elementsList.hasNext()) {
          Element currentElement = elementsList.next();
          ArrayList<ElementNode> incidence = currentElement.getIncidence();
          ListIterator<ElementNode> incidenceIterator = incidence.listIterator();
          int i = 0;
          // Loop in the incidence of the current element
          while(incidenceIterator.hasNext()) {
            //nodes connected by an edge: current node and next node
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
       String test = ": connected nodes --> ";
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
    //if this node is not in the map CONNECTED_NODES
    if(node.getArrayConnectedNodesList(Node.CONNECTED_NODES).contains(nodeIntoNodeCloud) == false) {
      //add this node to the map CONNECTED_NODES
      node.getArrayConnectedNodesList(Node.CONNECTED_NODES).add(nodeIntoNodeCloud);
    }
  }
  
  /** 
   * This method created a new node list, including the original list
   * minus the removed nodes, and adding the new nomes
   */
  public void newNodeList() {
    //getting through the extraNodeList (which contains the new nodes)
    ListIterator<Node> newNodeList = this.getExtraNodeList().listIterator();
    while (newNodeList.hasNext()) {
      Node currrentNewNode = newNodeList.next();
      //adding the current new node into the model nodeList
      this.getModel().getNodesList().add(currrentNewNode);
    }
    //cleaning the extra nodeList
    this.setExtraNodeList(new ArrayList<Node>());
  }
  

   //********************************************gettings and settings*****************************************************************************************


  public ArrayList<Node> getExtraNodeList() {
    return extraNodeList;
  }
  
  public void setExtraNodeList(ArrayList<Node> nodeList) {
    this.extraNodeList = nodeList;
  }

  public ArrayList<Node> getRemovingNodeList() {
    return removingNodeList;
  }
  
  public void setRemovingNodeList(ArrayList<Node> removingNodeList) {
    this.removingNodeList = removingNodeList;
  }
  
  public ArrayList<Element> getRemovingElementList() {
    return removingElementList;
  }
  
  public void setRemovingElementList(ArrayList<Element> removingElementList) {
    this.removingElementList = removingElementList;
  }

    public double getTolerance() {
      return tolerance;
    }

    public void setTolerance(double tolerance) {
      this.tolerance = tolerance;
    }
    
    public int getNodeListPosition() {
      return nodeListPosition;
    }

    public void setNodeListPosition(int nodeListPosition) {
      this.nodeListPosition = nodeListPosition;
    }

    
  }