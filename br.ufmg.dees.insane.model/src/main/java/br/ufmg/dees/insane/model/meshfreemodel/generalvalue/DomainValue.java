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

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;

/**
 * A class representing a generic value in a domain. 
 * @author Lapo Gori
 * @since april 2017
 */
public abstract class DomainValue {
  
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
   * A shape function describing the variation of this value in the domain.
   */
  private Shape shape;
  
  /**
   * A key representing a dual variable.
   */
  public static final String DUAL_VARIABLE = "DUAL_VARIABLE";
  
  /**
   * A key representing a point dual variable.
   */
  public static final String POINT_DUAL_VARIABLE = "POINT_DUAL_VARIABLE";
  
  /**
   * A key representing a line dual variable.
   */
  public static final String LINE_DUAL_VARIABLE = "LINE_DUAL_VARIABLE";
  
  /**
   * A key representing an area dual variable.
   */
  public static final String AREA_DUAL_VARIABLE = "AREA_DUAL_VARIABLE";
  
  /**
   * A key representing a volume dual variable.
   */
  public static final String VOLUME_DUAL_VARIABLE = "VOLUME_DUAL_VARIABLE";
  
  /**
   * A key representing an initial internal variable.
   */
  public static final String INITIAL_INTERNAL_VARIABLE = "INITIAL_INTERNAL_VARIABLE";
  
  /**
   * A key representing a line initial internal variable.
   */
  public static final String LINE_INITIAL_INTERNAL_VARIABLE = "LINE_INITIAL_INTERNAL_VARIABLE";
  
  /**
   * A key representing an area initial internal variable. 
   */
  public static final String AREA_INITIAL_INTERNAL_VARIABLE = "AREA_INITIAL_INTERNAL_VARIABLE";
  
  /**
   * A key representing a volume initial internal variable.
   */
  public static final String VOLUME_INITIAL_INTERNAL_VARIABLE = "VOLUME_INITIAL_INTERNAL_VARIABLE";
  
  /**
   * A key representing a temperature variation.
   */
  public static final String TEMPERATURE_VARIATION = "TEMPERATURE_VARIATION";
  
  /**
   * A key representing a temperature variation on a line.
   */
  public static final String LINE_TEMPERATURE_VARIATION = "LINE_TEMPERATURE_VARIATION";
  
  /**
   * A key representing a temperature variation on an area.
   */
  public static final String AREA_TEMPERATURE_VARIATION = "AREA_TEMPERATURE_VARIATION";
  
  /**
   * A key representing a temperature variation in a volume.
   */
  public static final String VOLUME_TEMPERATURE_VARIATION = "VOLUME_TEMPERATURE_VARIATION";
  
  /**
   * A key representing a restraint on a point.
   */
  public static final String POINT_RESTRAINT = "POINT_RESTRAINT";
  
  /**
   * A key representing a restraint on a line.
   */
  public static final String LINE_RESTRAINT = "LINE_RESTRAINT";
  
  /**
   * A key representing a restraint on an area.
   */
  public static final String AREA_RESTRAINT = "AREA_RESTRAINT";
  
  /**
   * A key representing a restraint on a volume.
   */
  public static final String VOLUME_RESTRAINT = "VOLUME_RESTRAINT";
  
  /**
   * Construct an empty domain value. 
   */
  public DomainValue() {
  }
  
  /**
   * Construct a domain value and set its nature.
   * @param nature the nature of this domain value
   */
  public DomainValue(String nature) {
    this.nature = nature;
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
   * @return the shape
   */
  public Shape getShape() {
    return shape;
  }

  /**
   * @param shape the shape to set
   */
  public void setShape(Shape shape) {
    this.shape = shape;
  }

  /**
   * Init this domain value.
   * @param dominion the dominion of the domain analysis model where the value lies.
   */
  public abstract void init(int dominion);
  
  /**
   * Returns the integration points associated to this domain value.
   * @return
   */
  public abstract ArrayList<Degeneration> getIntegrationPoints();

}
