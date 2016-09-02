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

package br.ufmg.dees.insane.ui.rich.mesh.isoparametricmapping.mesh;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.femmodel.shape.T10;
import br.ufmg.dees.insane.ui.rich.mesh.isoparametricmapping.coordinates.Csi3Mesh;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.L3Curve;
import br.ufmg.dees.insane.util.geometry.L4Curve;
import br.ufmg.dees.insane.util.geometry.LinearCurve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * A class to represent the mesh in the global coordinate system for triangles.
 * 
 * @author Gabriel Neves Alves Ferreira, Gabriel de Oliveira Ribeiro, Roque Luiz
 *         da Silva Pitangueira.
 * @since March, 2014.
 */
public class Triangular {

  private HalfEdgeDataStructure dataStructure = null;
  private LinkedList<Edge> outerEdges = null;

  /**
   * The default constructor.
   * 
   * @param isoParametricMeshConstructor The isoParametricMeshConstructor whose
   *          dataStructure and outerEdges will be used.
   */
  public Triangular(IsoParametricMeshConstructor isoParametricMeshConstructor) {
    super();
    this.dataStructure = isoParametricMeshConstructor.getDataStructure();
    this.outerEdges = isoParametricMeshConstructor.getOuterEdges();
  }

  /**
   * @return dataStructure
   */
  public HalfEdgeDataStructure getDataStructure() {
    return dataStructure;
  }

  /**
   * @param dataStructure The dataStructure to be set.
   */
  public void setDataStructure(HalfEdgeDataStructure dataStructure) {
    this.dataStructure = dataStructure;
  }

  /**
   * @return outerEdges
   */
  public LinkedList<Edge> getOuterEdges() {
    return outerEdges;
  }

  /**
   * @param outerEdges The outerEdges to be set.
   */
  public void setOuterEdges(LinkedList<Edge> outerEdges) {
    this.outerEdges = outerEdges;
  }

  /**
   * A method that generates the global mesh.
   * 
   * @param face The face to be divided.
   * @param d The number of divisions at the edges of the original triangle.
   */
  public void generateTriangularMesh(Face face, int d) {

    if (d == 0) {
      d = 1;
    }

    Csi3Mesh basis = new Csi3Mesh();
    basis.generateMesh(d);

    Curve[] curveList = new Curve[3];
    IMatrix boundaryKnots = new IMatrix(10, 3);

    for (int i = 0; i < 3; i++) {

      IPoint3d pIni = face.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getVStart()
          .getCoords();
      IPoint3d pEnd = face.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getVEnd()
          .getCoords();

      try {
        face.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve()
            .setNParts(1);
        pIni = face.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve()
            .getDiscrete()[0];
        pEnd = face.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve()
            .getDiscrete()[1];
      } catch (NullPointerException e) {
        // TODO: handle exception
      }

      Vertex vAux1Start = new Vertex();
      Vertex vAux1End = new Vertex();
      vAux1Start.setCoords(pIni);
      vAux1End.setCoords(pEnd);

      boolean invert;

      if (face.getLoopList().getFirst().getHalfEdgeList().get(i).getVertex()
          .isTheSame(vAux1Start)) {
        invert = false;
      } else {
        invert = true;
      }

      if (face.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
          .getShapeCurve() instanceof L4Curve) {
        L4Curve curve = (L4Curve) face.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
            .getShapeCurve();
        curve.setNParts(3);
        curveList[i] = curve;

      } else if (face.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
          .getShapeCurve() instanceof L3Curve) {
        L3Curve curve = (L3Curve) face.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
            .getShapeCurve();
        curve.setNParts(3);
        curveList[i] = curve;

      } else if (face.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
          .getShapeCurve() instanceof CubicCurve) {
        CubicCurve curve = (CubicCurve) face.getLoopList().getFirst().getHalfEdgeList().get(i)
            .getEdge().getShapeCurve();
        curve.setNParts(3);
        curveList[i] = curve;

      } else if (face.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
          .getShapeCurve() instanceof QuadraticCurve) {
        QuadraticCurve curve = (QuadraticCurve) face.getLoopList().getFirst().getHalfEdgeList()
            .get(i).getEdge().getShapeCurve();
        curve.setNParts(3);
        curveList[i] = curve;

      } else if (face.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
          .getShapeCurve() instanceof Arc) {
        Arc curve = (Arc) face.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge()
            .getShapeCurve();
        curve.setNParts(3);
        curveList[i] = curve;

      } else {
        LinearCurve curve = new LinearCurve(pIni, pEnd);
        curve.setNParts(3);
        curveList[i] = curve;
      }

      if (invert) {
        boundaryKnots.setElement(3 * i, 0, curveList[i].getDiscrete()[3].getX());
        boundaryKnots.setElement(3 * i, 1, curveList[i].getDiscrete()[3].getY());
        boundaryKnots.setElement(3 * i, 2, curveList[i].getDiscrete()[3].getZ());
        boundaryKnots.setElement(3 * i + 1, 0, curveList[i].getDiscrete()[2].getX());
        boundaryKnots.setElement(3 * i + 1, 1, curveList[i].getDiscrete()[2].getY());
        boundaryKnots.setElement(3 * i + 1, 2, curveList[i].getDiscrete()[2].getZ());
        boundaryKnots.setElement(3 * i + 2, 0, curveList[i].getDiscrete()[1].getX());
        boundaryKnots.setElement(3 * i + 2, 1, curveList[i].getDiscrete()[1].getY());
        boundaryKnots.setElement(3 * i + 2, 2, curveList[i].getDiscrete()[1].getZ());

      } else {
        boundaryKnots.setElement(3 * i, 0, curveList[i].getDiscrete()[0].getX());
        boundaryKnots.setElement(3 * i, 1, curveList[i].getDiscrete()[0].getY());
        boundaryKnots.setElement(3 * i, 2, curveList[i].getDiscrete()[0].getZ());
        boundaryKnots.setElement(3 * i + 1, 0, curveList[i].getDiscrete()[1].getX());
        boundaryKnots.setElement(3 * i + 1, 1, curveList[i].getDiscrete()[1].getY());
        boundaryKnots.setElement(3 * i + 1, 2, curveList[i].getDiscrete()[1].getZ());
        boundaryKnots.setElement(3 * i + 2, 0, curveList[i].getDiscrete()[2].getX());
        boundaryKnots.setElement(3 * i + 2, 1, curveList[i].getDiscrete()[2].getY());
        boundaryKnots.setElement(3 * i + 2, 2, curveList[i].getDiscrete()[2].getZ());
      }

    }

    double sumX = 0.0;
    double sumY = 0.0;
    double sumZ = 0.0;

    for (int i = 0; i < boundaryKnots.getMatrix().length; i++) {
      sumX += boundaryKnots.getElement(i, 0);
      sumY += boundaryKnots.getElement(i, 1);
      sumZ += boundaryKnots.getElement(i, 2);
    }

    double baricenterX = sumX / 9;
    double baricenterY = sumY / 9;
    double baricenterZ = sumZ / 9;

    boundaryKnots.setElement(9, 0, baricenterX);
    boundaryKnots.setElement(9, 1, baricenterY);
    boundaryKnots.setElement(9, 2, baricenterZ);

    int[] indexList = new int[basis.getnPoints()];

    for (int i = 1; i <= basis.getnPoints(); i++) {

      double[] naturalCoords = new double[2];
      naturalCoords[0] = basis.getPoint(i).getCsi2();
      naturalCoords[1] = basis.getPoint(i).getCsi3();

      T10 t10 = new T10();
      IVector formFunctions = t10.getShapeFunction(naturalCoords, boundaryKnots);

      IVector cartesianCoordinates = new IVector(3);
      cartesianCoordinates.mult(formFunctions, boundaryKnots);

      int lastVertexId = this.getDataStructure().getVerticesList().size();
      Vertex vAux = new Vertex((lastVertexId + 1) + "",
          new IPoint3d(cartesianCoordinates.getElement(0), cartesianCoordinates.getElement(1),
              cartesianCoordinates.getElement(2)));

      boolean alreadyExists = false;

      for (int j = 0; j < this.getOuterEdges().size(); j++) {
        if (this.getOuterEdges().get(j).getVStart().isTheSame(vAux)) {
          LinkedList<Vertex> vList = this.getDataStructure().getVerticesList();
          indexList[i - 1] = vList.indexOf(this.getOuterEdges().get(j).getVStart());
          alreadyExists = true;
        } else if (this.getOuterEdges().get(j).getVEnd().isTheSame(vAux)) {
          LinkedList<Vertex> vList = this.getDataStructure().getVerticesList();
          indexList[i - 1] = vList.indexOf(this.getOuterEdges().get(j).getVEnd());
          alreadyExists = true;
        }
      }
      if (!alreadyExists) {
        this.getDataStructure().getVerticesList().add(vAux);
        indexList[i - 1] = this.getDataStructure().getVerticesList().size() - 1;
      }

    }

    int lastFaceId = this.getDataStructure().getFacesList().size();

    int contVertex = 0;
    int contFace = 1;
    int contEdge = 1;

    for (int i = 1; i < d + 2; i++) {

      for (int j = 1; j < d + 2 - i; j++) {

        int nElement = contFace;
        Loop loopAux = new Loop(nElement + "");

        Vertex knot1 = new Vertex();
        Vertex knot2 = new Vertex();
        Vertex knot3 = new Vertex();

        knot1 = this.getDataStructure().getVerticesList().get(indexList[contVertex]);
        knot2 = this.getDataStructure().getVerticesList().get(indexList[contVertex + 1]);
        knot3 = this.getDataStructure().getVerticesList().get(indexList[contVertex + d + 2 - i]);

        IPoint3d[] auxiliarPoints = new IPoint3d[11];

        for (int k = 1; k <= basis.getElement(nElement).getnKnots(); k++) {
          if (k != 1 && k != 4 && k != 7) {
            double[] naturalCoords = new double[2];
            naturalCoords[0] = basis.getElement(nElement).getKnot(k).getCsi2();
            naturalCoords[1] = basis.getElement(nElement).getKnot(k).getCsi3();

            T10 t10 = new T10();
            IVector formFunctions = t10.getShapeFunction(naturalCoords, boundaryKnots);

            IVector cartesianCoordinates = new IVector(3);
            cartesianCoordinates.mult(formFunctions, boundaryKnots);

            auxiliarPoints[k] = new IPoint3d(cartesianCoordinates.getElement(0),
                cartesianCoordinates.getElement(1), cartesianCoordinates.getElement(2));
          }
        }

        Edge newEdge1 = new Edge(knot1, knot2);
        Edge newEdge2 = new Edge(knot2, knot3);
        Edge newEdge3 = new Edge(knot3, knot1);

        // newEdge1.setShapeCurve(new L4Curve(knot1.getCoords(),
        // auxiliarPoints[2], auxiliarPoints[3], knot2.getCoords()));
        // newEdge2.setShapeCurve(new L4Curve(knot2.getCoords(),
        // auxiliarPoints[5], auxiliarPoints[6], knot3.getCoords()));
        // newEdge3.setShapeCurve(new L4Curve(knot3.getCoords(),
        // auxiliarPoints[8], auxiliarPoints[9], knot1.getCoords()));

        boolean alreadyExists1 = false;
        boolean alreadyExists2 = false;
        boolean alreadyExists3 = false;

        for (int e = 0; e < this.getOuterEdges().size(); e++) {

          if (newEdge1.isSimilarTo(this.getOuterEdges().get(e))) {
            newEdge1 = this.getOuterEdges().get(e);
            alreadyExists1 = true;
          }
          if (newEdge2.isSimilarTo(this.getOuterEdges().get(e))) {
            newEdge2 = this.getOuterEdges().get(e);
            alreadyExists2 = true;
          }
          if (newEdge3.isSimilarTo(this.getOuterEdges().get(e))) {
            newEdge3 = this.getOuterEdges().get(e);
            alreadyExists3 = true;
          }

        }

        if (!alreadyExists1) {
          this.getDataStructure().getEdgesList().add(contEdge - 1, newEdge1);
          contEdge += 1;
          this.getOuterEdges().add(newEdge1);
        }

        if (!alreadyExists2) {
          this.getDataStructure().getEdgesList().add(contEdge - 1, newEdge2);
          contEdge += 1;
          this.getOuterEdges().add(newEdge2);
        }

        if (!alreadyExists3) {
          this.getDataStructure().getEdgesList().add(contEdge - 1, newEdge3);
          contEdge += 1;
          this.getOuterEdges().add(newEdge3);
        }

        if (alreadyExists1) {
          this.getOuterEdges().remove(newEdge1);
        }

        if (alreadyExists2) {
          this.getOuterEdges().remove(newEdge2);
        }

        if (alreadyExists3) {
          this.getOuterEdges().remove(newEdge3);
        }

        ArrayList<Edge> aux = new ArrayList<Edge>();

        aux.add(newEdge1);
        aux.add(newEdge2);
        aux.add(newEdge3);

        LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
        heList = dataStructure.getHalfEdgesToFace(aux);

        loopAux.setHalfEdgeList(heList);

        heList.get(0).setLoop(loopAux);
        heList.get(1).setLoop(loopAux);
        heList.get(2).setLoop(loopAux);

        Face faceAux = new Face((lastFaceId + nElement) + "", loopAux);
        loopAux.setFace(faceAux);

        this.getDataStructure().addFace(faceAux);
        contFace += 1;

        if (j != d + 1 - i) {
          int nElement2 = contFace;
          Loop loopAux2 = new Loop(nElement2 + "");

          Vertex knot12 = new Vertex();
          Vertex knot22 = new Vertex();
          Vertex knot32 = new Vertex();

          knot12 = this.getDataStructure().getVerticesList().get(indexList[contVertex + 1]);
          knot22 = this.getDataStructure().getVerticesList().get(indexList[contVertex + d + 3 - i]);
          knot32 = this.getDataStructure().getVerticesList().get(indexList[contVertex + d + 2 - i]);

          Edge newEdge12 = new Edge(knot12, knot22);
          Edge newEdge22 = new Edge(knot22, knot32);
          Edge newEdge32 = new Edge(knot32, knot12);

          alreadyExists1 = false;
          alreadyExists2 = false;
          alreadyExists3 = false;

          for (int e = 0; e < this.getOuterEdges().size(); e++) {

            if (newEdge12.isSimilarTo(this.getOuterEdges().get(e))) {
              newEdge12 = this.getOuterEdges().get(e);
              alreadyExists1 = true;
            }
            if (newEdge22.isSimilarTo(this.getOuterEdges().get(e))) {
              newEdge22 = this.getOuterEdges().get(e);
              alreadyExists2 = true;
            }
            if (newEdge32.isSimilarTo(this.getOuterEdges().get(e))) {
              newEdge32 = this.getOuterEdges().get(e);
              alreadyExists3 = true;
            }

          }

          if (!alreadyExists1) {
            this.getDataStructure().getEdgesList().add(contEdge - 1, newEdge12);
            contEdge += 1;
            this.getOuterEdges().add(newEdge12);
          }

          if (!alreadyExists2) {
            this.getDataStructure().getEdgesList().add(contEdge - 1, newEdge22);
            contEdge += 1;
            this.getOuterEdges().add(newEdge22);
          }

          if (!alreadyExists3) {
            this.getDataStructure().getEdgesList().add(contEdge - 1, newEdge32);
            contEdge += 1;
            this.getOuterEdges().add(newEdge32);
          }

          if (alreadyExists1) {
            this.getOuterEdges().remove(newEdge12);
          }

          if (alreadyExists2) {
            this.getOuterEdges().remove(newEdge22);
          }

          if (alreadyExists3) {
            this.getOuterEdges().remove(newEdge32);
          }

          ArrayList<Edge> aux2 = new ArrayList<Edge>();

          aux2.add(newEdge12);
          aux2.add(newEdge22);
          aux2.add(newEdge32);

          LinkedList<HalfEdge> heList2 = new LinkedList<HalfEdge>();
          heList2 = dataStructure.getHalfEdgesToFace(aux2);

          loopAux2.setHalfEdgeList(heList2);

          heList2.get(0).setLoop(loopAux2);
          heList2.get(1).setLoop(loopAux2);
          heList2.get(2).setLoop(loopAux2);

          Face faceAux2 = new Face((lastFaceId + nElement2) + "", loopAux2);
          loopAux2.setFace(faceAux2);

          this.getDataStructure().addFace(faceAux2);
          contFace += 1;
        }

        if (j == d + 1 - i) {
          contVertex += 2;
        } else {
          contVertex += 1;
        }

      }

    }
    //
    // planarSubdivision.setEdgeList(this.getDataStructure().getEdgesList());
    // planarSubdivision.setFacesList(this.getDataStructure().getFacesList());
    // planarSubdivision.setVertexList(this.getDataStructure()
    // .getVerticesList());
    // this.getDataStructure().getSolidsList().add(planarSubdivision);

  }
}