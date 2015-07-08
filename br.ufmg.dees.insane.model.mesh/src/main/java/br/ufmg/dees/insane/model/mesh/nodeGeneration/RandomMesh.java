package br.ufmg.dees.insane.model.mesh.nodeGeneration;

import java.util.Date;
import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.computationalGeometry.triangulation.Delaunay;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.mesh.Mesh;

public class RandomMesh extends Mesh {
	
	private HalfEdgeDataStructure newDataStructure = null;
	private HalfEdgeDataStructure originalDataStructure = null;
	private LinkedList<Edge> outerEdges = null;
	private double elementSize;

	/**
	 * A constructor for this class.
	 * @param originalDataStructure The originalDataStructure to be set.
	 */
	public RandomMesh(HalfEdgeDataStructure originalDataStructure, double elementSize) {
		this.newDataStructure = new HalfEdgeDataStructure();
		this.originalDataStructure = originalDataStructure;
		this.outerEdges = new LinkedList<Edge>();
		this.elementSize = elementSize;
	}
	
	
	/**
	 * @return originalDataStructure
	 */
	public HalfEdgeDataStructure getOriginalDataStructure() {
		return originalDataStructure;
	}

	/**
	 * @return newDataStructure
	 */
	public HalfEdgeDataStructure getNewDataStructure() {
		return newDataStructure;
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
	 * A method to generate the mesh.
	 */
	public void generateMesh() {

		double tStart = new Date().getTime();		
		
		Boundary boundary = new Boundary(originalDataStructure);
		boundary.divideBoundary(elementSize);

		double tEnd = new Date().getTime();
		double executionTime = (tEnd - tStart) / 1000.0;
		System.out.println("boundary: " + executionTime);

		tStart = new Date().getTime();

		Cavendish cavendish = new Cavendish(elementSize, boundary);
		cavendish.fillNodes();
		cavendish.fillHEDS();

		tEnd = new Date().getTime();
		executionTime = (tEnd - tStart) / 1000.0;
		System.out.println("cavendish: " + executionTime);

		tStart = new Date().getTime();

		LinkedList<Vertex> inverted = new LinkedList<Vertex>();

		int i = cavendish.getNewDataStructure().getVerticesList().size() - 1;
		do {
			inverted.add(cavendish.getNewDataStructure().getVerticesList().get(i));
			i += -1;
		} while (i >= 0);


		tEnd = new Date().getTime();
		executionTime = (tEnd - tStart) / 1000.0;
		System.out.println("invert: " + executionTime);

		tStart = new Date().getTime();

		double tol = elementSize * 0.000000001;
		Delaunay delaunay = new Delaunay(inverted);
		delaunay.setTolerance(tol);
		delaunay.compute();

		tEnd = new Date().getTime();
		executionTime = (tEnd - tStart) / 1000.0;
		System.out.println("delaunay: " + executionTime);

		tStart = new Date().getTime();

		for (int j = 0; j < delaunay.getTris().size(); j++) {
			if (!boundary.checkBoundary(delaunay.getTriBaricenter(j))) {
				delaunay.getTris().remove(j);
				j--;
			}
		}

		newDataStructure = delaunay.fillHalfEdge();
		
		tEnd = new Date().getTime();
		executionTime = (tEnd - tStart) / 1000.0;
		System.out.println("remove: " + executionTime);	
	
}


}
