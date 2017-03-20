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

package br.ufmg.dees.insane.model.meshfreemodel.integrationdomain;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ListIterator;

/**
 * A class representing the strategy for integration domains 
 * generation in a two-dimensional PIM model.
 * 
 * @author Lapo Gori
 * @since march 2017
 *
 */
public class Pim_2D_Strategy extends IntegrationDomainStrategy {

  @Override
  public void generateIntegrationDomains() {
    
    //Loop over the vertices of the data structure
    ListIterator<Vertex> vertices = this.getDomainDataStructure().getVerticesList().listIterator();
    Vertex vertex;
    
    while (vertices.hasNext()) {
      vertex = vertices.next();
      
      //Loop over the faces connected by this vertex
      ListIterator<Face> faces = this.getDomainDataStructure().getFaces(vertex).listIterator();
      Face face;
      //The other two vertices of the triangle
      IPoint3d[] triangleVertices = new IPoint3d[2];
      //The centroid of the triangle and the mid points of the edges
      IPoint3d centroid;
      IPoint3d midP1;
      IPoint3d midP2;
      
      //Loop over the faces connected to this vertex
      while (faces.hasNext()) {
        face = faces.next();
        
        //Searching for the coordinates of the triangle vertices
        Loop loop = face.getLoopList().getFirst();
        ListIterator<HalfEdge> hes = loop.getHalfEdgeList().listIterator();
        HalfEdge he;
        int counter = 0;
        
        while (hes.hasNext()) {
          he = hes.next();
          IPoint3d heVertex = he.getVertex().getCoords();
          if (!heVertex.isTheSame(vertex.getCoords())) {
            triangleVertices[counter] = heVertex;
            counter++;
          }
        }
        
        //The centroid of the triangle
        centroid = new IPoint3d(
            (vertex.getCoords().getX() + triangleVertices[0].getX() + triangleVertices[1].getX()) / 3.0, 
            (vertex.getCoords().getY() + triangleVertices[0].getY() + triangleVertices[1].getY()) / 3.0);
        
        //The mid points of the edges
        midP1 = new IPoint3d((vertex.getCoords().getX() + triangleVertices[0].getX()) / 2.0, 
            (vertex.getCoords().getY() + triangleVertices[0].getY()) / 2.0);
        midP2 = new IPoint3d((vertex.getCoords().getX() + triangleVertices[1].getX()) / 2.0, 
            (vertex.getCoords().getY() + triangleVertices[1].getY()) / 2.0);
        
        
      }
    }

  }

}
