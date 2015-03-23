package br.ufmg.dees.insane.ui.rich.meshJOGL.nodeGeneration;

import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.construction.ConstructVertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

public class Cavendish {

	private double d;
	private int attemptsTol = 5;
	private double percentageTol = 0.8;
	private HalfEdgeDataStructure newDataStructure;
	private LinkedList<IPoint3d> boundary = new LinkedList<IPoint3d>();
	private LinkedList<IPoint3d> nodes = new LinkedList<IPoint3d>();
	private int initialNodeNumber;


	public Cavendish(double d, Boundary boundary) {
		super();
		this.d = d * percentageTol;
		this.boundary = boundary.getNewNodes();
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
		return boundary;
	}



	public void setBoundary(LinkedList<IPoint3d> boundary) {
		this.boundary = boundary;
	}



	public LinkedList<IPoint3d> getNodes() {
		return nodes;
	}



	public void setNodes(LinkedList<IPoint3d> nodes) {
		this.nodes = nodes;
	}



	public void fillNodes() {

		double xMin = boundary.get(0).getX();
		double xMax = boundary.get(0).getX();
		double yMin = boundary.get(0).getY();
		double yMax = boundary.get(0).getY();

		for (int i = 0; i < boundary.size(); i++) {
			if (boundary.get(i).getX() < xMin) {
				xMin = boundary.get(i).getX();
			}
			if (boundary.get(i).getX() > xMax) {
				xMax = boundary.get(i).getX();
			}
			if (boundary.get(i).getY() < yMin) {
				yMin = boundary.get(i).getY();
			}
			if (boundary.get(i).getY() > yMax) {
				yMax = boundary.get(i).getY();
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

					if (candidate.isPointInPolygon(boundary)) {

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
					}

					attempts++;

				}

				dy += d * percentageTol / (Math.sqrt(2.0));

			} while (dy < yMax);

			dx += d * percentageTol / (Math.sqrt(2.0));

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
