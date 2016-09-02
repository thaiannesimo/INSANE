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
 * The class responsible for generating the grid based mesh.
 * 
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel
 *         Silva Penna.
 * @since July, 2015.
 */
public class GridBasedMesh extends Mesh {

  private HalfEdgeDataStructure newDataStructure = null;
  private HalfEdgeDataStructure originalDataStructure = null;
  private LinkedList<Edge> outerEdges = null;
  private double elementSize;
  private boolean hex;

  /**
   * A constructor for this class.
   * 
   * @param originalDataStructure The originalDataStructure to be set.
   * @param elementSize The elementSize to be set.
   * @param hex The hex to be set.
   */
  public GridBasedMesh(HalfEdgeDataStructure originalDataStructure, double elementSize,
      boolean hex) {
    super();
    this.newDataStructure = new HalfEdgeDataStructure();
    this.originalDataStructure = originalDataStructure;
    this.outerEdges = new LinkedList<Edge>();
    this.elementSize = elementSize;
    this.hex = hex;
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

    SemiGrid nodes = new SemiGrid(elementSize, boundary, hex);
    nodes.fillNodes();
    nodes.fillHEDS();

    // tEnd = new Date().getTime();
    // executionTime = (tEnd - tStart) / 1000.0;
    // System.out.println("cavendish: " + executionTime);

    // tStart = new Date().getTime();

    LinkedList<Vertex> inverted = new LinkedList<Vertex>();

    int i = nodes.getNewDataStructure().getVerticesList().size() - 1;
    int half = (int) Math.round(i / 2.0);

    inverted.add(nodes.getNewDataStructure().getVerticesList().get(i));
    inverted.add(nodes.getNewDataStructure().getVerticesList().get(half));
    inverted.add(nodes.getNewDataStructure().getVerticesList().get(0));

    i += -1;

    do {
      if (i != half) {
        inverted.add(nodes.getNewDataStructure().getVerticesList().get(i));
      }
      i += -1;
    } while (i > 0);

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

  }

}
