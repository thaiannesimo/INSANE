package br.ufmg.dees.insane.model.mesh.nodeGeneration;

import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.meshBoundary.Boundary;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

public class Cavendish {

	private double d;
	private int attemptsTol = 3;
	private double tol = 0.7307;
	private HalfEdgeDataStructure newDataStructure;
	private Boundary boundary;
	private LinkedList<IPoint3d> boundaryNodes = new LinkedList<IPoint3d>();
	private LinkedList<IPoint3d> nodes = new LinkedList<IPoint3d>();
	private int initialNodeNumber;


	public Cavendish(double d, Boundary boundary) {
		super();
		this.d = d * tol;
		this.boundary = boundary;
		this.boundaryNodes = boundary.getBoundaryNodes();
		//		for (int i = 0; i < boundary.getNewNodes().size(); i++) {
		//			this.nodes.add((IPoint3d) boundary.getNewNodes().get(i).clone());
		//		}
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

		int last = 0;		
		int last2 = 0;		
		int cont = 0;

		do {

			last2 = last;
			last = cont;
			cont = 0;
			dy = yMin;

			do {

				int attempts = 0;

				while (attempts < attemptsTol) {

					double xAl = dx + (d * Math.random() / (Math.sqrt(2.0)));
					double yAl = dy + (d * Math.random() / (Math.sqrt(2.0)));
					IPoint3d candidate = new IPoint3d(xAl, yAl);

					if (boundary.checkBoundary(candidate)) {

						boolean ok = true;

						for (int i = 0; i < initialNodeNumber; i++) {
							if (candidate.distance(nodes.get(i)) < d) {
								ok = false;
								break;
							}
						}

						if (ok) {
							if (candidate.distance(nodes.getLast()) < d) {
								ok = false;
							}
						}

						if (ok) {
							for (int i = nodes.size() - last - last2 - cont - 1; i < nodes.size() - cont; i++) {
								if (candidate.distance(nodes.get(i)) < d) {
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
						
					} else {
						
						break;
						
					}

					attempts++;

				}

				dy += d / (Math.sqrt(2.0));

			} while (dy < yMax);

			dx += d / (Math.sqrt(2.0));

		} while (dx < xMax);

	}



	/**
	 * @return .
	 */
	 public HalfEdgeDataStructure fillHEDS() {
		 newDataStructure = new HalfEdgeDataStructure();
		 ConstructVertex opMV = new ConstructVertex(newDataStructure);
		 for (int i = 0; i < nodes.size(); i++) {
			 opMV.addVertex(nodes.get(i));
		 }		
		 return newDataStructure;
	 }

}
