/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2005
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.model.prep.mesh.node;

import java.util.HashMap;

import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.PointValues;

/**
 * A class representing a element node.
 * @author Luciana Camara, Roque Pitangueira, Flavio Fonseca
 * @since  May 2005, last modified September 2007
 */

public class MeshElementNode extends MeshNode implements java.io.Serializable {

	private static final long serialVersionUID = 1L;

	/** The label of this Node. */
	protected MeshNode node;

	/** The values of this Node. */
	protected HashMap<String, Object> elementNodeValues;

	/* The possible keys for the Map. */
	public static final String LIBERATIONS = "LIBERATIONS";
	public static final String ELEMENT_PRE_STATE_VARIABLE = "ELEMENT_PRE_STATE_VARIABLE";
	public static final String INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE = "INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE";

	/**
	 * Constructs a ElementNode and sets its Node and initalize the values map.
	 * @param n The node of this ElementNode.
	 */
	public MeshElementNode(MeshNode n) {
		super();
		this.elementNodeValues = new HashMap<String, Object>(3);
		this.node = n;
	}

	public MeshElementNode() {
		this.elementNodeValues = new HashMap<String, Object>(3);
	}

	/**
	 * Returns the node of this Node.
	 * @return  The node of this Node.
	 */
	public MeshNode getNode(){
		return (node);
	}

	/**
	 * Sets the node of this Node.
	 * @param a  The node of this Node.
	 */
	public void setNode(MeshNode a){
		node = a;
	}

	@Override
	public void cleanResults() {
		this.getNode().cleanResults();
	}

	@Override
	public double getAngle() {
		return this.getNode().getAngle();
	}

	@Override
	public double[] getCoords() {
		return this.getNode().getCoords();
	}

	@Override
	public String getLabel() {
		return this.getNode().getLabel();
	}

	@Override
	public PointValues getNodeValues(String key) {
		return this.getNode().getNodeValues(key);
	}

	@Override
	public IPoint3d getPoint() {
		return this.getNode().getPoint();
	}

	@Override
	public double getX() {
		return this.getNode().getX();
	}

	@Override
	public double getY() {
		return this.getNode().getY();
	}

	@Override
	public double getZ() {
		return this.getNode().getZ();
	}

	@Override
	public boolean nodeValuesContainsKey(String key) {
		return this.getNode().nodeValuesContainsKey(key);
	}

	@Override
	public void setAngle(double a) {
		this.getNode().setAngle(a);
	}

	@Override
	public void setLabel(String a) {
		this.getNode().setLabel(a);
	}

	@Override
	public void setNodeValues(String key, PointValues pv) {
		this.getNode().setNodeValues(key, pv);
	}

	@Override
	public void setPoint(IPoint3d a) {
		this.getNode().setPoint(a);
	}

	/**
	 * The method return the elementNodeValues.
	 * @return  Returns The elementNodeValues.
	 */
	 public HashMap<String, Object> getElementNodeValues() {
		 return elementNodeValues;
	 }

	 /**
	  * The method set the field elementNodeValues from the parameter elementNodeValues.
	  * @param elementNodeValues  The elementNodeValues to set.
	  */
	 public void setElementNodeValues(HashMap<String, Object> elementNodeValues) {
		 this.elementNodeValues = elementNodeValues;
	 }

	 /** Returns true if it has the point values for the key.
	  * @param key The key of the point values.
	  * @return True if it has the point values for the key.
	  */
	 public boolean elementNodeValuesContainsKey(String key) {
		 return elementNodeValues.containsKey(key);
	 }

	 /** Returns the ElementNode point values.
	  * @param key The key of the point values.
	  * @return The node point values.
	  */
	 public PointValues getElementNodeValues(String key) {
		 return (PointValues)elementNodeValues.get(key);
	 }

}
