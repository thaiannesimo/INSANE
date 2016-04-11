package br.ufmg.dees.insane.model.mesh.nodeGeneration;

import java.util.Date;
import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.computationalGeometry.triangulation.ConstrainedDelaunay;
import br.ufmg.dees.insane.geometry.computationalGeometry.triangulation.Delaunay;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.geometry.meshBoundary.Boundary;
import br.ufmg.dees.insane.model.mesh.Mesh;

public class GridBasedMesh extends Mesh {

	private HalfEdgeDataStructure newDataStructure = null;
	private HalfEdgeDataStructure originalDataStructure = null;
	private LinkedList<Edge> outerEdges = null;
	private double elementSize;
	private boolean hex;

	/**
	 * A constructor for this class.
	 * @param originalDataStructure The originalDataStructure to be set.
	 */
	public GridBasedMesh(HalfEdgeDataStructure originalDataStructure, double elementSize, boolean hex) {
		super();
		this.newDataStructure = new HalfEdgeDataStructure();
		this.originalDataStructure = originalDataStructure;
		this.outerEdges = new LinkedList<Edge>();
		this.elementSize = elementSize;
		this.hex = hex;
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

		SemiGrid nodes = new SemiGrid(elementSize, boundary, hex);
		nodes.fillNodes();
		nodes.fillHEDS();

		tEnd = new Date().getTime();
		executionTime = (tEnd - tStart) / 1000.0;
		System.out.println("cavendish: " + executionTime);

		tStart = new Date().getTime();

		LinkedList<Vertex> inverted = new LinkedList<Vertex>();

		int i = nodes.getNewDataStructure().getVerticesList().size() - 1;
		int half = (int) Math.round(i / 2.0);
		
		inverted.add(nodes.getNewDataStructure().getVerticesList().get(i));
		inverted.add(nodes.getNewDataStructure().getVerticesList().get(half));
		inverted.add(nodes.getNewDataStructure().getVerticesList().get(0));

		i += -1;
		
		do {
			if (i != half) {
				inverted.add(nodes.getNewDataStructure().getVerticesList().get(i));
			}
			i += -1;
		} while (i > 0);


		tEnd = new Date().getTime();
		executionTime = (tEnd - tStart) / 1000.0;
		System.out.println("invert: " + executionTime);

		tStart = new Date().getTime();

		double tol = elementSize * 0.000000001;
		ConstrainedDelaunay delaunay = new ConstrainedDelaunay(inverted);
		delaunay.setTolerance(tol);
		delaunay.compute();

		tEnd = new Date().getTime();
		executionTime = (tEnd - tStart) / 1000.0;
		System.out.println("delaunay: " + executionTime);

		tStart = new Date().getTime();

		delaunay.applyBoundaryRestrictions(boundary);
		newDataStructure = delaunay.fillHalfEdge();
	
		tEnd = new Date().getTime();
		executionTime = (tEnd - tStart) / 1000.0;
		System.out.println("remove: " + executionTime);


	}


}
