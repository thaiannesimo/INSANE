package br.ufmg.dees.insane.geometry.computationalgeometry.triangulation;

/**
 * This class represents an edge of a Delaunay's triangulation.
 * 
 * <p>Adapted from: 2D Delaunay Triangulation Java Applet Author: Luke Sunder
 * Parige E-Mail: parige@ews.uiuc.edu Date : August 10, 1999
 * 
 * @author Penna,S.S. & Pitangueira, Roque
 * @since 19/10/2006
 */
public class EdgeD extends Object {

  // start and end point of the edge
  private NodeD p1;
  private NodeD p2;
  // inverse edge (p2->p1)
  private EdgeD invE = null;
  // next edge in the triangle in countclickwise
  private EdgeD nextE = null;
  // convex hull link
  private EdgeD nextH = null;
  // triangle containing this edge
  private TriangleD inT = null;
  // line equation parameters. aX+bY+c=0
  private double a;
  private double b;
  private double c;
  // numerical point float tolerance.
  private double tolerance = 0.000000000001;

  /**
   * The constructor of this class.
   * 
   * @param p1 The first node.
   * @param p2 The second node.
   * @param tol The tolerance.
   */
  public EdgeD(NodeD p1, NodeD p2, double tol) {
    update(p1, p2, tol);
  }

  /**
   * The method update the edge data.
   * 
   * @param p1 The actual first node.
   * @param p2 The second node.
   * @param tol The tolerance.
   * 
   */
  public void update(NodeD p1, NodeD p2, double tol) {
    this.p1 = p1;
    this.p2 = p2;
    this.tolerance = tol;
    setabc();
    asIndex();
  }

  /**
   * The method return the invE.
   * 
   * @return the invE
   */
  public EdgeD getInvE() {
    return invE;
  }

  /**
   * The method sets the invE to invE.
   * 
   * @param invE the invE to set
   */
  public void setInvE(EdgeD invE) {
    this.invE = invE;
  }

  /**
   * The method return the nextE.
   * 
   * @return the nextE
   */
  public EdgeD getNextE() {
    return nextE;
  }

  /**
   * The method sets the nextE to nextE.
   * 
   * @param nextE the nextE to set
   */
  public void setNextE(EdgeD nextE) {
    this.nextE = nextE;
  }

  /**
   * The method return the nextH.
   * 
   * @return the nextH
   */
  public EdgeD getNextH() {
    return nextH;
  }

  /**
   * The method sets the nextH to nextH.
   * 
   * @param nextH the nextH to set
   */
  public void setNextH(EdgeD nextH) {
    this.nextH = nextH;
  }

  /**
   * The method return the inT.
   * 
   * @return the inT
   */
  public TriangleD getTri() {
    return inT;
  }

  /**
   * The method sets the inT to inT.
   * 
   * @param t the inT to set
   */
  public void setTri(TriangleD t) {
    inT = t;
  }

  /**
   * makeSymm.
   * @return The edge.
   */
  public EdgeD makeSymm() {
    EdgeD e = new EdgeD(p2, p1, tolerance);
    linkSymm(e);
    return e;
  }

  /**
   * linkSymm.
   * @param e The edge to link.
   */
  public void linkSymm(EdgeD e) {
    this.invE = e;
    if (e != null) {
      e.invE = this;
    }
  }

  /**
   * The method check if the node is on side.
   * 
   * @param nd the node
   * @return an integer.
   */
  public int onSide(NodeD nd) {
    double s = a * nd.getX() + b * nd.getY() + c;
    if (Math.abs(s) <= tolerance) {
      s = 0.0;
    }
    if (s > 0.0) {
      return 1;
    }
    if (s < 0.0) {
      return -1;
    }
    return 0;
  }

  /**
   * Sets the new values of a, b,c.
   */
  void setabc() {
    a = p2.getY() - p1.getY();
    b = p1.getX() - p2.getX();
    c = p2.getX() * p1.getY() - p1.getX() * p2.getY();
  }

  /**
   * Set an this edge in a node.
   */
  void asIndex() {
    p1.setAnEdge(this);
  }

  /**
   * Returns the edge most left.
   * @return the edge most left
   */
  EdgeD mostLeft() {
    EdgeD ee;
    EdgeD e = this;
    ee = e.getNextE().getNextE().getInvE();
    while (ee != null && ee != this) {
      e = ee;
      ee = e.getNextE().getNextE().getInvE();
    }
    return e.getNextE().getNextE();
  }

  /**
   * Returns the edge most right.
   * @return the edge most right
   */
  EdgeD mostRight() {
    EdgeD ee;
    EdgeD e = this;
    ee = e.getInvE().getNextE();
    while (e.getInvE() != null && ee != this) {
      e = ee;
      ee = e.getInvE().getNextE();
    }
    return e;
  }

  /**
   * The method return the a.
   * 
   * @return the a
   */
  public double getA() {
    return a;
  }

  /**
   * The method sets the a to a.
   * 
   * @param a the a to set
   */
  public void setA(double a) {
    this.a = a;
  }

  /**
   * The method return the b.
   * 
   * @return the b
   */
  public double getB() {
    return b;
  }

  /**
   * The method sets the b to b.
   * 
   * @param b the b to set
   */
  public void setB(double b) {
    this.b = b;
  }

  /**
   * The method return the c.
   * 
   * @return the c
   */
  public double getC() {
    return c;
  }

  /**
   * The method sets the c to c.
   * 
   * @param c the c to set
   */
  public void setC(double c) {
    this.c = c;
  }

  /**
   * The method sets the p1 to p1.
   * 
   * @param p1 the p1 to set
   */
  public void setP1(NodeD p1) {
    this.p1 = p1;
  }

  /**
   * The method sets the p2 to p2.
   * 
   * @param p2 the p2 to set
   */
  public void setP2(NodeD p2) {
    this.p2 = p2;
  }

  /**
   * The method return the p1.
   * 
   * @return the p1
   */
  public NodeD getP1() {
    return p1;
  }

  /**
   * The method return the p2.
   * 
   * @return the p2
   */
  public NodeD getP2() {
    return p2;
  }

}