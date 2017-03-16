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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.meshboundary.Boundary;
import br.ufmg.dees.insane.model.mesh.Mesh;

import java.util.LinkedList;
import java.util.ListIterator;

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

    Boundary boundary = new Boundary(originalDataStructure);
    boundary.divideBoundary(elementSize);


    Cavendish cavendish = new Cavendish(elementSize, boundary);
    cavendish.fillNodes();
    cavendish.fillHEDS();

    LinkedList<Vertex> inverted = new LinkedList<Vertex>();

    int i = cavendish.getNewDataStructure().getVerticesList().size() - 1;
    do {
      inverted.add(cavendish.getNewDataStructure().getVerticesList().get(i));
      i += -1;
    } while (i >= 0);


    double tol = elementSize * 0.000000001;
    ConstrainedDelaunay delaunay = new ConstrainedDelaunay(inverted);
    delaunay.setTolerance(tol);
    delaunay.compute();


    delaunay.applyBoundaryRestrictions(boundary);
    newDataStructure = delaunay.fillHalfEdge();

  }
  
  /**
   * Test triangolazione per facce
   */
  public void generateMesh2() {
    
    Boundary boundary = new Boundary(originalDataStructure);
    boundary.divideBoundary(elementSize);


    Cavendish cavendish = new Cavendish(elementSize, boundary);
    cavendish.fillNodes();
    cavendish.fillHEDS();//Non ci sono facce in questa struttura di dati
    
    this.newDataStructure = cavendish.getNewDataStructure();
    
    ListIterator<Face> faces = this.newDataStructure.getFacesList().listIterator();
    Face face;
    while(faces.hasNext()) {
      face = faces.next();
      LinkedList<Vertex> vertices = face.getInternalVertices();
      
      double tol = elementSize * 0.000000001;
      ConstrainedDelaunay delaunay = new ConstrainedDelaunay(vertices);
      delaunay.setTolerance(tol);
      delaunay.compute();


      delaunay.applyBoundaryRestrictions(boundary);
      newDataStructure = delaunay.fillHalfEdge3();
    }
    
  }

}
