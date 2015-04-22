package br.ufmg.dees.insane.ui.rich.meshJOGL.nodeGeneration;

import java.util.HashMap;
import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.construction.ConstructVertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

public class VariableDistanceCavendish {

	private double d;
	private double minDist;
	private double maxDist;
	private int attemptsTol = 3;
	private double percentageTol = 0.8;
	private HalfEdgeDataStructure newDataStructure;
	private HalfEdgeDataStructure originalDataStructure;
	private VariableDistanceBoundary boundary;
	private LinkedList<IPoint3d> boundaryNodes = new LinkedList<IPoint3d>();
	private LinkedList<IPoint3d> nodes = new LinkedList<IPoint3d>();
	private LinkedList<Vertex> references = new LinkedList<Vertex>();
	private int initialNodeNumber;
	private double smoothLevel;
	private boolean exp;

	public VariableDistanceCavendish(VariableDistanceBoundary boundary) {
		super();
		this.d = boundary.getMinDist() * percentageTol;
		this.minDist = boundary.getMinDist();
		this.maxDist = boundary.getMaxDist();
		this.boundary = boundary;
		this.boundaryNodes = boundary.getBoundaryNodes();
		this.smoothLevel = boundary.getSmoothLevel();
		this.exp = boundary.isExp();
		for (int i = 0; i < boundary.getReferences().size(); i++) {
			this.references.add(new Vertex("", boundary.getReferences().get(i).getCoords().clone()));
			this.references.getLast().setValues(boundary.getReferences().get(i).getValues());
		}
		initialNodeNumber = boundary.getNewDataStructure().getVerticesList().size();
		for (int i = 0; i < initialNodeNumber; i++) {
			this.nodes.add((IPoint3d) boundary.getNewDataStructure().getVerticesList().get(i).getCoords().clone());
		}
		this.originalDataStructure = boundary.getOriginalDataStructure();
		System.out.println(initialNodeNumber);
	}



	public double getD() {
		return d;
	}



	public void setD(double d) {
		this.d = d;
	}



	public int getAttemptsTol() {
		return attemptsTol;
	}



	public void setAttemptsTol(int attemptsTol) {
		this.attemptsTol = attemptsTol;
	}



	public double getPercentageTol() {
		return percentageTol;
	}



	public void setPercentageTol(double percentageTol) {
		this.percentageTol = percentageTol;
	}



	public HalfEdgeDataStructure getNewDataStructure() {
		return newDataStructure;
	}



	public void setNewDataStructure(HalfEdgeDataStructure newDataStructure) {
		this.newDataStructure = newDataStructure;
	}



	public LinkedList<IPoint3d> getBoundary() {
		return boundaryNodes;
	}



	public void setBoundary(LinkedList<IPoint3d> boundary) {
		this.boundaryNodes = boundary;
	}



	public LinkedList<IPoint3d> getNodes() {
		return nodes;
	}



	public void setNodes(LinkedList<IPoint3d> nodes) {
		this.nodes = nodes;
	}



	public void fillNodes() {

//		for (int i = 0; i < originalDataStructure.getVerticesList().size(); i++) {
//			boolean add = true;
//			if (originalDataStructure.getVerticesList().get(i).isCtrlVertex()) {
//				add = false;
//			}
//			for (int j = 0; j < nodes.size(); j++) {
//				if (originalDataStructure.getVerticesList().get(i).getCoords().distance(nodes.get(j)) < 0.000000000001) {
//					add = false;
//					if (!add) {
//						break;
//					}
//				}
//			}
//			if (add) {
//				nodes.add(originalDataStructure.getVerticesList().get(i).getCoords());
//			}
//		}

		double xMin = boundaryNodes.get(0).getX();
		double xMax = boundaryNodes.get(0).getX();
		double yMin = boundaryNodes.get(0).getY();
		double yMax = boundaryNodes.get(0).getY();

		for (int i = 0; i < boundaryNodes.size(); i++) {
			if (boundaryNodes.get(i).getX() < xMin) {
				xMin = boundaryNodes.get(i).getX();
			}
			if (boundaryNodes.get(i).getX() > xMax) {
				xMax = boundaryNodes.get(i).getX();
			}
			if (boundaryNodes.get(i).getY() < yMin) {
				yMin = boundaryNodes.get(i).getY();
			}
			if (boundaryNodes.get(i).getY() > yMax) {
				yMax = boundaryNodes.get(i).getY();
			}
		}

		double dx = xMin;
		double dy = yMin;

		LinkedList<Double[]> num = new LinkedList<Double[]>();
		int cont = 0;

		do {
			
			Double[] aux = new Double[2];				
			aux[0] = (double) cont;
			aux[1] = dx;
			num.add(aux);
			double dYMin = 0.0;
			
			cont = 0;
			dy = yMin;			
			
			do {				

				double ndDx = getNodalDistance(new IPoint3d(dx, dy));
				int back = 0;				

				if (!num.isEmpty()) {
					double dBack = 0.0;
					int it = 1;
					do {
						back += (int) (double) num.get(num.size() - it)[0];
						dBack = num.get(num.size() - it)[1];
						it += 1;
					} while (dBack > dx - ndDx && it <= num.size());
				}
				
				if (dy == yMin) {
					dYMin = ndDx;
				} else if (ndDx < dYMin) {
					dYMin = ndDx;
				}
				
				int attempts = 0;
				
				while (attempts < attemptsTol) {
					
					double xAl = dx + (d * percentageTol * Math.random() / 2.0);
					double yAl = dy + (d * percentageTol * Math.random() / 2.0);
					IPoint3d candidate = new IPoint3d(xAl, yAl);
					double nd = getNodalDistance(candidate);
					
					if (boundary.checkBoundary(candidate)) {
						
						boolean ok = true;
						
						for (int i = 0; i < initialNodeNumber; i++) {
							if (candidate.distance(nodes.get(i)) < nd) {
								ok = false;
								break;
							}
						}
						
						if (ok) {
							for (int i = nodes.size() - back - cont - 2; i < nodes.size(); i++) {
								if (candidate.distance(nodes.get(i)) < nd * percentageTol) {
									ok = false;
									break;
								}
							}
						}
						
						if (ok) {
							nodes.add(candidate);
							cont++;
							break;
						}
					}
					
					attempts++;
					
				}
				
				dy += ndDx * percentageTol  / 2.0;
				//dy += d * percentageTol / 2.0;
				
			} while (dy < yMax);
			
			dx += dYMin * percentageTol  / 2.0;
			//dx += d * percentageTol  / 2.0;
			
		} while (dx < xMax);
		
	}





	public HalfEdgeDataStructure fillHEDS() {
		newDataStructure = new HalfEdgeDataStructure();
		ConstructVertex opMV = new ConstructVertex(newDataStructure);
		for (int i = 0; i < nodes.size(); i++) {
			opMV.addVertex(nodes.get(i));
		}		
		return newDataStructure;
	}

	public double getNodalDistance(IPoint3d candidate){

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
				dist += aux3 * Math.pow((aux1 / aux2), smoothLevel);
			}
		}
		
		if (dist < minDist) {
			dist = minDist;
		}
		if (dist > maxDist) {
			dist = maxDist;
		}

		return dist;
	}

}
