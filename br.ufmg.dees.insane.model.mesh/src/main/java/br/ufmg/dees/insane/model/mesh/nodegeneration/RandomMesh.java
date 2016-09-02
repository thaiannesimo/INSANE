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

package br.ufmg.dees.insane.model.mesh.nodegeneration;

import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.ConstrainedDelaunay;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.meshboundary.Boundary;
import br.ufmg.dees.insane.model.mesh.Mesh;

import java.util.LinkedList;

/**
 * The class responsible for generating the random mesh.
 * 
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel
 *         Silva Penna.
 * @since July, 2015.
 */
public class RandomMesh extends Mesh {

  private HalfEdgeDataStructure newDataStructure = null;
  private HalfEdgeDataStructure originalDataStructure = null;
  private LinkedList<Edge> outerEdges = null;
  private double elementSize;

  /**
   * A constructor for this class.
   * 
   * @param originalDataStructure The originalDataStructure to be set.
   * @param elementSize The elementSize to be set.
   */
  public RandomMesh(HalfEdgeDataStructure originalDataStructure, double elementSize) {
    this.newDataStructure = new HalfEdgeDataStructure();
    this.originalDataStructure = originalDataStructure;
    this.outerEdges = new LinkedList<Edge>();
    this.elementSize = elementSize;
  }

  /**
   * @return originalDataStructure
   */
  public HalfEdgeDataStructure getOriginalDataStructure() {
    return originalDataStructure;
  }

  /**
   * @return newDataStructure
   */
  public HalfEdgeDataStructure getNewDataStructure() {
    return newDataStructure;
  }

  /**
   * @return outerEdges
   */
  public LinkedList<Edge> getOuterEdges() {
    return outerEdges;
  }

  /**
   * @param outerEdges
   */
  public void setOuterEdges(LinkedList<Edge> outerEdges) {
    this.outerEdges = outerEdges;
  }

  /**
   * A method to generate the mesh.
   */
  public void generateMesh() {

    // double tStart = new Date().getTime();

    Boundary boundary = new Boundary(originalDataStructure);
    boundary.divideBoundary(elementSize);

    // double tEnd = new Date().getTime();
    // double executionTime = (tEnd - tStart) / 1000.0;
    // System.out.println("boundary: " + executionTime);

    // tStart = new Date().getTime();

    Cavendish cavendish = new Cavendish(elementSize, boundary);
    cavendish.fillNodes();
    cavendish.fillHEDS();

    // tEnd = new Date().getTime();
    // executionTime = (tEnd - tStart) / 1000.0;
    // System.out.println("cavendish: " + executionTime);

    // tStart = new Date().getTime();

    LinkedList<Vertex> inverted = new LinkedList<Vertex>();

    int i = cavendish.getNewDataStructure().getVerticesList().size() - 1;
    do {
      inverted.add(cavendish.getNewDataStructure().getVerticesList().get(i));
      i += -1;
    } while (i >= 0);

    // tEnd = new Date().getTime();
    // executionTime = (tEnd - tStart) / 1000.0;
    // System.out.println("invert: " + executionTime);

    // tStart = new Date().getTime();

    double tol = elementSize * 0.000000001;
    ConstrainedDelaunay delaunay = new ConstrainedDelaunay(inverted);
    delaunay.setTolerance(tol);
    delaunay.compute();

    // tEnd = new Date().getTime();
    // executionTime = (tEnd - tStart) / 1000.0;
    // System.out.println("delaunay: " + executionTime);

    // tStart = new Date().getTime();

    delaunay.applyBoundaryRestrictions(boundary);
    newDataStructure = delaunay.fillHalfEdge();

    // tEnd = new Date().getTime();
    // executionTime = (tEnd - tStart) / 1000.0;
    // System.out.println("remove: " + executionTime);

    // tStart = new Date().getTime();

    // double avEdge = 0.0;
    // double sigmaEdge = 0.0;
    // double nEdge = (double) newDataStructure.getEdgesList().size();
    //
    // double avArea = 0.0;
    // double sigmaArea = 0.0;
    // double nFace = (double) newDataStructure.getFacesList().size();
    //
    // double avAng = 0.0;
    // double sigmaAng = 0.0;
    // double nAng = 0.0;
    // double nVertex = (double) newDataStructure.getVerticesList().size();
    //
    // int[] hist = new int[181];
    //
    // for (int j = 0; j < hist.length; j++) {
    // hist[j] = 0;
    // }
    //
    // for (int j = 0; j < newDataStructure.getEdgesList().size(); j++) {
    // avEdge += newDataStructure.getEdgesList().get(j).getLength();
    // }
    //
    // avEdge = avEdge / nEdge;
    //
    // for (int j = 0; j < newDataStructure.getEdgesList().size(); j++) {
    // sigmaEdge += Math.pow((newDataStructure.getEdgesList().get(j).getLength()
    // - avEdge), 2.0);
    // }
    //
    // for (int j = 0; j < newDataStructure.getFacesList().size(); j++) {
    //
    // double ax =
    // newDataStructure.getFacesList().get(j).getLoopList().getFirst().getHalfEdgeList().get(0).getVertex().getCoords().getX();
    // double ay =
    // newDataStructure.getFacesList().get(j).getLoopList().getFirst().getHalfEdgeList().get(0).getVertex().getCoords().getY();
    // double bx =
    // newDataStructure.getFacesList().get(j).getLoopList().getFirst().getHalfEdgeList().get(1).getVertex().getCoords().getX();
    // double by =
    // newDataStructure.getFacesList().get(j).getLoopList().getFirst().getHalfEdgeList().get(1).getVertex().getCoords().getY();
    // double cx =
    // newDataStructure.getFacesList().get(j).getLoopList().getFirst().getHalfEdgeList().get(2).getVertex().getCoords().getX();
    // double cy =
    // newDataStructure.getFacesList().get(j).getLoopList().getFirst().getHalfEdgeList().get(2).getVertex().getCoords().getY();
    //
    // avArea += ax * (by - cy) + bx * (cy - ay) + cx * (ay - by);
    //
    // double[] a11 = {(bx - ax), (by - ay)};
    // IVector v11 = new IVector(a11);
    // double[] a12 = {(cx - ax), (cy - ay)};
    // IVector v12 = new IVector(a12);
    // double ang1 = v11.dot(v12) / (v11.norm() * v12.norm());
    // ang1 = Math.acos(ang1) * 180.0 / Math.PI;
    //
    // double[] a21 = {(ax - bx), (ay - by)};
    // IVector v21 = new IVector(a21);
    // double[] a22 = {(cx - bx), (cy - by)};
    // IVector v22 = new IVector(a22);
    // double ang2 = v21.dot(v22) / (v21.norm() * v22.norm());
    // ang2 = Math.acos(ang2) * 180.0 / Math.PI;
    //
    // double[] a31 = {(ax - cx), (ay - cy)};
    // IVector v31 = new IVector(a31);
    // double[] a32 = {(bx - cx), (by - cy)};
    // IVector v32 = new IVector(a32);
    // double ang3 = v31.dot(v32) / (v31.norm() * v32.norm());
    // ang3 = Math.acos(ang3) * 180.0 / Math.PI;
    //
    // int pos1 = (int) Math.round(ang1);
    // hist[pos1]++;
    //
    // int pos2 = (int) Math.round(ang2);
    // hist[pos2]++;
    //
    // int pos3 = (int) Math.round(ang3);
    // hist[pos3]++;
    //
    // avAng += ang1;
    // avAng += ang2;
    // avAng += ang3;
    //
    // nAng += 3.0;
    // }
    //
    // avArea = avArea / (2.0 * nFace);
    // avAng = avAng / nAng;
    //
    // for (int j = 0; j < newDataStructure.getFacesList().size(); j++) {
    //
    // double ax =
    // newDataStructure.getFacesList().get(j).getLoopList().getFirst().getHalfEdgeList().get(0).getVertex().getCoords().getX();
    // double ay =
    // newDataStructure.getFacesList().get(j).getLoopList().getFirst().getHalfEdgeList().get(0).getVertex().getCoords().getY();
    // double bx =
    // newDataStructure.getFacesList().get(j).getLoopList().getFirst().getHalfEdgeList().get(1).getVertex().getCoords().getX();
    // double by =
    // newDataStructure.getFacesList().get(j).getLoopList().getFirst().getHalfEdgeList().get(1).getVertex().getCoords().getY();
    // double cx =
    // newDataStructure.getFacesList().get(j).getLoopList().getFirst().getHalfEdgeList().get(2).getVertex().getCoords().getX();
    // double cy =
    // newDataStructure.getFacesList().get(j).getLoopList().getFirst().getHalfEdgeList().get(2).getVertex().getCoords().getY();
    //
    // sigmaArea += Math.pow(((ax * (by - cy) + bx * (cy - ay) + cx * (ay - by))
    // / 2.0 - avArea), 2.0);
    //
    //
    // double[] a11 = {(bx - ax), (by - ay)};
    // IVector v11 = new IVector(a11);
    // double[] a12 = {(cx - ax), (cy - ay)};
    // IVector v12 = new IVector(a12);
    // double ang1 = v11.dot(v12) / (v11.norm() * v12.norm());
    // ang1 = Math.acos(ang1) * 180.0 / Math.PI;
    //
    // double[] a21 = {(ax - bx), (ay - by)};
    // IVector v21 = new IVector(a21);
    // double[] a22 = {(cx - bx), (cy - by)};
    // IVector v22 = new IVector(a22);
    // double ang2 = v21.dot(v22) / (v21.norm() * v22.norm());
    // ang2 = Math.acos(ang2) * 180.0 / Math.PI;
    //
    // double[] a31 = {(ax - cx), (ay - cy)};
    // IVector v31 = new IVector(a31);
    // double[] a32 = {(bx - cx), (by - cy)};
    // IVector v32 = new IVector(a32);
    // double ang3 = v31.dot(v32) / (v31.norm() * v32.norm());
    // ang3 = Math.acos(ang3) * 180.0 / Math.PI;
    //
    // sigmaAng += Math.pow((ang1 - avAng), 2.0);
    // sigmaAng += Math.pow((ang2 - avAng), 2.0);
    // sigmaAng += Math.pow((ang3 - avAng), 2.0);
    //
    // }
    //
    // sigmaEdge = Math.sqrt(sigmaEdge / (nEdge - 1.0));
    // sigmaArea = Math.sqrt(sigmaArea / (nFace - 1.0));
    // sigmaAng = Math.sqrt(sigmaAng / (nAng - 1.0));
    //
    // System.out.println();
    //
    // for (int j = 0; j < hist.length; j++) {
    // System.out.println(j + " " + hist[j]);
    // }
    //
    // System.out.println("\n" + "avEdge " + avEdge);
    // System.out.println("nEdge " + nEdge);
    // System.out.println("sigmaEdge " + sigmaEdge);
    // System.out.println("\n" + "avArea " + avArea);
    // System.out.println("sigmaArea " + sigmaArea);
    // System.out.println("nFace " + nFace);
    // System.out.println("\n" + "avAng " + avAng);
    // System.out.println("sigmaAng " + sigmaAng);
    // System.out.println("nAng " + nAng);
    // System.out.println("nVertex " + nVertex);

    // tEnd = new Date().getTime();
    // executionTime = (tEnd - tStart) / 1000.0;
    // System.out.println("sigmaTime: " + executionTime);

  }

}
