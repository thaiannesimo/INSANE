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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Solid;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Triangulation.
 * @author Penna,S.S. & Pitangueira, Roque
 * @since 19/10/2006
 */
public class Triangulation {

  private NodeD[] pointArray;
  private LinkedList<Edge> edgesList = new LinkedList<Edge>();
  private Delaunay delaunay;
  private HalfEdgeDataStructure halfEdge;

  /**
   * The constructor constructs a Delaunay triangulation from a vertices list.
   * 
   * @param vertices The vertices list
   */
  public Triangulation(LinkedList<Vertex> vertices) {
    this.halfEdge = new HalfEdgeDataStructure();
    pointArray = new NodeD[vertices.size()];
    for (int i = 0; i < vertices.size(); i++) {
      NodeD node = new NodeD(vertices.get(i).getCoords().getX(), (vertices.get(i)).getCoords().getY(),
          vertices.get(i).getCoords().getZ(), (vertices.get(i)).getId());
      node.setValues(vertices.get(i).getValues());
      pointArray[i] = node;
    }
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
  public Triangulation(LinkedList<Vertex> vertices, HalfEdgeDataStructure heds) {
    this.halfEdge = heds;
    pointArray = new NodeD[vertices.size()];
    for (int i = 0; i < vertices.size(); i++) {
      NodeD node = new NodeD(vertices.get(i).getCoords().getX(), (vertices.get(i)).getCoords().getY(),
          vertices.get(i).getCoords().getZ(), (vertices.get(i)).getId());
      node.setValues(vertices.get(i).getValues());
      pointArray[i] = node;
    }
  }

  /**
   * The constructor of this class.
   */
  public Triangulation() {

  }

  /**
   * The method compute the Delaunay Triangulation from this PointArray.
   */
  public void compute() {
    for (int i = 0; i < this.pointArray.length; i++) {
      delaunay.insert(this.pointArray[i]);
    }
  }

  /**
   * The method fill a halfedge data structure from the Delaunay triangulation
   * data structure.
   * 
   * @return The halfedge data structure.
   */
  public HalfEdgeDataStructure fillHalfEdge2() {
    HalfEdgeDataStructure he = new HalfEdgeDataStructure();
    for (int i = 0; i < this.delaunay.getTris().size(); i++) {
      TriangleD t = this.delaunay.getTris().elementAt(i);
      Vertex v1 = new Vertex(t.getEdge().getP1().getLabel(), 
          new IPoint3d(t.getEdge().getP1().getX(), t.getEdge().getP1().getY(), t.getEdge().getP1().getZ()));
      v1.setValues(t.getEdge().getP1().getValues());
      Vertex v2 = new Vertex(t.getEdge().getNextE().getP1().getLabel(),
          new IPoint3d(t.getEdge().getNextE().getP1().getX(), t.getEdge().getNextE().getP1().getY(), t.getEdge().getNextE().getP1().getZ()));
      v2.setValues(t.getEdge().getNextE().getP1().getValues());
      Vertex v3 = new Vertex(t.getEdge().getNextE().getNextE().getP1().getLabel(),
          new IPoint3d(t.getEdge().getNextE().getNextE().getP1().getX(), t.getEdge().getNextE().getNextE().getP1().getY(), t.getEdge().getNextE().getNextE().getP1().getZ()));
      v3.setValues(t.getEdge().getNextE().getNextE().getP1().getValues());
      LinkedList<Vertex> vertices = new LinkedList<Vertex>();
      vertices.add(v3);
      vertices.add(v2);
      vertices.add(v1);
      Solid solid = new Solid("" + (i + 1));
      he.fillModelFromAFace(vertices, "" + (i + 1), solid);
    }
    he.setId("DelaunayHalfEdgeModel");
    return he;
  }

  /**
   * The method fills a halfedge data structure from the Delaunay triangulation
   * data structure.
   * 
   * @return The halfedge data structure.
   */
  public HalfEdgeDataStructure fillHalfEdge() {
    long st = System.currentTimeMillis();
    HalfEdgeDataStructure hEds = new HalfEdgeDataStructure();
    LinkedList<Edge> outerEdges = new LinkedList<Edge>();
    int contEdge = 1;
    int contFace = 1;
    // int cont = 0;
    for (int i = 0; i < this.delaunay.getTris().size(); i++) {
      TriangleD t = this.delaunay.getTris().elementAt(i);
      Vertex v1 = new Vertex(t.getEdge().getP1().getLabel(),
          new IPoint3d(t.getEdge().getP1().getX(), t.getEdge().getP1().getY(), t.getEdge().getP1().getZ()));
      v1.setValues(t.getEdge().getP1().getValues());
      Vertex v2 = new Vertex(t.getEdge().getNextE().getP1().getLabel(),
          new IPoint3d(t.getEdge().getNextE().getP1().getX(), t.getEdge().getNextE().getP1().getY(),
              t.getEdge().getNextE().getP1().getZ()));
      v2.setValues(t.getEdge().getNextE().getP1().getValues());
      Vertex v3 = new Vertex(t.getEdge().getNextE().getNextE().getP1().getLabel(),
          new IPoint3d(t.getEdge().getNextE().getNextE().getP1().getX(),
              t.getEdge().getNextE().getNextE().getP1().getY(), t.getEdge().getNextE().getNextE().getP1().getZ()));
      v3.setValues(t.getEdge().getNextE().getNextE().getP1().getValues());

      boolean alreadyExists1 = false;
      boolean alreadyExists2 = false;
      boolean alreadyExists3 = false;

      for (int j = 0; j < outerEdges.size(); j++) {
        if (v1.isTheSame(outerEdges.get(j).getVStart())) {
          v1 = outerEdges.get(j).getVStart();
          alreadyExists1 = true;
        } else if (v1.isTheSame(outerEdges.get(j).getVEnd())) {
          v1 = outerEdges.get(j).getVEnd();
          alreadyExists1 = true;
        }
      }
      for (int j = 0; j < outerEdges.size(); j++) {
        if (v2.isTheSame(outerEdges.get(j).getVStart())) {
          v2 = outerEdges.get(j).getVStart();
          alreadyExists2 = true;
        } else if (v2.isTheSame(outerEdges.get(j).getVEnd())) {
          v2 = outerEdges.get(j).getVEnd();
          alreadyExists2 = true;
        }
      }
      for (int j = 0; j < outerEdges.size(); j++) {
        if (v3.isTheSame(outerEdges.get(j).getVStart())) {
          v3 = outerEdges.get(j).getVStart();
          alreadyExists3 = true;
        } else if (v3.isTheSame(outerEdges.get(j).getVEnd())) {
          v3 = outerEdges.get(j).getVEnd();
          alreadyExists3 = true;
        }
      }

      if (!alreadyExists1) {
        hEds.getVerticesList().add(v1);
      }
      if (!alreadyExists2) {
        hEds.getVerticesList().add(v2);
      }
      if (!alreadyExists3) {
        hEds.getVerticesList().add(v3);
      }

      Edge newEdge1 = new Edge(v1, v2);
      Edge newEdge2 = new Edge(v2, v3);
      Edge newEdge3 = new Edge(v3, v1);

      alreadyExists1 = false;
      alreadyExists2 = false;
      alreadyExists3 = false;

      for (int e = 0; e < outerEdges.size(); e++) {

        if (newEdge1.isSimilarTo(outerEdges.get(e))) {
          outerEdges.get(e).setValue("isInnerEdge", true);
          newEdge1 = outerEdges.get(e);
          alreadyExists1 = true;
        }
        if (newEdge2.isSimilarTo(outerEdges.get(e))) {
          outerEdges.get(e).setValue("isInnerEdge", true);
          newEdge2 = outerEdges.get(e);
          alreadyExists2 = true;
        }
        if (newEdge3.isSimilarTo(outerEdges.get(e))) {
          outerEdges.get(e).setValue("isInnerEdge", true);
          newEdge3 = outerEdges.get(e);
          alreadyExists3 = true;
        }

      }

      if (!alreadyExists1) {
        hEds.getEdgesList().add(contEdge - 1, newEdge1);
        contEdge += 1;
        outerEdges.add(newEdge1);
      }

      if (!alreadyExists2) {
        hEds.getEdgesList().add(contEdge - 1, newEdge2);
        contEdge += 1;
        outerEdges.add(newEdge2);
      }

      if (!alreadyExists3) {
        hEds.getEdgesList().add(contEdge - 1, newEdge3);
        contEdge += 1;
        outerEdges.add(newEdge3);
      }

      if (alreadyExists1) {
        outerEdges.remove(newEdge1);
      }

      if (alreadyExists2) {
        outerEdges.remove(newEdge2);
      }

      if (alreadyExists3) {
        outerEdges.remove(newEdge3);
      }

      ArrayList<Edge> aux = new ArrayList<Edge>();

      aux.add(newEdge1);
      aux.add(newEdge2);
      aux.add(newEdge3);

      LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
      heList = hEds.getHalfEdgesToFace(aux);

      Loop loopAux = new Loop("T" + contFace);
      loopAux.setHalfEdgeList(heList);

      heList.get(0).setLoop(loopAux);
      heList.get(1).setLoop(loopAux);
      heList.get(2).setLoop(loopAux);

      Face faceAux = new Face(("T" + contFace) + "", loopAux);
      loopAux.setFace(faceAux);

      hEds.addFace(faceAux);
      contFace++;
    }
    this.setHalfEdge(hEds);
    hEds.setId("DelaunayHalfEdgeModel");
    
    
    long et = System.currentTimeMillis();
    System.out.println(""+(et-st));
    return hEds;
  }
  
//  /**
//   * The method fills the original half-edge data structure from the Delaunay triangulation
//   * data structure.
//   * 
//   * @return the original half-edge data structure.
//   */
//  public HalfEdgeDataStructure fillHalfEdge3() {
//    LinkedList<Edge> outerEdges = new LinkedList<Edge>();
//    int contEdge = 1;
//    int contFace = 1;
//    // int cont = 0;
//    for (int i = 0; i < this.delaunay.getTris().size(); i++) {
//      TriangleD t = this.delaunay.getTris().elementAt(i);
//      Vertex v1 = new Vertex(t.getEdge().getP1().getLabel(),
//          new IPoint3d(t.getEdge().getP1().getX(), t.getEdge().getP1().getY(), t.getEdge().getP1().getZ()));
//      v1.setValues(t.getEdge().getP1().getValues());
//      Vertex v2 = new Vertex(t.getEdge().getNextE().getP1().getLabel(),
//          new IPoint3d(t.getEdge().getNextE().getP1().getX(), t.getEdge().getNextE().getP1().getY(),
//              t.getEdge().getNextE().getP1().getZ()));
//      v2.setValues(t.getEdge().getNextE().getP1().getValues());
//      Vertex v3 = new Vertex(t.getEdge().getNextE().getNextE().getP1().getLabel(),
//          new IPoint3d(t.getEdge().getNextE().getNextE().getP1().getX(),
//              t.getEdge().getNextE().getNextE().getP1().getY(), t.getEdge().getNextE().getNextE().getP1().getZ()));
//      v3.setValues(t.getEdge().getNextE().getNextE().getP1().getValues());
//
//      boolean alreadyExists1 = false;
//      boolean alreadyExists2 = false;
//      boolean alreadyExists3 = false;
//
//      for (int j = 0; j < outerEdges.size(); j++) {
//        if (v1.isTheSame(outerEdges.get(j).getVStart())) {
//          v1 = outerEdges.get(j).getVStart();
//          alreadyExists1 = true;
//        } else if (v1.isTheSame(outerEdges.get(j).getVEnd())) {
//          v1 = outerEdges.get(j).getVEnd();
//          alreadyExists1 = true;
//        }
//      }
//      for (int j = 0; j < outerEdges.size(); j++) {
//        if (v2.isTheSame(outerEdges.get(j).getVStart())) {
//          v2 = outerEdges.get(j).getVStart();
//          alreadyExists2 = true;
//        } else if (v2.isTheSame(outerEdges.get(j).getVEnd())) {
//          v2 = outerEdges.get(j).getVEnd();
//          alreadyExists2 = true;
//        }
//      }
//      for (int j = 0; j < outerEdges.size(); j++) {
//        if (v3.isTheSame(outerEdges.get(j).getVStart())) {
//          v3 = outerEdges.get(j).getVStart();
//          alreadyExists3 = true;
//        } else if (v3.isTheSame(outerEdges.get(j).getVEnd())) {
//          v3 = outerEdges.get(j).getVEnd();
//          alreadyExists3 = true;
//        }
//      }
//
//      if (!alreadyExists1) {
//        this.halfEdge.getVerticesList().add(v1);
//      }
//      if (!alreadyExists2) {
//        this.halfEdge.getVerticesList().add(v2);
//      }
//      if (!alreadyExists3) {
//        this.halfEdge.getVerticesList().add(v3);
//      }
//
//      Edge newEdge1 = new Edge(v1, v2);
//      Edge newEdge2 = new Edge(v2, v3);
//      Edge newEdge3 = new Edge(v3, v1);
//
//      alreadyExists1 = false;
//      alreadyExists2 = false;
//      alreadyExists3 = false;
//
//      for (int e = 0; e < outerEdges.size(); e++) {
//
//        if (newEdge1.isSimilarTo(outerEdges.get(e))) {
//          outerEdges.get(e).setValue("isInnerEdge", true);
//          newEdge1 = outerEdges.get(e);
//          alreadyExists1 = true;
//        }
//        if (newEdge2.isSimilarTo(outerEdges.get(e))) {
//          outerEdges.get(e).setValue("isInnerEdge", true);
//          newEdge2 = outerEdges.get(e);
//          alreadyExists2 = true;
//        }
//        if (newEdge3.isSimilarTo(outerEdges.get(e))) {
//          outerEdges.get(e).setValue("isInnerEdge", true);
//          newEdge3 = outerEdges.get(e);
//          alreadyExists3 = true;
//        }
//
//      }
//
//      if (!alreadyExists1) {
//        this.halfEdge.getEdgesList().add(contEdge - 1, newEdge1);
//        contEdge += 1;
//        outerEdges.add(newEdge1);
//      }
//
//      if (!alreadyExists2) {
//        this.halfEdge.getEdgesList().add(contEdge - 1, newEdge2);
//        contEdge += 1;
//        outerEdges.add(newEdge2);
//      }
//
//      if (!alreadyExists3) {
//        this.halfEdge.getEdgesList().add(contEdge - 1, newEdge3);
//        contEdge += 1;
//        outerEdges.add(newEdge3);
//      }
//
//      if (alreadyExists1) {
//        outerEdges.remove(newEdge1);
//      }
//
//      if (alreadyExists2) {
//        outerEdges.remove(newEdge2);
//      }
//
//      if (alreadyExists3) {
//        outerEdges.remove(newEdge3);
//      }
//
//      ArrayList<Edge> aux = new ArrayList<Edge>();
//
//      aux.add(newEdge1);
//      aux.add(newEdge2);
//      aux.add(newEdge3);
//
//      LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
//      heList = this.halfEdge.getHalfEdgesToFace(aux);
//
//      Loop loopAux = new Loop("T" + contFace);
//      loopAux.setHalfEdgeList(heList);
//
//      heList.get(0).setLoop(loopAux);
//      heList.get(1).setLoop(loopAux);
//      heList.get(2).setLoop(loopAux);
//
//      Face faceAux = new Face(("T" + contFace) + "", loopAux);
//      loopAux.setFace(faceAux);
//
//      this.halfEdge.addFace(faceAux);
//      contFace++;
//    }
//    this.setHalfEdge(this.halfEdge);
//    this.halfEdge.setId("DelaunayHalfEdgeModel");
//    return this.halfEdge;
//  }

  /**
   * Returns the new points after the triangulation.
   */
  public void getNewPoints() {
    // System.out.println("Triangulacao");
    for (int i = 0; i < this.delaunay.getTris().size(); i++) {
      TriangleD t = this.delaunay.getTris().elementAt(i);
      ArrayList<IPoint3d> triPoints = new ArrayList<IPoint3d>();
      IPoint3d p1 = new IPoint3d(t.getEdge().getP1().getX(), t.getEdge().getP1().getY(), t.getEdge().getP1().getZ());
      IPoint3d p2 = new IPoint3d(t.getEdge().getNextE().getP1().getX(), t.getEdge().getNextE().getP1().getY(),
          t.getEdge().getNextE().getP1().getZ());
      IPoint3d p3 = new IPoint3d(t.getEdge().getNextE().getNextE().getP1().getX(),
          t.getEdge().getNextE().getNextE().getP1().getY(), t.getEdge().getNextE().getNextE().getP1().getZ());
      triPoints.add(p1);
      triPoints.add(p2);
      triPoints.add(p3);
      // System.out.println("Pontos do triangulo [" + i + "]: " + p1.getX() +
      // "," + p1.getY() + " | " + p2.getX() + "," + p2.getY() + " | " +
      // p3.getX() + "," + p3.getY());
    }
  }

  /**
   * The method return the pointArray.
   * 
   * @return the pointArray
   */
  public NodeD[] getPointArray() {
    return pointArray;
  }

  /**
   * The method sets the pointArray to pointArray.
   * 
   * @param pointArray the pointArray to set
   */
  public void setPointArray(NodeD[] pointArray) {
    this.pointArray = pointArray;
  }

  /**
   * The method return the edgesList.
   * 
   * @return the edgesList
   */
  public LinkedList<Edge> getEdgesList() {
    return edgesList;
  }

  /**
   * The method sets the edgesList to edgesList.
   * 
   * @param edgesList the edgesList to set
   */
  public void setEdgesList(LinkedList<Edge> edgesList) {
    this.edgesList = edgesList;
  }

  /**
   * The method return the delaunay.
   * 
   * @return the delaunay
   */
  public Delaunay getDelaunay() {
    return delaunay;
  }

  /**
   * The method sets the delaunay to delaunay.
   * 
   * @param delaunay the delaunay to set
   */
  public void setDelaunay(Delaunay delaunay) {
    this.delaunay = delaunay;
  }

  /**
   * The method return the halfEdge.
   * 
   * @return the halfEdge
   */
  public HalfEdgeDataStructure getHalfEdge() {
    return halfEdge;
  }

  /**
   * The method sets the halfEdge to halfEdge.
   * 
   * @param halfEdge the halfEdge to set
   */
  public void setHalfEdge(HalfEdgeDataStructure halfEdge) {
    this.halfEdge = halfEdge;
  }

}
