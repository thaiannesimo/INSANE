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

package br.ufmg.dees.insane.geometry.halfedgedatastructure;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;

/**
 * This class represents a planar subdivision of a half-edge data structure.
 * 
 * @author Samuel Penna, Roque Pitangueira, Carlos Belem
 * @since august 2005
 */
public class Solid implements Serializable {

  private static final long serialVersionUID = 1L;
  private LinkedList<Face> facesList = new LinkedList<Face>();
  private LinkedList<Edge> edgesList = new LinkedList<Edge>();
  private LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
  private LinkedList<Vertex> ctrlPtsList = new LinkedList<Vertex>();

  private HashMap<String, Object> values;
  private ArrayList<String> keys;

  private String id;

  /**
   * The constructor of this class.
   */
  public Solid() {
    this.values = new HashMap<String, Object>();
    this.keys = new ArrayList<String>();
  }

  /**
   * The constructor of this class.
   * 
   * @param id The planar subdivison identification.
   */
  public Solid(String id) {
    this.id = id;
    this.values = new HashMap<String, Object>();
    this.keys = new ArrayList<String>();
  }

  /**
   * getEdgesList.
   * @return Returns the edgeList.
   */
  public LinkedList<Edge> getEdgesList() {
    return edgesList;
  }

  /**
   * setEdgeList.
   * @param edgeList The edgeList to set.
   */
  public void setEdgeList(LinkedList<Edge> edgeList) {
    this.edgesList = edgeList;
  }

  /**
   * getId.
   * @return Returns the id.
   */
  public String getId() {
    return id;
  }

  /**
   * setId.
   * @param id The id to set.
   */
  public void setId(String id) {
    this.id = id;
  }

  /**
   * Returns a value of this face.
   * 
   * @param key The key of the value.
   * @return The face value.
   */
  public Object getValue(String key) {
    return this.values.get(key);
  }

  /**
   * The method set a value at a key of the face values.
   * 
   * @param key The key of the value.
   * @param value The value.
   */
  public void setValue(String key, Object value) {
    if (!this.keys.contains(key)) {
      this.keys.add(key);
    }
    this.values.put(key, value);
  }

  /**
   * Returns true if the node has the point values for the key.
   * 
   * @param key The key of the point values.
   * @return True if the node has the point values for the key.
   */
  public boolean valuesContainsKey(String key) {
    return this.values.containsKey(key);
  }

  /**
   * The method return the values.
   * 
   * @return Returns The values.
   */
  public HashMap<String, Object> getValues() {
    return this.values;
  }

  /**
   * Returns the keys of this face.
   * 
   * @return The keys of this face.
   */
  public ArrayList<String> getKeys() {
    return keys;
  }

  /**
   * setKeys.
   * @param keys The keys to set.
   */
  public void setKeys(ArrayList<String> keys) {
    this.keys = keys;
  }

  /**
   * The method sets the HashMap.
   * 
   * @param values the values to set
   */
  public void setValues(HashMap<String, Object> values) {
    this.values = values;
  }

  /**
   * getVerticesList.
   * @return Returns the vertexList.
   */
  public LinkedList<Vertex> getVerticesList() {
    return verticesList;
  }

  /**
   * setVertexList.
   * @param vertexList The vertexList to set.
   */
  public void setVertexList(LinkedList<Vertex> vertexList) {
    this.verticesList = vertexList;
  }

  /**
   * Return the ctrlPtsList.
   * 
   * @return the ctrlPtsList
   */
  public LinkedList<Vertex> getCtrlPtsList() {
    return ctrlPtsList;
  }

  /**
   * Sets CtrlPtsList.
   * @param ctrlPtsList the ctrlPtsList to set
   */
  public void setCtrlPtsList(LinkedList<Vertex> ctrlPtsList) {
    this.ctrlPtsList = ctrlPtsList;
  }

  /**
   * getFacesList.
   * @return Returns the faceList.
   */
  public LinkedList<Face> getFacesList() {
    return facesList;
  }

  /**
   * setFacesList.
   * @param facesList The faceList to set.
   */
  public void setFacesList(LinkedList<Face> facesList) {
    this.facesList = facesList;
  }

}