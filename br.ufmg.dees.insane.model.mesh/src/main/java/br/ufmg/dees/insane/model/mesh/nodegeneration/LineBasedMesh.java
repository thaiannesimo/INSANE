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
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * The mesh refinement class.
 * 
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel Silva Penna.
 * @since July, 2015.
 */
public class LineBasedMesh extends Mesh {
  private double range;
  private double rate;
  private double size;
  private double smoothLevel;
  private HalfEdgeDataStructure newMesh;
  private HalfEdgeDataStructure originalDataStructure;
  private HalfEdgeDataStructure newDataStructure;
  private ArrayList<Edge> outerEdges;
  private ArrayList<IPoint3d> list;

  /**
   * The default constructor.
   * 
   * @param originalDataStructure The originalDataStructure to be set.
   * @param list The list to be set.
   * @param range The range of the refinement.
   * @param size The size of the mesh.
   * @param rate The rate of the refinement.
   * @param smoothLevel The smoothLevel to be set.
   */
  public LineBasedMesh(HalfEdgeDataStructure originalDataStructure, ArrayList<IPoint3d> list, double range, double size,
      double rate, double smoothLevel) {
    super();
    this.originalDataStructure = originalDataStructure;
    this.list = list;
    this.range = range;
    this.size = size;
    this.rate = rate;
    this.smoothLevel = smoothLevel;
  }

  /**
   * Returns the range.
   * @return the range
   */
  public double getRange() {
    return range;
  }

  /**
   * Returns the rate.
   * @return the rate
   */
  public double getRate() {
    return rate;
  }

  /**
   * Returns the new mesh.
   * @return the new mesh
   */
  public HalfEdgeDataStructure getNewMesh() {
    return newMesh;
  }

  /**
   * Returns originalDataStructure.
   * @return originalDataStructure
   */
  public HalfEdgeDataStructure getOriginalDataStructure() {
    return originalDataStructure;
  }

  /**
   * Returns newDataStructure.
   * @return newDataStructure
   */
  public HalfEdgeDataStructure getNewDataStructure() {
    return newDataStructure;
  }

  /**
   * Returns outerEdges.
   * @return outerEdges
   */
  public ArrayList<Edge> getOuterEdges() {
    return outerEdges;
  }

  /**
   * Sets outerEdges.
   * @param outerEdges outerEdges
   */
  public void setOuterEdges(ArrayList<Edge> outerEdges) {
    this.outerEdges = outerEdges;
  }

  /**
   * A method to generate the mesh.
   */
  public void generateMesh() {

    VariableDistanceBoundary boundary = new VariableDistanceBoundary(originalDataStructure, list, range, size, rate,
        smoothLevel);
    boundary.divideBoundary();

    VariableDistanceCavendish cavendish = new VariableDistanceCavendish(boundary);
    cavendish.fillNodes();
    cavendish.fillHeds();

    LinkedList<Vertex> inverted = new LinkedList<Vertex>();
    int i = cavendish.getNewDataStructure().getVerticesList().size() - 1;
    do {
      inverted.add(cavendish.getNewDataStructure().getVerticesList().get(i));
      i += -1;
    } while (i >= 0);

    double tol = boundary.getMinDist() * 0.000000001;
    ConstrainedDelaunay delaunay = new ConstrainedDelaunay(inverted);
    delaunay.setTolerance(tol);
    delaunay.compute();

    delaunay.applyBoundaryRestrictions(boundary);
    newDataStructure = delaunay.fillHalfEdge();

  }

}