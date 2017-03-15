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

package br.ufmg.dees.insane.geometry.computationalgeometry.triangulation;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Vector;

/**
 * 
 * @author Penna,S.S. & Pitangueira, Roque
 * @since 19/10/2006
 * 
 *        Delaunay.java
 *
 *        Adapted from: 2D Delaunay Triangulation Java Applet Author: Luke
 *        Sunder Parige E-Mail: parige@ews.uiuc.edu Date : August 10, 1999
 * 
 */
public class Delaunay extends Triangulation {

  protected Vector<NodeD> nodes;
  protected Vector<EdgeD> edges;
  protected Vector<TriangleD> tris;
  protected EdgeD hullStart;
  protected EdgeD actE;
  protected double tolerance = 0.000000001;

  /**
   * The constructor of this class.
   * 
   * @param vertices The vertices to triangulate
   */
  public Delaunay(LinkedList<Vertex> vertices) {
    super(vertices);
    super.setDelaunay(this);
    tris = new Vector<TriangleD>();
    nodes = new Vector<NodeD>();
    edges = new Vector<EdgeD>();
  }
  
  /**
   * Construct a Delaunay triangulation from the provided vertices list. 
   * The provided half-edge data structure will be filled with the method 
   * fillHalfEdge3. Instead of filling a new empty half-edge data structure, 
   * the provided data structure is filled after the triangulation. This 
   * has to be used triangulation performed by faces of the original data 
   * structure.
   * 
   * @param vertices a vertices list
   * @param heds the original half-edge data structure
   */
  public Delaunay(LinkedList<Vertex> vertices, HalfEdgeDataStructure heds) {
    super(vertices, heds);
    super.setDelaunay(this);
    tris = new Vector<TriangleD>();
    nodes = new Vector<NodeD>();
    edges = new Vector<EdgeD>();
  }

  /**
   * The constructor of this class.
   * 
   * @param size The size of the triangulation.
   */
  public Delaunay(int size) {
    tris = new Vector<TriangleD>();
    nodes = new Vector<NodeD>();
    edges = new Vector<EdgeD>();
  }

  /**
   * @param tolerance The tolerance to be set.
   */
  public void setTolerance(double tolerance) {
    this.tolerance = tolerance;
  }

  /**
   * The method clear the lists.
   */
  public void clear() {
    nodes.removeAllElements();
    edges.removeAllElements();
    tris.removeAllElements();
  }

  /**
   * The method inserts a point into the triangulation.
   * 
   * @param px The coordinate x of the point
   * @param py The coordinate y of the point
   * @param pz The coordinate z of the point
   */
  public void insert(double px, double py, double pz) {
    int eid;
    NodeD nd = new NodeD(px, py, pz);
    nd.setValues(new HashMap<String, Object>());
    nodes.addElement(nd);

    if (nodes.size() < 3) {
      return;
    }

    if (nodes.size() == 3) { // create the first triangle
      NodeD p1 = nodes.elementAt(0);
      NodeD p2 = nodes.elementAt(1);
      NodeD p3 = nodes.elementAt(2);
      EdgeD e1 = new EdgeD(p1, p2, tolerance);
      if (e1.onSide(p3) == 0) {
        nodes.removeElement(nd);
        return;
      }
      if (e1.onSide(p3) == -1) { // right side
        p1 = nodes.elementAt(1);
        p2 = nodes.elementAt(0);
        e1.update(p1, p2, tolerance);
      }
      EdgeD e2 = new EdgeD(p2, p3, tolerance);
      EdgeD e3 = new EdgeD(p3, p1, tolerance);
      e1.setNextH(e2);
      e2.setNextH(e3);
      e3.setNextH(e1);
      hullStart = e1;
      tris.addElement(new TriangleD(edges, e1, e2, e3));
      return;
    }
    actE = edges.elementAt(0);
    if (actE.onSide(nd) == -1) {
      if (actE.getInvE() == null) {
        eid = -1;
      } else {
        eid = searchEdge(actE.getInvE(), nd);
      }
    } else {
      eid = searchEdge(actE, nd);
    }
    if (eid == 0) {
      nodes.removeElement(nd);
      return;
    }
    if (eid > 0) {
      expandTri(actE, nd, eid); // nd is inside or on a triangle
    } else {
      expandHull(nd); // nd is outside convex hull
    }

  }

  /**
   * The method inserts a node into triangulation.
   * 
   * @param node The node.
   */
  public void insert(NodeD node) {
    int eid;
    NodeD nd = node;
    nodes.addElement(nd);

    if (nodes.size() < 3) {
      return;
    }

    if (nodes.size() == 3) { // create the first triangle
      NodeD p1 = nodes.elementAt(0);
      NodeD p2 = nodes.elementAt(1);
      NodeD p3 = nodes.elementAt(2);
      EdgeD e1 = new EdgeD(p1, p2, tolerance);
      if (e1.onSide(p3) == 0) {
        nodes.removeElement(nd);
        return;
      }
      if (e1.onSide(p3) == -1) { // right side
        p1 = nodes.elementAt(1);
        p2 = nodes.elementAt(0);
        e1.update(p1, p2, tolerance);
      }
      EdgeD e2 = new EdgeD(p2, p3, tolerance);
      EdgeD e3 = new EdgeD(p3, p1, tolerance);
      e1.setNextH(e2);
      e2.setNextH(e3);
      e3.setNextH(e1);
      hullStart = e1;
      tris.addElement(new TriangleD(edges, e1, e2, e3));
      return;
    }
    actE = edges.elementAt(0);
    if (actE.onSide(nd) == -1) {
      if (actE.getInvE() == null) {
        eid = -1;
      } else {
        eid = searchEdge(actE.getInvE(), nd);
      }
    } else {
      eid = searchEdge(actE, nd);
    }
    if (eid == 0) {
      nodes.removeElement(nd);
      return;
    }
    if (eid > 0) {
      expandTri(actE, nd, eid); // nd is inside or on a triangle
    } else {
      expandHull(nd); // nd is outside convex hull
    }

  }

  /**
   * The method delete a point of the triangulation.
   * 
   * @param px The coordinate x of the point.
   * @param py The coordinate y of the point.
   */
  public void delete(double px, double py) {

    if (nodes.size() <= 3) {
      return; // not allow deletion for only 1 triangle
    }
    NodeD nd = nearest(px, py);
    if (nd == null) {
      return; // not found
    }
    nodes.removeElement(nd);
    EdgeD e, ee, start;
    e = nd.getEdge().mostRight();
    start = e;
    int nodetype = 0;
    int idegree = -1;
    EdgeD[] index = new EdgeD[100];
    while (nodetype == 0) {
      ee = e.getNextE();
      edges.removeElement(ee);
      index[++idegree] = ee;
      ee.asIndex();
      tris.removeElement(e.getTri());
      edges.removeElement(e);
      edges.removeElement(ee.getNextE());
      e = ee.getNextE().getInvE();
      if (e == null) {
        nodetype = 2;
      }
      if (e == start) {
        nodetype = 1;
      }
    }

    // Generate new triangles and add to triangulation
    int curI = 0;
    int curN = 0;
    int lastN = idegree;
    EdgeD e1 = null, e2 = null, e3;
    while (lastN >= 1) {
      e1 = index[curI];
      e2 = index[curI + 1];
      if (lastN == 2 && nodetype == 1) {
        tris.addElement(new TriangleD(edges, e1, e2, index[2]));
        swapTest(e1);
        swapTest(e2);
        swapTest(index[2]);
        break;
      }
      if (lastN == 1 && nodetype == 1) {
        index[0].getInvE().linkSymm(index[1].getInvE());
        index[0].getInvE().asIndex();
        index[1].getInvE().asIndex();
        swapTest(index[0].getInvE());
        break;
      }
      if (e1.onSide(e2.getP2()) == 1) { // left side
        e3 = new EdgeD(e2.getP2(), e1.getP1(), tolerance);
        curI += 2;
        index[curN++] = e3.makeSymm();
        tris.addElement(new TriangleD(edges, e1, e2, e3));
        swapTest(e1);
        swapTest(e2);
      } else {
        index[curN++] = index[curI++];
      }
      if (curI == lastN) {
        index[curN++] = index[curI++];
      }
      if (curI == lastN + 1) {
        if (lastN == curN - 1) {
          break;
        }
        lastN = curN - 1;
        curN = 0;
        curI = curN;
      }
    }

    if (nodetype == 2) { // reconstruct the convex hull
      hullStart = index[lastN].getInvE();
      index[lastN].getInvE().mostLeft().setNextH(hullStart);
      for (int i = lastN; i > 0; i--) {
        index[i].getInvE().setNextH(index[i - 1].getInvE());
        index[i].getInvE().setInvE(null);
      }
      index[0].getInvE().setNextH(start.getNextH());
      index[0].getInvE().setInvE(null);
    }
  }

  /**
   * The method expand the triangulation.
   * 
   * @param e The edge that will be used for this expansion.
   * @param nd The new node of the triangulation.
   * @param type The type.
   */
  private void expandTri(EdgeD e, NodeD nd, int type) {
    EdgeD e1 = e;
    EdgeD e2 = e1.getNextE();
    EdgeD e3 = e2.getNextE();
    NodeD p1 = e1.getP1();
    NodeD p2 = e2.getP1();
    NodeD p3 = e3.getP1();
    if (type == 2) { // nd is inside of the triangle
      EdgeD e10 = new EdgeD(p1, nd, tolerance);
      EdgeD e20 = new EdgeD(p2, nd, tolerance);
      EdgeD e30 = new EdgeD(p3, nd, tolerance);
      e.getTri().removeEdges(edges);
      tris.removeElement(e.getTri()); // remove old triangle
      tris.addElement(new TriangleD(edges, e1, e20, e10.makeSymm()));
      tris.addElement(new TriangleD(edges, e2, e30, e20.makeSymm()));
      tris.addElement(new TriangleD(edges, e3, e10, e30.makeSymm()));
      swapTest(e1); // swap test for the three new triangles
      swapTest(e2);
      swapTest(e3);
    } else { // nd is on the edge e
      EdgeD e4 = e1.getInvE();
      if (e4 == null || e4.getTri() == null) { // one triangle involved
        EdgeD e30 = new EdgeD(p3, nd, tolerance);
        EdgeD e02 = new EdgeD(nd, p2, tolerance);
        EdgeD e10 = new EdgeD(p1, nd, tolerance);
        EdgeD e03 = e30.makeSymm();
        e10.asIndex();
        e1.mostLeft().setNextH(e10);
        e10.setNextH(e02);
        e02.setNextH(e1.getNextH());
        hullStart = e02;
        tris.removeElement(e1.getTri()); // remove oldtriangle // add two new
                                         // triangles
        edges.removeElement(e1);
        edges.addElement(e10);
        edges.addElement(e02);
        edges.addElement(e30);
        edges.addElement(e03);
        tris.addElement(new TriangleD(e2, e30, e02));
        tris.addElement(new TriangleD(e3, e10, e03));
        swapTest(e2); // swap test for the two new triangles
        swapTest(e3);
        swapTest(e30);
      } else { // two triangle involved
        EdgeD e5 = e4.getNextE();
        EdgeD e6 = e5.getNextE();
        NodeD p4 = e6.getP1();
        EdgeD e10 = new EdgeD(p1, nd, tolerance);
        EdgeD e20 = new EdgeD(p2, nd, tolerance);
        EdgeD e30 = new EdgeD(p3, nd, tolerance);
        EdgeD e40 = new EdgeD(p4, nd, tolerance);
        tris.removeElement(e.getTri()); // remove oldtriangle
        e.getTri().removeEdges(edges);
        tris.removeElement(e4.getTri()); // remove old triangle
        e4.getTri().removeEdges(edges);
        e5.asIndex(); // because e, e4 removed, reset edge index of node p1 and
                      // p2
        e2.asIndex();
        tris.addElement(new TriangleD(edges, e2, e30, e20.makeSymm()));
        tris.addElement(new TriangleD(edges, e3, e10, e30.makeSymm()));
        tris.addElement(new TriangleD(edges, e5, e40, e10.makeSymm()));
        tris.addElement(new TriangleD(edges, e6, e20, e40.makeSymm()));
        swapTest(e2); // swap test for the three new triangles
        swapTest(e3);
        swapTest(e5);
        swapTest(e6);
        swapTest(e10);
        swapTest(e20);
        swapTest(e30);
        swapTest(e40);
      }
    }
  }

  /**
   * The method expand the convex hull.
   * 
   * @param nd The node used to expand the hull.
   */
  private void expandHull(NodeD nd) {
    EdgeD e1, e2, e3 = null, enext;
    EdgeD e = hullStart;
    EdgeD comedge = null, lastbe = null;

    while (true) {
      enext = e.getNextH();
      if (e.onSide(nd) == -1) { // right side
        if (lastbe != null) {
          e1 = e.makeSymm();
          e2 = new EdgeD(e.getP1(), nd, tolerance);
          e3 = new EdgeD(nd, e.getP2(), tolerance);
          if (comedge == null) {
            hullStart = lastbe;
            lastbe.setNextH(e2);
            lastbe = e2;
          } else {
            comedge.linkSymm(e2);
          }
          comedge = e3;
          // tris.addElement(new Triangle(edges,e3,e2,e1));
          tris.addElement(new TriangleD(edges, e1, e2, e3));
          swapTest(e);
        }
      } else {
        if (comedge != null) {
          break;
        }
        lastbe = e;
      }
      e = enext;
    }

    lastbe.setNextH(e3);
    e3.setNextH(e);
  }

  /**
   * The method search an edge.
   * 
   * @param e The edge.
   * @param nd The node.
   * @return an integer.
   */
  private int searchEdge(EdgeD e, NodeD nd) {
    int f2, f3;
    EdgeD e0 = null;
    f2 = e.getNextE().onSide(nd);
    if (f2 == -1) {
      if (e.getNextE().getInvE() != null) {
        return searchEdge(e.getNextE().getInvE(), nd);
      } else {
        actE = e;
        return -1;
      }
    }
    if (f2 == 0) {
      e0 = e.getNextE();
    }
    EdgeD ee = e.getNextE();

    f3 = ee.getNextE().onSide(nd);
    if (f3 == -1) {
      if (ee.getNextE().getInvE() != null) {
        return searchEdge(ee.getNextE().getInvE(), nd);
      } else {
        actE = ee.getNextE();
        return -1;
      }
    }
    if (f3 == 0) {
      e0 = ee.getNextE();
    }
    if (e.onSide(nd) == 0) {
      e0 = e;
    }
    if (e0 != null) {
      actE = e0;
      if (e0.getNextE().onSide(nd) == 0) {
        actE = e0.getNextE();
        return 0;
      }
      if (e0.getNextE().getNextE().onSide(nd) == 0) {
        return 0;
      } else {
        return 1;
      }
    }
    actE = ee;
    return 2;
  }

  /**
   * The method test an edge.
   * 
   * @param e11 The edge to be tested.
   */
  private void swapTest(EdgeD e11) {
    EdgeD e21 = e11.getInvE();
    if (e21 == null || e21.getTri() == null) {
      return;
    }
    EdgeD e12 = e11.getNextE();
    EdgeD e13 = e12.getNextE();
    EdgeD e22 = e21.getNextE();
    EdgeD e23 = e22.getNextE();
    if (e11.getTri().inCircle(e22.getP2()) || e21.getTri().inCircle(e12.getP2())) {
      e11.update(e22.getP2(), e12.getP2(), tolerance);
      e21.update(e12.getP2(), e22.getP2(), tolerance);
      e11.linkSymm(e21);
      e13.getTri().update(e13, e22, e11);
      e23.getTri().update(e23, e12, e21);
      e12.asIndex();
      e22.asIndex();
      swapTest(e12);
      swapTest(e22);
      swapTest(e13);
      swapTest(e23);
    }
  }

  /**
   * Returns the nearest NodeD of the coordinates x and y passed as parameters.
   * 
   * @param x The x coordinate.
   * @param y The y coordinate.
   * @return The nearest NodeD.
   */
  private NodeD nearest(double x, double y) {
    // locate a node nearest to (px,py)
    double dismin = (nodes.elementAt(0)).distance(x, y), s;
    NodeD nd = nodes.elementAt(0);
    for (int i = 0; i < nodes.size(); i++) {
      s = (nodes.elementAt(i)).distance(x, y);
      if (s < dismin || nd == null) {
        dismin = s;
        nd = nodes.elementAt(i);
      }
    }
    return nd;
  }

  /**
   * Return a triangles of this triangulation.
   * 
   * @return A triangle.
   */
  public Vector<TriangleD> getTris() {
    return tris;
  }

  /**
   * Sets a triangle of this triangulation.
   * 
   * @param tris A triangle to be set.
   */
  public void setTris(Vector<TriangleD> tris) {
    this.tris = tris;
  }

  /**
   * A method to obtain the baricenter of a triangle of this triangulation.
   * 
   * @param i The position of the triangle in the list.
   * @return The baricenter of the triangle.
   */
  public IPoint3d getTriBaricenter(int i) {
    TriangleD t = this.getTris().elementAt(i);
    return new IPoint3d(
        (t.getEdge().getP1().getX() + t.getEdge().getNextE().getP1().getX()
            + t.getEdge().getNextE().getNextE().getP1().getX()) / 3.0,
        (t.getEdge().getP1().getY() + t.getEdge().getNextE().getP1().getY()
            + t.getEdge().getNextE().getNextE().getP1().getY()) / 3.0,
        (t.getEdge().getP1().getZ() + t.getEdge().getNextE().getP1().getZ()
            + t.getEdge().getNextE().getNextE().getP1().getZ()) / 3.0);
  }

  /**
   * A test method.
   * 
   * @param args the arguments.
   */
  public static void main(String[] args) {
    Delaunay dt = new Delaunay(0);
    dt.insert(0.0, 0.0, 0.0);
    dt.insert(1.0, 0.0, 0.0);
    dt.insert(1.0, 1.0, 0.0);
    dt.insert(0.0, 1.0, 0.0);
    dt.insert(0.5, 0.5, 0.0);
    for (int i = 0; i < dt.tris.size(); i++) {
      TriangleD t = dt.tris.elementAt(i);
      System.out.println("*********** " + dt.tris.size() + " *******************");
      System.out.println(t.getEdge().getP1().getX() + " " + t.getEdge().getP1().getY());
      System.out.println(t.getEdge().getNextE().getP1().getX() + " " + t.getEdge().getNextE().getP1().getY());
      System.out.println(
          t.getEdge().getNextE().getNextE().getP1().getX() + " " + t.getEdge().getNextE().getNextE().getP1().getY());

    }
  }

} // end of this class

/**
 * This class represents a node of a Delaunay triangulation.
 * 
 * @author Penna,S.S. & Pitangueira, Roque
 * @since 19/10/2006
 * 
 *        Adapted from: 2D Delaunay Triangulation Java Applet Author: Luke
 *        Sunder Parige E-Mail: parige@ews.uiuc.edu Date : August 10, 1999
 */
class NodeD {

  private double x;
  private double y;
  private double z;
  private EdgeD anEdge;
  private char type;
  private String label = "";
  private HashMap<String, Object> values;

  /**
   * The constructor of this class.
   * 
   * @param x The x node coordinate
   * @param y The y node coordinate
   * @param z The z node coordinate
   */
  public NodeD(double x, double y, double z) {
    this.x = x;
    this.y = y;
    this.z = z;
    anEdge = null;
  }

  /**
   * The constructor of this class.
   * 
   * @param x The x node coordinate
   * @param y The y node coordinate
   * @param z The z node coordinate
   * @param aLabel The node label
   */
  public NodeD(double x, double y, double z, String aLabel) {
    this.x = x;
    this.y = y;
    this.z = z;
    anEdge = null;
    this.label = aLabel;
  }

  /**
   * The method return the anEdge.
   * 
   * @return the edge
   */
  public EdgeD getEdge() {
    return anEdge;
  }

  /**
   * Return the distance between the node and point represented by coordinates
   * px and py passed as parameter.
   * 
   * @param px The x coordinate.
   * @param py The y coordinate.
   * @return The distance.
   */
  public double distance(double px, double py) {
    double dx = px - x;
    double dy = py - y;
    return (Math.sqrt(dx * dx + dy * dy));
  }

  /**
   * The method return the x.
   * 
   * @return the x
   */
  public double getX() {
    return x;
  }

  /**
   * The method sets the x to x.
   * 
   * @param x the x to set
   */
  public void setX(double x) {
    this.x = x;
  }

  /**
   * The method return the y.
   * 
   * @return the y
   */
  public double getY() {
    return y;
  }

  /**
   * The method sets the y to y.
   * 
   * @param y the y to set
   */
  public void setY(double y) {
    this.y = y;
  }

  /**
   * The method return the z.
   * 
   * @return the z
   */
  public double getZ() {
    return z;
  }

  /**
   * The method sets the z to z.
   * 
   * @param z the z to set
   */
  public void setZ(double z) {
    this.z = z;
  }

  /**
   * The method return the type.
   * 
   * @return the type
   */
  public char getType() {
    return type;
  }

  /**
   * The method sets the type to type.
   * 
   * @param type the type to set
   */
  public void setType(char type) {
    this.type = type;
  }

  /**
   * The method return the label.
   * 
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * The method sets the label to label.
   * 
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * The method return the values.
   * 
   * @return the values
   */
  public HashMap<String, Object> getValues() {
    return values;
  }

  /**
   * The method sets the values to values.
   * 
   * @param values the values to set
   */
  public void setValues(HashMap<String, Object> values) {
    this.values = values;
  }

  /**
   * The method sets the anEdge to anEdge.
   * 
   * @param anEdge the anEdge to set
   */
  public void setAnEdge(EdgeD anEdge) {
    this.anEdge = anEdge;
  }

} // end of this class

/**
 * This class represents an edge of a Delaunay's triangulation.
 * 
 * @author Penna,S.S. & Pitangueira, Roque
 * @since 19/10/2006
 * 
 *        Adapted from: 2D Delaunay Triangulation Java Applet Author: Luke
 *        Sunder Parige E-Mail: parige@ews.uiuc.edu Date : August 10, 1999
 */
class EdgeD extends Object {

  // start and end point of the edge
  private NodeD p1, p2;
  // inverse edge (p2->p1)
  private EdgeD invE = null;
  // next edge in the triangle in countclickwise
  private EdgeD nextE = null;
  // convex hull link
  private EdgeD nextH = null;
  // triangle containing this edge
  private TriangleD inT = null;
  // line equation parameters. aX+bY+c=0
  private double a, b, c;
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
   * @return The edge.
   */
  public EdgeD makeSymm() {
    EdgeD e = new EdgeD(p2, p1, tolerance);
    linkSymm(e);
    return e;
  }

  /**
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
   * @return the edge most left.
   */
  EdgeD mostLeft() {
    EdgeD ee, e = this;
    ee = e.getNextE().getNextE().getInvE();
    while (ee != null && ee != this) {
      e = ee;
      ee = e.getNextE().getNextE().getInvE();
    }
    return e.getNextE().getNextE();
  }

  /**
   * @return the edge most right.
   */
  EdgeD mostRight() {
    EdgeD ee, e = this;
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

} // end of this class

/**
 * This class represents a triangle of a Delaunay's Triangulation.
 * 
 * @author Penna,S.S. & Pitangueira, Roque
 * @since 19/10/2006
 * 
 *        Adapted from: 2D Delaunay Triangulation Java Applet Author: Luke
 *        Sunder Parige E-Mail: parige@ews.uiuc.edu Date : August 10, 1999
 */
class TriangleD {

  private EdgeD anEdge;
  private double circumCirX;
  private double circumCirY;
  private double circumCirR;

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

} // end of this class
