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

import br.ufmg.dees.insane.analysismodel.Line2DCohesive;
import br.ufmg.dees.insane.geometry.geometrictransformations.transformations.RotationInZ;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CohesiveCrackUnidimensionalConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PhaseFieldPrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import  br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.CohesiveMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.ContinuousDiscontinuousApproach;
import br.ufmg.dees.insane.model.femmodel.NonLocalFemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.UnidimensionalCohesiveElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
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
import br.ufmg.dees.insane.util.statistics.SpatialAverage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;



public class NodalDuplicationDataManager extends ModelDataManager implements Cloneable {
   
  private ArrayList<Node> nucleationNode = new ArrayList<Node>();
  private ArrayList<Node> previousNode = new ArrayList<Node>();
  private ArrayList<Node> currentNode = new ArrayList<Node>();
  private ArrayList<Node> nextNode = new ArrayList<Node>();
  
  
  /**
   * This integer indicates the position of a node inside the crack tip node list 
   */
  int nodeListPosition = 0;
  
  public Node nodeMaxDegradation;
  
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
   * List of the original element nodes that have been duplicated.
   */
  ArrayList<ElementNode> originalDuplicatedElementNodeList = new ArrayList<ElementNode>();
  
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
  
  /**
   * Cohesive element list
   */
  private ArrayList<UnidimensionalCohesiveElement> cohesiveElementList = new ArrayList<UnidimensionalCohesiveElement>();
  
  double tolerance = 0.000000009;
  
  private boolean singleCrackBegin = false;
  
  Node singleCrackTipNode;
  
  /**
   * The constructor of this class.
   */
  public NodalDuplicationDataManager() {

  }

  /** Constructor of this class
   * @param model 
   */
  public NodalDuplicationDataManager(Model model) {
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
    //list of all nodes of the model in the end of a step
    if(this.isSingleCrackBegin()) {
      this.isThereDuplication(this.getSingleCrackTipNode());
    } else {
      ListIterator<Node> nodeList = this.getModel().getNodesList().listIterator();
      while (nodeList.hasNext()) {
        //current node
        Node referenceNode = nodeList.next();
        //Verifying if the node is restrained or not
        this.checkingRestraints(referenceNode);
        if(this.isSingleCrackBegin()) {
          break;
        }
        if(this.isRestrainedNode() == false) {
          //Evaluating the duplication process  
          this.isThereDuplication(referenceNode);
        }
      }
    }
    //call the method that analyzes if some nodes that have already been duplicate will pass for another duplication (just for triangular meshes?)
    /*if (this.getModel().getElementsList().get(0) instanceof Triangular) {
      this.extraDuplicationTriangularMesh();
    }*/
  //call the method that analyzes if some nodes that have already been duplicate will pass for another duplication (because of excessive strain)
    if(this.getOriginalDuplicatedElementNodeList() != null) {
      this.secondDuplicationExcessiveStrain(this.getOriginalDuplicatedElementNodeList());
    }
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
    if (((ContinuousDiscontinuousApproach) this.getModel()).isElementsErosion()) {
      //call the method that removes elements with excessive strain from the model
      this.removingExcessiveStrainElements();
      //call the method that removes free elements from the mesh
      this.removingFreeElements();
      ////call the method that removes elements with a high level of degradation
      this.removingOverLimitElements();
      //call the method that updates the element list
      this.newElementList();
      //call the method that removes free nodes 
      this.removingNodeList();
    }
  }
  
  /** This method removes the elements with excessive strain from the element list.
   * 
   */
  public void removingExcessiveStrainElements() { 
    //analyzing all the elements that have already gone through the duplication process
    if(this.getWithDuplicateNodeElementList() !=null && this.getModel().getMaterialsList().get(0).getMaterialValues(Material.CRITICAL_STRAIN) != null) {
    ListIterator<Element> elementListIterator = this.getWithDuplicateNodeElementList().listIterator();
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
    if(this.getWithDuplicateNodeElementList() !=null) {
    ListIterator<Element> elementListIterator = this.getWithDuplicateNodeElementList().listIterator();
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
    if(this.getWithDuplicateNodeElementList() !=null) {
    ListIterator<Element> elementListIterator = this.getWithDuplicateNodeElementList().listIterator();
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
      if(this.getWithDuplicateNodeElementList().contains(removingElement)) {
        this.getWithDuplicateNodeElementList().remove(removingElement);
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
  
  /** This method evaluates if the reference node is restrained or not
   * @param referenceNode reference node
   */
  public void checkingRestraints(Node referenceNode) {
    // set restrained as false
    this.setRestrainedNode(false);
    //checking for nodal restriction (Restrained nodes must not be duplicated)
    ArrayList<Boolean> nodeRestrains = referenceNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue();
    for (int index = 0; index < nodeRestrains.size(); index++) {
        boolean restrain = nodeRestrains.get(index);
        if (restrain == true) {
          //if one of the degrees of freedom of the current node is true, this node is restrained (true)
          this.setRestrainedNode(true);
        }
    }
  }
  
  /** This method conducts the required tests to inform if a node will be duplicate or not
   * @param referenceNode current node 
   * @throws Exception
   */
  public void isThereDuplication(Node referenceNode) throws Exception { 
    // this boolean marks that the reference node was not duplicated yet
    boolean nodeDuplicated = false;
    //possible new node (if the duplication is needed)
    ElementNode newElementNode = new ElementNode();
    // if the limit crack is reached, it starts the nodal duplication
    if (this.isCracked(referenceNode) && !this.thereAreNodeExceptions(referenceNode)) {
      //setting the boolean that informs this node have been going through the duplication process
      this.settingIsCloned(referenceNode);
      if(((ContinuousDiscontinuousApproach) this.getModel()).isSingleCrack() == true & this.isSingleCrackBegin() == false){
        this.setSingleCrackBegin(true);
        //PAREI AQUI (CRIAR LISTA DE NÓS VIZINHOS E ELEMENTOS VIZINHOS; LEMBRAR DE ATUALIZAR NÓ DA PONTA DA TRINCA)
      }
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
         this.updateElementNodeDamage(referenceElementCloud);
         int i = this.getIncidencePosition(currentElm, referenceNode); //to use the transformation matrix
         ElementNode currentElmNode = currentElm.getIncidence().get(i); //to use the transformation matrix
         //boolean isElementOnTheRight = this.checkingBarycenterPosition(currentElm, referenceNode);
         boolean isElementOnTheRight = this.checkingBarycenterPosition(currentElm, referenceNode, currentElmNode);//to use the transformation matrix
         //if the element barycenter is on the right of reference node, its incidence will be update
         //the reference node will be replaced by the new node created by the duplication process
         if(isElementOnTheRight) { 
           //position of the reference node in the incidence of the current element
          //int i = this.getIncidencePosition(currentElm, referenceNode);
          //if its the first time this node is getting into the duplication process
           if (nodeDuplicated == false) { 
             //it informs that this node has already been duplicated
             nodeDuplicated = true;
             //the current element node (this object its similar to a node, but it is related to an element)
             //ElementNode currentNode = currentElm.getIncidence().get(i);
             //calling the method that returns a new node based on the currentNode
             newElementNode = this.duplicator(currentElmNode, currentElm);
             //comments to inform about the duplication process
             System.out.println("Reference node - Label: " + currentElmNode.getLabel());
             System.out.println("New node - Label: " +  newElementNode.getLabel());
             if(((ContinuousDiscontinuousApproach) this.getModel()).isSingleCrack() == true) {
               this.updatingCrackTip(referenceNode);
             }             
             //calling the method that evaluates if cohesiveElements will be inserted or not;
             this.elementsCohesive(currentElmNode, newElementNode);
             //calling the method that updates some node lists 
             this.nodeUpdate(currentElm, referenceNode, newElementNode);         
             if(!this.getOriginalDuplicatedElementNodeList().contains(currentElmNode)) {
               this.getOriginalDuplicatedElementNodeList().add(currentElmNode);
             }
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
  
  /** This methods is responsible return a boolean that informs if there is duplication (true) or not (false
   * @param referenceNode evaluated node
   * @return true or false
   */
  public boolean isCracked(Node referenceNode) { 
    ElementNode referenceElementNode = this.getModel().getElementNode(referenceNode);
    //setting is cracked initially as false
    boolean isCracked = false;
    //getting the crack limit
    double limit = ((ContinuousDiscontinuousApproach) this.getModel()).getCrackLimit();
    //if the crack criteria is phase-field(1)
    if(((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion() == 1) {
      if(referenceNode.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE) != null) {
        double phaseField = (Double) referenceNode.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0); 
      //if the current PF is bigger than the crack limit, the crack variable is true
        if(phaseField >= limit) {
          isCracked = true;
        }
      } else {
        System.out.println("Phase-field is not an availabe crack criterion!");
      }
    //if the crack criteria is damage(2)
    } else if (((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion() == 2) {
      //only evaluates nodes with nodal degeneration
      if(referenceElementNode.getElementNodeValuesObject(Node.NODAL_DEGENERATION) != null) {
        //nodal degeneration
        PrescribedDegeneration degeneration = (PrescribedDegeneration) referenceElementNode.getElementNodeValuesObject(Node.NODAL_DEGENERATION);
        //updating the nodal degeneration
        degeneration.update();
        //damage variable
        double damage = (Double) degeneration.getRepresentation().getConstitutiveVariables(UnifiedConstitutiveModelFilter.DAMAGE_CRACK);  
        //preciso preencher em cada modelo constitutivo? com o que preencher quando houver mais de uma variavel de dano? sempre o dano por tracao?
        //if the current damage is bigger than the crack limit, the crack variable is true
        if(damage >= limit) {
          isCracked = true;
        }
      } else {
        System.out.println("Damage is not an availabe crack criterion!");
      }
    }
    //boolean (true or false) that informs if the nodal duplication will happen or not
    return isCracked;
  }
  
  /** This methods is responsible return a boolean that informs if there is duplication (true) or not (false
   * @param referenceNode evaluated node
   * @return true or false
   */
  public boolean isCracked2(Node referenceNode) {
    //setting is cracked initially as false
    boolean isCracked = false;
    //getting the crack limit
    double limit = ((ContinuousDiscontinuousApproach) this.getModel()).getCrackLimit();
    //if the crack criteria is phase-field(1)
    if(((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion() == 1) {
      if(referenceNode.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE) != null) {
        double phaseField = (Double) referenceNode.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);         
        if(phaseField >= limit) {
          //if the current PF is bigger than the crack limit, the crack variable is true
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
        //calculating damage average
        while (referenceElementListIterator.hasNext()) {
            // elements that contain the reference node
          Element currentElm = referenceElementListIterator.next();
          //element damage average
            double damage = currentElm.elementDamageAverage();
            //nodal damage sum
            totalDamage = totalDamage + damage;
          }
        //nodal damage average (based on the damage of the elements in the element cloud of the current node
        totalDamage = totalDamage / elementListSize;
        //if the current damage is bigger than the crack limit, the crack variable is true
      if(totalDamage >= limit) {
        isCracked = true;
      } 
    }
    //boolean (true or false) that informs if the nodal duplication will happen or not
    return isCracked;
  }
  
  /** This method informs about the existence of exceptions that unable the nodal duplication.
   * @param referenceNode reference node.
   * @return thereAreExeptions: true or false.
   */
  public boolean thereAreNodeExceptions(Node referenceNode) {
      boolean thereAreExceptions = false;
      if(referenceNode.getArrayNodeElementCloud(Node.ELEMENTS_CLOUD).size() == 1) {
        //avoid duplication in elements that have just one element in their ELEMENT_CLOUD
        thereAreExceptions = true;  
      }
      if(referenceNode.getNodeValues(Node.IS_CLONED).getBooleanPointValue(0)) {
        //avoid duplication in elements that have already been duplicated
        thereAreExceptions = true;  
      }
     //boolean (true or false) that informs if there are exceptions to promote the nodal duplication or not
      return thereAreExceptions;
  }
  
  /** This method updates the damage variable of an specific element node
   * @param elementCloud the elements that have this node in their incidence
   * @throws Exception
   */
  public void updateElementNodeDamagetest(ArrayList<Element> elementCloud) throws Exception {//revisar esse método para ver se o nó tem sempre o mesmo valor de dano (ou é melhor fazer a média de dano no elemento?)
    if (((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion() == 2) {
     // atualiza as deformacoes, contudo, estas nao sao necessariamente as variaveis nao locais.
     //super.updateLocalVariables();
    //percorrendo agora as degenerações nodais.
     ListIterator<Element> elementCloudIterator = elementCloud.listIterator();
     while (elementCloudIterator.hasNext()) {
     Element element = elementCloudIterator.next();
       if(!(element instanceof UnidimensionalCohesiveElement)) {
           Iterator<ElementNode> incidence = element.getIncidence().iterator();
           while (incidence.hasNext()) {
             ElementNode elmNode = incidence.next();
             Node node = elmNode.getNode();             
             ArrayList<Element> elementList = node.getArrayNodeElementCloud(Node.ELEMENTS_CLOUD);
             double average = 0.0;
             int count = 0;
             for(int i = 0; i <elementList.size(); i++) {
               Element elm = elementList.get(i);
               ElementNode nodeAux = elm.getNode(node.getLabel());
               Degeneration dgn = (PrescribedDegeneration)nodeAux.getElementNodeValues().get(Node.NODAL_DEGENERATION);
               double damageCrack = (Double) dgn.getRepresentation().getConstitutiveVariables().get(UnifiedConstitutiveModelFilter.DAMAGE_CRACK);
               average = average + damageCrack;
               count = count + 1;
             }
             average = average / ((double) (count));
             node.setNodeValues(Node.DAMAGE_AVERAGE, average);
          }
       } 
    }
   }
  }
  
  /** This method updates the damage variable of an specific element node
   * @param elementCloud the elements that have this node in their incidence
   * @throws Exception
   */
  public void updateElementNodeDamage(ArrayList<Element> elementCloud) throws Exception {//revisar esse método para ver se o nó tem sempre o mesmo valor de dano (ou é melhor fazer a média de dano no elemento?)
    if (((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion() == 2) {
     // atualiza as deformacoes, contudo, estas nao sao necessariamente as variaveis nao locais.
     //super.updateLocalVariables();
    //percorrendo agora as degenerações nodais.
     ListIterator<Element> elementCloudIterator = elementCloud.listIterator();
     
     while (elementCloudIterator.hasNext()) {
     Element element = elementCloudIterator.next();
       if(!(element instanceof UnidimensionalCohesiveElement)) {
           Iterator<ElementNode> incidence = element.getIncidence().iterator();
           while (incidence.hasNext()) {
             ElementNode elmNode = incidence.next();
             Node node = elmNode.getNode();
             Degeneration dgn = (PrescribedDegeneration)elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION);
             double damageCrack = (Double) dgn.getRepresentation().getConstitutiveVariables().get(UnifiedConstitutiveModelFilter.DAMAGE_CRACK);
             node.getNodeValues(Node.NODAL_DAMAGE_CRACK).addPointValue(damageCrack);
             double damageAverage = this.damageAverage((DoublePointValues) elmNode.getNode().getNodeValues(Node.NODAL_DAMAGE_CRACK));
             node.setNodeValues(Node.DAMAGE_AVERAGE, damageAverage);
          }
       } 
     }
    }
   }
      
      /** This method calculates the damage average of a node
       * @param damageList list with the values of damage in the node neighborhood
       * @return damageAverage
       */
      public double damageAverage(DoublePointValues damageList) {//pensar em talvez pegar o maior
        int size = damageList.getSize();
        double damageAverage = 0.0;
        for(int i=0; i<size; i++) {
          damageAverage = damageAverage + damageList.getDoublePointValue(i);
        }
        damageAverage = damageAverage / size;   
        return damageAverage;
      }
  
  /** This method is responsible to set in the variable is cloned if this node has already been cloned 
   * @param referenceNode
   */
  public void settingIsCloned(Node referenceNode) {
    BooleanPointValues isCloned = new BooleanPointValues();
    //setting the value true
    isCloned.addPointValue(true);
    //setting the variable into the current node
    referenceNode.setNodeValues(Node.IS_CLONED, isCloned);
  }
  
  /** This method informs if the barycenter of the element is on the right (true) or on the left (false) of the reference Node
   * @param currentElm current element
   * @param referenceNode reference node
   * @return true (right); false (left)
   * @throws CloneNotSupportedException
   */
  public boolean checkingBarycenterPosition(Element currentElm, Node referenceNode, ElementNode elmNode) throws CloneNotSupportedException {
    //setting isElementOnTheRight initially as false
    boolean isElementOnTheRight = false;
    //getting the barycenter IPoint 3d
    IPoint3d barycenter = (IPoint3d) currentElm.getElementValues(Element.BARYCENTER);
    //getting the reference node IPoint 3d
    IPoint3d referencePoint = (IPoint3d) referenceNode.getPoint();
    //getting the reference point in the local system
    IPoint3d localReferencePoint = this.localPoint(currentElm, referenceNode, referencePoint, elmNode);
   //calculating the barycenter in the local system
    IPoint3d localBarycenter = this.localPoint(currentElm, referenceNode, barycenter, elmNode);
    //if the coordinate X of the local barycenter is on the right of the local reference point
    if(localBarycenter.getX() > localReferencePoint.getX()) { 
    //if(localBarycenter.getX() > 0.0) { 
      isElementOnTheRight = true;
    }
    //return true if the element is on the right and false if the element is on the left
    return isElementOnTheRight;
  }
  
  /**This methods rotates a global point to the local system
   * @param referenceNode
   * @param globalPoint
   * @return local point
   */
  public IPoint3d localPoint(Element currentElm, Node referenceNode, IPoint3d globalPoint, ElementNode elmNode) {
    //calling the rotation matrix
    IPoint3d localPoint = new IPoint3d();
    if(((ContinuousDiscontinuousApproach) this.getModel()).getPropagationCriterion() == 0) {
    localPoint.setX(globalPoint.getX());
    localPoint.setY(globalPoint.getY());
    localPoint.setZ(globalPoint.getZ());
    }
    else {
      IMatrix rotationMatrix = this.rotationMatrix(currentElm, elmNode);
      //converting the global point into a global vector
      IVector globalVector = globalPoint.toVector();
      //rotating the global vector to the local system
      IVector localIVector = rotationMatrix.mul(globalVector);
      //converting the local vector into a local point
      localPoint.setX(localIVector.getElement(0));
      localPoint.setY(localIVector.getElement(1));
      localPoint.setZ(localIVector.getElement(2));
    }    
    return localPoint;
  }
  
  public IPoint3d localPointTEST(Element currentElm, Node referenceNode, IPoint3d globalPoint, ElementNode elmNode) {
    //calling the rotation matrix
    IPoint3d localPoint = new IPoint3d();
    if(((ContinuousDiscontinuousApproach) this.getModel()).getPropagationCriterion() == 0) {
    localPoint.setX(globalPoint.getX());
    localPoint.setY(globalPoint.getY());
    localPoint.setZ(globalPoint.getZ());
    }
    else {
      IMatrix rotationMatrix = this.rotationMatrix(currentElm, elmNode);
      //converting the global point into a global vector
      IPoint3d referencePoint = (IPoint3d) referenceNode.getPoint();
      globalPoint.setX(globalPoint.getX() - referencePoint.getX());
      globalPoint.setY(globalPoint.getY() - referencePoint.getY());
      globalPoint.setZ(globalPoint.getZ() - referencePoint.getZ());
      IVector globalVector = globalPoint.toVector();
      //rotating the global vector to the local system
      IVector localIVector = rotationMatrix.mul(globalVector);
      //converting the local vector into a local point
      localPoint.setX(localIVector.getElement(0));
      localPoint.setY(localIVector.getElement(1));
      localPoint.setZ(localIVector.getElement(2));
    }    
    return localPoint;
  }
  
  /** This method calculates the rotation matrix related to the angle of the local system
   * it is based on the maximum value in the region of the crack tip of the variable that measure degradation 
   * @param referenceNode current node
   * @return rotation matrix
   */
  public IMatrix rotationMatrixMaxDegradationValue(ElementNode referenceElmNode) {
    // new matriz 3x3
    IMatrix matrixRotZ = new IMatrix(3,3);
    Node nodeMax = new Node();
    //node cloud that contains only the nodes connected to the reference node by an edge
    ArrayList<Node> nodeCloud = referenceElmNode.getNode().getArrayConnectedNodesList(Node.CONNECTED_NODES);
    ArrayList<Node> crackTipCloud = nodeCloud;
    if(this.getPreviousNode().size()>=1){
      crackTipCloud = this.getCrackTipCloud(referenceElmNode.getNode(), nodeCloud);
    }
    //node of the cloud with the maximum value of degradation 
    nodeMax = this.getNodeMaxDegradation(crackTipCloud, referenceElmNode);
    this.setSingleCrackTipNode(nodeMax);
    this.setNodeMaxDegradation(nodeMax);
    //calculating sen and cos
    double deltaY = nodeMax.getY() - referenceElmNode.getY();
    double deltaX = nodeMax.getX() - referenceElmNode.getX();
    double h = Math.sqrt(deltaX*deltaX + deltaY*deltaY);
    double sen = deltaY / h;
    double cos = deltaX / h;
    /*double sen = - cosTotal;
    double cos = senTotal;*/
    if(Math.abs(sen) < tolerance) {
      sen = 0;
      cos = 1;
    } 
    //setting the matrix values
    matrixRotZ.setElement(0, 0, cos);
    matrixRotZ.setElement(0, 1, sen);
    matrixRotZ.setElement(1, 0, -sen);
    matrixRotZ.setElement(1, 1, cos);
    matrixRotZ.setElement(2, 2, 1.0);

    return matrixRotZ;
  }
  
  public ArrayList<Node> getCrackTipCloud(Node referenceNode, ArrayList<Node> nodeCloud){
    ArrayList<Node> crackTipCloud = new ArrayList<Node>( );
    ListIterator<Node> nodeCloudIterator = nodeCloud.listIterator();
    while(nodeCloudIterator.hasNext()) {
    //current node
      Node currentNode = nodeCloudIterator.next();
    //calculating sen and cos
      double deltaY = currentNode.getY() - referenceNode.getY();
      double deltaX = currentNode.getX() - referenceNode.getX();    
      double previousDeltaY = referenceNode.getY() - this.getPreviousNode().get(this.getNodeListPosition()).getY();
      double previousDeltaX = referenceNode.getX() - this.getPreviousNode().get(this.getNodeListPosition()).getX();
      /*double h = Math.sqrt(deltaX*deltaX + deltaY*deltaY);
      double cosTotal = deltaX / h;
      if (cosTotal > 0.0) {
        crackTipCloud.add(currentNode);
      }*/
      double angle = this.getAngle(deltaY, deltaX);
      double previousAngle = this.getAngle(previousDeltaY, previousDeltaX);
      double deltaAngle = Math.abs(Math.abs(angle) - Math.abs(previousAngle));
      if (previousDeltaX == 0.0) {
        double h = Math.sqrt(deltaX*deltaX + deltaY*deltaY);
        double senTotal = deltaY / h;
        if (senTotal > 0.0) {
          crackTipCloud.add(currentNode);
        }
      } 
      if(previousAngle <= 90.0 && (angle <= (previousAngle + 90.0) 
          || ((270.0 + previousAngle) <= angle && angle <= 360.0 ))) {
        //previous at the first quarter
        crackTipCloud.add(currentNode);
      } else if(previousAngle > 90.0 && previousAngle <= 270.0 && deltaAngle <= 90.0) {
        ////previous at the second and the third quarter
        crackTipCloud.add(currentNode);
      } else if(previousAngle > 270.0 && (angle <= (previousAngle - 270.0) 
          || ((previousAngle - 90.0) <= angle && angle <= 360.0 ))) {
        //previous at the first quarter
        crackTipCloud.add(currentNode);
      }
      
      /*else if (deltaAngle <= 90.0) {
        crackTipCloud.add(currentNode);
      }
      else if (deltaAngle > 180.0) {
        double complementary = 360.0 - deltaAngle;
        if (complementary <= 90.0)
        crackTipCloud.add(currentNode);
      }*/
    }
    return crackTipCloud;
  }
 
  /**Informes the angle between 0 and 360 degrees according to deltaX and delta Y
   * @param deltaY
   * @param deltaX
   * @return
   */
  public double getAngle(double deltaY, double deltaX) { // conferir aqui
    double angle = 0.0;
    if (deltaX >= 0 && deltaY >= 0) { //first quarter
      angle = Math.atan(deltaY / deltaX);
    } else if (deltaX <= 0 && deltaY >= 0) { //second quarter
      angle = Math.atan(deltaY / deltaX) + Math.PI;
    } else if (deltaX <= 0 && deltaY <= 0) { // third quarter
      angle = Math.atan(deltaY / deltaX) + Math.PI;
    } else if (deltaX >= 0 && deltaY <= 0) { // forth quarter
      angle = Math.atan(deltaY / deltaX) + 2.0 * Math.PI;
    }
    angle = angle * 180.0 / Math.PI;
    return angle;
  }
  
  /** This method returns the node of the node cloud with the maximum value of degradation
   * @param nodeCloud list of nodes
   * @return nodeMaxDegradation
   */
  public Node getNodeMaxDegradation(ArrayList<Node> nodeCloud, ElementNode referenceElmNode) {//verificar se fica melhor comparando o angulo que as diferenças de sen e cos
    //evaluating all the nodes of the cloud
     ListIterator<Node> nodeCloudIterator = nodeCloud.listIterator();
    Node nodeMaxDegradation = nodeCloud.get(0);
    double maxDegradation = 0.0;
    while(nodeCloudIterator.hasNext()) {
    //current node
    Node currentNode = nodeCloudIterator.next();
    double currentDegradation = 0.0;
    if(currentNode.getNodeValues(Node.OLD_CRACK_TIP).getBooleanPointValue(0) == false) {
      
      //calculating the current degradation based on the crack criteria
      if ((((ContinuousDiscontinuousApproach) this.getModel()).getPropagationCriterion() == 4)) {
        if ((((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion() == 1)) {
          currentDegradation = (Double) currentNode.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);
        } else if ((((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion() == 2)) {
          currentDegradation = (Double) currentNode.getNodeValuesObject(Node.DAMAGE_AVERAGE);
      }
   //comparing the current degradation with the maximum degradation
      if (currentDegradation > maxDegradation) {
        maxDegradation = currentDegradation;
        nodeMaxDegradation = currentNode;
      }
      
      //calculation based on transformation matrix direction - PENSAR MELHOR
    } else if (((ContinuousDiscontinuousApproach) this.getModel()).getPropagationCriterion() == 1) {
        IMatrix rotationMatrix = this.rotationMatrixTransformation(referenceElmNode);
        double cosInitial = rotationMatrix.getElement(0, 0);
        double senInitial = rotationMatrix.getElement(0, 1);
        //this is the cos and sen related to the crack opening direction
        //since we want to find the cos and sen related to the crack tip, we have to do a transformation:
        double senRef = cosInitial;
        double cosRef = -senInitial;
        double angleRef = this.getAngle(senRef, cosRef);
        System.out.println("Sin: " + senRef + "; Cos: " + cosRef +  "; Angle: " + angleRef);

        double dif_sen = 1.0;
        double dif_cos = 1.0;
        double dif_angle = 360.0; 
        
        ArrayList<Node> conectedNodes =  referenceElmNode.getNode().getArrayConnectedNodesList(Node.CONNECTED_NODES);
        // Percorre os nós do elemento
        for (int j = 0; j < conectedNodes.size(); j++) {
          Node n = conectedNodes.get(j);
          String label = n.getLabel();
          
          if(!label.equals(referenceElmNode.getLabel())) {

                double deltaX = n.getX() - referenceElmNode.getX();
                double deltaY = n.getY() - referenceElmNode.getY();
                double h = Math.sqrt(Math.pow(deltaX, 2) + Math.pow(deltaY, 2));
                double sen = deltaY / h;
                double cos = deltaX / h;
                double angle = this.getAngle(deltaY, deltaX);
                System.out.println("Node " + n.getLabel() + " Sin: " + sen + "; Cos: " + cos + "; Angle:" + angle);

                if (Math.abs(cos - cosRef) < Math.abs(dif_cos)) {
                  if (Math.abs(sen - senRef) < Math.abs(dif_sen)) {
                    if (Math.abs(angle - angleRef) < Math.abs(dif_angle)) {
                      nodeMaxDegradation = n;
                      dif_sen = sen - senRef;
                      dif_cos = cos - cosRef;
                      dif_angle = angle - angleRef;
                      System.out.println("dif_sen: " + dif_sen + " dif_cos: " + dif_cos + " dif_angle: " + dif_angle);
                    }
                  }
                }

            }
            }
              }
            }

        }
    //returning the node with the maximum degradation
    return nodeMaxDegradation;
      }
    
  /** Alternative method to obtain the rotation matrix of an element degeneration
   * @param currentElement
   * @return rotationMatrix 
   * 0 - the propagation direction is not controlled (rotation matrix = identity)
   * 1 - the propagation direction is based on the transformation matrix
   * 2 - the propagation direction is based on the strain eigenvectors
   * 3 - the propagation direction is based on the strain eigenvalues
   * 4 - the propagation direction is based on the node in the neighborhood with maximum degradation
   * 5 - the propagation direction is defined based on the nonlocal degradation accumulation
   */
   public IMatrix rotationMatrix(Element currentElement, ElementNode elmNode) {
     IMatrix rotationMatrix = new IMatrix(4, 4);
     //rotation matrix = identity
     if (((ContinuousDiscontinuousApproach) this.getModel()).getPropagationCriterion() == 0) {
       rotationMatrix.setIdentity();
     }
     //rotation matrix based on the transformation matrix
     if (((ContinuousDiscontinuousApproach) this.getModel()).getPropagationCriterion() == 1) {
       rotationMatrix = this.rotationMatrixMaxDegradationValue(elmNode); 
     }
     //rotation matrix based on the strain eigenvectors
     if (((ContinuousDiscontinuousApproach) this.getModel()).getPropagationCriterion() == 2) {
       rotationMatrix = this.rotationMatrixStrainEigenVectors(currentElement);
     }
   //rotation matrix based on the strain eigenvalues
     if (((ContinuousDiscontinuousApproach) this.getModel()).getPropagationCriterion() == 3) {
       rotationMatrix = this.rotationMatrixStrainEigenValues(currentElement); 
     }
     //rotation matrix in the direction of the maximum value of degradation
     if (((ContinuousDiscontinuousApproach) this.getModel()).getPropagationCriterion() == 4) {
       rotationMatrix = this.rotationMatrixMaxDegradationValue(elmNode);
     }    
   //rotation matrix in the direction of the maximum value of NONLOCAL degradation
     if (((ContinuousDiscontinuousApproach) this.getModel()).getPropagationCriterion() == 5) {
       rotationMatrix = this.rotationMatrixNonlocalDegradationValue(elmNode);
     } 
       return rotationMatrix;
   }
   
   public IMatrix rotationMatrixNonlocalDegradationValue(ElementNode referenceElmNode) {
     IMatrix matrixRotZ = new IMatrix(3,3);
     Node closestNode = this.getClosestNode(referenceElmNode);
   //calculating sen and cos
     double deltaY = closestNode.getY() - referenceElmNode.getY();
     double deltaX = closestNode.getX() - referenceElmNode.getX();
     //adicionar uma nova linha para aarmazer o nextCrackTip
     double h = Math.sqrt(deltaX*deltaX + deltaY*deltaY);
     double sen = deltaY / h;
     double cos = deltaX / h;
    // double sen = - cosTotal; // isso só é para matriz de transformaçãoo // trinca se propaga a  +90 de do sist transf
    // double cos = senTotal; // remover tambem no maxDegradation
     if(Math.abs(sen) < tolerance) {
       sen = 0;
       cos = 1;
     } 
     //setting the matrix values
     matrixRotZ.setElement(0, 0, cos);
     matrixRotZ.setElement(0, 1, sen);
     matrixRotZ.setElement(1, 0, -sen);
     matrixRotZ.setElement(1, 1, cos);
     matrixRotZ.setElement(2, 2, 1.0);
     
     return matrixRotZ;
   }
   
   public Node getClosestNode(ElementNode referenceElmNode) {
     Node closestNode = new Node();
     double minAngle = 360.0; //it was 90
     IVector nonLocalDirectionVector = this.getNonLocalDirectionVector(referenceElmNode);
     this.connectedNodes(referenceElmNode.getNode());
     ArrayList<Node> nodeCloud = referenceElmNode.getNode().getArrayConnectedNodesList(Node.CONNECTED_NODES);
     ArrayList<Node> crackTipCloud = nodeCloud;
     if(this.getPreviousNode().size()>=1){
       crackTipCloud = this.getCrackTipCloud(referenceElmNode.getNode(), nodeCloud);
     }
     ListIterator<Node> crackTipCloudList = crackTipCloud.listIterator();
     while(crackTipCloudList.hasNext()){
       Node currentCrackTipNode = crackTipCloudList.next();
       IVector currentVector = new IVector(3);
       currentVector.setElement(0, currentCrackTipNode.getX() - referenceElmNode.getNode().getX());
       currentVector.setElement(1, currentCrackTipNode.getY() - referenceElmNode.getNode().getY());
       currentVector.setElement(2, currentCrackTipNode.getZ() - referenceElmNode.getNode().getZ());
       double currentAngle = nonLocalDirectionVector.angleBetween2Vectors(currentVector); //esse método está certo? verificar!!
       if (Math.abs(currentAngle) < minAngle) { 
         minAngle = currentAngle;
         closestNode = currentCrackTipNode;
       }
     }
     return closestNode;
   }
   
   
   public IVector getNonLocalDirectionVector(ElementNode referenceElmNode) {
     ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
     ArrayList<Object> values = new ArrayList<Object>();
     ArrayList<Object> weights = new ArrayList<Object>();
     IPoint3d pointNode = referenceElmNode.getNode().getPoint();
     ArrayList<Degeneration> nonLocalNodeDomainDg = referenceElmNode.getNode().getArrayNodeDomainDg(Node.NODAL_DOMAIN);
     ListIterator<Degeneration> nonLocalNodeDomainDgList = nonLocalNodeDomainDg.listIterator();
     int i = 0;
     while(nonLocalNodeDomainDgList.hasNext()) {
       Degeneration currentDg = nonLocalNodeDomainDgList.next();
       IPoint3d pointDg = currentDg.getRepresentation().getCartesianCoords();
       points.add(i, pointDg);
       double w = (Double) currentDg.getRepresentation().getConstitutiveVariables(Degeneration.W);
       double j = (Double) currentDg.getRepresentation().getConstitutiveVariables(Degeneration.J);
       weights.add(i, w * j);
       double localValues = 0.0;
       if(((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion() == 1) {
         localValues = (Double) currentDg.getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.PHI); 
       } else if(((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion() == 2) {
         localValues = (Double) currentDg.getRepresentation().getConstitutiveVariables(UnifiedConstitutiveModelFilter.DAMAGE_CRACK); 
       }
       IVector dVector = new IVector(3);
       double d1 = pointDg.getX() - pointNode.getX();
       double d2 = pointDg.getY() - pointNode.getY();
       double d3 = pointDg.getZ() - pointNode.getZ();
       dVector.setElement(0, d1);
       dVector.setElement(1, d2);
       dVector.setElement(2, d3); // di
       //dVector.normalize(); // di/norm di
       double aux = dVector.norm();
       aux = 1.0 / aux;
       dVector.scale( aux); // di/norm di
       dVector.scale(localValues); // damage (or PF) * (di/norm di) 
       values.add(i, dVector); 
     i = i + 1;
     }
     SpatialAverage nlocal = new SpatialAverage();
     nlocal.setPoints(points);
     nlocal.setValues(values);
     nlocal.setWeight(weights);
     nlocal.setOrigin(pointNode);//é isso mesmo???
     nlocal.setDistributionFunction(((NonLocalFemModel) this.getModel()).getDistributionFunction());
     IVector nonLocalDirectionVector = nlocal.getSpatialAverageVector();
     referenceElmNode.getNode().setNodeValues(Node.NODAL_NONLOCAL_DIRECTION, nonLocalDirectionVector);
     return nonLocalDirectionVector;
   }
 
   /** This method is responsible to obtain the rotation angle of an element degeneration
  * @param currentElement
  * @return angle 
  */
 public IMatrix rotationMatrixTransformationOld(Element currentElement) { 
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
 
   /** This method is responsible to obtain the rotation angle of an element degeneration
    * @param currentElement
    * @return angle 
    */
   public IMatrix rotationMatrixTransformation(ElementNode elmNode) { 
   IMatrix rotationMatrix = new IMatrix (3,3);
   PrescribedDegeneration dg = (PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION);
   IVector directionCosinos = (IVector) dg.getRepresentation().getConstitutiveVariables().get("DIRECTION_COSINES");
   
   double cos = directionCosinos.getElement(0);
   double sen = directionCosinos.getElement(1);
   
     if (Math.abs(sen) < 0.0000000000001) {
       sen = 0.0; 
       cos = 1.0;
     }
     System.out.println("\nSeno: " + sen + " Coseno: " + cos);
     rotationMatrix.setElement(0, 0, cos);
     rotationMatrix.setElement(0, 1, sen);
     rotationMatrix.setElement(1, 0, -sen);
     rotationMatrix.setElement(1, 1, cos);
     rotationMatrix.setElement(2, 2, 1.0);
  return rotationMatrix;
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
  
  /** This method sets the global indexes and updates the extraNodeList
   * and the originalDuplicatedNodeList
   * @param currentElm
   * @param referenceNode
   * @param newElementNode
   */
  public void nodeUpdate(Element currentElm, Node referenceNode, ElementNode newElementNode) {
    //setting global indexes
    currentElm.setElementGlobalIndexes();
    //filling lists
    this.getExtraNodeList().add(newElementNode.getNode());
    if(!this.getOriginalDuplicatedNodeList().contains(referenceNode)) {
      this.getOriginalDuplicatedNodeList().add(referenceNode);
    }    
  }
  
  /**This method call others responsible to update the model after the nodal duplication process
   * @param referenceElementCloud
   * @param referenceElementCloudUpdated
   * @param newElementNode
   * @param referenceNode
   */
  public void elementListUpdate(ArrayList<Element> referenceElementCloud, ArrayList<Element> referenceElementCloudUpdated, ElementNode newElementNode, Node referenceNode) {
    if(newElementNode.getNode() != null) { //only get into here if there is a new node
      //calling the method responsible to feel the map ELEMENT_CLOUD of the new node
      this.newNodeElementList(referenceElementCloud, referenceElementCloudUpdated, newElementNode.getNode());
      //calling the method responsible to fill the map CONNECTED_NODES
      this.connectedNodes(newElementNode.getNode());
      ArrayList<Node> newNodeCloud = newElementNode.getNode().getArrayConnectedNodesList(Node.CONNECTED_NODES);
      //removing the nodes that only has one other connected node
      if(newNodeCloud.size() == 0) {
        this.getRemovingNodeList().add(newElementNode);
      }
    }             
    //updating the element cloud of the reference node
    referenceNode.setNodeValues(Node.ELEMENTS_CLOUD, referenceElementCloudUpdated);  
   //updating the map CONNECTED_NODES of the reference node
    this.connectedNodes(referenceNode);  
    ArrayList<Node> referenceNodeCloud = referenceNode.getArrayConnectedNodesList(Node.CONNECTED_NODES);
    //removing the nodes that only has one other connected node
    if(referenceNodeCloud.size() == 0) {
      this.getRemovingNodeList().add(referenceNode);
    }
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
  
  /** This method evaluates if an extra duplication is necessary on not 
   * just the nodes in the extra node list are analyzed (list with the new nodes)
   * and in the  original duplicated node (list that contains nodes that have already been duplicate) 
   * @throws Exception
   */
  public void extraDuplicationTriangularMesh() throws Exception {
    //auxiliary list that will store the nodes that requires extra duplication
    ArrayList<Node> auxiliaryNodeList = new ArrayList<Node>();
    //if the list of new nodes is not empty
    if(this.getExtraNodeList() !=null) {
      //checking all the new nodes
      ListIterator<Node> extraNodesIterator = this.getExtraNodeList().listIterator();
      while(extraNodesIterator.hasNext()) {
        //current new node
        Node currentExtraNode = extraNodesIterator.next();
        //if the new node has only two elements in its cloud
        if (currentExtraNode.getArrayNodeElementCloud(Node.ELEMENTS_CLOUD).size() == 2) {
          //adding the current new node to the auxiliary list
          auxiliaryNodeList.add(currentExtraNode);
        }
      }
  }
    //if the list of original duplicate nodes is not empty
    if(this.getOriginalDuplicatedNodeList() !=null) {
    //checking all the original duplicate nodes
      ListIterator<Node> originalDuplicatedNodesIterator = this.getOriginalDuplicatedNodeList().listIterator();
      while(originalDuplicatedNodesIterator.hasNext()) {
      //current original duplicate node
        Node currentDuplicatedNode = originalDuplicatedNodesIterator.next();
      //if the original duplicate node has only two elements in its cloud
        if (currentDuplicatedNode.getArrayNodeElementCloud(Node.ELEMENTS_CLOUD).size() == 2) {
        //adding the current original duplicate node to the auxiliary list
          auxiliaryNodeList.add(currentDuplicatedNode);
        }
      }
  }
    //checking all the nodes in the auxiliary list
    ListIterator<Node> auxiliaryNodeListIterator = auxiliaryNodeList.listIterator();
    while(auxiliaryNodeListIterator.hasNext()) {
      //current auxiliary node
      Node currentAuxNode = auxiliaryNodeListIterator.next();
      //comment to notify the extra duplication
      System.out.println("Extra duplication - Node: " + currentAuxNode.getLabel());
      //calling the method that conducts the required tests to perform duplicaton
      this.isThereDuplication(currentAuxNode);
    }
  } 
  
  public void secondDuplicationExcessiveStrain(ArrayList<ElementNode> originalDuplicatedNodes) throws Exception {
    if (this.getModel().getMaterialsList().get(0).getMaterialValues(Material.CRITICAL_STRAIN) != null) {
      double criticalStrain = this.getModel().getMaterialsList().get(0).getMaterialValues(Material.CRITICAL_STRAIN);
      ListIterator<ElementNode> originalDuplicatedNodesList = originalDuplicatedNodes.listIterator();
      while (originalDuplicatedNodesList.hasNext()) {
        ElementNode currentOriginalNode = originalDuplicatedNodesList.next();
        Degeneration currentDegeneration =  (Degeneration) currentOriginalNode.getElementNodeValuesObject(Node.NODAL_DEGENERATION);
        double strainFirstInvariant = currentDegeneration.degenerationFirstInvariantAverage();
        if(strainFirstInvariant > criticalStrain) {
          this.isThereDuplication(currentOriginalNode.getNode());
          System.out.println("Extra duplication - excessive strain - Node: " + currentOriginalNode.getLabel());
        }
      }
      this.getOriginalDuplicatedElementNodeList().clear();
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
  

    /**
   * This method is responsible to duplicate an ElementNode, including all the key related to it 
   */
  @SuppressWarnings("unchecked")
  public ElementNode duplicator(ElementNode elementNode, Element currentElement) throws CloneNotSupportedException{
    //creating new objects: node, elementNode, and IPoint3D
    Node newNode = new Node();
    ElementNode newElementNode = new ElementNode();
    IPoint3d newIPoint3d = new IPoint3d(elementNode.getNode().getPoint().getX(), elementNode.getNode().getPoint().getY(), elementNode.getNode().getPoint().getZ());
    newNode.setPoint(newIPoint3d);
    //int newNodeIdentifier: set the size of the current node list
    int newNodeIdentifier = ((ContinuousDiscontinuousApproach)this.getModel()).getNodeListPreviousSize() + 1;
    ((ContinuousDiscontinuousApproach) this.getModel()).setNodeListPreviousSize(newNodeIdentifier);
    //setting the label of the new node 
    String newNodeLabel = Integer.toString(newNodeIdentifier);
    newNode.setLabel(newNodeLabel);
    //newNode.setNodeValues((HashMap<String, Object>) elementNode.getNode().getNodeValues().clone());
    //Setting the node, the node values, the dof labels, and the indexes
    newElementNode.setNode(newNode);
    newElementNode.setElementNodeValues((HashMap<String, Object>) elementNode.getElementNodeValues().clone()); 
    newElementNode.setDofLables(elementNode.getDofLables());
    newElementNode.setGlobalDofIndexes(elementNode.getGlobalDofIndexes());
    //setting isClonned as true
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
    //returns the new element node
    return newElementNode;
  }

//********************************************gettings and settings*****************************************************************************************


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
    
    public ArrayList<UnidimensionalCohesiveElement> getCohesiveElementList() {
      return cohesiveElementList;
    }

    public void setCohesiveElementList(ArrayList<UnidimensionalCohesiveElement> cohesiveElementList) {
      this.cohesiveElementList = cohesiveElementList;
    }
    
    public int getLastElementLabel() {
      ArrayList<Element> elementList = this.getModel().getElementsList();
      int size = elementList.size();
      Element lastElement = elementList.get(size - 1);
      int label =  Integer.parseInt(lastElement.getLabel());
      return label;
      //return labelCohesiveElement;
    }

   /*public void setLabelCohesiveElement(String labelCohesiveElement) {
      this.labelCohesiveElement = labelCohesiveElement;
    }*/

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

    public Node getNodeMaxDegradation() {
      return nodeMaxDegradation;
    }

    public void setNodeMaxDegradation(Node nodeMaxDegradation) {
      this.nodeMaxDegradation = nodeMaxDegradation;
    }
    
    
    public void updatingCrackTip(Node referenceNode) {
      ((ContinuousDiscontinuousApproach) this.getModel()).getCrackTipsNodes().set(this.getNodeListPosition(), this.getNodeMaxDegradation());
      BooleanPointValues oldCrackTip = new BooleanPointValues();
      oldCrackTip.addPointValue(true);
      referenceNode.setNodeValues(Node.OLD_CRACK_TIP, oldCrackTip);
      System.out.println("Old node crack tip:" +  referenceNode.getLabel());
      System.out.println("New node crack tip:" + this.getNodeMaxDegradation().getLabel());
    }

    
    //***********************************cohesion***********************
    
    public void insertCohesiveElement(ElementNode elmNode, ElementNode newElmNode) {
      UnidimensionalCohesiveElement cohesiveElm = new UnidimensionalCohesiveElement();

      // inserindo shape
      L2 shp = new L2();
      cohesiveElm.setShape(shp);

      // inserindo ProblemDriver
      cohesiveElm.setMyProblemDriver(this.getModel().getProblemDriver());

      // dúvida IntegrationPointType(0)
      cohesiveElm.setIntegrationPointType(0);

      // label //avaliar
      int lastLabel = this.getLastElementLabel();
      String labelCohesiveElm = Integer.toString(lastLabel+1);
      cohesiveElm.setLabel(labelCohesiveElm); 
      
      //Creating the constitutive model and setting it into the element
      CohesiveCrackUnidimensionalConstitutiveModel constmodel = new CohesiveCrackUnidimensionalConstitutiveModel();
      cohesiveElm.setConstitutiveModel(constmodel);

      //Creating the cohesive analysis model and setting it into the element
       Line2DCohesive aModel = new Line2DCohesive();
      //ContactPointPlane aModel = new ContactPointPlane(); //point plane? nao seria line plane?
      cohesiveElm.setAnalysisModel(aModel);

      //setting the global analysis model label
      String aGlobalModel = this.getModel().getAnalysisModelsList().get(0).getLabel();
      cohesiveElm.setGlobalAnalysisModel(this.getModel().getAnalysisModel(aGlobalModel));

      // ArrayList<ElementNode> incidence = new ArrayList();
      // incidence.add(elmNode);
      // incidence.add(newElmNode);
      // cohesiveElm.setIncidence(incidence);

      //Adding the original element node (elmNode) and the new element node (newElmNode)
      cohesiveElm.addNode(elmNode.getNode());
      cohesiveElm.addNode(newElmNode.getNode());

      // CohesiveLawHillerborgEs cohesiveLaw = new CohesiveLawHillerborgEs();
      // cohesiveLaw.setFt(3.5);
      // cohesiveLaw.setGf(0.07);
      // cohesiveLaw.setWe(0.0);
      // cohesiveLaw.setWc(0.1);
      // CohesiveMaterial material = new CohesiveMaterial();
      /// material.setCohesiveLawI(cohesiveLaw);
      CohesiveMaterial material = (CohesiveMaterial) this.getCohesiveMaterial();

      // Degeneration
      PrescribedDegeneration dgn = new PrescribedDegeneration();
      double area = material.getMaterialValues().get(CohesiveMaterial.AF);
      dgn.setArea(area);
      dgn.setMaterial(material);

      //Adding the degeneration into the cohesive element
      cohesiveElm.addDegeneration(dgn);

      //Initializing the cohesive element
      cohesiveElm.init();

      //setting nodal degenerations
      //Iterator<ElementNode> iterator = cohesiveElm.getIncidence().iterator();
      /*while (iterator.hasNext()) {
        ElementNode currentElmNode = iterator.next();
        IPoint3d naturalCoordsC = cohesiveElm.getNaturalCoords(currentElmNode.getPoint());
        double[] coords = naturalCoordsC.getCoords();
        PrescribedDegeneration degeneration = new PrescribedDegeneration();
        Representation representation = new Representation();
        INaturalCoords nc = new INaturalCoords();
        nc.setCsi1(coords[0]);
        nc.setCsi2(coords[1]);
        representation.setNaturalcoords(nc);
        representation.setCartesianCoords(new IPoint3d(currentElmNode.getPoint().getCoords()));
        representation.setAnalysisModel(cohesiveElm.getAnalysisModel());
        representation.setCm(cohesiveElm.getConstitutiveModel());
        degeneration.setRepresentation(representation);
        degeneration.setMaterial(cohesiveElm.getDegenerations().get(0).getMaterial());
        degeneration.setLabel("ND-" + currentElmNode.getLabel());
        currentElmNode.getElementNodeValues().put(Node.NODAL_DEGENERATION, degeneration);
      }*/

      //adding the cohesive element into the model element list
      this.getModel().getElementsList().add(cohesiveElm);
      
      //addint the cohesive element into the cohesive element list
      this.getCohesiveElementList().add(cohesiveElm);

    }
    
    /**
     * @return
     */
    private Material getCohesiveMaterial() {
      CohesiveMaterial mat = null;
      for (int i = 0; i < this.getModel().getMaterialsList().size(); i++) {
        Material aux = this.getModel().getMaterialsList().get(i);
        if (aux instanceof CohesiveMaterial) {
          mat = (CohesiveMaterial) aux;
          break;
        }
      }
      return mat;
    }
    
   public void elementsCohesive(ElementNode currentNode, ElementNode newElementNode) {
     if(((ContinuousDiscontinuousApproach) this.getModel()).isElementsCohesive()) {
       this.insertCohesiveElement(currentNode, newElementNode);
     }
   }

  public boolean isSingleCrackBegin() {
    return singleCrackBegin;
  }

  public void setSingleCrackBegin(boolean singleCrackBegin) {
    this.singleCrackBegin = singleCrackBegin;
  }

  public Node getSingleCrackTipNode() {
    return singleCrackTipNode;
  }

  public void setSingleCrackTipNode(Node singleCrackTipNode) {
    this.singleCrackTipNode = singleCrackTipNode;
  }

  public ArrayList<ElementNode> getOriginalDuplicatedElementNodeList() {
    return originalDuplicatedElementNodeList;
  }

  public void setOriginalDuplicatedElementNodeList(ArrayList<ElementNode> originalDuplicatedElementNodeList) {
    this.originalDuplicatedElementNodeList = originalDuplicatedElementNodeList;
  }

  public ArrayList<Node> getNucleationNode() {
    return nucleationNode;
  }

  public void setNucleationNode(ArrayList<Node> nucleationNode) {
    this.nucleationNode = nucleationNode;
  }

  public ArrayList<Node> getPreviousNode() {
    return previousNode;
  }

  public void setPreviousNode(ArrayList<Node> previousNode) {
    this.previousNode = previousNode;
  }

  public ArrayList<Node> getCurrentNode() {
    return currentNode;
  }

  public void setCurrentNode(ArrayList<Node> currentNode) {
    this.currentNode = currentNode;
  }

  public ArrayList<Node> getNextNode() {
    return nextNode;
  }

  public void setNextNode(ArrayList<Node> nextNode) {
    this.nextNode = nextNode;
  }
  
  
   
   
    
  }