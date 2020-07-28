package br.ufmg.dees.insane.geometry.computationalgeometry.triangulation;

import java.util.Vector;

/**
 * This class represents a triangle of a Delaunay's Triangulation.
 * 
 * <p>Adapted from: 2D Delaunay Triangulation Java Applet Author: Luke Sunder
 * Parige E-Mail: parige@ews.uiuc.edu Date : August 10, 1999
 * 
 * @author Penna,S.S. & Pitangueira, Roque
 * @since 19/10/2006
 */
public class TriangleD {

  private EdgeD anEdge;
  private double circumCirX;
  private double circumCirY;
  private double circumCirR;
  private boolean isFlagged = false;

  /**
   * The constructor of this class.
   * 
   * @param e1 The first edge.
   * @param e2 The second edge.
   * @param e3 The third edge.
   */
  public TriangleD(EdgeD e1, EdgeD e2, EdgeD e3) {
    update(e1, e2, e3);
  }

  /**
   * The constructor of this class.
   * 
   * @param edges A vector of edges.
   * @param e1 The first edge.
   * @param e2 The second edge.
   * @param e3 The third edge.
   */
  public TriangleD(Vector<EdgeD> edges, EdgeD e1, EdgeD e2, EdgeD e3) {
    update(e1, e2, e3);
    edges.addElement(e1);
    edges.addElement(e2);
    edges.addElement(e3);
  }

  /**
   * The method update the edges of this triangle.
   * 
   * @param e1 The first edge.
   * @param e2 The second edge.
   * @param e3 The third edge.
   */
  public void update(EdgeD e1, EdgeD e2, EdgeD e3) {
    anEdge = e1;
    e1.setNextE(e2);
    e2.setNextE(e3);
    e3.setNextE(e1);
    e1.setTri(this);
    e2.setTri(this);
    e3.setTri(this);
    findCircle();
  }

  /**
   * The method return the anEdge.
   * 
   * @return the anEdge
   */
  public EdgeD getEdge() {
    return anEdge;
  }

  /**
   * The method checks if a node is in or out of circle that contains the nodes
   * of this triangle.
   * 
   * @param nd The node.
   * @return true or false.
   */
  public boolean inCircle(NodeD nd) {
    return nd.distance(circumCirX, circumCirY) < circumCirR;
  }

  /**
   * Remove edges.
   * 
   * @param edges The edges to be removed.
   */
  public void removeEdges(Vector<EdgeD> edges) {
    edges.removeElement(anEdge);
    edges.removeElement(anEdge.getNextE());
    edges.removeElement(anEdge.getNextE().getNextE());
  }

  /**
   * The method define a circle containing the nodes of this triangle.
   */
  public void findCircle() {
    double x1 = anEdge.getP1().getX();
    double y1 = anEdge.getP1().getY();
    double x2 = anEdge.getP2().getX();
    double y2 = anEdge.getP2().getY();
    double x3 = anEdge.getNextE().getP2().getX();
    double y3 = anEdge.getNextE().getP2().getY();
    double a = (y2 - y3) * (x2 - x1) - (y2 - y1) * (x2 - x3);
    double a1 = (x1 + x2) * (x2 - x1) + (y2 - y1) * (y1 + y2);
    double a2 = (x2 + x3) * (x2 - x3) + (y2 - y3) * (y2 + y3);
    circumCirX = (a1 * (y2 - y3) - a2 * (y2 - y1)) / a / 2;
    circumCirY = (a2 * (x2 - x1) - a1 * (x2 - x3)) / a / 2;
    circumCirR = anEdge.getP1().distance(circumCirX, circumCirY);
  }

  /**
   * The method return the circumCirX.
   * 
   * @return the circumCirX
   */
  public double getCircumCirX() {
    return circumCirX;
  }

  /**
   * The method sets the circumCirX to circumCirX.
   * 
   * @param circumCirX the circumCirX to set
   */
  public void setCircumCirX(double circumCirX) {
    this.circumCirX = circumCirX;
  }

  /**
   * The method return the circumCirY.
   * 
   * @return the circumCirY
   */
  public double getCircumCirY() {
    return circumCirY;
  }

  /**
   * The method sets the circumCirY to circumCirY.
   * 
   * @param circumCirY the circumCirY to set
   */
  public void setCircumCirY(double circumCirY) {
    this.circumCirY = circumCirY;
  }

  /**
   * The method return the circumCirR.
   * 
   * @return the circumCirR
   */
  public double getCircumCirR() {
    return circumCirR;
  }

  /**
   * The method sets the circumCirR to circumCirR.
   * 
   * @param circumCirR the circumCirR to set
   */
  public void setCircumCirR(double circumCirR) {
    this.circumCirR = circumCirR;
  }

  public boolean isFlagged() {
    return isFlagged;
  }

  public void setFlagged(boolean isFlagged) {
    this.isFlagged = isFlagged;
  }

}