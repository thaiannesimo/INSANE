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
package br.ufmg.dees.insane.ui.rich.postp.view.command;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.computationalGeometry.triangulation.Delaunay;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.controller.PostpController;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * This class is a implementation of the interface Command.
 * Its unabled to undo or redo. 
 * Its "execute" method simple closes the current model and exits the system by calling
 * 
 * <pre>
 * System.exit(0);
 * </pre>
 * 
 * @author Samuel Penna, Roque Pitangueira
 */
public class TriangulateCommand implements Command {

	private InternalInterfacePostp intFrame;
	private LinkedList<HalfEdgeDataStructure> hedts = new LinkedList<HalfEdgeDataStructure>();;
	private HalfEdgeDataStructure heModel;
	private LinkedList<Face> faces;
	private boolean check = true;

	private double l = 7;

	/**
	 * Creates new ExitCommand.
	 * @param parent The JFrame parent.
	 */
	public TriangulateCommand(InternalInterfacePostp parent) {
		this.intFrame = parent;
	}

	/**
	 * Closes the model and exits the system.
	 */
	public void execute() {
		check = true;
		Face face = ((PostpController) this.intFrame.getView().getController()).getFacesComposer().getSelectedFaces().get(0);
		faces = ((PostpController) this.intFrame.getView().getController()).getFacesComposer().getSelectedFaces();

		Iterator<Face> it = faces.iterator();
		while (it.hasNext()) {
			check = true;
			face = (Face) it.next();
			while (check) {
				LinkedList<Vertex> vrts = computeVertices(face, heModel);
				heModel = triangulator(vrts);
				check(heModel);
			}
			hedts.add(heModel);
			heModel = null;
		}
		((PostpController) this.intFrame.getView().getController()).getMeshTriangleComposer().setTrianglesHalfEdgesList(hedts);
		((PostpController) this.intFrame.getView().getController()).getMeshTriangleComposer().getVisualizable().setIsOn(true);
		((PostpController) this.intFrame.getView().getController()).getFacesComposer().setSelectedFaces(new LinkedList<Face>());
		this.intFrame.getView().getController().compose();
		this.intFrame.getView().getDrawingArea().repaint();
	}

	/**
	 * Auxiliar method.
	 * @param vrts the linkedlist of vertices.
	 * @return he model.
	 */
	private HalfEdgeDataStructure triangulator(LinkedList<Vertex> vrts) {
		Delaunay del = new Delaunay(vrts);
		del.compute();
		HalfEdgeDataStructure he = del.fillHalfEdge();
		return he;
	}

	/**
	 * The method compute a triangle area.
	 * @param vertex all vertices of a triangle.
	 * @return the area.
	 */
	public double computeArea(Vertex[] vertex) {
		double area;
		if (vertex.length == 3) {
			double[] res = ComputationalGeometry.crossProductSpace(vertex[0], vertex[1], vertex[2]);
			area = 0.5 * Math.sqrt(Math.pow(res[0], 2) + Math.pow(res[1], 2) + Math.pow(res[2], 2));
			return area;
		} else {
			area = l;
			return area;
		}

	}

	/**
	 * Auxiliar method.
	 * @param face a face.
	 * @return a list of vertices.
	 * @param heModel the he model.
	 */
	private LinkedList<Vertex> computeVertices(Face face, HalfEdgeDataStructure heModel) {
		LinkedList<Vertex> res = new LinkedList<Vertex>();
		if (heModel != null) {
			res = computeVertices(heModel.getFacesList(), heModel.getEdgesList());
		} else {
			res = computeVertices(face);
		}

		return res;
	}

	/**
	 * Auxiliar method.
	 * @param face a face.
	 * @return a list of vertices.
	 */
	private LinkedList<Vertex> computeVertices(Face face) {
		LinkedList<Vertex> res = new LinkedList<Vertex>();
		HalfEdgeDataStructure he = new HalfEdgeDataStructure();
		he.addFaceInPSList(face);
		LinkedList<Vertex> aux = he.getVerticesFace(face);
		LinkedList<Vertex> vrts = new LinkedList<Vertex>();
		for (int i = 0; i < aux.size(); i++) {
			Vertex vAux = aux.get(i);
			double ax = vAux.getCoords().getX();
			double ay = vAux.getCoords().getY();
			double az = vAux.getCoords().getZ();
			vrts.add(new Vertex(vAux.getId(), new IPoint3d(ax, ay, az)));
			res.add(new Vertex(vAux.getId(), new IPoint3d(ax, ay, az)));
		}
		Vertex center = computeCenter(vrts);
		res.add(center);

		for (int i = 0; i < vrts.size(); i++) {
			//System.out.println("i: " + i);
			Vertex v1 = vrts.get(i);
			Vertex v2;
			if ((i + 1) < vrts.size()) {
				v2 = vrts.get(i + 1);
			} else {
				v2 = vrts.get(0);
			}
			//System.out.println("V1 e V2: " + v1.getId() + "" + v2.getId());
			double x = v1.getCoords().getX() + 0.5 * (v2.getCoords().getX() - v1.getCoords().getX());
			double y = v1.getCoords().getY() + 0.5 * (v2.getCoords().getY() - v1.getCoords().getY());
			double z = v1.getCoords().getZ() + 0.5 * (v2.getCoords().getZ() - v1.getCoords().getZ());
			Vertex v = new Vertex(v1.getId() + v2.getId() + "", new IPoint3d(x, y, z));
			res.add(v);
			//System.out.println("Adicionou: " + v.getId());
		}
		//System.out.println("Vertices da calculados: " + res.size());

		return res;
	}

	/**
	 * Auxiliar method.
	 * @param faces faces list.
	 * @param edges edges list.
	 * @return a list of vertices.
	 */
	private LinkedList<Vertex> computeVertices(LinkedList<Face> faces, LinkedList<Edge> edges) {
		LinkedList<Vertex> res = new LinkedList<Vertex>();
		//		for (int i = 0; i < faces.size(); i++) {
		//			Face face = faces.get(i);
		//			HalfEdgeDataStructure he = new HalfEdgeDataStructure();
		//			he.addFaceInPSList(face);
		//			LinkedList<Vertex> aux = he.getVerticesFace(face);
		//			LinkedList<Vertex> vrts = new LinkedList<Vertex>();
		//			for (int j = 0; j < aux.size(); j++) {
		//				Vertex vAux = aux.get(j);
		//				double ax = vAux.getCoords().getX();
		//				double ay = vAux.getCoords().getY();
		//				double az = vAux.getCoords().getZ();
		//				vrts.add(new Vertex(vAux.getId(), new IPoint3d(ax, ay, az)));
		//				res.add(new Vertex(vAux.getId(), new IPoint3d(ax, ay, az)));
		//			}
		//			Vertex center = computeCenter(vrts);
		//			res.add(center);
		//		}

		for (int i = 0; i < edges.size(); i++) {
			Edge edge = edges.get(i);
			Vertex v1 = edge.getVStart();
			Vertex v2 = edge.getVEnd();

			double x = v1.getCoords().getX() + 0.5 * (v2.getCoords().getX() - v1.getCoords().getX());
			double y = v1.getCoords().getY() + 0.5 * (v2.getCoords().getY() - v1.getCoords().getY());
			double z = v1.getCoords().getZ() + 0.5 * (v2.getCoords().getZ() - v1.getCoords().getZ());
			Vertex v = new Vertex(v1.getId() + v2.getId() + "", new IPoint3d(x, y, z));

			res.add(v);

			//			if(!res.contains(v1)){
			//				res.add(v1);
			//			}
			//			
			//			if(!res.contains(v2)){
			//				res.add(v2);
			//			}

		}

		for (int i = 0; i < edges.size(); i++) {
			Edge edge = edges.get(i);
			Vertex v1 = edge.getVStart();
			Vertex v2 = edge.getVEnd();

			if (!res.contains(v1)) {
				res.add(v1);
			}

			if (!res.contains(v2)) {
				res.add(v2);
			}

		}

		return res;
	}

	/**
	 * The method check if a vertex exist in a linkedList.
	 * If they are equals return true if are not return false. 
	 * @param vertex The vertex. 
	 * @param verticesList The linkedList
	 * @return compare true or false.
	 */
	public boolean containsVertex(LinkedList<Vertex> verticesList, Vertex vertex) {
		boolean compare = false;
		ListIterator<Vertex> itr = verticesList.listIterator();
		while (itr.hasNext()) {
			Vertex v = itr.next();
			//			if (v.getId().equals(vertex.getId())) {
			//				return true;
			//			} else {
			//				continue;
			//			}

			if (v == vertex) {
				return true;
			} else {
				continue;
			}

		}
		return compare;
	}

	/**
	 * Auxiliar method.
	 * @param he the he model.
	 * @return a he model.
	 */
	private HalfEdgeDataStructure check(HalfEdgeDataStructure he) {
		LinkedList<Face> heFaces = he.getFacesList();
		Iterator<Face> it = heFaces.iterator();
		while (it.hasNext()) {
			Face faceTemp = it.next();
			LinkedList<Vertex> aux = he.getVerticesFace(faceTemp);
			Vertex[] verticesList = new Vertex[aux.size()];
			for (int i = 0; i < aux.size(); i++) {
				verticesList[i] = aux.get(i);
			}
			double area = computeArea(verticesList);
			if (l < Math.sqrt(area)) {
				check = true;
				return he;
			} else {
				check = false;
			}
		}
		return he;
	}

	/**
	 * Auxiliar method.
	 * @param vrts a face.
	 * @return a vertex.
	 */
	private Vertex computeCenter(LinkedList<Vertex> vrts) {
		return ComputationalGeometry.barycentre(vrts);
	}

	/**
	 * Impossible to undo - Not implemented.
	 */
	public void undo() {
	}

	/**
	 * Impossible to redo - Not implemented.
	 */
	public void redo() {
	}

}

///**
// * Closes the model and exits the system.
// */
//public void execute() {
//	//HalfEdgeDataStructure heModel = ((PostpController) this.intFrame.getView().getController()).getModelFemMesh();
//
//	Face face = ((PostpController) this.intFrame.getView().getController()).getFacesComposer().getSelectedFaces().get(0);
//	faces = ((PostpController) this.intFrame.getView().getController()).getFacesComposer().getSelectedFaces();
//
//	Iterator<Face> it = faces.iterator();
//	while (it.hasNext()) {
//		face = (Face) it.next();
//		LinkedList<Vertex> vrts = computeVertices(face);
//		HalfEdgeDataStructure temp = triangulator(vrts);
//		check(temp);
//		hedts.add(temp);
//	}
//
//	((PostpController) this.intFrame.getView().getController()).getMeshTriangleComposer().setTrianglesHalfEdgesList(hedts);
//	((PostpController) this.intFrame.getView().getController()).getMeshTriangleComposer().getVisualizable().setIsOn(true);
//	((PostpController) this.intFrame.getView().getController()).getFacesComposer().setSelectedFaces(new LinkedList<Face>());
//	this.intFrame.getView().getController().compose();
//	this.intFrame.getView().getDrawingArea().repaint();
//}
//
///**
// * Auxiliar method.
// * @param vrts the linkedlist of vertices.
// * @return he model.
// */
//private HalfEdgeDataStructure triangulator(LinkedList<Vertex> vrts) {
//	Delaunay del = new Delaunay(vrts);
//	del.compute();
//	HalfEdgeDataStructure he = del.fillHalfEdge();
//	return he;
//}
//
///**
// * The method compute a triangle area.
// * @param vertex all vertices of a triangle.
// * @return the area.
// */
//public double computeArea(Vertex[] vertex) {
//	double[] res = ComputationalGeometry.crossProductSpace(vertex[0], vertex[1], vertex[2]);
//	double area = 0.5 * Math.sqrt(Math.pow(res[0], 2) + Math.pow(res[1], 2) + Math.pow(res[2], 2));
//	return area;
//}
//
///**
// * Auxiliar method.
// * @param face a face.
// * @return a list of vertices.
// */
//private LinkedList<Vertex> computeVertices(Face face) {
//	LinkedList<Vertex> res = new LinkedList<Vertex>();
//	HalfEdgeDataStructure he = new HalfEdgeDataStructure();
//	he.addFaceInPSList(face);
//	LinkedList<Vertex> aux = he.getVerticesFace(face);
//	LinkedList<Vertex> vrts = new LinkedList<Vertex>();
//	for (int i = 0; i < aux.size(); i++) {
//		Vertex vAux = aux.get(i);
//		double ax = vAux.getCoords().getX();
//		double ay = vAux.getCoords().getY();
//		double az = vAux.getCoords().getZ();
//		vrts.add(new Vertex(vAux.getId(), new IPoint3d(ax, ay, az)));
//		res.add(new Vertex(vAux.getId(), new IPoint3d(ax, ay, az)));
//	}
//
//	//System.out.println("Vertices da face: " + vrts.size());
//
//	Vertex center = computeCenter(vrts);
//	res.add(center);
//
//	for (int i = 0; i < vrts.size(); i++) {
//		//System.out.println("i: " + i);
//		Vertex v1 = vrts.get(i);
//		Vertex v2;
//		if ((i + 1) < vrts.size()) {
//			v2 = vrts.get(i + 1);
//		} else {
//			v2 = vrts.get(0);
//		}
//		//System.out.println("V1 e V2: " + v1.getId() + "" + v2.getId());
//		double x = v1.getCoords().getX() + 0.5 * (v2.getCoords().getX() - v1.getCoords().getX());
//		double y = v1.getCoords().getY() + 0.5 * (v2.getCoords().getY() - v1.getCoords().getY());
//		double z = v1.getCoords().getZ() + 0.5 * (v2.getCoords().getZ() - v1.getCoords().getZ());
//		Vertex v = new Vertex(v1.getId() + v2.getId() + "", new IPoint3d(x, y, z));
//		res.add(v);
//		//System.out.println("Adicionou: " + v.getId());
//	}
//	//System.out.println("Vertices da calculados: " + res.size());
//
//	return res;
//}
//
///**
// * Auxiliar method.
// * @param he the he model.
// * @return a he model.
// */
//private boolean check(HalfEdgeDataStructure he) {
//	LinkedList<Face> heFaces = he.getFacesList();
//	Iterator<Face> it = heFaces.iterator();
//	while (it.hasNext()) {
//		Face faceTemp = it.next();
//		LinkedList<Vertex> aux = he.getVerticesFace(faceTemp);
//		Vertex[] verticesList = new Vertex[aux.size()];
//		for (int i = 0; i < aux.size(); i++) {
//			verticesList[i] = aux.get(i);
//		}
//		double area = computeArea(verticesList);
//		if (l < Math.sqrt(area)) {
//			return false;
//		}
//	}
//	return true;
//}
