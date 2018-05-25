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

package br.ufmg.dees.insane.model.mesh.transfinitemapping.mesh;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.mesh.transfinitemapping.projectors.BilinearProjector;
import br.ufmg.dees.insane.util.geometry.Curve;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Bilinear class.
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel Silva Penna.
 * @since September, 2014.
 */
public class Bilinear {

  private HalfEdgeDataStructure dataStructure = null;
  private LinkedList<Edge> outerEdges = null;

  /**
   * The constructor.
   * @param transfiniteMeshConstructor transfiniteMeshConstructor
   */
  public Bilinear(TransfiniteMapping transfiniteMeshConstructor) {
    super();
    this.dataStructure = transfiniteMeshConstructor.getNewDataStructure();
    this.outerEdges = transfiniteMeshConstructor.getOuterEdges();
  }

  /**
   * Returns dataStructure.
   * @return dataStructure
   */
  public HalfEdgeDataStructure getDataStructure() {
    return dataStructure;
  }

  /**
   * Sets dataStructure.
   * @param dataStructure dataStructure
   */
  public void setDataStructure(HalfEdgeDataStructure dataStructure) {
    this.dataStructure = dataStructure;
  }

  /**
   * Returns outerEdges.
   * @return outerEdges
   */
  public LinkedList<Edge> getOuterEdges() {
    return outerEdges;
  }

  /**
   * Sets outerEdges.
   * @param outerEdges outerEdges
   */
  public void setOuterEdges(LinkedList<Edge> outerEdges) {
    this.outerEdges = outerEdges;
  }

  /**
   * The method that generate the mesh in a quadrilateral face.
   * 
   * @param c1 The curve 1.
   * @param d1 The values that define the division ratio.
   * @param c2 The curve 2.
   * @param d2 The values that define the division ratio.
   * @param c3 The curve 3.
   * @param d3 The values that define the division ratio.
   * @param c4 The curve 4.
   * @param d4 The values that define the division ratio.
   * @param h The number of horizontal divisions.
   * @param t The number of horizontal divisions.
   */
  public void generateMesh(Curve c1, double[] d1, Curve c2, double[] d2, Curve c3, double[] d3, Curve c4, double[] d4,
      int h, int t) {

    if (h == 0) {
      h = 1;
    }
    if (t == 0) {
      t = 1;
    }

    int n = (h + 1) * (t + 1);
    int[] indexList = new int[n];

    int cont = 0;

    BilinearProjector bp = new BilinearProjector(c1, d1, c2, d2, c3, d3, c4, d4, h, t);
    for (int j = 0; j < t + 1; j++) {
      for (int i = 0; i < h + 1; i++) {
        int lastVertexId = this.getDataStructure().getVerticesList().size();
        Vertex vAux = new Vertex((lastVertexId + 1) + "", bp.project(i, j));
        boolean alreadyExists = false;

        for (int k = 0; k < this.getOuterEdges().size(); k++) {
          if (this.getOuterEdges().get(k).getVStart().isTheSame(vAux)) {
            LinkedList<Vertex> vList = this.getDataStructure().getVerticesList();
            indexList[cont] = vList.indexOf(this.getOuterEdges().get(k).getVStart());
            alreadyExists = true;
          } else if (this.getOuterEdges().get(k).getVEnd().isTheSame(vAux)) {
            LinkedList<Vertex> vList = this.getDataStructure().getVerticesList();
            indexList[cont] = vList.indexOf(this.getOuterEdges().get(k).getVEnd());
            alreadyExists = true;
          }
        }
        if (!alreadyExists) {
          this.getDataStructure().getVerticesList().add(vAux);
          indexList[cont] = this.getDataStructure().getVerticesList().size() - 1;
        }
        cont++;
      }
    }

    int lastFaceId = this.getDataStructure().getFacesList().size();

    int contEdge = 1;
    for (int i = 1; i < t + 1; i++) {
      for (int j = 1; j < h + 1; j++) {
        int nElement = (i - 1) * h + j;

        Vertex knot1 = new Vertex();
        knot1 = this.getDataStructure().getVerticesList().get(indexList[nElement + i - 2]);
        
        Vertex knot2 = new Vertex();
        knot2 = this.getDataStructure().getVerticesList().get(indexList[nElement + i - 1]);
        
        Vertex knot3 = new Vertex();
        knot3 = this.getDataStructure().getVerticesList().get(indexList[nElement + i + h]);
        
        Vertex knot4 = new Vertex();
        knot4 = this.getDataStructure().getVerticesList().get(indexList[nElement + i + h - 1]);

        Edge newEdge1 = new Edge(knot1, knot2);
        Edge newEdge2 = new Edge(knot2, knot3);
        Edge newEdge3 = new Edge(knot3, knot4);
        Edge newEdge4 = new Edge(knot4, knot1);

        boolean alreadyExists1 = false;
        boolean alreadyExists2 = false;
        boolean alreadyExists3 = false;
        boolean alreadyExists4 = false;

        for (int e = 0; e < this.getOuterEdges().size(); e++) {

          if (newEdge1.isSimilarTo(this.getOuterEdges().get(e))) {
            outerEdges.get(e).setValue("isInnerEdge", true);
            newEdge1 = this.getOuterEdges().get(e);
            alreadyExists1 = true;
          }
          if (newEdge2.isSimilarTo(this.getOuterEdges().get(e))) {
            outerEdges.get(e).setValue("isInnerEdge", true);
            newEdge2 = this.getOuterEdges().get(e);
            alreadyExists2 = true;
          }
          if (newEdge3.isSimilarTo(this.getOuterEdges().get(e))) {
            outerEdges.get(e).setValue("isInnerEdge", true);
            newEdge3 = this.getOuterEdges().get(e);
            alreadyExists3 = true;
          }
          if (newEdge4.isSimilarTo(this.getOuterEdges().get(e))) {
            outerEdges.get(e).setValue("isInnerEdge", true);
            newEdge4 = this.getOuterEdges().get(e);
            alreadyExists4 = true;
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

        if (!alreadyExists4) {
          this.getDataStructure().getEdgesList().add(contEdge - 1, newEdge4);
          contEdge += 1;
          this.getOuterEdges().add(newEdge4);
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

        if (alreadyExists4) {
          this.getOuterEdges().remove(newEdge4);
        }

        ArrayList<Edge> aux = new ArrayList<Edge>();

        aux.add(newEdge1);
        aux.add(newEdge2);
        aux.add(newEdge3);
        aux.add(newEdge4);

        LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
        heList = dataStructure.getHalfEdgesToFace(aux);

        Loop loopAux = new Loop("%inElement");
        loopAux.setHalfEdgeList(heList);

        heList.get(0).setLoop(loopAux);
        heList.get(1).setLoop(loopAux);
        heList.get(2).setLoop(loopAux);
        heList.get(3).setLoop(loopAux);

        Face faceAux = new Face((lastFaceId + nElement) + "", loopAux);
        loopAux.setFace(faceAux);

        this.getDataStructure().addFace(faceAux);
      }
    }
  }
}