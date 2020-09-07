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

package br.ufmg.dees.insane.geometry.halfedgedatastructure;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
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

import java.awt.geom.GeneralPath;
import java.io.Serializable;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.Locale;

/**
 * This class represents the HalfEdgeDataStructure.
 * 
 * @author Penna, Samuel & Pitangueira, Roque & Belem, Carlos & Cordeiro, Debora
 *         & Lopes, Leandro.
 * @since 2006
 * @version 04/06/2015
 */
public class HalfEdgeDataStructure implements Serializable {

  private static final long serialVersionUID = 1L;
  private LinkedList<Solid> solidsList;
  private LinkedList<Vertex> verticesList;
  private LinkedList<Edge> edgesList;
  private LinkedList<Face> facesList;

  private HashMap<String, Object> values;
  private ArrayList<String> keys;

  private String id = "";
  private double tolerance = 0.0000001;

  // used at clone()
  private HalfEdgeDataStructure newDataStructure;
  private LinkedList<Vertex> newVerticesList = new LinkedList<Vertex>();
  private LinkedList<Edge> newEdgesList = new LinkedList<Edge>();
  private LinkedList<Face> newFacesList = new LinkedList<Face>();

  /**
   * The constructor of this class.
   */
  public HalfEdgeDataStructure() {
    solidsList = new LinkedList<Solid>();
    verticesList = new LinkedList<Vertex>();
    edgesList = new LinkedList<Edge>();
    facesList = new LinkedList<Face>();
    this.values = new HashMap<String, Object>();
    this.keys = new ArrayList<String>();
  }

  /**
   * The method fill a face through their vertices and the face id and put it in the planar subdivision. Edges list of the face are filled, as well as
   * the half-Edges list and Loops list. At last the face is added in the model.
   * @param this data structure.
   * @param vertices The List of vertices of this face.
   * @param faceId The identification of this face.
   * @param solid heds.
   */
  // Nao vai representar aramdura discreta na HEDS - isso deve ser corrigido diferenciando o elemento que deve ser inserido mesmo que replicando
  // arestas
  // por exemplo, pode ser feito via atributo do xml ou uma nova tag.
  public void fillModelFromAFace(LinkedList<Vertex> vertices, String faceId, Solid solid) {
    int edgesIDcounter = this.getEdgesList().size() + 1;

    int i;
    Edge edge;
    // a loop is created
    Loop loop = new Loop(faceId);
    Face face = new Face(faceId, loop);
    // this for creates the edges and halfeEdges and add them to the model.
    for (i = 0; i < vertices.size(); i++) {
      // Check if the vertice was added. If it does, search the respective
      // vertex and put it
      // on the list.
      // If it doesn't just put it on the list.
      if (checkVertexByIndex(vertices.get(i), this.getVerticesList())) {
        Vertex v = (searchVertexByIndex(vertices.get(i), this.getVerticesList()));
        int cont = vertices.indexOf(vertices.get(i));
        vertices.remove(vertices.get(i));
        vertices.add(cont, v);
      } else {
        this.getVerticesList().add(vertices.get(i));
      }
      // Starts creating the data structure
      if ((i + 1) == vertices.size()) {
        Vertex vs = vertices.get(i);
        Vertex ve = vertices.getFirst();

        // Check if the edge exist. If it does, search the respective
        // edge and put it on the
        // list.
        // If it doesn't create the edge and put it on the list.
        if (checkEdge(vs, ve, this.getEdgesList())) {
          // The halfEdegs are added in the loop list of
          // this face.
          // if vs==edge.vs the edges are in the same direction,
          // which is from vs to ve, so the half-edge left is the one
          // that should be set in the face loop.
          // else vs==edge.ve the edges are in the oposite direction,
          // which is from ve to vs, so the half-edge right is the one
          // that should be set in the face loop
          edge = searchEdge(vs, ve, this.getEdgesList());
          if (vs.getId().equals(edge.getVStart().getId())) {
            edge.getLeftHalfEdge().setLoop(loop);
            loop.getHalfEdgeList().add(edge.getLeftHalfEdge());
          } else if (vs.getId().equals(edge.getVEnd().getId())) {
            edge.getRightHalfEdge().setLoop(loop);
            loop.getHalfEdgeList().add(edge.getRightHalfEdge());
          }
        } else {
          edge = new Edge(edgesIDcounter + "", vs, ve);
          edgesIDcounter++;
          edge.getLeftHalfEdge().setLoop(loop);
          loop.getHalfEdgeList().add(edge.getLeftHalfEdge());
          solid.getEdgesList().add(edge);
          this.getEdgesList().add(edge);
        }
      } else {
        Vertex vs = vertices.get(i);
        Vertex ve = vertices.get(i + 1);
        if (checkEdge(vs, ve, this.getEdgesList())) {
          // The halfEdegs are added in the loop list of
          // this face.
          // if vs==edge.vs the edges are in the same direction,
          // which is from vs to ve, so the half-edge left is the one
          // that should be set in the face loop.
          // else vs==edge.ve the edges are in the oposite direction,
          // which is from ve to vs, so the half-edge right is the one
          // that should be set in the face loop
          edge = searchEdge(vs, ve, this.getEdgesList());
          if (vs.getId().equals(edge.getVStart().getId())) {
            edge.getLeftHalfEdge().setLoop(loop);
            loop.getHalfEdgeList().add(edge.getLeftHalfEdge());
          } else if (vs.getId().equals(edge.getVEnd().getId())) {
            edge.getRightHalfEdge().setLoop(loop);
            loop.getHalfEdgeList().add(edge.getRightHalfEdge());
          }
        } else {
          edge = new Edge(edgesIDcounter + "", vs, ve);
          edgesIDcounter++;
          edge.getLeftHalfEdge().setLoop(loop);
          loop.getHalfEdgeList().add(edge.getLeftHalfEdge());
          solid.getEdgesList().add(edge);
          this.getEdgesList().add(edge);
        }
      }

    }
//    Face face = new Face(faceId, loop);
    face.setSolid(solid);
    loop.setFace(face);
    solid.getFacesList().add(face);
    this.getFacesList().add(face);
//    System.out.println( this.getEdgesList().size());
  }
  
  /**
   * Returns the vertex.
   * @param solid The heds.
   * @param id The vertex identification.
   * @return the specified vertex
   */
  public Vertex getVertexByIndex(String id, Solid solid) {
    int index = Integer.parseInt(id) - 1;
    return solid.getVerticesList().get(index);
  }
  
  /**
   * Returns the vertex.
   * @param solid The heds.
   * @param id The vertex identification.
   * @return the specified vertex
   */
  public Vertex getVertexByLabel(String id, Solid solid) {
    Vertex v = new Vertex();
    for (int i = 0; i < solid.getVerticesList().size(); i++) {
      if (id.equals((solid.getVerticesList().get(i)).getId())) {
        v = (solid.getVerticesList().get(i));
      }
    }
    return v;
  }

  /**
   * Returns the vertex.
   * @param vertices the vertices list.
   * @param id The vertex identification.
   * @return the specified vertex
   */
  public Vertex getVertexByIndex(LinkedList<Vertex> vertices, String id) {
    int index = Integer.parseInt(id) - 1;
    return vertices.get(index);
  }
  
  public Vertex getVertexByLabel(LinkedList<Vertex> vertices, String id) {
  Vertex v = null;
  for (int i = 0; i < vertices.size(); i++) {
    if (id.equals(vertices.get(i).getId())) {
      v = vertices.get(i);
    }
  }
  return v;
}

  /**
   * The method check if a vertex exist in a linkedList. If they are equals return true if are not return false.
   * @param vertex The vertex.
   * @param verticesList The linkedList
   * @return compare true or false.
   */
  public boolean checkVertexByIndex(Vertex vertex, LinkedList<Vertex> verticesList) {
    boolean compare = false;
    if (verticesList != null && verticesList.size()>0) {
      int index = Integer.parseInt(vertex.getId())-1;
      if(verticesList.size()>index) {
        Vertex vl = verticesList.get(index);
        if (vertex.getId().equals(vl.getId())) {
          compare = true;
        }
      }
    }
    
    return compare;
  }
  
  /**
   * The method check if a vertex exist in a linkedList. If they are equals return true if are not return false.
   * @param vertex The vertex.
   * @param verticesList The linkedList
   * @return compare true or false.
   */
  public boolean checkVertexByLabel(Vertex vertex, LinkedList<Vertex> verticesList) {
    boolean compare = false;
    ListIterator<Vertex> itr = verticesList.listIterator();
    while (itr.hasNext()) {
      Vertex v = itr.next();
      if (v.getId().equals(vertex.getId())) {
        return true;
      } else {
        continue;
      }
    }
    return compare;
  }

  /**
   * The method search in a linkedList a vertex equals to the vertex passed as parameter.
   * @param vertex The vertex
   * @param verticesList The linkedList
   * @return The vertex founded
   */
  public Vertex searchVertexByIndex(Vertex vertex, LinkedList<Vertex> verticesList) {
    int index = Integer.parseInt(vertex.getId()) - 1;
    Vertex v = verticesList.get(index);
    return v;
  }
  
  
  /**
   * The method search in a linkedList a vertex equals to the vertex passed as parameter.
   * @param vertex The vertex
   * @param verticesList The linkedList
   * @return The vertex founded
   */
  public Vertex searchVertexByLabel(Vertex vertex, LinkedList<Vertex> verticesList) {
    Vertex v = new Vertex();
    ListIterator<Vertex> itr = verticesList.listIterator();
    while (itr.hasNext()) {
      v = itr.next();
      if (v.getId().equals(vertex.getId())) {
        return v;
      } else {
        continue;
      }
    }
    return v;
  }
  
  
  /**
   * The method check if an edges exist in a linkedlist. If they are equals return true if are not return false.
   * @param edge The edge.
   * @param edgesList The linkedList.
   * @return compare true or false.
   */
  public boolean checkEdge(Vertex vs, Vertex ve, LinkedList<Edge> edgesList) {
    boolean compare = false;
    ListIterator<Edge> itr = edgesList.listIterator();
    while (itr.hasNext()) {
      Edge ed = itr.next();
      if (ed.getVStart().getId().equals(vs.getId()) && ed.getVEnd().getId().equals(ve.getId())) {
        return true;
      } else if (ed.getVStart().getId().equals(ve.getId()) && ed.getVEnd().getId().equals(vs.getId())) {
        return true;
      } else {
        continue;
      }
    }
    return compare;
    
  }

  /**
   * The method check if an edges exist in a linkedlist. If they are equals return true if are not return false.
   * @param edge The edge.
   * @param edgesList The linkedList.
   * @return compare true or false.
   */
  public boolean checkEdgeByIndex(Edge edge, LinkedList<Edge> edgesList) {
    boolean compare = false;
    if (edgesList != null && edgesList.size()>0) {
      int index = Integer.parseInt(edge.getId())-1;
      if(edgesList.size()>index) {
        Edge el = edgesList.get(index);
        if (edge.getId().equals(el.getId())) {
          compare = true;
        }
      }
    }
    return compare;
  }
  
  /**
   * The method check if an edges exist in a linkedlist. If they are equals return true if are not return false.
   * @param edge The edge.
   * @param edgesList The linkedList.
   * @return compare true or false.
   */
  public boolean checkEdgeByLabel(Edge edge, LinkedList<Edge> edgesList) {
    boolean compare = false;
    ListIterator<Edge> itr = edgesList.listIterator();
    while (itr.hasNext()) {
      Edge ed = itr.next();
      if (ed.getVStart().getId().equals(edge.getVStart().getId()) && ed.getVEnd().getId().equals(edge.getVEnd().getId())) {
        return true;
      } else if (ed.getVStart().getId().equals(edge.getVEnd().getId()) && ed.getVEnd().getId().equals(edge.getVStart().getId())) {
        return true;
      } else {
        continue;
      }
    }
    return compare;
  }

  /**
   * The method search in a linkedList an edge equals to the edge passed as parameter.
   * @param edge The edge.
   * @param edgesList The linkedList.
   * @return The edge founded.
   */
  public Edge searchEdge(Vertex vs, Vertex ve, LinkedList<Edge> edgesList) {
    Edge edgeReturn = null;
    ListIterator<Edge> itr = edgesList.listIterator();
    while (itr.hasNext()) {
      Edge ed = itr.next();
      if (ed.getVStart().getId().equals(vs.getId()) && ed.getVEnd().getId().equals(ve.getId())) {
        edgeReturn = ed;
      } else if (ed.getVStart().getId().equals(ve.getId()) && ed.getVEnd().getId().equals(vs.getId())) {
        edgeReturn = ed;
      }
    }
    return edgeReturn;
  }
  
  /**
   * The method search in a linkedList an edge equals to the edge passed as parameter.
   * This method consider that the position in the array is the same of the edges label.
   * This consideration is computational more efficient than search by the label ina general way 
   * @param edge The edge.
   * @param edgesList The linkedList.
   * @return The edge founded.
   */
  public Edge searchEdgeByIndex(Edge edge, LinkedList<Edge> edgesList) {
    int index = Integer.parseInt(edge.getId())-1;
    Edge edgeReturn = edgesList.get(index);
    return edgeReturn;
  }
  
  /**
   * The method search in a linkedList an edge equals to the edge passed as parameter.
   * @param edge The edge.
   * @param edgesList The linkedList.
   * @return The edge founded.
   */
  public Edge searchEdgeByLabel(Edge edge, LinkedList<Edge> edgesList) {
    Edge edgeReturn = edge;
    ListIterator<Edge> itr = edgesList.listIterator();
    while (itr.hasNext()) {
      Edge ed = itr.next();
      if (ed.getVStart().getId().equals(edge.getVStart().getId()) && ed.getVEnd().getId().equals(edge.getVEnd().getId())) {
        edgeReturn = ed;
      } else if (ed.getVStart().getId().equals(edge.getVEnd().getId()) && ed.getVEnd().getId().equals(edge.getVStart().getId())) {
        edgeReturn = ed;
      }
    }
    return edgeReturn;
  }
  
  
  /**
   * fillModelFromAReplacedFace.
   * @param vertices vertices
   * @param faceId faceId
   * @param conta conta
   */
  public void fillModelFromAReplacedFace2k(LinkedList<Vertex> vertices, String faceId, int conta) {
    int i;
    Edge edge;
    HalfEdge he;
    // a loop is created
    Loop loop = new Loop(faceId);
    // this for creates the edges and halfeEdges and add them to the model.
    for (i = 0; i < vertices.size(); i++) {
      // Check if the vertice was added. If it does, search the respective
      // vertex and put it on the list.
      // If it doesn't just put it on the list.
      if (this.checkVertexByIndex(vertices.get(i), this.getVerticesList())) {
        Vertex v = (this.searchVertexByIndex(vertices.get(i), this.getVerticesList()));
        int cont = vertices.indexOf(vertices.get(i));
        vertices.remove(vertices.get(i));
        vertices.add(cont, v);
      } else {
        this.getVerticesList().add(vertices.get(i));
      }
      // Starts creeating the data structure
      if ((i + 1) == vertices.size()) {
        // A edge is create.
        edge = new Edge(vertices.get(i), vertices.getFirst());
        // Check if the edge exist. If it does, search the respective edge and
        // put it on the list.
        // If it doesn't create the edge and put it on the list.
        if (this.checkEdgeByIndex(edge, this.getEdgesList())) {
          edge = this.searchEdgeByIndex(edge, this.getEdgesList());
          he = new HalfEdge(vertices.get(i), loop, edge);
          // The halfEdegs are created and add in the loop list of this face.
          loop.getHalfEdgeList().add(he);
        } else {
          he = new HalfEdge(vertices.get(i), loop, edge);
          loop.getHalfEdgeList().add(he);
          this.getEdgesList().add(edge);
          this.edgesList.add(edge);
        }
      } else {
        edge = new Edge(vertices.get(i), vertices.get(i + 1));
        if (this.checkEdgeByIndex(edge, this.getEdgesList())) {
          edge = this.searchEdgeByIndex(edge, this.getEdgesList());
          he = new HalfEdge(vertices.get(i), loop, edge);
          loop.getHalfEdgeList().add(he);
        } else {
          he = new HalfEdge(vertices.get(i), loop, edge);
          loop.getHalfEdgeList().add(he);
          this.getEdgesList().add(edge);
          this.edgesList.add(edge);
        }
      }

    }
    Face face = new Face(faceId, loop);
    loop.setFace(face);
    this.facesList.set(conta, face);
  }
  
  /**
   * This method fills the data structure os a HEDS, based on a list of vertices.
   * 
   * @param vertices List of vertices of this face.
   * @param id Label
   */
  public void fillHalfEdgeDataStructureFromFace(LinkedList<Vertex> vertices, String id) {
    // Declaring and instatianting some variables
    LinkedList<Edge> edges = this.getEdgesList();
    LinkedList<Face> faces = this.getFacesList();
    int i;
    Edge edge;
    HalfEdge he;
    Loop loop = new Loop(id); // the face loop

    // This for creates the edges and half edges and add them to the model.
    for (i = 0; i < vertices.size(); i++) {

      // Checking if the current vertex is already inside the verticeList.
      // if (checkVertex(vertices.get(i), this.getVerticesList())) {
      // Vertex v = (searchVertex(vertices.get(i), this.getVerticesList()));
      // int cont = vertices.indexOf(vertices.get(i));
      // vertices.remove(vertices.get(i));
      // vertices.add(cont, v);
      // } else {
      // this.getVerticesList().add(vertices.get(i));
      // }
      //
      // Creating the data structure.
      if ((i + 1) == vertices.size()) { // last vertex

        // Creating an edge.
        edge = new Edge(vertices.get(i), vertices.getFirst());

        /*
         * Checking if the current edge is already inside the edgeList. If the edge already exists,
         * its rightHalfEdge (which is the internal HE or the HE associated to the face loop), has
         * already been set.
         */
        if (checkEdge(edge, this.getEdgesList())) {

          /*
           * Getting the already created edge which is inside the edgeList and setting its
           * leftHalfEdge.
           */
          edge = searchEdge(edge, this.getEdgesList());
          he = new HalfEdge(vertices.get(i), loop, edge);
          edge.setLeftHalfEdge(he);

          // Adding the halfEdge to the loop.
          loop.getHalfEdgeList().add(he);

        } else { // completely new edge

          /*
           * If the edge is a new one, create the edge and set it in the edgeList. As we are
           * creating the current face, the internal half edge (rightHalfEdge) is the HE associated
           * to the face loop.
           */
          he = new HalfEdge(vertices.get(i), loop, edge);
          edge.setRightHalfEdge(he);
          loop.getHalfEdgeList().add(he);
          edges.add(edge);
        }

      } else { // other vertices

        // Same processes from above.
        edge = new Edge(vertices.get(i), vertices.get(i + 1));

        if (checkEdge(edge, this.getEdgesList())) {
          edge = searchEdge(edge, this.getEdgesList());
          he = new HalfEdge(vertices.get(i), loop, edge);
          edge.setLeftHalfEdge(he);
          loop.getHalfEdgeList().add(he);
        } else {
          he = new HalfEdge(vertices.get(i), loop, edge);
          edge.setRightHalfEdge(he);
          loop.getHalfEdgeList().add(he);
          edges.add(edge);
        }
      }
    }
    // Creating a face
    Face face = new Face(id, loop);
    loop.setFace(face);
    faces.add(face);

  }
  
  /**
   * The method check if an edges exist in a linkedlist.
   * 
   * @param edge The edge.
   * @param edgesList The linkedList.
   * @return compare true or false.
   */
  public boolean checkEdge(Edge edge, LinkedList<Edge> edgesList) {
    boolean compare = false;
    ListIterator<Edge> itr = edgesList.listIterator();
    while (itr.hasNext()) {
      Edge ed = itr.next();
      if (ed.getVStart().getId().equals(edge.getVStart().getId())
          && ed.getVEnd().getId().equals(edge.getVEnd().getId())) {
        return true;
      } else if (ed.getVStart().getId().equals(edge.getVEnd().getId())
          && ed.getVEnd().getId().equals(edge.getVStart().getId())) {
        return true;
      } else {
        continue;
      }
    }
    return compare;
  }

  /**
   * The method search in a linkedList an edge equals to the edge passed as parameter and return it.
   * 
   * @param edge The edge.
   * @param edgesList The linkedList.
   * @return The edge founded.
   */
  public Edge searchEdge(Edge edge, LinkedList<Edge> edgesList) {
    Edge edgeReturn = edge;
    ListIterator<Edge> itr = edgesList.listIterator();
    while (itr.hasNext()) {
      Edge ed = itr.next();
      if (ed.getVStart().getId().equals(edge.getVStart().getId())
          && ed.getVEnd().getId().equals(edge.getVEnd().getId())) {
        edgeReturn = ed;
      } else if (ed.getVStart().getId().equals(edge.getVEnd().getId())
          && ed.getVEnd().getId().equals(edge.getVStart().getId())) {
        edgeReturn = ed;
      }
    }
    return edgeReturn;
  }

  /**
   * Returns a face with specified id from a planar subdivision passed as
   * parameter.
   * 
   * @param id The face identification.
   * @return The face.
   */
  public Face getFace(String id) {
    Face aux = null;
    for (int i = 0; i < facesList.size(); i++) {
      Face face = facesList.get(i);
      if (face.getId().equals(id)) {
        aux = face;
        break;
      }
    }
    return aux;
  }

  /**
   * Return the face which the informed vertex belongs to.
   * @param vertex a vertex
   * @return a face
   */
  public Face getFace(Vertex vertex) {
    Face face = null;
    boolean isinside = false;
    ListIterator<Face> faces = this.facesList.listIterator();
    while (faces.hasNext() && !isinside) {
      face = faces.next();
      isinside = vertex.isInsideWn(face);
    }

    return face;
  }

  /**
   * Set a face in a solid.
   * 
   * @param face The face.
   * @param solid The solid.
   */
  public void setFaceInASolid(Face face, Solid solid) {
    for (int i = 0; i < solid.getFacesList().size(); i++) {
      if ((solid.getFacesList().get(i)).getId().equals(face.getId())) {
        solid.getFacesList().set(i, face);
      }
    }
  }

  /**
   * Return the halfedges of a face.
   * 
   * @param face nThe face.
   * @return the linkedList of halfedges.
   */
  public LinkedList<HalfEdge> getHalfEdges(Face face) {
    Loop loop = new Loop();
    LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
    Iterator<Loop> it1 = face.getLoopList().iterator();
    while (it1.hasNext()) {
      loop = it1.next();
      Iterator<HalfEdge> it2 = loop.getHalfEdgeList().iterator();
      while (it2.hasNext()) {
        heList.add(it2.next());
      }
    }
    return heList;
  }

  /**
   * Returns the half edges that will form the face.
   * 
   * @param edgeList a list of face's edges.
   * @return heList
   */
  public LinkedList<HalfEdge> getHalfEdges(ArrayList<Edge> edgeList) {

    // Step 1: put in order the edgeList.
    ArrayList<Edge> edgeSortedList = new ArrayList<Edge>();
    ArrayList<Vertex> vertexList = new ArrayList<Vertex>();

    Vertex vLast = edgeList.get(0).getVStart();
    vertexList.add(vLast);

    int maxLoop = edgeList.size();
    for (int i = 0; i < maxLoop; i++) {
      for (int j = 0; j < edgeList.size(); j++) {
        Edge ed = edgeList.get(j);

        if ((ed.getVStart().equals(vLast)) || (ed.getVEnd().equals(vLast))) {
          if (ed.getVStart().equals(vLast)) {
            vLast = ed.getVEnd();
          } else {
            vLast = ed.getVStart();
          }
          if (!edgeSortedList.contains(ed)) {
            edgeSortedList.add(ed);
          }
          if (!vertexList.contains(vLast)) {
            vertexList.add(vLast);
          }
        }
      }

      if (edgeSortedList.size() == edgeList.size()) {
        maxLoop = i + 1;
      }
    }

    if (vertexList.size() < edgeList.size() + 1) {
      vertexList.add(vertexList.get(0));
    }

    // Step 2: make the half-edge list.
    HalfEdge heL;
    HalfEdge heR;
    LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
    LinkedList<HalfEdge> heListTemp = new LinkedList<HalfEdge>();
    Vertex vI;
    Vertex vF;
    Edge edge;

    Vertex v1 = vertexList.get(0);
    Vertex v2 = vertexList.get(1);
    Vertex v3 = vertexList.get(2);

    double deter = ComputationalGeometry.crossProductAtVectorPlane(v1, v2, v3);

    int size = vertexList.size() - 1;

    for (int i = 0; i < size; i++) {
      vI = vertexList.get(i);
      vF = vertexList.get(i + 1);

      for (int j = 0; j < edgeSortedList.size(); j++) {
        edge = edgeSortedList.get(j);
        heL = edge.getLeftHalfEdge();
        heR = edge.getRightHalfEdge();

        if (edge.getVStart().equals(vI) && edge.getVEnd().equals(vF) || edge.getVStart().equals(vF) && edge.getVEnd().equals(vI)) {
          if (deter >= 0) {
            if (heL.getVertex().equals(vI)) {
              heListTemp.add(heL);
            } else {
              heListTemp.add(heR);
            }
          } else {
            if (heL.getVertex().equals(vI)) {
              heListTemp.add(heR);
            } else {
              heListTemp.add(heL);
            }
          }
        }
      } // end for j
    } // end for i

    if (deter >= 0) {
      heList = heListTemp;
    } else {
      Iterator<HalfEdge> itr = heListTemp.descendingIterator();
      while (itr.hasNext()) {
        heList.add(itr.next());
      }
    }
    return heList;
  }

  /**
   * This method removes one face from the face's list.
   * 
   * @param faceId The face to be removed.
   */
  public void removeFace(String faceId) {
    for (int i = 0; i < this.facesList.size(); i++) {
      Face face = this.facesList.get(i);
      if (face.getId().equals(faceId)) {
        for (int j = 0; j < face.getLoopList().size(); j++) {
          for (int k = 0; k < face.getLoopList().get(j).getHalfEdgeList().size(); k++) {
            face.getLoopList().get(j).getHalfEdgeList().get(k).setLoop(null);
          }
        }
        this.getFacesList().remove(face);
      }
    }
  }

  /**
   * This method removes one face from the face's list.
   * 
   * @param face The face to be removed.
   */
  public void removeFace(Face face) {
    for (int i = 0; i < face.getLoopList().size(); i++) {
      for (int j = 0; j < face.getLoopList().get(i).getHalfEdgeList().size(); j++) {
        face.getLoopList().get(i).getHalfEdgeList().get(j).setLoop(null);
      }
    }
    this.getFacesList().remove(face);
  }

  /**
   * This method adds one face to the face's list of a planar subdivision.
   * 
   * @param face The face.
   */
  public void addFace(Face face) {
    this.getFacesList().add(face);
  }

  /**
   * Returns the edges of a face.
   * 
   * @param f The face.
   * @return The LinkedList of Edges.
   */
  public LinkedList<Edge> getEdges(Face f) {
    LinkedList<Edge> edgesFace = new LinkedList<Edge>();
    Loop loop = new Loop();
    Iterator<Loop> it1 = f.getLoopList().iterator();
    while (it1.hasNext()) {
      loop = it1.next();
      Iterator<HalfEdge> it2 = loop.getHalfEdgeList().iterator();
      while (it2.hasNext()) {
        Edge edge = it2.next().getEdge();
        if (!edgesFace.contains(edge)) {
          edgesFace.add(edge);
        }
      }
    }
    return edgesFace;
  }

  /**
   * Returns a LinkedList of edges that contains an specified vertex.
   * 
   * @param v The vertex
   * @return The LinkedList of edges
   */
  public LinkedList<Edge> getEdges(Vertex v) {
    LinkedList<Edge> edges = new LinkedList<Edge>();
    Iterator<Edge> it1 = this.getEdgesList().iterator();
    while (it1.hasNext()) {
      Edge edge = it1.next();
      if (edge.getVStart().getId().trim().equals(v.getId().trim()) || edge.getVEnd().getId().trim().equals(v.getId())) {
        edges.add(edge);
      }
    }
    return edges;
  }
  
  /**
   * Returns a LinkedList of edges that contains edges from the boundary of the heds.
   * 
   * @param v The vertex
   * @return The LinkedList of edges
   */
  public LinkedList<Edge> getOuterEdges() {
    LinkedList<Edge> edges = new LinkedList<Edge>();
    Iterator<Edge> it1 = this.getEdgesList().iterator();
    while (it1.hasNext()) {
      Edge edge = it1.next();
      if (edge.isOuter()) {
        edges.add(edge);
      }
    }
    return edges;
  }
  
  /**
   * Returns a LinkedList of vertices that contains vertices from the boundary of the heds.
   * 
   * @param v The vertex
   * @return The LinkedList of edges
   */
  public LinkedList<Vertex> getOuterVertices() {
    LinkedList<Vertex> vertices = new LinkedList<Vertex>();
    Iterator<Edge> it1 = this.getEdgesList().iterator();
    while (it1.hasNext()) {
      Edge edge = it1.next();
      if (edge.isOuter()) {
        vertices.add(edge.getLeftHalfEdge().getVertex());
      }
    }
    return vertices;
  }
  
  /**
   * Returns a LinkedList of faces that contains faces from the boundary of the heds.
   * In this case, only for a 3D-solid model.
   * @param v The vertex
   * @return The LinkedList of edges
   */
//  public LinkedList<Edge> getOuterFaces() {
//    LinkedList<Edge> edges = new LinkedList<Edge>();
//    Iterator<Edge> it1 = this.getEdgesList().iterator();
//    while (it1.hasNext()) {
//      Edge edge = it1.next();
//      if (edge.isOuter()) {
//        edges.add(edge);
//      }
//    }
//    return edges;
//  }

  /**
   * Return the vertices of a face.
   * 
   * @param f the face.
   * @return The LinkedList of vertices.
   */
  public LinkedList<Vertex> getVertices(Face f) {
    LinkedList<Vertex> verticesFace = new LinkedList<Vertex>();
    //Loop loop = new Loop();
    Iterator<Loop> it1 = f.getLoopList().iterator();
    while (it1.hasNext()) {
      Loop loop = it1.next();
      Iterator<HalfEdge> it2 = (loop.getHalfEdgeList()).iterator();
      while (it2.hasNext()) {
        Vertex v = it2.next().getVertex();
        if (!verticesFace.contains(v)) {
          verticesFace.add(v);
        }
      }
    }
    return verticesFace;
  }

  /**
   * getVertices.
   * 
   * @param p3dn A point to be search.
   * @return Returns the list of the vertex that have p3dn as coordinates.
   */
  public ArrayList<String> getVertices(IPoint3d p3dn) {
    ArrayList<String> vList = new ArrayList<String>();
    ListIterator<Vertex> itr = this.getVerticesList().listIterator();
    while (itr.hasNext()) {
      Vertex v = itr.next();
      IPoint3d p3de = v.getCoords();
      if ((p3de.getX() == p3dn.getX()) && (p3de.getY() == p3dn.getY()) && (p3de.getZ() == p3dn.getZ())) {
        vList.add(v.getId());
      } else if (Math.abs(p3de.getX() - p3dn.getX()) <= tolerance && Math.abs(p3de.getY() - p3dn.getY()) <= tolerance && Math.abs(p3de.getZ() - p3dn.getZ()) <= tolerance) {
        vList.add(v.getId());
      }
    }
    return vList;
  }

  /**
   * Returns a linkedList of faces that contains an specified vertex.
   * 
   * @param vertex The vertex.
   * @param solid The planarSubdivison.
   * @return The LinkedList of faces.
   */
  public LinkedList<Face> getFaces(Vertex vertex, Solid solid) {
    LinkedList<Face> faces = new LinkedList<Face>();
    LinkedList<Vertex> aux = new LinkedList<Vertex>();
    for (int i = 0; i < solid.getFacesList().size(); i++) {
      aux = this.getVertices(this.getFacesList().get(i));
      for (int j = 0; j < aux.size(); j++) {
        if (aux.get(j).getId().equals(vertex.getId())) {
          faces.add(solid.getFacesList().get(i));
        }
      }
    }
    return faces;
  }

  /**
   * Returns a linkedList of faces that contains an specified vertex.
   * 
   * @param vertex The vertex.
   * @return The LinkedList of faces.
   */
  public LinkedList<Face> getFaces(Vertex vertex) {
    LinkedList<Face> faces = new LinkedList<Face>();
    for (int k = 0; k < this.getSolidsList().size(); k++) {
      Solid ps = this.getSolidsList().get(k);
      for (int i = 0; i < ps.getFacesList().size(); i++) {
        LinkedList<Vertex> aux = this.getVertices(this.getFacesList().get(i));
        for (int j = 0; j < aux.size(); j++) {
          if (aux.get(j).getId().equals(vertex.getId())) {
            faces.add(ps.getFacesList().get(i));
          }
        }
      }
    }
    return faces;
  }

  /**
   * Returns a list of faces that contains a specified vertex. The search is
   * made only in the boundary of the face.
   * 
   * @param id The id of the vertex
   * @return faces A list of face
   */
  public LinkedList<Face> getFaces(String id) {
    LinkedList<Face> faces = new LinkedList<Face>();
    Iterator<Face> itr = this.getFacesList().iterator();
    while (itr.hasNext()) {
      Face face = itr.next();
      LinkedList<HalfEdge> halfEdgesFace = new LinkedList<HalfEdge>();
      halfEdgesFace = this.getHalfEdges(face);
      for (int i = 0; i < halfEdgesFace.size(); i++) {
        HalfEdge he = halfEdgesFace.get(i);
        if (he.getVertex().getId().equalsIgnoreCase(id)) {
          faces.add(face);
        }
      }
    }
    return faces;
  }

  /**
   * This method removes one edge from the edge's list.
   * 
   * @param e The edge to be removed.
   */
  public void removeEdge(Edge e) {
    this.getEdgesList().remove(e);
  }

  /**
   * Returns one edge by an identification.
   * 
   * @param id The identification.
   * @return The edge founded
   */
  public Edge getEdge(String id) {
    Edge e = new Edge();
    for (int i = 0; i < this.getEdgesList().size(); i++) {
      if (id.equals((this.getEdgesList().get(i)).getId())) {
        e = (this.getEdgesList().get(i));
      }
    }
    return e;
  }

  /**
   * This method adds one edge to the edge's list.
   * 
   * @param e The edge.
   */
  public void addEdge(Edge e) {
    this.getEdgesList().add(e);
  }

  /**
   * Returns a list of curve edge that share the same vertex.
   * 
   * @param v The vertex.
   * @return The edges list.
   */
  public ArrayList<Edge> getCurveListAtVertex(Vertex v) {
    ArrayList<Edge> curveList = new ArrayList<Edge>();
    ListIterator<Edge> itr = this.getEdgesList().listIterator();
    while (itr.hasNext()) {
      Edge edge = itr.next();
      if ((edge.getVStart().equals(v)) || (edge.getVEnd().equals(v))) {
        if ((edge.getShapeCurve() instanceof Arc) || (edge.getShapeCurve() instanceof Circle)) {
          if (!curveList.contains(edge)) {
            curveList.add(edge);
          }
        }
      }
    }
    return curveList;
  }

  /**
   * Return a list of edges from an specific loop.
   * 
   * @param loop the loop
   * @return the LinkedList of edges.
   */
  public LinkedList<Edge> getEdgesFromLoop(Loop loop) {
    LinkedList<Edge> edgesLoop = new LinkedList<Edge>();
    Iterator<HalfEdge> itr = loop.getHalfEdgeList().iterator();
    while (itr.hasNext()) {
      edgesLoop.add(itr.next().getEdge());
    }
    return edgesLoop;
  }

  /**
   * Returns a list of faces that have the same edge.
   * 
   * @param edge The edge.
   * @return the list of faces.
   */
  public ArrayList<Face> getFaces(Edge edge) {
    HalfEdge heL = edge.getLeftHalfEdge();
    HalfEdge heR = edge.getRightHalfEdge();
    ArrayList<Face> faceList = new ArrayList<Face>();
    LinkedList<HalfEdge> halfEdgesFace;
    for (int i = 0; i < this.getFacesList().size(); i++) {
      Face face = this.getFacesList().get(i);
      halfEdgesFace = new LinkedList<HalfEdge>();
      halfEdgesFace = this.getHalfEdges(face);
      for (int j = 0; j < halfEdgesFace.size(); j++) {
        if (((halfEdgesFace.get(j).getEdge().equals(heL.getEdge())) && (halfEdgesFace.get(j).getVertex().equals(heL.getVertex()))) || ((halfEdgesFace.get(j).getEdge().equals(heR.getEdge())) && (halfEdgesFace.get(j).getVertex().equals(heR.getVertex())))) {
          faceList.add(face);
        }
      }
    }
    return faceList;
  }

  /**
   * Returns the size the face's list.
   * 
   * @return The number of faces.
   */
  public int getNumberOfFaces() {
    return this.getFacesList().size();
  }

  /**
   * setFace.
   * 
   * @param id The face identification.
   * @param face The face.
   */
  public void setFace(String id, Face face) {
    for (int i = 0; i < this.getFacesList().size(); i++) {
      if (id.equals((this.getFacesList().get(i)).getId())) {
        int cont = this.getFacesList().indexOf(this.getFacesList().get(i));
        this.getFacesList().remove(this.getFacesList().get(i));
        this.getFacesList().set(cont, face);
      }
    }
  }

  /**
   * Returns the vertex.
   * 
   * @param id The vertex identification.
   * @return the specified vertex
   */
  public Vertex getVertex(String id) {
    Vertex v = new Vertex();
    for (int i = 0; i < this.getVerticesList().size(); i++) {
      if (id.equals((this.getVerticesList().get(i)).getId())) {
        v = (this.getVerticesList().get(i));
      }
    }
    return v;
  }

  /**
   * Returns the vertex.
   * 
   * @param id The vertex identification.
   * @param solid The heds.
   * @return the specified vertex
   */
  public Vertex getVertex(String id, Solid solid) {
    Vertex v = new Vertex();
    for (int i = 0; i < solid.getVerticesList().size(); i++) {
      if (id.equals((solid.getVerticesList().get(i)).getId())) {
        v = (solid.getVerticesList().get(i));
      }
    }
    return v;
  }

  /**
   * Returns the vertex.
   * 
   * @param id The vertex identification.
   * @param vertices The vertices list.
   * @return the specified vertex
   */
  public Vertex getVertex(String id, LinkedList<Vertex> vertices) {
    Vertex v = null;
    for (int i = 0; i < vertices.size(); i++) {
      if (id.equals((vertices.get(i)).getId())) {
        v = (vertices.get(i));
      }
    }
    return v;
  }

  /**
   * Return the vertex.
   * 
   * @param p3dn A point to be search
   * @return Returns the vertex.
   */
  public Vertex getVertex(IPoint3d p3dn) {
    ListIterator<Vertex> itr = this.getVerticesList().listIterator();
    while (itr.hasNext()) {
      Vertex v = itr.next();
      IPoint3d p3de = v.getCoords();
      if ((p3de.getX() == p3dn.getX()) && (p3de.getY() == p3dn.getY()) && (p3de.getZ() == p3dn.getZ())) {
        return v;
      }
      if (Math.abs(p3de.getX() - p3dn.getX()) <= tolerance && Math.abs(p3de.getY() - p3dn.getY()) <= tolerance && Math.abs(p3de.getZ() - p3dn.getZ()) <= tolerance) {
        return v;
      }
    }
    return null;
  }

  /**
   * Sets a vertex.
   * 
   * @param id The identification.
   * @param vertex The vertex.
   */
  public void setVertex(String id, Vertex vertex) {
    for (int i = 0; i < this.getVerticesList().size(); i++) {
      if (id.equals((this.getVerticesList().get(i)).getId())) {
        int cont = this.getVerticesList().indexOf(this.getVerticesList().get(i));
        this.getVerticesList().remove(this.getVerticesList().get(i));
        this.getVerticesList().set(cont, vertex);
      }
    }
  }

  /**
   * Return a list of vertex from the specific loop.
   * 
   * @param loop The loop
   * @return the linkedList of vertices.
   */
  public LinkedList<Vertex> getVertexFromLoop(Loop loop) {
    LinkedList<Vertex> verticesLoop = new LinkedList<Vertex>();
    Iterator<HalfEdge> itr = loop.getHalfEdgeList().iterator();
    while (itr.hasNext()) {
      verticesLoop.add(itr.next().getVertex());
    }
    return verticesLoop;
  }

  /**
   * This method adds one vertex to the vertex's list.
   * 
   * @param v The vertex.
   */
  public void addVertex(Vertex v) {
    this.getVerticesList().add(v);
  }

  /**
   * This method removes one vertex from the vertex's list.
   * 
   * @param v The vertex.
   */
  public void removeVertexList(Vertex v) {
    this.getVerticesList().remove(v);
  }

  /**
   * Returns the identification.
   * 
   * @return the identification
   */
  public String getId() {
    return id;
  }

  /**
   * Sets the identification.
   * 
   * @param id The identification
   */
  public void setId(String id) {
    this.id = id;
  }

  /**
   * Returns a report about the planar subdivision.
   * 
   * @return The summary.
   */
  public String getSummary() {
    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(3);
    numberFormat.setMinimumFractionDigits(3);

    String summary = "\n Planar Subdivision:";

    summary += "\n Vertices: " + this.getVerticesList().size();
    summary += "\n Edges: " + this.getEdgesList().size();
    summary += "\n Faces:  " + this.getFacesList().size();

    summary += "\n";
    summary += "\n The vertices: ";

    // Summarize Vertices
    Vertex v;
    for (int i = 0; i < this.getVerticesList().size(); i++) {
      v = (this.getVerticesList().get(i));
      summary += "\n Vertex" + v.getId() + " ( " + numberFormat.format(v.getCoords().getX()) + " , " + numberFormat.format(v.getCoords().getY()) + " , " + numberFormat.format(v.getCoords().getZ())
          + " )";
    }

    // Summarize Edges
    summary += "\n";
    summary += "\n The edges: ";

    Edge ed;
    Vertex vI;
    Vertex vF;
    for (int j = 0; j < this.getEdgesList().size(); j++) {
      ed = (this.getEdgesList().get(j));
      vI = ed.getVStart();
      vF = ed.getVEnd();
      summary += "\n Edge " + ed.getId() + "  [ v" + vI.getId() + " ( " + numberFormat.format(vI.getCoords().getX()) + " , " + numberFormat.format(vI.getCoords().getY()) + " , "
          + numberFormat.format(vI.getCoords().getZ()) + " )" + "  v" + vF.getId() + " ( " + numberFormat.format(vF.getCoords().getX()) + " , " + numberFormat.format(vF.getCoords().getY()) + " , "
          + numberFormat.format(vF.getCoords().getZ()) + " ) ] ";
    }

    // Summarize Faces
    summary += "\n";
    summary += "\n The faces: ";

    Face fc;
    HalfEdge he;
    LinkedList<HalfEdge> heList;
    LinkedList<Loop> loopList;

    for (int k = 0; k < this.getNumberOfFaces(); k++) {
      fc = (this.getFacesList().get(k));
      summary += "\n Face " + fc.getId();

      loopList = fc.getLoopList();

      for (int i = 0; i < loopList.size(); i++) {
        Loop loop = loopList.get(i);
        heList = (LinkedList<HalfEdge>) loop.getHalfEdgeList();
        summary += "\t" + loop.getId() + " [   ";
        for (int j = 0; j < heList.size(); j++) {
          he = heList.get(j);
          summary += he.getId() + " (v" + he.getVertex().getId() + ")   ";
        }
        summary += "]\n";
      }
    }

    return summary;
  }

  /**
   * Returns the half edges that will form the face.
   * 
   * @param edgeList a list of face's edges.
   * @return heList
   */
  public LinkedList<HalfEdge> getHalfEdgesToFace(ArrayList<Edge> edgeList) {

    // Step 1: put in order the edgeList.
    ArrayList<Edge> edgeSortedList = new ArrayList<Edge>();
    ArrayList<Vertex> vertexList = new ArrayList<Vertex>();

    Vertex vLast = edgeList.get(0).getVStart();
    vertexList.add(vLast);

    int maxLoop = edgeList.size();
    for (int i = 0; i < maxLoop; i++) {
      for (int j = 0; j < edgeList.size(); j++) {
        Edge ed = edgeList.get(j);

        if ((ed.getVStart().isTheSame(vLast)) || (ed.getVEnd().isTheSame(vLast))) {
          if (ed.getVStart().equals(vLast)) {
            vLast = ed.getVEnd();
          } else {
            vLast = ed.getVStart();
          }
          if (!edgeSortedList.contains(ed)) {
            edgeSortedList.add(ed);
          }
          if (!vertexList.contains(vLast)) {
            vertexList.add(vLast);
          }
        }
      }

      if (edgeSortedList.size() == edgeList.size()) {
        maxLoop = i + 1;
      }
    }

    if (vertexList.size() < edgeList.size() + 1) {
      vertexList.add(vertexList.get(0));
    }

    // Step 2: make the half-edge list.
    HalfEdge heL;
    HalfEdge heR;
    LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
    LinkedList<HalfEdge> heListTemp = new LinkedList<HalfEdge>();
    Vertex vI;
    Vertex vF;
    Edge edge;

    Vertex v1 = vertexList.get(0);
    Vertex v2 = vertexList.get(1);
    Vertex v3 = vertexList.get(2);

    double deter = ComputationalGeometry.crossProductAtVectorPlane(v1, v2, v3);

    int size = vertexList.size() - 1;

    for (int i = 0; i < size; i++) {
      vI = vertexList.get(i);
      vF = vertexList.get(i + 1);

      for (int j = 0; j < edgeSortedList.size(); j++) {
        edge = edgeSortedList.get(j);
        heL = edge.getLeftHalfEdge();
        heR = edge.getRightHalfEdge();

        if (edge.getVStart().isTheSame(vI) && edge.getVEnd().isTheSame(vF) || edge.getVStart().isTheSame(vF) && edge.getVEnd().isTheSame(vI)) {
          if (Math.abs(deter) < 0.000000001) {
            deter = 0;
          }

          if (deter > 0) {
            if (heL.getVertex().equals(vI)) {
              heListTemp.add(heL);
            } else {
              heListTemp.add(heR);
            }
          } else {
            if (heL.getVertex().equals(vI)) {
              heListTemp.add(heR);
            } else {
              heListTemp.add(heL);
            }
          }
        }
      } // end for j
    } // end for i

    if (deter > 0) {
      heList = heListTemp;
    } else {
      Iterator<HalfEdge> itr = heListTemp.descendingIterator();
      while (itr.hasNext()) {
        heList.add(itr.next());
      }
    }
    return heList;
  }

  /**
   * Returns the half edges that will form the face.
   * 
   * @param eList a list of face's edges.
   * @return heList
   */
  public LinkedList<HalfEdge> get2HalfEdges(ArrayList<Edge> eList) {
    LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
    ArrayList<Edge> edgeList = new ArrayList<Edge>();

    for (int i = 0; i < eList.size(); i++) {
      if (eList.get(i).getShapeCurve() != null) {
        edgeList.add(eList.get(i));
      }
    }

    for (int i = 0; i < eList.size(); i++) {
      if (eList.get(i).getShapeCurve() == null) {
        edgeList.add(eList.get(i));
      }
    }

    double deter = ComputationalGeometry.crossProductAtVectorPlane(edgeList.get(0).getVStart(), edgeList.get(0).getVEnd(), new Vertex("control", edgeList.get(0).getShapeCurve().getControl()));

    if (edgeList.size() == 2) {

      if (edgeList.get(0).getVStart().equals(edgeList.get(1).getVStart())) {

        if (deter < 0.0) {
          heList.add(edgeList.get(0).getRightHalfEdge());
          heList.add(edgeList.get(1).getLeftHalfEdge());
        }

        if (deter > 0.0) {
          heList.add(edgeList.get(0).getLeftHalfEdge());
          heList.add(edgeList.get(1).getRightHalfEdge());

        }

      } else {
        if (deter < 0.0) {
          heList.add(edgeList.get(0).getRightHalfEdge());
          heList.add(edgeList.get(1).getRightHalfEdge());
        }

        if (deter > 0.0) {
          heList.add(edgeList.get(0).getLeftHalfEdge());
          heList.add(edgeList.get(1).getLeftHalfEdge());
        }
      }

    } else {

      LinkedList<Vertex> vList = getVerticesList(edgeList);

      if (deter < 0.0) {
        heList.add(edgeList.get(0).getRightHalfEdge());
        for (int i = 1; i < edgeList.size(); i++) {
          if (edgeList.get(i).getLeftHalfEdge().getVertex().equals(vList.get(i))) {
            heList.add(edgeList.get(i).getLeftHalfEdge());
          } else {
            heList.add(edgeList.get(i).getRightHalfEdge());
          }
        }

      }

      if (deter > 0.0) {
        heList.add(edgeList.get(0).getLeftHalfEdge());
        for (int i = 1; i < edgeList.size(); i++) {
          if (edgeList.get(i).getLeftHalfEdge().getVertex().equals(vList.get(i))) {
            heList.add(edgeList.get(i).getLeftHalfEdge());
          } else {
            heList.add(edgeList.get(i).getRightHalfEdge());
          }
        }
      }
    }

    return heList;
  }

  /**
   * It puts in order the selected edges (clockwise or counter-clockwise).
   * 
   * @param edgeList the list of edges
   * @return closedPolygon
   */
  public boolean putEdgesInOrder(ArrayList<Edge> edgeList) {
    // Puts in order the edgeList.

    ArrayList<Vertex> vertexList = new ArrayList<Vertex>();
    ArrayList<Edge> edgeSortedList = new ArrayList<Edge>();
    boolean closedPolygon = false;

    Vertex vLast = edgeList.get(0).getVStart();
    vertexList.add(vLast);

    int maxLoop = edgeList.size();

    for (int i = 0; i < maxLoop; i++) {
      for (int j = 0; j < edgeList.size(); j++) {
        Edge ed = edgeList.get(j);

        if ((ed.getVStart().equals(vLast)) || (ed.getVEnd().equals(vLast))) {
          if (ed.getVStart().equals(vLast)) {
            vLast = ed.getVEnd();
          } else {
            vLast = ed.getVStart();
          }
          if (!edgeSortedList.contains(ed)) {
            edgeSortedList.add(ed);
          }
          if (!vertexList.contains(vLast)) {
            vertexList.add(vLast);
          }
        }
      }
      if (edgeSortedList.size() == edgeList.size()) {
        maxLoop = i + 1;
      }
    }

    closedPolygon = false;

    if (edgeSortedList.size() == 2) {
      // Verifies if the edges form a closed polygon.
      Edge edFirst = edgeSortedList.get(0);
      Edge edLast = edgeSortedList.get(1);

      Vertex edFirstVi = edFirst.getVStart();
      Vertex edFirstVf = edFirst.getVEnd();
      Vertex edLastVi = edLast.getVStart();
      Vertex edLastVf = edLast.getVEnd();

      if (((edLastVi.equals(edFirstVf)) && (edLastVf.equals(edFirstVi))) || ((edLastVf.equals(edFirstVf)) && (edLastVi.equals(edFirstVi)))) {
        closedPolygon = true;
      } else {
        closedPolygon = false;
      }

      // makes the list of vertex
      if (vertexList.size() < edgeList.size() + 1) {
        vertexList.add(vertexList.get(0));
      }
    }

    if (edgeSortedList.size() >= 3) {
      // Verifies if the edges form a closed polygon.
      Edge edFirst = edgeSortedList.get(0);
      Edge edLast = edgeSortedList.get(edgeSortedList.size() - 1);
      Edge edLast2 = edgeSortedList.get(edgeSortedList.size() - 2);

      Vertex edFirstVi = edFirst.getVStart();
      Vertex edFirstVf = edFirst.getVEnd();
      Vertex edLastVi = edLast.getVStart();
      Vertex edLastVf = edLast.getVEnd();
      Vertex edLast2Vi = edLast2.getVStart();
      Vertex edLast2Vf = edLast2.getVEnd();

      if ((edLastVi.equals(edFirstVi)) || (edLastVf.equals(edFirstVi)) || (edLastVi.equals(edFirstVf)) || (edLastVf.equals(edFirstVf))) {
        if ((edLastVi.equals(edLast2Vi)) || (edLastVf.equals(edLast2Vi)) || (edLastVi.equals(edLast2Vf)) || (edLastVf.equals(edLast2Vf))) {
          closedPolygon = true;
        } else {
          closedPolygon = false;
        }
      } else {
        closedPolygon = false;
      }

      // makes the list of vertex
      if (vertexList.size() < edgeList.size() + 1) {
        vertexList.add(vertexList.get(0));
      }
    }

    return closedPolygon;

  }

  /**
   * A method to check if a vertex is on a face.
   * 
   * @param v the vertex
   * @param f the face
   * @return if the vertex is on the face
   */
  public boolean isVertexOnFace(Vertex v, Face f) {
    ArrayList<Vertex> vList = new ArrayList<Vertex>();
    for (int i = 0; i < f.getLoopList().size(); i++) {
      for (int j = 0; j < f.getLoopList().get(i).getHalfEdgeList().size(); j++) {
        vList.add(f.getLoopList().get(i).getHalfEdgeList().get(j).getVertex());
      }
    }

    GeneralPath gp = new GeneralPath();
    gp.moveTo(vList.get(0).getCoords().getX(), vList.get(0).getCoords().getY());
    for (int i = 1; i < vList.size(); i++) {
      IPoint3d pp = vList.get(i).getCoords();
      gp.lineTo(pp.getX(), pp.getY());
    }
    gp.closePath();

    return gp.contains(v.getCoords().getX(), v.getCoords().getY());
  }

  /**
   * Returns the tolerance.
   * 
   * @return the tolerance
   */
  public double getTolerance() {
    return tolerance;
  }

  /**
   * This method sets the tolerance. The value is used to compare points
   * generated by transfinite mapping with the points in vertex.
   * 
   * @param tolerance the tolerance to set
   */
  public void setTolerance(double tolerance) {
    this.tolerance = tolerance;
  }

  /**
   * Returns true if all vertices are aligned.
   * 
   * @param eList the edges list
   * @return aligned
   */
  public boolean areVerticesAligned(ArrayList<Edge> eList) {
    boolean aligned = true;
    if (eList.size() == 2) {
      aligned = true;
    } else {
      LinkedList<Vertex> vList = getVerticesList(eList);

      for (int i = 2; i < vList.size(); i++) {
        double deter = ComputationalGeometry.crossProduct(vList.get(i - 2), vList.get(i - 1), vList.get(i));
        if (Math.abs(deter) > 0.0000001) {
          aligned = false;
          i = vList.size();
        }

      }
    }

    return aligned;
  }

  /**
   * Returns the vertices inside an edges list.
   * 
   * @param eList the edges list
   * @return vList
   */
  public LinkedList<Vertex> getVerticesList(ArrayList<Edge> eList) {
    LinkedList<Vertex> vList = new LinkedList<Vertex>();
    for (int i = 0; i < eList.size(); i++) {
      if (!vList.contains(eList.get(i).getVStart())) {
        vList.add(eList.get(i).getVStart());
      }
      if (!vList.contains(eList.get(i).getVEnd())) {
        vList.add(eList.get(i).getVEnd());
      }
    }

    return vList;
  }

  /**
   * Return the LinkedList of Vertex.
   * 
   * @return the vertices the LinkedList of Vertex.
   */
  public LinkedList<Vertex> getVerticesList() {
    return verticesList;
  }

  /**
   * This method checks if the vertex already exist on the current data
   * structure with tolerance.
   * 
   * @param p the vertex's coordinates to verify
   * @param tolX the tolerance in the x coordinate
   * @param tolY the tolerance in the y coordinate
   * @param tolZ the tolerance in the z coordinate
   * @return true if the vertex doesn't exist on the current data structure
   */
  public boolean verifyVertex(IPoint3d p, double tolX, double tolY, double tolZ) {
    boolean control = true;
    if (this.getSolidsList().size() == 0) {
      LinkedList<Vertex> vertices = this.getVerticesList();
      for (int j = 0; j < vertices.size(); j++) {
        IPoint3d vertex = vertices.get(j).getCoords();
        if (Math.abs((vertex.getX() - p.getX())) <= tolX && Math.abs((vertex.getY() - p.getY())) <= tolY && Math.abs((vertex.getZ() - p.getZ())) <= tolZ) {
          control = false;
          break;
        }
      }
    } else {
      for (int i = 0; i < this.getSolidsList().size(); i++) {
        Solid solid = this.getSolidsList().get(i);
        LinkedList<Vertex> vertices = solid.getVerticesList();
        for (int j = 0; j < vertices.size(); j++) {
          IPoint3d vertex = vertices.get(j).getCoords();
          if (Math.abs((vertex.getX() - p.getX())) <= tolX && Math.abs((vertex.getY() - p.getY())) <= tolY && Math.abs((vertex.getZ() - p.getZ())) <= tolZ) {
            control = false;
            break;
          }
        }
      }
    }
    return control;
  }

  /**
   * This method checks if the vertex already exist on the current data
   * structure.
   * 
   * @param p the vertex's coordinates to verify
   * @return true if the vertex doesn't exist on the current data structure
   */
  public boolean verifyVertex(IPoint3d p) {
    return verifyVertex(p, this.getTolerance(), this.getTolerance(), this.getTolerance());
  }

  /**
   * This method checks if the edge already exist on the current data structure.
   * 
   * @param v1 the first vertex of the edge
   * @param v2 the second vertex of the edge
   * @return true if the edge doesn't exist on the current data structure
   */
  public boolean verifyEdge(Vertex v1, Vertex v2) {
    boolean control = true;

    for (int i = 0; i < this.getEdgesList().size(); i++) {
      Edge auxE = this.getEdgesList().get(i);
      if (auxE.getShapeCurve() == null) {
        if (((auxE.getVEnd() == v1) && (auxE.getVStart() == v2)) || ((auxE.getVEnd() == v2) && (auxE.getVStart() == v1))) {
          control = false;
        }
      }
    }

    return control;
  }

  /**
   * This method checks if the edge already exist on the current data structure.
   * 
   * @param v1 the first vertex of the edge
   * @param v2 the second vertex of the edge
   * @param curve the edge's curve
   * @return true if the edge doesn't exist on the current data structure
   */
  public boolean verifyEdge(Vertex v1, Vertex v2, Curve curve) {
    boolean control = true;

    for (int i = 0; i < this.getEdgesList().size(); i++) {
      Edge auxE = this.getEdgesList().get(i);
      if (((auxE.getVEnd() == v1) && (auxE.getVStart() == v2)) || ((auxE.getVEnd() == v2) && (auxE.getVStart() == v1))) {
        if (auxE.getShapeCurve() == curve) {
          control = false;
        }
      }
    }

    return control;
  }

  /**
   * Checks if there is some edge containing the vertex on the current data
   * structure.
   * 
   * @param id The id of the vertex
   * @return true if there is a edge
   */
  public boolean verifyEdge(String id) {
    boolean control = false;

    for (int i = 0; i < this.getEdgesList().size(); i++) {
      Edge auxE = this.getEdgesList().get(i);
      Curve curve = auxE.getShapeCurve();

      if (curve == null) {
        if (auxE.getVStart().getId().equals(id)) {
          control = true;
        } else if (auxE.getVEnd().getId().equals(id)) {
          control = true;
        }
      } else if (curve instanceof Circle) {
        if (auxE.getVStart().getId().equals(id)) {
          control = true;
        } else if (auxE.getCenter().getId().equals(id)) {
          control = true;
        }
      } else if (curve instanceof Arc) {
        if (auxE.getVStart().getId().equals(id)) {
          control = true;
        } else if (auxE.getCenter().getId().equals(id)) {
          control = true;
        } else if (auxE.getVEnd().getId().equals(id)) {
          control = true;
        }
      } else if (curve instanceof QuadraticCurve) {
        if (auxE.getVStart().getId().equals(id)) {
          control = true;
        } else if (auxE.getControl1().getId().equals(id)) {
          control = true;
        } else if (auxE.getVEnd().getId().equals(id)) {
          control = true;
        }
      } else if (curve instanceof CubicCurve) {
        if (auxE.getVStart().getId().equals(id)) {
          control = true;
        } else if (auxE.getControl1().getId().equals(id)) {
          control = true;
        } else if (auxE.getControl2().getId().equals(id)) {
          control = true;
        } else if (auxE.getVEnd().getId().equals(id)) {
          control = true;
        }
      } else if (curve instanceof L3Curve) {
        if (auxE.getVStart().getId().equals(id)) {
          control = true;
        } else if (auxE.getControl1().getId().equals(id)) {
          control = true;
        } else if (auxE.getVEnd().getId().equals(id)) {
          control = true;
        }
      } else if (curve instanceof L4Curve) {
        if (auxE.getVStart().getId().equals(id)) {
          control = true;
        } else if (auxE.getControl1().getId().equals(id)) {
          control = true;
        } else if (auxE.getControl2().getId().equals(id)) {
          control = true;
        } else if (auxE.getVEnd().getId().equals(id)) {
          control = true;
        }
      } else if (curve instanceof Group) {
        if (auxE.getVStart().getId().equals(id)) {
          control = true;
        } else if (auxE.getVEnd().getId().equals(id)) {
          control = true;
        }
      }

    }

    return control;
  }

  /**
   * This method checks if the edge already exist on the current data structure.
   * 
   * @param e The edge
   * @return true if the edge doesn't exist on the current data structure
   */
  public boolean verifyEdge(Edge e) {
    Vertex vStart = e.getVStart();
    Vertex vEnd = e.getVEnd();

    IPoint3d p1 = new IPoint3d(vStart.getCoords());
    IPoint3d p2 = new IPoint3d(vEnd.getCoords());

    double tol = this.getTolerance();

    boolean control = true;

    for (int i = 0; i < this.getEdgesList().size(); i++) {
      IPoint3d v1 = this.getEdgesList().get(i).getVStart().getCoords();
      IPoint3d v2 = this.getEdgesList().get(i).getVEnd().getCoords();

      if (((Math.abs((v1.getX() - p1.getX())) <= tol && Math.abs((v1.getY() - p1.getY())) <= tol && Math.abs((v1.getZ() - p1.getZ())) <= tol)
          && (Math.abs((v2.getX() - p2.getX())) <= tol && Math.abs((v2.getY() - p2.getY())) <= tol && Math.abs((v2.getZ() - p2.getZ())) <= tol))
          || ((Math.abs((v1.getX() - p2.getX())) <= tol && Math.abs((v1.getY() - p2.getY())) <= tol && Math.abs((v1.getZ() - p2.getZ())) <= tol)
              && (Math.abs((v2.getX() - p1.getX())) <= tol && Math.abs((v2.getY() - p1.getY())) <= tol && Math.abs((v2.getZ() - p1.getZ())) <= tol))) {
        control = false;
        break;
      }
    }

    return control;
  }

  /**
   * Gets the list of edges that containing the vertex.
   * 
   * @param id the ID of the vertex
   * @return the list of the id
   */
  public ArrayList<String> getEdgesByVertexId(String id) {
    ArrayList<String> eList = new ArrayList<String>();

    for (int i = 0; i < this.getEdgesList().size(); i++) {
      Edge auxE = this.getEdgesList().get(i);
      Curve curve = auxE.getShapeCurve();

      if (curve == null) {
        if (auxE.getVStart().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        } else if (auxE.getVEnd().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        }
      } else if (curve instanceof Circle) {
        if (auxE.getVStart().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        } else if (auxE.getCenter().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        }
      } else if (curve instanceof Arc) {
        if (auxE.getVStart().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        } else if (auxE.getCenter().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        } else if (auxE.getVEnd().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        }
      } else if (curve instanceof QuadraticCurve) {
        if (auxE.getVStart().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        } else if (auxE.getControl1().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        } else if (auxE.getVEnd().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        }
      } else if (curve instanceof CubicCurve) {
        if (auxE.getVStart().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        } else if (auxE.getControl1().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        } else if (auxE.getControl2().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        } else if (auxE.getVEnd().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        }
      } else if (curve instanceof L3Curve) {
        if (auxE.getVStart().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        } else if (auxE.getControl1().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        } else if (auxE.getControl2().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        } else if (auxE.getVEnd().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        }
      } else if (curve instanceof L4Curve) {
        if (auxE.getVStart().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        } else if (auxE.getControl1().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        } else if (auxE.getControl2().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        } else if (auxE.getVEnd().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        }
      } else if (curve instanceof Group) {
        if (auxE.getVStart().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        } else if (auxE.getVEnd().getId().equals(id)) {
          if (!eList.contains(auxE.getId())) {
            eList.add(auxE.getId());
          }
        }
      }

    }

    return eList;
  }

  /**
   * Checks if there is some edge containing the vertex as the start or the end
   * point on the current data structure.
   * 
   * @param id the ID of the vertex
   * @return true if there is a edge
   */
  public boolean isStartEndEdgePoint(String id) {
    boolean control = false;

    for (int i = 0; i < this.getEdgesList().size(); i++) {
      Edge auxE = this.getEdgesList().get(i);

      if ((id == auxE.getVStart().getId()) || (id == auxE.getVEnd().getId())) {
        return true;
      }

    }

    return control;
  }

  /**
   * Checks if there is some edge containing the vertex as a control point on
   * the current data structure.
   * 
   * @param id the ID of the vertex
   * @return true if there is a edge
   */
  public boolean isControlEdgePoint(String id) {
    double x = this.getVertex(id).getCoords().getX();
    double y = this.getVertex(id).getCoords().getY();
    double z = this.getVertex(id).getCoords().getZ();
    boolean control = false;

    for (int i = 0; i < this.getEdgesList().size(); i++) {
      Edge auxE = this.getEdgesList().get(i);
      Curve curve = auxE.getShapeCurve();

      if (curve instanceof Circle) {
        if ((((Circle) curve).getCenter().getX() == x) && (((Circle) curve).getCenter().getY() == y) && (((Circle) curve).getCenter().getZ() == z)) {
          control = true;
        }
      } else if (curve instanceof Arc) {
        if ((((Arc) curve).getCenter().getX() == x) && (((Arc) curve).getCenter().getY() == y) && (((Arc) curve).getCenter().getZ() == z)) {
          control = true;
        }
      } else if (curve instanceof QuadraticCurve) {
        if ((((QuadraticCurve) curve).getControlPoint().getX() == x) && (((QuadraticCurve) curve).getControlPoint().getY() == y) && (((QuadraticCurve) curve).getControlPoint().getZ() == z)) {
          control = true;
        }
      } else if (curve instanceof CubicCurve) {
        if ((((CubicCurve) curve).getControlPoint1().getX() == x) && (((CubicCurve) curve).getControlPoint1().getY() == y) && (((CubicCurve) curve).getControlPoint1().getZ() == z)) {
          control = true;
        } else if ((((CubicCurve) curve).getControlPoint2().getX() == x) && (((CubicCurve) curve).getControlPoint2().getY() == y) && (((CubicCurve) curve).getControlPoint2().getZ() == z)) {
          control = true;
        }
      }

    }

    return control;
  }

  /**
   * This method checks if the face already exist on the current data structure.
   * 
   * @param heList the list of half-edges of the face
   * @return true (should be implemented)
   */
  public boolean verifyFaceHe(LinkedList<HalfEdge> heList) {
    boolean control = true;
    return control;
  }

  /**
   * This method checks if the face already exist on the current data structure.
   * 
   * @param vList the list of vertices of the face
   * @return true (should be implemented)
   */
  public boolean verifyFaceV(LinkedList<Vertex> vList) {
    boolean control = true;
    return control;
  }

  /**
   * This method checks if the face already exist on the current data structure.
   * 
   * @param edge the circular edge of the face
   * @return true (should be implemented)
   */
  public boolean verifyFaceE(Edge edge) {
    boolean control = true;
    return control;
  }

  /**
   * Return the specified solid.
   * 
   * @param id the id.
   * @return the solid.
   */
  public Solid getSolid(String id) {
    Solid solid = null;
    Iterator<Solid> it = this.getSolidsList().iterator();
    while (it.hasNext()) {
      Solid aux = it.next();
      if (aux.getId().equals(id)) {
        solid = aux;
      }
    }
    return solid;
  }

  /**
   * Return the LinkedList of PlanarSubdivision.
   * 
   * @return the solidList the LinkedList of PlanarSubdivision.
   */
  public LinkedList<Solid> getSolidsList() {
    return solidsList;
  }

  /**
   * Set the LinkedList of PlanarSubdivision to solidList.
   * 
   * @param solidsList the solidList to set
   */
  public void setSolidsList(LinkedList<Solid> solidsList) {
    this.solidsList = solidsList;
  }

  /**
   * Returns a value of this face.
   * 
   * @param key The key of the value.
   * @return The face value.
   */
  public Object getValue(String key) {
    return this.values.get(key);
  }

  /**
   * The method set a value at a key of the face values.
   * 
   * @param key The key of the value.
   * @param value The value.
   */
  public void setValue(String key, Object value) {
    if (!this.keys.contains(key)) {
      this.keys.add(key);
    }
    this.values.put(key, value);
  }

  /**
   * Returns true if the node has the point values for the key.
   * 
   * @param key The key of the point values.
   * @return True if the node has the point values for the key.
   */
  public boolean valuesContainsKey(String key) {
    return this.values.containsKey(key);
  }

  /**
   * The method return the values.
   * 
   * @return Returns The values.
   */
  public HashMap<String, Object> getValues() {
    return this.values;
  }

  /**
   * Returns the keys of this face.
   * 
   * @return The keys of this face.
   */
  public ArrayList<String> getKeys() {
    return keys;
  }

  /**
   * setKeys.
   * 
   * @param keys The keys to set.
   */
  public void setKeys(ArrayList<String> keys) {
    this.keys = keys;
  }

  /**
   * The method sets the HashMap.
   * 
   * @param values the values to set
   */
  public void setValues(HashMap<String, Object> values) {
    this.values = values;
  }

  /**
   * Set the LinkedList of Vertex to vertices.
   * 
   * @param vertices the vertices to set
   */
  public void setVerticesList(LinkedList<Vertex> vertices) {
    this.verticesList = vertices;
  }

  /**
   * Return the LinkedList of Edge.
   * 
   * @return the edges the LinkedList of Edge.
   */
  public LinkedList<Edge> getEdgesList() {
    return edgesList;
  }

  /**
   * Set the LinkedList of Edge to edges.
   * 
   * @param edges the edges to set
   */
  public void setEdgesList(LinkedList<Edge> edges) {
    this.edgesList = edges;
  }

  /**
   * Return the LinkedList of Face.
   * 
   * @return the faces the LinkedList of Face.
   */
  public LinkedList<Face> getFacesList() {
    return facesList;
  }

  /**
   * Set the LinkedList of Face to faces.
   * 
   * @param faces the faces to set
   */
  public void setFacesList(LinkedList<Face> faces) {
    this.facesList = faces;
  }

  /**
   * Divides an edge in "n" edges and returns the labels of the "n-1" new 
   * vertices.
   * @param edge the edge to be divided
   * @param n the number of subdivisions
   * @return the new "n-1" vertices labels
   * @throws Exception exception
   */
  public String[] divideEdge(Edge edge, int n) throws Exception {

    //Initialization of an array containing the labels of the new vertices
    String[] labels = new String[n - 1];

    //The original vertices of the edge
    Vertex originalV1 = edge.getVStart();
    Vertex originalV2 = edge.getVEnd();

    /*
     * Read the shape of this edge. If the shape is not defined, then 
     * create a "linear curve". If a shape does exist and is different 
     * from a linear curve, return an "Operation non supported" message.
     */
    Curve curve = edge.getShapeCurve();
    if (curve == null) {
      curve = new LinearCurve(originalV1.getCoords(), originalV2.getCoords());
    } else if (curve != null && !(curve instanceof LinearCurve)) {
      throw new Exception("Division of a non-linear edge non supported");
    }

    //Dividing the curve
    curve.setNParts(n);
    ((LinearCurve) curve).discrete();

    //Creation of the new "n-1" vertices
    IPoint3d[] points = curve.getDiscrete(); //This contains both the previous and the new vertices coordinates
    Vertex[] vertices = new Vertex[n + 1]; //This contains just the new "n-1" vertices
    String label;
    Vertex vertex;
    vertices[0] = originalV1;
    for (int i = 1; i < n; i++) {
      label = "" + (Integer.parseInt(this.getVerticesList().getLast().getId()) + 1);
      vertex = new Vertex(label, points[i]);
      labels[i - 1] = label;
      vertices[i] = vertex;
      this.addVertex(vertex);
    }
    vertices[n] = originalV2;

    /*
     * Reducing the original edge. The end vertex of the original edge is 
     * changed to the first one of the newly created vertices. Before 
     * operating the change, the original end vertex is stored in the 
     * variable "originalV2", since it must be used to created the last 
     * edge of the subdivision.
     */
    edge.setVEnd(vertices[1]);

    /*
     * Creation of the new edges. A number of "n-1" new edge is created. Once 
     * an edge is created, its half-edges must be added to the loops of the 
     * faces containing the original edge.
     */
    //The loops to with the half-edges of this edge belong to
    Loop rightLoop = edge.getRightHalfEdge().getLoop();
    Loop leftLoop = edge.getLeftHalfEdge().getLoop();
    Edge newEdge;
    String newEdgeLabel;
    for (int i = 1; i < n; i++) {
      //Creation of the new edge
      newEdgeLabel = "" + (Integer.parseInt(this.getEdgesList().getLast().getId()) + 1);
      newEdge = new Edge(newEdgeLabel, vertices[i], vertices[i + 1]);
      this.addEdge(newEdge);
      //Putting the new half-edges in the proper loops at the proper position
      if (rightLoop != null) {
        rightLoop.getHalfEdgeList().add((rightLoop.getHalfEdgeList().indexOf(edge.getRightHalfEdge())) + i, 
            newEdge.getRightHalfEdge());
      }
      if (leftLoop != null) {
        leftLoop.getHalfEdgeList().add((leftLoop.getHalfEdgeList().indexOf(edge.getLeftHalfEdge())) + i, 
            newEdge.getLeftHalfEdge());
      }
    }
    return labels;
  }

  /**
   * A method to clone the data structure.
   * 
   * @return the new data structure
   */
  public HalfEdgeDataStructure clone() {
    newDataStructure = new HalfEdgeDataStructure();

    newVerticesList.clear();
    newEdgesList.clear();
    newFacesList.clear();

    newVerticesList.addAll(this.getVerticesList());
    newEdgesList.addAll(this.getEdgesList());
    newFacesList.addAll(this.getFacesList());

    for (int i = 0; i < newFacesList.size(); i++) {
      copyFace(newFacesList.get(i));
    }
    for (int i = 0; i < newEdgesList.size(); i++) {
      copyEdge(newEdgesList.get(i));
    }
    for (int i = 0; i < newVerticesList.size(); i++) {
      copyVertex(newVerticesList.get(i));
    }

    return newDataStructure;

  }

  /**
   * This method copies the selected vertex.
   * 
   * @param v the vertex to copy
   * @return the vertex copied
   */
  private Vertex copyVertex(Vertex v) {
    IPoint3d p = new IPoint3d(v.getCoords());
    Vertex newV = new Vertex();
    IPoint3d coords = new IPoint3d(p.getX(), p.getY(), p.getZ());

    if (newDataStructure.verifyVertex(coords)) {
      ConstructVertex opMv = new ConstructVertex(newDataStructure);
      opMv.addVertex(coords);
      newV = opMv.getVertex();
      newV.setId(v.getId());
      newV.getValues().putAll(v.getValues());
    } else {
      newV = newDataStructure.getVertex(coords);
    }

    return newV;
  }

  /**
   * This method copies the selected edge.
   * 
   * @param e the edge to copy
   * @return the copied edge
   */
  private Edge copyEdge(Edge e) {
    Curve curve = e.getShapeCurve();
    Edge edge = new Edge();

    if (newDataStructure.verifyEdge(e)) {
      if (curve == null) {
        // copy the start point
        Vertex start = this.copyVertex(e.getVStart());
        newVerticesList.remove((Vertex) e.getVStart());
        // copy the end point
        Vertex end = this.copyVertex(e.getVEnd());
        newVerticesList.remove((Vertex) e.getVEnd());
        // make a new straight edge
        ConstructEdge opMe = new ConstructEdge(newDataStructure);
        opMe.addEdge(start, end);
        edge = opMe.getEdge();
      } else if (curve instanceof Circle) {
        // copy the center point
        Vertex center = this.copyVertex(this.getVertex(((Circle) e.getShapeCurve()).getCenter()));
        if (newDataStructure.getEdges(center).isEmpty()) {
          center.setCtrlVertex(true);
        }
        newVerticesList.remove(this.getVertex(((Circle) e.getShapeCurve()).getCenter()));
        // copy the start point
        Vertex start = this.copyVertex(this.getVertex(((Circle) e.getShapeCurve()).getPStart()));
        newVerticesList.remove(this.getVertex(((Circle) e.getShapeCurve()).getPStart()));
        // make a new circle
        Circle circle = new Circle(center.getCoords(), start.getCoords());
        ConstructEdge opMe = new ConstructEdge(newDataStructure);
        opMe.addEdge(start, start, circle);
        edge = opMe.getEdge();
      } else if (curve instanceof Arc) {
        // copy the center point
        Vertex center = this.copyVertex(this.getVertex(((Arc) e.getShapeCurve()).getCenter()));
        if (newDataStructure.getEdges(center).isEmpty()) {
          center.setCtrlVertex(true);
        }
        newVerticesList.remove(this.getVertex(((Arc) e.getShapeCurve()).getCenter()));
        // copy the start point
        Vertex start = this.copyVertex(this.getVertex(((Arc) e.getShapeCurve()).getStart()));
        newVerticesList.remove(this.getVertex(((Arc) e.getShapeCurve()).getStart()));
        // copy the end point
        Vertex end = this.copyVertex(this.getVertex(((Arc) e.getShapeCurve()).getEnd()));
        newVerticesList.remove(this.getVertex(((Arc) e.getShapeCurve()).getEnd()));
        // make a new arc
        IPoint3d aux = new IPoint3d(center.getCoords().getX() + 10, center.getCoords().getY(), center.getCoords().getZ());
        Arc arc = new Arc(center.getCoords(), start.getCoords(), end.getCoords(), aux);
        ConstructEdge opMe = new ConstructEdge(newDataStructure);
        opMe.addEdge(start, end, arc);
        edge = opMe.getEdge();
      } else if (curve instanceof QuadraticCurve) {
        // copy the control point
        Vertex control = this.copyVertex(this.getVertex(((QuadraticCurve) e.getShapeCurve()).getControlPoint()));
        if (newDataStructure.getEdges(control).isEmpty()) {
          control.setCtrlVertex(true);
        }
        newVerticesList.remove(this.getVertex(((QuadraticCurve) e.getShapeCurve()).getControlPoint()));
        // copy the start point
        Vertex start = this.copyVertex(this.getVertex(((QuadraticCurve) e.getShapeCurve()).getPIni()));
        newVerticesList.remove(this.getVertex(((QuadraticCurve) e.getShapeCurve()).getPIni()));
        // copy the end point
        Vertex end = this.copyVertex(this.getVertex(((QuadraticCurve) e.getShapeCurve()).getPEnd()));
        newVerticesList.remove(this.getVertex(((QuadraticCurve) e.getShapeCurve()).getPEnd()));
        // make a new quadratic curve
        QuadraticCurve quad = new QuadraticCurve(start.getCoords(), control.getCoords(), end.getCoords());
        ConstructEdge opMe = new ConstructEdge(newDataStructure);
        opMe.addEdge(start, end, quad);
        edge = opMe.getEdge();
      } else if (curve instanceof CubicCurve) {
        // copy the control point 1
        Vertex control1 = this.copyVertex(this.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint1()));
        if (newDataStructure.getEdges(control1).isEmpty()) {
          control1.setCtrlVertex(true);
        }
        newVerticesList.remove(this.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint1()));
        // copy the control point 2
        Vertex control2 = this.copyVertex(this.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint2()));
        if (newDataStructure.getEdges(control2).isEmpty()) {
          control2.setCtrlVertex(true);
        }
        newVerticesList.remove(this.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint2()));
        // copy the start point
        Vertex start = this.copyVertex(this.getVertex(((CubicCurve) e.getShapeCurve()).getPIni()));
        newVerticesList.remove(this.getVertex(((CubicCurve) e.getShapeCurve()).getPIni()));
        // copy the end point
        Vertex end = this.copyVertex(this.getVertex(((CubicCurve) e.getShapeCurve()).getPEnd()));
        newVerticesList.remove(this.getVertex(((CubicCurve) e.getShapeCurve()).getPEnd()));
        // make a new quadratic curve
        CubicCurve cubic = new CubicCurve(start.getCoords(), control1.getCoords(), control2.getCoords(), end.getCoords());
        ConstructEdge opMe = new ConstructEdge(newDataStructure);
        opMe.addEdge(start, end, cubic);
        edge = opMe.getEdge();
      } else if (curve instanceof L3Curve) {
        // copies the point 1
        Vertex p1 = this.copyVertex(this.getVertex(((L3Curve) e.getShapeCurve()).getPIni()));
        newVerticesList.remove(this.getVertex(((L3Curve) e.getShapeCurve()).getPIni()));
        // copies the point 3
        Vertex p3 = this.copyVertex(this.getVertex(((L3Curve) e.getShapeCurve()).getPEnd()));
        newVerticesList.remove(this.getVertex(((L3Curve) e.getShapeCurve()).getPEnd()));
        // makes a new l3 curve
        L3Curve l3 = new L3Curve(p1.getCoords(), ((L3Curve) e.getShapeCurve()).getP2(), p3.getCoords());
        ConstructEdge opMe = new ConstructEdge(newDataStructure);
        opMe.addEdge(p1, p3, l3);
        edge = opMe.getEdge();
      } else if (curve instanceof L4Curve) {
        // copies the point 1
        Vertex p1 = this.copyVertex(this.getVertex(((L4Curve) e.getShapeCurve()).getPIni()));
        newVerticesList.remove(this.getVertex(((L4Curve) e.getShapeCurve()).getPIni()));
        // copies the point 4
        Vertex p4 = this.copyVertex(this.getVertex(((L4Curve) e.getShapeCurve()).getPEnd()));
        newVerticesList.remove(this.getVertex(((L4Curve) e.getShapeCurve()).getPEnd()));
        // makes a new l4 curve
        L4Curve l4 = new L4Curve(p1.getCoords(), ((L4Curve) e.getShapeCurve()).getP2(), ((L4Curve) e.getShapeCurve()).getP3(), p4.getCoords());
        ConstructEdge opMe = new ConstructEdge(newDataStructure);
        opMe.addEdge(p1, p4, l4);
        edge = opMe.getEdge();
      } else if (curve instanceof Group) {
        // copies the point 1
        Vertex p1 = this.copyVertex(this.getVertex(((Group) e.getShapeCurve()).getPIni()));
        newVerticesList.remove(this.getVertex(((Group) e.getShapeCurve()).getPIni()));
        // copies the point 4
        Vertex p4 = this.copyVertex(this.getVertex(((Group) e.getShapeCurve()).getPEnd()));
        newVerticesList.remove(this.getVertex(((Group) e.getShapeCurve()).getPEnd()));
        ConstructEdge opMe = new ConstructEdge(newDataStructure);
        opMe.addEdge(p1, p4, e.getShapeCurve());
        edge = opMe.getEdge();
      }
      
      // copy internal vertices
      LinkedList<Vertex> internalVertices = new LinkedList<Vertex>();
      for (int i = 0; i < e.getRightHalfEdge().getInternalVertices().size(); i++) {
        internalVertices.add(this.copyVertex(e.getRightHalfEdge().getInternalVertices().get(i)));
        newVerticesList.remove(e.getRightHalfEdge().getInternalVertices().get(i));
      }
      edge.getRightHalfEdge().getInternalVertices().addAll(internalVertices);
      Collections.reverse(internalVertices);
      edge.getLeftHalfEdge().getInternalVertices().addAll(internalVertices);

      edge.setId(e.getId());
      edge.getValues().putAll(e.getValues());
    } else {
      edge = newDataStructure.getEdge(e.getId());
    }

    return edge;

  }

  /**
   * This method copies the face.
   * 
   * @param f the face to copy
   */
  private void copyFace(Face f) {
    Face face = new Face();
    
    for (int i = 0; i < f.getLoopList().size(); i++) {
      boolean isCircle = false;
      Edge e = new Edge();
      ArrayList<Edge> copiedEdgesForFaceList = new ArrayList<Edge>();
      // coping the edges (and vertices) of the face
      if (f.getLoopList().get(i).getHalfEdgeList().get(0).getEdge().getShapeCurve() instanceof Circle) { // if it's a circle
        isCircle = true;
        e = this.copyEdge(f.getLoopList().get(i).getHalfEdgeList().get(0).getEdge());
        newEdgesList.remove((Edge) f.getLoopList().get(i).getHalfEdgeList().get(0).getEdge());

        Circle auxCurve = (Circle) e.getShapeCurve();
        int np = auxCurve.getAuxiliarPoints().length;
        for (int a = 0; a < (np - 1); a++) {
          IPoint3d coord1 = auxCurve.getAuxiliarPoints()[a];
          IPoint3d coord2 = auxCurve.getAuxiliarPoints()[a + 1];
          Vertex v1 = new Vertex("", coord1);
          Vertex v2 = new Vertex("", coord2);
          Edge aux = new Edge(v1, v2);
          copiedEdgesForFaceList.add(aux);
        }
        IPoint3d coord1 = auxCurve.getAuxiliarPoints()[0];
        IPoint3d coord2 = auxCurve.getAuxiliarPoints()[np - 1];
        Vertex v1 = new Vertex("", coord1);
        Vertex v2 = new Vertex("", coord2);
        Edge aux = new Edge(v1, v2);
        copiedEdgesForFaceList.add(aux);
      } else { // if it isn't a circle
        isCircle = false;
        LinkedList<Edge> edgesOfFaceList = new LinkedList<Edge>();
        for (int j = 0; j < f.getLoopList().get(i).getHalfEdgeList().size(); j++) {
          if (!edgesOfFaceList.contains((Edge) f.getLoopList().get(i).getHalfEdgeList().get(j).getEdge())) {
            edgesOfFaceList.add(f.getLoopList().get(i).getHalfEdgeList().get(j).getEdge());
          }
        }
        for (int j = 0; j < edgesOfFaceList.size(); j++) {
          e = this.copyEdge(edgesOfFaceList.get(j));
          copiedEdgesForFaceList.add(e);
          newEdgesList.remove((Edge) edgesOfFaceList.get(j));
        }
      }

      // composing the face
      LinkedList<HalfEdge> heList = newDataStructure.getHalfEdgesToFace(copiedEdgesForFaceList);
      if (i == 0) { // if external loop, create new face
        this.rebuildFace(newDataStructure, f, heList);
        if (isCircle) {
          newDataStructure.getFacesList().getLast().getLoopList().get(i).getHalfEdgeList().get(0).setEdge(e);
          newDataStructure.getFacesList().getLast().getLoopList().get(i).getHalfEdgeList().get(0).setVertex(e.getVStart());
          newDataStructure.getFacesList().getLast().getLoopList().get(i).setHalfEdgeList(heList);
        }
        face = this.getFacesList().getLast();
        face.setId(f.getId());
      } else { // if internal loop, add hole to the face
        Loop loop = new Loop();
        loop.setHalfEdgeList(heList);
        newDataStructure.getFacesList().getLast().getLoopList().add(loop);
        loop.setFace(newDataStructure.getFacesList().getLast());
        if (isCircle) {
          newDataStructure.getFacesList().getLast().getLoopList().get(i).getHalfEdgeList().get(0).setEdge(e);
          newDataStructure.getFacesList().getLast().getLoopList().get(i).getHalfEdgeList().get(0).setVertex(e.getVStart());
          newDataStructure.getFacesList().getLast().getLoopList().get(i).setHalfEdgeList(heList);
        }
      }

    }
  }

  /**
   * Creates and add a new face in heds coping the hashMap of the old face.
   * @param heds heds
   * @param oldFace oldFace
   * @param heList heList
   */
  @SuppressWarnings("unchecked")
  public void rebuildFace(HalfEdgeDataStructure heds, Face oldFace, LinkedList<HalfEdge> heList) {
    Loop loop = new Loop();
    loop.setHalfEdgeList(heList);
    for (int i = 0; i < heList.size(); i++) {
      heList.get(i).setLoop(loop);
    }
    Face face = new Face((heds.getFacesList().size() + 1) + "", loop);
    face.setValues((HashMap<String, Object>) oldFace.getValues().clone());
    loop.setFace(face);
    heds.getFacesList().add(face);
  }
  
  /**
   * This method replaces the incidence of the face.
   * @param face face
   * @param newEdge newEdge
   * @param vStart vStart
   * @param vEnd vEnd
   * @param edgesToReplace edgesToReplace
   * @param verticesToReplace verticesToReplace
   */
  public void replaceEdge(Face face, Edge newEdge, Vertex vStart, Vertex vEnd, ArrayList<Edge> edgesToReplace, ArrayList<Vertex> verticesToReplace) {

    for (int k = 0; k < face.getLoopList().get(0).getHalfEdgeList().size(); k++) {

      HalfEdge halfEdge = face.getLoopList().get(0).getHalfEdgeList().get(k);
      Edge edge = halfEdge.getEdge();

      if (edge.getVStart().getId().equals(vStart.getId()) && edge.getVEnd().getId().equals(vEnd.getId())) {
        if (halfEdge.equals(edge.getRightHalfEdge())) { // RightHalfEdge
          Edge edge1 = new Edge();
          edge1 = newEdge;
          face.getLoopList().get(0).getHalfEdgeList().set(k, edge1.getRightHalfEdge());
          edgesToReplace.add(edge);

        } else {
          Edge edge1 = new Edge();
          edge1 = newEdge;
          face.getLoopList().get(0).getHalfEdgeList().set(k, edge1.getLeftHalfEdge());
          edgesToReplace.add(edge);

        }

      } else if (edge.getVStart().getId().equals(vEnd.getId()) && edge.getVEnd().getId().equals(vStart.getId())) {
        if (halfEdge.equals(edge.getRightHalfEdge())) { // RightHalfEdge
          Edge edge1 = new Edge(newEdge.getVStart(), newEdge.getVEnd());
          face.getLoopList().get(0).getHalfEdgeList().set(k, edge1.getRightHalfEdge());
          edgesToReplace.add(edge);

        } else {
          Edge edge1 = new Edge(newEdge.getVStart(), newEdge.getVEnd());
          face.getLoopList().get(0).getHalfEdgeList().set(k, edge1.getLeftHalfEdge());
          edgesToReplace.add(edge);

        }

      } else if (edge.getVStart().getId().equals(vStart.getId())) {
        Edge edge1 = new Edge(newEdge.getVStart(), edge.getVEnd());
        if (halfEdge.equals(edge.getRightHalfEdge())) { // RightHalfEdge
          this.addEdge(edge1);
          face.getLoopList().get(0).getHalfEdgeList().set(k, edge1.getRightHalfEdge());
          edgesToReplace.add(edge);

        } else { // LeftHalfEdge
          this.addEdge(edge1);
          face.getLoopList().get(0).getHalfEdgeList().set(k, edge1.getLeftHalfEdge());
          edgesToReplace.add(edge);
        }
        verticesToReplace.add(edge.getVStart());

        for (int i = 0; i < face.getOldEdgesVizinhas().size(); i++) {
          Edge busca = face.getOldEdgesVizinhas().get(i);
          if (busca.equals(edge)) {
            face.getOldEdgesVizinhas().set(i, edge1);
          }
        }
        for (int i = 0; i < face.getNewEdgesVizinhas().size(); i++) {
          Edge busca = face.getNewEdgesVizinhas().get(i);
          if (busca.equals(edge)) {
            face.getNewEdgesVizinhas().set(i, edge1);
          }
        }

      } else if (edge.getVStart().getId().equals(vEnd.getId())) {
        Edge edge1 = new Edge(newEdge.getVEnd(), edge.getVEnd());
        if (halfEdge.equals(edge.getRightHalfEdge())) { // RightHalfEdge
          this.addEdge(edge1);
          face.getLoopList().get(0).getHalfEdgeList().set(k, edge1.getRightHalfEdge());
          edgesToReplace.add(edge);

        } else { // LeftHalfEdge
          this.addEdge(edge1);
          face.getLoopList().get(0).getHalfEdgeList().set(k, edge1.getLeftHalfEdge());
          edgesToReplace.add(edge);

        }
        verticesToReplace.add(edge.getVStart());
        for (int i = 0; i < face.getOldEdgesVizinhas().size(); i++) {
          Edge busca = face.getOldEdgesVizinhas().get(i);
          if (busca.equals(edge)) {
            face.getOldEdgesVizinhas().set(i, edge1);
          }
        }
        for (int i = 0; i < face.getNewEdgesVizinhas().size(); i++) {
          Edge busca = face.getNewEdgesVizinhas().get(i);
          if (busca.equals(edge)) {
            face.getNewEdgesVizinhas().set(i, edge1);
          }
        }

      } else if (edge.getVEnd().getId().equals(vEnd.getId())) {
        Edge edge1 = new Edge(edge.getVStart(), newEdge.getVEnd());
        if (halfEdge.equals(edge.getRightHalfEdge())) { // RightHalfEdge
          this.addEdge(edge1);
          face.getLoopList().get(0).getHalfEdgeList().set(k, edge1.getRightHalfEdge());
          edgesToReplace.add(edge);

        } else { // LeftHalfEdge
          this.addEdge(edge1);
          face.getLoopList().get(0).getHalfEdgeList().set(k, edge1.getLeftHalfEdge());
          edgesToReplace.add(edge);

        }
        verticesToReplace.add(edge.getVEnd());
        for (int i = 0; i < face.getOldEdgesVizinhas().size(); i++) {
          Edge busca = face.getOldEdgesVizinhas().get(i);
          if (busca.equals(edge)) {
            face.getOldEdgesVizinhas().set(i, edge1);
          }
        }
        for (int i = 0; i < face.getNewEdgesVizinhas().size(); i++) {
          Edge busca = face.getNewEdgesVizinhas().get(i);
          if (busca.equals(edge)) {
            face.getNewEdgesVizinhas().set(i, edge1);
          }
        }

      } else if (edge.getVEnd().getId().equals(vStart.getId())) {
        Edge edge1 = new Edge(edge.getVStart(), newEdge.getVStart());
        if (halfEdge.equals(edge.getRightHalfEdge())) { // RightHalfEdge
          this.addEdge(edge1);
          face.getLoopList().get(0).getHalfEdgeList().set(k, edge1.getRightHalfEdge());
          edgesToReplace.add(edge);

        } else { // LeftHalfEdge
          this.addEdge(edge1);
          face.getLoopList().get(0).getHalfEdgeList().set(k, edge1.getLeftHalfEdge());
          edgesToReplace.add(edge);

        }
        verticesToReplace.add(edge.getVEnd());
        for (int i = 0; i < face.getOldEdgesVizinhas().size(); i++) {
          Edge busca = face.getOldEdgesVizinhas().get(i);
          if (busca.equals(edge)) {
            face.getOldEdgesVizinhas().set(i, edge1);

          }
        }
        for (int i = 0; i < face.getNewEdgesVizinhas().size(); i++) {
          Edge busca = face.getNewEdgesVizinhas().get(i);
          if (busca.equals(edge)) {
            face.getNewEdgesVizinhas().set(i, edge1);
          }
        }
      }
    }
  }
  
  /**
   * Short edges summary to ease MATLAB plot mesh conference.
   * 
   * @author Humberto Monteiro
   * 
   * @return A string containing the summary.
   */
  public String getEdgesSummary() {
    // Formatter
    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(3);
    numberFormat.setMinimumFractionDigits(3);
    
    // Summarizing the edges
    String summary = "\nedges = [";
    Edge ed;
    Vertex vI;
    Vertex vF;
    for (int j = 0; j < this.getEdgesList().size(); j++) {
      ed = (this.getEdgesList().get(j));
      vI = ed.getVStart();
      vF = ed.getVEnd();
      summary += "\n" + numberFormat.format(vI.getCoords().getX()) 
          + ", " + numberFormat.format(vI.getCoords().getY()) 
          + ", " + numberFormat.format(vI.getCoords().getZ()) 
          + ", " + numberFormat.format(vF.getCoords().getX()) 
          + ", " + numberFormat.format(vF.getCoords().getY()) 
          + ", " + numberFormat.format(vF.getCoords().getZ()) + ";";
    }
    summary += "];";
    return summary;
  }
  
  /**
   * Returns the boundary edges within this HalfEdgeDataStructure.
   * 
   * @return boundaryEdges List containing the boundary edges.
   */
  public ArrayList<Edge> getBoundaryEdges() {
    // Picking the boundary edges
    ArrayList<Edge> boundaryEdges = new ArrayList<Edge>();
    for (int i = 0; i < this.getEdgesList().size(); i++) {
      Edge edge = this.getEdgesList().get(i);
      for (int j = 0; j < edge.getHalfEdgesList().size(); j++) {
        HalfEdge halfEdge = edge.getHalfEdgesList().get(j);
        Loop loop = halfEdge.getLoop();
        if (loop == null) {
          boundaryEdges.add(edge);
          break;
        }
      }
    }
    // Ordering the edges
    ArrayList<Edge> boundaryEdgesInOrder = putEdgesInOrder2(boundaryEdges);

    return boundaryEdgesInOrder;
  }

  /**
   * Returns the boundary edges within a list of edges.
   * 
   * @param edges A list with edges.
   * @return boundaryEdges List containing the boundary edges.
   */
  public ArrayList<Edge> getBoundaryEdges(ArrayList<Edge> edges) {
    // Picking the boundary edges
    ArrayList<Edge> boundaryEdges = new ArrayList<Edge>();
    for (int i = 0; i < edges.size(); i++) {
      Edge edge = edges.get(i);
      for (int j = 0; j < edge.getHalfEdgesList().size(); j++) {
        HalfEdge halfEdge = edge.getHalfEdgesList().get(j);
        Loop loop = halfEdge.getLoop();
        if (loop == null) {
          boundaryEdges.add(edge);
          break;
        }
      }
    }
    // Sorting the edges
    ArrayList<Edge> boundaryEdgesInOrder = putEdgesInOrder2(boundaryEdges);

    return boundaryEdgesInOrder;

    // ArrayList<Edge> boundaryEdges = new ArrayList<Edge>();
    // for (int i = 0; i < edges.size(); i++) {
    // Edge edge = edges.get(i);
    // for (int j = 0; j < edge.getHalfEdgesList().size(); j++) {
    // HalfEdge halfEdge = edge.getHalfEdgesList().get(j);
    // Loop loop = halfEdge.getLoop();
    // Face face = loop.getFace();
    // if (face == null) {
    // boundaryEdges.add(edge);
    // }
    // }
    // }
    // return boundaryEdges;
  }
  
  /**
   * Puts the selected edges in order (clockwise or counter-clockwise). This method is equal to
   * putEdgesInOrder, but returns the sorted list.
   * 
   * @author Humberto Monteiro
   * @param edgeList A list of edges.
   * @return The sorted list, if <code>closedPolygon</code> is <code>true</code>; Null object, if
   *         <code>closedPolygon</code> is <code>false</code>
   */
  public ArrayList<Edge> putEdgesInOrder2(ArrayList<Edge> edgeList) {
    // ----------------------------------------------------------------------
    // Puts 'edgeList' in order .

    ArrayList<Vertex> vertexList = new ArrayList<Vertex>();
    ArrayList<Edge> edgeSortedList = new ArrayList<Edge>();
    boolean closedPolygon = false;

    Vertex vLast = edgeList.get(0).getVStart();
    vertexList.add(vLast);

    int maxLoop = edgeList.size();

    for (int i = 0; i < maxLoop; i++) {
      for (int j = 0; j < edgeList.size(); j++) {
        Edge ed = edgeList.get(j);

        if ((ed.getVStart().equals(vLast)) || (ed.getVEnd().equals(vLast))) {
          if (ed.getVStart().equals(vLast)) {
            vLast = ed.getVEnd();
          } else {
            vLast = ed.getVStart();
          }
          if (!edgeSortedList.contains(ed)) {
            edgeSortedList.add(ed);
          }
          if (!vertexList.contains(vLast)) {
            vertexList.add(vLast);
          }
        }
      }
      if (edgeSortedList.size() == edgeList.size()) {
        maxLoop = i + 1;
      }
    }

    // ----------------------------------------------------------------------
    closedPolygon = false;

    if (edgeSortedList.size() == 2) {
      // Verifies if the edges form a closed polygon.
      Edge edFirst = edgeSortedList.get(0);
      Edge edLast = edgeSortedList.get(1);

      Vertex edFirstVi = edFirst.getVStart();
      Vertex edFirstVf = edFirst.getVEnd();
      Vertex edLastVi = edLast.getVStart();
      Vertex edLastVf = edLast.getVEnd();

      if (((edLastVi.equals(edFirstVf)) && (edLastVf.equals(edFirstVi)))
          || ((edLastVf.equals(edFirstVf)) && (edLastVi.equals(edFirstVi)))) {
        closedPolygon = true;
      } else {
        closedPolygon = false;
      }

      // Makes the list of vertex
      if (vertexList.size() < edgeList.size() + 1) {
        vertexList.add(vertexList.get(0));
      }
    }

    if (edgeSortedList.size() >= 3) {
      // Verifies if the edges form a closed polygon.
      Edge edFirst = edgeSortedList.get(0);
      Edge edLast = edgeSortedList.get(edgeSortedList.size() - 1);
      Edge edLast2 = edgeSortedList.get(edgeSortedList.size() - 2);

      Vertex edFirstVi = edFirst.getVStart();
      Vertex edFirstVf = edFirst.getVEnd();
      Vertex edLastVi = edLast.getVStart();
      Vertex edLastVf = edLast.getVEnd();
      Vertex edLast2Vi = edLast2.getVStart();
      Vertex edLast2Vf = edLast2.getVEnd();

      if ((edLastVi.equals(edFirstVi)) || (edLastVf.equals(edFirstVi)) || (edLastVi.equals(edFirstVf))
          || (edLastVf.equals(edFirstVf))) {
        if ((edLastVi.equals(edLast2Vi)) || (edLastVf.equals(edLast2Vi)) || (edLastVi.equals(edLast2Vf))
            || (edLastVf.equals(edLast2Vf))) {
          closedPolygon = true;
        } else {
          closedPolygon = false;
        }
      } else {
        closedPolygon = false;
      }

      // makes the list of vertex
      if (vertexList.size() < edgeList.size() + 1) {
        vertexList.add(vertexList.get(0));
      }
    }

    if (closedPolygon) {
      return edgeSortedList;
    } else {
      return null;
    }

  }
  
}