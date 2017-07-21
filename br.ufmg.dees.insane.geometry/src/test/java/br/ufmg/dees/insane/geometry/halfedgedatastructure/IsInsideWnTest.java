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

package java.br.ufmg.dees.insane.geometry.halfedgedatastructure;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import static org.junit.Assert.*;
import java.util.LinkedList;
import org.junit.Test;


/**
 * A class for testing the following methods for the class Vertex:
 * 
 * <p>isInsideWn 
 * 
 * <p>isLeft.
 * @author Lapo Gori
 * @since march 2017
 *
 */
public class IsInsideWnTest {


  @Test
  public void testIsInsideWn() {
    
    //Setting the vertices
    Vertex v1 = new Vertex("v1", new IPoint3d(0, 0));
    Vertex v2 = new Vertex("v2", new IPoint3d(3, 0));
    Vertex v3 = new Vertex("v3", new IPoint3d(3, 3));
    Vertex v4 = new Vertex("v4", new IPoint3d(0, 3));
    Vertex v5 = new Vertex("v5", new IPoint3d(1, 1));
    Vertex v6 = new Vertex("v6", new IPoint3d(2, 1));
    Vertex v7 = new Vertex("v7", new IPoint3d(2, 2));
    Vertex v8 = new Vertex("v8", new IPoint3d(1, 2));
    
    //Setting the edges of the face
    Edge e1 = new Edge("e1", v1, v2);
    Edge e2 = new Edge("e2", v2, v3);
    Edge e3 = new Edge("e3", v3, v4);
    Edge e4 = new Edge("e4", v4, v1);
    
    //Setting the edges of the hole
    Edge e5 = new Edge("e5", v5, v8);
    Edge e6 = new Edge("e6", v8, v7);
    Edge e7 = new Edge("e7", v7, v6);
    Edge e8 = new Edge("e8", v6, v5);
    
    //Setting the half-edges of the face
    LinkedList<HalfEdge> faceHalfEdges = new LinkedList<HalfEdge>();
    faceHalfEdges.add(e1.getRightHalfEdge());
    faceHalfEdges.add(e2.getRightHalfEdge());
    faceHalfEdges.add(e3.getRightHalfEdge());
    faceHalfEdges.add(e4.getRightHalfEdge());
    
    //Setting the half-edges of the hole
    LinkedList<HalfEdge> holeHalfEdges = new LinkedList<HalfEdge>();
    holeHalfEdges.add(e5.getRightHalfEdge());
    holeHalfEdges.add(e6.getRightHalfEdge());
    holeHalfEdges.add(e7.getRightHalfEdge());
    holeHalfEdges.add(e8.getRightHalfEdge());
    
    //Set the loops
    Loop loopFace = new Loop("loopFace");
    loopFace.setHalfEdgeList(faceHalfEdges);
    
    Loop loopHole = new Loop("loopHole");
    loopHole.setHalfEdgeList(holeHalfEdges);
    
    LinkedList<Loop> loops = new LinkedList<Loop>();
    loops.add(loopFace);
    loops.add(loopHole);
    
    //Setting the face
    Face face = new Face();
    face.setLoopList(loops);
    
    //Setting the testing points
    Vertex p1 = new Vertex("p1", new IPoint3d(1, 0.5));
    Vertex p2 = new Vertex("p2", new IPoint3d(1.5, 1.5));
    Vertex p3 = new Vertex("p3", new IPoint3d(4, 2));
    
    //Testing the points
    boolean testP1 = p1.isInsideWn(face);
    boolean testP2 = p2.isInsideWn(face);
    boolean testP3 = p3.isInsideWn(face);
    
    System.out.println("------------------------------------------------------");
    String string1 = "Testing the method isInsideWn \n";
    string1 += "Result from testing p1 is " + testP1 + "\n";
    string1 += "Result from testing p2 is " + testP2 + "\n";
    string1 += "Result from testing p3 is " + testP3 + "\n";
    
    System.out.println(string1);
    System.out.println("------------------------------------------------------");
    
    assertTrue(testP1);
    assertFalse(testP2);
    assertFalse(testP3);
    
  }

  @Test
  public void testIsLeft() {
    
    
    IPoint3d a =  new IPoint3d(4, 1);
    IPoint3d b =  new IPoint3d(2, 3);
    
    Vertex p1 = new Vertex("p1", new IPoint3d(1, 2));
    Vertex p2 = new Vertex("p2", new IPoint3d(5, 2));
    
    
    boolean testP1 = p1.isLeft(a, b);
    boolean testP2 = p2.isLeft(a, b);
    
    System.out.println("------------------------------------------------------");
    String string1 = "Testing the method isLeft \n";
    string1 += "Vertices of the line: \n ";
    string1 += "a: (" + a.getX() + "," + a.getY() + ") \n";
    string1 += "b: (" + b.getX() + "," + b.getY() + ") \n";
    string1 += "Testing points: \n";
    string1 += "p1: (" + p1.getCoords().getX() + "," + p1.getCoords().getY() + ") \n";
    string1 += "p2: (" + p2.getCoords().getX() + "," + p2.getCoords().getY() + ") \n";
    string1 += "Result from testing p1 is " + testP1 + "\n";
    string1 += "Result from testing p2 is " + testP2 + "\n";
    
    System.out.println(string1);
    System.out.println("------------------------------------------------------");
    
    assertTrue(testP1);
    assertFalse(testP2);
    
  }

}
