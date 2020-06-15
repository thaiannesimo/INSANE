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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.model.datamodel.DataModel;
import br.ufmg.dees.insane.model.meshfreemodel.SmoothedPimMeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.LinkedList;

import org.junit.Before;
import org.junit.Test;

/**
 * The class {@link TestEsPim2dStrategy} represents a unit test for the 
 * class {@link EsPimTriangular2dStrategy}, responsible for the generation of smoothing 
 * domains of the edge-based smoothing point interpolation method. 
 * 
 * @author Lapo Gori
 * @since january 2018
 *
 */
public class TestEsPim2dStrategy {

  private HalfEdgeDataStructure heds;

  private SmoothedPimMeshfreeModel model;

  private EsPimTriangular2dStrategy intDomStrategy;
  
  private final double toll = 1.0E-14;
  
  @Before
  public void setUp() throws Exception {
    
    //Setting the vertices
    Vertex v1 = new Vertex();
    v1.setId("v1");
    v1.setCoords(new IPoint3d(0.104613265976431, 0.0));
    
    Vertex v2 = new Vertex();
    v2.setId("v2");
    v2.setCoords(new IPoint3d(2.00126497653264, 0.0));
    
    Vertex v3 = new Vertex();
    v3.setId("v3");
    v3.setCoords(new IPoint3d(1.0, 2.0));
    
    Vertex v4 = new Vertex();
    v4.setId("v4");
    v4.setCoords(new IPoint3d(1.0, -2.0));
    
    //Setting the edges
    Edge e1 = new Edge("e1", v1, v2);
    Edge e2 = new Edge("e2", v3, v1);
    Edge e3 = new Edge("e3", v2, v3);
    Edge e4 = new Edge("e4", v1, v4);
    Edge e5 = new Edge("e5", v4, v2);
    
    //Setting the first face
    Loop loop1 = new Loop("Loop-1");
    LinkedList<HalfEdge> loop1HalfedgesList = new LinkedList<>();
    loop1HalfedgesList.add(e1.getRightHalfEdge());
    loop1HalfedgesList.add(e3.getRightHalfEdge());
    loop1HalfedgesList.add(e2.getRightHalfEdge());
    loop1.setHalfEdgeList(loop1HalfedgesList);
    e1.getRightHalfEdge().setLoop(loop1);
    e3.getRightHalfEdge().setLoop(loop1);
    e2.getRightHalfEdge().setLoop(loop1);
    
    Face face1 = new Face("face-1", loop1);
    loop1.setFace(face1);
    
    //Setting the second face
    Loop loop2 = new Loop("Loop-2");
    LinkedList<HalfEdge> loop2HalfedgesList = new LinkedList<>();
    loop2HalfedgesList.add(e1.getLeftHalfEdge());
    loop2HalfedgesList.add(e4.getRightHalfEdge());
    loop2HalfedgesList.add(e5.getRightHalfEdge());
    loop2.setHalfEdgeList(loop2HalfedgesList);
    e1.getLeftHalfEdge().setLoop(loop2);
    e4.getRightHalfEdge().setLoop(loop2);
    e5.getRightHalfEdge().setLoop(loop2);
    
    Face face2 = new Face("face-2", loop2);
    loop2.setFace(face2);
    
    //Setting the attributes of the faces
    AnalysisModel am = new PlaneStress();
    ConstitutiveModel cm = new LinearElasticConstModel();
    Degeneration dg = new PrescribedDegeneration();
    face1.setValue(DataModel.ANALYSIS_MODEL, am);
    face1.setValue(DataModel.CONSTITUTIVE_MODEL, cm);
    face1.setValue(DataModel.DEGENERATION, dg);
    face2.setValue(DataModel.ANALYSIS_MODEL, am);
    face2.setValue(DataModel.CONSTITUTIVE_MODEL, cm);
    face2.setValue(DataModel.DEGENERATION, dg);
    
    //Mounting the half-edge data structure
    heds = new HalfEdgeDataStructure();
    
    heds.addVertex(v1);
    heds.addVertex(v2);
    heds.addVertex(v3);
    heds.addVertex(v4);
    
    heds.addEdge(e1);
    heds.addEdge(e2);
    heds.addEdge(e3);
    heds.addEdge(e4);
    heds.addEdge(e5);
    
    heds.addFace(face1);
    heds.addFace(face2);
    
    //Creating a model
    this.model = new SmoothedPimMeshfreeModel();
    
    //Creating the nodes
    MeshfreeNode node1 = new MeshfreeNode(v1);
    node1.setLabel("n1");
    model.add(node1);
    MeshfreeNode node2 = new MeshfreeNode(v2);
    node2.setLabel("n2");
    model.add(node2);
    MeshfreeNode node3 = new MeshfreeNode(v3);
    node3.setLabel("n3");
    model.add(node3);
    MeshfreeNode node4 = new MeshfreeNode(v4);
    node4.setLabel("n4");
    model.add(node4);
    
    //Creating the integration domain strategy
    this.intDomStrategy = new EsPimTriangular2dStrategy();
    intDomStrategy.setModel(this.model);
    
    //Setting the integration order
    int[] integrationOrder = {1};
    intDomStrategy.setIntegrationOrder(integrationOrder);
    
    //Setting the half-edge data structure
    intDomStrategy.setDomainDataStructure(heds);
    
  }

  @Test
  public void testGenerateIntegrationDomains() {
    
    this.intDomStrategy.generateIntegrationDomains();
    
    //Testing the smoothing domain SD-e1
    EdgeBasedSmoothingDomain sdE1 = (EdgeBasedSmoothingDomain) this.model.getIntegrationDomain("SD-e1");
    
    IntegrationCell ic1 = sdE1.getIntegrationCells().get(0);
    IntegrationCell ic2 = sdE1.getIntegrationCells().get(1);
    IntegrationCell ic3 = sdE1.getIntegrationCells().get(2);
    IntegrationCell ic4 = sdE1.getIntegrationCells().get(3);
    
    double[] n1 = (double[]) ic1.getValues().get(IntegrationCell.OUTWARD_NORMAL);
    double[] n2 = (double[]) ic2.getValues().get(IntegrationCell.OUTWARD_NORMAL);
    double[] n3 = (double[]) ic3.getValues().get(IntegrationCell.OUTWARD_NORMAL);
    double[] n4 = (double[]) ic4.getValues().get(IntegrationCell.OUTWARD_NORMAL);
    
    assertEquals(-5.82334084880478E-01, n1[0], toll);
    assertEquals(8.12949576287740E-01, n1[1], toll);
    assertEquals(5.68009449971500E-01, n2[0], toll);
    assertEquals(8.23022031748284E-01, n2[1], toll);
    assertEquals(5.68009449971500E-01, n3[0], toll);
    assertEquals(-8.23022031748284E-01, n3[1], toll);
    assertEquals(-5.82334084880478E-01, n4[0], toll);
    assertEquals(-8.12949576287740E-01, n4[1], toll);
    
    double area = (double) sdE1.getValues().get(SmoothingDomain.SMOOTHING_AREA);
    assertEquals(1.26443447370414E+00, area, toll);
    
    //Testing the smoothing domain Sd-e5
    EdgeBasedSmoothingDomain sdE5 = (EdgeBasedSmoothingDomain) this.model.getIntegrationDomain("SD-e5");
    ic1 = sdE5.getIntegrationCells().get(0);
    ic2 = sdE5.getIntegrationCells().get(1);
    ic3 = sdE5.getIntegrationCells().get(2);
    
    n1 = (double[]) ic1.getValues().get(IntegrationCell.OUTWARD_NORMAL);
    n2 = (double[]) ic2.getValues().get(IntegrationCell.OUTWARD_NORMAL);
    n3 = (double[]) ic3.getValues().get(IntegrationCell.OUTWARD_NORMAL);
    
    assertEquals(8.94200847941696E-01, n1[0], toll);
    assertEquals(-4.47665995514905E-01, n1[1], toll);
    assertEquals(-5.68009449971500E-01, n2[0], toll);
    assertEquals(8.23022031748284E-01, n2[1], toll);
    assertEquals(-9.99649865157598E-01, n3[0], toll);
    assertEquals(2.64602927118292E-02, n3[1], toll);
    
    
    
    
    area = (double) sdE5.getValues().get(SmoothingDomain.SMOOTHING_AREA);
    assertEquals(6.32217236852070E-01, area, toll);
    
  }

}
