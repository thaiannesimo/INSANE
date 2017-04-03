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

package br.ufmg.dees.insane.model.meshfreemodel.generalvalue;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.values.PointValue;

/**
 * A class representing a generic value in a domain. 
 * @author Lapo Gori
 * @since april 2017
 */
public class DomainValue {
  
  /**
   * The label of this domain value.
   */
  private String id;
  
  /**
   * The nature of this domain value, to be selected from the 
   * string below.
   */
  private String nature;
  
  /**
   * A point value representing this domain value.
   */
  private PointValue pointValue;
  
  /**
   * A list of point values defining this domain value.
   */
  private ArrayList<PointValue> value;
  
  /**
   * A shape function describing the variation of this value in the domain.
   */
  private Shape shape;
  
  /**
   * A key representing a point dual variable.
   */
  private static final String POINT_DUAL_VARIABLE = "POINT_DUAL_VARIABLE";
  
  /**
   * A key representing a line dual variable.
   */
  private static final String LINE_DUAL_VARIABLE = "LINE_DUAL_VARIABLE";
  
  /**
   * A key representing an area dual variable.
   */
  private static final String AREA_DUAL_VARIABLE = "AREA_DUAL_VARIABLE";
  
  /**
   * A key representing a volume dual variable.
   */
  private static final String VOLUME_DUAL_VARIABLE = "VOLUME_DUAL_VARIABLE";
  
  /**
   * A key representing a line initial internal variable.
   */
  private static final String LINE_INITIAL_INTERNAL_VARIABLE = "LINE_INITIAL_INTERNAL_VARIABLE";
  
  /**
   * A key representing an area initial internal variable. 
   */
  private static final String AREA_INITIAL_INTERNAL_VARIABLE = "AREA_INITIAL_INTERNAL_VARIABLE";
  
  /**
   * A key representing a volume initial internal variable.
   */
  private static final String VOLUME_INITIAL_INTERNAL_VARIABLE = "VOLUME_INITIAL_INTERNAL_VARIABLE";
  
  /**
   * A key representing a temperature variation on a line.
   */
  private static final String LINE_TEMPERATURE_VARIATION = "LINE_TEMPERATURE_VARIATION";
  
  /**
   * A key representing a temperature variation on an area.
   */
  private static final String AREA_TEMPERATURE_VARIATION = "AREA_TEMPERATURE_VARIATION";
  
  /**
   * A key representing a temperature variation in a volume.
   */
  private static final String VOLUME_TEMPERATURE_VARIATION = "VOLUME_TEMPERATURE_VARIATION";
  
  /**
   * A key representing a restraint on a point.
   */
  private static final String POINT_RESTRAINT = "POINT_RESTRAINT";
  
  /**
   * A key representing a restraint on a line.
   */
  private static final String LINE_RESTRAINT = "LINE_RESTRAINT";
  
  /**
   * A key representing a restraint on an area.
   */
  private static final String AREA_RESTRAINT = "AREA_RESTRAINT";
  
  /**
   * A key representing a restraint on a volume.
   */
  private static final String VOLUME_RESTRAINT = "VOLUME_RESTRAINT";
  
  /**
   * Construct an empty domain value. 
   */
  public DomainValue() {
    this.value = new ArrayList<PointValue>();
  }
  
  /**
   * Construct a domain value and set its nature.
   * @param nature the nature of this domain value
   */
  public DomainValue(String nature) {
    this.nature = nature;
    this.value = new ArrayList<PointValue>();
  }
  
  /**
   * Construct a domain value and set its id 
   * and nature. 
   * @param id the id of this domain value
   * @param nature the nature of this domain value
   */
  public DomainValue(String id, String nature) {
    this.id = id;
    this.nature = nature;
    this.value = new ArrayList<PointValue>();
  }
  
  /**
   * Construct a domain value and set its attributes.
   * @param id the id of this domain value
   * @param nature the nature of this domain value
   * @param value the value of this domain value
   * @param shape the shape of this domain value
   */
  public DomainValue(String id, String nature, ArrayList<PointValue> value, Shape shape) {
    this.id = id;
    this.nature = nature;
    this.value = value;
    this.shape = shape;
  }

  /**
   * Returns the id of this domain value.
   * @return the id of this domain value
   */
  public String getId() {
    return id;
  }

  /**
   * Set the id of this domain value.
   * @param id the id to set
   */
  public void setId(String id) {
    this.id = id;
  }

  /**
   * Returns the nature of this domain value.
   * @return the nature of this domain value
   */
  public String getNature() {
    return nature;
  }

  /**
   * Set the nature of this domain value.
   * @param nature the nature to set
   */
  public void setNature(String nature) {
    this.nature = nature;
  }

  /**
   * Returns the point value defining this domain value.
   * @return the point value defining this domain value
   */
  public PointValue getPointValue() {
    return pointValue;
  }

  /**
   * Set the point value defining this domain value.
   * @param pointValue the point value to set
   */
  public void setPointValue(PointValue pointValue) {
    this.pointValue = pointValue;
  }

  /**
   * Return the list of point values defining this domain value.
   * @return the list of point values
   */
  public ArrayList<PointValue> getValue() {
    return value;
  }

  /**
   * Set the list of point values defining this domain value.
   * @param value the list of point values to set
   */
  public void setValue(ArrayList<PointValue> value) {
    this.value = value;
  }
  
  /**
   * Add a point value to the list of point values defining 
   * this domain value.
   * @param value the point value to be added to the list
   */
  public void addValue(PointValue value) {
    this.value.add(value);
  }

  /**
   * Returns the shape defining this domain value.
   * @return the shape defining this domain value
   */
  public Shape getShape() {
    return shape;
  }

  /**
   * Set the shape defining this domain value.
   * @param shape the shape to set
   */
  public void setShape(Shape shape) {
    this.shape = shape;
  }
}
