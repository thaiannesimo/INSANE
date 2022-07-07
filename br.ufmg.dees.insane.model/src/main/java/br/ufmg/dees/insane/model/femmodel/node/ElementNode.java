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

package br.ufmg.dees.insane.model.femmodel.node;

import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.HashMap;

/**
 * A class representing a element node.
 * @author Luciana Camara, Roque Pitangueira, Flavio Fonseca
 * @since May 2005, last modified September 2007
 */

public class ElementNode extends Node implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  /** The label of this Node. */
  private Node node;

  /** The MfreeNode of this Node. */
  private MfreeNode mFreeNode;

  /** The values of this Node. */
  private HashMap<String, Object> elementNodeValues;

  /** The DOF Labels. */
  private StringPointValues dofLables;
  
  /** The DOF Labels for error calculation // GMF. */
  private StringPointValues dofLabelsError;

  /** The DOF indexes of this node according with global analysis model. */
  private IntPointValues globalDofIndexes;

  /* The possible keys for the Map. */
  public static final String TRACTION_PRESCRIBED = "TRACTION_PRESCRIBED";
  public static final String LIBERATIONS = "LIBERATIONS";
  public static final String ELEMENT_PRE_STATE_VARIABLE = "ELEMENT_PRE_STATE_VARIABLE";
  public static final String INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE = "INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE";
  public static final String INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE_RESTRAINT = "INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE_RESTRAINT";
  
//  GMF BEGIN
  public static final String ERROR_ENERGY_NORM = "ERROR_ENERGY_NORM";
  public static final String ERROR_ENERGY_NORM_DUAL_PROBLEM = "ERROR_ENERGY_NORM_DUAL_PROBLEM";
  
  public static final String EXACT_ERROR = "EXACT_ERROR";
  
  public static final String RECOV_ERROR = "RECOV_ERROR";
  
  
  public static final String LOCAL_EFFECTIVITY = "LOCAL_EFFECTIVITY";
  
  public static final String LOCAL_DOMAIN = "LOCAL_DOMAIN";
  
  public static final String GOAL_ORIENTED_ERROR = "GOAL_ORIENTED_ERROR";
  
//  GMF END

  /**
   * Constructs a ElementNode and sets its Node and initalize the values map.
   * @param n The node of this ElementNode.
   */
  public ElementNode(Node n) {
    super();
    this.elementNodeValues = new HashMap<String, Object>(3);
    this.node = n;
  }

  /**
   * Constructor method.
   */
  public ElementNode() {
    this.elementNodeValues = new HashMap<String, Object>(3);
  }

  /**
   * Returns the node of this Node.
   * @return The node of this Node.
   */
  public Node getNode() {
    return (node);
  }

  /**
   * Returns the MfreeNode of this Node.
   * @return The MfreeNode of this Node.
   */
  public MfreeNode getMfreeNode() {
    return (mFreeNode);
  }

  /**
   * Sets the node of this Node.
   * @param a The node of this Node.
   */
  public void setNode(Node a) {
    node = a;
  }

  /**
   * Sets the MfreeNode of this Node.
   * @param a The MfreeNode of this Node.
   */
  public void setMfreeNode(MfreeNode a) {
    mFreeNode = a;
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
   * @return Returns The elementNodeValues.
   */
  public HashMap<String, Object> getElementNodeValues() {
    return elementNodeValues;
  }

  /**
   * Returns the ElementNode point values.
   * @param key The key of the point values.
   * @return The node point values.
   */
  public PointValues getElementNodeValues(String key) {
    return (PointValues) elementNodeValues.get(key);
  }

  /**
   * The method set the field elementNodeValues from the parameter elementNodeValues.
   * @param elementNodeValues The elementNodeValues to set.
   */
  public void setElementNodeValues(HashMap<String, Object> elementNodeValues) {
    this.elementNodeValues = elementNodeValues;
  }

  /**
   * Sets a point value at a key of ElementNode Values.
   * @param key The key to set the point values.
   * @param pv The ElementNode point values to set.
   */
  public void setElementNodeValues(String key, PointValues pv) {
    this.elementNodeValues.put(key, pv);
  }

  /**
   * Returns true if it has the point values for the key.
   * @param key The key of the point values.
   * @return True if it has the point values for the key.
   */
  public boolean elementNodeValuesContainsKey(String key) {
    return elementNodeValues.containsKey(key);
  }

  /**
   * Returns the dofLables.
   * @return the dofLables
   */
  public StringPointValues getDofLables() {
    return dofLables;
  }

  /**
   * Sets the dofLables.
   * @param dofLables the dofLables to set
   */
  public void setDofLables(StringPointValues dofLables) {
    this.dofLables = dofLables;
  }

  /**
   * Returns the globalDOFIndexes.
   * @return the globalDOFIndexes
   */
  public IntPointValues getGlobalDofIndexes() {
    return globalDofIndexes;
  }

  /**
   * Sets the globalDOFIndexes.
   * @param globalDofIndexes the globalDOFIndexes to set
   */
  public void setGlobalDofIndexes(IntPointValues globalDofIndexes) {
    this.globalDofIndexes = globalDofIndexes;
  }

  /**
   * Returns getOnlyFemDOFs.
   * @return getOnlyFemDOFs
   */
  public int getNumberOfOnlyFemDofs() {
    return this.getDofLables().getSize();
  }

  public StringPointValues getDofLabelsError() {
    return dofLabelsError;
  }

  public void setDofLabelsError(StringPointValues dofLabelsError) {
    this.dofLabelsError = dofLabelsError;
  }

}