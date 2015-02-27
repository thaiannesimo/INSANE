package br.ufmg.dees.insane.ui.rich.meshJOGL.nodeGeneration;

import java.util.HashMap;
import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.construction.ConstructVertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

public class VariableDistanceCavendish {

	private double d;
	private int attemptsTol = 3;
	private double percentageTol = 0.8;
	private HalfEdgeDataStructure newDataStructure;
	private HalfEdgeDataStructure dataStructure;
	private LinkedList<IPoint3d> boundary = new LinkedList<IPoint3d>();
	private LinkedList<IPoint3d> nodes = new LinkedList<IPoint3d>();
	private LinkedList<Vertex> references = new LinkedList<Vertex>();	

	public VariableDistanceCavendish(VariableDistanceBoundary boundary) {
		super();
		this.d = boundary.getMinDist();
		this.boundary = boundary.getNewNodes();
		for (int i = 0; i < boundary.getReferences().size(); i++) {
			this.references.add(new Vertex("", boundary.getReferences().get(i).getCoords().clone()));
			this.references.getLast().setValues(boundary.getReferences().get(i).getValues());
		}
		for (int i = 0; i < boundary.getNewNodes().size(); i++) {
			this.nodes.add((IPoint3d) boundary.getNewNodes().get(i).clone());
		}
		this.dataStructure = boundary.getDataStructure();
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

		//		references = new LinkedList<Vertex>();
		//		
		//		Vertex v1 = new Vertex("", new IPoint3d(0.0, 0.0, 0.0));
		//		Vertex v2 = new Vertex("", new IPoint3d(10.0, 0.0, 0.0));
		//		Vertex v3 = new Vertex("", new IPoint3d(0.0, 10.0, 0.0));
		//		Vertex v4 = new Vertex("", new IPoint3d(-10.0, 0.0, 0.0));
		//		Vertex v5 = new Vertex("", new IPoint3d(0.0, -10.0, 0.0));
		//		v1.setValue("nodalDistance", 0.1);
		//		v2.setValue("nodalDistance", 1.0);
		//		v3.setValue("nodalDistance", 1.0);
		//		v4.setValue("nodalDistance", 1.0);
		//		v5.setValue("nodalDistance", 1.0);
		//		references.add(v1);
		//		references.add(v2);
		//		references.add(v3);
		//		references.add(v4);
		//		references.add(v5);
		
		for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
			boolean add = true;
			if (dataStructure.getVerticesList().get(i).isCtrlVertex()) {
				add = false;
			}
			for (int j = 0; j < nodes.size(); j++) {
				if (dataStructure.getVerticesList().get(i).getCoords().distance(nodes.get(j)) < 0.000000000001) {
					add = false;
					if (!add) {
						break;
					}
				}
			}
			if (add) {
				nodes.add(dataStructure.getVerticesList().get(i).getCoords());
			}
		}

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
					System.out.println("");
					System.out.println("X " + dx + "    Y " + dy + "    attempt:" + cont);
					System.out.println(candidate.getX());
					System.out.println(candidate.getY());
					double nd = getNodalDistance(candidate);
					boolean ok = true;
					for (int i = 0; i < nodes.size(); i++) {
						if (candidate.distance(nodes.get(i)) < nd * percentageTol) {
							ok = false;
							System.out.println("TOO CLOSE: " + nodes.get(i).distance(candidate));
							break;
						}
					}

					if (ok) {
						if (candidate.isPointInPolygon(boundary)) {
							nodes.add(candidate);
							System.out.println("ADDED");
							break;
						} else {
							System.out.println("IS OUTSIDE");
						}
					}
					cont++;
				}
				dy += d / Math.sqrt(2.0);
			} while (dy < yMax);
			dx += d / Math.sqrt(2.0);
			//dx += getNodalDistance(new IPoint3d(dx, dy)) / Math.sqrt(2.0);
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
		double totalDist = 0.0;
		for (int i = 0; i < references.size(); i++) {
			double aux = (Double) references.get(i).getValue("nodalDistance");
			dist += (aux * Math.sqrt(Math.exp((-1) * candidate.distance(references.get(i).getCoords()))));
			totalDist += (1 * Math.sqrt(Math.exp((-1) * candidate.distance(references.get(i).getCoords()))));
		}


		//		double distx = 0.0;
		//		for (int i = 0; i < references.size(); i++) {
		//			double aux1x = 1.0;
		//			double aux2x = 1.0;
		//			for (int j = 0; j < references.size(); j++) {
		//				if (i != j) {
		//					aux1x = aux1x * (candidate.getX() - references.get(j).getCoords().getX());
		//					aux2x = aux2x * (references.get(i).getCoords().getX() - references.get(j).getCoords().getX());
		//				}
		//			}
		//			double aux3x = (Double) references.get(i).getValue("nodalDistance");
		//			distx += (aux3x * aux1x / aux2x);
		//		}
		//		
		//		double disty = 0.0;
		//		for (int i = 0; i < references.size(); i++) {
		//			double aux1y = 1.0;
		//			double aux2y = 1.0;
		//			for (int j = 0; j < references.size(); j++) {
		//				if (i != j) {
		//					aux1y = aux1y * (candidate.getY() - references.get(j).getCoords().getY());
		//					aux2y = aux2y * (references.get(i).getCoords().getY() - references.get(j).getCoords().getY());
		//				}
		//			}
		//			double aux3y = (Double) references.get(i).getValue("nodalDistance");
		//			disty += (aux3y * aux1y / aux2y);
		//		}
		//		dist = (distx + disty) / 2;		

		return dist / totalDist;
	}

}
