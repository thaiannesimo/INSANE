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
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.ContinuousDiscontinuousApproach;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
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
  

//@Override
  public void computeok() throws Exception {
	if(((ContinuousDiscontinuousApproach) this.getModel()).isElementsErosion()) {
	    this.removingFreeElements();
	    this.removingOverLimitElements();
	}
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
          // this boolean marks that the reference node was not duplicated yet
          boolean nodeDuplicated = false;
          //possible new node (if the duplication is needed)
          ElementNode newElementNode = new ElementNode();
          // if the limit crack is reached, it starts the nodal duplication
          if (this.isCracked(referenceNode) && !referenceNode.getNodeValues(Node.IS_CLONED).getBooleanPointValue(0) && !this.thereAreNodeExceptions(referenceNode)) {
          	  BooleanPointValues isCloned = new BooleanPointValues();
        	  isCloned.addPointValue(true);
        	  referenceNode.setNodeValues(Node.IS_CLONED, isCloned);
        	  ArrayList<Element> referenceElementCloud = referenceNode.getArrayNodeElementCloud(Node.ELEMENTS_CLOUD);
        	  ArrayList<Element> referenceElementCloudUpdated = new ArrayList<Element>();
              ListIterator<Element> referenceElementListIterator = referenceElementCloud.listIterator();
             while (referenceElementListIterator.hasNext()) {
               // elements that contain the reference node
               Element currentElm = referenceElementListIterator.next();
               IPoint3d barycenter = (IPoint3d) currentElm.getElementValues(Element.BARYCENTER);
              //calculating the barycenter in the local system
               IPoint3d localBarycenter = this.localSystemNode(barycenter, currentElm);
               IPoint3d localReferenceNodePoint = this.localSystemNode(referenceNode, currentElm);
               //the elements which are on the left of the reference node do not suffer modifications
               //the elements which are on the left now has a new node in his incidence that replaces the reference node
               // if(barycenter.getX() > referenceNode.getX()) { 
               if(localBarycenter.getX() > localReferenceNodePoint.getX()) { 
                int i = this.getIncidencePosition(currentElm, referenceNode);
                 if (nodeDuplicated == false) {
                   //it informs that this node has already been duplicated
                   nodeDuplicated = true;
                   ElementNode currentNode = currentElm.getNode(referenceNodeLabel);
                   newElementNode = this.duplicator(currentNode);
                   System.out.println("Reference node - Label: " + currentNode.getLabel() + "; Code: " +  currentNode.getNode());
                   System.out.println("New node - Label: " +  newElementNode.getLabel() + "; Code: " + newElementNode.getNode());
                   //updating incidence
                   currentElm.getIncidence().set(i, newElementNode);
                   //setting global indexes
                   currentElm.setElementGlobalIndexes();
                   this.getExtraNodeList().add(newElementNode.getNode());
                 } else if (nodeDuplicated == true) {
                   /*if another element contains the reference node and its barycenter is on the right, 
                    * this element must use the same duplicated node as the the other element in same situation*/
                   currentElm.getIncidence().set(i, newElementNode);
                 }
               }
                 else {
                	 //the current element remains in the elements cloud of the current node
                	 referenceElementCloudUpdated.add(currentElm);
                 }
             }
             //updating the element list of the reference and the new node
             if(newElementNode.getNode() != null) { //only get into here if there is a new node
            	 this.newNodeElementList(referenceElementCloud, referenceElementCloudUpdated, newElementNode.getNode());
             }             
             referenceNode.setNodeValues(Node.ELEMENTS_CLOUD, referenceElementCloudUpdated);             
          }
      }
    }
    this.newNodeList();
  }



	/** This method informs about the existence of exceptions that unable the nodal duplication.
	 * @param referenceNode reference node.
	 * @return thereAreExeptions: true or false.
	 */
	public boolean thereAreNodeExceptions(Node referenceNode) {
		  boolean thereAreExceptions = false;
		  if(referenceNode.getArrayNodeElementCloud(Node.ELEMENTS_CLOUD).size() == 1) {
			  thereAreExceptions = true;  
		  }
		  return thereAreExceptions;
	}

  /** This method informs the barycenter of an element in the crack local system
   * @param barycenter
   * @return
   */
  public IPoint3d localSystemNode(IPoint3d globalNode, Element currentElement) {
	IPoint3d localNode = new IPoint3d(globalNode.getX(), globalNode.getY(), globalNode.getZ());
    IVector localNodeVector = new IVector(4);
	localNodeVector.setElement(0, localNode.getX());
	localNodeVector.setElement(1, localNode.getY());
	localNodeVector.setElement(2, localNode.getZ());
	localNodeVector.setElement(3, 1.0);
    IMatrix matrixRotZ = this.rotationMatrix(currentElement);
    localNodeVector = matrixRotZ.mul(localNodeVector);
    localNode.setX(localNodeVector.getElement(0));
    localNode.setY(localNodeVector.getElement(1));
    localNode.setZ(localNodeVector.getElement(2));
    return localNode;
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
	 * This method created a new node list, including the original list
	 * and the duplicated nodes
	 */
	public void removingNodeList() {
	  ListIterator<Node> removingNodeList = this.getRemovingNodeList().listIterator();
	  while (removingNodeList.hasNext()) {
	    Node currrentRemovingNode = removingNodeList.next();

	    System.out.println("Removed node:" +  currrentRemovingNode.getLabel());
	    this.getModel().getNodesList().remove(currrentRemovingNode);
	  }
	  this.setRemovingNodeList(new ArrayList<Node>());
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
	  }
	  this.setRemovingElementList(new ArrayList<Element>());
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
	
	public void removingFreeElements() {
		  ListIterator<Element> elementListIterator = this.getModel().getElementsList().listIterator();
		  while(elementListIterator.hasNext()) {
			  boolean remove = false;
			  Element currentElement = elementListIterator.next();
			  int aux = 0;
			  if(currentElement.getLabel().equals("1308")) {
			    System.out.println("Get into here!");
			  }
			  ListIterator<ElementNode> nodeListIterator = currentElement.getIncidence().listIterator();
			  while(nodeListIterator.hasNext()) {
				  ElementNode currentNode = nodeListIterator.next();
				  int size = currentNode.getNode().getArrayNodeElementCloud(Node.ELEMENTS_CLOUD).size();
				  /*if(size != 1) {
					  remove = false;
					  break;
				  }*/
				  //test-start
				  if(size == 1) {
				    aux = aux + 1;
				    if(aux >= (currentElement.getIncidence().size() - 1)) {
				      remove = true;
				    }
				  }//test-end
			  }
			  if(remove == true) {
				  this.getRemovingElementList().add(currentElement);
			  }
		  }
	} 
	
	public void removingOverLimitElementsOK() {
		//Analyzing each element
		ListIterator<Element> elementListIterator = this.getModel().getElementsList().listIterator();
		while(elementListIterator.hasNext()) {
			Element currentElement = elementListIterator.next();
			boolean remove = true;
			//Analyzing each node of the element
			ListIterator<ElementNode> nodeListIterator = currentElement.getIncidence().listIterator();
			while (nodeListIterator.hasNext()) {
				Node currentNode = nodeListIterator.next().getNode();
				double phaseField = (Double) currentNode.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);
				//Checking if the current phase-field is bigger than the crack limit
				if(phaseField < ((ContinuousDiscontinuousApproach) this.getModel()).getCrackLimit()) {
					remove = false;
					break;
				} 
			}
			//if all nodes of the current element has PF bigger than the crack limit, we will remove the element from the element list
			if (remove == true) {
				this.getRemovingElementList().add(currentElement);
				ListIterator<ElementNode> removingElementNodeIterator = currentElement.getIncidence().listIterator();
   				while(removingElementNodeIterator.hasNext()) {
					Node currentNode = removingElementNodeIterator.next().getNode();
					ArrayList<Element> referenceElementCloud = currentNode.getArrayNodeElementCloud(Node.ELEMENTS_CLOUD);
					//If there is a node that onle belongs to the removed element, we will also remove this node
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
		}
		//calling the method responsible to update the element list, removing all the element that is over the crack limit
		this.newElementList();
		this.removingNodeList();
	}
	
	 /**
	 * This method removes from the element list the elements whose PF average is bigger that a previously determined limit
	 */
	public void removingOverLimitElements() {
	    //Analyzing each element
	    ListIterator<Element> elementListIterator = this.getModel().getElementsList().listIterator();
	    while(elementListIterator.hasNext()) {
	      Element currentElement = elementListIterator.next();
	      double variableAverage = 0.0;
	      if (((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion() == 1) {
	        variableAverage = currentElement.elementPfAverage();
	      } else {
	        variableAverage = currentElement.elementDamageAverage();
	      }
	      if(variableAverage >= ((ContinuousDiscontinuousApproach) this.getModel()).getCrackLimit()) {
	      //if the PF Average is bigger than the crack limit, we will remove the element from the element list
	        this.getRemovingElementList().add(currentElement);
          ListIterator<ElementNode> removingElementNodeIterator = currentElement.getIncidence().listIterator();
            while(removingElementNodeIterator.hasNext()) {
            Node currentNode = removingElementNodeIterator.next().getNode();
            ArrayList<Element> referenceElementCloud = currentNode.getArrayNodeElementCloud(Node.ELEMENTS_CLOUD);
            //If there is a node that onle belongs to the removed element, we will also remove this node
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
	  }
	     //calling the method responsible to update the element list, removing all the element that is over the crack limit
      this.newElementList();
      this.removingNodeList();
	}

	
	public boolean isCracked(Node referenceNode) {
		boolean isCracked = false;
		if(((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion() == 1) {
			if(referenceNode.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE) != null) {
				double phaseField = (Double) referenceNode.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);
				double limit = ((ContinuousDiscontinuousApproach) this.getModel()).getCrackLimit();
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
			if(totalDamage >= ((ContinuousDiscontinuousApproach) this.getModel()).getCrackLimit()) {
				isCracked = true;
			} 
		}
		return isCracked;
	}
  /**
   * This method is responsible to duplicate an ElementNode
   */
  @SuppressWarnings("unchecked")
  public ElementNode duplicator(ElementNode elementNode) throws CloneNotSupportedException{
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
    return newElementNode;
  }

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
	
	public boolean isRestrainedNode() {
		return restrainedNode;
	  }
	
	  public void setRestrainedNode(boolean restrainedNode) {
		this.restrainedNode = restrainedNode;
	  } 

@Override
public void compute() throws Exception { //NEW TEST --> nodeCloud and Pf max
  if(((ContinuousDiscontinuousApproach) this.getModel()).isElementsErosion()) {
    this.removingFreeElements();
    this.removingOverLimitElements();
  }
  /*if(this.getModel().getFlagStep() == this.PENSAR) {// to start the erosion after a step defined previously
    this.removingFreeElements();
    this.removingOverLimitElements();
  }*/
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
        // this boolean marks that the reference node was not duplicated yet
        boolean nodeDuplicated = false;
        //possible new node (if the duplication is needed)
        ElementNode newElementNode = new ElementNode();
        // if the limit crack is reached, it starts the nodal duplication
        if (this.isCracked(referenceNode) && !referenceNode.getNodeValues(Node.IS_CLONED).getBooleanPointValue(0) && !this.thereAreNodeExceptions(referenceNode)) {
        	  BooleanPointValues isCloned = new BooleanPointValues();
      	  isCloned.addPointValue(true);
      	  referenceNode.setNodeValues(Node.IS_CLONED, isCloned);
      	  ArrayList<Element> referenceElementCloud = referenceNode.getArrayNodeElementCloud(Node.ELEMENTS_CLOUD);
      	  ArrayList<Element> referenceElementCloudUpdated = new ArrayList<Element>();
            ListIterator<Element> referenceElementCloudIterator = referenceElementCloud.listIterator();
           while (referenceElementCloudIterator.hasNext()) {
             // elements that contain the reference node
             Element currentElm = referenceElementCloudIterator.next();
             IPoint3d barycenter = (IPoint3d) currentElm.getElementValues(Element.BARYCENTER);
             IPoint3d referencePoint = (IPoint3d) referenceNode.getPoint();
             IPoint3d localReferencePoint = this.localPoint(referenceNode, referencePoint);
            //calculating the barycenter in the local system
             IPoint3d localBarycenter = this.localPoint(referenceNode, barycenter);
             if(localBarycenter.getX() > localReferencePoint.getX()) { 
              int i = this.getIncidencePosition(currentElm, referenceNode);
               if (nodeDuplicated == false) {
                 //it informs that this node has already been duplicated
                 nodeDuplicated = true;
                 ElementNode currentNode = currentElm.getNode(referenceNodeLabel);
                 newElementNode = this.duplicator(currentNode);
                 System.out.println("Reference node - Label: " + currentNode.getLabel());
                 System.out.println("New node - Label: " +  newElementNode.getLabel());
                 //updating incidence
                 currentElm.getIncidence().set(i, newElementNode);
                 //setting global indexes
                 currentElm.setElementGlobalIndexes();
                 this.getExtraNodeList().add(newElementNode.getNode());
               } else if (nodeDuplicated == true) {
                 /*if another element contains the reference node and its barycenter is on the right, 
                  * this element must use the same duplicated node as the the other element in same situation*/
                 currentElm.getIncidence().set(i, newElementNode);
               }
             }
             else {
               //the current element remains in the elements cloud of the current node
               referenceElementCloudUpdated.add(currentElm);
             }
         }
         //updating the element list of the reference and the new node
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
  }
}
this.removingNodeList();
this.newNodeList();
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
  } else {
    matrixRotZ.setIdentity();
  }
  return matrixRotZ;
}

public IPoint3d localPoint(Node referenceNode, IPoint3d globalPoint) {
  IMatrix rotationMatrix = this.rotationMatrix(referenceNode);
  IVector globalVector = globalPoint.toVector();
  IVector localIVector = rotationMatrix.mul(globalVector);
  IPoint3d localPoint = new IPoint3d(localIVector.getElement(0), localIVector.getElement(1), localIVector.getElement(2));
  return localPoint;
}


public void computeTEST() throws Exception { //THIS METHOD REMOVE THE ORIGINAL NODE AND CREATE TWO NEW NODES TO REPLACE THE OLD ONE
  if(((ContinuousDiscontinuousApproach) this.getModel()).isElementsErosion()) {
      //this.removingFreeElements();
      this.removingOverLimitElements();
  }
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
        // this boolean marks that the reference node was not duplicated yet
        boolean nodeDuplicatedLeft = false;
        boolean nodeDuplicatedRight = false;
        //possible new node (if the duplication is needed)
        ElementNode newElementNode = new ElementNode();
        ElementNode newElementNode2 = new ElementNode();
        // if the limit crack is reached, it starts the nodal duplication
        if (this.isCracked(referenceNode) && !referenceNode.getNodeValues(Node.IS_CLONED).getBooleanPointValue(0) && !this.thereAreNodeExceptions(referenceNode)) {
            BooleanPointValues isCloned = new BooleanPointValues();
          isCloned.addPointValue(true);
          referenceNode.setNodeValues(Node.IS_CLONED, isCloned);
          ArrayList<Element> referenceElementCloud = referenceNode.getArrayNodeElementCloud(Node.ELEMENTS_CLOUD);
          ArrayList<Element> newNodeElementCloudUpdated = new ArrayList<Element>();
          ArrayList<Element> newNodeElementCloudUpdated2 = new ArrayList<Element>();
            ListIterator<Element> referenceElementListIterator = referenceElementCloud.listIterator();
           while (referenceElementListIterator.hasNext()) {
             // elements that contain the reference node
             Element currentElm = referenceElementListIterator.next();
             IPoint3d barycenter = (IPoint3d) currentElm.getElementValues(Element.BARYCENTER);
            //calculating the barycenter in the local system
             IPoint3d localBarycenter = this.localSystemNode(barycenter, currentElm);
             IPoint3d localReferenceNodePoint = this.localSystemNode(referenceNode, currentElm);
             //the elements which are on the left of the reference node do not suffer modifications
             //the elements which are on the left now has a new node in his incidence that replaces the reference node
             // if(barycenter.getX() > referenceNode.getX()) { 
             if(localBarycenter.getX() > localReferenceNodePoint.getX()) { 
              int i = this.getIncidencePosition(currentElm, referenceNode);
               if (nodeDuplicatedRight == false) {
                 //it informs that this node has already been duplicated
                 nodeDuplicatedRight = true;
                 ElementNode currentNode = currentElm.getNode(referenceNodeLabel);
                 newElementNode = this.duplicator(currentNode);
                 System.out.println("Reference node - Label: " + currentNode.getLabel() + "; Code: " +  currentNode.getNode());
                 System.out.println("New node RIGHT- Label: " +  newElementNode.getLabel() + "; Code: " + newElementNode.getNode());
                 //updating incidence
                 currentElm.getIncidence().set(i, newElementNode);
                 //setting global indexes
                 currentElm.setElementGlobalIndexes();
                 this.getExtraNodeList().add(newElementNode.getNode());
                 newNodeElementCloudUpdated.add(currentElm);
               } else if (nodeDuplicatedRight == true) {
                 /*if another element contains the reference node and its barycenter is on the right, 
                  * this element must use the same duplicated node as the the other element in same situation*/
                 currentElm.getIncidence().set(i, newElementNode);
               }
             }
               else {
                   int i = this.getIncidencePosition(currentElm, referenceNode);
                   if (nodeDuplicatedLeft == false) {
                     //it informs that this node has already been duplicated
                     nodeDuplicatedLeft = true;
                     ElementNode currentNode = currentElm.getNode(referenceNodeLabel);
                     newElementNode2 = this.duplicator(currentNode);
                     System.out.println("Reference node - Label: " + currentNode.getLabel() + "; Code: " +  currentNode.getNode());
                     System.out.println("New node LEFT - Label: " +  newElementNode2.getLabel() + "; Code: " + newElementNode2.getNode());
                     //updating incidence
                     currentElm.getIncidence().set(i, newElementNode2);
                     //setting global indexes
                     currentElm.setElementGlobalIndexes();
                     this.getExtraNodeList().add(newElementNode2.getNode());
                     newNodeElementCloudUpdated2.add(currentElm);
                   } else if (nodeDuplicatedLeft == true) {
                     /*if another element contains the reference node and its barycenter is on the LEFT, 
                      * this element must use the same duplicated node as the the other element in same situation*/
                     currentElm.getIncidence().set(i, newElementNode2);
                   }
               }
           }
           //updating the element list of the reference and the new node
           if(newElementNode.getNode() != null) { //only get into here if there is a new node
             newElementNode.setNodeValues(Node.ELEMENTS_CLOUD, newNodeElementCloudUpdated);
           } 
           if(newElementNode2.getNode() != null) { //only get into here if there is a new node
             newElementNode2.setNodeValues(Node.ELEMENTS_CLOUD, newNodeElementCloudUpdated2);
           }             
           //referenceNode.setNodeValues(Node.ELEMENTS_CLOUD, referenceElementListUpdated); 
           this.getRemovingNodeList().add(referenceNode);             
        }
    }
  }    this.newNodeList();
}

  
}