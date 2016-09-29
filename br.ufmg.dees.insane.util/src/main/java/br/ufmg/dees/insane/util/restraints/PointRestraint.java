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

package br.ufmg.dees.insane.util.restraints;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

/**
 * A class representing a restraint.
 * 
 * @author Guilherme Botelho, Roque Pitangueira
 * @since November 2015
 */

public class PointRestraint implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  /** The coord of the application point of this PointRestraint. */
  private IPoint3d coord = new IPoint3d();

  /**
   * The six possible prescribed values of this PointRestraint.<br>
   */
  private DoublePointValues restraint;

  /**
   * Constructs a new PointRestraint.
   */
  public PointRestraint() {
    restraint = new DoublePointValues();
  }

  /**
   * Constructs a new PointRestraint as a copy of the given one.
   * 
   * @param rest
   *          the PointRestraint to be copied
   */
  public PointRestraint(PointRestraint rest) {
    this.setCoord(rest.getCoord().getX(), rest.getCoord().getY(), rest.getCoord().getZ());
    this.setRestraint(new DoublePointValues(rest.getLoads()));
  }

  /**
   * Returns the size of this PointRestraint.
   * 
   * @return The size for this PointRestraint
   */
  public int getSize() {
    return restraint.getSize();
  }

  /**
   * Returns the prescribed value of this PointRestraint at the specified
   * position.
   * 
   * @param a
   *          The position of the restraint.
   * @return The prescribed value at the specified position.
   */
  public double getPrescribedValue(int a) {
    return (restraint.getDoublePointValue(a));
  }

  /**
   * Return the prescribed value of this PointRestraint.
   * 
   * @return The DoublePointValues with the all forces of this PointRestraint.
   */
  public DoublePointValues getLoads() {
    return restraint;
  }

  /**
   * Sets the prescribed value of this PointRestraint at the specified position.
   * 
   * @param a
   *          The position of the prescribed value.
   * @param b
   *          The prescribed value at the specified position.
   */
  public void setRestraint(int a, double b) {
    restraint.setPointValueAsDouble(a, b);
  }

  /**
   * Set the prescribed value of this PointRestraint.
   * 
   * @param a
   *          The DoublePointValues with all possible forces of this
   *          PointRestraint.
   */
  public void setRestraint(DoublePointValues a) {
    restraint = a;
  }

  /**
   * Set the value of prescribed value to the sum of itself and a.
   * 
   * @param a
   *          The IVector that will be added.
   */
  public void addRestraint(DoublePointValues a) {
    restraint.add(a);
  }

  /**
   * Returns the application point of this PointRestraint.
   * 
   * @return The application point of this PointRestraint.
   */
  public IPoint3d getCoord() {
    return (coord);
  }

  /**
   * Sets the application point of this PointRestraint.
   * 
   * @param a
   *          The application point of this PointRestraint.
   */
  public void setCoord(IPoint3d a) {
    coord = a;
  }

  /**
   * Sets the application point of this PointRestraint.
   * 
   * @param x
   *          The coord X of the application point of this PointRestraint.
   * @param y
   *          The coord Y of the application point of this PointRestraint.
   * @param z
   *          The coord Z of the application point of this PointRestraint.
   */
  public void setCoord(double x, double y, double z) {
    IPoint3d aux = new IPoint3d(x, y, z);
    coord = aux;
  }

  /**
   * Scales the load value of this PointRestraint.
   * 
   * @param factor
   *          The scaling factor.
   */
  public void scale(double factor) {
    restraint.scale(factor);
  }

}
