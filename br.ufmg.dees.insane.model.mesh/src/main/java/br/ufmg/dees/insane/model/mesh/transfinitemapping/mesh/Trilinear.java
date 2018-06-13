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
import br.ufmg.dees.insane.model.mesh.transfinitemapping.projectors.TrilinearProjector;
import br.ufmg.dees.insane.util.geometry.Curve;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Trilinear class.
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel Silva Penna.
 * @since September, 2014.
 */
public class Trilinear {

  private HalfEdgeDataStructure dataStructure = null;
  private LinkedList<Edge> outerEdges = null;

  /**
   * The constructor.
   * 
   * @param transfiniteMeshConstructor transfiniteMeshConstructor
   */
  public Trilinear(TransfiniteMapping transfiniteMeshConstructor) {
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
   * The method that generate the mesh in a triangular face.
   * 
   * @param c1 The curve 1.
   * @param d1 The values that define the division ratio.
   * @param c2 The curve 2.
   * @param d2 The values that define the division ratio.
   * @param c3 The curve 3.
   * @param d3 The values that define the division ratio.
   * @param d The number of divisions.
   */
  public void generateMesh(Curve c1, double[] d1, Curve c2, double[] d2, Curve c3, double[] d3, int d) {

    if (d == 0) {
      d = 1;
    }

    int n = (int) ((d + 2) * (d + 1)) / 2;
    int[] indexList = new int[n];

    int cont = 0;

    TrilinearProjector tp = new TrilinearProjector(c1, d1, c2, d2, c3, d3, d);
    for (int j = 0; j < d + 1; j++) {
      for (int i = 0; i < d + 1 - j; i++) {
        int lastVertexId = this.getDataStructure().getVerticesList().size();
        Vertex vAux = new Vertex((lastVertexId + 1) + "", tp.project(i, j));
        boolean alreadyExists = false;

        for (int h = 0; h < this.getOuterEdges().size(); h++) {
          if (this.getOuterEdges().get(h).getVStart().isTheSame(vAux)) {
            LinkedList<Vertex> vList = this.getDataStructure().getVerticesList();
            indexList[cont] = vList.indexOf(this.getOuterEdges().get(h).getVStart());
            alreadyExists = true;
          } else if (this.getOuterEdges().get(h).getVEnd().isTheSame(vAux)) {
            LinkedList<Vertex> vList = this.getDataStructure().getVerticesList();
            indexList[cont] = vList.indexOf(this.getOuterEdges().get(h).getVEnd());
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

    int contVertex = 0;
    int contFace = 1;
    int contEdge = 1;

    for (int i = 1; i < d + 2; i++) {

      for (int j = 1; j < d + 2 - i; j++) {

        Vertex knot1 = new Vertex();
        Vertex knot2 = new Vertex();
        Vertex knot3 = new Vertex();

        knot1 = this.getDataStructure().getVerticesList().get(indexList[contVertex]);
        knot2 = this.getDataStructure().getVerticesList().get(indexList[contVertex + 1]);
        knot3 = this.getDataStructure().getVerticesList().get(indexList[contVertex + d + 2 - i]);

        Edge newEdge1 = new Edge(knot1, knot2);
        Edge newEdge2 = new Edge(knot2, knot3);
        Edge newEdge3 = new Edge(knot3, knot1);

        boolean alreadyExists1 = false;
        boolean alreadyExists2 = false;
        boolean alreadyExists3 = false;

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

        int nElement = contFace;
        Loop loopAux = new Loop(nElement + "");
        loopAux.setHalfEdgeList(heList);

        heList.get(0).setLoop(loopAux);
        heList.get(1).setLoop(loopAux);
        heList.get(2).setLoop(loopAux);

        Face faceAux = new Face((lastFaceId + nElement) + "", loopAux);
        loopAux.setFace(faceAux);

        this.getDataStructure().addFace(faceAux);
        contFace += 1;

        if (j != d + 1 - i) {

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

          int nElement2 = contFace;
          Loop loopAux2 = new Loop(nElement2 + "");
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

  }
}
