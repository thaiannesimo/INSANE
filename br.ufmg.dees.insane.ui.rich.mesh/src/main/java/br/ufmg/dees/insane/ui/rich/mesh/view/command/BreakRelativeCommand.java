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
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.BreakAtDialog;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * This command break a frame with a relative distance.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 05/03/2007
 * @version 31/01/2008
 */
public class BreakRelativeCommand implements Command, Cloneable {

	private final InternalInterfaceMesh	intFrame;
	private InsaneInterface				frame;
	private MeshPrepController			controller;
	private ArrayList<Object>			selected	= new ArrayList<Object>();
	private HalfEdgeDataStructure		dataStructure;
	private Edge						oldEdge;
	private ArrayList<Edge>				tempEdgesAdded;
	private ArrayList<Face>				originalFaces, facesToUpdate;
	private Vertex						newVertex;
	private ResourceBundle				bundle;
	private Face						currentFace;

// ****************************************************************************

	/** The constructor. */
	public BreakRelativeCommand(InternalInterfaceMesh parent) {
		this.intFrame = parent;
	}

// ****************************************************************************

	/** The execute method. */
	public void execute() {
		String msg = "";
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.controller = (MeshPrepController) this.intFrame.getView().getController();
		this.dataStructure = (this.intFrame.getController().getMeshModel()).getDataStructure();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.selected = controller.getSelection();
		this.originalFaces = new ArrayList<Face>();
		this.facesToUpdate = new ArrayList<Face>();

		if ((selected.size() == 1) && (selected.get(0) instanceof Face)) {
			currentFace = (Face) selected.get(0);
			String faceType = (String) currentFace.getValue("FACETYPE");
			Edge edge;

			if (faceType.equalsIgnoreCase("L2")) {
				edge = dataStructure.getEdges(currentFace).get(0);

				if (edge.getShapeCurve() == null) {
					this.storeFacesWithTheEdge(edge);
					this.breakAt(edge);
					frame.addToUndo((Command) this.clone());
					frame.getStatusBar().addText(bundle.getString("dlgBreakAt_msg14"));
					CancelCommand cmd = new CancelCommand(intFrame);
					cmd.execute();
				} // if (edge.getShapeCurve() == null)

				else {
					msg = bundle.getString("cmdBreak_msg4");
					frame.getStatusBar().addText(msg);
					JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
				}
			} // if (elemType.equalsIgnoreCase("L2"))

			else {
				msg = bundle.getString("cmdBreak_msg6");
				frame.getStatusBar().addText(msg);
				JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
			}
		} // if ((selected.size() == 1) && (selected.get(0) instanceof Face))

		else {
			msg = bundle.getString("dlgBreakAt_msg15");
			frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
		}
		selected.clear();
	}

// ****************************************************************************

	/** Stores the original faces. */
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

	/** Breaks the edge at a relative position. */
	private void breakAt(Edge edge) {
		this.tempEdgesAdded = new ArrayList<Edge>();

		Vertex v1, v2;
		IPoint3d p3d;

		v1 = edge.getVStart();
		v2 = edge.getVEnd();

		double deltaX = v2.getCoords().getX() - v1.getCoords().getX();
		double deltaY = v2.getCoords().getY() - v1.getCoords().getY();
		double deltaZ = v2.getCoords().getZ() - v1.getCoords().getZ();
		double lenght = v1.getCoords().distance(v2.getCoords());

		double px = deltaX / lenght;
		double py = deltaY / lenght;
		double pz = deltaZ / lenght;

		this.intFrame.getView().getDrawingArea().repaint();

		BreakAtDialog dlg = new BreakAtDialog(intFrame);

		dlg.setTitle(bundle.getString("dlgBreakAt_msg0") + edge.getId());
		dlg.setEdgeLenght("" + lenght);
		dlg.setEdgeVStart(InquiryView.getVertexInfo(v1, bundle));
		dlg.setEdgeVEnd(InquiryView.getVertexInfo(v2, bundle));
		dlg.setVisible(true);

		if (dlg.getOptionButton() == 0) {
			double dst = dlg.getRelativeDistance();
			double a = px * dst;
			double b = py * dst;
			double c = pz * dst;

			int vRef = dlg.getReferenceVertex();
			if (vRef == 1) {
				p3d = new IPoint3d(v1.getCoords().getX() + a, v1.getCoords().getY() + b, v1.getCoords().getZ() + c);
			} else {
				p3d = new IPoint3d(v2.getCoords().getX() + -a, v2.getCoords().getY() + -b, v2.getCoords().getZ() + -c);
			}

			oldEdge = edge;
			controller.remove(edge);

			OpEulerMV opMV = new OpEulerMV(this.dataStructure);
			newVertex = opMV.makeVertex(p3d);

			Vertex eV1 = edge.getVStart();
			Vertex eV2 = edge.getVEnd();

			OpEulerME opMEV = new OpEulerME(dataStructure);
			tempEdgesAdded.add(opMEV.makeEdge(eV1, newVertex));
			tempEdgesAdded.add(opMEV.makeEdge(newVertex, eV2));

			// Verify if this edge is a boundary of some face.
			if (!originalFaces.isEmpty()) {
				this.updateFaces(edge);
			}

			// Making new faces with the new edges
			this.makeNewfaces();

			// Renumerate all elements of the Planar-Subdivision.
			controller.renumElements();

			// Updates the model.
			controller.getMeshModel().update();

		} // if (dlg.getOptionButton() == 0)

		else {
			CancelCommand cmd = new CancelCommand(intFrame);
			cmd.execute();
		}
	}

// ****************************************************************************

	/** Updates the faces using the new edges. */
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
				newFace.setPlanarSubdivision(face.getPlanarSubdivision());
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
			newFace.setValue("FACETYPE", "L2");
			newFace.setValue("SHAPE", "L2");
			newFace.setValue("INCIDENCE", incidence);
			newFace.setValue("INTVERTEX", null);
			newFace.setValue("ANALYSISMODEL", null);
			newFace.setValue("CROSSSECTION", null);
			newFace.setIndex("E" + dataStructure.getNumberOfFaces());
			newFace.getLoopList().get(0).setId("L0-E" + dataStructure.getNumberOfFaces());
		}
	}

// ****************************************************************************

	/** Remake the old edge. */
	public void undo() {
		PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();
		OpEulerMF opMF = new OpEulerMF(dataStructure);

		controller.remove(newVertex);

		OpEulerME opME = new OpEulerME(dataStructure);
		if (!plnSub.getEdgeList().contains(oldEdge)) {
			opME.addEdge(oldEdge);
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

	/** Impossible to redo - not implemented yet */
	public void redo() {
		frame.nothingToUndo();
	}

// ****************************************************************************

	/** Clone this command. */
	@Override
	public Object clone() {
		try {
			BreakRelativeCommand cmd = (BreakRelativeCommand) super.clone();
			return cmd;
		} catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}

// ****************************************************************************
}
