/**
 * 
 */

package com.github.grlapo.gmshtoinsane.model;

/**
 * {@link Vertex} is the class allowing to store a vertex of a mesh. It encapsulates 
 * informations regarding the vertex label and coordinates.
 * 
 * @author Lapo Gori
 * @since october 2017
 */
public class Vertex {
  
  /**
   * The label of the vertex.
   */
  private String label;
  
  /**
   * The x coordinate of the vertex.
   */
  private double coordX;
  
  /**
   * The y coordinate of the vertex.
   */
  private double coordY;
  
  /**
   * The z coordinate of the vertex.
   */
  private double coordZ;
  
  /**
   * Instantiates the class {@link Vertex} and set its label 
   * as the informed one.
   * @param label a {@link String} defining the label of the vertex
   */
  public Vertex(String label) {
    this.label = label;
  }
  
  /**
   * Returns the label of the vertex.
   * @return the label of the vertex
   */
  public String getLabel() {
    return label;
  }

  /**
   * Sets the label of the vertex. 
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns the x coordinate of the vertex.
   * @return the x coordinate
   */
  public double getCoordX() {
    return coordX;
  }

  /**
   * Sets the x coordinates of the vertex.
   * @param coordX the x coodinate to set
   */
  public void setCoordX(double coordX) {
    this.coordX = coordX;
  }

  /**
   * Returns the y coordinates of the vertex.
   * @return the y coordinate
   */
  public double getCoordY() {
    return coordY;
  }

  /**
   * Sets the y coordinate of the vertex.
   * @param coordY the y coordinate to set
   */
  public void setCoordY(double coordY) {
    this.coordY = coordY;
  }

  /**
   * Returns the z coordinate of the vertex.
   * @return the z coordinate
   */
  public double getCoordZ() {
    return coordZ;
  }

  /**
   * Sets the z coordinate of the vertex.
   * @param coordZ the z coordinate to set
   */
  public void setCoordZ(double coordZ) {
    this.coordZ = coordZ;
  }

  @Override
  public String toString() {
    String string = "";
    string += this.label;
    string += "\n";
    string += "(" + this.coordX + ", " + this.coordY + ", " + this.coordZ + ")";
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
    if (!(obj instanceof Vertex)) {
      return false;
    }
    Vertex other = (Vertex) obj;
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
