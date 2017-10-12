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
import br.ufmg.dees.insane.model.mesh.consistence.Divisions;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;

/**
 * A class to represent the mesh the local coordinate system for triangles.
 * 
 * @author Gabriel Neves Alves Ferreira, Gabriel de Oliveira Ribeiro, Roque Luiz da Silva Pitangueira.
 * @since March, 2014.
 */
public class IsoParametricMeshConstructor {

  private HalfEdgeDataStructure dataStructure = null;
  private LinkedList<Edge> outerEdges = null;

  /**
   * The default constructor.
   * 
   * @param dataStructure The dataStructure to be set.
   */
  public IsoParametricMeshConstructor(HalfEdgeDataStructure dataStructure) {
    super();
    this.dataStructure = new HalfEdgeDataStructure();
    this.outerEdges = new LinkedList<Edge>();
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
   * @param dataStructure The dataStructure to be set.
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
   * @param outerEdges The outerEdges to be set.
   */
  public void setOuterEdges(LinkedList<Edge> outerEdges) {
    this.outerEdges = outerEdges;
  }

  /**
   * A method to generate the global mesh.
   * 
   * @param initial The initial HEDS.
   */
  public void meshFromExistingDivisions(HalfEdgeDataStructure initial) {

    double tStart = new Date().getTime();

    boolean ok = true;

    for (int i = 0; i < initial.getFacesList().size(); i++) {
      if ((initial.getFacesList().get(i).getLoopList().size() == 1)
          && ((initial.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().size() == 3)
              || (initial.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().size() == 4))) {
        //does nothing
      } else {
        ok = false;
      }
    }

    if (ok) {

      for (int i = 0; i < initial.getFacesList().size(); i++) {

        Face face = initial.getFacesList().get(i);

        if (face.getLoopList().getFirst().getHalfEdgeList().size() == 3) {

          Triangular constructor = new Triangular(this);

          int d = Divisions.getNumberOfDivisions(face.getLoopList().getFirst().getHalfEdgeList().get(0).getEdge());

          constructor.generateTriangularMesh(face, d);

          this.setDataStructure(constructor.getDataStructure());
          this.setOuterEdges(constructor.getOuterEdges());

        }

        if (face.getLoopList().getFirst().getHalfEdgeList().size() == 4) {

          ArrayList<Edge> edgeList = new ArrayList<Edge>();

          for (int j = 0; j < 4; j++) {
            edgeList.add(face.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge());
          }

          LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
          heList = this.dataStructure.getHalfEdgesToFace(edgeList);

          Loop loop = new Loop();
          loop.setHalfEdgeList(heList);

          Face faceAux = new Face("", loop);

          int h = Divisions.getNumberOfDivisions(faceAux.getLoopList().getFirst().getHalfEdgeList().get(0).getEdge());
          int v = Divisions.getNumberOfDivisions(faceAux.getLoopList().getFirst().getHalfEdgeList().get(1).getEdge());

          Quadrilateral constructor = new Quadrilateral(this);
          constructor.generateQuadrilateralMesh(faceAux, h, v);

          this.setDataStructure(constructor.getDataStructure());
          this.setOuterEdges(constructor.getOuterEdges());

        }

      }

    }

    double tEnd = new Date().getTime();
    double executionTime = (tEnd - tStart) / 1000.0;
    System.out.println("mesh Consturctor: " + executionTime);

  }
}