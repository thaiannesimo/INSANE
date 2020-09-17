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

package br.ufmg.dees.insane.model.femmodel.generalvalue;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

/**
 * A class representing an initial equivalent nodal value .
 * @author Felicio Barros, Phillipe Alves, Roque Pitangueira
 * @since May 2011
 */
public class InitialEquivalentNodalValue implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  /** The element. */
  private Element elm;

  /** The label of the node. */
  private String nodeLabel;

  /** The values of this lValue. */
  private DoublePointValues value;

  /**
   * Constructs a new PointValue.
   */
  public InitialEquivalentNodalValue() {
    value = new DoublePointValues();
  }

  /**
   * Constructs a new PointValue as a copy of the given one.
   * @param pl the PointValue to be copied
   */
  public InitialEquivalentNodalValue(InitialEquivalentNodalValue pl) {
    this.nodeLabel = pl.getNodeLabel();
    this.setValue(new DoublePointValues(pl.getValues()));
  }

  /**
   * Returns the size of this PointValue.
   * @return The size for this PointValue
   */
  public int getSize() {
    return value.getSize();
  }

  /**
   * Returns the restraints of this PointValue at the specified position.
   * @param a The position of the restraint.
   * @return The restraint at the specified position.
   */
  public double getValue(int a) {
    return (value.getDoublePointValue(a));
  }

  /**
   * Return the restraint of this PointValue.
   * @return The DoublePointValues with the all restraints of this PointValue.
   */
  public DoublePointValues getValues() {
    return value;
  }

  /**
   * Sets the displacement of this PointValue at the specified position.
   * @param a The position of the displacement.
   * @param b The displacement at the specified position.
   */
  public void setValue(int a, double b) {
    value.setPointValueAsDouble(a, b);
  }

  /**
   * Set the displacement of this PointValue.
   * @param a The DoublePointValues with all possible displacements of this PointValue.
   */
  public void setValue(DoublePointValues a) {
    value = a;
  }

  /**
   * Set the value of displacement to the sum of itself and a.
   * @param a The IVector that will be added.
   */
  public void addValue(DoublePointValues a) {
    value.add(a);
  }

  /**
   * Scales the load value of this PointValue.
   * @param factor The scaling factor.
   */
  public void scale(double factor) {
    value.scale(factor);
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