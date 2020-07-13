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

package br.ufmg.dees.insane.geometry.halfedgedatastructure.construction;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;

/**
 * This class constructs a face.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 15 out 2008
 */
public class ConstructFace {

  private HalfEdgeDataStructure dataStructure;
  private Face face;
  private Loop loop;

  /**
   * This class constructor.
   * 
   * @param dataStructure the half-edge data structure
   */
  public ConstructFace(HalfEdgeDataStructure dataStructure) {
    this.dataStructure = dataStructure;

  }

  /**
   * Creates a loop and a face and adds them into the planar subdivision.
   * 
   * @param heList the list of half-edges of the loop
   */
  public void addFace(LinkedList<HalfEdge> heList) {
    this.loop = new Loop();
    this.loop.setHalfEdgeList(heList);

    for (int i = 0; i < heList.size(); i++) {
      heList.get(i).setLoop(loop);
    }

    // HashMap<String, Object> values = (HashMap<String,
    // Object>)face.getValues().clone();
    this.face = new Face((dataStructure.getFacesList().size() + 1) + "", loop);
    // this.face.setValues(values);
    this.loop.setFace(face);
    this.dataStructure.getFacesList().add(face);
  }

  /**
   * Creates a list of half-edges using vertices.
   * 
   * @param vList the list of vertices
   */
  public void addFaceByVertices(LinkedList<Vertex> vList) {
    if (vList.size() > 2) {
      ArrayList<Edge> edgesList = new ArrayList<Edge>();
      Vertex v1;
      Vertex v2;

      for (int i = 0; i < (vList.size() - 1); i++) {
        v1 = vList.get(i);
        v2 = vList.get(i + 1);

        if ((v1 != v2) && (v1 != null) && (v2 != null)) {
          ConstructEdge opMe = new ConstructEdge(dataStructure);
          opMe.addEdge(v1, v2);

          for (int j = 0; j < dataStructure.getEdges(v1).size(); j++) {
            Edge edge = dataStructure.getEdges(v1).get(j);
            if ((edge.getVStart() == v2) || (edge.getVEnd() == v2)) {
              if (!edgesList.contains(edge)) {
                edgesList.add(edge);
              }
            }
          }
        }

      }

      Vertex vF = vList.getFirst();
      Vertex vL = vList.getLast();

      if ((vF != vL) && (vF != null) && (vL != null)) {
        ConstructEdge opMe = new ConstructEdge(dataStructure);
        opMe.addEdge(vL, vF);

        for (int j = 0; j < dataStructure.getEdges(vL).size(); j++) {
          Edge edge = dataStructure.getEdges(vL).get(j);
          if ((edge.getVStart() == vF) || (edge.getVEnd() == vF)) {
            if (!edgesList.contains(edge)) {
              edgesList.add(edge);
            }
          }
        }
      }

      LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
      heList = dataStructure.getHalfEdgesToFace(edgesList);

      this.addFace(heList);

    }
  }

  /**
   * Creates a list of half-edges using edges.
   * 
   * @param eList the list of edges
   */
  public void addFaceByEdges(LinkedList<Edge> edgesList) {
    @SuppressWarnings("unchecked")
    LinkedList<Edge> eList = (LinkedList<Edge>) edgesList.clone();
    LinkedList<Vertex> vList = new LinkedList<Vertex>();
    boolean findVertex = false;
    Vertex lastVertex = eList.get(0).getVEnd();
    vList.add(0, eList.get(0).getVStart());
    vList.add(1, lastVertex);
    eList.remove(0);
    while (eList.size() != 0) {
      findVertex = false;
      Iterator<Edge> edgeList = eList.iterator();
      while (edgeList.hasNext() && !findVertex) {
        Edge edge = (Edge) edgeList.next();
        findVertex = lastVertex.getId().equals(edge.getVStart().getId());  
        if (findVertex) {
          lastVertex = edge.getVEnd();
          vList.add(vList.size(), lastVertex);
          eList.remove(edge);
        } else {
          findVertex = lastVertex.getId().equals(edge.getVEnd().getId());  
          if (findVertex) {
            lastVertex = edge.getVStart();
            vList.add(vList.size(), lastVertex);
            eList.remove(edge);
          }
        }
      }
    }
    this.addFaceByVertices(vList);
  }
  
  
  
  /**
   * Creates a list of half-edges for a circular face.
   * 
   * @param edge the circular edge
   */
  public void addCircularFace(Edge edge) {
    ArrayList<Edge> circleEdgesList = new ArrayList<Edge>();
    Circle auxCurve = (Circle) edge.getShapeCurve();
    int np = auxCurve.getAuxiliarPoints().length;
    for (int a = 0; a < (np - 1); a++) {
      IPoint3d coord1 = auxCurve.getAuxiliarPoints()[a];
      IPoint3d coord2 = auxCurve.getAuxiliarPoints()[a + 1];
      Vertex v1 = new Vertex("", coord1);
      Vertex v2 = new Vertex("", coord2);
      Edge aux = new Edge(v1, v2);
      circleEdgesList.add(aux);
    }
    IPoint3d coord1 = auxCurve.getAuxiliarPoints()[0];
    IPoint3d coord2 = auxCurve.getAuxiliarPoints()[np - 1];
    Vertex v1 = new Vertex("", coord1);
    Vertex v2 = new Vertex("", coord2);
    Edge aux = new Edge(v1, v2);
    circleEdgesList.add(aux);

    if (circleEdgesList.size() > 2) {

      LinkedList<HalfEdge> heCircList = new LinkedList<HalfEdge>();
      heCircList = dataStructure.getHalfEdgesToFace(circleEdgesList);
      System.out.println("heCircList size EulerMF: " + heCircList.size());

      this.addFace(heCircList);

      System.out.println("heCircList size getface: " + dataStructure.getHalfEdges(dataStructure.getFacesList().getLast()).size());
      System.out.println("edgesCircList size getface: " + dataStructure.getEdges(dataStructure.getFacesList().getLast()).size());

      // set this elements is important for the getHalfEdges(Face face) method;
      dataStructure.getFacesList().getLast().getLoopList().get(0).getHalfEdgeList().get(0).setEdge(edge);
      dataStructure.getFacesList().getLast().getLoopList().get(0).getHalfEdgeList().get(0).setVertex(edge.getVStart());
      dataStructure.getFacesList().getLast().getLoopList().get(0).setHalfEdgeList(heCircList);
      edge.setRightHalfEdge(circleEdgesList.get(0).getRightHalfEdge());
      edge.setLeftHalfEdge(circleEdgesList.get(0).getLeftHalfEdge());
    }
  }

  /**
   * Returns the face.
   * 
   * @return the face
   */
  public Face getFace() {
    return face;
  }

  /**
   * Sets the face.
   * 
   * @param face the face
   */
  public void setFace(Face face) {
    this.face = face;
  }

  /**
   * Returns the loop.
   * 
   * @return the loop
   */
  public Loop getLoop() {
    return loop;
  }

}