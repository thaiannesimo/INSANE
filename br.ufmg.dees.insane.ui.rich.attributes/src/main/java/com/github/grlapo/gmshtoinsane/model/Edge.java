/**
 * 
 */

package com.github.grlapo.gmshtoinsane.model;

/**
 * The class {@link Edge} allows to represent a straight edge, defined by two vertices.
 * 
 * @author Lapo Gori
 * @since october 2017
 *
 */
public class Edge {
  
  /**
   * The label of the edge.
   */
  private String label;
  
  /**
   * The first vertex.
   */
  private Vertex firstVertex;
  
  /**
   * The second vertex.
   */
  private Vertex secondVertex;

  /**
   * Returns the label of the edge.
   * @return the label of the edge
   */
  public String getLabel() {
    return label;
  }
  
  /**
   * Instanciates the class {@link Edge} setting its vertices and label. 
   * The label is a combination of the labels of the informed vertices, 
   * as "labelA-labelB".
   * @param firstVertex an instance of the class {@link Vertex}
   * @param secondVertex an instance of the class {@link Vertex}
   */
  public Edge(Vertex firstVertex, Vertex secondVertex) {
    this.firstVertex = firstVertex;
    this.secondVertex = secondVertex;
    if (Integer.parseInt(firstVertex.getLabel()) < Integer.parseInt(secondVertex.getLabel())) {
      this.label = firstVertex.getLabel() + "-" + secondVertex.getLabel();
    } else if (Integer.parseInt(firstVertex.getLabel()) > Integer
        .parseInt(secondVertex.getLabel())) {
      this.label = secondVertex.getLabel() + "-" + firstVertex.getLabel();
    } else {
      throw new Error("Error during the edge label assignment");
    }
  }

  /**
   * Returns the first vertex defining the edge.
   * @return the first vertex
   */
  public Vertex getFirstVertex() {
    return firstVertex;
  }

  /**
   * Returns the second vertex defining the edge.
   * @return the second vertex
   */
  public Vertex getSecondVertex() {
    return secondVertex;
  }

  @Override
  public String toString() {
    String string = "";
    string += this.label;
    string += "\n";
    string += "First vertex: " + this.firstVertex.getLabel();
    string += "\n";
    string += "Second vertex: " + this.secondVertex.getLabel();
    return string;
  }

  @Override
  public int hashCode() {
    final int prime = 31;
    int result = 1;
    result = prime * result + ((label == null) ? 0 : label.hashCode());
    return result;
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null) {
      return false;
    }
    if (!(obj instanceof Edge)) {
      return false;
    }
    Edge other = (Edge) obj;
    if (label == null) {
      if (other.label != null) {
        return false;
      }
    } else if (!label.equals(other.label)) {
      return false;
    }
    return true;
  }
  
  

}
