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

import static org.junit.Assert.*;

import java.util.LinkedList;
import org.junit.Before;
import org.junit.Test;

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
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.SmoothedPimMeshfreeModel;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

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
  
  private final double toll = 1.0E-14;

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
    
    Vertex v1 = this.intDomStrategy.getDomainDataStructure().getVertex("1");
    Vertex v2 = this.intDomStrategy.getDomainDataStructure().getVertex("2");
    Vertex v3 = this.intDomStrategy.getDomainDataStructure().getVertex("3");
    
    IPoint3d centroid = new IPoint3d(
        (v1.getCoords().getX() + v2.getCoords().getX() + v3.getCoords().getX()) / 3.0, 
        (v1.getCoords().getY() + v2.getCoords().getY() + v3.getCoords().getY()) / 3.0);
    
    System.out.println("----------------------------------------");
    System.out.println("Testing the method for computing the outward normal in the class Pim2dStrategy");
    String string1 = "Data structure composed by a single triangle with vertices: \n";
    string1 += "v1 = (" + v1.getCoords().getX() + ", " + v1.getCoords().getY() + ") \n";
    string1 += "v2 = (" + v2.getCoords().getX() + ", " + v2.getCoords().getY() + ") \n";
    string1 += "v3 = (" + v3.getCoords().getX() + ", " + v3.getCoords().getY() + ") \n";
    System.out.println(string1);
    
    
    //The integration domain associated to V1
    IntegrationDomain domain = this.model.getIntegrationDomain("SD-1");
    //loop over the integration cells
    IntegrationCell cell1 = domain.getIntegrationCells().get(0);
    IntegrationCell cell2 = domain.getIntegrationCells().get(1);
    double[] n1 = (double[]) cell1.getValues().get(IntegrationCell.OUTWARD_NORMAL);
    double[] n2 = (double[]) cell2.getValues().get(IntegrationCell.OUTWARD_NORMAL);
    
    System.out.println("Printing the centroid coordinates \n");
    System.out.println("Cx: " + centroid.getX() + ", Cy: " + centroid.getY());
    
    System.out.println("Printing the normals \n");
    System.out.println("nx: " + n1[0] + ", ny: " + n1[1]);
    System.out.println("nx: " + n2[0] + ", ny: " + n2[1]);
    System.out.println("----------------------------------------");
    
    if ( ((n1[0] - 0.78937665086751) > toll) && ((n1[1] - 0.61390919773627) > toll) && ((n2[0] - 0.30606607374236) > toll) && ((n2[1] - 0.95201027226808) > toll)) {
      fail("Test failed");
    } 
    if ( ((n1[0] - 0.30606607374236) > toll) && ((n1[1] - 0.95201027226808) > toll) && ((n2[0] - 0.78937665086751) > toll) && ((n2[1] - 0.61390919773627) > toll)) {
      fail("Test failed");
    } 
    assertTrue(true);
    
    
  }

}
