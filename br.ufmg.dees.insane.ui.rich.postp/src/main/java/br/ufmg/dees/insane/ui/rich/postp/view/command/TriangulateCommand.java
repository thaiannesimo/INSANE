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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.computationalGeometry.triangulation.Delaunay;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.controller.PostpController;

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
	private LinkedList<HalfEdgeDataStructure> hedts = new LinkedList<HalfEdgeDataStructure>();
	private LinkedList<Face> faces;
	//private double l = 20.0;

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
		HalfEdgeDataStructure heModel = ((PostpController) this.intFrame.getView().getController()).getModelFemMesh();

		Face face = ((PostpController) this.intFrame.getView().getController()).getFacesComposer().getSelectedFaces().get(0);
		faces = ((PostpController) this.intFrame.getView().getController()).getFacesComposer().getSelectedFaces();
		Iterator<Face> it = faces.iterator();
		while (it.hasNext()) {
			face = (Face) it.next();
			LinkedList<Vertex> vrts = heModel.getVerticesFace(face);
			vrts.add(computeCenter(vrts));
			HalfEdgeDataStructure temp = meshGenerator(vrts);
			hedts.add(temp);
			//			HalfEdgeDataStructure heModel = ((PostpController) this.intFrame.getView().getController()).getModelFemMesh();
			//			LinkedList<Vertex> vrts = heModel.getVerticesFace(face);
			//			vrts.add(computeCenter(vrts));
			//			Delaunay del = new Delaunay(vrts);
			//			del.compute();
			//			HalfEdgeDataStructure he = del.fillHalfEdge();
			//			
			//				LinkedList<Face> triangles = he.getFacesList();
			//				Iterator<Face> itFace = triangles.iterator();
			//				while (itFace.hasNext()) {
			//					Face triangle = itFace.next();
			//
			//					LinkedList<Vertex> vT = he.getVerticesFace(triangle);
			//					Vertex[] vertexTriangle = new Vertex[3];
			//					vertexTriangle[0] = vT.get(0);
			//					vertexTriangle[1] = vT.get(1);
			//					vertexTriangle[2] = vT.get(2);
			//
			//					double area = computeArea(vertexTriangle);
			//
			//					System.out.println(area);
			//
			//					if (Math.sqrt(area) > l) {
			//						refFaces.add(faces.get(hedts.indexOf(he)));
			//
			//						
			//
			//				}
			//			}

		}

		//meshGenerator();
		//checkMesh();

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
	private HalfEdgeDataStructure meshGenerator(LinkedList<Vertex> vrts) {

		Delaunay del = new Delaunay(vrts);
		del.compute();
		HalfEdgeDataStructure he = del.fillHalfEdge();

		LinkedList<Face> triangles = he.getFacesList();
		Iterator<Face> itFace = triangles.iterator();
		while (itFace.hasNext()) {
			Face triangle = itFace.next();

			LinkedList<Vertex> vT = he.getVerticesFace(triangle);

			Vertex[] vertexTriangle = new Vertex[3];
			vertexTriangle[0] = vT.get(0);
			vertexTriangle[1] = vT.get(1);
			vertexTriangle[2] = vT.get(2);

			double area = computeArea(vertexTriangle);

			System.out.println(area);

//			if (Math.sqrt(area) > l) {
//
//				vrts = new LinkedList<Vertex>();
//
//				itFace = triangles.iterator();
//				while (itFace.hasNext()) {
//					triangle = itFace.next();
//					LinkedList<Vertex> vrtsTemp = he.getVerticesFace(triangle);
//					vrts.add(computeCenter(vrtsTemp));
//					for (int i = 0; i < vrtsTemp.size(); i++) {
//						Vertex v = vrtsTemp.get(i);
//						if (!vrts.contains(v)) {
//							vrts.add(v);
//						}
//					}
//
//					System.out.println(vrts.size());
//
//				}
//				hedts.add(meshGenerator(vrts));
//			} else {
//				return he;
//			}
		}
		return he;
	}

	/**
	 * The method compute a triangle area.
	 * @param vertex all vertices of a triangle.
	 * @return the area.
	 */
	public double computeArea(Vertex[] vertex) {
		double[] res = ComputationalGeometry.crossProductSpace(vertex[0], vertex[1], vertex[2]);
		double area = 0.5 * Math.sqrt(Math.pow(res[0], 2) + Math.pow(res[1], 2) + Math.pow(res[2], 2));
		return area;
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
