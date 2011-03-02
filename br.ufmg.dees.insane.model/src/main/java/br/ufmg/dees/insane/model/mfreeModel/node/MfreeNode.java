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

package br.ufmg.dees.insane.model.mfreeModel.node;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.TreeSet;

import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.mfreeModel.influenceDomain.InfluenceDomain;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;
import br.ufmg.dees.insane.util.weightFunction.WeightFunction;

/**
 * A class representing a Mesh Free node (or field node).
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified September 2009
 */

public class MfreeNode extends Node implements java.io.Serializable, Comparable<MfreeNode> {

	private static final long serialVersionUID = 1L;
	
	/** The DOF Labels. */
	private StringPointValues dofLables;

	/** The DOF indexes of this node according with global analysis model. */
	private IntPointValues globalDOFIndexes;

	/**
	 * Constructs a free node.
	 */
	public MfreeNode() {
		super(); // .clone();
//		this.elementNodeValues = new HashMap<String, Object>(3);
	}
	
//	/**
//	 * Constructs a free node given a 3D point.
//	 */
//	public MfreeNode(IPoint3d n) {
//		this.setPoint(n);
//		this.setNodeValues(new HashMap<String, Object>(3));
//	}

	/**
	 * Constructs a free node given a Node.
	 * @param n Node used to construct a mesh free node.
	 */
	public MfreeNode(Node n) {
		super(n);
//		this.setPoint(n);
		this.setNodeValues(n.getNodeValues());
		this.setLabel(n.getLabel());
	}
	
	/**
	 * The weight function.
	 */	
	private WeightFunction wf;

	 /**
	  * @return the dofLables
	  */
	 public StringPointValues getDofLables() {
		 return dofLables;
	 }

	 /**
	  * @param dofLables the dofLables to set
	  */
	 public void setDofLables(StringPointValues dofLables) {
		 this.dofLables = dofLables;
	 }

	/**
	 * @return the globalDOFIndexes
	 */
	public IntPointValues getGlobalDOFIndexes() {
		return globalDOFIndexes;
	}

	/**
	 * @param globalDOFIndexes the globalDOFIndexes to set
	 */
	public void setGlobalDOFIndexes(IntPointValues globalDOFIndexes) {
		this.globalDOFIndexes = globalDOFIndexes;
	}

//	/**
//	 * The geometry of this Influence Domain.
//	 */	
//	private Geometry geom;
//	
//	/**
//	 * Returns the geometry of this Influence Domain.
//	 * @return the geometry of this Influence Domain.
//	 */
//	public Geometry getGeometry() {
//		return this.geom;
//	}
//	
//	/**
//	 * Sets the geometry of this Influence Domain.
//	 * @param idGeom the geometry of this Influence Domain to set.
//	 */
//	public void setGeometry(Geometry idGeom) {
//		this.geom = idGeom;
//	}
	
	/**
	 * @param weightFunction the weight function to set.
	 */
	public void setWeightFunction(WeightFunction weightFunction) {
		this.wf = weightFunction;
	}	

	/**
	 * @return The weight function.
	 */
	public WeightFunction getWeightFunction() {
		return this.wf;
	}	
	
//	/**
//	 * Copy constructor for a free node.
//	 * @param n the node to be copied.
//	 */
//	public MfreeNode(MfreeNode n) {
//		this.nodeWeight = n.getWeight();
//	}
//

	/** Node's support domain. */
	private ArrayList<MfreeNode> sd;
		
	/**
	 * Gets the node's support domain.
	 * @return The support domain for this node.
	 */
	public ArrayList<MfreeNode> getSupportDomain() {
		return this.sd;
	}

	/**
	 * Sets the node's support domain.
	 * @param nsd This node support domain.
	 */
	public void setSupportDomain(ArrayList<MfreeNode> nsd) {
		this.sd = nsd;
	}

	/**
	 * Finds this node's support domain given an ArrayList of mesh free nodes. 
	 * @param domainNodes The ArrayList of all domain mesh free nodes.
	 * @return An ArrayList of mesh free nodes forming this node's support domain.
	 */
	public ArrayList<MfreeNode> findNodeSupportDomain(ArrayList<MfreeNode> domainNodes) {
		TreeSet<MfreeNode> sn = new TreeSet<MfreeNode>();				// the set of nodes making the cell's support domain 
		ListIterator<MfreeNode> nodes = domainNodes.listIterator();		// a node iterator
		
		// Asks whether point x is inside the influence domain of each node given in domainNodes
		while (nodes.hasNext()) {
			MfreeNode node = nodes.next();
			if (node.isInside(this)) {
				sn.add(node);
			}
		}
		
		// Eventually, I should convert the TreeSet to an ArrayList since some methods
		// expect such an object
		// TODO Think about changing this decision by replacing these methods' signatures
		ArrayList<MfreeNode> dn = new ArrayList<MfreeNode>(sn.size());
		Iterator<MfreeNode> nodeIterator = sn.iterator(); 
		while (nodeIterator.hasNext()) {
			MfreeNode node = nodeIterator.next();
			dn.add(node);
		}
		return dn;
	}

	/** Node's influence domain. */
	private InfluenceDomain id;
		
	/**
	 * Gets the node's influence domain.
	 * @return The influence domain for this node.
	 */
	public InfluenceDomain getInfluenceDomain() {
		return this.id;
	}

	/**
	 * Sets this node's influence domain. If the influence domain is tensorial,
	 * each component determines half the size in positive axis direction. Otherwise,
	 * the influence domain is radial, and the first component determines its radius.
	 * @param id The IVector containing the influence domain to set.
	 */
	public void setInfluenceDomain(InfluenceDomain id) {
		this.id = id;
	}
	
	/**
	 * @param x The point x.
	 * @return The weight function value for this node.
	 */
	public double getNodeWeight(IPoint3d x) {
		return this.id.getPointWeight(x, this);
	}

	/**
	 * @param x The point x.
	 * @return the nodeWeight first derivative w.r.t. (x,y,z)
	 */
	public IVector getNodeWeightFirstDerivative(IPoint3d x) {
		return this.id.getPointWeightFirstDerivative(x, this);
	}
	
	/**
	 * Asks whether point x is inside the influence domain of
	 * the current free node.
	 * @param x A point.
	 * @return true or false.
	 */	
	public boolean isInside(IPoint3d x) {
		return this.id.isInside(x, this);
	}
	
	/** {@inheritDoc} */
	public int compareTo(MfreeNode x) { //throws ClassCastException {
		//		public int compareTo(Object x) throws ClassCastException {
		//		return this.getLabel().compareTo(((MfreeNode) x).getLabel());
		// TODO Should explore better ways to compare two nodes
		if (!(x instanceof MfreeNode)) {
			throw new ClassCastException("A Mesh Free Node object expected.");
		}
		return this.getLabel().compareToIgnoreCase(x.getLabel());
//		return this.hashCode() - x.hashCode();
	}
}
