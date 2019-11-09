/**
 * 
 */

package com.github.grlapo.gmshtoinsane.model;

import java.util.ArrayList;
import java.util.List;

/**
 * The class {@link Element} allows to represent a triangular element of the face, 
 * defined by three instances of the class {@link Edge}.
 * 
 * @author Lapo Gori
 * @since october 2017
 *
 */
public class Element {

  /**
   * The label of the element.
   */
  private String label;
  
  /**
   * The list of edges defining the triangular element.
   */
  private List<Edge> edgesList; 

  /**
   * Instantiates the class and initializes the attribute <code>edgeList</code>. 
   */
  public Element() {
    this.edgesList = new ArrayList<>();
  }
  
  /**
   * Returns the label of the element.
   * @return the label of the element
   */
  public String getLabel() {
    return label;
  }

  /**
   * Sets the label of the element.
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }
  
  /**
   * Adds an instance of the class {@link Edge} to the list edgesList.
   * @param edge the instance of the class {@link Edge} to be added
   */
  public void addEdge(Edge edge) {
    this.edgesList.add(edge);
  }

  /**
   * Returns the list of edges.
   * @return an {@link ArrayList} of instances of the class {@link Edge}
   */
  public List<Edge> getEdgesList() {
    return edgesList;
  }
  
  
  
}
