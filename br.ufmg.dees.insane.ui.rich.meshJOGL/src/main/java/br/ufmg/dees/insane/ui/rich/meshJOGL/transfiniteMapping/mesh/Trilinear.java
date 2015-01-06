package br.ufmg.dees.insane.ui.rich.meshJOGL.transfiniteMapping.mesh;

import java.util.ArrayList;
import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.femModel.shape.T10;
import br.ufmg.dees.insane.ui.rich.meshJOGL.isoparametricMapping.coordinates.Csi3;
import br.ufmg.dees.insane.ui.rich.meshJOGL.transfiniteMapping.projectors.BilinearProjector;
import br.ufmg.dees.insane.ui.rich.meshJOGL.transfiniteMapping.projectors.TrilinearProjector;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

public class Trilinear {

	private HalfEdgeDataStructure dataStructure = null;
	private LinkedList<Edge> outerEdges = null;

	/**
	 * @param transfiniteMeshConstructor
	 */
	public Trilinear(TransfiniteMeshConstructor transfiniteMeshConstructor) {
		super();
		this.dataStructure = transfiniteMeshConstructor.getDataStructure();
		this.outerEdges = transfiniteMeshConstructor.getOuterEdges();
	}

	/**
	 * @return dataStructure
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
	 * @return outerEdges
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
	 * @param c1
	 * @param c2
	 * @param c3
	 * @param d
	 */
	public void generateMesh(Curve c1, Curve c2, Curve c3, int d) {

		if (d == 0) {
			d = 1;
		}

		int n = (int) ((d + 2) * (d + 1)) / 2;
		int[] indexList = new int[n];

		int cont = 0;

		TrilinearProjector tp = new TrilinearProjector(c1, c2, c3, d);
		for (int i = 0; i < d + 1; i++) {
			for (int j = 0; j < d + 1 - i; j++) {
				int lastVertexId = this.getDataStructure().getVerticesList().size();
				Vertex vAux = new Vertex((lastVertexId + 1) + "", tp.project(i, j));
				boolean alreadyExists = false;

				for (int h = 0; h < this.getOuterEdges().size(); h++) {
					if (this.getOuterEdges().get(h).getVStart().isTheSame(vAux)) {
						LinkedList<Vertex> vList = this.getDataStructure().getVerticesList();
						indexList[cont] = vList.indexOf(this.getOuterEdges().get(h).getVStart());
						alreadyExists = true;
					} else if (this.getOuterEdges().get(h).getVEnd().isTheSame(vAux)) {
						LinkedList<Vertex> vList = this.getDataStructure().getVerticesList();
						indexList[cont] = vList.indexOf(this.getOuterEdges().get(h).getVEnd());
						alreadyExists = true;
					}
				}
				if (!alreadyExists) {
					this.getDataStructure().getVerticesList().add(vAux);
					indexList[cont] = this.getDataStructure().getVerticesList().size() - 1;
				}
				cont++;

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

				knot1 = this.getDataStructure().getVerticesList().get(indexList[contVertex]);
				knot2 = this.getDataStructure().getVerticesList().get(indexList[contVertex + 1]);
				knot3 = this.getDataStructure().getVerticesList().get(indexList[contVertex + d + 2 - i]);			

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
					this.getDataStructure().getEdgesList().add(contEdge - 1, newEdge1);
					contEdge += 1;
					this.getOuterEdges().add(newEdge1);
				}

				if (!alreadyExists2) {
					this.getDataStructure().getEdgesList().add(contEdge - 1, newEdge2);
					contEdge += 1;
					this.getOuterEdges().add(newEdge2);
				}

				if (!alreadyExists3) {
					this.getDataStructure().getEdgesList().add(contEdge - 1, newEdge3);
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

					knot12 = this.getDataStructure().getVerticesList().get(indexList[contVertex + 1]);
					knot22 = this.getDataStructure().getVerticesList().get(indexList[contVertex + d + 3 - i]);
					knot32 = this.getDataStructure().getVerticesList().get(indexList[contVertex + d + 2 - i]);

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
						this.getDataStructure().getEdgesList().add(contEdge - 1, newEdge12);
						contEdge += 1;
						this.getOuterEdges().add(newEdge12);
					}

					if (!alreadyExists2) {
						this.getDataStructure().getEdgesList().add(contEdge - 1, newEdge22);
						contEdge += 1;
						this.getOuterEdges().add(newEdge22);
					}

					if (!alreadyExists3) {
						this.getDataStructure().getEdgesList().add(contEdge - 1, newEdge32);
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
		
	}
}
