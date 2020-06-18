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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Solid;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.model.datamodel.DataModel;
import br.ufmg.dees.insane.model.meshfreemodel.SmoothedPimMeshfreeModel;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.LinkedList;

import org.junit.Before;
import org.junit.Test;

/**
 * A JUnit test class for the class Pim_2D_Strategy.
 * 
 * @author Lapo Gori
 * @since march 2017
 *
 */
public class TestNsPim2DStrategy {

  private HalfEdgeDataStructure heds;
  
  private SmoothedPimMeshfreeModel model;
  
  private IntegrationDomainStrategy intDomStrategy;
  
  @Before
  public void setUp() throws Exception {
    
    //Setting the vertices
    Vertex v1 = new Vertex("v1", new IPoint3d(0.0, 0.0));
    Vertex v2 = new Vertex("v2", new IPoint3d(9.0, 0.0));
    Vertex v3 = new Vertex("v3", new IPoint3d(3.0, 3.0));
    
    //Setting the edges
    Edge e1 = new Edge("e1", v1, v2);
    Edge e2 = new Edge("e2", v2, v3);
    Edge e3 = new Edge("e3", v3, v1);
    
    //Setting the loop2
    Loop loop = new Loop("loop1");
    LinkedList<HalfEdge> he = new LinkedList<HalfEdge>();
    he.add(e1.getRightHalfEdge());
    he.add(e2.getRightHalfEdge());
    he.add(e3.getRightHalfEdge());
    loop.setHalfEdgeList(he);
    e1.getRightHalfEdge().setLoop(loop);
    e2.getRightHalfEdge().setLoop(loop);
    e3.getRightHalfEdge().setLoop(loop);
    
    Loop loop2 = new Loop("loop2");
    LinkedList<HalfEdge> he2 = new LinkedList<>();
    he2.add(e1.getLeftHalfEdge());
    he2.add(e2.getLeftHalfEdge());
    he2.add(e3.getLeftHalfEdge());
    loop2.setHalfEdgeList(he2);
    e1.getLeftHalfEdge().setLoop(loop2);
    e2.getLeftHalfEdge().setLoop(loop2);
    e3.getLeftHalfEdge().setLoop(loop2);
    
    //Setting the face
    Face face = new Face("face1", loop);
    
    //Setting the attributes
    face.setValue(DataModel.ANALYSIS_MODEL, new PlaneStress());
    face.setValue(DataModel.CONSTITUTIVE_MODEL, new LinearElasticConstModel());
    face.setValue(DataModel.DEGENERATION, new PrescribedDegeneration());
    
    //Adding the element to the half-edge data structure
    heds = new HalfEdgeDataStructure();
    heds.addVertex(v1);
    heds.addVertex(v2);
    heds.addVertex(v3);
    
    heds.addEdge(e1);
    heds.addEdge(e2);
    heds.addEdge(e3);
    
    heds.addFace(face);
    
    Solid solid = new Solid();
    LinkedList<Face> faces = new LinkedList<>();
    faces.add(face);
    solid.setFacesList(faces);
    LinkedList<Solid> solidList = new LinkedList<>();
    solidList.add(solid);
    heds.setSolidsList(solidList);
    
    //Creating a model
    this.model = new SmoothedPimMeshfreeModel();
    
    //Creating the integration domain strategy
    this.intDomStrategy = new NsPimTriangular2dStrategy();
    intDomStrategy.setModel(this.model);
    
    //Setting the integration order
    int[] integrationOrder = {1};
    intDomStrategy.setIntegrationOrder(integrationOrder);
    
    //Setting the half-edge data structure
    intDomStrategy.setDomainDataStructure(heds);
    
    
  }

  @Test
  public void test() {
    
    this.intDomStrategy.generateIntegrationDomains();
    
    final double tollerance = 1.0e-10;
    
    //The domains
    IntegrationDomain dom1 = this.model.getIntegrationDomains().get(0);
    IntegrationDomain dom2 = this.model.getIntegrationDomains().get(1);
    IntegrationDomain dom3 = this.model.getIntegrationDomains().get(2);
    
    //Testing the area of the domains
    assertEquals(4.5, (double) dom1.getValues().get(SmoothingDomain.SMOOTHING_AREA), tollerance);
    assertEquals(4.5, (double) dom2.getValues().get(SmoothingDomain.SMOOTHING_AREA), tollerance);
    assertEquals(4.5, (double) dom3.getValues().get(SmoothingDomain.SMOOTHING_AREA), tollerance);
        
    IPoint3d dom1Cell1Vert1 = dom1.getIntegrationCells().get(0).getIncidence().get(0).getPoint();
    IPoint3d dom1Cell1Vert2 = dom1.getIntegrationCells().get(0).getIncidence().get(1).getPoint();
    IPoint3d dom1Cell2Vert1 = dom1.getIntegrationCells().get(1).getIncidence().get(0).getPoint();
    IPoint3d dom1Cell2Vert2 = dom1.getIntegrationCells().get(1).getIncidence().get(1).getPoint();
    
    IPoint3d dom2Cell1Vert1 = dom2.getIntegrationCells().get(0).getIncidence().get(0).getPoint();
    IPoint3d dom2Cell1Vert2 = dom2.getIntegrationCells().get(0).getIncidence().get(1).getPoint();
    IPoint3d dom2Cell2Vert1 = dom2.getIntegrationCells().get(1).getIncidence().get(0).getPoint();
    IPoint3d dom2Cell2Vert2 = dom2.getIntegrationCells().get(1).getIncidence().get(1).getPoint();
    
    IPoint3d dom3Cell1Vert1 = dom3.getIntegrationCells().get(0).getIncidence().get(0).getPoint();
    IPoint3d dom3Cell1Vert2 = dom3.getIntegrationCells().get(0).getIncidence().get(1).getPoint();
    IPoint3d dom3Cell2Vert1 = dom3.getIntegrationCells().get(1).getIncidence().get(0).getPoint();
    IPoint3d dom3Cell2Vert2 = dom3.getIntegrationCells().get(1).getIncidence().get(1).getPoint();
    
    //Testing the coordinates of the domains vertices
    for (IntegrationDomain domain : this.model.getIntegrationDomains()) {
    	if (domain.getLabel().equals("SD-v1")) {
    		//Testing the first smoothing domain
    	    assertEquals(0.0, domain.getIntegrationCells().get(0).getIncidence().get(0).getPoint().getX(), tollerance);
    	    assertEquals(0.0, domain.getIntegrationCells().get(0).getIncidence().get(0).getPoint().getY(), tollerance);
    	    assertEquals(4.5, domain.getIntegrationCells().get(0).getIncidence().get(1).getPoint().getX(), tollerance);
    	    assertEquals(0.0, domain.getIntegrationCells().get(0).getIncidence().get(1).getPoint().getY(), tollerance);
    	    
    	    assertEquals(4.5, domain.getIntegrationCells().get(1).getIncidence().get(0).getPoint().getX(), tollerance);
    	    assertEquals(0.0, domain.getIntegrationCells().get(1).getIncidence().get(0).getPoint().getY(), tollerance);
    	    assertEquals(4.0, domain.getIntegrationCells().get(1).getIncidence().get(1).getPoint().getX(), tollerance);
    	    assertEquals(1.0, domain.getIntegrationCells().get(1).getIncidence().get(1).getPoint().getY(), tollerance);
    	    
    	    assertEquals(4.0, domain.getIntegrationCells().get(2).getIncidence().get(0).getPoint().getX(), tollerance);
    	    assertEquals(1.0, domain.getIntegrationCells().get(2).getIncidence().get(0).getPoint().getY(), tollerance);
    	    assertEquals(1.5, domain.getIntegrationCells().get(2).getIncidence().get(1).getPoint().getX(), tollerance);
    	    assertEquals(1.5, domain.getIntegrationCells().get(2).getIncidence().get(1).getPoint().getY(), tollerance);
    	    
    	    assertEquals(1.5, domain.getIntegrationCells().get(3).getIncidence().get(0).getPoint().getX(), tollerance);
    	    assertEquals(1.5, domain.getIntegrationCells().get(3).getIncidence().get(0).getPoint().getY(), tollerance);
    	    assertEquals(0.0, domain.getIntegrationCells().get(3).getIncidence().get(1).getPoint().getX(), tollerance);
    	    assertEquals(0.0, domain.getIntegrationCells().get(3).getIncidence().get(1).getPoint().getY(), tollerance);
    	}
    	if (domain.getLabel().equals("SD-v2")) {
    		//Testing the second smoothing domain
    		assertEquals(4.5, domain.getIntegrationCells().get(0).getIncidence().get(0).getPoint().getX(), tollerance);
    	    assertEquals(0.0, domain.getIntegrationCells().get(0).getIncidence().get(0).getPoint().getY(), tollerance);
    	    assertEquals(9.0, domain.getIntegrationCells().get(0).getIncidence().get(1).getPoint().getX(), tollerance);
    	    assertEquals(0.0, domain.getIntegrationCells().get(0).getIncidence().get(1).getPoint().getY(), tollerance);
    	    
    	    assertEquals(9.0, domain.getIntegrationCells().get(1).getIncidence().get(0).getPoint().getX(), tollerance);
    	    assertEquals(0.0, domain.getIntegrationCells().get(1).getIncidence().get(0).getPoint().getY(), tollerance);
    	    assertEquals(6.0, domain.getIntegrationCells().get(1).getIncidence().get(1).getPoint().getX(), tollerance);
    	    assertEquals(1.5, domain.getIntegrationCells().get(1).getIncidence().get(1).getPoint().getY(), tollerance);
    	    
    	    assertEquals(6.0, domain.getIntegrationCells().get(2).getIncidence().get(0).getPoint().getX(), tollerance);
    	    assertEquals(1.5, domain.getIntegrationCells().get(2).getIncidence().get(0).getPoint().getY(), tollerance);
    	    assertEquals(4.0, domain.getIntegrationCells().get(2).getIncidence().get(1).getPoint().getX(), tollerance);
    	    assertEquals(1.0, domain.getIntegrationCells().get(2).getIncidence().get(1).getPoint().getY(), tollerance);
    	    
    	    assertEquals(4.0, domain.getIntegrationCells().get(3).getIncidence().get(0).getPoint().getX(), tollerance);
    	    assertEquals(1.0, domain.getIntegrationCells().get(3).getIncidence().get(0).getPoint().getY(), tollerance);
    	    assertEquals(4.5, domain.getIntegrationCells().get(3).getIncidence().get(1).getPoint().getX(), tollerance);
    	    assertEquals(0.0, domain.getIntegrationCells().get(3).getIncidence().get(1).getPoint().getY(), tollerance);
    	}
    	
    	if (domain.getLabel().equals("SD-v3")) {
    		//Testing the third smoothing domain
    		assertEquals(1.5, domain.getIntegrationCells().get(0).getIncidence().get(0).getPoint().getX(), tollerance);
    	    assertEquals(1.5, domain.getIntegrationCells().get(0).getIncidence().get(0).getPoint().getY(), tollerance);
    	    assertEquals(4.0, domain.getIntegrationCells().get(0).getIncidence().get(1).getPoint().getX(), tollerance);
    	    assertEquals(1.0, domain.getIntegrationCells().get(0).getIncidence().get(1).getPoint().getY(), tollerance);
    	    
    	    assertEquals(4.0, domain.getIntegrationCells().get(1).getIncidence().get(0).getPoint().getX(), tollerance);
    	    assertEquals(1.0, domain.getIntegrationCells().get(1).getIncidence().get(0).getPoint().getY(), tollerance);
    	    assertEquals(6.0, domain.getIntegrationCells().get(1).getIncidence().get(1).getPoint().getX(), tollerance);
    	    assertEquals(1.5, domain.getIntegrationCells().get(1).getIncidence().get(1).getPoint().getY(), tollerance);
    	    
    	    assertEquals(6.0, domain.getIntegrationCells().get(2).getIncidence().get(0).getPoint().getX(), tollerance);
    	    assertEquals(1.5, domain.getIntegrationCells().get(2).getIncidence().get(0).getPoint().getY(), tollerance);
    	    assertEquals(3.0, domain.getIntegrationCells().get(2).getIncidence().get(1).getPoint().getX(), tollerance);
    	    assertEquals(3.0, domain.getIntegrationCells().get(2).getIncidence().get(1).getPoint().getY(), tollerance);
    	    
    	    assertEquals(3.0, domain.getIntegrationCells().get(3).getIncidence().get(0).getPoint().getX(), tollerance);
    	    assertEquals(3.0, domain.getIntegrationCells().get(3).getIncidence().get(0).getPoint().getY(), tollerance);
    	    assertEquals(1.5, domain.getIntegrationCells().get(3).getIncidence().get(1).getPoint().getX(), tollerance);
    	    assertEquals(1.5, domain.getIntegrationCells().get(3).getIncidence().get(1).getPoint().getY(), tollerance);
    	}
    }
  }

}
