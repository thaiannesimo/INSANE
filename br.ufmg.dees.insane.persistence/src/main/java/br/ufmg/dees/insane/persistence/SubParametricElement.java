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
package br.ufmg.dees.insane.persistence;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;

/**
 * A class that represents sub-parametric elements.
 * @author Lapo Gori
 * @since march 2015
 *
 */
public abstract class SubParametricElement {
	
	/**The initial incidence of the element, that contains only the nodes at the vertices.*/
	private ArrayList<Node> initialIncidence = new ArrayList<Node>();
	
	/**The initial nodes list of the model, e.i. the list of the nodes representing the
	 * vertices of the sub-parametric elements.
	 */
	private static ArrayList<Node> initialNodesList;
	
	/**The model associated to this....*/
	private Model model;
	
	/**The sub-parametric element.*/
	private Element element;
	
	/**A node of the model.*/
	private Node node;
	
	/**A point.*/
	private IPoint3d point;
	
	/**
	 * Generates the additional nodes.
	 */
	public abstract void generatesNodes();
	
	/**
	 * Fills the vectors that contain the coordinates
	 * of the nodes at the vertices.
	 */
	public abstract void init();
	
	/**
	 * Gets the x and y coordinates of the node of natural coordinates a and b.
	 * @param a the xi natural coordinate of the node
	 * @param b the eta natural coordinate of the node
	 * @return the x and y coordinates of the node
	 */
	public abstract double[] getGeometryInterpolation(double a, double b);
	
	/**
	 * Adds the additional nodes on the selected side of a sub-parametric element.
	 * @param nodeInd1 the index in the list "initialIncidence" of the first extremity node of the side
	 * @param nodeInd2 the index in the list "initialIncidence" of the second extremity node of the side
	 * @param a the natural xi coordinates of the nodes to be added, ordered following the incidence of the element
	 * @param b the natural eta coordinates of the nodes to be added, ordered following the incidence of the element
	 */
	public abstract void setBoundaryNodes(int nodeInd1, int nodeInd2, double[] a, double[] b);
	
	/**
	 * Sets the initial nodes of the model, e.i. the set of nodes
	 * that represents the equivalent Q4 elements of the model.
	 * @param nodes the initial nodes
	 */
	public static void setInitialNodes(ArrayList<Node> nodes) {
		initialNodesList = nodes;
	}
	
	/**
	 * Returns the initial nodes list of the model.
	 * @return the initial nodes list of the model
	 */
	public static ArrayList<Node> getInitialNodesList() {
		return initialNodesList;
	}
	
	/**
	 * Returns the initial incidence of the element, e.i. the list 
	 * of nodes at the vertices of the element.
	 * @return the initial incidence of the element
	 */
	public ArrayList<Node> getInitialIncidence() {
		return this.initialIncidence;
	}
	
	/**
	 * Sets the incidence of the Q4 equivalent element.
	 * @param nd incidence
	 */
	public void addNode(Node nd) {
		initialIncidence.add(nd);
	}
	
	/**
	 * Returns a node of the incidence of the
	 * Q4 equivalent element.
	 * @param nd the node index
	 * @return the node
	 */
	public Node getNode(int nd) {
		return initialIncidence.get(nd);
	}
	
	/**
	 * Sets the model.
	 * @param mod the model
	 */
	public void setModel(Model mod) {
		model = mod;
	}
	
	/**
	 * Sets the element.
	 * @param elm the element
	 */
	public void setElement(Element elm) {
		element = elm;
	}
	
	/**
	 * Returns this element.
	 * @return this element
	 */
	public Element getElement() {
		return this.element;
	}
	
	/**
	 * Adds a boundary node to the element. Can be used both for quadrilateral
	 * and for triangular elements.
	 * @param iNode the initial node of the side
	 * @param fNode	the final node of the side
	 * @param k the progressive number of the additional node on the side
	 * @param a the xi natural coordinate of the additional node
	 * @param b the eta natural coordinate of the additional node
	 */
	protected void setBoundaryNode(int iNode, int fNode, int k, double a, double b) {
		String nodeLabel = "S" + initialIncidence.get(iNode).getLabel() + "-" + initialIncidence.get(fNode).getLabel() + "-" + k;
		if (model.getNode(nodeLabel) == null) {
			node = new Node();
			point = new IPoint3d();
			node.setLabel(nodeLabel);
			double[] coords = getGeometryInterpolation(a, b); //Gets the real coordinates of the node
			point.setX(coords[0]);
			point.setY(coords[1]);
			node.setPoint(point);
			
			/*
			 * Reads the restraints of the node extremity nodes and, if both have the same
			 * restraints, it adds these restraints to the new node
			 */
			ArrayList<Boolean> restraintsNodeF = initialIncidence.get(iNode).getNodeValues(Node.RESTRAINTS).getBooleanPointValue();
			ArrayList<Boolean> restraintsNodeS = initialIncidence.get(fNode).getNodeValues(Node.RESTRAINTS).getBooleanPointValue();
			int r = restraintsNodeF.size();
			BooleanPointValues bpv = new BooleanPointValues();
			for (int i = 0; i < r; i++) {
				if (restraintsNodeF.get(i) && restraintsNodeS.get(i)) {
					bpv.addPointValue(true);
				} else {
					bpv.addPointValue(false);
				}
			}
			node.setNodeValues(Node.RESTRAINTS, bpv);
			
			model.add(node);
			element.addNode(node);
		} else {
			element.addNode(model.getNode(nodeLabel));
		}
	} // End of setBoundaryNode
	
	/**
	 * Adds an internal node to the element. Can be used for both quadrilateral
	 * and triangular elements.
	 * @param num the label to be added to the element name
	 * @param a the xi natural coordinate of the additional node
	 * @param b the eta natural coordinate of the additional node
	 */
	public void setInternalNode(String num, double a, double b) {
		String nodeLabel = element.getLabel() + "-" + num;
		node = new Node();
		point = new IPoint3d();
		node.setLabel(nodeLabel);
		double[] coords = getGeometryInterpolation(a, b); //Gets the real coordinates of the node
		point.setX(coords[0]);
		point.setY(coords[1]);
		node.setPoint(point);
		
		model.add(node);
		element.addNode(node);
	} //End of setInternalNode
	
	/**
	 * Factory of sub-parametric elements.
	 * @param s the string that identify the sub-parametric element
	 * @return the instance of the sub-parametric element
	 */
	public static SubParametricQuadrilateral createInstance(String s) {
		
		if (s.equals("Q16")) {
			return new SubQ16();
		} 
		if (s.equals("Q12")) {
			return new SubQ12();
		}
		if (s.equals("Q8")) {
			return new SubQ8();
		}
		if (s.equals("Q9")) {
			return new SubQ9();
		}
		
		return null;
	}
	

}
