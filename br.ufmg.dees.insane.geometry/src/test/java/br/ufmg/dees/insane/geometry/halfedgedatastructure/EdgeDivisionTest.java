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

package br.ufmg.dees.insane.geometry.halfedgedatastructure;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.LinkedList;

import org.junit.Before;
import org.junit.Test;

/**
 * A JUnit test case for the method divideEdge of the class 
 * HalfEdgeDataStructure.
 * @author Lapo Gori
 * @since july 2017
 */
public class EdgeDivisionTest {

  /**
   * The half-edge data structure for the test.
   */
  private HalfEdgeDataStructure heds;
  
  /**
   * Set up the data.
   * @throws java.lang.Exception exception
   */
  @Before
  public void setUp() throws Exception {
    
    /*
     * Setting up the half-edge data structure for the test, represented 
     * by a single face, defined by four edges.
     */
    
    //Initialization of the half-edge data structure
    this.heds = new HalfEdgeDataStructure();
    
    //Setting the vertices
    Vertex v1 = new Vertex("1", new IPoint3d(0.0, 0.0, 0.0));
    Vertex v2 = new Vertex("2", new IPoint3d(1.0, 0.0, 0.0));
    Vertex v3 = new Vertex("3", new IPoint3d(1.0, 1.0, 0.0));
    Vertex v4 = new Vertex("4", new IPoint3d(0.0, 1.0, 0.0));
    
    this.heds.addVertex(v1);
    this.heds.addVertex(v2);
    this.heds.addVertex(v3);
    this.heds.addVertex(v4);
    
    //Setting the edges
    Edge e1 = new Edge("1", v1, v2);
    Edge e2 = new Edge("2", v2, v3);
    Edge e3 = new Edge("3", v3, v4);
    Edge e4 = new Edge("4", v4, v1);
    
    this.heds.addEdge(e1);
    this.heds.addEdge(e2);
    this.heds.addEdge(e3);
    this.heds.addEdge(e4);
    
    //Setting the face
    LinkedList<HalfEdge> heList = new LinkedList<>();
    heList.add(e1.getRightHalfEdge());
    heList.add(e2.getRightHalfEdge());
    heList.add(e3.getRightHalfEdge());
    heList.add(e4.getRightHalfEdge());
    Loop loop = new Loop();
    loop.setHalfEdgeList(heList);
    Face face = new Face("1", loop);
    
    this.heds.addFace(face);
    
    //Setting the loop into each half-edge
    e1.getRightHalfEdge().setLoop(loop);
    e2.getRightHalfEdge().setLoop(loop);
    e3.getRightHalfEdge().setLoop(loop);
    e4.getRightHalfEdge().setLoop(loop);
  }

  /**
   * Test method for {@link br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure#divideEdge(br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge, int)}.
   */
  @Test
  public void testDivideEdge() {
    
    /*
     * The edge e1 is divided into two edges.
     */
    Edge e1 = this.heds.getEdge("1");
    
    try {
      String[] labels = this.heds.divideEdge(e1, 2);
      
      //Checking if only one vertex is created
      boolean isNumbVert;
      if (labels.length == 1) {
        isNumbVert = true;
      } else {
        isNumbVert = false;
      }
      assertTrue(isNumbVert);
      
      //Checking if the label of the new vertex is correct
      boolean isVLabel = labels[0].equals("5");
      assertTrue(isVLabel);
      
      //Checking the coordinates of the new vertex
      IPoint3d point = this.heds.getVertex(labels[0]).getCoords();
      assertEquals(point.getX(), 0.5, 0.0);
      assertEquals(point.getY(), 0.0, 0.0);
      assertEquals(point.getZ(), 0.0, 0.0);  
      
      //Checking the new edges
      Edge newE1 = this.heds.getEdge("1");
      assertEquals(newE1.getVStart().getCoords().getX(), 0.0, 0.0);
      assertEquals(newE1.getVStart().getCoords().getY(), 0.0, 0.0);
      assertEquals(newE1.getVStart().getCoords().getZ(), 0.0, 0.0);
      assertEquals(newE1.getVEnd().getCoords().getX(), 0.5, 0.0);
      assertEquals(newE1.getVEnd().getCoords().getY(), 0.0, 0.0);
      assertEquals(newE1.getVEnd().getCoords().getZ(), 0.0, 0.0);
      
      Edge newE5 = this.heds.getEdge("5");
      assertEquals(newE5.getVStart().getCoords().getX(), 0.5, 0.0);
      assertEquals(newE5.getVStart().getCoords().getY(), 0.0, 0.0);
      assertEquals(newE5.getVStart().getCoords().getZ(), 0.0, 0.0);
      assertEquals(newE5.getVEnd().getCoords().getX(), 1.0, 0.0);
      assertEquals(newE5.getVEnd().getCoords().getY(), 0.0, 0.0);
      assertEquals(newE5.getVEnd().getCoords().getZ(), 0.0, 0.0);
      
      
    } catch (Exception e) {
      System.out.println("Edge division failed");
      e.printStackTrace();
    }

  }

}
