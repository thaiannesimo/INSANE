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

package br.ufmg.dees.insane.geometry.computationalgeometry.triangulation;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.meshboundary.Boundary;
import br.ufmg.dees.insane.geometry.meshboundary.VariableDistanceBoundary;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.LinkedList;
import java.util.List;
import java.util.Vector;

public class ConstrainedDelaunay extends Delaunay {

  public ConstrainedDelaunay() {
    super(0);
  }

  /**
   * Constructor.
   * @param vertices vertices
   */
  public ConstrainedDelaunay(LinkedList<Vertex> vertices) {
    super(vertices);
    super.setDelaunay(this);
    tris = new Vector<TriangleD>();
    nodes = new Vector<NodeD>();
    edges = new Vector<EdgeD>();
  }
  
  /**
   * Construct a Delaunay triangulation from the provided vertices list. 
   * The provided half-edge data structure will be filled with the method 
   * fillHalfEdge3. Instead of filling a new empty half-edge data structure, 
   * the provided data structure is filled after the triangulation. This 
   * has to be used triangulation performed by faces of the original data 
   * structure.
   * 
   * @param vertices a vertices list
   * @param heds the original half-edge data structure
   */
  public ConstrainedDelaunay(LinkedList<Vertex> vertices, HalfEdgeDataStructure heds) {
    super(vertices, heds);
    super.setDelaunay(this);
    tris = new Vector<TriangleD>();
    nodes = new Vector<NodeD>();
    edges = new Vector<EdgeD>();
  }

  /**
   * This method applies boundary restrictions to the triangulation.
   * @param boundary The boundary
   */
  public void applyBoundaryRestrictions(Boundary boundary) {
    for (int j = 0; j < this.getTris().size(); j++) {
      if (!boundary.checkBoundary(this.getTriBaricenter(j))) {
        this.getTris().remove(j);
        j--;
      }
    }
  }
  
  /**
   * This method applies boundary restrictions to the triangulation.
   * @param boundary The boundary
   */
  public void applyBoundaryRestrictions(LinkedList<Vertex> boundaryNodes) {
    for (int j = 0; j < this.getTris().size(); j++) {
      if (!checkBoundary(boundaryNodes,this.getTriBaricenter(j))) {
        this.getTris().remove(j);
        j--;
      }
    }
  }
  
  /**
   * A method to check if a point is inside the boundary and outside the holes.
   * 
   * @param p The point to be checked.
   * @return true if the point is acceptable, false otherwise.
   */
  public boolean checkBoundary(LinkedList<Vertex> boundaryNodes, IPoint3d p) {
    boolean ok = ComputationalGeometry.isPointInPolygon(boundaryNodes, new Vertex("aux",p));

//    if (ok) {
//
//      for (int i = 0; i < holes.size(); i++) {
//
//        ok = holes.get(i).checkHole(p);
//
//        if (!ok) {
//          break;
//        }
//
//      }
//
//    }

    return ok;
  }
  

  /**
   * This method applies boundary restrictions to the triangulation.
   * 
   * @param boundary The boundary
   */
  public void applyBoundaryRestrictions(VariableDistanceBoundary boundary) {
    for (int j = 0; j < this.getTris().size(); j++) {
      if (!boundary.checkBoundary(this.getTriBaricenter(j))) {
        this.getTris().remove(j);
        j--;
      }
    }

  }

}
