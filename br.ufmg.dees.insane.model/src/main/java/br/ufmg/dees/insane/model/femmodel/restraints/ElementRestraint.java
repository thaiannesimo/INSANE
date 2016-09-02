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

package br.ufmg.dees.insane.model.femmodel.restraints;

import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.restraints.PointRestraint;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a generic restraint.<br>
 * 
 * @author Guilherme Botelho, Roque Pitangueira,
 * @since November 2015
 */
public abstract class ElementRestraint implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * An ArrayList containing the multiple PointLoads which form this
   * ElementRestraint.
   */
  private final ArrayList<PointRestraint> prescribedValues;

  /** An function that describe the variation of this ElementRestraint. */
  private Shape function;

  /**
   * Constructs a new ElementRestraint.
   */
  public ElementRestraint() {
    prescribedValues = new ArrayList<PointRestraint>();
  }

  /**
   * Constructs a new ElementRestraint as a copy of the given one.
   * 
   * @param el the ElementRestraint to be copied
   */
  public ElementRestraint(ElementRestraint el) {
    prescribedValues = new ArrayList<PointRestraint>();
    ArrayList<PointRestraint> points = el.getPointRestraintsList();
    ListIterator<PointRestraint> pls = points.listIterator();
    while (pls.hasNext()) {
      PointRestraint pl = new PointRestraint(pls.next());
      prescribedValues.add(pl);
    }
  }

  /**
   * Returns the number of loads of this ElementLoad.
   * 
   * @return The number of loads of this ElementLoad.
   */
  public int getNumberOfPrescribedValues() {
    return (prescribedValues.size());
  }

  /**
   * Returns the list of PointLoads of this ElementLoad.
   * 
   * @return The list of PointLoads of this ElementLoad.
   */
  public ArrayList<PointRestraint> getPointRestraintsList() {
    return (prescribedValues);
  }

  /**
   * Adds a PointRestraint to this ElementLoad.
   * 
   * @param a The PointRestraint to be added.
   */
  public void add(PointRestraint a) {
    prescribedValues.add(a);
  }

  /**
   * Scales the load value of this PointRestraint.
   * 
   * @param factor The scaling factor.
   */
  public void scale(double factor) {
    ListIterator<PointRestraint> pls = prescribedValues.listIterator();
    while (pls.hasNext()) {
      PointRestraint pl = pls.next();
      pl.scale(factor);
    }
  }

  /**
   * Returns the function that describes the variation of this ElementLoad.
   * 
   * @return the function that describes the variation of this ElementLoad
   */
  public Shape getShape() {
    return function;
  }

  /**
   * Sets the function that describes the variation of this ElementLoad.
   * 
   * @param shape the function to set
   */
  protected void setShape(Shape shape) {
    this.function = shape;
  }

  /**
   * Sets the function that describes the variation of this ElementLoad.
   */
  public abstract void initShape();
}
