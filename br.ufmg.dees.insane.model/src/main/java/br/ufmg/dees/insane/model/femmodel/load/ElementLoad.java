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

import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementAreaInitialStrainValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementAreaTemperatureVariationValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementAreaValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementLineInitialStrainValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementLineTemperatureVariationValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementLineValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementVolumeInitialStrainValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementVolumeTemperatureVariationValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementVolumeValue;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.loads.PointLoad;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a distributed load.<br>
 * It may be a constant distributed load, a trapezoidal distributed load or a triangular distributed load.
 * @author Flavio Fonseca, Roque Pitangueira, Guilherme Botelho
 * @since September 2003, modified May 2015
 */
public abstract class ElementLoad implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * An ArrayList containing the multiple PointLoads which form this ElementLoad.
   */
  private final ArrayList<PointLoad> pointLoads;

  /** An function that describe the variation of this ElementLoad. */
  private Shape function;

  /**
   * Constructs a new ElementLoad.
   */
  public ElementLoad() {
    pointLoads = new ArrayList<PointLoad>();
  }

  /**
   * Constructs a new ElementLoad as a copy of the given one.
   * @param el the ElementLoad to be copied
   */
  public ElementLoad(ElementLoad el) {
    pointLoads = new ArrayList<PointLoad>();
    ArrayList<PointLoad> points = el.getPointLoadsList();
    ListIterator<PointLoad> pls = points.listIterator();
    while (pls.hasNext()) {
      PointLoad pl = new PointLoad(pls.next());
      pointLoads.add(pl);
    }
  }
  
  /**
   * Used in the asymptotic problem (local problem)
   * @author Gabriela Fonseca
   * @param points
   */
  public ElementLoad(ArrayList<PointLoad> points) {
    pointLoads = new ArrayList<PointLoad>();
    ListIterator<PointLoad> pls = points.listIterator();
    while (pls.hasNext()) {
      PointLoad pl = new PointLoad(pls.next());
      pointLoads.add(pl);
    }
  }

  /**
   * Returns the number of loads of this ElementLoad.
   * @return The number of loads of this ElementLoad.
   */
  public int getNumberOfLoads() {
    return (pointLoads.size());
  }

  /**
   * Returns the list of PointLoads of this ElementLoad.
   * @return The list of PointLoads of this ElementLoad.
   */
  public ArrayList<PointLoad> getPointLoadsList() {
    return (pointLoads);
  }

  /**
   * Adds a PointLoad to this ElementLoad.
   * @param a The PointLoad to be added.
   */
  public void add(PointLoad a) {
    pointLoads.add(a);
  }

  /**
   * Scales the load value of this PointLoad.
   * @param factor The scaling factor.
   */
  public void scale(double factor) {
    ListIterator<PointLoad> pls = pointLoads.listIterator();
    while (pls.hasNext()) {
      PointLoad pl = pls.next();
      pl.scale(factor);
    }
  }

  /**
   * Returns the function that describes the variation of this ElementLoad.
   * @return the function that describes the variation of this ElementLoad
   */
  public Shape getShape() {
    return function;
  }

  /**
   * Sets the function that describes the variation of this ElementLoad.
   * @param shape the function to set
   */
  protected void setShape(Shape shape) {
    this.function = shape;
  }

  /**
   * Sets the function that describes the variation of this ElementLoad.
   */
  public abstract void initShape();

  /**
   * A method to transform this ElementLoad to a respective ElementValue, returning a new ElementValue.
   * @return The ElementValue just created.
   */
  public ElementValue toElementValue() {
    ElementValue elmValue = null;
    if (this instanceof ElementLineLoad) {
      elmValue = new ElementLineValue(this);
    }
    if (this instanceof ElementLineInitialStrainLoad) {
      elmValue = new ElementLineInitialStrainValue(this);
    }
    if (this instanceof ElementLineTemperatureVariationLoad) {
      elmValue = new ElementLineTemperatureVariationValue(this);
    }
    if (this instanceof ElementAreaLoad) {
      elmValue = new ElementAreaValue(this);
    }
    if (this instanceof ElementAreaInitialStrainLoad) {
      elmValue = new ElementAreaInitialStrainValue(this);
    }
    if (this instanceof ElementAreaTemperatureVariationLoad) {
      elmValue = new ElementAreaTemperatureVariationValue(this);
    }
    if (this instanceof ElementVolumeLoad) {
      elmValue = new ElementVolumeValue(this);
    }
    if (this instanceof ElementVolumeInitialStrainLoad) {
      elmValue = new ElementVolumeInitialStrainValue(this);
    }
    if (this instanceof ElementVolumeTemperatureVariationLoad) {
      elmValue = new ElementVolumeTemperatureVariationValue(this);
    }
    return elmValue;
  }

  public Shape getFunction() {
    return function;
  }

  public void setFunction(Shape function) {
    this.function = function;
  }



}