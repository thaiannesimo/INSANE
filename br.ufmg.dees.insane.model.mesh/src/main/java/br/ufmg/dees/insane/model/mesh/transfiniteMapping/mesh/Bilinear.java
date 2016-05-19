package br.ufmg.dees.insane.model.mesh.transfiniteMapping.mesh;

import java.util.ArrayList;
import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.mesh.transfiniteMapping.projectors.BilinearProjector;
import br.ufmg.dees.insane.util.geometry.Curve;

public class Bilinear {

	private HalfEdgeDataStructure dataStructure = null;
	private LinkedList<Edge> outerEdges = null;

	/**
	 * @param transfiniteMeshConstructor 
	 */
	public Bilinear (TransfiniteMapping transfiniteMeshConstructor) {
		super();
		this.dataStructure = transfiniteMeshConstructor.getNewDataStructure();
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
	 * @param c4 
	 * @param h 
	 * @param t 
	 */
	public void generateMesh(Curve c1, Curve c2, Curve c3, Curve c4, int h, int t) {		

		if (h == 0) {
			h = 1;
		}
		if (t == 0) {
			t = 1;
		}

		int n = (h + 1) * (t + 1);
		int[] indexList = new int[n];

		int cont = 0;
		
		BilinearProjector bp = new BilinearProjector(c1, c2, c3, c4, h, t);
		for (int j = 0; j < t + 1; j++) {
			for (int i = 0; i < h + 1; i++) {
				int lastVertexId = this.getDataStructure().getVerticesList().size();
				Vertex vAux = new Vertex((lastVertexId + 1) + "", bp.project(i, j));
				boolean alreadyExists = false;

				for (int k = 0; k < this.getOuterEdges().size(); k++) {
					if (this.getOuterEdges().get(k).getVStart().isTheSame(vAux)) {
						LinkedList<Vertex> vList = this.getDataStructure().getVerticesList();
						indexList[cont] = vList.indexOf(this.getOuterEdges().get(k).getVStart());
						alreadyExists = true;
					} else if (this.getOuterEdges().get(k).getVEnd().isTheSame(vAux)) {
						LinkedList<Vertex> vList = this.getDataStructure().getVerticesList();
						indexList[cont] = vList.indexOf(this.getOuterEdges().get(k).getVEnd());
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

		int contEdge = 1;
		for (int i = 1; i < t + 1; i++) {
			for (int j = 1; j < h + 1; j++) {
				int nElement = (i - 1) * h + j;
				Loop loopAux = new Loop("%inElement");

				Vertex knot1 = new Vertex();
				Vertex knot2 = new Vertex();
				Vertex knot3 = new Vertex();
				Vertex knot4 = new Vertex();

				knot1 = this.getDataStructure().getVerticesList().get(indexList[nElement + i - 2]);
				knot2 = this.getDataStructure().getVerticesList().get(indexList[nElement + i - 1]);
				knot3 = this.getDataStructure().getVerticesList().get(indexList[nElement + i + h]);
				knot4 = this.getDataStructure().getVerticesList().get(indexList[nElement + i + h - 1]);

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
						outerEdges.get(e).setValue("isInnerEdge", true);
						newEdge1 = this.getOuterEdges().get(e);
						alreadyExists1 = true;
					}
					if (newEdge2.isSimilarTo(this.getOuterEdges().get(e))) {
						outerEdges.get(e).setValue("isInnerEdge", true);
						newEdge2 = this.getOuterEdges().get(e);
						alreadyExists2 = true;
					}
					if (newEdge3.isSimilarTo(this.getOuterEdges().get(e))) {
						outerEdges.get(e).setValue("isInnerEdge", true);
						newEdge3 = this.getOuterEdges().get(e);
						alreadyExists3 = true;
					}
					if (newEdge4.isSimilarTo(this.getOuterEdges().get(e))) {
						outerEdges.get(e).setValue("isInnerEdge", true);
						newEdge4 = this.getOuterEdges().get(e);
						alreadyExists4 = true;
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

				if (!alreadyExists4) {
					this.getDataStructure().getEdgesList().add(contEdge - 1, newEdge4);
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
	}
}
