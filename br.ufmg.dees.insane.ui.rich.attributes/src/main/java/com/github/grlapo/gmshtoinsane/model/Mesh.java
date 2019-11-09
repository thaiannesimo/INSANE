/**
 * 
 */

package com.github.grlapo.gmshtoinsane.model;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

/**
 * The class {@link Mesh} allows to represent a mesh of triangular elements. 
 * Its attributes are: 
 * <ul>
 *     <li>a list of vertices</li>
 *     <li> a list of edges</li>
 *     <li>a list of elements</li>
 * </ul>
 * @author Lapo Gori
 * @since october 2017
 *
 */
public class Mesh {
  
  /**
   * The set of vertices composing the mesh.
   */
  private Set<Vertex> vertices;
  
  /**
   * The set of edges composing the mesh.
   */
  private Set<Edge> edges;
  
  /**
   * The set of elements composing the mesh.
   */
  private Set<Element> elements;

  /**
   * Instantiate the class and initializes its attributes.
   */
  public Mesh() {
    
    this.vertices = new HashSet<>();
    this.edges = new HashSet<>();
    this.elements = new HashSet<>();
    
  }

  /**
   * Adds the informed vertex to the set of vertices.
   * @param vertex an instance of the class {@link Vertex}
   */
  public void addVertex(Vertex vertex) {
    this.vertices.add(vertex);
  }
  
  /**
   * Returns the vertex corresponding to the informed label.
   * @param label a {@link String} defining the label of the searched vertex
   * @return the instance of the class {@link Vertex} corresponding to the informed label
   */
  public Vertex getVertex(String label) {
    Iterator<Vertex> verticesSetIterator = this.vertices.iterator();
    while (verticesSetIterator.hasNext()) {
      Vertex vertex = verticesSetIterator.next();
      if (vertex.getLabel().equals(label)) {
        return vertex;
      }
    }
    return null;
  }
  
  /**
   * Returns the set of vertices of the mesh.
   * @return the set of vertices of the mesh vertices
   */
  public Set<Vertex> getVertices() {
    return vertices;
  }

  /**
   * Adds the informed edge to the set of edges of the mesh.
   * @param edge an instance of the class {@link Edge}
   */
  public void addEdge(Edge edge) {
    this.edges.add(edge);
  }
  
  /**
   * Returns the edge corresponding to the informed label.
   * @param label a {@link String} defining the label of the searched edge
   * @return the instance of the class {@link Edge} corresponding to the informed label
   */
  public Edge getEdge(String label) {
    Iterator<Edge> edgesSetIterator = this.edges.iterator();
    while (edgesSetIterator.hasNext()) {
      Edge edge = edgesSetIterator.next();
      if (edge.getLabel().equals(label)) {
        return edge;
      }
    }
    return null;
  }
  
  /**
   * Returns the set of edges of the mesh.
   * @return the set of edges of the mesh
   */
  public Set<Edge> getEdges() {
    return edges;
  }

  /**
   * Adds the informed element to the set of elements of the mesh.
   * @param element and instance of the class {@link Element}
   */
  public void addElement(Element element) {
    this.elements.add(element);
  }
  
  /**
   * Returns the set of elements of the mesh.
   * @return the set of elements of the mesh
   */
  public Set<Element> getElements() {
    return elements;
  }
  
}
