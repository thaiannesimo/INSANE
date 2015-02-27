package br.ufmg.dees.insane.ui.rich.meshJOGL.nodeGeneration;

import java.util.ArrayList;
import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.construction.ConstructVertex;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.L3Curve;
import br.ufmg.dees.insane.util.geometry.L4Curve;
import br.ufmg.dees.insane.util.geometry.LinearCurve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

public class Boundary {

	private HalfEdgeDataStructure dataStructure;
	private Face initial;
	//private double[] elementEdgeSizeOnNode;
	private HalfEdgeDataStructure newDataStructure;
	private LinkedList<IPoint3d> newNodes = new LinkedList<IPoint3d>();

	public Boundary(Face initial, HalfEdgeDataStructure dataStructure) {
		super();
		this.initial = initial;
		this.dataStructure = dataStructure;
	}



	public HalfEdgeDataStructure getDataStructure() {
		return dataStructure;
	}



	public void setDataStructure(HalfEdgeDataStructure dataStructure) {
		this.dataStructure = dataStructure;
	}



	public Face getInitial() {
		return initial;
	}



	public void setInitial(Face initial) {
		this.initial = initial;
	}



	public HalfEdgeDataStructure getNewDataStructure() {
		return newDataStructure;
	}



	public LinkedList<IPoint3d> getNewNodes() {
		return newNodes;
	}



	public void divideBoundary(double l){

		ArrayList<Edge> edgeList = new ArrayList<Edge>();

		for (int t = 0; t < initial.getLoopList().getFirst().getHalfEdgeList().size(); t++) {
			edgeList.add(initial.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge());
		}

		if (initial.getLoopList().getFirst().getHalfEdgeList().get(0).getEdge().getShapeCurve() instanceof Circle) {

			Circle curve = (Circle) initial.getLoopList().getFirst().getHalfEdgeList().get(0).getEdge().getShapeCurve().clone();
			int np = (int) Math.round(curve.getRadius() * 2 * Math.PI / l);

			if (np < 3) {
				np = 3;
			}
			curve.setNParts(np);
			for (int k = 0; k < np; k++) {
				boolean add = false;
				if (newNodes.isEmpty()) {
					add = true;
				} else {
					if (!(curve.getDiscrete()[k].distance(newNodes.getFirst()) < 0.000000000001
							|| curve.getDiscrete()[k].distance(newNodes.getLast()) < 0.000000000001)) {
						add = true;
					}
				}
				if (add) {
					newNodes.add(curve.getDiscrete()[k]);
				}
			}
		} else {



			LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
			heList = this.dataStructure.getHalfEdgesToFace(edgeList);

			Loop loop = new Loop();
			loop.setHalfEdgeList(heList);

			Face faceAux = new Face("", loop);

			for (int i = 0; i < faceAux.getLoopList().size(); i++) {
				Curve[] curveList = new Curve[faceAux.getLoopList().get(i).getHalfEdgeList().size()];			
				for (int j = 0; j < faceAux.getLoopList().get(i).getHalfEdgeList().size(); j++) {

					double edgeLenght = faceAux.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getLength();

					int np = (int) Math.round(edgeLenght / l);

					if (np == 0) {
						np = 1;
					}



					IPoint3d pIni = faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getVStart().getCoords();
					IPoint3d pEnd = faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getVEnd().getCoords();

					try {
						faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().setNParts(1);
						pIni = faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getShapeCurve().getDiscrete()[0];
						pEnd = faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getShapeCurve().getDiscrete()[1];
					} catch (Exception e) {
						// TODO: handle exception
					}

					Vertex vAux1Start = new Vertex();
					Vertex vAux1End = new Vertex();
					vAux1Start.setCoords(pIni);
					vAux1End.setCoords(pEnd);

					boolean invert;

					if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getVertex().isTheSame(vAux1Start)) {
						invert = false;
					} else {
						invert = true;
					}

					if (invert) {
						if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getShapeCurve() instanceof L4Curve) {
							L4Curve curve = (L4Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getShapeCurve().clone();
							curve.invert();
							curve.setNParts(np);
							curveList[j] = curve;

						} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getShapeCurve() instanceof L3Curve) {
							L3Curve curve = (L3Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getShapeCurve().clone();
							curve.invert();
							curve.setNParts(np);
							curveList[j] = curve;

						} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getShapeCurve() instanceof CubicCurve) {
							CubicCurve curve = (CubicCurve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getShapeCurve().clone();
							curve.invert();
							curve.setNParts(np);
							curveList[j] = curve;

						} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getShapeCurve() instanceof QuadraticCurve) {
							QuadraticCurve curve = (QuadraticCurve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getShapeCurve().clone();
							curve.invert();
							curve.setNParts(np);
							curveList[j] = curve;

						} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getShapeCurve() instanceof Arc) {
							Arc curve = (Arc) faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getShapeCurve().clone();
							curve.invert();
							curve.setNParts(np);
							curveList[j] = curve;

						} else {
							LinearCurve curve = new LinearCurve(pIni, pEnd);
							curve.invert();
							curve.setNParts(np);
							curveList[j] = curve;
						}

					} else {

						if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getShapeCurve() instanceof L4Curve) {
							L4Curve curve = (L4Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getShapeCurve().clone();
							curve.setNParts(np);
							curveList[j] = curve;

						} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getShapeCurve() instanceof L3Curve) {
							L3Curve curve = (L3Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getShapeCurve().clone();
							curve.setNParts(np);
							curveList[j] = curve;

						} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getShapeCurve() instanceof CubicCurve) {
							CubicCurve curve = (CubicCurve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getShapeCurve().clone();
							curve.setNParts(np);
							curveList[j] = curve;

						} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getShapeCurve() instanceof QuadraticCurve) {
							QuadraticCurve curve = (QuadraticCurve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getShapeCurve().clone();
							curve.setNParts(np);
							curveList[j] = curve;

						} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getShapeCurve() instanceof Arc) {
							Arc curve = (Arc) faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge().getShapeCurve().clone();
							curve.setNParts(np);
							curveList[j] = curve;

						} else {
							LinearCurve curve = new LinearCurve(pIni, pEnd);
							curve.setNParts(np);
							curve.setNParts(np);
							curveList[j] = curve;
						}

					}

					for (int k = 0; k <= np; k++) {
						boolean add = false;
						if (newNodes.isEmpty()) {
							add = true;
						} else {
							if (!(curveList[j].getDiscrete()[k].distance(newNodes.getFirst()) < 0.000000000001
									|| curveList[j].getDiscrete()[k].distance(newNodes.getLast()) < 0.000000000001)) {
								add = true;
							}
						}
						if (add) {
							newNodes.add(curveList[j].getDiscrete()[k]);
						}
					}

				}

				//				Curve[] curveList = new Curve[1];
				//				
				//				if (initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getShapeCurve() instanceof L4Curve) {
				//					L4Curve curve = (L4Curve) initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getShapeCurve().clone();
				//					curveList[0] = curve;
				//
				//				} else if (initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getShapeCurve() instanceof L3Curve) {
				//					L3Curve curve = (L3Curve) initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getShapeCurve().clone();
				//					curveList[0] = curve;
				//
				//				} else if (initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getShapeCurve() instanceof CubicCurve) {
				//					CubicCurve curve = (CubicCurve) initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getShapeCurve().clone();
				//					curveList[0] = curve;
				//
				//				} else if (initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getShapeCurve() instanceof QuadraticCurve) {
				//					QuadraticCurve curve = (QuadraticCurve) initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getShapeCurve().clone();
				//					curveList[0] = curve;
				//
				//				} else if (initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getShapeCurve() instanceof Arc) {
				//					Arc curve = (Arc) initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getShapeCurve().clone();
				//					curveList[0] = curve;
				//
				//				} else {
				//					IPoint3d pIni = initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getVStart().getCoords();
				//					IPoint3d pEnd = initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getVEnd().getCoords();
				//					LinearCurve curve = new LinearCurve(pIni, pEnd);
				//					curveList[0] = curve;
				//				}
				//				
				//				curveList[0].setNParts(np);
				//				
				//				boolean invert;
				//				if (newNodes.isEmpty()) {
				//					invert = false;
				//				}else {
				//					invert = !newNodes.getLast().equals(curveList[0].getDiscrete()[0]);
				//				}			
				//				
				//				if (!invert) {
				//					for (int k = 0; k <= np; k++) {
				//						if (!newNodes.contains(curveList[0].getDiscrete()[k])) {
				//							newNodes.add(curveList[0].getDiscrete()[k]);
				//						}
				//					}
				//				} else {
				//					for (int k = np; k <= 0;) {
				//						if (!newNodes.contains(curveList[0].getDiscrete()[k])) {
				//							newNodes.add(curveList[0].getDiscrete()[k]);
				//						}
				//						k = k - 1;
				//					}
				//				}
			}
		}
		
		newDataStructure = new HalfEdgeDataStructure();
		ConstructVertex opMV = new ConstructVertex(newDataStructure);
		for (int i = 0; i < newNodes.size(); i++) {
			opMV.addVertex(newNodes.get(i));
		}
		
		for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
			boolean add = true;
			if (dataStructure.getVerticesList().get(i).isCtrlVertex()) {
				add = false;
			}
			for (int j = 0; j < newDataStructure.getVerticesList().size(); j++) {
				if (dataStructure.getVerticesList().get(i).isTheSame(newDataStructure.getVerticesList().get(j))) {
					add = false;
					if (add == false) {
						break;
					}
				}
			}
			if (add) {
				newDataStructure.getVerticesList().add(i, dataStructure.getVerticesList().get(i));
			}
		}
	}


	public HalfEdgeDataStructure getNewBoundary() {
		return newDataStructure;
	}


}
