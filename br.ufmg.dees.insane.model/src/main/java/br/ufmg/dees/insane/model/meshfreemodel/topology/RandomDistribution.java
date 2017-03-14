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

package br.ufmg.dees.insane.model.meshfreemodel.topology;

import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.ConstrainedDelaunay;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.meshboundary.Boundary;
import br.ufmg.dees.insane.model.mesh.nodegeneration.Cavendish;

/**
 * A class representing a random nodal distribution for meshfree models.
 * @author Lapo Gori
 * @since march 2017
 *
 */
public class RandomDistribution extends NodalDistribution {

  /**
   * The size adopted for the triangulation.
   */
  private double subdivisionSize;

  public RandomDistribution() {
    // TODO Auto-generated constructor stub
  }

  public RandomDistribution(HalfEdgeDataStructure dataStructure) {
    super(dataStructure);
    // TODO Auto-generated constructor stub
  }

  /**
   * Return the size adopted for the triangulation.
   * @return the size adopted for the triangulation
   */
  public double getSubdivisionSize() {
    return subdivisionSize;
  }

  /**
   * Set the size adopted for the triangulation.
   * @param subdivisionSize the size for the triangulation to set
   */
  public void setSubdivisionSize(double subdivisionSize) {
    this.subdivisionSize = subdivisionSize;
  }

  @Override
  public void generateNodes() {

    /*
     * Initialization of an instance of the class Boundary with 
     * the original data structure of the model.
     */
    Boundary boundary = new Boundary(this.getOriginalHalfEdgeDataStructure());
    
    //Division of the boundary
    boundary.divideBoundary(this.subdivisionSize);
    
    //Random nodal distribution
    Cavendish cavendish = new Cavendish(this.subdivisionSize, boundary);
    cavendish.fillNodes();
    cavendish.fillHEDS();
    
    //Vertices list
    LinkedList<Vertex> inverted = new LinkedList<Vertex>();
    int ind = cavendish.getNewDataStructure().getVerticesList().size() - 1;
    do {
      inverted.add(cavendish.getNewDataStructure().getVerticesList().get(ind));
      ind += -1;
    } 
    while (ind >= 0);

    //Constrained Delaunay triangulation
    double tol = this.subdivisionSize * 0.000000001;
    ConstrainedDelaunay delaunay = new ConstrainedDelaunay(inverted);
    delaunay.setTolerance(tol);
    delaunay.compute();
    
    delaunay.applyBoundaryRestrictions(boundary);
    //newDataStructure = delaunay.fillHalfEdge();
    
  }

}
