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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.InitialEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.values.PointValue;

/**
 * A class representing a set of values for a meshfree model. Different 
 * maps are used to represent values defined on points, lines, areas and 
 * volumes. The first group of maps defines values applied directly to 
 * integration domains. The other group instead defines values that 
 * are not yet refereed to a peculiar integration domain. 
 * 
 * <p>The latter is 
 * supposed to be used to store in the model certain values (loads and 
 * restraints) defined over its geometry, when the nodes distribution 
 * and the integration domains are not defined yet. These informations 
 * should be used by a proper data manager, which must apply them to the 
 * integration domains or to the nodes of the model. Thus, once processed, 
 * these information should be stored using the first group of maps.
 * 
 * @author Lapo Gori
 * @since march 2017
 *
 */
public class MeshfreeValues implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * The label of this set of values.
   */
  private String label;
  
  /**
   * A set of point values assigned to the nodes.
   */
  private HashMap<Node, PointValues> nodalValues;

  /**
   * A set of point values.
   */
  private HashMap<String, ArrayList<PointValue>> pointValues;
  
  /**
   * A set of line values.
   */
  private HashMap<String, ArrayList<ElementValue>> lineValues;
  
  /**
   * A set of area values.
   */
  private HashMap<String, ArrayList<ElementValue>> areaValues;
  
  /**
   * A set of volume values.
   */
  private HashMap<String, ArrayList<ElementValue>> volumeValues;
  
  
  
  /**
   * Constructs the set of values.
   */
  public MeshfreeValues() {
    this.nodalValues = new HashMap<Node, PointValues>();
    
    this.pointValues = new HashMap<String, ArrayList<PointValue>>();
    this.lineValues = new HashMap<String, ArrayList<ElementValue>>();
    this.areaValues = new HashMap<String, ArrayList<ElementValue>>();
    this.volumeValues = new HashMap<String, ArrayList<ElementValue>>();
  }



  /**
   * Returns the map of nodal values.
   * @return the map of nodal values
   */
  public HashMap<Node, PointValues> getNodalValues() {
    return nodalValues;
  }
  
  /**
   * Returns the point values associated to the informed node.
   * @param key the node
   * @return the point values associated to the node
   */
  public PointValues getNodalValues(Node key) {
    return this.nodalValues.get(key);
  }

  /**
   * Set the map of nodal values.
   * @param nodalValues the map of nodal values to set
   */
  public void setNodalValues(HashMap<Node, PointValues> nodalValues) {
    this.nodalValues = nodalValues;
  }
  
  /**
   * Set the point values of a specific node.
   * @param key the node
   * @param pv the point values to set
   */
  public void setNodalValues(Node key, PointValues pv) {
    this.nodalValues.put(key, pv);
  }
  
  /**
   * Returns true if the map nodalValues contains 
   * the informed key; false otherwise.
   * @param key the key to check
   * @return true if the map contains the key, false otherwise
   */
  public boolean nodalValuesContainsKey(Node key) {
    return this.nodalValues.containsKey(key);
  }
  
  /*
   * Getters and setters of the map pointValues
   */
  
  /**
   * Returns the map of the point values.
   * @return the maps of point values
   */
  public HashMap<String, ArrayList<PointValue>> getPointValues() {
    return this.pointValues;
  }

  /**
   * Returns the list of point values associated to the 
   * informed key.
   * @param key the key
   * @return the list of point values
   */
  public ArrayList<PointValue> getPointValue(String key) {
    return this.pointValues.get(key);
  }
  
  /**
   * Set the map of the point values associated to the 
   * informed key.
   * @param map the map of point values to set
   */
  public void setPointValues(HashMap<String, ArrayList<PointValue>> map) {
    this.pointValues = map;
  }
  
  /**
   * Set a list of point values in the correspondent map, 
   * at the informed key.
   * @param key the key
   * @param obj the list to set
   */
  public void setPointValue(String key, ArrayList<PointValue> obj) {
    this.pointValues.put(key, obj);
  }
  
  /**
   * Add the informed point value to the list associated to 
   * the informed key, where the list belong to the map of 
   * the point values.
   * @param key the key
   * @param obj the point value to be added to the list
   */
  public void addPointValue(String key, PointValue obj) {
    ArrayList<PointValue> list;
    if (this.pointValues.containsKey(key)) {
      list = this.pointValues.get(key);
    } else {
      list = new ArrayList<PointValue>();
    }
    list.add(obj);
    this.pointValues.put(key, list);
  }
  
  /*
   * Getters and setters of the map lineValues
   */
  
  /**
   * Returns the map of the line values.
   * @return the maps of point values
   */
  public HashMap<String, ArrayList<ElementValue>> getLineValues() {
    return this.lineValues;
  }

  /**
   * Returns the list of line values associated to the 
   * informed key.
   * @param key the key
   * @return the list of line values
   */
  public ArrayList<ElementValue> getLineValue(String key) {
    return this.lineValues.get(key);
  }
  
  /**
   * Set the map of the line values associated to the 
   * informed key.
   * @param map the map of line values to set
   */
  public void setLineValues(HashMap<String, ArrayList<ElementValue>> map) {
    this.lineValues = map;
  }
  
  /**
   * Set a list of line values in the correspondent map, 
   * at the informed key.
   * @param key the key
   * @param obj the list to set
   */
  public void setLineValue(String key, ArrayList<ElementValue> obj) {
    this.lineValues.put(key, obj);
  }
  
  /**
   * Add the informed line value to the list associated to 
   * the informed key, where the list belong to the map of 
   * the line values.
   * @param key the key
   * @param obj the line value to be added to the list
   */
  public void addLineValue(String key, ElementValue obj) {
    ArrayList<ElementValue> list;
    if (this.lineValues.containsKey(key)) {
      list = this.lineValues.get(key);
    } else {
      list = new ArrayList<ElementValue>();
    }
    list.add(obj);
    this.lineValues.put(key, list);
  }
  
  /*
   * Getters and setters of the map areaValues
   */
  
  /**
   * Returns the map of the area values.
   * @return the maps of area values
   */
  public HashMap<String, ArrayList<ElementValue>> getAreaValues() {
    return this.areaValues;
  }

  /**
   * Returns the list of area values associated to the 
   * informed key.
   * @param key the key
   * @return the list of area values
   */
  public ArrayList<ElementValue> getAreaValue(String key) {
    return this.areaValues.get(key);
  }
  
  /**
   * Set the map of the area values associated to the 
   * informed key.
   * @param map the map of area values to set
   */
  public void setAreaValues(HashMap<String, ArrayList<ElementValue>> map) {
    this.areaValues = map;
  }
  
  /**
   * Set a list of area values in the correspondent map, 
   * at the informed key.
   * @param key the key
   * @param obj the list to set
   */
  public void setAreaValue(String key, ArrayList<ElementValue> obj) {
    this.areaValues.put(key, obj);
  }
  
  /**
   * Add the informed area value to the list associated to 
   * the informed key, where the list belong to the map of 
   * the area values.
   * @param key the key
   * @param obj the area value to be added to the list
   */
  public void addAreaValue(String key, ElementValue obj) {
    ArrayList<ElementValue> list;
    if (this.areaValues.containsKey(key)) {
      list = this.areaValues.get(key);
    } else {
      list = new ArrayList<ElementValue>();
    }
    list.add(obj);
    this.areaValues.put(key, list);
  }
  
  /*
   * Getters and setters of the map volumeValues
   */
  
  /**
   * Returns the map of the volume values.
   * @return the maps of volume values
   */
  public HashMap<String, ArrayList<ElementValue>> getVolumeValues() {
    return this.volumeValues;
  }

  /**
   * Returns the list of volume values associated to the 
   * informed key.
   * @param key the key
   * @return the list of volume values
   */
  public ArrayList<ElementValue> getVolumeValue(String key) {
    return this.volumeValues.get(key);
  }
  
  /**
   * Set the map of the volume values associated to the 
   * informed key.
   * @param map the map of volume values to set
   */
  public void setVolumeValues(HashMap<String, ArrayList<ElementValue>> map) {
    this.volumeValues = map;
  }
  
  /**
   * Set a list of volume values in the correspondent map, 
   * at the informed key.
   * @param key the key
   * @param obj the list to set
   */
  public void setVolumeValue(String key, ArrayList<ElementValue> obj) {
    this.volumeValues.put(key, obj);
  }
  
  /**
   * Add the informed volume value to the list associated to 
   * the informed key, where the list belong to the map of 
   * the volume values.
   * @param key the key
   * @param obj the volume value to be added to the list
   */
  public void addVolumeValue(String key, ElementValue obj) {
    ArrayList<ElementValue> list;
    if (this.volumeValues.containsKey(key)) {
      list = this.volumeValues.get(key);
    } else {
      list = new ArrayList<ElementValue>();
    }
    list.add(obj);
    this.volumeValues.put(key, list);
  }
  
  
  
  
  

  
  
}
