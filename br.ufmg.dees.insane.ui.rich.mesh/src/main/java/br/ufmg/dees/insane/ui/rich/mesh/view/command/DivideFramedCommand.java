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
package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.DivideEdgesDialog;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/**
 * This command is used to divide a frame.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 07/03/2007
 * @version 31/01/2008
 */
public class DivideFramedCommand implements Command, Cloneable {

	private final InternalInterfaceMesh	intFrame;
	private InsaneInterface				frame;
	private MeshPrepController			controller;
	private ArrayList<Object>			selected	= new ArrayList<Object>();
	private ArrayList<Vertex>			vertexAdded;
	private ArrayList<Edge>				tempEdgesAdded;
	private ArrayList<Edge>				edgesRemoved;
	private ArrayList<Face>				originalFaces, facesToUpdate;
	private HalfEdgeDataStructure		dataStructure;
	private Edge						newEdge;
	private int							nParts;
	private Face						currentFace;
	private ResourceBundle				bundle;

// ****************************************************************************

	/** This command divide a frame at n parts. */
	public DivideFramedCommand(InternalInterfaceMesh parent) {
		this.intFrame = parent;
	}

// ****************************************************************************

	/** The execute method. */
	public void execute() {
		String msg = "";
		Object obj;
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.controller = (MeshPrepController) this.intFrame.getView().getController();
		this.dataStructure = (this.intFrame.getController().getMeshModel()).getDataStructure();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.selected = controller.getSelection();
		this.vertexAdded = new ArrayList<Vertex>();
		this.edgesRemoved = new ArrayList<Edge>();
		this.originalFaces = new ArrayList<Face>();
		this.facesToUpdate = new ArrayList<Face>();

		if (!selected.isEmpty()) {
			ArrayList<Edge> edgesToEdit = new ArrayList<Edge>();

			// Making a list with the edges of all selected faces.
			for (int i = 0; i < selected.size(); i++) {
				obj = selected.get(i);
				if (obj instanceof Face) {
					currentFace = (Face) obj;
					LinkedList<Edge> edgesFaceList = dataStructure.getEdges(currentFace);
					Edge edge;

					String faceType = (String) currentFace.getValue("FACETYPE");

					if (faceType.equalsIgnoreCase("L2")) {
						for (int j = 0; j < edgesFaceList.size(); j++) {
							edge = edgesFaceList.get(j);
							edgesToEdit.add(edge);
							this.storeFacesWithTheEdge(edge);
						}
					}
				}
			}

			// Dividing the edges and re-composing the faces.
			if (!edgesToEdit.isEmpty()) {

				DivideEdgesDialog dlg = new DivideEdgesDialog(intFrame);

				if (dlg.getOptionButton() == 0) {
					this.nParts = dlg.getNumDivisions();

					for (int i = 0; i < edgesToEdit.size(); i++) {
						Edge edge = edgesToEdit.get(i);
						Curve curve = edge.getShapeCurve();
						if (curve == null) {
							this.divideEdge(edge);
						} else {
							this.divideEdgeWithCurve(edge, curve);
						}
					}
					selected.clear();
					frame.addToUndo((Command) this.clone());
				} else {
					intFrame.getView().getController().unSelectAll();
					intFrame.getView().getDrawingArea().repaint();
				}
			} else {
				msg = bundle.getString("cmdSelect_msg30");
				frame.getStatusBar().addText(msg);
				JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);

				intFrame.getView().getController().unSelectAll();
				intFrame.getView().getDrawingArea().repaint();
			}
		} else {
			msg = bundle.getString("cmdSelect_msg30");
			frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
		}
	}

// ****************************************************************************

	/**
	 * Stores the original faces.
	 * @param edge The edge that will be searched in all faces.
	 */
	private void storeFacesWithTheEdge(Edge edge) {
		ArrayList<Face> faceList = dataStructure.getFacesWithTheEdge(edge);

		for (int j = 0; j < faceList.size(); j++) {
			Face face = faceList.get(j);
			if (!originalFaces.contains(face)) {
				originalFaces.add(face);
				if (!face.equals(currentFace)) {
					facesToUpdate.add(face);
				}
			}
		}
	}

// ****************************************************************************

	/** Divides a edge in nParts and creates new edges. */
	private void divideEdge(Edge edge) {
		Vertex vi, vf, lastV, newV;
		double deltaX, deltaY, deltaZ;
		double incX, incY, incZ;
		double xEnd, yEnd, zEnd;
		IPoint3d p3d;
		this.tempEdgesAdded = new ArrayList<Edge>();

		// Make the Euler operators to make new edges and vertex.
		OpEulerME opME = new OpEulerME(dataStructure);
		OpEulerMV opMV = new OpEulerMV(dataStructure);

		// Remove the edge.
		edgesRemoved.add(edge);
		controller.remove(edge);

		// Gets the edge's vertex
		vi = edge.getVStart();
		vf = edge.getVEnd();

		// calc the increments.
		deltaX = vf.getCoords().getX() - vi.getCoords().getX();
		deltaY = vf.getCoords().getY() - vi.getCoords().getY();
		deltaZ = vf.getCoords().getZ() - vi.getCoords().getZ();
		incX = (deltaX / nParts);
		incY = (deltaY / nParts);
		incZ = (deltaZ / nParts);

		lastV = vi;

		// Make new edges.
		for (int j = 0; j < nParts - 1; j++) {
			// Make the coordinates of the last vertex.
			xEnd = lastV.getCoords().getX() + incX;
			yEnd = lastV.getCoords().getY() + incY;
			zEnd = lastV.getCoords().getZ() + incZ;
			p3d = new IPoint3d(xEnd, yEnd, zEnd);
			newV = opMV.makeVertex(p3d);

			if (opMV.isNewVertex()) {
				vertexAdded.add(newV);
			}

			// Adds the edge to the planar subdivision
			newEdge = opME.makeEdge(lastV, newV);
			tempEdgesAdded.add(newEdge);

			lastV = newV;
		}
		newEdge = opME.makeEdge(lastV, vf);
		tempEdgesAdded.add(newEdge);

		// Verify if this edge is a boundary of some face.
		if (!originalFaces.isEmpty()) {
			this.updateFaces(edge);
		}

		// Making new faces with the new edges
		this.makeNewfaces();

		// Renumerate all elements of the Planar-Subdivision.
		controller.renumElements();

		// Finish the command.
		controller.getMeshModel().update();

		String msg = bundle.getString("cmdDivide_msg1") + this.nParts + bundle.getString("cmdDivide_msg2");
		frame.getStatusBar().addText(msg);
	}

// ****************************************************************************

	/** Makes new faces with each new edge. */
	private void makeNewfaces() {
		// Making new faces with the new edges.
		for (int k = 0; k < tempEdgesAdded.size(); k++) {
			Edge edge = tempEdgesAdded.get(k);
			HalfEdge heL = edge.getLeftHalfEdge();
			HalfEdge heR = edge.getRightHalfEdge();

			// Making a HalfEdge List
			LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
			heList.add(heL);
			heList.add(heR);
			
			// Making the incidence
			ArrayList<String> incidence = new ArrayList<String>();
			incidence.add(heL.getVertex().getId());
			incidence.add(heR.getVertex().getId());

			OpEulerMF opMF = new OpEulerMF(dataStructure);
			Face newFace = opMF.makeFace(heList);
			newFace.setValue("CENTER", null);
			newFace.setValue("FACETYPE",  "L2");
			newFace.setValue("SHAPE",  "L2");
			newFace.setValue("INCIDENCE", incidence);
			newFace.setValue("INTVERTEX", null);
			newFace.setValue("ANALYSISMODEL", null);
			newFace.setValue("CROSSSECTION", null);
			newFace.setIndex("E" + dataStructure.getNumberOfFaces());
			newFace.getLoopList().get(0).setId("L0-E" + dataStructure.getNumberOfFaces());
		}
	}

// ****************************************************************************

	/** Updates the faces using the new edges. 
	 * @param edge The edge
	 */
	private void updateFaces(Edge edge) {
		OpEulerMF opMF = new OpEulerMF(dataStructure);
		HalfEdge heL = edge.getLeftHalfEdge();
		HalfEdge heR = edge.getRightHalfEdge();
		LinkedList<HalfEdge> newHalfEdges;
		LinkedList<Loop> newLoopList;
		ArrayList<Vertex> faceVertex;
		Boolean faceChanged;

		for (int i = 0; i < facesToUpdate.size(); i++) {
			Face face = facesToUpdate.get(i);
			String faceType = (String) face.getValue("FACETYPE");

			faceChanged = false;
			newLoopList = new LinkedList<Loop>();
			faceVertex = new ArrayList<Vertex>();

			Iterator<Loop> itrLoop = face.getLoopList().iterator();
			while (itrLoop.hasNext()) {
				Loop loop = itrLoop.next();
				LinkedList<HalfEdge> halfEdgesLoop = (LinkedList<HalfEdge>) loop.getHalfEdgeList();

				// Making a copy of each half-edge to a new list.
				newHalfEdges = new LinkedList<HalfEdge>();
				for (int k = 0; k < halfEdgesLoop.size(); k++) {
					newHalfEdges.add(halfEdgesLoop.get(k));
				}

				// Making a new loop.
				Loop newLoop = new Loop();

				// Verify if the new loop will receive new half-edges.
				if ((newHalfEdges.contains(heL)) || (newHalfEdges.contains(heR))) {
					if (newHalfEdges.contains(heL)) {
						int index = newHalfEdges.indexOf(heL);
						newHalfEdges.remove(index);

						for (int j = 0; j < tempEdgesAdded.size(); j++) {
							Edge ed = tempEdgesAdded.get(j);
							newHalfEdges.add(index, ed.getLeftHalfEdge());
							index++;
						}
					} else if (newHalfEdges.contains(heR)) {
						int index = newHalfEdges.indexOf(heR);
						newHalfEdges.remove(index);

						for (int j = tempEdgesAdded.size() - 1; j >= 0; j--) {
							Edge ed = tempEdgesAdded.get(j);
							newHalfEdges.add(index, ed.getRightHalfEdge());
							index++;
						}
					}

					newLoop.setHalfEdgeList(newHalfEdges);
					newLoop.setId(loop.getId());
					newLoopList.add(newLoop);
					faceChanged = true;

				} else {
					newLoop.setHalfEdgeList(newHalfEdges);
					newLoop.setId(loop.getId());
					newLoopList.add(newLoop);
				}
				
				// Making a list with all vertex of the new face.
				for (int j = 0; j < newHalfEdges.size(); j++) {
					faceVertex.add(newHalfEdges.get(j).getVertex());
				}
			} // while

			// Makes a new face.
			if (faceChanged) {
				ArrayList<String> incidence = new ArrayList<String>();
				for (int k = 0; k < faceVertex.size(); k++) {
					incidence.add(faceVertex.get(k).getId());
				}
				
				Face newFace = new Face();
				newFace.setIndex(face.getId());
				newFace.setLoopList(newLoopList);
				newFace.setValue("CENTER", (IPoint3d) face.getValue("CENTER"));
				newFace.setValue("FACETYPE", faceType);
				newFace.setValue("SHAPE", null);
				newFace.setValue("INCIDENCE", incidence);
				newFace.setValue("INTVERTEX", null);
				newFace.setValue("ANALYSISMODEL", null);
				newFace.setValue("CROSSSECTION", null);
				opMF.addFace(newFace);
				facesToUpdate.set(i, newFace);
			}

		} // for
	}

// ****************************************************************************

	/** Divides a curve edge in nParts and creates new edges. */
	private void divideEdgeWithCurve(Edge edge, Curve cv) {
		// Store the curve
		controller.getMeshModel().getTempCurveList().add(cv);

		// Discretes the curve
		cv.setNParts(this.nParts);

		// Remove the edge.
		edgesRemoved.add(edge);
		controller.remove(edge);

		// make the Euler Operators.
		OpEulerME opMEV = new OpEulerME(dataStructure);
		OpEulerMV opMVFS = new OpEulerMV(dataStructure);

		ArrayList<Vertex> vertexList = new ArrayList<Vertex>();
		this.tempEdgesAdded = new ArrayList<Edge>();

		if ((cv instanceof Arc) || (cv instanceof QuadraticCurve) || (cv instanceof CubicCurve)) {
			// Make new vertex list.
			vertexList.add(edge.getVStart());
			for (int i = 1; i < cv.getDiscrete().length - 1; i++) {
				Vertex newV = opMVFS.makeVertex(cv.getDiscrete()[i]);
				if (opMVFS.isNewVertex()) {
					vertexAdded.add(newV);
				}
				vertexList.add(newV);
			}
			vertexList.add(edge.getVEnd());

			// Use the vertex list to make new edges.
			for (int i = 0; i < vertexList.size() - 1; i++) {
				Vertex v1 = vertexList.get(i);
				Vertex v2 = vertexList.get(i + 1);
				newEdge = opMEV.makeEdge(v1, v2);
				tempEdgesAdded.add(newEdge);
			}
		}

		// Verify if the curve is a circle.
		if (cv instanceof Circle) {
			// Make new vertex list.
			// vertexList.add(edge.getVStart());
			for (int i = 0; i < cv.getDiscrete().length; i++) {
				Vertex newV = opMVFS.makeVertex(cv.getDiscrete()[i]);
				if (opMVFS.isNewVertex()) {
					vertexAdded.add(newV);
				}
				vertexList.add(newV);
			}

			// Use the vertex list to make new edges.
			for (int i = 0; i < vertexList.size() - 1; i++) {
				Vertex v1 = vertexList.get(i);
				Vertex v2 = vertexList.get(i + 1);
				newEdge = opMEV.makeEdge(v1, v2);
				tempEdgesAdded.add(newEdge);
			}

			Vertex v1 = vertexList.get(vertexList.size() - 1);
			Vertex v2 = vertexList.get(0);
			newEdge = opMEV.makeEdge(v1, v2);
			tempEdgesAdded.add(newEdge);
		}

		// Verify if this edge is a boundary of some face.
		if (!originalFaces.isEmpty()) {
			this.updateFaces(edge);
		}

		// Making new faces with the new edges
		this.makeNewfaces();

		// Renumerate all elements of the Planar-Subdivision.
		controller.renumElements();

		// Finish the command.
		controller.getMeshModel().update();

		String msg = bundle.getString("cmdDivide_msg1") + this.nParts + bundle.getString("cmdDivide_msg2");
		frame.getStatusBar().addText(msg);
	}
	
	/** 
	 * Returns the increments that will be added to each coordinate of a point.
	 * @param v1 The start vertex
	 * @param v2 The end vertex
	 * @return pc The center of the edge.
	 */
	private IPoint3d getCenterPoint(Vertex v1, Vertex v2) {
		
		IPoint3d p1 = v1.getCoords();
		IPoint3d p2 = v2.getCoords();
		double lenght = p1.distance(p2);

		double deltaX = v2.getCoords().getX() - v1.getCoords().getX();
		double deltaY = v2.getCoords().getY() - v1.getCoords().getY();
		double deltaZ = v2.getCoords().getZ() - v1.getCoords().getZ();

		double px = deltaX / lenght;
		double py = deltaY / lenght;
		double pz = deltaZ / lenght;

		double[] delta = new double[3];
		delta[0] = px * (lenght / 2);
		delta[1] = py * (lenght / 2);
		delta[2] = pz * (lenght / 2);
		
		IPoint3d pc = new IPoint3d(p1.getX() + px, p1.getY() + py, p1.getZ() + pz);

		return pc;
	}	

// ****************************************************************************

	/** The undo for this command. */
	public void undo() {
		Edge edge;
		OpEulerME opMEV = new OpEulerME(dataStructure);
		OpEulerMF opMF = new OpEulerMF(dataStructure);

		// Remove the vertex that was created to the new edges.
		for (int m = 0; m < vertexAdded.size(); m++) {
			controller.remove(vertexAdded.get(m));
		}

		// Recompose the original edges.
		for (int p = 0; p < edgesRemoved.size(); p++) {
			edge = edgesRemoved.get(p);
			if (edge.getShapeCurve() != null) {
				Curve cv = edge.getShapeCurve();
				controller.getMeshModel().getTempCurveList().remove(cv);
			}
			opMEV.addEdge(edge);
		}

		// Composes the original faces.
		if (!originalFaces.isEmpty()) {
			for (int i = 0; i < originalFaces.size(); i++) {
				Face face = originalFaces.get(i);
				opMF.addFace(face);
			}
		}

		controller.renumElements();
		controller.getMeshModel().update();
	}

// ****************************************************************************

	/** The redo method. */
	public void redo() {
		frame.nothingToUndo();
	}

// ****************************************************************************

	/** Clone this command. */
	@Override
	public Object clone() {
		try {
			DivideFramedCommand cmd = (DivideFramedCommand) super.clone();
			return cmd;
		} catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}

// ****************************************************************************
}
