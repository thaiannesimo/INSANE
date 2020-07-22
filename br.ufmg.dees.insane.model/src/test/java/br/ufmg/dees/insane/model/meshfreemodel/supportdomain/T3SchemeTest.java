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

package br.ufmg.dees.insane.model.meshfreemodel.supportdomain;

import static org.junit.Assert.assertTrue;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.LinkedList;
import java.util.ListIterator;

import org.junit.Before;
import org.junit.Test;



/**
 * A JUnit test for the method findSupportDomain of the class T3Scheme.
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class T3SchemeTest {

  /**
   * The support nodes selection scheme.
   */
  private T3Scheme t3Scheme;

  /**
   * The half-edge data structure.
   */
  private HalfEdgeDataStructure heds;

  /**
   * The degenerations.
   */
  private PrescribedDegeneration dg1;
  private PrescribedDegeneration dg2;

  /**
   * The support domains.
   */
  private SupportDomain sd1;
  private SupportDomain sd2;

  /**
   * Set up.
   * @throws java.lang.Exception exception
   */
  @Before
  public void setUp() throws Exception {

    this.t3Scheme = new T3Scheme();

    /*
     * Setting the half-edge data structure
     */
    this.heds = new HalfEdgeDataStructure();

    //The vertices
    Vertex v1 = new Vertex("1", new IPoint3d(0.0, 0.0));
    Vertex v2 = new Vertex("2", new IPoint3d(2.0, 0.0));
    Vertex v3 = new Vertex("3", new IPoint3d(1.0, 2.0));
    Vertex v4 = new Vertex("4", new IPoint3d(4.0, 2.0));

    //The edges
    Edge e12 = new Edge(v1, v2);
    Edge e23 = new Edge(v2, v3);
    Edge e31 = new Edge(v3, v1);
    Edge e24 = new Edge(v2, v4);
    Edge e43 = new Edge(v4, v3);

    //The loops
    Loop loopface1 = new Loop("L1");
    LinkedList<HalfEdge> hes1 = new LinkedList<>();
    hes1.add(e12.getRightHalfEdge());
    hes1.add(e23.getRightHalfEdge());
    hes1.add(e31.getRightHalfEdge());
    loopface1.setHalfEdgeList(hes1);

    Loop loopFace2 = new Loop("L2");
    LinkedList<HalfEdge> hes2 = new LinkedList<>();
    hes2.add(e23.getLeftHalfEdge());
    hes2.add(e24.getRightHalfEdge());
    hes2.add(e43.getRightHalfEdge());
    loopFace2.setHalfEdgeList(hes2);

    //Setting the faces
    Face face1 = new Face("F1", loopface1);
    Face face2 = new Face("F2", loopFace2);

    this.heds.addFace(face1);
    this.heds.addFace(face2);

    /*
     * Setting the nodes
     */
    MeshfreeNode n1 = new MeshfreeNode(v1);
    n1.setLabel("n1");
    MeshfreeNode n2 = new MeshfreeNode(v2);
    n2.setLabel("n2");
    MeshfreeNode n3 = new MeshfreeNode(v3);
    n3.setLabel("n3");
    MeshfreeNode n4 = new MeshfreeNode(v4);
    n4.setLabel("n4");

    v1.setValue(MeshfreeModel.NODE, n1);
    v2.setValue(MeshfreeModel.NODE, n2);
    v3.setValue(MeshfreeModel.NODE, n3);
    v4.setValue(MeshfreeModel.NODE, n4);

    /*
     * Setting the degenerations
     */
    Representation rep1 = new Representation();
    rep1.setCartesianCoords(new IPoint3d(1.0, 1.0));
    dg1 = new PrescribedDegeneration();
    dg1.setRepresentation(rep1);
    dg1.addMeshFreeValue(Degeneration.FACE, face1);

    Representation rep2 = new Representation();
    rep2.setCartesianCoords(new IPoint3d(2.0, 1.0));
    dg2 = new PrescribedDegeneration();
    dg2.setRepresentation(rep2);
    dg2.addMeshFreeValue(Degeneration.FACE, face2);

    /*
     * Setting the support domains
     */
    this.sd1 = new SupportDomain();
    sd1.setDegeneration(dg1);

    this.sd2 = new SupportDomain();
    this.sd2.setDegeneration(dg2);


  }

  @Test
  public void testFindSupportDomain() {

    //Testing the support domain of the first degeneration
    this.t3Scheme.findSupportDomain(sd1, this.heds);
    this.t3Scheme.findSupportDomain(sd2, this.heds);

    String id;

    //Test 1
    ListIterator<MeshfreeNode> nodes1 = sd1.getNodesList().listIterator();
    boolean test1 = false;
    while (nodes1.hasNext()) {
      id = nodes1.next().getLabel();
      if (id.equals("n1") || id.equals("n2") || id.equals("n3")) {
        test1 = true;
      } else {
        test1 = false;
      }
    }
    assertTrue(test1);

    //Test 2
    ListIterator<MeshfreeNode> nodes2 = sd2.getNodesList().listIterator();
    boolean test2 = false;
    while (nodes2.hasNext()) {
      id = nodes2.next().getLabel();
      if (id.equals("n2") || id.equals("n3") || id.equals("n4")) {
        test2 = true;
      } else {
        test2 = false;
      }
    }
    assertTrue(test2);

  }

}
