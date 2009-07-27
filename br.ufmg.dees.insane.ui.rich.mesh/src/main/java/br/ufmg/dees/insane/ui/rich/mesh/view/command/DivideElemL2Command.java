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
import java.util.ListIterator;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.CancelCommand;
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
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.DivideInL3OrL4Dialog;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This command is used to divide a frame.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 07/03/2007
 * @version 31/01/2008
 */
public class DivideElemL2Command implements Command, Cloneable {

	private final InternalInterfaceMesh	intFrame;
	private InsaneInterface				frame;
	private MeshPrepController			controller;
	private ArrayList<Object>			selected	= new ArrayList<Object>();
	private ArrayList<Vertex>			vertexAdded;
	private ArrayList<Edge>				tempEdgesAdded;
	private ArrayList<Edge>				edgesRemoved;
	private ArrayList<Face>				originalFaces, facesToUpdate, facesSelected;
	private HalfEdgeDataStructure		dataStructure;
	private Edge						newEdge;
	private int							nParts;
	private ResourceBundle				bundle;

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceMesh
	 */
	public DivideElemL2Command(InternalInterfaceMesh parent) {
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
		this.facesSelected = new ArrayList<Face>();

		if (!selected.isEmpty()) {
			for (int i = 0; i < selected.size(); i++) {
				obj = selected.get(i);
				if (obj instanceof Face) {
					facesSelected.add((Face) obj);
				}
			}

			DivideInL3OrL4Dialog dlg = new DivideInL3OrL4Dialog(intFrame);
			if (dlg.getOptionButton() == 0) {
				this.nParts = dlg.getNumDivisions();

				ArrayList<Edge> edgesToEdit = new ArrayList<Edge>();

				// Montando uma lista com as arestas de todas as faces
				// selecionadas.
				for (int i = 0; i < facesSelected.size(); i++) {
					Face face = facesSelected.get(i);
					String faceType = (String) face.getValue("FACETYPE");
					if (faceType.equalsIgnoreCase("L2")) {
						LinkedList<Edge> edgesFaceList = dataStructure.getEdges(face);
						Edge edge = edgesFaceList.get(0);
						edgesToEdit.add(edge);
						this.storeFacesWithTheEdge(edge);
					} else {
						msg = bundle.getString("dlgL3OrL4_msg5");
						frame.getStatusBar().addText(msg);
						CancelCommand cmd = new CancelCommand(intFrame);
						cmd.execute();
					}
				}

				for (int i = 0; i < edgesToEdit.size(); i++) {
					Edge edge = edgesToEdit.get(i);
					Curve curve = edge.getShapeCurve();
					if (curve == null) {
						this.divideEdge(edge);
					}

				} // for

				selected.clear();
				frame.addToUndo((Command) this.clone());
			} else {
				CancelCommand cmd = new CancelCommand(intFrame);
				cmd.execute();
			}
		} else {
			msg = bundle.getString("cmdSelect_msg19");
			frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
		}
	}

// ****************************************************************************

	/** Stores the original faces. 
	 * @param edge The Edge
	 */
	private void storeFacesWithTheEdge(Edge edge) {
		ArrayList<Face> faceList = dataStructure.getFacesWithTheEdge(edge);

		for (int j = 0; j < faceList.size(); j++) {
			Face face = faceList.get(j);
			if (!originalFaces.contains(face)) {
				originalFaces.add(face);
				facesToUpdate.add(face);
			}
		}
	}

// ****************************************************************************

	/** Divides a edge in nParts and creates new edges. 
	 * @param edge The Edge
	 */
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

		// Finish the command.
		controller.getMeshModel().update();

		String msg = bundle.getString("cmdDivide_msg1") + this.nParts + bundle.getString("cmdDivide_msg2");
		frame.getStatusBar().addText(msg);
	}

// ****************************************************************************

	/** 
	 * Updates the faces using the new edges. 
	 * @param edge The Edge 
	 */
	@SuppressWarnings("unchecked")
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

						if (faceType.equalsIgnoreCase("L2")) {
							newHalfEdges.remove(newHalfEdges.getLast());
							for (int j = tempEdgesAdded.size() - 1; j >= 0; j--) {
								Edge ed = tempEdgesAdded.get(j);
								newHalfEdges.add(ed.getRightHalfEdge());
							}
						}
					} else if (newHalfEdges.contains(heR)) {
						int index = newHalfEdges.indexOf(heR);
						newHalfEdges.remove(index);

						for (int j = tempEdgesAdded.size() - 1; j >= 0; j--) {
							Edge ed = tempEdgesAdded.get(j);
							newHalfEdges.add(index, ed.getRightHalfEdge());
							index++;
						}
						if (faceType.equalsIgnoreCase("L2")) {
							newHalfEdges.remove(newHalfEdges.getLast());
							for (int j = tempEdgesAdded.size() - 1; j >= 0; j--) {
								Edge ed = tempEdgesAdded.get(j);
								newHalfEdges.add(ed.getLeftHalfEdge());
							}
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
				Face newFace = new Face();
				newFace.setIndex(face.getId());
				//newFace.setPlanarSubdivision(face.getPlanarSubdivision());
				newFace.setLoopList(newLoopList);
				
				ArrayList<String> incidence = new ArrayList<String>();
				for (int k = 0; k < faceVertex.size(); k++) {
					incidence.add(faceVertex.get(k).getId());
				}

				newFace.setValue("CENTER", (IPoint3d) face.getValue("CENTER"));
				
				if ((nParts == 2) && (faceType.equalsIgnoreCase("L2"))) {
					newFace.setValue("FACETYPE", "L3");
					newFace.setValue("SHAPE", "L3");
				} else if ((nParts == 3) && (faceType.equalsIgnoreCase("L2"))) {
					newFace.setValue("FACETYPE", "L4");
					newFace.setValue("SHAPE", "L4");
				} else {
					newFace.setValue("FACETYPE", "AREA");
					newFace.setValue("SHAPE", null);
				}
				
				newFace.setValue("INCIDENCE", incidence);
				newFace.setValue("INTVERTEX", null);
				newFace.setValue("ANALYSISMODEL", null);
				newFace.setValue("CROSSSECTION", null);
				
				ArrayList<Vertex> cornerVertex = (ArrayList<Vertex>) face.getValue("CORNER_VERTEX");
				newFace.setValue("CORNER_VERTEX", cornerVertex);

				opMF.addFace(newFace);
				facesToUpdate.set(i, newFace);
			}

		} // for
	}

// ****************************************************************************

	/** Remake the old edge. */
	public void undo() {
		Edge edge;
		OpEulerME opME = new OpEulerME(dataStructure);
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
			opME.addEdge(edge);
		}

		// Renumerate all edges.
		int cont = 1;
		ListIterator<Edge> itrE = dataStructure.getPlanarSubdivision().getEdgeList().listIterator();
		while (itrE.hasNext()) {
			edge = itrE.next();
			edge.setId("" + cont);
			edge.getLeftHalfEdge().setId("he" + cont + "L");
			edge.getRightHalfEdge().setId("he" + cont + "R");
			cont++;
		}

		// restaura as faces originais.
		if (!originalFaces.isEmpty()) {
			for (int i = 0; i < originalFaces.size(); i++) {
				Face face = originalFaces.get(i);
				face.setValue("FACETYPE", "L2");
				face.setValue("SHAPE", "L2");
				opMF.addFace(face);
			}
		}

		controller.getMeshModel().update();
	}

// ****************************************************************************

	/** The redo method. */
	public void redo() {
		frame.nothingToUndo();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public Object clone() {
		try {
			DivideElemL2Command cmd = (DivideElemL2Command) super.clone();
			return cmd;
		} catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}

// ****************************************************************************
}
