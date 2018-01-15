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

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.TreeSet;
import java.util.Vector;

/**
 * Voronoi class.
 * @author Breno Faria & Pitangueira, Roque
 * @since 27/08/2013
 */
public class Voronoi extends Delaunay {

  private LinkedList<Vertex> vertices = new LinkedList<Vertex>();
  private List<Edge> edges = new ArrayList<Edge>();
  private List<Vertex> outerVertices = new ArrayList<Vertex>();
  private HalfEdgeDataStructure he = new HalfEdgeDataStructure();
  private double tolerance = 0.0000001;

  /**
   * The constructor of this class.
   * 
   * @param vertices The vertices to Delaunay Triangulation. The vertices should
   *          have the same ID than the nodes.
   * @param outerVertices The vertices which define the external limits of the
   *          domain. Must be in counterclockwise direction. The last and first
   *          item must not be the same. The outerVertices must be contained in
   *          vertices.
   */
  public Voronoi(LinkedList<Vertex> vertices, List<Vertex> outerVertices) {
    super(vertices);
    for (int i = 0; i < vertices.size(); ++i) {
      this.vertices.add(vertices.get(i));
    }
    for (int i = 0; i < outerVertices.size(); ++i) {
      this.outerVertices.add(outerVertices.get(i));
    }
  }

  /**
   * Fills the List of Edges from the Half Edge Data Structure.
   */
  private synchronized void fillEdges() {
    super.compute();
    this.he = fillHalfEdge();
    LinkedList<Edge> edgesList = he.getEdgesList();
    Iterator<Edge> edgesListIter = edgesList.iterator();
    TreeSet<Edge> outerEdges = new TreeSet<Edge>();
    while (edgesListIter.hasNext()) {
      outerEdges.add(edgesListIter.next());
    }
    Iterator<Edge> outerEdgesIter = outerEdges.iterator();
    while (outerEdgesIter.hasNext()) {
      this.edges.add(outerEdgesIter.next());
    }
  }

  /**
   * The method compute the Voronoi diagram for this Vertex array and domain
   * outer edges.
   */
  public void compute() {
    fillEdges();
    fillOuterEdges();
    Vertex vertex;
    List<Edge> outerEdges = new ArrayList<Edge>();

    for (int i = 0; i < this.outerVertices.size(); ++i) {
      Vertex v1 = this.outerVertices.get(i);
      Vertex v2;
      if (i == this.outerVertices.size() - 1) {
        v2 = this.outerVertices.get(0);
      } else {
        v2 = this.outerVertices.get(i + 1);
      }
      outerEdges.add(new Edge(v1, v2));
    }

    for (int i = 0; i < vertices.size(); i++) {
      List<Edge> ordenatedEdges = new ArrayList<Edge>();
      List<Double> ordenatedAngles = new ArrayList<Double>();
      vertex = vertices.get(i);
      LinkedList<Edge> vertexEdges = he.getEdges(vertex);
      List<Double> angles = new ArrayList<Double>();
      Edge edgeI = new Edge();
      Edge edgeF = new Edge();
      int k = 0;
      List<Integer> externalVertices = new ArrayList<Integer>();
      List<Vertex> voronoiVertices = new ArrayList<Vertex>();
      List<Vertex> finalVoronoiVertices = new ArrayList<Vertex>();

      ArrayList<Edge> edgesToRemove = new ArrayList<Edge>(1);
      for (Edge edge : vertexEdges) {
        Vertex point = new Vertex();
        double x = (edge.getVEnd().getCoords().getX() + edge.getVStart().getCoords().getX()) / 2;
        double y = (edge.getVEnd().getCoords().getY() + edge.getVStart().getCoords().getY()) / 2;
        double[] coords = { x, y };
        point.setCoords(coords);
        if (!point.isInsidePoints(this.outerVertices, this.tolerance)) {
          edgesToRemove.add(edge);
        }
      }

      ArrayList<TriangleD> trianglesToRemove = new ArrayList<TriangleD>(1);
      if (!edgesToRemove.isEmpty()) {
        for (Edge edge : edgesToRemove) {
          double xStart = edge.getVStart().getCoords().getX();
          double yStart = edge.getVStart().getCoords().getY();
          double xEnd = edge.getVEnd().getCoords().getX();
          double yEnd = edge.getVEnd().getCoords().getY();
          for (TriangleD triangle : this.getTris()) {

            EdgeD edgeD = triangle.getEdge();
            double xTstart = edgeD.getP1().getX();
            double yTstart = edgeD.getP1().getY();
            double xTend = edgeD.getP2().getX();
            double yTend = edgeD.getP2().getY();

            if (xStart == xTstart && yStart == yTstart && xEnd == xTend && yEnd == yTend) {
              trianglesToRemove.add(triangle);
            } else if (xStart == xTend && yStart == yTend && xEnd == xTstart && yEnd == yTstart) {
              trianglesToRemove.add(triangle);
            }

            EdgeD edgeD2 = triangle.getEdge().getNextE();
            xTstart = edgeD2.getP1().getX();
            yTstart = edgeD2.getP1().getY();
            xTend = edgeD2.getP2().getX();
            yTend = edgeD2.getP2().getY();

            if (xStart == xTstart && yStart == yTstart && xEnd == xTend && yEnd == yTend) {
              trianglesToRemove.add(triangle);
            } else if (xStart == xTend && yStart == yTend && xEnd == xTstart && yEnd == yTstart) {
              trianglesToRemove.add(triangle);
            }

            EdgeD edgeD3 = triangle.getEdge().getNextE().getNextE();
            xTstart = edgeD3.getP1().getX();
            yTstart = edgeD3.getP1().getY();
            xTend = edgeD3.getP2().getX();
            yTend = edgeD3.getP2().getY();

            if (xStart == xTstart && yStart == yTstart && xEnd == xTend && yEnd == yTend) {
              trianglesToRemove.add(triangle);
            } else if (xStart == xTend && yStart == yTend && xEnd == xTstart && yEnd == yTstart) {
              trianglesToRemove.add(triangle);
            }
          }
        }
      }

      for (TriangleD tr : trianglesToRemove) {
        this.getTris().remove(tr);
      }

      for (int j = 0; j < vertexEdges.size(); j++) {
        Edge edge = vertexEdges.get(j);
        Vertex vStart = edge.getVStart();
        Vertex vEnd = edge.getVEnd();

        if (vEnd.getId().trim().equals(vertex.getId().trim())) {
          vStart = edge.getVEnd();
          vEnd = edge.getVStart();
        }

        double dx = (vEnd.getCoords().getX() - vStart.getCoords().getX());
        double dy = (vEnd.getCoords().getY() - vStart.getCoords().getY());
        double teta = Math.acos(dx / Math.sqrt(dx * dx + dy * dy));
        if (dy < 0) {
          teta = 2 * Math.PI - teta;
        }
        angles.add(teta);
      }

      Edge edge = new Edge();
      Edge edge2 = new Edge();
      double angle;
      double angle2;
      boolean repeated = false;

      for (int j = 0; j < vertexEdges.size(); j++) {
        edge = vertexEdges.get(j);
        angle = angles.get(j);
        for (int n = j + 1; n < vertexEdges.size(); n++) {
          if (angle > angles.get(n)) {
            edge2 = edge;
            edge = vertexEdges.get(n);
            vertexEdges.set(n, edge2);
            angle2 = angle;
            angle = angles.get(n);
            angles.set(n, angle2);
          } else if (angle == angles.get(n)) {
            repeated = true;
            break;
          }
        }
        if (!repeated) {
          ordenatedEdges.add(edge);
          ordenatedAngles.add(angle);
        } else {
          repeated = false;
        }
      }

      for (int j = 0; j < ordenatedEdges.size(); ++j) {
        if (j + 1 < ordenatedEdges.size()) {
          edgeI = ordenatedEdges.get(j);
          edgeF = ordenatedEdges.get(j + 1);
          angle = ordenatedAngles.get(j + 1) - ordenatedAngles.get(j);
        } else {
          edgeI = ordenatedEdges.get(j);
          edgeF = ordenatedEdges.get(0);
          angle = 2 * Math.PI + ordenatedAngles.get(0) - ordenatedAngles.get(j);
        }

        List<Vertex> points = new ArrayList<Vertex>();

        if ((ordenatedEdges.size() == 2 && angle - Math.PI >= -tolerance) || (edgeI.isOuterEdge() && edgeF.isOuterEdge()
            && angle - Math.PI >= -tolerance && !Vertex.isNonConvexCorner(edgeI, edgeF))) {
          //does nothing
        } else {
          points.add(edgeI.getVEnd());
          points.add(edgeI.getVStart());
          if (edgeF.getVEnd().getId().equalsIgnoreCase(edgeI.getVEnd().getId())
              || edgeF.getVEnd().getId().equalsIgnoreCase(edgeI.getVStart().getId())) {
            points.add(edgeF.getVStart());
          } else {
            points.add(edgeF.getVEnd());
          }

          double x1 = points.get(0).getCoords().getX();
          double x2 = points.get(1).getCoords().getX();
          double x3 = points.get(2).getCoords().getX();
          double y1 = points.get(0).getCoords().getY();
          double y2 = points.get(1).getCoords().getY();
          double y3 = points.get(2).getCoords().getY();

          double  y = ((x2 - x1) * y3 * y3 + (x1 - x3) * y2 * y2 + (x3 - x2) * y1 * y1 + (x2 - x1) * x3 * x3
              + (x1 * x1 - x2 * x2) * x3 + x1 * x2 * x2 - x1 * x1 * x2)
              / ((2 * x2 - 2 * x1) * y3 + (2 * x1 - 2 * x3) * y2 + (2 * x3 - 2 * x2) * y1);
          double x = -((y2 - y1) * y3 * y3 + (-y2 * y2 + y1 * y1 - x2 * x2 + x1 * x1) * y3 + y1 * y2 * y2
              + (-y1 * y1 + x3 * x3 - x1 * x1) * y2 + (x2 * x2 - x3 * x3) * y1)
              / ((2 * x2 - 2 * x1) * y3 + (2 * x1 - 2 * x3) * y2 + (2 * x3 - 2 * x2) * y1);

          IPoint3d p2 = new IPoint3d(x, y, 0.0);

          double angleC = 0.0;
          if (angle >= Math.PI) {
            angleC = angle - Math.PI;
          } else {
            angleC = angle;
          }
          double a = edgeI.getLength();
          double b = edgeF.getLength();
          double c = Math.sqrt(a * a + b * b - 2 * a * b * Math.cos(angleC));

          double angleB = Math.acos((b * b - a * a - c * c) / (-2 * a * c));
          double angleA = Math.PI - angleB - angleC;

          if (edgeI.isOuterEdge()) {
            x = vertex.getCoords().getX();
            y = vertex.getCoords().getY();
            Vertex v = new Vertex("" + k, new IPoint3d(x, y, 0.0));
            voronoiVertices.add(v);
            ++k;
            if (angleA < 0.5 * Math.PI) {
              x = (edgeI.getVStart().getCoords().getX() + edgeI.getVEnd().getCoords().getX()) / 2;
              y = (edgeI.getVStart().getCoords().getY() + edgeI.getVEnd().getCoords().getY()) / 2;
              voronoiVertices.add(new Vertex("" + k, new IPoint3d(x, y, 0.0)));
              ++k;
            }
          }
          if (angleA - 0.5 * Math.PI < tolerance && angleA - 0.5 * Math.PI > 0) {
            angleA = 0.5 * Math.PI;
          }
          if (angleB - 0.5 * Math.PI < tolerance && angleB - 0.5 * Math.PI > 0) {
            angleB = 0.5 * Math.PI;
          }
          if (angleC - 0.5 * Math.PI < tolerance && angleC - 0.5 * Math.PI > 0) {
            angleC = 0.5 * Math.PI;
          }
          if (angleA > 0.5 * Math.PI || angleB > 0.5 * Math.PI || angleC > 0.5 * Math.PI) {
            if (!voronoiVertices.isEmpty()) {
              Vertex lastVertex = voronoiVertices.get(voronoiVertices.size() - 1);
              if (!(Math.abs(lastVertex.getCoords().getX() - p2.getX()) <= tolerance
                  && Math.abs(lastVertex.getCoords().getY() - p2.getY()) <= tolerance)) {
                voronoiVertices.add(new Vertex("" + k, p2));
                externalVertices.add(k);
                k++;
              }
            } else {
              voronoiVertices.add(new Vertex("" + k, p2));
              externalVertices.add(k);
              k++;
            }
          } else {
            if (!voronoiVertices.isEmpty()) {
              Vertex lastVertex = voronoiVertices.get(voronoiVertices.size() - 1);
              if (!(Math.abs(lastVertex.getCoords().getX() - p2.getX()) <= tolerance
                  && Math.abs(lastVertex.getCoords().getY() - p2.getY()) <= tolerance)) {
                voronoiVertices.add(new Vertex("" + k, p2));
                k++;
              }
            } else {
              voronoiVertices.add(new Vertex("" + k, p2));
              k++;
            }
          }
          if (edgeF.isOuterEdge()) {
            if (angleB < 0.5 * Math.PI) {
              x = (edgeF.getVStart().getCoords().getX() + edgeF.getVEnd().getCoords().getX()) / 2;
              y = (edgeF.getVStart().getCoords().getY() + edgeF.getVEnd().getCoords().getY()) / 2;
              voronoiVertices.add(new Vertex("" + k, new IPoint3d(x, y, 0.0)));
              ++k;
            }
          }
        }
      }

      IPoint3d pol1 = new IPoint3d();
      IPoint3d pol2 = new IPoint3d();
      IPoint3d intersection1 = null;
      IPoint3d intersection2 = null;
      Vertex extVertice = new Vertex();
      Vertex preVertice = new Vertex();
      Vertex posVertice = new Vertex();

      for (int nVor = 0; nVor < voronoiVertices.size(); ++nVor) {
        boolean extern = false;
        for (int n = 0; n < externalVertices.size(); ++n) {
          if (nVor == externalVertices.get(n)) {
            extern = true;
            break;
          }
        }

        if (extern && !(voronoiVertices.get(nVor).isInside(outerEdges))) {
          extVertice = voronoiVertices.get(nVor);
          if (nVor == 0) {
            preVertice = voronoiVertices.get(voronoiVertices.size() - 1);
            posVertice = voronoiVertices.get(nVor + 1);
          } else if (nVor == voronoiVertices.size() - 1) {
            preVertice = voronoiVertices.get(nVor - 1);
            posVertice = voronoiVertices.get(0);
          } else {
            preVertice = voronoiVertices.get(nVor - 1);
            posVertice = voronoiVertices.get(nVor + 1);
          }

          List<Vertex> intersections = new ArrayList<Vertex>();
          Segment vorSeg1 = new Segment(preVertice.getCoords(), extVertice.getCoords());
          Segment vorSeg2 = new Segment(extVertice.getCoords(), posVertice.getCoords());

          for (int nPol = 0; nPol < outerEdges.size(); ++nPol) {
            Edge ed = outerEdges.get(nPol);
            pol1 = ed.getVStart().getCoords();
            pol2 = ed.getVEnd().getCoords();
            Segment polSeg = new Segment(pol1, pol2);

            intersection1 = polSeg.intersection(vorSeg1);
            intersection2 = polSeg.intersection(vorSeg2);
            if (intersection1 != null) {
              if (Math.abs(intersection1.getX() - preVertice.getCoords().getX()) <= tolerance
                  && Math.abs(intersection1.getY() - preVertice.getCoords().getY()) <= tolerance) {
                intersection1 = null;
              }
            }
            if (intersection2 != null) {
              if (Math.abs(intersection2.getX() - posVertice.getCoords().getX()) <= tolerance
                  && Math.abs(intersection2.getY() - posVertice.getCoords().getY()) <= tolerance) {
                intersection2 = null;
              }
            }

            if (!(intersection1 == null)) {
              intersections.add(new Vertex("", intersection1));

            }
            if (!(intersection2 == null)) {
              intersections.add(new Vertex("", intersection2));
            }
          }

          if (!intersections.isEmpty()) {
            List<Vertex> interVertexes = reOrdenate(intersections, vorSeg1, vorSeg2);
            finalVoronoiVertices.addAll(interVertexes);
          } else {
            boolean b = false;
            for (int n = 0; n < externalVertices.size(); ++n) {
              if (Integer.parseInt(preVertice.getId()) == externalVertices.get(n)
                  || Integer.parseInt(posVertice.getId()) == externalVertices.get(n)) {
                b = true;
              }
            }
            if (!b) {
              finalVoronoiVertices.add(voronoiVertices.get(nVor));
            }
          }
        } else {
          finalVoronoiVertices.add(voronoiVertices.get(nVor));
        }
      }

      Iterator<Vertex> vor = finalVoronoiVertices.iterator();
      List<IPoint3d> vorCellList = new ArrayList<IPoint3d>();
      while (vor.hasNext()) {
        vorCellList.add(vor.next().getCoords());
      }

      vertex.setValue("VoronoiPoints", vorCellList);

    }

    analyseCollinearVetex();

    // rps for (int i = 0; i < vertices.size(); i++) {
    // vertex = vertices.get(i);
    // List<IPoint3d> v = new ArrayList<IPoint3d>();
    // v = (List<IPoint3d>) vertex.getValue("VoronoiPoints");
    //
    // System.out.println("VORONOI POINTS, VERTICE " + vertex.getId() + ":");
    // for (int j = 0; j < v.size(); ++j) {
    // System.out.println("P " + j + ": " + v.get(j).getX() + ", " +
    // v.get(j).getY());
    // }
    //
    // System.out.println("End");
    // System.out.println();
    // }
  }

  /**
   * This method avails if there are two or more intersection point at the same
   * segment. This is necessary because this must not happen. If there is more
   * than one point over the segment only the point which is nearest of the
   * external vertex is chosen.
   * 
   * @param intersections a list of the pre-calculated intersections points
   * @param seg1 the first segment, which one has the external vertex as second
   *          point
   * @param seg2 the second segment, which one has the external vertex as first
   *          point
   * @return a list of the corrected intersection vertexes
   */
  private List<Vertex> reOrdenate(List<Vertex> intersections, Segment seg1, Segment seg2) {

    double dist1 = -1.0;
    double dist2 = -1.0;

    Vertex interSeg1 = new Vertex();
    Vertex interSeg2 = new Vertex();

    for (int i = 0; i < intersections.size(); ++i) {

      IPoint3d v = intersections.get(i).getCoords();

      if (seg1.between(v)) {
        double x1 = seg1.getSecondPoint().getX() - v.getX();
        double y1 = seg1.getSecondPoint().getY() - v.getY();
        double distSeg1 = Math.sqrt(x1 * x1 + y1 * y1);
        if (dist1 == -1.0) {
          dist1 = distSeg1;
          interSeg1 = intersections.get(i);
        } else if (distSeg1 < dist1) {
          dist1 = distSeg1;
          interSeg1 = intersections.get(i);
        }
      } else if (seg2.between(v)) {
        double x2 = seg2.getFirstPoint().getX() - v.getX();
        double y2 = seg2.getFirstPoint().getY() - v.getY();
        double distSeg2 = Math.sqrt(x2 * x2 + y2 * y2);
        if (dist2 == -1.0) {
          dist2 = distSeg2;
          interSeg2 = intersections.get(i);
        } else if (distSeg2 < dist2) {
          dist2 = distSeg2;
          interSeg2 = intersections.get(i);

        }
      }
    }

    List<Vertex> inter = new ArrayList<Vertex>();
    if (interSeg1.getCoords() != null) {
      inter.add(interSeg1);
    }
    if (interSeg2.getCoords() != null) {
      inter.add(interSeg2);
    }
    return inter;
  }

  /**
   * This method identify and puts a mark on the outer edges.
   */
  private void fillOuterEdges() {
    for (int j = 0; j < outerVertices.size(); ++j) {
      String p1;
      String p2;
      if (j + 1 < outerVertices.size()) {
        p1 = outerVertices.get(j).getId();
        p2 = outerVertices.get(j + 1).getId();
      } else {
        p1 = outerVertices.get(j).getId();
        p2 = outerVertices.get(0).getId();
      }

      Object[] outerEdges = edges.toArray();
      for (int k = 0; k < outerEdges.length; ++k) {
        if (!(((Edge) outerEdges[k]).isOuterEdge())) {
          String vStart = ((Edge) outerEdges[k]).getVStart().getId();
          String vEnd = ((Edge) outerEdges[k]).getVEnd().getId();
          if ((p1.equals(vStart) && p2.equals(vEnd)) || (p2.equals(vStart) && p1.equals(vEnd))) {
            ((Edge) outerEdges[k]).setOuterEdge(true);
            break;
          }
        }
      }
    }
  }

  /**
   * getVoronoiVertice.
   * @param id the label of the requested vertex.
   * @return the vertex which the specified id
   */
  public Vertex getVoronoiVertice(String id) {
    for (int i = 0; i < vertices.size(); ++i) {
      if (vertices.get(i).getId().equals(id)) {
        return vertices.get(i);
      }
    }
    return null;
  }

  /**
   * Analyses if three vertexes forms a collinear set of vertexes. If do,
   * removes the vertex which corresponds to the node.
   */
  @SuppressWarnings("unchecked")
  private void analyseCollinearVetex() {
    for (int i = 0; i < outerVertices.size(); ++i) {
      Vertex v = getVoronoiVertice(outerVertices.get(i).getId());
      List<IPoint3d> vertexList = (List<IPoint3d>) v.getValue("VoronoiPoints");
      for (int j = 0; j < vertexList.size(); ++j) {
        IPoint3d firstP = new IPoint3d();
        IPoint3d secondP = new IPoint3d();
        IPoint3d lastP = new IPoint3d();
        if (j == 0) {
          firstP = vertexList.get(0);
          secondP = vertexList.get(1);
          lastP = vertexList.get(vertexList.size() - 1);
        } else if (j == vertexList.size() - 1) {
          firstP = vertexList.get(j);
          secondP = vertexList.get(0);
          lastP = vertexList.get(j - 1);
        } else {
          firstP = vertexList.get(j);
          secondP = vertexList.get(j + 1);
          lastP = vertexList.get(j - 1);
        }

        Segment s1 = new Segment(firstP, secondP);
        if (s1.collinear(s1, lastP)) {
          vertexList.remove(j);
        }
      }
    }
  }

  /**
   * Returns the Voronoi Points of the specified vertex.
   * 
   * @param id The vertex name
   * @return the Voronoi Points for the specified vertex
   */
  @SuppressWarnings("unchecked")
  public List<IPoint3d> getVoronoiVertices(String id) {
    Vertex vertex;
    List<IPoint3d> v = new ArrayList<IPoint3d>();

    for (int i = 0; i < vertices.size(); i++) {
      vertex = vertices.get(i);
      if (vertex.getId().equals(id)) {
        v = (List<IPoint3d>) vertex.getValue("VoronoiPoints");
      }
    }
    return v;
  }

  /**
   * Returns the Voronoi Points of all the vertexes.
   * 
   * @return the Voronoi Points of all the vertexes
   */
  @SuppressWarnings("unchecked")
  public HashMap<String, List<IPoint3d>> getVoronoiVertices() {
    String id;
    List<IPoint3d> v = new ArrayList<IPoint3d>();
    HashMap<String, List<IPoint3d>> voronoiVertices = new HashMap<String, List<IPoint3d>>();

    for (int i = 0; i < vertices.size(); i++) {
      id = vertices.get(i).getId();
      v = (List<IPoint3d>) vertices.get(i).getValue("VoronoiPoints");
      voronoiVertices.put(id, v);
    }
    return voronoiVertices;
  }

  /**
   * Returns the list of triangles of this triangulation.
   * @return the list of triangles of this triangulation
   */
  public HashMap<Integer, List<IPoint3d>> getT3List() {

    Vector<TriangleD> tri = getTris();

    HashMap<Integer, List<IPoint3d>> triangles = new HashMap<Integer, List<IPoint3d>>();

    for (int i = 0; i < tri.size(); ++i) {
      TriangleD t = tri.elementAt(i);
      EdgeD e = t.getEdge();
      NodeD n1 = e.getP1();
      NodeD n2 = e.getP2();
      NodeD nA = e.getNextE().getP1();
      NodeD nB = e.getNextE().getP2();
      NodeD n3 = null;

      if (nA.getLabel().equals(n1.getLabel()) || nA.getLabel().equals(n2.getLabel())) {
        n3 = nB;
      } else if (nB.getLabel().equals(n1.getLabel()) || nB.getLabel().equals(n2.getLabel())) {
        n3 = nA;
      }

      ArrayList<IPoint3d> triangle = new ArrayList<IPoint3d>();

      triangle.add(new IPoint3d(n1.getX(), n1.getY()));
      triangle.add(new IPoint3d(n2.getX(), n2.getY()));
      triangle.add(new IPoint3d(n3.getX(), n3.getY()));

      triangles.put(i, triangle);
    }

    return triangles;
  }
}
