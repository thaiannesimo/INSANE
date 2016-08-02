/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.model.mesh.refinement;

import java.util.ArrayList;
import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.mesh.nodeGeneration.ConcentratedAsymmetricMesh;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

public class PointBasedRefinement {

//	private IPoint3d center;
//	private double range;
//	private double rate;
//	private double size;
//	private double smoothLevel;
//	private boolean exp;
//	private HalfEdgeDataStructure originalMesh;
//	private HalfEdgeDataStructure newMesh;
//	private HalfEdgeDataStructure domain;
//	private HalfEdgeDataStructure newDataStructure;
//	private ArrayList<Edge> outerEdges;
//	private ArrayList<Edge> localOuterEdges;
//	private ArrayList<Edge> innerEdges;
//	private ArrayList<IPoint3d> localBoundary;
//
//
//	public PointBasedRefinement (HalfEdgeDataStructure originalMesh, IPoint3d center, double range, double rate, boolean exp, double smoothLevel) {
//		super();
//		this.originalMesh = originalMesh;
//		this.center = center;
//		this.range = range;
//		this.rate = rate;
//		this.exp = exp;
//		this.smoothLevel = smoothLevel;	
//
//	}
//
//
//
//	public IPoint3d getCenter() {
//		return center;
//	}
//
//	public double getRange() {
//		return range;
//	}
//
//	public double getRate() {
//		return rate;
//	}
//
//	public HalfEdgeDataStructure getOriginalMesh() {
//		return originalMesh;
//	}
//
//	public HalfEdgeDataStructure getNewDataStructure() {
//		return newDataStructure;
//	}
//
//	public HalfEdgeDataStructure getNewMesh() {
//		return newMesh;
//	}
//
//	public HalfEdgeDataStructure getDomain() {
//		return domain;
//	}
//
//	private void defineDomain(){
//
//		HalfEdgeDataStructure aux = new HalfEdgeDataStructure();
//
//		for (int i = 0; i < originalMesh.getFacesList().size(); i++) {
//
//			boolean add = false;
//
//			for (int j = 0; j < originalMesh.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().size(); j++) {
//
//				if (originalMesh.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().get(j).getVertex().getCoords().distance(center) < range) {					
//					add = true;
//					break;
//				}
//
//			}
//
//			if (add) {
//				aux.addFace(originalMesh.getFacesList().get(i));
//				for (int j = 0; j < originalMesh.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().size(); j++) {
//					aux.addEdge(originalMesh.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().get(j).getEdge());
//					aux.addVertex(originalMesh.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().get(j).getVertex());
//				}
//			}
//
//		}
//
//		outerEdges = new ArrayList<Edge>();
//		innerEdges = new ArrayList<Edge>();
//
//		ArrayList<Edge> outerEdgesAux = new ArrayList<Edge>();
//
//
//		for (int i = 0; i < aux.getFacesList().size(); i++) {				
//			for (int j = 0; j < aux.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().size(); j++) {
//
//				Edge edgeAux = aux.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().get(j).getEdge();
//
//				boolean alreadyExists = false;
//
//				for (int e = 0; e < outerEdges.size(); e++) {
//					if (edgeAux.isSimilarTo(outerEdges.get(e))) {
//						edgeAux = outerEdges.get(e);
//						alreadyExists = true;
//						break;
//					}
//				}
//
//				if (alreadyExists) {
//					outerEdges.remove(edgeAux);
//					outerEdgesAux.remove(edgeAux);
//					innerEdges.add(edgeAux);
//				} else {
//					outerEdges.add(edgeAux);
//					outerEdgesAux.add(edgeAux);
//				}
//
//			}				
//		}		
//
//		ArrayList<Edge> outerEdgesInOrder = new ArrayList<Edge>();
//
//		outerEdgesInOrder.add(outerEdgesAux.get(0));
//		outerEdgesAux.remove(0);
//
//		while (outerEdgesAux.size() > 0) {
//
//
//			for (int i = 0; i < outerEdgesAux.size(); i++) {
//
//				if (outerEdgesInOrder.get(outerEdgesInOrder.size() - 1).getVStart().isTheSame(outerEdgesAux.get(i).getVStart())
//						|| outerEdgesInOrder.get(outerEdgesInOrder.size() - 1).getVStart().isTheSame(outerEdgesAux.get(i).getVEnd())
//						|| outerEdgesInOrder.get(outerEdgesInOrder.size() - 1).getVEnd().isTheSame(outerEdgesAux.get(i).getVStart())
//						|| outerEdgesInOrder.get(outerEdgesInOrder.size() - 1).getVEnd().isTheSame(outerEdgesAux.get(i).getVEnd())) {
//
//					outerEdgesInOrder.add(outerEdgesAux.get(i));
//					outerEdgesAux.remove(i);
//					i += -1;					
//
//				}		
//
//			}
//
//		}		
//
//		LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
//		heList = this.originalMesh.getHalfEdgesToFace(outerEdgesInOrder);
//
//		Loop loop = new Loop();
//		loop.setHalfEdgeList(heList);
//
//		Face faceAux = new Face("", loop);
//
//		domain = new HalfEdgeDataStructure();
//		domain.addFace(faceAux);
//		for (int j = 0; j < faceAux.getLoopList().getFirst().getHalfEdgeList().size(); j++) {
//			domain.addEdge(faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge());
//			domain.addVertex(faceAux.getLoopList().getFirst().getHalfEdgeList().get(j).getVertex());
//		}
//
//	}
//
//	private void defineReferences() {
//
//		size = 0.0;
//
//		for (int i = 0; i < domain.getEdgesList().size(); i++) {
//			size += domain.getEdgesList().get(i).getLength();
//		}
//
//		size = (size / ((double) domain.getEdgesList().size()));		
//
//		Vertex v1 = new Vertex("", new IPoint3d(center.getX(), center.getY()));
//		v1.setValue("nodalDistance", rate * size);		
//		domain.getVerticesList().add(v1);
//		
//		Circle curve = new Circle(center, new IPoint3d(center.getX() + range, center.getY()));		
//		int n = (int) Math.round(2*Math.PI*range/size);
//		curve.setNParts(n);
//		
//		for (int i = 0; i < curve.getDiscrete().length; i++) {
//			Vertex v = new Vertex("", curve.getDiscrete()[i]);
//			v.setValue("nodalDistance", size);
//			domain.getVerticesList().add(v);
//		}
//
//	}
//
//
//	public void refineMesh() {
//
//		defineDomain();
//		defineReferences();
//
//		ConcentratedAsymmetricMesh cam = new ConcentratedAsymmetricMesh(domain, exp, smoothLevel);
//		cam.generateMesh();
//		newMesh = cam.getNewDataStructure();
//
//		fitBack();
//
//	}
//
//	public void fitBack() {
//
//		localOuterEdges = new ArrayList<Edge>();
//
//		localBoundary = new ArrayList<IPoint3d>();
//
//		for (int i = 0; i < domain.getFacesList().getFirst().getLoopList().getFirst().getHalfEdgeList().size(); i++) {			
//			localBoundary.add(domain.getFacesList().getFirst().getLoopList().getFirst().getHalfEdgeList().get(i).getVertex().getCoords());
//		}
//
//		newDataStructure = new HalfEdgeDataStructure();
//
//		for (int i = 0; i < newMesh.getFacesList().size(); i++) {			
//
//			Face face = newMesh.getFacesList().get(i);
//			addFace3(face);
//
//		}
//
//		for (int i = 0; i < originalMesh.getFacesList().size(); i++) {	
//
//			Face face = originalMesh.getFacesList().get(i);
//
//			if (face.getLoopList().getFirst().getHalfEdgeList().size() == 3) {
//
//				Vertex v1 = face.getLoopList().getFirst().getHalfEdgeList().get(0).getVertex();
//				Vertex v2 = face.getLoopList().getFirst().getHalfEdgeList().get(1).getVertex();
//				Vertex v3 = face.getLoopList().getFirst().getHalfEdgeList().get(2).getVertex();
//
//				double x = (v1.getCoords().getX() + v2.getCoords().getX() + v3.getCoords().getX()) / 3.0;
//				double y = (v1.getCoords().getY() + v2.getCoords().getY() + v3.getCoords().getY()) / 3.0;
//				double z = (v1.getCoords().getZ() + v2.getCoords().getZ() + v3.getCoords().getZ()) / 3.0;			
//
//				IPoint3d baricenter = new IPoint3d(x, y, z);
//
//				if (!baricenter.isPointInPolygon(localBoundary)) {
//
//					addFace3(face);
//				}
//			}
//			
//			if (face.getLoopList().getFirst().getHalfEdgeList().size() == 4) {
//
//				Vertex v1 = face.getLoopList().getFirst().getHalfEdgeList().get(0).getVertex();
//				Vertex v2 = face.getLoopList().getFirst().getHalfEdgeList().get(1).getVertex();
//				Vertex v3 = face.getLoopList().getFirst().getHalfEdgeList().get(2).getVertex();
//				Vertex v4 = face.getLoopList().getFirst().getHalfEdgeList().get(3).getVertex();
//
//				double x = (v1.getCoords().getX() + v2.getCoords().getX() + v3.getCoords().getX() + v4.getCoords().getX()) / 4.0;
//				double y = (v1.getCoords().getY() + v2.getCoords().getY() + v3.getCoords().getY() + v4.getCoords().getY()) / 4.0;
//				double z = (v1.getCoords().getZ() + v2.getCoords().getZ() + v3.getCoords().getZ() + v4.getCoords().getZ()) / 4.0;		
//
//				IPoint3d baricenter = new IPoint3d(x, y, z);
//
//				if (!baricenter.isPointInPolygon(localBoundary)) {
//
//					addFace4(face);
//				}
//			}
//
//
//
//
//		}		
//
//	}
//
//
//
//	//		ArrayList<Edge> localOuterEdges = new ArrayList<Edge>();
//	//
//	//		for (int i = 0; i < newMesh.getFacesList().size(); i++) {				
//	//			for (int j = 0; j < newMesh.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().size(); j++) {
//	//
//	//				Edge edgeAux = newMesh.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().get(j).getEdge();
//	//
//	//				boolean alreadyExists = false;
//	//
//	//				for (int e = 0; e < localOuterEdges.size(); e++) {
//	//					if (edgeAux.isSimilarTo(localOuterEdges.get(e))) {
//	//						edgeAux = localOuterEdges.get(e);
//	//						alreadyExists = true;
//	//						break;
//	//					}
//	//				}
//	//
//	//				if (alreadyExists) {
//	//					localOuterEdges.remove(edgeAux);
//	//				} else {
//	//					localOuterEdges.add(edgeAux);
//	//				}
//	//			}				
//	//		}
//	//
//	//		localBoundary = new ArrayList<IPoint3d>();
//	//
//	//		for (int i = 0; i < domain.getFacesList().getFirst().getLoopList().getFirst().getHalfEdgeList().size(); i++) {			
//	//			localBoundary.add(domain.getFacesList().getFirst().getLoopList().getFirst().getHalfEdgeList().get(i).getVertex().getCoords());
//	//		}
//	//
//	//		for (int i = 0; i < originalDataStructure.getFacesList().size(); i++) {
//	//
//	//			Face face = originalDataStructure.getFacesList().get(i);
//	//			double x = 0.0;
//	//			double y = 0.0;
//	//			int n = 0;
//	//
//	//			for (int j = 0; j < face.getLoopList().getFirst().getHalfEdgeList().size(); j++) {
//	//
//	//				x += face.getLoopList().getFirst().getHalfEdgeList().get(j).getVertex().getCoords().getX();
//	//				y += face.getLoopList().getFirst().getHalfEdgeList().get(j).getVertex().getCoords().getY();
//	//				n += 1;
//	//
//	//			}
//	//			
//	//			x = x / n;
//	//			y = y / n;
//	//			
//	//			IPoint3d baricenter = new IPoint3d(x, y);
//	//			
//	//			newDataStructure = newMesh;
//	//			
//	//			if (!baricenter.isPointInPolygon(localBoundary)) {
//	//				
//	//				for (int j = 0; j < face.getLoopList().getFirst().getHalfEdgeList().size(); j++) {
//	//					
//	//					for (int k = 0; k < localBoundary.size(); k++) {
//	//						Vertex v = new Vertex("", localBoundary.get(k));
//	//						if (face.getLoopList().getFirst().getHalfEdgeList().get(j).getVertex().isTheSame(v)) {
//	//							face.getLoopList().getFirst().getHalfEdgeList().get(j).setVertex(v);
//	//						}
//	//					}	
//	//					
//	//					
//	//				}
//	//				
//	//				newDataStructure.addFace(face);
//	//				
//	//				
//	//			}
//	//
//	//		}
//
//
//	private void addFace3 (Face face){
//
//		Vertex v1 = face.getLoopList().getFirst().getHalfEdgeList().get(0).getVertex();
//		Vertex v2 = face.getLoopList().getFirst().getHalfEdgeList().get(1).getVertex();
//		Vertex v3 = face.getLoopList().getFirst().getHalfEdgeList().get(2).getVertex();
//
//		boolean alreadyExists1 = false;
//		boolean alreadyExists2 = false;
//		boolean alreadyExists3 = false;
//
//		for (int j = 0; j < localOuterEdges.size(); j++) {
//			if (v1.isTheSame(localOuterEdges.get(j).getVStart())) {
//				v1 = localOuterEdges.get(j).getVStart();
//				alreadyExists1 = true;
//			} else if (v1.isTheSame(localOuterEdges.get(j).getVEnd())) {
//				v1 = localOuterEdges.get(j).getVEnd();
//				alreadyExists1 = true;
//			}
//		}	
//		for (int j = 0; j < localOuterEdges.size(); j++) {
//			if (v2.isTheSame(localOuterEdges.get(j).getVStart())) {
//				v2 = localOuterEdges.get(j).getVStart();
//				alreadyExists2 = true;
//			} else if (v2.isTheSame(localOuterEdges.get(j).getVEnd())) {
//				v2 = localOuterEdges.get(j).getVEnd();
//				alreadyExists2 = true;
//			}
//		}	
//		for (int j = 0; j < localOuterEdges.size(); j++) {
//			if (v3.isTheSame(localOuterEdges.get(j).getVStart())) {
//				v3 = localOuterEdges.get(j).getVStart();
//				alreadyExists3 = true;
//			} else if (v3.isTheSame(localOuterEdges.get(j).getVEnd())) {
//				v3 = localOuterEdges.get(j).getVEnd();
//				alreadyExists3 = true;
//			}
//		}
//
//		if (!alreadyExists1) {
//			newDataStructure.getVerticesList().add(v1);
//		}
//		if (!alreadyExists2) {
//			newDataStructure.getVerticesList().add(v2);
//		}
//		if (!alreadyExists3) {
//			newDataStructure.getVerticesList().add(v3);
//		}
//
//		Edge newEdge1 = new Edge(v1, v2);
//		Edge newEdge2 = new Edge(v2, v3);
//		Edge newEdge3 = new Edge(v3, v1);
//
//		alreadyExists1 = false;
//		alreadyExists2 = false;
//		alreadyExists3 = false;			
//
//		for (int e = 0; e < localOuterEdges.size(); e++) {
//
//			if (newEdge1.isSimilarTo(localOuterEdges.get(e))) {
//				newEdge1 = localOuterEdges.get(e);
//				alreadyExists1 = true;
//			}
//			if (newEdge2.isSimilarTo(localOuterEdges.get(e))) {
//				newEdge2 = localOuterEdges.get(e);
//				alreadyExists2 = true;
//			}
//			if (newEdge3.isSimilarTo(localOuterEdges.get(e))) {
//				newEdge3 = localOuterEdges.get(e);
//				alreadyExists3 = true;
//			}
//
//		}
//
//		if (!alreadyExists1) {
//			newDataStructure.getEdgesList().add(newEdge1);
//			localOuterEdges.add(newEdge1);
//		}
//
//		if (!alreadyExists2) {
//			newDataStructure.getEdgesList().add(newEdge2);
//			localOuterEdges.add(newEdge2);
//		}
//
//		if (!alreadyExists3) {
//			newDataStructure.getEdgesList().add(newEdge3);
//			localOuterEdges.add(newEdge3);
//		}
//
//		if (alreadyExists1) {
//			localOuterEdges.remove(newEdge1);
//		}
//
//		if (alreadyExists2) {
//			localOuterEdges.remove(newEdge2);
//		}
//
//		if (alreadyExists3) {
//			localOuterEdges.remove(newEdge3);
//		}
//
//		ArrayList<Edge> aux = new ArrayList<Edge>();
//
//		aux.add(newEdge1);
//		aux.add(newEdge2);
//		aux.add(newEdge3);
//
//		LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
//		heList = newDataStructure.getHalfEdgesToFace(aux);
//
//		Loop loopAux = new Loop("" + newDataStructure.getFacesList().size());
//		loopAux.setHalfEdgeList(heList);
//
//		heList.get(0).setLoop(loopAux);
//		heList.get(1).setLoop(loopAux);
//		heList.get(2).setLoop(loopAux);
//
//		Face faceAux = new Face("" + newDataStructure.getFacesList().size(), loopAux);
//		loopAux.setFace(faceAux);
//
//		newDataStructure.addFace(faceAux);
//	}
//
//	private void addFace4 (Face face){
//
//		Vertex v1 = face.getLoopList().getFirst().getHalfEdgeList().get(0).getVertex();
//		Vertex v2 = face.getLoopList().getFirst().getHalfEdgeList().get(1).getVertex();
//		Vertex v3 = face.getLoopList().getFirst().getHalfEdgeList().get(2).getVertex();
//		Vertex v4 = face.getLoopList().getFirst().getHalfEdgeList().get(3).getVertex();
//
//		boolean alreadyExists1 = false;
//		boolean alreadyExists2 = false;
//		boolean alreadyExists3 = false;
//		boolean alreadyExists4 = false;
//
//		for (int j = 0; j < localOuterEdges.size(); j++) {
//			if (v1.isTheSame(localOuterEdges.get(j).getVStart())) {
//				v1 = localOuterEdges.get(j).getVStart();
//				alreadyExists1 = true;
//			} else if (v1.isTheSame(localOuterEdges.get(j).getVEnd())) {
//				v1 = localOuterEdges.get(j).getVEnd();
//				alreadyExists1 = true;
//			}
//		}	
//		for (int j = 0; j < localOuterEdges.size(); j++) {
//			if (v2.isTheSame(localOuterEdges.get(j).getVStart())) {
//				v2 = localOuterEdges.get(j).getVStart();
//				alreadyExists2 = true;
//			} else if (v2.isTheSame(localOuterEdges.get(j).getVEnd())) {
//				v2 = localOuterEdges.get(j).getVEnd();
//				alreadyExists2 = true;
//			}
//		}	
//		for (int j = 0; j < localOuterEdges.size(); j++) {
//			if (v3.isTheSame(localOuterEdges.get(j).getVStart())) {
//				v3 = localOuterEdges.get(j).getVStart();
//				alreadyExists3 = true;
//			} else if (v3.isTheSame(localOuterEdges.get(j).getVEnd())) {
//				v3 = localOuterEdges.get(j).getVEnd();
//				alreadyExists3 = true;
//			}
//		}
//		for (int j = 0; j < localOuterEdges.size(); j++) {
//			if (v4.isTheSame(localOuterEdges.get(j).getVStart())) {
//				v4 = localOuterEdges.get(j).getVStart();
//				alreadyExists4 = true;
//			} else if (v4.isTheSame(localOuterEdges.get(j).getVEnd())) {
//				v4 = localOuterEdges.get(j).getVEnd();
//				alreadyExists4 = true;
//			}
//		}
//
//		if (!alreadyExists1) {
//			newDataStructure.getVerticesList().add(v1);
//		}
//		if (!alreadyExists2) {
//			newDataStructure.getVerticesList().add(v2);
//		}
//		if (!alreadyExists3) {
//			newDataStructure.getVerticesList().add(v3);
//		}
//		if (!alreadyExists4) {
//			newDataStructure.getVerticesList().add(v4);
//		}
//
//		Edge newEdge1 = new Edge(v1, v2);
//		Edge newEdge2 = new Edge(v2, v3);
//		Edge newEdge3 = new Edge(v3, v4);
//		Edge newEdge4 = new Edge(v4, v1);
//
//		alreadyExists1 = false;
//		alreadyExists2 = false;
//		alreadyExists3 = false;			
//		alreadyExists4 = false;			
//
//		for (int e = 0; e < localOuterEdges.size(); e++) {
//
//			if (newEdge1.isSimilarTo(localOuterEdges.get(e))) {
//				newEdge1 = localOuterEdges.get(e);
//				alreadyExists1 = true;
//			}
//			if (newEdge2.isSimilarTo(localOuterEdges.get(e))) {
//				newEdge2 = localOuterEdges.get(e);
//				alreadyExists2 = true;
//			}
//			if (newEdge3.isSimilarTo(localOuterEdges.get(e))) {
//				newEdge3 = localOuterEdges.get(e);
//				alreadyExists3 = true;
//			}
//			if (newEdge4.isSimilarTo(localOuterEdges.get(e))) {
//				newEdge4 = localOuterEdges.get(e);
//				alreadyExists4 = true;
//			}
//
//		}
//
//		if (!alreadyExists1) {
//			newDataStructure.getEdgesList().add(newEdge1);
//			localOuterEdges.add(newEdge1);
//		}
//
//		if (!alreadyExists2) {
//			newDataStructure.getEdgesList().add(newEdge2);
//			localOuterEdges.add(newEdge2);
//		}
//
//		if (!alreadyExists3) {
//			newDataStructure.getEdgesList().add(newEdge3);
//			localOuterEdges.add(newEdge3);
//		}
//
//		if (!alreadyExists4) {
//			newDataStructure.getEdgesList().add(newEdge4);
//			localOuterEdges.add(newEdge4);
//		}
//
//		if (alreadyExists1) {
//			localOuterEdges.remove(newEdge1);
//		}
//
//		if (alreadyExists2) {
//			localOuterEdges.remove(newEdge2);
//		}
//
//		if (alreadyExists3) {
//			localOuterEdges.remove(newEdge3);
//		}
//
//		if (alreadyExists4) {
//			localOuterEdges.remove(newEdge4);
//		}
//
//		ArrayList<Edge> aux = new ArrayList<Edge>();
//
//		aux.add(newEdge1);
//		aux.add(newEdge2);
//		aux.add(newEdge3);
//		aux.add(newEdge4);
//
//		LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
//		heList = newDataStructure.getHalfEdgesToFace(aux);
//
//		Loop loopAux = new Loop("" + newDataStructure.getFacesList().size());
//		loopAux.setHalfEdgeList(heList);
//
//		heList.get(0).setLoop(loopAux);
//		heList.get(1).setLoop(loopAux);
//		heList.get(2).setLoop(loopAux);
//		heList.get(3).setLoop(loopAux);
//
//		Face faceAux = new Face("" + newDataStructure.getFacesList().size(), loopAux);
//		loopAux.setFace(faceAux);
//
//		newDataStructure.addFace(faceAux);
//
//	}



}
