package br.ufmg.dees.insane.model.gfemmodel.discontinuity;

import br.ufmg.dees.insane.geometry.surface3d.FacetEdge;
import br.ufmg.dees.insane.geometry.surface3d.Vertex;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

/**
 * A class representing a one dimensional finite element for surface discontinuity crack tip computations.
 * This class represents a FEM element for 1D beam with flexural stiffness D on an elastic foundation of stiffness ks and is
 * used for crack propagation computations for an instance of class FemModel1DSurfaceDiscontinuityTip.
 * @author Kelson Wolff & Roque Pitangueira
 * @since April 2018
 */
public class FemModel1DElement {
  
  /**
   * The label of this element.
   */
  private int label;
  
  /**
   * The list of nodes belonging to this element.
   */
  private List<FemModel1DNode> myNodes;
  
  /**
   * The facet edge containing the geometric information of this element.
   */
  private FacetEdge myEdge;
  
  /**
   * The default constructor of the class FemModel1DElement.
   */
  public FemModel1DElement() {
    super();
    myNodes = new ArrayList<FemModel1DNode>();
  }

  /**
   * Returns the label of this element.
   * @return the label
   */
  public int getLabel() {
    return label;
  }

  /**
   * Sets the label of this element.
   * @param label the label to set
   */
  public void setLabel(int label) {
    this.label = label;
  }

  /**
   * Returns the list of nodes belonging to this element.
   * @return the list of nodes belonging to this element.
   */
  public List<FemModel1DNode> getMyNodes() {
    return myNodes;
  }
  
  /**
   * Adds a node to the list of nodes belonging to this element.
   * @param node the node to add
   */
  public void addNode(FemModel1DNode node) {
    this.myNodes.add(node);
  }

  /**
   * Returns facet edge containing the geometric information of this element.
   * @return the facet edge containing the geometric information of this element
   */
  public FacetEdge getMyEdge() {
    return myEdge;
  }

  /**
   * Sets the facet edge containing the geometric information of this element.
   * @param myEdge the myEdge to set
   */
  public void setMyEdge(FacetEdge myEdge) {
    this.myEdge = myEdge;
  }
  
  /**
   * Returns the stiffness matrix of this element.
   * @return the stiffness matrix of this element
   */
  public IMatrix getMyStiffnessMatrix() {
    IMatrix k = new IMatrix(2, 2);
    double ld = Double.MIN_VALUE;
    List<Vertex> myVertices = getMyEdge().getMyVertices();
    if (myVertices.size() == 2) {
      ld = getMyEdge().getMyLength();
    } else if (myVertices.size() == 3) {
      List<Vertex> vertices = new ArrayList<Vertex>();
      ListIterator<Vertex> myVtcs = myVertices.listIterator();
      while (myVtcs.hasNext()) {
        Vertex vtx = myVtcs.next();
        if (!vtx.isOutsideBoundaries()) {
          vertices.add(vtx);
        }
      }
      if (vertices.size() == 2) {
        Vertex vtx0 = vertices.get(0);
        Vertex vtx1 = vertices.get(1);
        ld = vtx0.getCoords().distance(vtx1.getCoords());
      }
    }
    double ks = 1.0 / ld;
    double d = Math.pow(ld, 3);
    double k11 = (ks * 13.0 * Math.pow(ld, 4)) + (420.0 * d);
    double k12 = (3.0 / 2.0) * (ks * 3.0 * Math.pow(ld, 4) - (280.0 * d));
    double k21 = (3.0 / 2.0) * (ks * 3.0 * Math.pow(ld, 4) - (280.0 * d));
    double k22 = (ks * 13.0 * Math.pow(ld, 4)) + (420.0 * d);
    k.setElement(0, 0, k11);
    k.setElement(0, 1, k12);
    k.setElement(1, 0, k21);
    k.setElement(1, 1, k22);
    return k;
  }
  
  /**
   * Returns the force vector.
   * @return the force vector
   */
  public IVector getMyForceVector() {
    IVector f = new IVector(2);
    double ld = Double.MIN_VALUE;
    List<Vertex> myVertices = getMyEdge().getMyVertices();
    if (myVertices.size() == 2) {
      ld = getMyEdge().getMyLength();
    } else if (myVertices.size() == 3) {
      List<Vertex> vertices = new ArrayList<Vertex>();
      ListIterator<Vertex> myVtcs = myVertices.listIterator();
      while (myVtcs.hasNext()) {
        Vertex vtx = myVtcs.next();
        if (!vtx.isOutsideBoundaries()) {
          vertices.add(vtx);
        }
      }
      if (vertices.size() == 2) {
        Vertex vtx0 = vertices.get(0);
        Vertex vtx1 = vertices.get(1);
        ld = vtx0.getCoords().distance(vtx1.getCoords());
      }
    }
    double ks = 1.0 / ld;
    double d = Math.pow(ld, 3);
    double pi = getMyNodes().get(0).getVertex().getCrackDeflectionAnglePsi();
    double pj = getMyNodes().get(1).getVertex().getCrackDeflectionAnglePsi();
    double f11 = (-1.0 / (210.0 * Math.pow(ld, 2))) * (((ks * 11.0 * Math.pow(ld, 4) + (1260.0 * d)) * pi) - (0.5 * (ks * 13.0 * Math.pow(ld, 4) - (2520.0 * d)) * pj));
    double f21 = (-1.0 / (210.0 * Math.pow(ld, 2))) * ((((-ks) * 11.0 * Math.pow(ld, 4) - (1260.0 * d)) * pj) + (0.5 * (ks * 13.0 * Math.pow(ld, 4) - (2520.0 * d)) * pi));
    f.setElement(0, f11);
    f.setElement(1, f21);
    return f;
  }

  /* (non-Javadoc)
   * @see java.lang.Object#toString()
   */
  @Override
  public String toString() {
    return "FemModel1DElement [label=" + label + ", myNodes=" + myNodes + ", myEdge=" + myEdge + "]";
  }
}
