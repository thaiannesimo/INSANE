package br.ufmg.dees.insane.geometry.meshBoundary;

import java.util.ArrayList;
import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Group;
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
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

public class VariableDistanceBoundary {

	private HalfEdgeDataStructure originalDataStructure;
	private HalfEdgeDataStructure newDataStructure;
	private LinkedList<IPoint3d> boundaryNodes = new LinkedList<IPoint3d>();
	private LinkedList<Hole> holes = new LinkedList<Hole>();
	private LinkedList<Vertex> references = new LinkedList<Vertex>();
	private double minDist;
	private double maxDist;
	private double tol = 0.7307;
	private double innerTol = 0.75;
	private double smoothLevel = 1.0;
	private boolean exp = false;
	//private IPoint3d pIni;
	//private IPoint3d pEnd;
	private double r;
	private double size;
	private double refRate;
	private boolean lineBased;
	private ArrayList<IPoint3d> line;


	public VariableDistanceBoundary(HalfEdgeDataStructure dataStructure, boolean exp, double smoothLevel ) {
		super();
		this.originalDataStructure = dataStructure;
		this.exp = exp;
		this.smoothLevel = smoothLevel;
		for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
			try {
				if (dataStructure.getVerticesList().get(i).getValues().containsKey("nodalDistance")) {
					references.add(dataStructure.getVerticesList().get(i));
				}
			} catch (Exception e) {
				// TODO: handle exception
			}
		}
		this.lineBased = false;
	}

	public VariableDistanceBoundary(HalfEdgeDataStructure dataStructure, ArrayList<IPoint3d> line, double r, double size, double refRate, double smoothLevel ) {
		super();
		this.originalDataStructure = dataStructure;
		this.exp = false;
		this.lineBased = true;
		this.line = line;
		this.r = r;
		this.size = size;
		this.refRate = refRate;
		this.smoothLevel = smoothLevel;	
	}



	public HalfEdgeDataStructure getOriginalDataStructure() {
		return originalDataStructure;
	}


	public void setOriginalDataStructure(HalfEdgeDataStructure dataStructure) {
		this.originalDataStructure = dataStructure;
	}


	public HalfEdgeDataStructure getNewDataStructure() {
		return newDataStructure;
	}


	public LinkedList<IPoint3d> getBoundaryNodes() {
		return boundaryNodes;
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

	public double getTol() {
		return tol;
	}

	public void setTol(double tol) {
		this.tol = tol;
	}

	public double getSmoothLevel() {
		return smoothLevel;
	}


	public void setSmoothLevel(double smoothLevel) {
		this.smoothLevel = smoothLevel;
	}


	public boolean isExp() {
		return exp;
	}


	public void setExp(boolean exp) {
		this.exp = exp;
	}



	public void divideBoundary(){

		double l;

		if (!lineBased) {

			minDist = (Double) references.get(0).getValue("nodalDistance");
			maxDist = (Double) references.get(0).getValue("nodalDistance");
			for (int i = 0; i < references.size(); i++) {
				if (minDist > (Double) references.get(i).getValue("nodalDistance")) {
					minDist = (Double) references.get(i).getValue("nodalDistance");
				}
				if (maxDist < (Double) references.get(i).getValue("nodalDistance")) {
					maxDist = (Double) references.get(i).getValue("nodalDistance");
				}
			}
			if (exp) {
				refineNodalDistances(100);
			}

			l = minDist / 20;

		} else {

			minDist = size * refRate;
			maxDist = size;
			l = minDist / 20;

		}

		if (originalDataStructure.getFacesList().getFirst().getLoopList().getFirst().getHalfEdgeList().get(0).getEdge().getShapeCurve() instanceof Circle) {

			Circle curve = (Circle) originalDataStructure.getFacesList().getFirst().getLoopList().getFirst().getHalfEdgeList().get(0).getEdge().getShapeCurve().clone();
			int np = (int) Math.round(curve.getRadius() * 2 * Math.PI / l);

			if (np < 3) {
				np = 3;
			}

			curve.setNParts(np);

			for (int k = 0; k < np; k++) {

				boolean add = false;

				if (boundaryNodes.isEmpty()) {					
					add = true;

				} else {

					double nd = getNodalDistance(curve.getDiscrete()[k]);

					if (!(curve.getDiscrete()[k].distance(boundaryNodes.getFirst()) < nd
							|| curve.getDiscrete()[k].distance(boundaryNodes.getLast()) < nd)) {
						add = true;
					}

				}				

				if (add) {
					boundaryNodes.add(curve.getDiscrete()[k]);
				}

			}

		} else {

			ArrayList<Edge> outerEdges = new ArrayList<Edge>();
			ArrayList<Edge> innerEdges = new ArrayList<Edge>();

			for (int i = 0; i < originalDataStructure.getFacesList().size(); i++) {				
				for (int j = 0; j < originalDataStructure.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().size(); j++) {

					Edge edgeAux = originalDataStructure.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().get(j).getEdge();

					boolean alreadyExists = false;	

					for (int e = 0; e < outerEdges.size(); e++) {
						if (edgeAux.isSimilarTo(outerEdges.get(e))) {
							edgeAux = outerEdges.get(e);
							alreadyExists = true;
						}
					}

					if (alreadyExists) {
						outerEdges.remove(edgeAux);
						innerEdges.add(edgeAux);
					} else {
						outerEdges.add(edgeAux);
					}

				}				
			}

			for (int i = 0; i < innerEdges.size(); i++) {

				Curve curve = innerEdges.get(i).getShapeCurve();

				if (curve == null) {
					curve = new LinearCurve(innerEdges.get(i).getVStart().getCoords(), innerEdges.get(i).getVEnd().getCoords());
				}

				double edgeLenght = innerEdges.get(i).getLength();

				int np = (int) Math.round(edgeLenght / l);

				if (np == 0) {
					np = 1;
				}
				curve.setNParts(np);		

				for (int k = 0; k <= np; k++) {

					IPoint3d candidate = new IPoint3d(curve.getDiscrete()[k]);
					double nd = getNodalDistance(candidate);

					boolean add = false;

					if (k == 0 || k == np) {
						add = true;
					}

					if (originalDataStructure.getVerticesList().isEmpty()) {
						add = true;
					} else {

						double lastDist = curve.getDiscrete()[i].distance(curve.getDiscrete()[np]);
						double auxDist;
						if (lastDist <= 2.0 * innerTol * innerTol * nd) {
							auxDist = nd * tol * innerTol;
						} else {
							auxDist = nd;
						}

						if (k == 0 || k == np) {

							add = true;		

						} else if (!(candidate.distance(curve.getDiscrete()[np]) < nd * innerTol * innerTol * tol
								|| candidate.distance(curve.getDiscrete()[0]) < nd  * innerTol * tol
								|| candidate.distance(originalDataStructure.getVerticesList().getLast().getCoords()) < auxDist * innerTol)) {

							add = true;
							
						} else {
							add = false;
						}							
					}

					if (add) {
						originalDataStructure.getVerticesList().add(new Vertex("", candidate));
					}

				}

			}

			ArrayList<Edge> outerEdgesInOrder = new ArrayList<Edge>();

			outerEdgesInOrder.add(outerEdges.get(0));
			outerEdges.remove(0);


			while (outerEdges.size() > 0) {


				for (int i = 0; i < outerEdges.size(); i++) {

					if (outerEdgesInOrder.get(outerEdgesInOrder.size() - 1).getVStart().isTheSame(outerEdges.get(i).getVStart())
							|| outerEdgesInOrder.get(outerEdgesInOrder.size() - 1).getVStart().isTheSame(outerEdges.get(i).getVEnd())
							|| outerEdgesInOrder.get(outerEdgesInOrder.size() - 1).getVEnd().isTheSame(outerEdges.get(i).getVStart())
							|| outerEdgesInOrder.get(outerEdgesInOrder.size() - 1).getVEnd().isTheSame(outerEdges.get(i).getVEnd())) {

						outerEdgesInOrder.add(outerEdges.get(i));
						outerEdges.remove(i);
						i += -1;

					}		

				}

			}


			LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
			heList = this.originalDataStructure.getHalfEdgesToFace(outerEdgesInOrder);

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

				try {
					if ((boolean) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getValue("isInnerEdge")) {
						np = 1;
					}
				} catch (Exception e) {
					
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

					} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof Group) {
						Group curve = (Group) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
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

					} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof Group) {
						Group curve = (Group) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
						curve.setNParts(np);
						curveList[i] = curve;

					} else {
						LinearCurve curve = new LinearCurve(pIni, pEnd);
						curve.setNParts(np);
						curve.setNParts(np);
						curveList[i] = curve;
					}

				}

				//int cont = 0;

				//				for (int k = 0; k <= np; k++) {
				//					
				//					IPoint3d candidate = new IPoint3d(curveList[i].getDiscrete()[k]);
				//					double nd = getNodalDistance(candidate);
				//					
				//					boolean add = false;
				//					
				//					if (k == 0 || k == np) {
				//						add = true;
				//					}
				//					
				//					if (boundaryNodes.isEmpty()) {
				//						add = true;
				//					} else {
				//						if (!(candidate.distance(boundaryNodes.getFirst()) < nd * percentageTol
				//								|| candidate.distance(boundaryNodes.getLast()) < nd * percentageTol)) {
				//							add = true;
				//						} else {
				//							add = false;
				//						}
				//					}
				//					
				//					for (int m = 0; m < cont - 1; m++) {
				//						if (candidate.distance(boundaryNodes.get(boundaryNodes.size() - m - 1)) < nd) {
				//							add = false;
				//							break;
				//						}
				//					}
				//					
				//					if (k != 0 && k != np) {
				//						for (int m = 0; m < originalDataStructure.getVerticesList().size(); m++) {
				//							if (candidate.distance(originalDataStructure.getVerticesList().get(m).getCoords()) < nd) {
				//								add = false;
				//								break;
				//							}
				//						}
				//					}



				for (int k = 0; k <= np; k++) {

					IPoint3d candidate = new IPoint3d(curveList[i].getDiscrete()[k]);
					double nd = getNodalDistance(candidate);

					boolean add = false;

					if (k == 0 || k == np) {
						add = true;
					}

					if (boundaryNodes.isEmpty()) {
						add = true;
					} else {

						double lastDist = curveList[i].getDiscrete()[k].distance(curveList[i].getDiscrete()[np]);
						double auxDist;
						if (lastDist <= 2.0 * innerTol * nd) {
							auxDist = nd * tol;
						} else {
							auxDist = nd;
						}

						if (k == 0 || k == np) {

							add = true;		

						} else if (!(candidate.distance(curveList[i].getDiscrete()[np]) < nd * innerTol * tol
								|| candidate.distance(curveList[i].getDiscrete()[0]) < nd * tol
								|| candidate.distance(boundaryNodes.getLast()) < auxDist)) {

							add = true;

							//							for (int j = 0; j < originalDataStructure.getVerticesList().size(); j++) {
							//								if (candidate.distance(originalDataStructure.getVerticesList().get(j).getCoords()) < nd * innerTol * tol) {
							//									add = false;
							//									break;
							//								}
							//							}

						} else {
							add = false;
						}							
					}

					if (add) {
						boundaryNodes.add(candidate);
						//cont++;
					}

				}

			}

		}

		newDataStructure = new HalfEdgeDataStructure();
		ConstructVertex opMV = new ConstructVertex(newDataStructure);
		for (int i = 0; i < boundaryNodes.size(); i++) {
			opMV.addVertex(boundaryNodes.get(i));
		}

		computeHoles(l);

		for (int i = 0; i < originalDataStructure.getVerticesList().size(); i++) {
			boolean add = true;
			if (originalDataStructure.getVerticesList().get(i).isCtrlVertex()) {
				add = false;
			}
			//			for (int j = 0; j < newDataStructure.getVerticesList().size(); j++) {
			//				if (originalDataStructure.getVerticesList().get(i).getCoords().distance(newDataStructure.getVerticesList().get(j).getCoords()) < innerTol * tol * getNodalDistance(newDataStructure.getVerticesList().get(j).getCoords())) {
			//					add = false;
			//					if (!add) {
			//						break;
			//					}
			//				}
			//			}
			if (add) {
				add = checkBoundary(originalDataStructure.getVerticesList().get(i).getCoords());
			}
			if (add) {
				newDataStructure.getVerticesList().add(i, originalDataStructure.getVerticesList().get(i));
			}
		}

		for (int i = 0; i < references.size(); i++) {
			boolean add = true;			
			for (int j = 0; j < newDataStructure.getVerticesList().size(); j++) {
				if (references.get(i).getCoords().distance(newDataStructure.getVerticesList().get(j).getCoords()) < innerTol * getNodalDistance(newDataStructure.getVerticesList().get(j).getCoords())) {
					add = false;
					if (!add) {
						break;
					}
				}
			}
			if (add) {
				add = checkBoundary(references.get(i).getCoords());
			}
			if (add) {
				newDataStructure.getVerticesList().add(i, originalDataStructure.getVerticesList().get(i));
			}
		}

	}

	public double getNodalDistance(IPoint3d candidate){

		double dist = 0.0;

		if (!lineBased) {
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
					dist += aux3 * Math.pow((aux1 / aux2), smoothLevel);
				}

			}

			if (dist < minDist) {
				dist = minDist;
			}
			if (dist > maxDist) {
				dist = maxDist;
			}

		} else {

			double d = getDistanceToReferenceLine(candidate);
			if (d > r) {
				dist = size;
			} else {
				dist = (size * Math.pow(d, smoothLevel) + size * refRate * Math.pow(r - d, smoothLevel)) / Math.pow(r, smoothLevel);
			}

			//System.out.println("d = " + d);


		}	

		//System.out.println("f = " + dist);

		return dist;
	}

	public void refineNodalDistances(int n) {
		for (int i = 0; i < references.size(); i++) {
			double aux = (Double) references.get(i).getValue("nodalDistance");
			references.get(i).setValue("originalNodalDistance", aux);
		}
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < references.size(); j++) {
				double oND = (Double) references.get(j).getValue("originalNodalDistance");
				double nD = (Double) references.get(j).getValue("nodalDistance");
				double rND =  getNodalDistance(references.get(j).getCoords());
				double nodalDistance = nD * oND / rND;
				references.get(j).setValue("nodalDistance", nodalDistance);
			}
		}
	}

	/**
	 * Computes and creates the holes.
	 * @param l The size of the edges of the new boundaries.
	 */
	private void computeHoles(double l) {

		for (int f = 0; f < originalDataStructure.getFacesList().size(); f++) {
			for (int h = 1; h < originalDataStructure.getFacesList().get(f).getLoopList().size(); h++) {

				ArrayList<Edge> edgeList = new ArrayList<Edge>();

				for (int t = 0; t < originalDataStructure.getFacesList().get(f).getLoopList().get(h).getHalfEdgeList().size(); t++) {
					edgeList.add(originalDataStructure.getFacesList().get(f).getLoopList().get(h).getHalfEdgeList().get(t).getEdge());
				}		

				if (originalDataStructure.getFacesList().get(f).getLoopList().get(h).getHalfEdgeList().get(0).getEdge().getShapeCurve() instanceof Circle) {

					Circle curve = (Circle) originalDataStructure.getFacesList().get(f).getLoopList().get(h).getHalfEdgeList().get(0).getEdge().getShapeCurve().clone();
					int np = (int) Math.round(curve.getRadius() * 2 * Math.PI / l);

					if (np < 3) {
						np = 3;
					}

					curve.setNParts(np);

					LinkedList<IPoint3d> pList = new LinkedList<IPoint3d>();

					for (int k = 0; k < np; k++) {

						boolean add = false;

						if (pList.isEmpty()) {					
							add = true;

						} else {

							double nd = getNodalDistance(curve.getDiscrete()[k]);

							if (!(curve.getDiscrete()[k].distance(pList.getFirst()) < nd * tol
									|| curve.getDiscrete()[k].distance(pList.getLast()) < nd)) {
								add = true;
							}

							if (add) {
								for (int j = 0; j < originalDataStructure.getVerticesList().size(); j++) {
									if (curve.getDiscrete()[k].distance(originalDataStructure.getVerticesList().get(j).getCoords()) < nd * innerTol * tol) {
										add = false;
										break;
									}
								}
							}
						}					

						if (add) {
							pList.add(curve.getDiscrete()[k]);
							newDataStructure.getVerticesList().add(new Vertex("", curve.getDiscrete()[k]));
						}


					}

					holes.add(new Hole(pList));
					newDataStructure.getVerticesList().add(new Vertex("", new IPoint3d(curve.getCenter().getX() + curve.getRadius() * 0.01, curve.getCenter().getY() + curve.getRadius() * 0.01)));

				} else {

					LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
					heList = this.originalDataStructure.getHalfEdgesToFace(edgeList);

					Loop loop = new Loop();
					loop.setHalfEdgeList(heList);

					LinkedList<IPoint3d> aux = new LinkedList<IPoint3d>();

					for (int j = 0; j < loop.getHalfEdgeList().size(); j++) {
						aux.add(loop.getHalfEdgeList().get(j).getVertex().getCoords());
					}

					holes.add(new Hole(aux));

					Face faceAux = new Face("", loop);			

					Curve[] curveList = new Curve[faceAux.getLoopList().getFirst().getHalfEdgeList().size()];
					for (int i = 0; i < faceAux.getLoopList().getFirst().getHalfEdgeList().size(); i++) {

						double edgeLenght = faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getLength();

						int np = (int) Math.round(edgeLenght / l);

						if (np == 0) {
							np = 1;
						}
						
						try {
							if ((boolean) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getValue("isInnerEdge")) {
								np = 1;
							}
						} catch (Exception e) {
							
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

							} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof Group) {
								Group curve = (Group) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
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

							} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof Group) {
								Group curve = (Group) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
								curve.setNParts(np);
								curveList[i] = curve;

							} else {
								LinearCurve curve = new LinearCurve(pIni, pEnd);
								curve.setNParts(np);
								curve.setNParts(np);
								curveList[i] = curve;
							}

						}


						//double lastDist = curveList[i].getDiscrete()[0].distance(curveList[i].getDiscrete()[np]);

						for (int k = 0; k <= np; k++) {

							IPoint3d candidate = new IPoint3d(curveList[i].getDiscrete()[k]);
							double nd = getNodalDistance(candidate);

							boolean add = false;

							double lastDist = curveList[i].getDiscrete()[i].distance(curveList[i].getDiscrete()[np]);
							double auxDist;
							if (lastDist <= 2.0 * innerTol * nd) {
								auxDist = nd * tol;
							} else {
								auxDist = nd;
							}

							if (k == 0 || k == np) {
								add = true;							
							} else if (!(candidate.distance(curveList[i].getDiscrete()[np]) < nd * innerTol * tol
									|| candidate.distance(curveList[i].getDiscrete()[0]) < nd * tol
									|| candidate.distance(newDataStructure.getVerticesList().getLast().getCoords()) < auxDist)) {

								add = true;

								//								for (int j = 0; j < originalDataStructure.getVerticesList().size(); j++) {
								//									if (candidate.distance(originalDataStructure.getVerticesList().get(j).getCoords()) < nd * innerTol * tol) {
								//										add = false;
								//										break;
								//									}
								//								}

							} else {
								add = false;
							}						

							//							for (int m = 0; m < cont; m++) {
							//								if (candidate.distance(newDataStructure.getVerticesList().get(newDataStructure.getVerticesList().size() - m - 1)) < nd * percentageTol) {
							//									add = false;
							//									break;
							//								}
							//							}
							//							if (k != 0 && k != np) {
							//								for (int m = 0; m < originalDataStructure.getVerticesList().size(); m++) {
							//									if (candidate.distance(originalDataStructure.getVerticesList().get(m).getCoords()) < nd * percentageTol) {
							//										add = false;
							//										break;
							//									}
							//								}
							//							}
							if (add) {
								newDataStructure.getVerticesList().add(new Vertex("", candidate));
								//cont++;
							}

						}
					}

				}

			}
		}


	}


	/**
	 * A method to check if a point is inside the boundary and outside the holes.
	 * @param p The point to be checked.
	 * @return true if the point is acceptable, false otherwise.
	 */
	public boolean checkBoundary(IPoint3d p) {

		boolean ok = p.isPointInPolygon(boundaryNodes);

		if (ok) {

			for (int i = 0; i < holes.size(); i++) {

				ok = holes.get(i).checkHole(p);

				if (!ok) {
					break;
				}

			}

		}

		return ok;
	}


	//	/**
	//	 * @param candidate The candidate
	//	 * @return the distance to the reference line
	//	 */
	//	public double getDistanceToReferenceLine(IPoint3d candidate) {
	//
	//		if (pEnd == null) {
	//
	//			return pIni.distance(candidate);
	//
	//		} else {
	//
	//			double d;
	//
	//			IVector vEnd = new IVector(pEnd);
	//			IVector vCand = new IVector(candidate);
	//			IVector vIniNeg = new IVector(pIni);
	//			vIniNeg.negate();
	//			IVector vEndNeg = new IVector(pEnd);
	//			vEndNeg.negate();
	//
	//			IVector aux1 = vEnd.add2(vIniNeg);
	//			IVector aux2 = vCand.add2(vIniNeg);
	//
	//			double cos1 = aux1.dot(aux2) / (aux1.norm() * aux2.norm());
	//
	//			aux1.negate();
	//			aux2 = vCand.add2(vEndNeg);
	//
	//			double cos2 = aux1.dot(aux2) / (aux1.norm() * aux2.norm());
	//
	//			//			System.out.println("\n\ncos1 = " + cos1);
	//			//			System.out.println("cos2 = " + cos2);
	//
	//			if (cos1 < 0) {
	//				d = candidate.distance(pIni);
	//			} else if (cos2 < 0) {
	//				d = candidate.distance(pEnd);
	//			} else {
	//				IVector aux3 = aux2.cross(aux1);
	//				d = Math.sqrt(aux3.normSquared() / aux1.normSquared());
	//			}
	//
	//			return d;
	//		}
	//
	//	}

	/**
	 * @param candidate The candidate
	 * @return the distance to the reference line
	 */
	public double getDistanceToReferenceLine(IPoint3d candidate) {

		double d;

		if (line.size() == 1) {

			d = getDistanceToLine(candidate, line.get(0), null);

		} else {

			d = getDistanceToLine(candidate, line.get(0), line.get(1));

			for (int i = 0; i < line.size() - 1; i++) {
				double aux = getDistanceToLine(candidate, line.get(i), line.get(i+1));
				if (aux < d) {
					d = aux;
				}
			}

		}

		return d;
	}


	public double getDistanceToLine(IPoint3d candidate, IPoint3d p1, IPoint3d p2){

		if (p2 == null) {

			return p1.distance(candidate);

		} else {

			double d;

			IVector vEnd = new IVector(p2);
			IVector vCand = new IVector(candidate);
			IVector vIniNeg = new IVector(p1);
			vIniNeg.negate();
			IVector vEndNeg = new IVector(p2);
			vEndNeg.negate();

			IVector aux1 = vEnd.add2(vIniNeg);
			IVector aux2 = vCand.add2(vIniNeg);

			double cos1 = aux1.dot(aux2) / (aux1.norm() * aux2.norm());

			aux1.negate();
			aux2 = vCand.add2(vEndNeg);

			double cos2 = aux1.dot(aux2) / (aux1.norm() * aux2.norm());

			//			System.out.println("\n\ncos1 = " + cos1);
			//			System.out.println("cos2 = " + cos2);

			if (cos1 < 0) {
				d = candidate.distance(p1);
			} else if (cos2 < 0) {
				d = candidate.distance(p2);
			} else {
				IVector aux3 = aux2.cross(aux1);
				d = Math.sqrt(aux3.normSquared() / aux1.normSquared());
			}

			return d;
		}

	}



}
