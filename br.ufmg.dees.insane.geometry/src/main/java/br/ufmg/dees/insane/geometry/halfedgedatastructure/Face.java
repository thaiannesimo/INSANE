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

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;
import br.ufmg.dees.insane.util.map.IHashMap;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.ListIterator;

/**
 * This class represents a face of a half-edge data structure.
 * 
 * @author Samuel Penna, Roque Pitangueira.
 * @since august 2005
 */
public class Face implements Serializable {

  private static final long serialVersionUID = 1L;

  private LinkedList<Loop> loopList = new LinkedList<Loop>();
  private HashMap<String, Object> values;
  private ArrayList<String> keys;
  private Solid solid;
  private String id;
  private LinkedList<Vertex> internalVertices = new LinkedList<Vertex>();
  private ArrayList<Face> facesVizinhas = new ArrayList<Face>();
  private ArrayList<Edge> oldEdgesVizinhas = new ArrayList<Edge>();
  private ArrayList<Edge> newEdgesVizinhas = new ArrayList<Edge>();
  private ArrayList<Edge> oldOldEdgesVizinhas = new ArrayList<Edge>();
  private IHashMap<String, Object> iValues;

  /**
   * The constructor of this class.
   */
  public Face() {
    this.values = new HashMap<String, Object>();
    this.iValues = new IHashMap<>();
    this.keys = new ArrayList<String>();
  }

  /**
   * The constructor of this class.
   * 
   * @param id The identification of this face.
   * @param loop The loop.
   */
  public Face(String id, Loop loop) {
    this.id = id;
    this.loopList.add(loop);
    loop.setFace(this);
    this.values = new HashMap<String, Object>();
    this.iValues = new IHashMap<>();
    this.keys = new ArrayList<String>();
  }

  /**
   * getPlanarSubdivision.
   * @return Returns the planarSubdivision.
   */
  public Solid getSolid() {
    return solid;
  }

  /**
   * setPlanarSubdivision.
   * @param planarSubdivision The planarSubdivision to set.
   */
  public void setSolid(Solid planarSubdivision) {
    this.solid = planarSubdivision;
  }

  /**
   * getId.
   * @return Returns the index.
   */
  public String getId() {
    return id;
  }

  /**
   * setIndex.
   * @param id The index to set.
   */
  public void setId(String id) {
    this.id = id;
  }

  /**
   * getLoopList.
   * @return Returns the loopList.
   */
  public LinkedList<Loop> getLoopList() {
    return loopList;
  }

  /**
   * setLoopList.
   * @param loopList The loopList to set.
   */
  public void setLoopList(LinkedList<Loop> loopList) {
    this.loopList = loopList;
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
   * Returns true if the face contains the vertex.
   * 
   * @param vertex The vertex
   * @return If the face contains the vertex
   */
  public boolean contains(Vertex vertex) {
    boolean contains = false;
    for (int i = 0; i < this.loopList.size(); i++) {
      for (int j = 0; j < this.loopList.get(i).getHalfEdgeList().size(); j++) {
        if (vertex.equals(this.loopList.get(i).getHalfEdgeList().get(j).getVertex())) {
          contains = true;
          break;
        }
      }
    }
    return contains;
  }

  /**
   * Returns the internalVertices.
   * @return the internalVertices
   */
  public LinkedList<Vertex> getInternalVertices() {
    return internalVertices;
  }

  public ArrayList<Face> getFacesVizinhas() {
    return facesVizinhas;
  }

  public void setFacesVizinhas(ArrayList<Face> facesVizinhas) {
    this.facesVizinhas = facesVizinhas;
  }

  public ArrayList<Edge> getOldEdgesVizinhas() {
    return oldEdgesVizinhas;
  }

  public void setOldEdgesVizinhas(ArrayList<Edge> oldEdgesVizinhas) {
    this.oldEdgesVizinhas = oldEdgesVizinhas;
  }

  public ArrayList<Edge> getNewEdgesVizinhas() {
    return newEdgesVizinhas;
  }

  public void setNewEdgesVizinhas(ArrayList<Edge> newEdgesVizinhas) {
    this.newEdgesVizinhas = newEdgesVizinhas;
  }

  public ArrayList<Edge> getOldOldEdgesVizinhas() {
    return oldOldEdgesVizinhas;
  }

  public void setOldOldEdgesVizinhas(ArrayList<Edge> oldOldEdgesVizinhas) {
    this.oldOldEdgesVizinhas = oldOldEdgesVizinhas;
  }

  /**
   * Returns the two edges of this face that are connected to the informed vertex.
   * @param vertex a vertex
   * @return the two edges connected to this vertex
   */
  public Edge[] getEdges(Vertex vertex) {

    // Initialization of the edges array
    Edge[] edges = new Edge[2];

    // Auxiliary variables
    Edge edge;
    HalfEdge halfEdge;
    int counter = 0;

    // Iteration over the loops of this face
    ListIterator<Loop> loops = this.getLoopList().listIterator();
    while (loops.hasNext()) {
      // This loop
      Loop loop = loops.next();
      // Iteration over the half-edges of this loop
      ListIterator<HalfEdge> halfEdges = loop.getHalfEdgeList().listIterator();
      while (halfEdges.hasNext()) {
        // This half-edge
        halfEdge = halfEdges.next();
        // The edge of this half-edge
        edge = halfEdge.getEdge();
        // Check if this edge contains the vertex
        if (edge.getRightHalfEdge().getVertex().isTheSame(vertex) || edge.getLeftHalfEdge().getVertex().isTheSame(vertex)) {
          edges[counter] = edge;
          counter++;
        }
      }
    }
    return edges;
  }

  /**
   * Returns the vertices associated to this face.
   * @return an {@link ArrayList} of instances of the class {@link Vertex}
   */
  public ArrayList<Vertex> getVertices() {

    ArrayList<Vertex> vertices = new ArrayList<>();

    ListIterator<Loop> loops = this.loopList.listIterator();
    while (loops.hasNext()) {
      Loop loop = loops.next();
      ListIterator<HalfEdge> halfEdges = loop.getHalfEdgeList().listIterator();
      while (halfEdges.hasNext()) {
        HalfEdge halfEdge = halfEdges.next();
        Vertex vertex = halfEdge.getVertex();
        vertices.add(vertex);
      }
    }

    return vertices;

  }

  /** 
   * Returns an instance of the class {@link IPolygon} constructed using the vertices of this face.
   * @return an instance of the class {@link IPolygon}
   */
  public IPolygon faceToPolygon() {
    ArrayList<IPoint3d> points = new ArrayList<>();
    ListIterator<Vertex> vertices = this.getVertices().listIterator();
    while (vertices.hasNext()) {
      Vertex vertex = vertices.next();
      points.add(vertex.getCoords());
    }
    return new IPolygon(points);
  }

  /**
   * Returns a value of this face.
   * 
   * @param key The key of the value.
   * @return The face value.
   */
  public Object getIValue(String key) {
    return this.iValues.get(key);
  }

  /**
   * The method set a value at a key of the face values.
   * 
   * @param key The key of the value.
   * @param value The value.
   */
  public void setIValue(String key, Object value) {
    this.iValues.put(key, value);
  }

  /**
   * The method return the values.
   * 
   * @return Returns The values.
   */
  public IHashMap<String, Object> getIValues() {
    return this.iValues;
  }  
}