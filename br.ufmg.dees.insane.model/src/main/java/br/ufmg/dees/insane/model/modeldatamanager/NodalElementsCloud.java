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

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.model.femmodel.ContinuousDiscontinuousApproach;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.ListIterator;

/**
 * A class representing the elements of a node.
 * This class also calculates the barycenter of all elements.
 * @author Livia Ramos Santos Pereira
 * @since November 2020 
 */
public class NodalElementsCloud extends ModelDataManager {

  /**
   * The constructor of this class.
   */
  public NodalElementsCloud() {

  }

  /**
   * The constructor of this class.
   * @param model fem model.
   */
  public NodalElementsCloud(FemModel model) {
    this.setModel(model);
  }

  /**
   * Initialize.
   */
  public void init() {
	  this.getNodeLabel();
    // computing the barycenter
	  this.getBarycenter();
	//finding the elements that a specific node belong
	  this.elementCloud();	  
	  this.nodeCloud( );
	  //if(((ContinuousDiscontinuousApproach) this.getModel()).getCrackCriterion()==2 || ((ContinuousDiscontinuousApproach) this.getModel()).getCrackTipsNodes()!= null) {
	    this.nodalDegeneration();
	  //}
    }
  
  public void getNodeLabel() {
	  ListIterator<Node> nodesIterator = this.getModel().getNodesList().listIterator();
	  int nodeListSize = this.getModel().getNodesList().size();
	  ((ContinuousDiscontinuousApproach) this.getModel()).setNodeListPreviousSize(nodeListSize);     	  
	  int label = 1; 
	  while (nodesIterator.hasNext()) {
		  Node currentNode = nodesIterator.next();
		  currentNode.setLabel(Integer.toString(label));
		  label = label + 1;
	  }
  }
  
  public void getBarycenter() {
	    // computing the barycenter
	    ListIterator<Element> elms = this.getModel().getElementsList().listIterator();
	    while (elms.hasNext()) {
	      Element currentElm = elms.next();
	      ListIterator<ElementNode> elmNodes = currentElm.getIncidence().listIterator();
	      IPoint3d barycenter = new IPoint3d();
	      double auxX = 0.0;
	      double auxY = 0.0;
	      double auxZ = 0.0;
	      int nodesNumber = 0;
	      while (elmNodes.hasNext()) {
	        ElementNode currentNode = elmNodes.next();
	        double[] coord = currentNode.getCoords();
	        double coordX = coord[0];
	        double coordY = coord[1];
	        double coordZ = coord[2];
	        auxX = auxX + coordX;
	        auxY = auxY + coordY;
	        auxZ = auxZ + coordZ;	
	        nodesNumber = nodesNumber + 1;
	      }
	      barycenter.setX(auxX / nodesNumber);
	      barycenter.setY(auxY / nodesNumber);
	      barycenter.setZ(auxZ / nodesNumber);
	      currentElm.setElementValues(Element.BARYCENTER, barycenter);
	      //System.out.println("Node " + currentElm.getLabel() + ": barycenter --> x = " + barycenter.getX() + "; y = " + barycenter.getY() + "; z = " + barycenter.getZ());
	     }  
  }
  
  public void elementCloud() {
	  //finding the elements that a specific node belong
	    ListIterator<Node> nodeList = this.getModel().getNodesList().listIterator();
	    while (nodeList.hasNext()) {
	    	Node referenceNode = nodeList.next();
	    	String referenceNodeLabel = referenceNode.getLabel();
	    	ArrayList<Element> referenceElementList = new ArrayList<Element>();
	    	ListIterator<Element> elms = this.getModel().getElementsList().listIterator();
	    	int sizeElementList = 0;
	    	 while (elms.hasNext()) { 
	   	      Element currentElm = elms.next();
	   	      ListIterator<ElementNode> elmNodes = currentElm.getIncidence().listIterator();
		   	   while (elmNodes.hasNext()) {
		   		    Node currentNode = elmNodes.next();
			        String currentNodeLabel = currentNode.getLabel();
			        if (currentNodeLabel.equals(referenceNodeLabel)) {
			        	referenceElementList.add(currentElm);
			        	sizeElementList = sizeElementList + 1;
			        }
			      }
	    	 }
	    	 /*String aux = ": elements associated --> ";
	    	 for(int i = 0; i < sizeElementList; i++) {
	    		 aux = aux + referenceElementList.get(i).getLabel() + " ;";
	    	 }
	    	 System.out.println("Node " + referenceNodeLabel + aux);*/
	    	 referenceNode.setNodeValues(Node.ELEMENTS_CLOUD, referenceElementList);
	    }
  }
  
  /**
   * This method is responsible to fill the CONNECTED_NODES
   * which are the nodes connected with the reference node by an edge
   */
  public void nodeCloud( ) {//this method seems to work well for any kind of element
      // Loop in the element list
      ListIterator<Element> elementsList = this.getModel().getElementsList().listIterator();
          int label = 1; 
          while (elementsList.hasNext()) {
          Element currentElement = elementsList.next();
          //test label-start
          int elementListSize = this.getModel().getElementsList().size();
          ((ContinuousDiscontinuousApproach) this.getModel()).setElementListPreviousSize(elementListSize);        
          currentElement.setLabel(Integer.toString(label));
          label = label + 1;
        //test label-end
          ArrayList<ElementNode> currentElementIncidence = currentElement.getIncidence();
       // Loop in the incidence of the current element
          for(int i = 0; i < currentElementIncidence.size(); i++) {
            //nodes connected by an edge: current node and  next node
            Node currentNode = currentElementIncidence.get(i).getNode();
            Node nextNode = new Node();
            if (i < currentElementIncidence.size() - 1) {
              nextNode = currentElementIncidence.get(i+1).getNode();
            } else {
              nextNode = currentElementIncidence.get(0).getNode();
            }
            this.updatingNodeCloud(currentNode, nextNode);
            this.updatingNodeCloud(nextNode, currentNode);
          }
     }
     /*ListIterator<Node> nodeList = this.getModel().getNodesList().listIterator();  
     while (nodeList.hasNext()) {
       Node currentNode = nodeList.next(); 
       ArrayList<Node> nodeCloud = currentNode.getArrayConnectedNodesList(Node.CONNECTED_NODES);
       ListIterator<Node> nodeCloudIterator = nodeCloud.listIterator();
       String test = ": nodes associated --> ";
       while(nodeCloudIterator.hasNext()) {
         test = test + nodeCloudIterator.next().getLabel() + " ;";
       }       
       System.out.println("Node " + currentNode.getLabel() + test);
     }*/
  }
  
  /** This method is responsible to add a node in the CONNECTED_NODES map
   * @param referenceNode
   * @param nodeIntoNodeCloude
   */
  public void updatingNodeCloud(Node referenceNode, Node nodeIntoNodeCloude){
    if(referenceNode.getArrayConnectedNodesList(Node.CONNECTED_NODES) == null) {
      referenceNode.setNodeValues(Node.CONNECTED_NODES, new ArrayList<Node>());
      referenceNode.getArrayConnectedNodesList(Node.CONNECTED_NODES).add(nodeIntoNodeCloude);
      
    } else if(referenceNode.getArrayConnectedNodesList(Node.CONNECTED_NODES).contains(nodeIntoNodeCloude) == false) {
      referenceNode.getArrayConnectedNodesList(Node.CONNECTED_NODES).add(nodeIntoNodeCloude);
    }
  }
  
 public void nodalDegeneration() {
    ListIterator<Element> elementList = this.getModel().getElementsList().listIterator();
    while (elementList.hasNext()) {
      Element currentElement = elementList.next();
      ListIterator<ElementNode> elementNode = currentElement.getIncidence().listIterator();
      while (elementNode.hasNext()) {
        ElementNode elmNode = elementNode.next();
        //Degeneration dgn = (Degeneration)elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION);
        //dgn.init();
        //dgn.getRepresentation().getConstitutiveVariables().put(Degeneration.NODAL_DEGENERATION, true);
        //if(elmNode.getElementNodeValues(Node.NODAL_DEGENERATION) == null) {
          IPoint3d naturalCoordsC = currentElement.getNaturalCoords(elmNode.getPoint()); 
          double [] coords = naturalCoordsC.getCoords();
          PrescribedDegeneration degeneration = new PrescribedDegeneration();
          Representation representation = new Representation();
          INaturalCoords nc = new INaturalCoords();
          nc.setCsi1(coords[0]);
          nc.setCsi2(coords[1]);
          representation.setNaturalcoords(nc);
          representation.setCartesianCoords(new IPoint3d (elmNode.getPoint().getCoords()));
          representation.setAnalysisModel(currentElement.getAnalysisModel());
          representation.setCm(currentElement.getConstitutiveModel());
          degeneration.setRepresentation(representation);
          degeneration.setMaterial(currentElement.getDegenerations().get(0).getMaterial());
          degeneration.setLabel("ND-" + elmNode.getLabel() + "E" + currentElement.getLabel());
          degeneration.init(); //testar se cv vai ser preenchida//
          degeneration.getRepresentation().getConstitutiveVariables().put(Degeneration.NODAL_DEGENERATION, true);
          //verificar se está sendo atualizada tbm passo a passo;
          elmNode.getElementNodeValues().put(Node.NODAL_DEGENERATION, degeneration); //como colocar as constitutive variables aqui?
        //}
        
      }
    }
  }
  
  public void nodeCloud2( ) { //this method seems to work properly only for triangular elements
	  ListIterator<Node> nodeList = this.getModel().getNodesList().listIterator();
	 	    while (nodeList.hasNext()) {
	    	Node referenceNode = nodeList.next();
	    	ArrayList<ElementNode> nodeCloud = new ArrayList<ElementNode>();
	    	ArrayList<Element> referenceElementList = referenceNode.getArrayNodeElementCloud(Node.ELEMENTS_CLOUD);
	    	 ListIterator<Element> referenceElementListIterator = referenceElementList.listIterator();
	    	 while (referenceElementListIterator.hasNext()) {
	    		 Element currentElm = referenceElementListIterator.next();
	    		 ArrayList<ElementNode> currentElmIncidence = currentElm.getIncidence();
	    		nodeCloud.addAll(0, currentElmIncidence);
	    	 }
	    	 LinkedHashSet<ElementNode> hashSet = new LinkedHashSet<>(nodeCloud); //removing duplicated nodes	         
	         ArrayList<ElementNode> nodeCloudWithoutDuplicates = new ArrayList<ElementNode>(hashSet);
	    	 ListIterator<ElementNode> nodeCloudIterator = nodeCloudWithoutDuplicates.listIterator();
	    	 ArrayList<ElementNode> auxNodeCloud =  new ArrayList<ElementNode>(nodeCloudWithoutDuplicates);
	    	 int aux = 0;
	    	 while (nodeCloudIterator.hasNext()) {
	    		 ElementNode currentNode = nodeCloudIterator.next();
	    		 if (currentNode.getLabel().equals(referenceNode.getLabel())) {
	    			auxNodeCloud.remove(aux); 
	    		 }
	    		 aux = aux + 1 ;
	    	 }
	    	 String test = ": nodes associated --> ";
	    	 for(int i = 0; i < auxNodeCloud.size(); i++) {
	    		 test = test + auxNodeCloud.get(i).getLabel() + " ;";
	    	 }
	    	 System.out.println("Node " + referenceNode.getLabel() + test);
	    	 referenceNode.setNodeValues(Node.CONNECTED_NODES, auxNodeCloud);
	    }
  }

  
}