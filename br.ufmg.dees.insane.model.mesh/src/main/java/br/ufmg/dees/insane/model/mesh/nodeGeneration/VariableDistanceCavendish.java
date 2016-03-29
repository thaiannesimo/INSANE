package br.ufmg.dees.insane.model.mesh.nodeGeneration;

import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.meshBoundary.VariableDistanceBoundary;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

public class VariableDistanceCavendish {

	private double d;
	private int attemptsTol = 3;
	private double tol;
	private HalfEdgeDataStructure newDataStructure;
	private VariableDistanceBoundary boundary;
	private LinkedList<IPoint3d> boundaryNodes = new LinkedList<IPoint3d>();
	private LinkedList<IPoint3d> nodes = new LinkedList<IPoint3d>();
	private LinkedList<Vertex> references = new LinkedList<Vertex>();
	private int initialNodeNumber;

	public VariableDistanceCavendish(VariableDistanceBoundary boundary) {
		super();
		this.tol = boundary.getTol();
		this.d = boundary.getMinDist() * tol;
		this.boundary = boundary;
		this.boundaryNodes = boundary.getBoundaryNodes();
		for (int i = 0; i < boundary.getReferences().size(); i++) {
			this.references.add(new Vertex("", boundary.getReferences().get(i).getCoords().clone()));
			this.references.getLast().setValues(boundary.getReferences().get(i).getValues());
		}
		initialNodeNumber = boundary.getNewDataStructure().getVerticesList().size();
		for (int i = 0; i < initialNodeNumber; i++) {
			this.nodes.add((IPoint3d) boundary.getNewDataStructure().getVerticesList().get(i).getCoords().clone());
		}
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
		return tol;
	}



	public void setPercentageTol(double percentageTol) {
		this.tol = percentageTol;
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

				double ndDx = boundary.getNodalDistance(new IPoint3d(dx, dy));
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
					
					double xAl = dx + (d * tol * Math.random() / 2.0);
					double yAl = dy + (d * tol * Math.random() / 2.0);
					IPoint3d candidate = new IPoint3d(xAl, yAl);
					double nd = boundary.getNodalDistance(candidate);
					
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
								if (candidate.distance(nodes.get(i)) < nd * tol) {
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
				
				//dy += ndDx * tol  / 2.0;
				dy += d / (Math.sqrt(2.0));
				
			} while (dy < yMax);
			
			//dx += dYMin * tol  / 2.0;
			dx += d / (Math.sqrt(2.0));
			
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
	
}
