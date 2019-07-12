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

package br.ufmg.dees.insane.geometry.halfedgedatastructure.construction;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class that extracts the boundary edges from 
 * a provided half-edge data structure.
 * 
 * @author Lapo Gori
 * @since march 2017
 *
 */
public class ExtractBoundaryEdges {

  /**
   * An half-edge data structure.
   */
  private HalfEdgeDataStructure heds;
  
  /**
   * Constructor that creates an empty class.
   */
  public ExtractBoundaryEdges() {
    
  }
  
  /**
   * Constructor that creates a class using the informed 
   * half-edge data structure.
   * @param heds an half-edge data structure
   */
  public ExtractBoundaryEdges(HalfEdgeDataStructure heds) {
    this.heds = heds;
  }

  /**
   * Returns the half-edge data structure.
   * @return the heds an half-edge data structure
   */
  public HalfEdgeDataStructure getHeds() {
    return heds;
  }

  /**
   * Set the half-edge data structure.
   * @param heds the half-edge data structure to set
   */
  public void setHeds(HalfEdgeDataStructure heds) {
    this.heds = heds;
  }
  
  /**
   * Returns the list of boundary edges of the informed 
   * half-edge data structure.
   * @return an half-edge data structure
   */
  public ArrayList<Edge> getBoundaryEdges() {
    
    //Initialization of the list of boundary edges
    ArrayList<Edge> boundaryEdges = new ArrayList<Edge>();
    
    //Iterator for the edges of the half-edge data structure
    ListIterator<Edge> edges = this.heds.getEdgesList().listIterator();
    Edge edge;
    
    //The half-edges of an edge
    HalfEdge rhed;
    HalfEdge lhed;
    
    while (edges.hasNext()) {
      edge = edges.next();
      rhed = edge.getRightHalfEdge();
      lhed = edge.getLeftHalfEdge();
      
      if ((rhed.getLoop().getFace() != null & lhed.getLoop().getFace() == null) 
          || (rhed.getLoop().getFace() == null & lhed.getLoop().getFace() != null)) {
        boundaryEdges.add(edge);
      }
    }
    
    return boundaryEdges;
  }

}
