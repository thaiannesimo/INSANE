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

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing a generic value on the domain.
 * 
 * @author Debora Cordeiro, Roque Pitangueira
 * @since 19/10/2009, modified on july 2017 by Lapo Gori
 */
public class DomainValue implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * The label identifying this value.
   */
  private String id;
  
  /**
   * The list of point values defining this value.
   */
  private ArrayList<PointValue> list = new ArrayList<>();
  
  /**
   * The nature of this value.
   */
  private String nature;

  /**
   * Default empty constructore.
   */
  public DomainValue() {
    super();
  }

  /**
   * Construct a domain value and set its values list.
   * @param list the values list
   */
  public DomainValue(ArrayList<PointValue> list) {
    super();
    this.list = list;
  }

  /**
   * Returns the list of point values.
   * @return the list of point values
   */
  public ArrayList<PointValue> getList() {
    return list;
  }

  /**
   * Sets the list of point values.
   * @param list the list to set
   */
  public void setList(ArrayList<PointValue> list) {
    this.list = list;
  }
  
  /**
   * Add the informed point value to the list.
   * @param pv a point value
   */
  public void addPointValue(PointValue pv) {
    this.list.add(pv);
  }

  /**
   * Returns the id.
   * @return the id
   */
  public String getId() {
    return id;
  }

  /**
   * Sets the id.
   * @param id the id to set
   */
  public void setId(String id) {
    this.id = id;
  }
  
  /**
   * Return the nature of this value.
   * @return the nature of this value
   */
  public String getNature() {
    return nature;
  }

  /**
   * Set the nature of this value.
   * @param nature the nature to set
   */
  public void setNature(String nature) {
    this.nature = nature;
  }
  
}
