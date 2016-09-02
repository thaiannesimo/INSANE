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

package br.ufmg.dees.insane.geometry.meshboundary;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Group;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.L3Curve;
import br.ufmg.dees.insane.util.geometry.L4Curve;
import br.ufmg.dees.insane.util.geometry.LinearCurve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * A class to represent the boundary of a plane region.
 * 
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel
 *         Silva Penna.
 * @since February, 2015.
 */
public class Boundary {

  private HalfEdgeDataStructure originalDataStructure;
  private HalfEdgeDataStructure newDataStructure;
  private LinkedList<IPoint3d> boundaryNodes = new LinkedList<IPoint3d>();
  private LinkedList<Hole> holes = new LinkedList<Hole>();

  /**
   * The default constructor.
   * 
   * @param dataStructure The dataStructure to be set.
   */
  public Boundary(HalfEdgeDataStructure dataStructure) {
    super();
    this.originalDataStructure = dataStructure;
  }

  /**
   * @return dataStructure
   */
  public HalfEdgeDataStructure getOriginalDataStructure() {
    return originalDataStructure;
  }

  /**
   * @param dataStructure The dataStructure to be set.
   */
  public void setOriginalDataStructure(HalfEdgeDataStructure dataStructure) {
    this.originalDataStructure = dataStructure;
  }

  /**
   * @return newDataStructure
   */
  public HalfEdgeDataStructure getNewDataStructure() {
    return newDataStructure;
  }

  /**
   * @return newNodes
   */
  public LinkedList<IPoint3d> getBoundaryNodes() {
    return boundaryNodes;
  }

  /**
   * A method to divide the boundary of a region in edges of size l.
   * 
   * @param l The size of the edges of the new boundary.
   */
  public void divideBoundary(double l) {

    if (originalDataStructure.getFacesList().getFirst().getLoopList().getFirst().getHalfEdgeList()
        .get(0).getEdge().getShapeCurve() instanceof Circle) {

      Circle curve = (Circle) originalDataStructure.getFacesList().getFirst().getLoopList()
          .getFirst().getHalfEdgeList().get(0).getEdge().getShapeCurve().clone();
      int np = (int) Math.round(curve.getRadius() * 2 * Math.PI / l);

      if (np < 3) {
        np = 3;
      }

      curve.setNParts(np);
      for (int k = 0; k < np; k++) {
        boolean add = false;
        if (boundaryNodes.isEmpty()) {
          add = true;
        } else {
          if (!(curve.getDiscrete()[k].distance(boundaryNodes.getFirst()) < 0.000000000001
              || curve.getDiscrete()[k].distance(boundaryNodes.getLast()) < 0.000000000001)) {
            add = true;
          }
        }
        if (add) {
          boundaryNodes.add(curve.getDiscrete()[k]);
        }
      }

    } else {

      ArrayList<Edge> outerEdges = new ArrayList<Edge>();
      ArrayList<Edge> innerEdges = new ArrayList<Edge>();

      for (int i = 0; i < originalDataStructure.getFacesList().size(); i++) {
        for (int j = 0; j < originalDataStructure.getFacesList().get(i).getLoopList().getFirst()
            .getHalfEdgeList().size(); j++) {

          Edge edgeAux = originalDataStructure.getFacesList().get(i).getLoopList().getFirst()
              .getHalfEdgeList().get(j).getEdge();

          boolean alreadyExists = false;

          for (int e = 0; e < outerEdges.size(); e++) {
            if (edgeAux.isSimilarTo(outerEdges.get(e))) {
              edgeAux = outerEdges.get(e);
              alreadyExists = true;
              break;
            }
          }

          if (alreadyExists) {
            outerEdges.remove(edgeAux);
            innerEdges.add(edgeAux);
          } else {
            outerEdges.add(edgeAux);
          }

        }
      }

      for (int i = 0; i < innerEdges.size(); i++) {

        Curve curve = innerEdges.get(i).getShapeCurve();

        if (curve == null) {
          curve = new LinearCurve(innerEdges.get(i).getVStart().getCoords(),
              innerEdges.get(i).getVEnd().getCoords());
        }

        double edgeLenght;

        try {
          innerEdges.get(i).getShapeCurve().setNParts(150);
          edgeLenght = 0;
          for (int j = 1; j < innerEdges.get(i).getShapeCurve().getDiscrete().length; j++) {
            edgeLenght += innerEdges.get(i).getShapeCurve().getDiscrete()[j]
                .distance(innerEdges.get(i).getShapeCurve().getDiscrete()[j - 1]);
          }
        } catch (Exception e) {
          edgeLenght = innerEdges.get(i).getLength();
        }

        int np = (int) Math.round(edgeLenght / (l * 0.75));

        if (np == 0) {
          np = 1;
        }
        curve.setNParts(np);

        for (int k = 0; k <= np; k++) {
          originalDataStructure.getVerticesList().add(new Vertex("", curve.getDiscrete()[k]));
        }

      }

      ArrayList<Edge> outerEdgesInOrder = new ArrayList<Edge>();

      outerEdgesInOrder.add(outerEdges.get(0));
      outerEdges.remove(0);

      while (outerEdges.size() > 0) {

        for (int i = 0; i < outerEdges.size(); i++) {

          if (outerEdgesInOrder.get(outerEdgesInOrder.size() - 1).getVStart()
              .isTheSame(outerEdges.get(i).getVStart())
              || outerEdgesInOrder.get(outerEdgesInOrder.size() - 1).getVStart()
                  .isTheSame(outerEdges.get(i).getVEnd())
              || outerEdgesInOrder.get(outerEdgesInOrder.size() - 1).getVEnd()
                  .isTheSame(outerEdges.get(i).getVStart())
              || outerEdgesInOrder.get(outerEdgesInOrder.size() - 1).getVEnd()
                  .isTheSame(outerEdges.get(i).getVEnd())) {

            outerEdgesInOrder.add(outerEdges.get(i));
            outerEdges.remove(i);
            i += -1;

          }

        }

      }

      // System.out.println("outerEdgesInOrder " + outerEdgesInOrder.size());

      LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
      heList = this.originalDataStructure.getHalfEdgesToFace(outerEdgesInOrder);

      Loop loop = new Loop();
      loop.setHalfEdgeList(heList);

      Face faceAux = new Face("", loop);

      // System.out.println("heList " + heList.size());

      Curve[] curveList = new Curve[faceAux.getLoopList().getFirst().getHalfEdgeList().size()];
      for (int i = 0; i < faceAux.getLoopList().getFirst().getHalfEdgeList().size(); i++) {

        double edgeLenght = faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
            .getLength();

        try {
          faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve()
              .setNParts(150);
          edgeLenght = 0;
          for (int j = 1; j < faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
              .getShapeCurve().getDiscrete().length; j++) {
            edgeLenght += faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
                .getShapeCurve().getDiscrete()[j]
                    .distance(faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
                        .getShapeCurve().getDiscrete()[j - 1]);
          }
        } catch (Exception e) {
          edgeLenght = faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
              .getLength();
        }

        int np = (int) Math.round(edgeLenght / l);

        if (np == 0) {
          np = 1;
        }

        IPoint3d pIni = faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
            .getVStart().getCoords();
        IPoint3d pEnd = faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
            .getVEnd().getCoords();

        try {
          faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve()
              .setNParts(1);
          pIni = faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve()
              .getDiscrete()[0];
          pEnd = faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve()
              .getDiscrete()[1];
        } catch (Exception e) {
          // TODO: handle exception
        }

        Vertex vAux1Start = new Vertex();
        Vertex vAux1End = new Vertex();
        vAux1Start.setCoords(pIni);
        vAux1End.setCoords(pEnd);

        boolean invert;

        if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getVertex()
            .isTheSame(vAux1Start)) {
          invert = false;
        } else {
          invert = true;
        }

        if (invert) {
          if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
              .getShapeCurve() instanceof L4Curve) {
            L4Curve curve = (L4Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i)
                .getEdge().getShapeCurve().clone();
            curve.invert();
            curve.setNParts(np);
            curveList[i] = curve;

          } else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
              .getShapeCurve() instanceof L3Curve) {
            L3Curve curve = (L3Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i)
                .getEdge().getShapeCurve().clone();
            curve.invert();
            curve.setNParts(np);
            curveList[i] = curve;

          } else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
              .getShapeCurve() instanceof CubicCurve) {
            CubicCurve curve = (CubicCurve) faceAux.getLoopList().getFirst().getHalfEdgeList()
                .get(i).getEdge().getShapeCurve().clone();
            curve.invert();
            curve.setNParts(np);
            curveList[i] = curve;

          } else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
              .getShapeCurve() instanceof QuadraticCurve) {
            QuadraticCurve curve = (QuadraticCurve) faceAux.getLoopList().getFirst()
                .getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
            curve.invert();
            curve.setNParts(np);
            curveList[i] = curve;

          } else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
              .getShapeCurve() instanceof Arc) {
            Arc curve = (Arc) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
                .getShapeCurve().clone();
            curve.invert();
            curve.setNParts(np);
            curveList[i] = curve;

          } else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
              .getShapeCurve() instanceof Group) {
            Group curve = (Group) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i)
                .getEdge().getShapeCurve().clone();
            curve.invert();
            curve.setNParts(np);
            curveList[i] = curve;

          } else {
            LinearCurve curve = new LinearCurve(pIni, pEnd);
            curve.invert();
            curve.setNParts(np);
            curveList[i] = curve;
          }

        } else {

          if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
              .getShapeCurve() instanceof L4Curve) {
            L4Curve curve = (L4Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i)
                .getEdge().getShapeCurve().clone();
            curve.setNParts(np);
            curveList[i] = curve;

          } else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
              .getShapeCurve() instanceof L3Curve) {
            L3Curve curve = (L3Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i)
                .getEdge().getShapeCurve().clone();
            curve.setNParts(np);
            curveList[i] = curve;

          } else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
              .getShapeCurve() instanceof CubicCurve) {
            CubicCurve curve = (CubicCurve) faceAux.getLoopList().getFirst().getHalfEdgeList()
                .get(i).getEdge().getShapeCurve().clone();
            curve.setNParts(np);
            curveList[i] = curve;

          } else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
              .getShapeCurve() instanceof QuadraticCurve) {
            QuadraticCurve curve = (QuadraticCurve) faceAux.getLoopList().getFirst()
                .getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
            curve.setNParts(np);
            curveList[i] = curve;

          } else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
              .getShapeCurve() instanceof Arc) {
            Arc curve = (Arc) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
                .getShapeCurve().clone();
            curve.setNParts(np);
            curveList[i] = curve;

          } else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
              .getShapeCurve() instanceof Group) {
            Group curve = (Group) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i)
                .getEdge().getShapeCurve().clone();
            curve.setNParts(np);
            curveList[i] = curve;

          } else {
            LinearCurve curve = new LinearCurve(pIni, pEnd);
            curve.setNParts(np);
            curve.setNParts(np);
            curveList[i] = curve;
          }

        }

        for (int k = 0; k <= np; k++) {
          boolean add = false;
          if (boundaryNodes.isEmpty()) {
            add = true;
          } else {
            if (!(curveList[i].getDiscrete()[k].distance(boundaryNodes.getFirst()) < 0.000000000001
                || curveList[i].getDiscrete()[k]
                    .distance(boundaryNodes.getLast()) < 0.000000000001)) {
              add = true;
            }
          }
          if (add) {
            boundaryNodes.add(curveList[i].getDiscrete()[k]);
          }

        }

      }

    }

    newDataStructure = new HalfEdgeDataStructure();
    ConstructVertex opMV = new ConstructVertex(newDataStructure);
    for (int i = 0; i < boundaryNodes.size(); i++) {
      opMV.addVertex(boundaryNodes.get(i));
    }

    computeHoles(l);

    for (int i = 0; i < originalDataStructure.getVerticesList().size(); i++) {
      boolean add = true;
      if (originalDataStructure.getVerticesList().get(i).isCtrlVertex()) {
        add = false;
      }
      // for (int j = 0; j < newDataStructure.getVerticesList().size(); j++) {
      // if
      // (originalDataStructure.getVerticesList().get(i).getCoords().distance(newDataStructure.getVerticesList().get(j).getCoords())
      // < 0.7 * l) {
      // add = false;
      // if (!add) {
      // break;
      // }
      // }
      // }
      if (add) {
        add = checkBoundary(originalDataStructure.getVerticesList().get(i).getCoords());
      }
      if (add) {
        newDataStructure.getVerticesList().add(i, originalDataStructure.getVerticesList().get(i));
      }
    }

  }

  /**
   * Computes and creates the holes.
   * 
   * @param l The size of the edges of the new boundaries.
   */
  private void computeHoles(double l) {

    for (int f = 0; f < originalDataStructure.getFacesList().size(); f++) {
      for (int h = 1; h < originalDataStructure.getFacesList().get(f).getLoopList().size(); h++) {

        ArrayList<Edge> edgeList = new ArrayList<Edge>();

        for (int t = 0; t < originalDataStructure.getFacesList().get(f).getLoopList().get(h)
            .getHalfEdgeList().size(); t++) {
          edgeList.add(originalDataStructure.getFacesList().get(f).getLoopList().get(h)
              .getHalfEdgeList().get(t).getEdge());
        }

        if (originalDataStructure.getFacesList().get(f).getLoopList().get(h).getHalfEdgeList()
            .get(0).getEdge().getShapeCurve() instanceof Circle) {

          Circle curve = (Circle) originalDataStructure.getFacesList().get(f).getLoopList().get(h)
              .getHalfEdgeList().get(0).getEdge().getShapeCurve().clone();
          int np = (int) Math.round(curve.getRadius() * 2 * Math.PI / (l * 0.75));

          if (np < 3) {
            np = 3;
          }

          curve.setNParts(np);

          LinkedList<IPoint3d> pList = new LinkedList<IPoint3d>();

          for (int k = 0; k < np; k++) {

            // boolean add = true;

            // for (int i = 0; i <
            // originalDataStructure.getVerticesList().size(); i++) {
            // if
            // (originalDataStructure.getVerticesList().get(i).getCoords().distance(curve.getDiscrete()[k])
            // < l * 0.7) {
            // add = false;
            // if (!add) {
            // break;
            // }
            // }
            // }
            //
            // if (add) {
            newDataStructure.getVerticesList().add(new Vertex("", curve.getDiscrete()[k]));
            // }

            pList.add(curve.getDiscrete()[k]);
            holes.add(new Hole(pList));

          }

          newDataStructure.getVerticesList().add(new Vertex("", curve.getCenter()));

        } else {

          LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
          heList = this.originalDataStructure.getHalfEdgesToFace(edgeList);

          Loop loop = new Loop();
          loop.setHalfEdgeList(heList);

          LinkedList<IPoint3d> aux = new LinkedList<IPoint3d>();

          // for (int j = 0; j < loop.getHalfEdgeList().size(); j++) {
          // aux.add(loop.getHalfEdgeList().get(j).getVertex().getCoords());
          // }
          //
          // holes.add(new Hole(aux));

          Face faceAux = new Face("", loop);

          Curve[] curveList = new Curve[faceAux.getLoopList().getFirst().getHalfEdgeList().size()];
          for (int i = 0; i < faceAux.getLoopList().getFirst().getHalfEdgeList().size(); i++) {

            double edgeLenght;

            try {
              faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve()
                  .setNParts(150);
              edgeLenght = 0;
              for (int j = 1; j < faceAux.getLoopList().getFirst().getHalfEdgeList().get(i)
                  .getEdge().getShapeCurve().getDiscrete().length; j++) {
                edgeLenght += faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
                    .getShapeCurve().getDiscrete()[j]
                        .distance(faceAux.getLoopList().getFirst().getHalfEdgeList().get(j)
                            .getEdge().getShapeCurve().getDiscrete()[j - 1]);
              }
            } catch (Exception e) {
              edgeLenght = faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
                  .getLength();
            }

            int np = (int) Math.round(edgeLenght / (l * 0.75));

            if (np == 0) {
              np = 1;
            }

            IPoint3d pIni = faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
                .getVStart().getCoords();
            IPoint3d pEnd = faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
                .getVEnd().getCoords();

            try {
              faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve()
                  .setNParts(1);
              pIni = faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
                  .getShapeCurve().getDiscrete()[0];
              pEnd = faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
                  .getShapeCurve().getDiscrete()[1];
            } catch (Exception e) {
              // TODO: handle exception
            }

            Vertex vAux1Start = new Vertex();
            Vertex vAux1End = new Vertex();
            vAux1Start.setCoords(pIni);
            vAux1End.setCoords(pEnd);

            boolean invert;

            if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getVertex()
                .isTheSame(vAux1Start)) {
              invert = false;
            } else {
              invert = true;
            }

            if (invert) {
              if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
                  .getShapeCurve() instanceof L4Curve) {
                L4Curve curve = (L4Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i)
                    .getEdge().getShapeCurve().clone();
                curve.invert();
                curve.setNParts(np);
                curveList[i] = curve;

              } else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
                  .getShapeCurve() instanceof L3Curve) {
                L3Curve curve = (L3Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i)
                    .getEdge().getShapeCurve().clone();
                curve.invert();
                curve.setNParts(np);
                curveList[i] = curve;

              } else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
                  .getShapeCurve() instanceof CubicCurve) {
                CubicCurve curve = (CubicCurve) faceAux.getLoopList().getFirst().getHalfEdgeList()
                    .get(i).getEdge().getShapeCurve().clone();
                curve.invert();
                curve.setNParts(np);
                curveList[i] = curve;

              } else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
                  .getShapeCurve() instanceof QuadraticCurve) {
                QuadraticCurve curve = (QuadraticCurve) faceAux.getLoopList().getFirst()
                    .getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
                curve.invert();
                curve.setNParts(np);
                curveList[i] = curve;

              } else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
                  .getShapeCurve() instanceof Arc) {
                Arc curve = (Arc) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i)
                    .getEdge().getShapeCurve().clone();
                curve.invert();
                curve.setNParts(np);
                curveList[i] = curve;

              } else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
                  .getShapeCurve() instanceof Group) {
                Group curve = (Group) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i)
                    .getEdge().getShapeCurve().clone();
                curve.invert();
                curve.setNParts(np);
                curveList[i] = curve;

              } else {
                LinearCurve curve = new LinearCurve(pIni, pEnd);
                curve.invert();
                curve.setNParts(np);
                curveList[i] = curve;
              }

            } else {

              if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
                  .getShapeCurve() instanceof L4Curve) {
                L4Curve curve = (L4Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i)
                    .getEdge().getShapeCurve().clone();
                curve.setNParts(np);
                curveList[i] = curve;

              } else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
                  .getShapeCurve() instanceof L3Curve) {
                L3Curve curve = (L3Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i)
                    .getEdge().getShapeCurve().clone();
                curve.setNParts(np);
                curveList[i] = curve;

              } else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
                  .getShapeCurve() instanceof CubicCurve) {
                CubicCurve curve = (CubicCurve) faceAux.getLoopList().getFirst().getHalfEdgeList()
                    .get(i).getEdge().getShapeCurve().clone();
                curve.setNParts(np);
                curveList[i] = curve;

              } else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
                  .getShapeCurve() instanceof QuadraticCurve) {
                QuadraticCurve curve = (QuadraticCurve) faceAux.getLoopList().getFirst()
                    .getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
                curve.setNParts(np);
                curveList[i] = curve;

              } else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
                  .getShapeCurve() instanceof Arc) {
                Arc curve = (Arc) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i)
                    .getEdge().getShapeCurve().clone();
                curve.setNParts(np);
                curveList[i] = curve;

              } else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
                  .getShapeCurve() instanceof Group) {
                Group curve = (Group) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i)
                    .getEdge().getShapeCurve().clone();
                curve.setNParts(np);
                curveList[i] = curve;

              } else {
                LinearCurve curve = new LinearCurve(pIni, pEnd);
                curve.setNParts(np);
                curve.setNParts(np);
                curveList[i] = curve;
              }

            }

            for (int k = 0; k <= np; k++) {
              boolean add = false;
              if (newDataStructure.getVerticesList().isEmpty()) {
                add = true;
              } else {
                if (!(curveList[i].getDiscrete()[k].distance(
                    newDataStructure.getVerticesList().getFirst().getCoords()) < 0.000000000001
                    || curveList[i].getDiscrete()[k].distance(newDataStructure.getVerticesList()
                        .getLast().getCoords()) < 0.000000000001)) {
                  add = true;
                }
              }
              if (add) {
                newDataStructure.getVerticesList()
                    .add(new Vertex("", curveList[i].getDiscrete()[k]));
                aux.add(curveList[i].getDiscrete()[k]);
              }

            }

          }

          holes.add(new Hole(aux));

        }

      }
    }

  }

  /**
   * A method to check if a point is inside the boundary and outside the holes.
   * 
   * @param p The point to be checked.
   * @return true if the point is acceptable, false otherwise.
   */
  public boolean checkBoundary(IPoint3d p) {

    boolean ok = p.isPointInPolygon(boundaryNodes);

    if (ok) {

      for (int i = 0; i < holes.size(); i++) {

        ok = holes.get(i).checkHole(p);

        if (!ok) {
          break;
        }

      }

    }

    return ok;
  }

}
