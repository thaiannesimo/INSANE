package br.ufmg.dees.insane.model.meshfreemodel.supportdomain;

import static org.junit.Assert.*;

import java.util.LinkedList;

import org.junit.Before;
import org.junit.Test;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructFace;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

public class T63SchemeTest {

	//The half-edge data structure
	HalfEdgeDataStructure heds;

	//The nodes
	MeshfreeNode n1, n2, n3, n4, n5, n6;

	//Degenerations and support domains
	PrescribedDegeneration dg1, dg2;
	SupportDomain sd1, sd2;

	@Before
	public void setUp() throws Exception {

		//Setting the halfedge data structure
		this.heds = new HalfEdgeDataStructure();

		ConstructVertex constructVertex = new ConstructVertex(heds);
		constructVertex.addVertex(new IPoint3d(0.0, 0.0));
		constructVertex.addVertex(new IPoint3d(1.0, 0.0));
		constructVertex.addVertex(new IPoint3d(2.0, 0.0));
		constructVertex.addVertex(new IPoint3d(1.0, 1.0));
		constructVertex.addVertex(new IPoint3d(2.0, 1.0));
		constructVertex.addVertex(new IPoint3d(2.0, 2.0));

		//ConstructEdge constructEdge = new ConstructEdge(heds);
		//constructEdge.addEdge(heds.getVerticesList().get(0), heds.getVerticesList().get(1));//0
		//constructEdge.addEdge(heds.getVerticesList().get(1), heds.getVerticesList().get(3));//1
		//constructEdge.addEdge(heds.getVerticesList().get(3), heds.getVerticesList().get(0));//2
		//constructEdge.addEdge(heds.getVerticesList().get(1), heds.getVerticesList().get(4));//3
	    //constructEdge.addEdge(heds.getVerticesList().get(4), heds.getVerticesList().get(3));//4
		//constructEdge.addEdge(heds.getVerticesList().get(1), heds.getVerticesList().get(2));//5
		//constructEdge.addEdge(heds.getVerticesList().get(2), heds.getVerticesList().get(4));//6
		//constructEdge.addEdge(heds.getVerticesList().get(4), heds.getVerticesList().get(5));//7
		//constructEdge.addEdge(heds.getVerticesList().get(3), heds.getVerticesList().get(5));//8

		ConstructFace constructFace = new ConstructFace(heds);

		LinkedList<Vertex> vertices = new LinkedList<Vertex>(); 
		//f1
		vertices.add(heds.getVerticesList().get(0));
		vertices.add(heds.getVerticesList().get(1));
		vertices.add(heds.getVerticesList().get(3));
		constructFace.addFaceByVertices(vertices); 
		//f2 
		vertices = new LinkedList<Vertex>(); 
		vertices.add(heds.getVerticesList().get(1));
		vertices.add(heds.getVerticesList().get(2));
		vertices.add(heds.getVerticesList().get(4));
		constructFace.addFaceByVertices(vertices); 
		//f3 
		vertices = new LinkedList<Vertex>(); 
		vertices.add(heds.getVerticesList().get(4));
		vertices.add(heds.getVerticesList().get(3));
		vertices.add(heds.getVerticesList().get(1));
		constructFace.addFaceByVertices(vertices); 
		//f4 
		vertices = new LinkedList<Vertex>(); 
		vertices.add(heds.getVerticesList().get(3));
		vertices.add(heds.getVerticesList().get(4));
		vertices.add(heds.getVerticesList().get(5));
		constructFace.addFaceByVertices(vertices);


		System.out.println("Half-edge data structure");
		for (Face face : this.heds.getFacesList()) {
			System.out.println("Face: " + face.getId());
			String verticesLabel = "";
			for (Vertex faceVertex : face.getVertices()) {
				verticesLabel += faceVertex.getId() + " ";
			}
			System.out.println(verticesLabel);
		}

		//Setting the nodes
		this.n1 = new MeshfreeNode(heds.getVerticesList().get(0));
		n1.setLabel("n1");
		this.n2 = new MeshfreeNode(heds.getVerticesList().get(1));
		n2.setLabel("n2");
		this.n3 = new MeshfreeNode(heds.getVerticesList().get(2));
		n3.setLabel("n3");
		this.n4 = new MeshfreeNode(heds.getVerticesList().get(3));
		n4.setLabel("n4");
		this.n5 = new MeshfreeNode(heds.getVerticesList().get(4));
		n5.setLabel("n5");
		this.n6 = new MeshfreeNode(heds.getVerticesList().get(5));
		n6.setLabel("n6");

		heds.getVerticesList().get(0).setValue(MeshfreeModel.NODE, n1);
		heds.getVerticesList().get(1).setValue(MeshfreeModel.NODE, n2);
		heds.getVerticesList().get(2).setValue(MeshfreeModel.NODE, n3);
		heds.getVerticesList().get(3).setValue(MeshfreeModel.NODE, n4);
		heds.getVerticesList().get(4).setValue(MeshfreeModel.NODE, n5);
		heds.getVerticesList().get(5).setValue(MeshfreeModel.NODE, n6);

		/*
		 * Setting the degenerations
		 */
		Representation rep1 = new Representation();
		rep1.setCartesianCoords(new IPoint3d(1.0, 1.0));
		dg1 = new PrescribedDegeneration();
		dg1.setRepresentation(rep1);
		dg1.addMeshFreeValue(Degeneration.FACE, 
				this.heds.getFace("3"));

		Representation rep2 = new Representation();
		rep2.setCartesianCoords(new IPoint3d(2.0, 1.0));
		dg2 = new PrescribedDegeneration();
		dg2.setRepresentation(rep2);
		dg2.addMeshFreeValue(Degeneration.FACE, 
				this.heds.getFace("4"));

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

		T6_3Scheme t63Scheme = new T6_3Scheme();
		t63Scheme.findSupportDomain(sd1, heds);
		t63Scheme.findSupportDomain(sd2, heds);

		assertEquals(6, sd1.getNodesList().size());
		assertEquals(3, sd2.getNodesList().size());

		fail("Not yet implemented");
	}

}
