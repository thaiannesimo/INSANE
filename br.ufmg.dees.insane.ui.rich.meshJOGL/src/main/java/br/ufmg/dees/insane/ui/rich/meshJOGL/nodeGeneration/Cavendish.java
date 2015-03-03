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
	private LinkedList<IPoint3d> boundaryNodes = new LinkedList<IPoint3d>();
	private LinkedList<IPoint3d> nodes = new LinkedList<IPoint3d>();



	public Cavendish(double d, Boundary boundary) {
		super();
		this.d = d * percentageTol;
		this.boundaryNodes = boundary.getNewNodes();
//		for (int i = 0; i < boundary.getNewNodes().size(); i++) {
//			this.nodes.add((IPoint3d) boundary.getNewNodes().get(i).clone());
//		}
		for (int i = 0; i < boundary.getNewDataStructure().getVerticesList().size(); i++) {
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
		
//		System.out.println("");

//		System.out.println(xMin);
//		System.out.println(yMin);
//		System.out.println(xMax);
//		System.out.println(yMax);

		do {
			dy = yMin;
			do {
				int cont = 0;
				while (cont < attemptsTol) {
					double xAl = dx + (d * Math.random());
					double yAl = dy + (d * Math.random());
					IPoint3d candidate = new IPoint3d(xAl, yAl);
//					System.out.println("");
//					System.out.println("X " + dx + "    Y " + dy + "    attempt:" + cont);
//					System.out.println(candidate.getX());
//					System.out.println(candidate.getY());
					if (candidate.isPointInPolygon(boundaryNodes)) {
						boolean ok = true;

					for (int i = 0; i < nodes.size(); i++) {
						if (candidate.distance(nodes.get(i)) < d) {
							ok = false;
							//System.out.println("TOO CLOSE: " + nodes.get(i).distance(candidate));
							break;
						}
					}

					if (ok) {
							nodes.add(candidate);
							break;
							//System.out.println("ADDED");
						} else {
							//System.out.println("IS OUTSIDE");
						}
					}
					cont++;
				}
				dy += d / (Math.sqrt(2.0) * percentageTol);
			} while (dy < yMax);
			dx += d /(Math.sqrt(2.0) * percentageTol);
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
