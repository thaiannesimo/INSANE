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
import java.util.LinkedHashSet;
import java.util.ListIterator;

import br.ufmg.dees.insane.model.femmodel.ContinuousDiscontinuousApproach;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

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
	  //this.nodeCloud( );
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
	      System.out.println("Node " + currentElm.getLabel() + ": barycenter --> x = " + barycenter.getX() + "; y = " + barycenter.getY() + "; z = " + barycenter.getZ());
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
	    	 String aux = ": elements associated --> ";
	    	 for(int i = 0; i < sizeElementList; i++) {
	    		 aux = aux + referenceElementList.get(i).getLabel() + " ;";
	    	 }
	    	 System.out.println("Node " + referenceNodeLabel + aux);
	    	 referenceNode.setNodeValues(Node.ELEMENTS_CLOUD, referenceElementList);
	    }
  }
  
  public void nodeCloud( ) {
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