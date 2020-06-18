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
 * A JUnit test case for testing the outward normal evaluation in 2D PIM.
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class TestPim2DStrategyOutwardNormal2 {

  private HalfEdgeDataStructure heds;

  private SmoothedPimMeshfreeModel model;

  private IntegrationDomainStrategy intDomStrategy;
  
  /**
   * @throws java.lang.Exception
   */
  @Before
  public void setUp() throws Exception {
    

    //Setting the vertices
    Vertex v1 = new Vertex("1", new IPoint3d(0.15689423578965, 0.26589743168956));
    Vertex v2 = new Vertex("2", new IPoint3d(5.14785692365896, 0.24589632564844));
    Vertex v3 = new Vertex("3", new IPoint3d(0.18759652553654, 3.42515878596325));
    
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

  /**
   * Test method for {@link br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.NsPimTriangular2dStrategy#generateIntegrationDomains()}.
   */
  @Test
  public void testGenerateIntegrationDomains() {
    
	  this.intDomStrategy.generateIntegrationDomains();
	    
	    final double tollerance = 1.0E-10;
	    
	    //Testing the outward normal to the domain SD-1
	    IntegrationDomain domain = this.model.getIntegrationDomain("SD-1");
	    
	    IntegrationCell cell = domain.getIntegrationCells().get(0);
	    double[] n = (double[]) cell.getValues().get(IntegrationCell.OUTWARD_NORMAL);
	    assertEquals(-0.0040074324, n[0], tollerance);
	    assertEquals(-0.9999919702, n[1], tollerance);
	    
	    cell = domain.getIntegrationCells().get(1);
	    n = (double[]) cell.getValues().get(IntegrationCell.OUTWARD_NORMAL);
	    assertEquals(0.7893766509, n[0], tollerance);
	    assertEquals(0.6139091977, n[1], tollerance);
	    
	    cell = domain.getIntegrationCells().get(2);
	    n = (double[]) cell.getValues().get(IntegrationCell.OUTWARD_NORMAL);
	    assertEquals(0.3060660737, n[0], tollerance);
	    assertEquals(0.9520102723, n[1], tollerance);
	    
	    cell = domain.getIntegrationCells().get(3);
	    n = (double[]) cell.getValues().get(IntegrationCell.OUTWARD_NORMAL);
	    assertEquals(-0.9999527818, n[0], tollerance);
	    assertEquals(0.0097177272, n[1], tollerance); 
  }

}
