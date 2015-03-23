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
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.L3Curve;
import br.ufmg.dees.insane.util.geometry.L4Curve;
import br.ufmg.dees.insane.util.geometry.LinearCurve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

public class VariableDistanceBoundary {

	private HalfEdgeDataStructure dataStructure;
	private Face initial;
	//private double[] elementEdgeSizeOnNode;
	private HalfEdgeDataStructure newDataStructure;
	private LinkedList<IPoint3d> newNodes = new LinkedList<IPoint3d>();
	private LinkedList<Vertex> references = new LinkedList<Vertex>();
	private double minDist;
	private double maxDist;
	private double percentageTol = 0.8;
	private boolean exp;

	public VariableDistanceBoundary(Face initial, HalfEdgeDataStructure dataStructure, boolean exp) {
		super();
		this.initial = initial;
		this.dataStructure = dataStructure;
		this.exp = exp;
		for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
			try {
				if (dataStructure.getVerticesList().get(i).getValues().containsKey("nodalDistance")) {
					references.add(dataStructure.getVerticesList().get(i));
				}
			} catch (Exception e) {
				// TODO: handle exception
			}
		}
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


	public double getMaxDist() {
		return maxDist;
	}
	
	public double getMinDist() {
		return minDist;
	}	


	public LinkedList<Vertex> getReferences() {
		return references;
	}



	public boolean isExp() {
		return exp;
	}



	public void setExp(boolean exp) {
		this.exp = exp;
	}



	public void divideBoundary(){

		if (exp) {
			refineNodalDistances(100);
		}

		double l = getNodalDistance(references.get(0).getCoords());
		double maxL = getNodalDistance(references.get(0).getCoords());
		for (int i = 0; i < references.size(); i++) {
			if (l > getNodalDistance(references.get(i).getCoords())) {
				l = getNodalDistance(references.get(i).getCoords());
			}
			if (maxL < getNodalDistance(references.get(i).getCoords())) {
				maxL = getNodalDistance(references.get(i).getCoords());
			}
		}
		minDist = l;
		maxDist = maxL;
		
		l = l / 10;

		ArrayList<Edge> edgeList = new ArrayList<Edge>();

		for (int t = 0; t < initial.getLoopList().getFirst().getHalfEdgeList().size(); t++) {
			edgeList.add(initial.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge());
		}
		
		LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
		heList = this.dataStructure.getHalfEdgesToFace(edgeList);

		Loop loop = new Loop();
		loop.setHalfEdgeList(heList);

		Face faceAux = new Face("", loop);		

		Curve[] curveList = new Curve[faceAux.getLoopList().getFirst().getHalfEdgeList().size()];

		for (int i = 0; i < faceAux.getLoopList().getFirst().getHalfEdgeList().size(); i++) {

			double edgeLenght = faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getLength();

			int np = (int) Math.round(edgeLenght / l);

			if (np == 0) {
				np = 1;
			}

			IPoint3d pIni = faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getVStart().getCoords();
			IPoint3d pEnd = faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getVEnd().getCoords();

			try {
				faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().setNParts(1);
				pIni = faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().getDiscrete()[0];
				pEnd = faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().getDiscrete()[1];
			} catch (Exception e) {
				// TODO: handle exception
			}

			Vertex vAux1Start = new Vertex();
			Vertex vAux1End = new Vertex();
			vAux1Start.setCoords(pIni);
			vAux1End.setCoords(pEnd);

			boolean invert;

			if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getVertex().isTheSame(vAux1Start)) {
				invert = false;
			} else {
				invert = true;
			}

			if (invert) {
				if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof L4Curve) {
					L4Curve curve = (L4Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
					curve.invert();
					curve.setNParts(np);
					curveList[i] = curve;

				} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof L3Curve) {
					L3Curve curve = (L3Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
					curve.invert();
					curve.setNParts(np);
					curveList[i] = curve;

				} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof CubicCurve) {
					CubicCurve curve = (CubicCurve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
					curve.invert();
					curve.setNParts(np);
					curveList[i] = curve;

				} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof QuadraticCurve) {
					QuadraticCurve curve = (QuadraticCurve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
					curve.invert();
					curve.setNParts(np);
					curveList[i] = curve;

				} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof Arc) {
					Arc curve = (Arc) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
					curve.invert();
					curve.setNParts(np);
					curveList[i] = curve;

				} else {
					LinearCurve curve = new LinearCurve(pIni, pEnd);
					curve.invert();
					curve.setNParts(np);
					curveList[i] = curve;
				}

			} else {

				if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof L4Curve) {
					L4Curve curve = (L4Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
					curve.setNParts(np);
					curveList[i] = curve;

				} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof L3Curve) {
					L3Curve curve = (L3Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
					curve.setNParts(np);
					curveList[i] = curve;

				} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof CubicCurve) {
					CubicCurve curve = (CubicCurve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
					curve.setNParts(np);
					curveList[i] = curve;

				} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof QuadraticCurve) {
					QuadraticCurve curve = (QuadraticCurve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
					curve.setNParts(np);
					curveList[i] = curve;

				} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof Arc) {
					Arc curve = (Arc) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
					curve.setNParts(np);
					curveList[i] = curve;

				} else {
					LinearCurve curve = new LinearCurve(pIni, pEnd);
					curve.setNParts(np);
					curve.setNParts(np);
					curveList[i] = curve;
				}

			}

			int cont = 0;
			for (int k = 0; k <= np; k++) {
				IPoint3d candidate = new IPoint3d(curveList[i].getDiscrete()[k]);
				boolean add = false;
				if (k == 0 || k == np) {
					add = true;
				}
				if (newNodes.isEmpty()) {
					add = true;
				} else {
					if (!(candidate.distance(newNodes.getFirst()) < 0.000000000001
							|| candidate.distance(newNodes.getLast()) < 0.000000000001)) {
						add = true;
					} else {
						add = false;
					}
				}
				double nd = getNodalDistance(candidate);
				for (int m = 0; m < cont; m++) {
					if (candidate.distance(newNodes.get(newNodes.size() - m - 1)) < nd * 0.8) {
						add = false;
						break;
					}
				}
				if (k != 0 && k != np) {
					for (int m = 0; m < dataStructure.getVerticesList().size(); m++) {
						if (candidate.distance(dataStructure.getVerticesList().get(m).getCoords()) < nd) {
							add = false;
							break;
						}
					}
				}
				if (add) {
					newNodes.add(candidate);
					cont++;
				}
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
					if (!add) {
						break;
					}
				}
			}
			if (add) {
				newDataStructure.getVerticesList().add(i, dataStructure.getVerticesList().get(i));
			}

		}
	}

	public double getNodalDistance(IPoint3d candidate) {

		double dist = 0.0;

		if (exp) {

			double totalDist = 0.0;
			for (int i = 0; i < references.size(); i++) {
				double aux = (Double) references.get(i).getValue("nodalDistance");
				dist += (aux * Math.sqrt(Math.exp((-1) * candidate.distance(references.get(i).getCoords()))));
				totalDist += (1 * Math.sqrt(Math.exp((-1) * candidate.distance(references.get(i).getCoords()))));
			}
			dist = dist / totalDist;

		} else {

			for (int i = 0; i < references.size(); i++) {
				double aux1 = 1.0;
				double aux2 = 1.0;
				for (int j = 0; j < references.size(); j++) {
					if (i != j) {
						aux1 = aux1 * (candidate.distance(references.get(j).getCoords()));
						aux2 = aux2 * (references.get(i).getCoords().distance(references.get(j).getCoords()));
					}
				}
				double aux3 = (Double) references.get(i).getValue("nodalDistance");
				dist += (aux3 * aux1 / aux2);
			}
		}

		return dist;
	}

	public void refineNodalDistances(int n) {
		for (int i = 0; i < references.size(); i++) {
			double aux = (Double) references.get(i).getValue("nodalDistance");
			references.get(i).setValue("originalNodalDistance", aux);
			//			System.out.println(i + "     " + aux);
		}
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < references.size(); j++) {
				double oND = (Double) references.get(j).getValue("originalNodalDistance");
				double nD = (Double) references.get(j).getValue("nodalDistance");
				double rND =  getNodalDistance(references.get(j).getCoords());
				double nodalDistance = nD * oND / rND;
				//				System.out.println(j + "      " + i + "     " + oND);
				//				System.out.println(nD);
				//				System.out.println(rND);
				//				System.out.println(nodalDistance);
				//				System.out.println("");
				references.get(j).setValue("nodalDistance", nodalDistance);
			}
		}
	}

}
