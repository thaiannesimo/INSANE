package br.ufmg.dees.insane.model.mesh.nodeGeneration;

import java.util.Date;
import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.computationalGeometry.triangulation.ConstrainedDelaunay;
import br.ufmg.dees.insane.geometry.computationalGeometry.triangulation.Delaunay;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.geometry.meshBoundary.VariableDistanceBoundary;
import br.ufmg.dees.insane.model.mesh.Mesh;

public class ConcentratedAsymmetricMesh extends Mesh {

	private HalfEdgeDataStructure newDataStructure = null;
	private HalfEdgeDataStructure originalDataStructure = null;
	private LinkedList<Edge> outerEdges = null;
	private double smoothLevel;
	private boolean exp;

	/**
	 * A constructor for this class.
	 * @param originalDataStructure The originalDataStructure to be set.
	 */
	public ConcentratedAsymmetricMesh(HalfEdgeDataStructure originalDataStructure, boolean exp, double smoothLevel) {
		super();
		this.newDataStructure = new HalfEdgeDataStructure();
		this.originalDataStructure = originalDataStructure;
		this.outerEdges = new LinkedList<Edge>();
		this.exp = exp;
		this.smoothLevel = smoothLevel;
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

		VariableDistanceBoundary boundary = new VariableDistanceBoundary(originalDataStructure, exp, smoothLevel);
		boundary.divideBoundary();

		double tEnd = new Date().getTime();
		double executionTime = (tEnd - tStart) / 1000.0;
		System.out.println("boundary: " + executionTime);

		tStart = new Date().getTime();

		VariableDistanceCavendish cavendish = new VariableDistanceCavendish(boundary);
		cavendish.fillNodes();
		cavendish.fillHEDS();

		//controller.setModel(cavendish.getNewDataStructure());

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

		double tol = boundary.getMinDist() * 0.000000001;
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
