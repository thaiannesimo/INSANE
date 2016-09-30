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

package br.ufmg.dees.insane.util.values;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

/**
 * A class representing a concentrated value.
 * 
 * @author Fonseca, Flavio & Pitangueira, Roque & Phillipe Alves
 * @since September 2003, modified May 2011
 */

public class PointValue implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  /** The coord of the application point of this PointValue. */
  private IPoint3d coord = new IPoint3d();

  /**
   * The six possible forces of this PointValue.<br>
   */
  private DoublePointValues value;

  /**
   * The six possible restraint nature of this PointValue.<br>
   */
  private BooleanPointValues nature;

  /**
   * Constructs a new PointValue.
   */
  public PointValue() {
    value = new DoublePointValues();
    nature = new BooleanPointValues();
  }

  /**
   * Constructs a new PointValue as a copy of the given one.
   * 
   * @param pl
   *          the PointValue to be copied
   */
  public PointValue(PointValue pl) {
    this.setCoord(pl.getCoord().getX(), pl.getCoord().getY(), pl.getCoord().getZ());
    this.setValue(new DoublePointValues(pl.getValues()));
    this.setNature(new BooleanPointValues(pl.getNatures()));
  }

  /**
   * Returns the size of this PointValue.
   * 
   * @return The size for this PointValue
   */
  public int getSize() {
    return value.getSize();
  }

  /**
   * Returns the force of this PointValue at the specified position.
   * 
   * @param a
   *          The position of the value.
   * @return The force at the specified position.
   */
  public double getValue(int a) {
    return (value.getDoublePointValue(a));
  }

  /**
   * Returns the restraint nature of this PointValue at the specified position.
   * 
   * @param a
   *          The position of the nature.
   * @return The nature at the specified position.
   */
  public boolean getNature(int a) {
    return (nature.getBooleanPointValue(a));
  }

  /**
   * Return the force of this PointValue.
   * 
   * @return The DoublePointValues with the all forces of this PointValue.
   */
  public DoublePointValues getValues() {
    return value;
  }

  /**
   * Return the restraint nature of this PointValue.
   * 
   * @return The BooleanPointValues with all the natures of this PointValue.
   */
  public BooleanPointValues getNatures() {
    return nature;
  }

  /**
   * Sets the force of this PointValue at the specified position.
   * 
   * @param a
   *          The position of the force.
   * @param b
   *          The force at the specified position.
   */
  public void setValue(int a, double b) {
    value.setPointValueAsDouble(a, b);
  }

  /**
   * Sets the restraint nature of this PointValue at the specified position.
   * 
   * @param a
   *          The position of the nature.
   * @param b
   *          The nature at the specified position.
   */
  public void setNature(int a, boolean b) {
    nature.setPointValueAsBoolean(a, b);
  }

  /**
   * Set the force of this PointValue.
   * 
   * @param a
   *          The DoublePointValues with all possible forces of this PointValue.
   */
  public void setValue(DoublePointValues a) {
    value = a;
  }

  /**
   * Set the restraint nature of this PointValue.
   * 
   * @param a
   *          The BooleanPointValues with all possible natures of this
   *          PointValue.
   */
  public void setNature(BooleanPointValues a) {
    nature = a;
  }

  /**
   * Set the value of force to the sum of itself and a.
   * 
   * @param a
   *          The IVector that will be added.
   */
  public void addValue(DoublePointValues a) {
    value.add(a);
  }

  /**
   * Returns the application point of this PointValue.
   * 
   * @return The application point of this PointValue.
   */
  public IPoint3d getCoord() {
    return (coord);
  }

  /**
   * Sets the application point of this PointValue.
   * 
   * @param a
   *          The application point of this PointValue.
   */
  public void setCoord(IPoint3d a) {
    coord = a;
  }

  /**
   * Sets the application point of this PointValue.
   * 
   * @param x
   *          The coord X of the application point of this PointValue.
   * @param y
   *          The coord Y of the application point of this PointValue.
   * @param z
   *          The coord Z of the application point of this PointValue.
   */
  public void setCoord(double x, double y, double z) {
    IPoint3d aux = new IPoint3d(x, y, z);
    coord = aux;
  }

  /**
   * Scales the value value of this PointValue.
   * 
   * @param factor
   *          The scaling factor.
   */
  public void scale(double factor) {
    value.scale(factor);
  }

}
