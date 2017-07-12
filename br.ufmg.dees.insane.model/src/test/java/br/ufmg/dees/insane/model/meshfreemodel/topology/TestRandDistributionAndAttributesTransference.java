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

import static org.junit.Assert.*;

import java.util.LinkedList;
import java.util.ListIterator;

import org.junit.Before;
import org.junit.Test;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.LinearPlasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A class that tests the attributes transferring operated 
 * during the domain discretization of a meshfree model via 
 * the RandomDistribution class.
 * @author Lapo Gori
 * @since march 2017
 *
 */
public class TestRandDistributionAndAttributesTransference {

  
  private HalfEdgeDataStructure originalHeds = new HalfEdgeDataStructure();
  
  private RandomDistribution rmDist = new RandomDistribution();
  
  /**
   * Set up the original data structure with attributes.
   * @throws java.lang.Exception
   */
  @Before
  public void setUp() throws Exception {
    
    //Setting the vertices
    Vertex v1 = new Vertex("v1", new IPoint3d(0.0, 0.0));
    Vertex v2 = new Vertex("v2", new IPoint3d(5.0, 4.0));
    Vertex v3 = new Vertex("v3", new IPoint3d(5.0, 5.0));
    Vertex v4 = new Vertex("v4", new IPoint3d(0.0, 5.0));
    Vertex v5 = new Vertex("v5", new IPoint3d(-5.0, 5.0));
    Vertex v6 = new Vertex("v6", new IPoint3d(-5.0, 4.0));
    
    //Setting the edges
    Edge e12 = new Edge(v1, v2);
    Edge e23 = new Edge(v2, v3);
    Edge e34 = new Edge(v3, v4);
    Edge e41 = new Edge(v4, v1);
    Edge e45 = new Edge(v4, v5);
    Edge e56 = new Edge(v5, v6);
    Edge e61 = new Edge(v6, v1);
    
    //Setting the loops
    Loop loopFace1 = new Loop("1");
    LinkedList<HalfEdge> hes1 = new LinkedList<HalfEdge>();
    hes1.add(e12.getRightHalfEdge());
    hes1.add(e23.getRightHalfEdge());
    hes1.add(e34.getRightHalfEdge());
    hes1.add(e41.getRightHalfEdge());
    loopFace1.setHalfEdgeList(hes1);
    
    Loop loopFace2 = new Loop("2");
    LinkedList<HalfEdge> hes2 = new LinkedList<HalfEdge>();
    hes2.add(e45.getRightHalfEdge());
    hes2.add(e56.getRightHalfEdge());
    hes2.add(e61.getRightHalfEdge());
    hes2.add(e41.getLeftHalfEdge());
    loopFace2.setHalfEdgeList(hes2);
    
    //Setting the faces
    Face f1 = new Face("f1", loopFace1);
    Face f2 = new Face("f2", loopFace2);
    
    //Setting attributes
    Material mat1 = Material.createInstance(LinearElasticIsotropic.class.getSimpleName());
//    Material mat2 = Material.createInstance(LinearPlasticIsotropic.class.getSimpleName());
    
    f1.setValue("MATERIAL", mat1);
    f2.setValue("MATERIAL", mat1);
    
    this.originalHeds.addFace(f1);
    this.originalHeds.addFace(f2);
    
    
    
  }

  @Test
  public void test() {
    
//    this.rmDist.setOriginalHalfEdgeDataStructure(originalHeds);
    this.rmDist.setSubdivisionSize(5.0);
    HalfEdgeDataStructure newHeds = this.rmDist.generateVertices(originalHeds);
    
    ListIterator<Face> faces = newHeds.getFacesList().listIterator();
    Face face;
    while (faces.hasNext()) {
      face = faces.next();
      if (face.getValue("Material") != null) {
        Material aux = (Material) face.getValue("Material");
        assertTrue(aux instanceof LinearElasticIsotropic);
      }
    }
  }

}
