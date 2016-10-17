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
 * 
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

  /** The DOF indexes of this node according with global analysis model. */
  private IntPointValues globalDOFIndexes;

  /* The possible keys for the Map. */
  public static final String TRACTION_PRESCRIBED = "TRACTION_PRESCRIBED";
  public static final String LIBERATIONS = "LIBERATIONS";
  public static final String ELEMENT_PRE_STATE_VARIABLE = "ELEMENT_PRE_STATE_VARIABLE";
  public static final String INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE = "INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE";
  public static final String INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE_RESTRAINT = "INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE_RESTRAINT";

  /**
   * Constructs a ElementNode and sets its Node and initalize the values map.
   * 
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
   * 
   * @return The node of this Node.
   */
  public Node getNode() {
    return (node);
  }

  /**
   * Returns the MfreeNode of this Node.
   * 
   * @return The MfreeNode of this Node.
   */
  public MfreeNode getMfreeNode() {
    return (mFreeNode);
  }

  /**
   * Sets the node of this Node.
   * 
   * @param a The node of this Node.
   */
  public void setNode(Node a) {
    node = a;
  }

  /**
   * Sets the MfreeNode of this Node.
   * 
   * @param a The MfreeNode of this Node.
   */
  public void setMfreeNode(MfreeNode a) {
    mFreeNode = a;
  }

  /** {@inheritDoc} */
  @Override
  public void cleanResults() {
    this.getNode().cleanResults();
  }

  /** {@inheritDoc} */
  @Override
  public double getAngle() {
    return this.getNode().getAngle();
  }

  /** {@inheritDoc} */
  @Override
  public double[] getCoords() {
    return this.getNode().getCoords();
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return this.getNode().getLabel();
  }

  /** {@inheritDoc} */
  @Override
  public PointValues getNodeValues(String key) {
    return this.getNode().getNodeValues(key);
  }

  /** {@inheritDoc} */
  @Override
  public IPoint3d getPoint() {
    return this.getNode().getPoint();
  }

  /** {@inheritDoc} */
  @Override
  public double getX() {
    return this.getNode().getX();
  }

  /** {@inheritDoc} */
  @Override
  public double getY() {
    return this.getNode().getY();
  }

  /** {@inheritDoc} */
  @Override
  public double getZ() {
    return this.getNode().getZ();
  }

  /** {@inheritDoc} */
  @Override
  public boolean nodeValuesContainsKey(String key) {
    return this.getNode().nodeValuesContainsKey(key);
  }

  /** {@inheritDoc} */
  @Override
  public void setAngle(double a) {
    this.getNode().setAngle(a);
  }

  /** {@inheritDoc} */
  @Override
  public void setLabel(String a) {
    this.getNode().setLabel(a);
  }

  /** {@inheritDoc} */
  @Override
  public void setNodeValues(String key, PointValues pv) {
    this.getNode().setNodeValues(key, pv);
  }

  /** {@inheritDoc} */
  @Override
  public void setPoint(IPoint3d a) {
    this.getNode().setPoint(a);
  }

  /**
   * The method return the elementNodeValues.
   * 
   * @return Returns The elementNodeValues.
   */
  public HashMap<String, Object> getElementNodeValues() {
    return elementNodeValues;
  }

  /**
   * The method set the field elementNodeValues from the parameter
   * elementNodeValues.
   * 
   * @param elementNodeValues The elementNodeValues to set.
   */
  public void setElementNodeValues(HashMap<String, Object> elementNodeValues) {
    this.elementNodeValues = elementNodeValues;
  }

  /**
   * Returns true if it has the point values for the key.
   * 
   * @param key The key of the point values.
   * @return True if it has the point values for the key.
   */
  public boolean elementNodeValuesContainsKey(String key) {
    return elementNodeValues.containsKey(key);
  }

  /**
   * Returns the ElementNode point values.
   * 
   * @param key The key of the point values.
   * @return The node point values.
   */
  public PointValues getElementNodeValues(String key) {
    return (PointValues) elementNodeValues.get(key);
  }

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

  /**
   * @return getOnlyFemDOFs
   */
  public int getNumberOfOnlyFemDOFs() {
    return this.getDofLables().getSize();
  }
}
