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

package br.ufmg.dees.insane.model.femmodel.load;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

/**
 * A class representing an initial equivalent nodal load.
 * @author Flavio Fonseca, Roque Pitangueira
 * @since October 2007
 */
public class InitialEquivalentNodalLoad implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  /** The element. */
  private Element elm;

  /** The label of the node. */
  private String nodeLabel;

  /** The forces of this load. */
  private DoublePointValues load;

  /**
   * Constructs a new PointLoad.
   */
  public InitialEquivalentNodalLoad() {
    load = new DoublePointValues();
  }

  /**
   * Constructs a new PointLoad as a copy of the given one.
   * @param pl the PointLoad to be copied
   */
  public InitialEquivalentNodalLoad(InitialEquivalentNodalLoad pl) {
    this.nodeLabel = pl.getNodeLabel();
    this.setLoad(new DoublePointValues(pl.getLoads()));
  }

  /**
   * Returns the size of this PointLoad.
   * @return The size for this PointLoad
   */
  public int getSize() {
    return load.getSize();
  }

  /**
   * Returns the force of this PointLoad at the specified position.
   * @param a The position of the load.
   * @return The force at the specified position.
   */
  public double getLoad(int a) {
    return (load.getDoublePointValue(a));
  }

  /**
   * Return the force of this PointLoad.
   * @return The DoublePointValues with the all forces of this PointLoad.
   */
  public DoublePointValues getLoads() {
    return load;
  }

  /**
   * Sets the force of this PointLoad at the specified position.
   * @param a The position of the force.
   * @param b The force at the specified position.
   */
  public void setLoad(int a, double b) {
    load.setPointValueAsDouble(a, b);
  }

  /**
   * Set the force of this PointLoad.
   * @param a The DoublePointValues with all possible forces of this PointLoad.
   */
  public void setLoad(DoublePointValues a) {
    load = a;
  }

  /**
   * Set the value of force to the sum of itself and a.
   * @param a The IVector that will be added.
   */
  public void addLoad(DoublePointValues a) {
    load.add(a);
  }

  /**
   * Scales the load value of this PointLoad.
   * @param factor The scaling factor.
   */
  public void scale(double factor) {
    load.scale(factor);
  }

  /**
   * Returns the nodeLabel.
   * @return the nodeLabel
   */
  public String getNodeLabel() {
    return nodeLabel;
  }

  /**
   * Sets the nodeLabel.
   * @param nodeLabel the nodeLabel to set
   */
  public void setNodeLabel(String nodeLabel) {
    this.nodeLabel = nodeLabel;
  }

  /**
   * Returns the element.
   * @return the element
   */
  public Element getElement() {
    return elm;
  }

  /**
   * Sets the element.
   * @param elm the element to set
   */
  public void setElement(Element elm) {
    this.elm = elm;
  }

}