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

package br.ufmg.dees.insane.ui.rich.crosssection.model;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructFace;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

import java.awt.geom.Area;
import java.awt.geom.GeneralPath;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;

/**
 * This is the CrossSection geometric model. It's composed by a half edge
 * datastructure.
 * 
 * @author deboracordeiro
 * @since 2008
 */
public abstract class CrossSectionGeometricModel implements Serializable {

  private static final long serialVersionUID = 1L;
  private String label;
  private HalfEdgeDataStructure dataStructure = new HalfEdgeDataStructure();
  private IPoint3d centroid;
  private HashMap<String, Object> map = new HashMap<String, Object>();

  /**
   * The Constructor method for this class.
   */
  public CrossSectionGeometricModel() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param dataStructure the Half Edge Data Structure
   */
  public CrossSectionGeometricModel(HalfEdgeDataStructure dataStructure) {
    this.dataStructure = dataStructure;
  }

  /**
   * This method creates edges connecting all vertices.
   */
  public void createEdges() {
    // Creates the edges.
    ConstructEdge me = new ConstructEdge(dataStructure);
    for (int i = 0; i < (dataStructure.getVerticesList().size() - 1); i++) {
      me.addEdge(dataStructure.getVerticesList().get(i), dataStructure.getVerticesList().get(i + 1));
    }
    me.addEdge(dataStructure.getVerticesList().getLast(), dataStructure.getVerticesList().getFirst());
  }

  /**
   * This method creates a face with all edges of the list.
   */
  public void createsFace() {

    // Creates an ArrayList from the linkedList;
    ArrayList<Edge> edgesList = new ArrayList<Edge>();

    for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
      Edge edge = dataStructure.getEdgesList().get(i);
      if (edge.getId() != null) {
        edgesList.add(edge);
      }
    }
    // Creates the face.
    ConstructFace mf = new ConstructFace(this.getDataStructure());
    mf.addFace(dataStructure.getHalfEdgesToFace(edgesList));
  }

  /**
   * This method gets the cross section points of the first loop of each face.
   * 
   * @return pointsList the list
   */
  public ArrayList<IPoint3d> getPointsList() {

    ArrayList<IPoint3d> pointsList = new ArrayList<IPoint3d>();

    for (int i = 0; i < this.getDataStructure().getFacesList().size(); i++) {
      // gets the first loop's points and adds them to the points list;
      ArrayList<IPoint3d> auxPoints = this.getPointsFromLoop(this.getDataStructure().getFacesList().get(i)).get(0);
      pointsList.addAll(auxPoints);

    }

    return pointsList;
  }

  /**
   * This method gets the cross section's points that are necessary to compute
   * the barycenter.
   * 
   * @return pointsList the list
   */
  public ArrayList<IPoint3d> getAllPointsList() {
    ArrayList<IPoint3d> pointsList = new ArrayList<IPoint3d>();

    for (int i = 0; i < this.getDataStructure().getEdgesList().size(); i++) {
      Edge edge = this.getDataStructure().getEdgesList().get(i);

      if (edge.getShapeCurve() != null) {
        if (edge.getShapeCurve() instanceof Circle) {

          IPoint3d pCenter = ((Circle) edge.getShapeCurve()).getCenter();
          double r = ((Circle) edge.getShapeCurve()).getRadius();

          pointsList.add(pCenter);
          pointsList.add(new IPoint3d(pCenter.getX() - r, pCenter.getY(), pCenter.getZ()));
          pointsList.add(new IPoint3d(pCenter.getX(), pCenter.getY() + r, pCenter.getZ()));
          pointsList.add(new IPoint3d(pCenter.getX() + r, pCenter.getY(), pCenter.getZ()));
          pointsList.add(new IPoint3d(pCenter.getX(), pCenter.getY() - r, pCenter.getZ()));

        } else {

          if (edge.getShapeCurve() instanceof Arc) {
            pointsList.add(((Arc) edge.getShapeCurve()).getStart());
            pointsList.add(((Arc) edge.getShapeCurve()).getEnd());
            pointsList.add(((Arc) edge.getShapeCurve()).getCenter());
            pointsList.add(((Arc) edge.getShapeCurve())
                .getAuxiliarPoints()[((Arc) edge.getShapeCurve()).getAuxiliarPoints().length / 2]);
          }

          if (edge.getShapeCurve() instanceof QuadraticCurve) {
            pointsList.add(((QuadraticCurve) edge.getShapeCurve()).getPIni());
            pointsList.add(((QuadraticCurve) edge.getShapeCurve()).getPEnd());
            pointsList.add(((QuadraticCurve) edge.getShapeCurve()).getControlPoint());

          }

          if (edge.getShapeCurve() instanceof CubicCurve) {
            pointsList.add(((CubicCurve) edge.getShapeCurve()).getPIni());
            pointsList.add(((CubicCurve) edge.getShapeCurve()).getPEnd());
            pointsList.add(((CubicCurve) edge.getShapeCurve()).getControlPoint1());
            pointsList.add(((CubicCurve) edge.getShapeCurve()).getControlPoint2());

          }
        }
      }

    }

    for (int i = 0; i < this.getDataStructure().getVerticesList().size(); i++) {
      if (!pointsList.contains(this.getDataStructure().getVerticesList().get(i).getCoords())) {
        pointsList.add(this.getDataStructure().getVerticesList().get(i).getCoords());
      }
    }

    return pointsList;
  }

  /**
   * This method gets the vertices of each loop of a particular face.
   * 
   * @param f the face
   * @return map the HashMap
   */
  public HashMap<Integer, ArrayList<IPoint3d>> getPointsFromLoop(Face f) {

    HashMap<Integer, ArrayList<IPoint3d>> map = new HashMap<Integer, ArrayList<IPoint3d>>();

    for (int i = 0; i < f.getLoopList().size(); i++) {
      ArrayList<IPoint3d> pList = new ArrayList<IPoint3d>();

      for (int k = 0; k < f.getLoopList().get(i).getHalfEdgeList().size(); k++) {
        Edge edge = f.getLoopList().get(i).getHalfEdgeList().get(k).getEdge();
        Vertex v = f.getLoopList().get(i).getHalfEdgeList().get(k).getVertex();
        pList.add(v.getCoords());

        IPoint3d[] auxPoints;

        if (edge.getShapeCurve() != null) {
          if (edge.getShapeCurve() instanceof Circle) {
            auxPoints = ((Circle) edge.getShapeCurve()).getAuxiliarPoints();
          } else {

            if (edge.getShapeCurve() instanceof Arc) {
              auxPoints = ((Arc) edge.getShapeCurve()).getAuxiliarPoints();
            } else {
              auxPoints = edge.getShapeCurve().getDiscrete();
            }

          }

          for (int j = 0; j < auxPoints.length; j++) {
            pList.add(auxPoints[j]);
          }

        }
      }

      map.put(i, pList);
    }

    return map;
  }

  /**
   * This method makes a general path of each loop of a particular face.
   * 
   * @param f the face
   * @return map the HashMap
   */
  public ArrayList<GeneralPath> getGeneralPathsForFace(Face f) {

    HashMap<Integer, ArrayList<IPoint3d>> map = this.getPointsFromLoop(f);

    ArrayList<GeneralPath> gPs = new ArrayList<GeneralPath>();

    // a general path for each loop

    for (int m = 0; m < f.getLoopList().size(); m++) {
      GeneralPath gp = new GeneralPath();
      gp.moveTo(map.get(m).get(0).getX(), map.get(m).get(0).getY());

      for (int p = 1; p < map.get(m).size(); p++) {
        IPoint3d auxp = map.get(m).get(p);
        gp.lineTo(auxp.getX(), auxp.getY());
      }

      gp.closePath();

      // adds the gp at the gp's list
      gPs.add(gp);
    }
    return gPs;
  }

  /**
   * This method makes a general path of each loop of a particular face.
   * 
   * @param divX the divX
   * @param divY the divY
   * @return dataStructure
   */
  public HalfEdgeDataStructure discretize(double divX, double divY) {

    HalfEdgeDataStructure dataStructure = new HalfEdgeDataStructure();

    ArrayList<IPoint3d> pointList = new ArrayList<IPoint3d>();

    pointList = this.getPointsList();

    double maxX = this.calculeMaxX(pointList);
    double minX = this.calculeMinX(pointList);

    double deltaX = Math.abs(maxX - minX);

    double dx = deltaX / divX;

    double maxY = this.calculeMaxY(pointList);
    double minY = this.calculeMinY(pointList);

    double deltaY = Math.abs(maxY - minY);

    double dy = deltaY / divY;

    double dz = 1.0;

    LinkedList<Edge> edgesList = new LinkedList<Edge>();

    for (int g = 0; g < this.getDataStructure().getFacesList().size(); g++) {
      Face f = this.getDataStructure().getFacesList().get(g);

      ArrayList<GeneralPath> gPs = this.getGeneralPathsForFace(f);

      double z = this.getDataStructure().getFacesList().get(g).getLoopList().getFirst().getHalfEdgeList().get(0)
          .getVertex().getCoords().getZ();

      // Vertices
      LinkedList<Vertex> vList = new LinkedList<Vertex>();
      int auxIdVertex = 1;
      for (int i = 0; i <= divX; i++) {
        for (int j = 0; j <= divY; j++) {
          vList.add(new Vertex("" + (auxIdVertex), new IPoint3d(minX + dx * i, minY + dy * j, z)));
          auxIdVertex++;
        }
      }

      LinkedList<Edge> eList = new LinkedList<Edge>();
      int auxIdEdge = 1;

      // Vertical Edges
      for (int i = 0; i <= divX; i++) {
        for (int j = 0; j < divY; j++) {

          eList.add(new Edge("" + (auxIdEdge), vList.get((int) (j + (divY + 1) * i)),
              vList.get((int) ((j + 1) + (divY + 1) * i))));

          // System.out.println("Edge: V " + auxIDEdge + " vi: " +
          // vList.get(j + (divY + 1) * i).getId() + " vf: " +
          // vList.get(((j + 1) + (divY + 1) * i)).getId());
          auxIdEdge++;

        }
      }

      // Horizontal Edges
      for (int j = 0; j <= divY; j++) {
        for (int i = 0; i < divX; i++) {
          eList.add(new Edge("" + (auxIdEdge), vList.get((int) (j + (divY + 1) * i)),
              vList.get((int) (j + (divY + 1) * (i + 1)))));

          // System.out.println("Edge: H " + auxIDEdge + " vi: " +
          // vList.get(j + (divY + 1) * i).getId() + " vf: " +
          // vList.get(j + (divY + 1) * (i + 1)).getId());
          auxIdEdge++;

        }
      }

      LinkedList<Face> fList = new LinkedList<Face>();
      LinkedList<Vertex> verticesList = new LinkedList<Vertex>();

      int aux2 = 0;
      for (int i = 0; i < divX; i++) {
        for (int j = 0; j < divY; j++) {
          // MaterialPoint matPointP = new MaterialPoint();
          IPoint3d p = new IPoint3d(minX + dx / 2 + i * dx, minY + dy / 2 + j * dy, z);
          // matPointP.setPoint(p);
          // matPointP.setVolume(dx, dy, dz);
          // matPointP.setLabel("" + (aux2 + 1));

          // if control is false, p is not part of the face;
          boolean control = false;
          if (gPs.get(0).contains(p.getX(), p.getY())) {
            control = true;

            // checks if p is at one of the holes
            if (gPs.size() > 1) {
              for (int k = 1; k < gPs.size(); k++) {
                if (gPs.get(k).contains(p.getX(), p.getY())) {
                  control = false;
                }
              }
            }

          }

          if (control) {
            LinkedList<HalfEdge> halfEdgeList = new LinkedList<HalfEdge>();

            eList.add(new Edge("" + (auxIdEdge), vList.get((int) (j + (divY + 1) * i)),
                vList.get((int) ((j + 1) + (divY + 1) * i))));

            Edge e1 = eList.get((int) ((divX + 1) * divY + i + divX * j));
            Edge e2 = eList.get((int) (j + divY * (i + 1)));
            Edge e3 = eList.get((int) (((divX + 1) * divY + i + divX * j) + divX));
            Edge e4 = eList.get((int) (j + divY * i));

            halfEdgeList.add(e1.getRightHalfEdge());
            halfEdgeList.add(e2.getRightHalfEdge());
            halfEdgeList.add(e3.getLeftHalfEdge());
            halfEdgeList.add(e4.getLeftHalfEdge());

            e1.getValues().put("isIn", true);
            e2.getValues().put("isIn", true);
            e3.getValues().put("isIn", true);
            e4.getValues().put("isIn", true);

            e1.getRightHalfEdge().getVertex().getValues().put("isIn", true);
            e2.getRightHalfEdge().getVertex().getValues().put("isIn", true);
            e3.getLeftHalfEdge().getVertex().getValues().put("isIn", true);
            e4.getLeftHalfEdge().getVertex().getValues().put("isIn", true);

            Loop loop = new Loop();
            loop.setHalfEdgeList(halfEdgeList);
            Face face = new Face("" + (aux2 + 1), loop);
            face.setValue("point", p);
            face.setValue("dx", dx);
            face.setValue("dy", dy);
            face.setValue("dz", dz);

            fList.add(face);

            // materialPointList.add(matPointP);
            // matPointP.setMaterial(((Material)
            // crossSection.getDataStructure().getFacesList().get(g).getValue("material")));

            aux2++;
          }

        }

        for (int h = 0; h < eList.size(); h++) {
          if (eList.get(h).getValues().get("isIn") != null) {
            edgesList.add(eList.get(h));
          }
        }

        for (int d = 0; d < vList.size(); d++) {
          if (vList.get(d).getValues().get("isIn") != null) {
            verticesList.add(vList.get(d));
          }
        }

      }

      for (int i = 0; i < fList.size(); i++) {
        // fList.get(i).setValue("material", ((Material)
        // crossSection.getDataStructure().getFacesList().get(g).getValue("material")));
        fList.get(i).setValue("materialLabel", this.getDataStructure().getFacesList().get(g).getValue("materialLabel"));
      }

      dataStructure.getFacesList().addAll(fList);
      dataStructure.setEdgesList(edgesList);
      dataStructure.setVerticesList(verticesList);
    }

    return dataStructure;
  }

  /**
   * This method verifies if the faces composing this model intersects each
   * other.
   * 
   * @return boolean
   */
  public boolean isModelValid() {

    boolean control = true;

    for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
      Area a = new Area(this.getGeneralPathsForFace(dataStructure.getFacesList().get(i)).get(0));

      for (int j = 0; j < dataStructure.getFacesList().size(); j++) {
        if (i != j) {
          Area b = new Area(this.getGeneralPathsForFace(dataStructure.getFacesList().get(j)).get(0));
          a.intersect(b);
          if (!a.isEmpty()) {
            control = false;
            i = dataStructure.getFacesList().size();
            j = i;
          }
        }
      }
    }

    return control;
  }

  /**
   * This method verifies if the edges composing this model have at least one
   * vertex in common.
   * 
   * @return boolean
   */
  public boolean isModelValid2() {

    int control = 0;

    int size = dataStructure.getFacesList().size();
    if (size > 1) {
      for (int i = 0; i < size; i++) {
        Face a = dataStructure.getFacesList().get(i);

        for (int j = 0; j < dataStructure.getFacesList().size(); j++) {
          if (i != j) {

            Face b = dataStructure.getFacesList().get(j);

            for (int k = 0; k < dataStructure.getVertices(a).size(); k++) {
              for (int k2 = 0; k2 < dataStructure.getVertices(b).size(); k2++) {
                if (dataStructure.getVertices(a).get(k).equals(dataStructure.getVertices(b).get(k2))) {
                  control++;
                  k = dataStructure.getVertices(a).size();
                  k2 = k;
                }
              }

            }

          }
        }
      }
    } else {
      control = dataStructure.getFacesList().size();

    }

    if (control < dataStructure.getFacesList().size()) {
      return false;
    }
    return true;
  }

  /**
   * Calculates the maxX.
   * 
   * @param pointList the points list.
   * @return maxX the maximum x.
   */
  public double calculeMaxX(ArrayList<IPoint3d> pointList) {
    double maxX = pointList.get(0).getX();
    for (int i = 0; i < pointList.size(); i++) {

      if (pointList.get(i).getX() >= maxX) {

        maxX = pointList.get(i).getX();

      } // end of if
    } // end of for
    return maxX;
  } // end of cauculeMaxX

  /**
   * Calculates the maxY.
   * 
   * @param pointList the points list.
   * @return maxY the maximum y.
   */
  public double calculeMaxY(ArrayList<IPoint3d> pointList) {
    double maxY = pointList.get(0).getY();
    for (int i = 0; i < pointList.size(); i++) {

      if (pointList.get(i).getY() >= maxY) {

        maxY = pointList.get(i).getY();

      } // end of if
    } // end of for
    return maxY;
  } // end of cauculeMaxY

  /**
   * Calculates the maxZ.
   * 
   * @param pointList the points list.
   * @return maxZ the maximum z.
   */
  public double calculeMaxZ(ArrayList<IPoint3d> pointList) {
    double maxZ = pointList.get(0).getZ();
    for (int i = 0; i < pointList.size(); i++) {

      if (pointList.get(i).getZ() >= maxZ) {

        maxZ = pointList.get(i).getZ();

      } // end of if
    } // end of for
    return maxZ;
  } // end of cauculeMaxZ

  /**
   * Calculates the minX.
   * 
   * @param pointList the points list.
   * @return minX the minimum x.
   */
  public double calculeMinX(ArrayList<IPoint3d> pointList) {
    double minX = pointList.get(0).getX();
    for (int i = 0; i < pointList.size(); i++) {

      if (pointList.get(i).getX() <= minX) {

        minX = pointList.get(i).getX();

      } // end of if
    } // end of for

    return minX;
  } // end of cauculeMinX

  /**
   * Calculates the minY.
   * 
   * @param pointList the points list.
   * @return minY the minimum y.
   */
  public double calculeMinY(ArrayList<IPoint3d> pointList) {
    double minY = pointList.get(0).getY();
    for (int i = 0; i < pointList.size(); i++) {

      if (pointList.get(i).getY() <= minY) {

        minY = pointList.get(i).getY();

      } // end of if
    } // end of for

    return minY;
  } // end of cauculeMinY

  /**
   * The abstract method that calculates the cross section properties. Each
   * geometric model has it's own way of calculating it.
   * 
   * @return (PrescribedDegeneration) this.getDegeneration()
   */
  public HashMap<String, Double> calculateProperties() {
    double totalArea = 0.0;
    double totalIx = 0.0;
    double totalIy = 0.0;
    double totalQx = 0.0;
    double totalQy = 0.0;
    double totalIxy = 0.0;

    for (int g = 0; g < this.getDataStructure().getFacesList().size(); g++) {

      Face f = this.getDataStructure().getFacesList().get(g);

      HashMap<Integer, ArrayList<IPoint3d>> map = this.getPointsFromLoop(f);

      for (int t = 0; t < f.getLoopList().size(); t++) {

        double auxArea = 0.0;
        double auxIx = 0.0;
        double auxIy = 0.0;
        double auxQy = 0.0;
        double auxQx = 0.0;
        double auxIxy = 0.0;

        ArrayList<IPoint3d> pointList = map.get(t);
        double size = pointList.size();

        IPoint3d p = pointList.get(0);
        pointList.add(p);

        // only works if the points are given in counter-clock-wise
        // sense.
        for (int i = 0; i < size; i++) {

          IPoint3d p1 = pointList.get(i);
          IPoint3d p2 = pointList.get(i + 1);

          // straight-line parametric equations
          // x = xi + t*(xf - xi)
          // y = yi + t*(yf - yi)

          double xi = p1.getX();
          double yi = p1.getY();
          double xf = p2.getX();
          double yf = p2.getY();

          // area
          // applying Green's Theorem... t = [0,1]
          double c = xi * (yf - yi) - yi * (xf - xi);
          auxArea = auxArea + c;

          // geometric center
          double qy = ((yf - yi) * (xf * xf + xf * xi + xi * xi)) / 6.0;
          auxQy += qy;
          double qx = ((xi - xf) * (yf * yf + yf * yi + yi * yi)) / 6.0;
          auxQx += qx;

          // ix
          // applying Green's Theorem... t = [0,1]
          double x = ((xi - xf) * (yf + yi) * (yf * yf + yi * yi)) / 12.0;
          auxIx += x;
          // iy
          // applying Green's Theorem... t = [0,1]
          double y = ((yf - yi) * (xf + xi) * (xf * xf + xi * xi)) / 12.0;
          auxIy += y;

          // ixy
          // applying Green's Theorem... t = [0,1]
          // double xy = (yf - yi) * (xf * xf * yf * yf - xi * xi *
          // yi* yi) / 4.0;

          double xy = (yf - yi) / 2.0 * (yi * (xi * xi + xi * (xf - xi) + (xf - xi) * (xf - xi) / 3.0)
              + (yf - yi) * (xi * xi / 2.0 + 2.0 * xi * (xf - xi) / 3.0 + (xf - xi) * (xf - xi) / 4.0));

          auxIxy += xy;

        }
        // area
        double area = 0.5 * auxArea;

        totalArea += area;
        // Moment of inertia (0.0 ,0.0)
        totalIx += auxIx;
        totalIy += auxIy;
        // Product of inertia (0.0 ,0.0)
        totalQy += auxQy;
        totalQx += auxQx;
        totalIxy += auxIxy;

      }

    }

    // geometric center
    double xC = totalQy / totalArea;
    double yC = totalQx / totalArea;

    this.setCentroid(new IPoint3d(xC, yC, 0.0));

    // Moment of inertia (xC, yC)
    // applying Parallel Axis Theorem... (iC = i - area * d * d)
    double icx = totalIx - totalArea * yC * yC;
    double icy = totalIy - totalArea * xC * xC;

    // Product of inertia (xC, yC)
    // applying Parallel Axis Theorem... (iC = i - area * d * d)
    double icxy = totalIxy - totalArea * yC * xC;

    HashMap<String, Double> map = new HashMap<String, Double>();

    map.put("AREA", Math.abs(totalArea));
    map.put("Icx", Math.abs(icx));
    map.put("Icy", Math.abs(icy));
    map.put("Icz", Math.abs(icx + icy));
    map.put("Icxy", icxy);
    map.put("FormFactorY", 0.0);

    map.put("Ix", totalIx);
    map.put("Iy", totalIy);
    map.put("Iz", (totalIx + totalIy));
    map.put("Ixy", totalIxy);

    System.out.println("Icxy: " + icxy);
    System.out.println("Ixy: " + totalIxy);

    map.put("xc", xC);
    map.put("yc", yC);

    return map;
  }

  /**
   * Returns the dataStructure.
   * @return the dataStructure
   */
  public HalfEdgeDataStructure getDataStructure() {
    return dataStructure;
  }

  /**
   * Sets the dataStructure.
   * @param dataStructure the dataStructure to set
   */
  public void setDataStructure(HalfEdgeDataStructure dataStructure) {
    this.dataStructure = dataStructure;
  }

  /**
   * Returns the centroid.
   * @return the centroid
   */
  public IPoint3d getCentroid() {
    return centroid;
  }

  /**
   * Sets the centroid.
   * @param centroid the centroid to set
   */
  public void setCentroid(IPoint3d centroid) {
    this.centroid = centroid;
  }

  /**
   * Returns the map.
   * @return the map
   */
  public HashMap<String, Object> getMap() {
    return map;
  }

  /**
   * Sets the map.
   * @param map the map to set
   */
  public void setMap(HashMap<String, Object> map) {
    this.map = map;
  }

  /**
   * Returns the label.
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * Sets the label.
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

}
