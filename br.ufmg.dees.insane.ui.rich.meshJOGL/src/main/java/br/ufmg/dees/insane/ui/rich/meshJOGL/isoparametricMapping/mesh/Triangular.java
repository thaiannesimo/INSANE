package br.ufmg.dees.insane.ui.rich.meshJOGL.isoparametricMapping.mesh;

import java.util.ArrayList;
import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.meshJOGL.isoparametricMapping.coordinates.Csi3;
import br.ufmg.dees.insane.ui.rich.meshJOGL.isoparametricMapping.coordinates.Csi3Mesh;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author gabriel
 * 
 */
public class Triangular {

	private HalfEdgeDataStructure dataStructure = null;
	private LinkedList<Edge> outerEdges = null;
	private LinkedList<Vertex> outerVertices = null;

	/**
	 * @param dataStructure
	 */
	public Triangular(MeshConstructor meshConstructor) {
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
	 * @param d
	 */
	public void generateTriangularMesh(Face face, int d) {
		
		if (d == 0){
			d = 1;
		}

		Loop loop = face.getLoopList().getFirst();

		HalfEdge he1 = loop.getHalfEdgeList().get(0);
		HalfEdge he2 = loop.getHalfEdgeList().get(1);
		HalfEdge he3 = loop.getHalfEdgeList().get(2);

		Vertex v1 = he3.getVertex();
		Vertex v2 = he1.getVertex();
		Vertex v3 = he2.getVertex();

		Csi3Mesh basis = new Csi3Mesh();

		basis.generateMesh(d);

		double x1 = v1.getCoords().getX();
		double y1 = v1.getCoords().getY();
		double z1 = v1.getCoords().getZ();

		double x2 = v2.getCoords().getX();
		double y2 = v2.getCoords().getY();
		double z2 = v2.getCoords().getZ();

		double x3 = v3.getCoords().getX();
		double y3 = v3.getCoords().getY();
		double z3 = v3.getCoords().getZ();

		int indexList[] = new int[basis.getnPoints()];

		for (int i = 1; i <= basis.getnPoints(); i++) {

			double n1 = Csi3.formFunction1(basis.getPoint(i));
			double n2 = Csi3.formFunction2(basis.getPoint(i));
			double n3 = Csi3.formFunction3(basis.getPoint(i));

			double x = n1 * x1 + n2 * x2 + n3 * x3;
			double y = n1 * y1 + n2 * y2 + n3 * y3;
			double z = n1 * z1 + n2 * z2 + n3 * z3;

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

		int contVertex = 0;
		int contFace = 1;
		int contEdge = 1;

		for (int i = 1; i < d + 2; i++) {

			for (int j = 1; j < d + 2 - i; j++) {

				int nElement = contFace;
				Loop loopAux = new Loop(nElement + "");

				Vertex knot1 = new Vertex();
				Vertex knot2 = new Vertex();
				Vertex knot3 = new Vertex();

				knot1 = this.getDataStructure().getVerticesList()
						.get(indexList[contVertex]);
				knot2 = this.getDataStructure().getVerticesList()
						.get(indexList[contVertex + 1]);
				knot3 = this.getDataStructure().getVerticesList()
						.get(indexList[contVertex + d + 2 - i]);

				Edge newEdge1 = new Edge(knot1, knot2);
				Edge newEdge2 = new Edge(knot2, knot3);
				Edge newEdge3 = new Edge(knot3, knot1);
								
				boolean alreadyExists1 = false;
				boolean alreadyExists2 = false;
				boolean alreadyExists3 = false;
								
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
				
				if (alreadyExists1) {
					this.getOuterEdges().remove(newEdge1);
				}
				
				if (alreadyExists2) {					
					this.getOuterEdges().remove(newEdge2);
				}
				
				if (alreadyExists3) {
					this.getOuterEdges().remove(newEdge3);
				}

				ArrayList<Edge> aux = new ArrayList<Edge>();

				aux.add(newEdge1);
				aux.add(newEdge2);
				aux.add(newEdge3);
				
				LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
				heList = dataStructure.getHalfEdgesToFace(aux);

				loopAux.setHalfEdgeList(heList);

				heList.get(0).setLoop(loopAux);
				heList.get(1).setLoop(loopAux);
				heList.get(2).setLoop(loopAux);

				Face faceAux = new Face((lastFaceId + nElement) + "", loopAux);
				loopAux.setFace(faceAux);

				this.getDataStructure().addFace(faceAux);
				contFace += 1;

				if (j != d + 1 - i) {
					int nElement2 = contFace;
					Loop loopAux2 = new Loop(nElement2 + "");

					Vertex knot12 = new Vertex();
					Vertex knot22 = new Vertex();
					Vertex knot32 = new Vertex();

					knot12 = this.getDataStructure().getVerticesList()
							.get(indexList[contVertex + 1]);
					knot22 = this.getDataStructure().getVerticesList()
							.get(indexList[contVertex + d + 3 - i]);
					knot32 = this.getDataStructure().getVerticesList()
							.get(indexList[contVertex + d + 2 - i]);

					Edge newEdge12 = new Edge(knot12, knot22);
					Edge newEdge22 = new Edge(knot22, knot32);
					Edge newEdge32 = new Edge(knot32, knot12);										

					alreadyExists1 = false;
					alreadyExists2 = false;
					alreadyExists3 = false;

					for (int e = 0; e < this.getOuterEdges().size(); e++) {

						if (newEdge12.isSimilarTo(this.getOuterEdges().get(e))) {
							newEdge12 = this.getOuterEdges().get(e);
							alreadyExists1 = true;
						}
						if (newEdge22.isSimilarTo(this.getOuterEdges().get(e))) {
							newEdge22 = this.getOuterEdges().get(e);
							alreadyExists2 = true;
						}
						if (newEdge32.isSimilarTo(this.getOuterEdges().get(e))) {
							newEdge32 = this.getOuterEdges().get(e);
							alreadyExists3 = true;
						}
					
					}


					if (!alreadyExists1) {
						this.getDataStructure().getEdgesList()
						.add(contEdge - 1, newEdge12);
						contEdge += 1;
						this.getOuterEdges().add(newEdge12);
					}

					if (!alreadyExists2) {
						this.getDataStructure().getEdgesList()
						.add(contEdge - 1, newEdge22);
						contEdge += 1;
						this.getOuterEdges().add(newEdge22);
					}

					if (!alreadyExists3) {
						this.getDataStructure().getEdgesList()
						.add(contEdge - 1, newEdge32);
						contEdge += 1;
						this.getOuterEdges().add(newEdge32);
					}
					
					
					if (alreadyExists1) {
						this.getOuterEdges().remove(newEdge12);
					}
					
					if (alreadyExists2) {					
						this.getOuterEdges().remove(newEdge22);
					}
					
					if (alreadyExists3) {
						this.getOuterEdges().remove(newEdge32);
					}

					ArrayList<Edge> aux2 = new ArrayList<Edge>();

					aux2.add(newEdge12);
					aux2.add(newEdge22);
					aux2.add(newEdge32);
					
					LinkedList<HalfEdge> heList2 = new LinkedList<HalfEdge>();
					heList2 = dataStructure.getHalfEdgesToFace(aux2);

					loopAux2.setHalfEdgeList(heList2);

					heList2.get(0).setLoop(loopAux2);
					heList2.get(1).setLoop(loopAux2);
					heList2.get(2).setLoop(loopAux2);

					Face faceAux2 = new Face((lastFaceId + nElement2) + "", loopAux2);
					loopAux2.setFace(faceAux2);

					this.getDataStructure().addFace(faceAux2);
					contFace += 1;
				}

				if (j == d + 1 - i) {
					contVertex += 2;
				} else {
					contVertex += 1;
				}

			}

		}
		//
		//		planarSubdivision.setEdgeList(this.getDataStructure().getEdgesList());
		//		planarSubdivision.setFacesList(this.getDataStructure().getFacesList());
		//		planarSubdivision.setVertexList(this.getDataStructure()
		//				.getVerticesList());
		//		this.getDataStructure().getSolidsList().add(planarSubdivision);

	}
}