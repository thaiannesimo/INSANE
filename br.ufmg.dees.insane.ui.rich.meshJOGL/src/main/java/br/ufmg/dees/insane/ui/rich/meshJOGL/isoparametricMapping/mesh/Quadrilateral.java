package br.ufmg.dees.insane.ui.rich.meshJOGL.isoparametricMapping.mesh;

import java.util.ArrayList;
import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.meshJOGL.isoparametricMapping.coordinates.CsiEta;
import br.ufmg.dees.insane.ui.rich.meshJOGL.isoparametricMapping.coordinates.CsiEtaMesh;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author gabriel
 * 
 */
public class Quadrilateral {

	private HalfEdgeDataStructure dataStructure = null;
	private LinkedList<Edge> outerEdges = null;
	private LinkedList<Vertex> outerVertices = null;

	/**
	 * @param dataStructure
	 */
	public Quadrilateral(MeshConstructor meshConstructor) {
		super();
		this.dataStructure = meshConstructor.getDataStructure();
		this.outerEdges = meshConstructor.getOuterEdges();
		this.outerVertices = meshConstructor.getOuterVertices();
	}

	/**
	 * @return
	 */
	public HalfEdgeDataStructure getDataStructure() {
		return dataStructure;
	}

	/**
	 * @param dataStructure
	 */
	public void setDataStructure(HalfEdgeDataStructure dataStructure) {
		this.dataStructure = dataStructure;
	}

	/**
	 * @return
	 */
	public LinkedList<Edge> getOuterEdges() {
		return outerEdges;
	}

	/**
	 * @param outerEdges
	 */
	public void setOuterEdges(LinkedList<Edge> outerEdges) {
		this.outerEdges = outerEdges;
	}

	/**
	 * @return
	 */
	public LinkedList<Vertex> getOuterVertices() {
		return outerVertices;
	}

	/**
	 * @param outerVertices
	 */
	public void setOuterVertices(LinkedList<Vertex> outerVertices) {
		this.outerVertices = outerVertices;
	}

	/**
	 * @param face
	 * @param h
	 * @param v
	 */
	public void generateQuadrilateralMesh(Face face, int h, int v) {
		
		if (h == 0){
			h = 1;
		}
		if (v == 0){
			v = 1;
		}

		Loop loop = face.getLoopList().getFirst();

		HalfEdge he1 = loop.getHalfEdgeList().get(0);
		HalfEdge he2 = loop.getHalfEdgeList().get(1);
		HalfEdge he3 = loop.getHalfEdgeList().get(2);
		HalfEdge he4 = loop.getHalfEdgeList().get(3);

		Vertex v1 = he1.getVertex();
		Vertex v2 = he2.getVertex();
		Vertex v3 = he3.getVertex();
		Vertex v4 = he4.getVertex();

		CsiEtaMesh basis = new CsiEtaMesh();

		basis.generateMesh4(h, v);

		double x1 = v1.getCoords().getX();
		double y1 = v1.getCoords().getY();
		double z1 = v1.getCoords().getZ();

		double x2 = v2.getCoords().getX();
		double y2 = v2.getCoords().getY();
		double z2 = v2.getCoords().getZ();

		double x3 = v3.getCoords().getX();
		double y3 = v3.getCoords().getY();
		double z3 = v3.getCoords().getZ();

		double x4 = v4.getCoords().getX();
		double y4 = v4.getCoords().getY();
		double z4 = v4.getCoords().getZ();

		int indexList[] = new int[basis.getnPoints()];

		for (int i = 1; i <= basis.getnPoints(); i++) {

			double n1 = CsiEta.formFunction1(basis.getPoint(i));
			double n2 = CsiEta.formFunction2(basis.getPoint(i));
			double n3 = CsiEta.formFunction3(basis.getPoint(i));
			double n4 = CsiEta.formFunction4(basis.getPoint(i));

			double x = n1 * x1 + n2 * x2 + n3 * x3 + n4 * x4;
			double y = n1 * y1 + n2 * y2 + n3 * y3 + n4 * y4;
			double z = n1 * z1 + n2 * z2 + n3 * z3 + n4 * z4;

			int lastVertexId = this.getDataStructure().getVerticesList().size();
			Vertex vAux = new Vertex((lastVertexId + 1) + "", new IPoint3d(x,
					y, z));

			boolean alreadyExists = false;

			for (int j = 0; j < this.getDataStructure().getVerticesList()
					.size(); j++) {
				if (this.getDataStructure().getVerticesList().get(j)
						.isTheSame(vAux)) {
					indexList[i - 1] = j;
					alreadyExists = true;
				}
			}
			if (!alreadyExists) {
				this.getDataStructure().getVerticesList().add(vAux);
				indexList[i - 1] = this.getDataStructure().getVerticesList()
						.size() - 1;
			}

		}

		int lastFaceId = this.getDataStructure().getFacesList().size();

		int contEdge = 1;
		for (int i = 1; i < v + 1; i++) {
			for (int j = 1; j < h + 1; j++) {
				int nElement = (i - 1) * h + j;
				Loop loopAux = new Loop("%inElement");

				Vertex knot1 = new Vertex();
				Vertex knot2 = new Vertex();
				Vertex knot3 = new Vertex();
				Vertex knot4 = new Vertex();

				knot1 = this.getDataStructure().getVerticesList()
						.get(indexList[nElement + i - 2]);
				knot2 = this.getDataStructure().getVerticesList()
						.get(indexList[nElement + i - 1]);
				knot3 = this.getDataStructure().getVerticesList()
						.get(indexList[nElement + i + h]);
				knot4 = this.getDataStructure().getVerticesList()
						.get(indexList[nElement + i + h - 1]);

				Edge newEdge1 = new Edge(knot1, knot2);
				Edge newEdge2 = new Edge(knot2, knot3);
				Edge newEdge3 = new Edge(knot3, knot4);
				Edge newEdge4 = new Edge(knot4, knot1);
							
				boolean alreadyExists1 = false;
				boolean alreadyExists2 = false;
				boolean alreadyExists3 = false;
				boolean alreadyExists4 = false;
				
				for (int e = 0; e < this.getOuterEdges().size(); e++) {

					if (newEdge1.isSimilarTo(this.getOuterEdges().get(e))) {
						newEdge1 = this.getOuterEdges().get(e);
						alreadyExists1 = true;
					}
					if (newEdge2.isSimilarTo(this.getOuterEdges().get(e))) {
						newEdge2 = this.getOuterEdges().get(e);
						alreadyExists2 = true;
					}
					if (newEdge3.isSimilarTo(this.getOuterEdges().get(e))) {
						newEdge3 = this.getOuterEdges().get(e);
						alreadyExists3 = true;
					}
					if (newEdge4.isSimilarTo(this.getOuterEdges().get(e))) {
						newEdge4 = this.getOuterEdges().get(e);
						alreadyExists4 = true;
					}
				}


				if (!alreadyExists1) {
					this.getDataStructure().getEdgesList()
					.add(contEdge - 1, newEdge1);
					contEdge += 1;
					this.getOuterEdges().add(newEdge1);
				}

				if (!alreadyExists2) {
					this.getDataStructure().getEdgesList()
					.add(contEdge - 1, newEdge2);
					contEdge += 1;
					this.getOuterEdges().add(newEdge2);
				}

				if (!alreadyExists3) {
					this.getDataStructure().getEdgesList()
					.add(contEdge - 1, newEdge3);
					contEdge += 1;
					this.getOuterEdges().add(newEdge3);
				}
				
				if (!alreadyExists4) {
					this.getDataStructure().getEdgesList()
					.add(contEdge - 1, newEdge4);
					contEdge += 1;
					this.getOuterEdges().add(newEdge4);
				}
				
				if (alreadyExists1) {
					this.getOuterEdges().remove(newEdge1);
				}
				
				if (alreadyExists2) {					
					this.getOuterEdges().remove(newEdge2);
				}
				
				if (alreadyExists3) {
					this.getOuterEdges().remove(newEdge3);
				}
				
				if (alreadyExists4) {
					this.getOuterEdges().remove(newEdge4);
				}

				ArrayList<Edge> aux = new ArrayList<Edge>();

				aux.add(newEdge1);
				aux.add(newEdge2);
				aux.add(newEdge3);
				aux.add(newEdge4);
				
				LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
				heList = dataStructure.getHalfEdgesToFace(aux);

				loopAux.setHalfEdgeList(heList);

				heList.get(0).setLoop(loopAux);
				heList.get(1).setLoop(loopAux);
				heList.get(2).setLoop(loopAux);
				heList.get(3).setLoop(loopAux);

				Face faceAux = new Face((lastFaceId + nElement) + "", loopAux);
				loopAux.setFace(faceAux);

				this.getDataStructure().addFace(faceAux);

			}
		}

		// planarSubdivision.setEdgeList(this.getDataStructure().getEdgesList());
		// planarSubdivision.setFacesList(this.getDataStructure().getFacesList());
		// planarSubdivision.setVertexList(this.getDataStructure()
		// .getVerticesList());
		// this.getDataStructure().getSolidsList().add(planarSubdivision);

	}

}