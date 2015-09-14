package br.ufmg.dees.insane.model.mesh.refinement;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.computationalGeometry.triangulation.Delaunay;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.mesh.nodeGeneration.ConcentratedAsymmetricMesh;
import br.ufmg.dees.insane.model.mesh.nodeGeneration.VariableDistanceBoundary;
import br.ufmg.dees.insane.model.mesh.nodeGeneration.VariableDistanceCavendish;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

public class LineBasedRefinement {

	private IPoint3d pIni;
	private IPoint3d pEnd;
	private double range;
	private double rate;
	private double size;
	private double smoothLevel;
	private HalfEdgeDataStructure originalMesh;
	private HalfEdgeDataStructure newMesh;
	private HalfEdgeDataStructure domain;
	private HalfEdgeDataStructure newDataStructure;
	private ArrayList<Edge> outerEdges;
	private ArrayList<Edge> localOuterEdges;
	private ArrayList<Edge> innerEdges;
	private ArrayList<IPoint3d> localBoundary;
	private ArrayList<IPoint3d> TESTE;



	public LineBasedRefinement (HalfEdgeDataStructure originalMesh, IPoint3d ini, IPoint3d end, double range, double rate, double smoothLevel) {
		super();
		this.originalMesh = originalMesh;
		this.pIni = ini;
		this.pEnd = end;
		this.range = range;
		this.rate = rate;
		this.smoothLevel = smoothLevel;	
	}

	public LineBasedRefinement (HalfEdgeDataStructure originalMesh, ArrayList<IPoint3d> TESTE, double range, double rate, double smoothLevel) {
		super();
		this.originalMesh = originalMesh;
		this.TESTE = TESTE;
		this.range = range;
		this.rate = rate;
		this.smoothLevel = smoothLevel;	
	}


	public IPoint3d getPIni() {
		return pIni;
	}

	public IPoint3d getPEnd() {
		return pEnd;
	}

	public double getRange() {
		return range;
	}

	public double getRate() {
		return rate;
	}

	public HalfEdgeDataStructure getOriginalMesh() {
		return originalMesh;
	}

	public HalfEdgeDataStructure getNewDataStructure() {
		return newDataStructure;
	}

	public HalfEdgeDataStructure getNewMesh() {
		return newMesh;
	}

	public HalfEdgeDataStructure getDomain() {
		return domain;
	}

	private void defineDomain(){

		HalfEdgeDataStructure aux = new HalfEdgeDataStructure();

		for (int i = 0; i < originalMesh.getFacesList().size(); i++) {

			boolean add = false;

			for (int j = 0; j < originalMesh.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().size(); j++) {

				if (getDistanceToReferenceLineTESTE(originalMesh.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().get(j).getVertex().getCoords()) <= range) {					
					add = true;
					break;
				}

			}

			if (add) {
				aux.addFace(originalMesh.getFacesList().get(i));
				for (int j = 0; j < originalMesh.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().size(); j++) {
					aux.addEdge(originalMesh.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().get(j).getEdge());
					aux.addVertex(originalMesh.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().get(j).getVertex());
				}
			}

		}

		outerEdges = new ArrayList<Edge>();
		innerEdges = new ArrayList<Edge>();

		ArrayList<Edge> outerEdgesAux = new ArrayList<Edge>();


		for (int i = 0; i < aux.getFacesList().size(); i++) {				
			for (int j = 0; j < aux.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().size(); j++) {

				Edge edgeAux = aux.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().get(j).getEdge();

				boolean alreadyExists = false;

				for (int e = 0; e < outerEdges.size(); e++) {
					if (edgeAux.isSimilarTo(outerEdges.get(e))) {
						edgeAux = outerEdges.get(e);
						alreadyExists = true;
						break;
					}
				}

				if (alreadyExists) {
					outerEdges.remove(edgeAux);
					outerEdgesAux.remove(edgeAux);
					innerEdges.add(edgeAux);
				} else {
					outerEdges.add(edgeAux);
					outerEdgesAux.add(edgeAux);
				}

			}				
		}		

		ArrayList<Edge> outerEdgesInOrder = new ArrayList<Edge>();

		outerEdgesInOrder.add(outerEdgesAux.get(0));
		outerEdgesAux.remove(0);

		while (outerEdgesAux.size() > 0) {


			for (int i = 0; i < outerEdgesAux.size(); i++) {

				if (outerEdgesInOrder.get(outerEdgesInOrder.size() - 1).getVStart().isTheSame(outerEdgesAux.get(i).getVStart())
						|| outerEdgesInOrder.get(outerEdgesInOrder.size() - 1).getVStart().isTheSame(outerEdgesAux.get(i).getVEnd())
						|| outerEdgesInOrder.get(outerEdgesInOrder.size() - 1).getVEnd().isTheSame(outerEdgesAux.get(i).getVStart())
						|| outerEdgesInOrder.get(outerEdgesInOrder.size() - 1).getVEnd().isTheSame(outerEdgesAux.get(i).getVEnd())) {

					outerEdgesInOrder.add(outerEdgesAux.get(i));
					outerEdgesAux.remove(i);
					i += -1;

				}		

			}

		}

		size = 0.0;		
		for (int i = 0; i < outerEdgesInOrder.size(); i++) {
			size += outerEdgesInOrder.get(i).getLength();
		}		
		double n = (double) outerEdgesInOrder.size();		
		size = size / n;

		LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
		heList = this.originalMesh.getHalfEdgesToFace(outerEdgesInOrder);

		Loop loop = new Loop();
		loop.setHalfEdgeList(heList);

		Face faceAux = new Face("", loop);

		domain = new HalfEdgeDataStructure();
		domain.addFace(faceAux);
		for (int j = 0; j < faceAux.getLoopList().getFirst().getHalfEdgeList().size(); j++) {
			domain.addEdge(faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge());
			domain.addVertex(faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getVertex());
		}

	}



	public void refineMesh() {

		System.out.println("range: " + range);
		double tStart = new Date().getTime();

		defineDomain();
		
		System.out.println("size: " + size);
		
		double tEnd = new Date().getTime();
		double executionTime = (tEnd - tStart) / 1000.0;
		System.out.println("defineDomain: " + executionTime);

		tStart = new Date().getTime();	

		//VariableDistanceBoundary boundary = new VariableDistanceBoundary(domain, pIni, pEnd, range, size, rate, smoothLevel);
		VariableDistanceBoundary boundary = new VariableDistanceBoundary(domain, TESTE, range, size, rate, smoothLevel);
		boundary.divideBoundary();		

		tEnd = new Date().getTime();
		executionTime = (tEnd - tStart) / 1000.0;
		System.out.println("boundary: " + executionTime);

		tStart = new Date().getTime();

		VariableDistanceCavendish cavendish = new VariableDistanceCavendish(boundary);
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

		double tol = boundary.getMinDist() * 0.000000001;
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

		newMesh = delaunay.fillHalfEdge();

		tEnd = new Date().getTime();
		executionTime = (tEnd - tStart) / 1000.0;
		System.out.println("remove: " + executionTime);
		
		tStart = new Date().getTime();

		fitBack();
		
		tEnd = new Date().getTime();
		executionTime = (tEnd - tStart) / 1000.0;
		System.out.println("fitBack: " + executionTime);

	}


	public void fitBack() {

		localOuterEdges = new ArrayList<Edge>();

		localBoundary = new ArrayList<IPoint3d>();

		for (int i = 0; i < domain.getFacesList().getFirst().getLoopList().getFirst().getHalfEdgeList().size(); i++) {			
			localBoundary.add(domain.getFacesList().getFirst().getLoopList().getFirst().getHalfEdgeList().get(i).getVertex().getCoords());
		}

		newDataStructure = new HalfEdgeDataStructure();

		for (int i = 0; i < newMesh.getFacesList().size(); i++) {			

			Face face = newMesh.getFacesList().get(i);
			addFace3(face);

		}

		for (int i = 0; i < originalMesh.getFacesList().size(); i++) {	

			Face face = originalMesh.getFacesList().get(i);

			if (face.getLoopList().getFirst().getHalfEdgeList().size() == 3) {

				Vertex v1 = face.getLoopList().getFirst().getHalfEdgeList().get(0).getVertex();
				Vertex v2 = face.getLoopList().getFirst().getHalfEdgeList().get(1).getVertex();
				Vertex v3 = face.getLoopList().getFirst().getHalfEdgeList().get(2).getVertex();

				double x = (v1.getCoords().getX() + v2.getCoords().getX() + v3.getCoords().getX()) / 3.0;
				double y = (v1.getCoords().getY() + v2.getCoords().getY() + v3.getCoords().getY()) / 3.0;
				double z = (v1.getCoords().getZ() + v2.getCoords().getZ() + v3.getCoords().getZ()) / 3.0;			

				IPoint3d baricenter = new IPoint3d(x, y, z);

				if (!baricenter.isPointInPolygon(localBoundary)) {

					addFace3(face);
				}
			}

			if (face.getLoopList().getFirst().getHalfEdgeList().size() == 4) {

				Vertex v1 = face.getLoopList().getFirst().getHalfEdgeList().get(0).getVertex();
				Vertex v2 = face.getLoopList().getFirst().getHalfEdgeList().get(1).getVertex();
				Vertex v3 = face.getLoopList().getFirst().getHalfEdgeList().get(2).getVertex();
				Vertex v4 = face.getLoopList().getFirst().getHalfEdgeList().get(3).getVertex();

				double x = (v1.getCoords().getX() + v2.getCoords().getX() + v3.getCoords().getX() + v4.getCoords().getX()) / 4.0;
				double y = (v1.getCoords().getY() + v2.getCoords().getY() + v3.getCoords().getY() + v4.getCoords().getY()) / 4.0;
				double z = (v1.getCoords().getZ() + v2.getCoords().getZ() + v3.getCoords().getZ() + v4.getCoords().getZ()) / 4.0;		

				IPoint3d baricenter = new IPoint3d(x, y, z);

				if (!baricenter.isPointInPolygon(localBoundary)) {

					addFace4(face);

				}

			}

		}

	}


	private void addFace3 (Face face){

		Vertex v1 = face.getLoopList().getFirst().getHalfEdgeList().get(0).getVertex();
		Vertex v2 = face.getLoopList().getFirst().getHalfEdgeList().get(1).getVertex();
		Vertex v3 = face.getLoopList().getFirst().getHalfEdgeList().get(2).getVertex();

		boolean alreadyExists1 = false;
		boolean alreadyExists2 = false;
		boolean alreadyExists3 = false;

		for (int j = 0; j < localOuterEdges.size(); j++) {
			if (v1.isTheSame(localOuterEdges.get(j).getVStart())) {
				v1 = localOuterEdges.get(j).getVStart();
				alreadyExists1 = true;
			} else if (v1.isTheSame(localOuterEdges.get(j).getVEnd())) {
				v1 = localOuterEdges.get(j).getVEnd();
				alreadyExists1 = true;
			}
		}	
		for (int j = 0; j < localOuterEdges.size(); j++) {
			if (v2.isTheSame(localOuterEdges.get(j).getVStart())) {
				v2 = localOuterEdges.get(j).getVStart();
				alreadyExists2 = true;
			} else if (v2.isTheSame(localOuterEdges.get(j).getVEnd())) {
				v2 = localOuterEdges.get(j).getVEnd();
				alreadyExists2 = true;
			}
		}	
		for (int j = 0; j < localOuterEdges.size(); j++) {
			if (v3.isTheSame(localOuterEdges.get(j).getVStart())) {
				v3 = localOuterEdges.get(j).getVStart();
				alreadyExists3 = true;
			} else if (v3.isTheSame(localOuterEdges.get(j).getVEnd())) {
				v3 = localOuterEdges.get(j).getVEnd();
				alreadyExists3 = true;
			}
		}

		if (!alreadyExists1) {
			newDataStructure.getVerticesList().add(v1);
		}
		if (!alreadyExists2) {
			newDataStructure.getVerticesList().add(v2);
		}
		if (!alreadyExists3) {
			newDataStructure.getVerticesList().add(v3);
		}

		Edge newEdge1 = new Edge(v1, v2);
		Edge newEdge2 = new Edge(v2, v3);
		Edge newEdge3 = new Edge(v3, v1);

		alreadyExists1 = false;
		alreadyExists2 = false;
		alreadyExists3 = false;			

		for (int e = 0; e < localOuterEdges.size(); e++) {

			if (newEdge1.isSimilarTo(localOuterEdges.get(e))) {
				newEdge1 = localOuterEdges.get(e);
				alreadyExists1 = true;
			}
			if (newEdge2.isSimilarTo(localOuterEdges.get(e))) {
				newEdge2 = localOuterEdges.get(e);
				alreadyExists2 = true;
			}
			if (newEdge3.isSimilarTo(localOuterEdges.get(e))) {
				newEdge3 = localOuterEdges.get(e);
				alreadyExists3 = true;
			}

		}

		if (!alreadyExists1) {
			newDataStructure.getEdgesList().add(newEdge1);
			localOuterEdges.add(newEdge1);
		}

		if (!alreadyExists2) {
			newDataStructure.getEdgesList().add(newEdge2);
			localOuterEdges.add(newEdge2);
		}

		if (!alreadyExists3) {
			newDataStructure.getEdgesList().add(newEdge3);
			localOuterEdges.add(newEdge3);
		}

		if (alreadyExists1) {
			localOuterEdges.remove(newEdge1);
		}

		if (alreadyExists2) {
			localOuterEdges.remove(newEdge2);
		}

		if (alreadyExists3) {
			localOuterEdges.remove(newEdge3);
		}

		ArrayList<Edge> aux = new ArrayList<Edge>();

		aux.add(newEdge1);
		aux.add(newEdge2);
		aux.add(newEdge3);

		LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
		heList = newDataStructure.getHalfEdgesToFace(aux);

		Loop loopAux = new Loop("" + newDataStructure.getFacesList().size());
		loopAux.setHalfEdgeList(heList);

		heList.get(0).setLoop(loopAux);
		heList.get(1).setLoop(loopAux);
		heList.get(2).setLoop(loopAux);

		Face faceAux = new Face("" + newDataStructure.getFacesList().size(), loopAux);
		loopAux.setFace(faceAux);

		newDataStructure.addFace(faceAux);
	}

	private void addFace4 (Face face){

		Vertex v1 = face.getLoopList().getFirst().getHalfEdgeList().get(0).getVertex();
		Vertex v2 = face.getLoopList().getFirst().getHalfEdgeList().get(1).getVertex();
		Vertex v3 = face.getLoopList().getFirst().getHalfEdgeList().get(2).getVertex();
		Vertex v4 = face.getLoopList().getFirst().getHalfEdgeList().get(3).getVertex();

		boolean alreadyExists1 = false;
		boolean alreadyExists2 = false;
		boolean alreadyExists3 = false;
		boolean alreadyExists4 = false;

		for (int j = 0; j < localOuterEdges.size(); j++) {
			if (v1.isTheSame(localOuterEdges.get(j).getVStart())) {
				v1 = localOuterEdges.get(j).getVStart();
				alreadyExists1 = true;
			} else if (v1.isTheSame(localOuterEdges.get(j).getVEnd())) {
				v1 = localOuterEdges.get(j).getVEnd();
				alreadyExists1 = true;
			}
		}	
		for (int j = 0; j < localOuterEdges.size(); j++) {
			if (v2.isTheSame(localOuterEdges.get(j).getVStart())) {
				v2 = localOuterEdges.get(j).getVStart();
				alreadyExists2 = true;
			} else if (v2.isTheSame(localOuterEdges.get(j).getVEnd())) {
				v2 = localOuterEdges.get(j).getVEnd();
				alreadyExists2 = true;
			}
		}	
		for (int j = 0; j < localOuterEdges.size(); j++) {
			if (v3.isTheSame(localOuterEdges.get(j).getVStart())) {
				v3 = localOuterEdges.get(j).getVStart();
				alreadyExists3 = true;
			} else if (v3.isTheSame(localOuterEdges.get(j).getVEnd())) {
				v3 = localOuterEdges.get(j).getVEnd();
				alreadyExists3 = true;
			}
		}
		for (int j = 0; j < localOuterEdges.size(); j++) {
			if (v4.isTheSame(localOuterEdges.get(j).getVStart())) {
				v4 = localOuterEdges.get(j).getVStart();
				alreadyExists4 = true;
			} else if (v4.isTheSame(localOuterEdges.get(j).getVEnd())) {
				v4 = localOuterEdges.get(j).getVEnd();
				alreadyExists4 = true;
			}
		}

		if (!alreadyExists1) {
			newDataStructure.getVerticesList().add(v1);
		}
		if (!alreadyExists2) {
			newDataStructure.getVerticesList().add(v2);
		}
		if (!alreadyExists3) {
			newDataStructure.getVerticesList().add(v3);
		}
		if (!alreadyExists4) {
			newDataStructure.getVerticesList().add(v4);
		}

		Edge newEdge1 = new Edge(v1, v2);
		Edge newEdge2 = new Edge(v2, v3);
		Edge newEdge3 = new Edge(v3, v4);
		Edge newEdge4 = new Edge(v4, v1);

		alreadyExists1 = false;
		alreadyExists2 = false;
		alreadyExists3 = false;			
		alreadyExists4 = false;			

		for (int e = 0; e < localOuterEdges.size(); e++) {

			if (newEdge1.isSimilarTo(localOuterEdges.get(e))) {
				newEdge1 = localOuterEdges.get(e);
				alreadyExists1 = true;
			}
			if (newEdge2.isSimilarTo(localOuterEdges.get(e))) {
				newEdge2 = localOuterEdges.get(e);
				alreadyExists2 = true;
			}
			if (newEdge3.isSimilarTo(localOuterEdges.get(e))) {
				newEdge3 = localOuterEdges.get(e);
				alreadyExists3 = true;
			}
			if (newEdge4.isSimilarTo(localOuterEdges.get(e))) {
				newEdge4 = localOuterEdges.get(e);
				alreadyExists4 = true;
			}

		}

		if (!alreadyExists1) {
			newDataStructure.getEdgesList().add(newEdge1);
			localOuterEdges.add(newEdge1);
		}

		if (!alreadyExists2) {
			newDataStructure.getEdgesList().add(newEdge2);
			localOuterEdges.add(newEdge2);
		}

		if (!alreadyExists3) {
			newDataStructure.getEdgesList().add(newEdge3);
			localOuterEdges.add(newEdge3);
		}

		if (!alreadyExists4) {
			newDataStructure.getEdgesList().add(newEdge4);
			localOuterEdges.add(newEdge4);
		}

		if (alreadyExists1) {
			localOuterEdges.remove(newEdge1);
		}

		if (alreadyExists2) {
			localOuterEdges.remove(newEdge2);
		}

		if (alreadyExists3) {
			localOuterEdges.remove(newEdge3);
		}

		if (alreadyExists4) {
			localOuterEdges.remove(newEdge4);
		}

		ArrayList<Edge> aux = new ArrayList<Edge>();

		aux.add(newEdge1);
		aux.add(newEdge2);
		aux.add(newEdge3);
		aux.add(newEdge4);

		LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
		heList = newDataStructure.getHalfEdgesToFace(aux);

		Loop loopAux = new Loop("" + newDataStructure.getFacesList().size());
		loopAux.setHalfEdgeList(heList);

		heList.get(0).setLoop(loopAux);
		heList.get(1).setLoop(loopAux);
		heList.get(2).setLoop(loopAux);
		heList.get(3).setLoop(loopAux);

		Face faceAux = new Face("" + newDataStructure.getFacesList().size(), loopAux);
		loopAux.setFace(faceAux);

		newDataStructure.addFace(faceAux);

	}

	//	public double getNodalDistance(IPoint3d candidate){
	//		double d = getDistanceToReferenceLine(candidate);
	//		if (d >= range) {
	//			return range;
	//		} else {
	//			double dist = (size * Math.pow(d, smoothLevel));
	//			return dist;
	//		}
	//	}

	public double getDistanceToReferenceLine(IPoint3d candidate){

		if (pEnd == null) {

			return pIni.distance(candidate);

		} else {

			double d;

			IVector vEnd = new IVector(pEnd);
			IVector vCand = new IVector(candidate);
			IVector vIniNeg = new IVector(pIni);
			vIniNeg.negate();
			IVector vEndNeg = new IVector(pEnd);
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
				d = candidate.distance(pIni);
			} else if (cos2 < 0) {
				d = candidate.distance(pEnd);
			} else {
				IVector aux3 = aux2.cross(aux1);
				d = Math.sqrt(aux3.normSquared() / aux1.normSquared());
			}

			return d;
		}

	}

	public double getDistanceToReferenceLineTESTE(IPoint3d candidate){

		double d;

		if (TESTE.size() == 1) {

			d = getDistanceToLine(candidate, TESTE.get(0), null);

		} else {

			d = getDistanceToLine(candidate, TESTE.get(0), TESTE.get(1));

			for (int i = 0; i < TESTE.size() - 1; i++) {
				double aux = getDistanceToLine(candidate, TESTE.get(i), TESTE.get(i+1));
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
