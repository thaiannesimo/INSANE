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
import br.ufmg.dees.insane.geometry.meshboundary.VariableDistanceBoundary;
import br.ufmg.dees.insane.model.mesh.Mesh;

import java.util.LinkedList;

/**
 * The class responsible for generating the concentrated asymmetric mesh.
 * 
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel
 *         Silva Penna.
 * @since July, 2015.
 */
public class ConcentratedAsymmetricMesh extends Mesh {

  private HalfEdgeDataStructure newDataStructure = null;
  private HalfEdgeDataStructure originalDataStructure = null;
  private LinkedList<Edge> outerEdges = null;
  private double smoothLevel;
  private boolean exp;

  /**
   * A constructor for this class.
   * 
   * @param originalDataStructure The originalDataStructure to be set.
   * @param exp Informs which of the nodal distance distribution function to be
   *          used.
   * @param smoothLevel The smoothness factor present in the nodal distance
   *          distribution function.
   */
  public ConcentratedAsymmetricMesh(HalfEdgeDataStructure originalDataStructure, boolean exp,
      double smoothLevel) {
    super();
    this.newDataStructure = new HalfEdgeDataStructure();
    this.originalDataStructure = originalDataStructure;
    this.outerEdges = new LinkedList<Edge>();
    this.exp = exp;
    this.smoothLevel = smoothLevel;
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

    VariableDistanceBoundary boundary = new VariableDistanceBoundary(originalDataStructure, exp,
        smoothLevel);
    boundary.divideBoundary();

    // double tEnd = new Date().getTime();
    // double executionTime = (tEnd - tStart) / 1000.0;
    // System.out.println("boundary: " + executionTime);

    // tStart = new Date().getTime();

    VariableDistanceCavendish cavendish = new VariableDistanceCavendish(boundary);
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

    double tol = boundary.getMinDist() * 0.000000001;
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

  }

}
