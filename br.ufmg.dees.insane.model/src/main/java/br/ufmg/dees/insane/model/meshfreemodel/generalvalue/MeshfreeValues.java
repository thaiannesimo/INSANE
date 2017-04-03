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
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.values.PointValue;

/**
 * A class representing a set of values for a meshfree model. A map 
 * is used to store the nodal values, while other values defined in the 
 * domain are stored in proper lists, each one referring to a peculiar 
 * kind of value.
 * 
 * @author Lapo Gori
 * @since march 2017
 *
 */
public class MeshfreeValues implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * The label of this set of values. Corresponds to the label 
   * set for a Loading or for a GeneralRestraint in the XML 
   * input file.
   */
  private String label;
  
  /**
   * A set of point values assigned to the nodes.
   */
  private HashMap<Node, PointValues> nodalValues;

  /**
   * A set of point values.
   */
  private ArrayList<PointValue> pointValues;
  
  /**
   * A set of line values.
   */
  private ArrayList<ElementValue> lineValues;
  
  /**
   * A set of area values.
   */
  private ArrayList<ElementValue> areaValues;
  
  /**
   * A set of volume values.
   */
  private ArrayList<ElementValue> volumeValues;
  
  /**
   * Constructs the set of values.
   */
  public MeshfreeValues() {
    this.nodalValues = new HashMap<Node, PointValues>();
    
    this.pointValues = new ArrayList<PointValue>();
    this.lineValues = new ArrayList<ElementValue>();
    this.areaValues = new ArrayList<ElementValue>();
    this.volumeValues = new ArrayList<ElementValue>();
  }

  /**
   * Returns the label of this set of values.
   * @return the label of this set of values
   */
  public String getLabel() {
    return label;
  }

  /**
   * Set the label of this set of values.
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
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

  /**
   * Returns the list of point values.
   * @return the list of point values
   */
  public ArrayList<PointValue> getPointValues() {
    return pointValues;
  }

  /**
   * Set the list of point values.
   * @param pointValues the list of point values to set
   */
  public void setPointValues(ArrayList<PointValue> pointValues) {
    this.pointValues = pointValues;
  }

  /**
   * Add a point value to the list.
   * @param pv the point values to add
   */
  public void addPointValue(PointValue pv) {
    this.pointValues.add(pv);
  }
  
  /**
   * Returns the list of line values.
   * @return the list of line values
   */
  public ArrayList<ElementValue> getLineValues() {
    return lineValues;
  }

  /**
   * Set the list of line values.
   * @param lineValues the list of line values to set
   */
  public void setLineValues(ArrayList<ElementValue> lineValues) {
    this.lineValues = lineValues;
  }

  /**
   * Add a line value to the list.
   * @param lineV the line value to be added to the list
   */
  public void addLineValue(ElementValue lineV) {
    this.lineValues.add(lineV);
  }
  
  /**
   * Returns the list of area values.
   * @return the list of area values
   */
  public ArrayList<ElementValue> getAreaValues() {
    return areaValues;
  }
  
  /**
   * Set the list of area values.
   * @param areaValues the list of area values to set
   */
  public void setAreaValues(ArrayList<ElementValue> areaValues) {
    this.areaValues = areaValues;
  }

  /**
   * Add an area value to the list.
   * @param areaV the area value to be added to the list
   */
  public void addAreaValue(ElementValue areaV) {
    this.areaValues.add(areaV);
  }
  
  /**
   * Returns the list of volume values.
   * @return the list of volume values
   */
  public ArrayList<ElementValue> getVolumeValues() {
    return volumeValues;
  }

  /**
   * Set the list of volume values.
   * @param volumeValues the list of volume values to set
   */
  public void setVolumeValues(ArrayList<ElementValue> volumeValues) {
    this.volumeValues = volumeValues;
  }
  
  /**
   * Add a volume value to the list.
   * @param volumeV the volume value to be added to the list
   */
  public void addVolumeValues(ElementValue volumeV) {
    this.volumeValues.add(volumeV);
  }
}
