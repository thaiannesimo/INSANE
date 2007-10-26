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
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;
import br.ufmg.dees.insane.util.pointValues.PointValues;

/**
 * A class representing a node.
 * @author Flavio Fonseca, Roque Pitangueira, Marcos Fonseca
 * @since  September 2003, last modified September 2007
 */
public class MeshNode extends IPoint3d implements java.io.Serializable {

	private static final long serialVersionUID = 1L;

	/** The label of this Node. */
	protected String label;

	/** The point of this Node.*/
	protected IPoint3d point;

	/** The values of this Node.  */
	protected HashMap<String, Object> nodeValues;

	/** The labels of this Node. */
	protected static HashMap<String, String> nodeLabels = new HashMap<String, String>(3);;

	/* The possible keys for the Map. */
	
	/** The stateVariables of this Node. */
	public static final String STATE_VARIABLE = "STATE_VARIABLE";
	
	/** The stateVariables derivatives of this Node. */
	public static final String DERIVED_STATE_VARIABLE = "DERIVED_STATE_VARIABLE";
	
	/** The stateVariables derivatives of this Node. */
	public static final String SECOND_DERIVED_STATE_VARIABLE = "SECOND_DERIVED_STATE_VARIABLE";
	
	/** 
	 * The key for six possible dualVariables on this Node.<br>
	 * They are stored in this order: <i>Fx, Fy, Fz, Mx, My, Mz</i><p>
	 * <i><b>It must be informed in this node's local axis.</b></i>
	 */
	public static final String DUAL_VARIABLE = "DUAL_VARIABLE";

	/** 
	 * The key for six possible restraints of this Node.<p>
	 * <i>true</i> = There is a restriction.<br>
	 * <i>false</i> = There is no restriction.<p>
	 * The restrictions in each position are related to these stateVariables: <i>Dx, Dy, Dz, Rx, Ry, Rz</i>
	 */
	public static final String RESTRAINTS = "RESTRAINTS";

	/** 
	 * The key for number of the equations of this Node.<br>
	 * They are related to these stateVariables: <i>Dx, Dy, Dz, Rx, Ry, Rz</i>
	 */
	public static final String EQUATIONS = "EQUATIONS";

	/** 
	 * The prescribed stateVariables of this Node.
	 * They are stored in this order: <i>Dx, Dy, Dz, Rx, Ry, Rz</i>
	 */
	public static final String PRE_STATE_VARIABLE = "PRE_STATE_VARIABLE";

	/** The prescribed stateVariables of this Node. */
	public static final String PRE_DERIVED_STATE_VARIABLE = "PRE_DERIVED_STATE_VARIABLE";
	
	/** The prescribed stateVariables of this Node. */
	public static final String PRE_SECOND_DERIVED_STATE_VARIABLE = "PRE_SECOND_DERIVED_STATE_VARIABLE";
	
	/** The key for prescribed dualVariables of this Node.*/
	public static final String PRE_DUAL_VARIABLE = "PRE_DUAL_VARIABLE";
	
	/** 
	 * The key for six possible unknow dualVariables on this Node.<br>
	 * They are stored in this order: <i>Fx, Fy, Fz, Mx, My, Mz</i><p>
	 * <i><b>It is informed in this node's local axis.</b></i>
	 */
	public static final String UNKNOWN_DUAL_VARIABLE = "UNKNOWN_DUAL_VARIABLE";

	/** The possible DOF Labels of this Node.*/
	public static final String DOF_LABELS = "DOF_LABELS";

	/** The coefficient A */
	public static final String COEFFICIENTS_A = "COEFFICIENTS_A";

	/** The coefficient B */
	public static final String COEFFICIENTS_B = "COEFFICIENTS_B";

	/** The coefficient C */
	public static final String COEFFICIENTS_C = "COEFFICIENTS_C";


	/** 
	 * The angle between the local X axis and the global X axis.<p>
	 * It is positive in the counter-clockwise way.
	 */
	protected double angle;

	/**
	 * Constructs a Node and sets its Point and initalize the map.
	 * @param p The point of this Node.
	 */
	public MeshNode(IPoint3d p) {
		this.point=p;
		this.nodeValues = new HashMap<String, Object>(3);
	}

	/**
	 * Constructs a Node and and initalize the map.
	 */
	public MeshNode() {
		this.nodeValues = new HashMap<String, Object>(3);
	}

	/**
	 * Returns the label of this Node.
	 * @return  The label of this Node.
	 */
	public String getLabel(){
		return (label);
	}

	/**
	 * Sets the label of this Node.
	 * @param a  The label of this Node.
	 */
	public void setLabel(String a){
		label = a;
	}

	/**
	 * Returns the point of this Node.
	 * @return  The point of this Node.
	 */
	public IPoint3d getPoint() {
		return (point);
	}

	/**
	 * Sets the point of this Node.
	 * @param a  The point of this Node.
	 */
	public void setPoint(IPoint3d a) {
		point = a;
	}

	/**
	 * Returns this Node's angle.
	 * @return  This Node's angle.
	 */
	public double getAngle(){
		return (angle);
	}

	/**
	 * Sets this Node's angle.
	 * @param a  This Node's angle.
	 */
	public void setAngle(double a){
		angle = a;
	}

	/** 
	 * Sets to zero all the results calculated. 
	 */
	public void cleanResults() {
	}

	/** 
	 * Returns the node point values.
	 * @param key The key of the point values.
	 * @return The node point values.
	 */
	public PointValues getNodeValues(String key) {
		return (PointValues)nodeValues.get(key);
	}

	/** 
	 * Returns true if the node has the point values for the key.
	 * @param key The key of the point values.
	 * @return True if the node has the point values for the key.
	 */
	public boolean nodeValuesContainsKey(String key) {
		return nodeValues.containsKey(key);
	}

	/** 
	 * Sets a point value at a key of Node Values.
	 * @param key The key to set the point values.
	 * @param pv The node point values to set.
	 */
	public void setNodeValues(String key, PointValues pv) {
		this.nodeValues.put(key, pv);
	}

	/** 
	 * Sets a hashMap at a key of Node Values.
	 * @param key The key to set the point values.
	 * @param hm The node hashMap to set.
	 */
	public void setNodeValues(String key, HashMap<?,?> hm) {
		nodeValues.put(key, hm);
	}

	/** 
	 * Adds a point value at a key of Node Values.
	 * @param key The key to set the point values.
	 * @param pv The node point values to set.
	 */
	public void addNodeValues(String key, DoublePointValues dpv) {
		DoublePointValues pv = (DoublePointValues)this.getNodeValues(key);
		pv.add(dpv);
		this.setNodeValues(key, pv);
	}

	/** 
	 * Adds a point value at a key of Node Values.
	 * @param key The key to set the point values.
	 * @param pv The node point values to set.
	 */
	public void initNodeValues(String key, DoublePointValues dpv) {
		DoublePointValues pv = (DoublePointValues)this.getNodeValues(key);
		pv.set(dpv);
		this.setNodeValues(key, pv);
	}

	/** 
	 * Returns the node label.
	 * @param key The key of the label.
	 * @return The node label.
	 */
	public static String getNodeLabels(String key) {
		return nodeLabels.get(key);
	}

	/** 
	 * Returns true if the node has the label for the key.
	 * @param key The key of the label.
	 * @return True if the node has the label for the key.
	 */
	public static boolean nodeLabelsContainsKey(String key) {
		return nodeLabels.containsKey(key);
	}

	/** 
	 * Sets a label at a key of Node Labels.
	 * @param key The key to set the label.
	 * @param pv The node label to set.
	 */
	public static void setNodeLabels(String key, String label) {
		nodeLabels.put(key, label);
	}

	@Override
	public double[] getCoords() {
		return this.getPoint().getCoords();
	}

	@Override
	public double getX() {
		return this.getPoint().getX();
	}

	@Override
	public double getY() {
		return this.getPoint().getY();
	}

	@Override
	public double getZ() {
		return this.getPoint().getZ();
	}

	/**
	 * The method return the nodeValues.
	 * @return  Returns The nodeValues.
	 */
	public HashMap<String, Object> getNodeValues() {
		return this.nodeValues;
	}

	/**
	 * The method set the field nodeValues from the parameter nodeValues.
	 * @param nodeValues  The nodeValues to set.
	 */
	public void setNodeValues(HashMap<String, Object> nodeValues) {
		this.nodeValues = nodeValues;
	}

	/** 
	 * Return the number of degress of freedom of this Node.
	 * @return The number of degrees of freedom.
	 */
	public int getNumberOfDegreesOfFreedom() {
		PointValues pv = this.getNodeValues(DOF_LABELS);
		return pv.getSize();
	}

	/** 
	 * The method initilizes the unknown variables of the node.
	 * @param dofLabels The labels of the degrees of freedom of this Node.
	 */
	public void init(PointValues dofLabels) {
		this.setNodeValues(DOF_LABELS, dofLabels);
		DoublePointValues stateVar = new DoublePointValues();
		DoublePointValues derivedStateVar = new DoublePointValues();
		DoublePointValues secondDerivedStateVar = new DoublePointValues();
		DoublePointValues dualVar = new DoublePointValues();
		DoublePointValues unknowDualVar = new DoublePointValues();
		IntPointValues  equations = new IntPointValues();
		for(int i=0; i<dofLabels.getSize(); i++){
			stateVar.addPointValue(0.0);
			derivedStateVar.addPointValue(0.0);
			secondDerivedStateVar.addPointValue(0.0);
			dualVar.addPointValue(0.0);
			unknowDualVar.addPointValue(0.0);
			equations.addPointValue(0);
		}
		this.setNodeValues(MeshNode.STATE_VARIABLE, stateVar);
		this.setNodeValues(MeshNode.DERIVED_STATE_VARIABLE, derivedStateVar);
		this.setNodeValues(MeshNode.SECOND_DERIVED_STATE_VARIABLE, secondDerivedStateVar);
		this.setNodeValues(MeshNode.UNKNOWN_DUAL_VARIABLE, unknowDualVar);
		this.setNodeValues(MeshNode.EQUATIONS, equations);
		this.setNodeValues(MeshNode.DUAL_VARIABLE, dualVar);
	}

}