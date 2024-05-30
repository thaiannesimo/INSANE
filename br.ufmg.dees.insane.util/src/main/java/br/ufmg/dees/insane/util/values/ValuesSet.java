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

import br.ufmg.dees.insane.util.map.IHashMap;

import java.util.ArrayList;

/**
 * A class representing a set of values.
 * @author Lapo Gori
 * @since july 2017
 *
 */
public class ValuesSet {
  
  /**
   * A label identifying this set of values. In case of a loading, 
   * this attribute should be the loading label.
   */
  private String label;

  /**
   * A set of point values.
   */
  private ArrayList<DomainPointValue> pointValues;
  
  /**
   * A set of point values defined on geometrical vertices. Each entry 
   * is represented by the label of a vertex and by the object 
   * DomainPointValue associated to this vertex.
   */
  private IHashMap<String, DomainPointValue> vertexValues;
  
  /**
   * A set of line values.
   */
  private ArrayList<DomainLineValue> lineValues;
  
  /**
   * A line value defined on an edge of the geometrical structure. Each entry 
   * is represented by the label of the restraint and by a map containing the 
   * value of this restraint.
   */
  private IHashMap<String, IHashMap<String, Object>> edgeValues;
  
  /**
   * A set of area values.
   */
  private ArrayList<DomainAreaValue> areaValues;
  
  /**
   * A set of volume values.
   */
  private ArrayList<DomainVolumeValue> volumeValues;

  /**
   * Default empty constructor.
   */
  public ValuesSet() {
    this.pointValues = new ArrayList<>();
    this.lineValues = new ArrayList<>();
    this.areaValues = new ArrayList<>();
    this.volumeValues = new ArrayList<>();
    this.vertexValues = new IHashMap<>();
    this.edgeValues = new IHashMap<>();
  }

  /**
   * Return the label of this set of values.
   * @return the label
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
   * Return the list of point values of this set of values.
   * @return the list of point values
   */
  public ArrayList<DomainPointValue> getPointValues() {
    return pointValues;
  }

  /**
   * Set the list of point values.
   * @param pointValues the list point values to set
   */
  public void setPointValues(ArrayList<DomainPointValue> pointValues) {
    this.pointValues = pointValues;
  }
  
  /**
   * Add a point value to the point values list.
   * @param pv a point value
   */
  public void addPointValue(DomainPointValue pv) {
    this.pointValues.add(pv);
  }

  /**
   * Return the point values associated to vertices.
   * @return the vertex values
   */
  public IHashMap<String, DomainPointValue> getVertexValues() {
    return vertexValues;
  }

  /**
   * Set the point values associated to vertices.
   * @param vertexValues the vertex values to set
   */
  public void setVertexValues(IHashMap<String, DomainPointValue> vertexValues) {
    this.vertexValues = vertexValues;
  }
  
  /**
   * Add a vertex value to the list.
   * @param key the label of the vertex
   * @param vertexValue the value associated to the vertex
   */
  public void addVertexValue(String key, DomainPointValue vertexValue) {
    this.vertexValues.put(key, vertexValue);
  }

  /**
   * Return the list of line values.
   * @return the list of line values
   */
  public ArrayList<DomainLineValue> getLineValues() {
    return lineValues;
  }

  /**
   * Set the list of line values.
   * @param lineValues the list of line values to set
   */
  public void setLineValues(ArrayList<DomainLineValue> lineValues) {
    this.lineValues = lineValues;
  }

  /**
   * Add a line value to the line values list.
   * @param dlv a line value
   */
  public void addLineValue(DomainLineValue dlv) {
    this.lineValues.add(dlv);
  }
  
  /**
   * Return the map of edge values.
   * @return the map of edge values
   */
  public IHashMap<String, IHashMap<String, Object>> getEdgeValues() {
    return edgeValues;
  }
  
  /**
   * Return the edge value corresponding to the informed key.
   * @param key a key
   * @return the edge value corresponding to the key
   */
  public IHashMap<String, Object> getEdgeValue(String key) {
    return this.edgeValues.get(key);
  }

  /**
   * Set the edge values map.
   * @param edgeValues the edge values map to set
   */
  public void setEdgeValues(IHashMap<String, IHashMap<String, Object>> edgeValues) {
    this.edgeValues = edgeValues;
  }
  
  /**
   * Add an edge value to the map.
   * @param valueLabel the label of the value 
   * @param edgeValue the edge value
   */
  public void addEdgeValue(String valueLabel, IHashMap<String, Object> edgeValue) {
    this.edgeValues.put(valueLabel, edgeValue);
  }
  
  /**
   * Add an edge value to the map with the informed parameters.
   * @param valueLb the value label
   * @param edgeLb the edge label
   * @param verticesLabels the label of the vertices in a single string as "v1 v2 v3 ..."
   * @param value the domain line value
   */
  public void addEdgeValue(String valueLb, String edgeLb, String verticesLabels, DomainLineValue value) {
    //Auxiliary map containing the parameters of the edge value
    IHashMap<String, Object> aux = new IHashMap<>();
    aux.put("EdgeLabel", edgeLb);
    aux.put("VerticesLabels", verticesLabels);
    aux.put("DomainLineValue", value);
    
    this.edgeValues.put(valueLb, aux);
  }

  /**
   * Return the list of area values.
   * @return the list of area values
   */
  public ArrayList<DomainAreaValue> getAreaValues() {
    return areaValues;
  }

  /**
   * Set the list of area values.
   * @param areaValues the list of area values to set
   */
  public void setAreaValues(ArrayList<DomainAreaValue> areaValues) {
    this.areaValues = areaValues;
  }
  
  /**
   * Add an area value to the area values list.
   * @param dav an area value
   */
  public void addAreaValue(DomainAreaValue dav) {
    this.areaValues.add(dav);
  }

  /**
   * Return the list of volume values.
   * @return the list of volume values
   */
  public ArrayList<DomainVolumeValue> getVolumeValues() {
    return volumeValues;
  }

  /**
   * Set the list of volume values.
   * @param volumeValues the list of volume values to set
   */
  public void setVolumeValues(ArrayList<DomainVolumeValue> volumeValues) {
    this.volumeValues = volumeValues;
  }
  
  /**
   * Add a volume value to the list of volume values.
   * @param dvv a volume value
   */
  public void addVolumeValue(DomainVolumeValue dvv) {
    this.volumeValues.add(dvv);
  }

}
