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
package br.ufmg.dees.insane.ui.rich.geo.view.command;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.ViewState;
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.geometricTransformations.projections.Axonometric;
import br.ufmg.dees.insane.geometry.geometricTransformations.projections.Projection;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.Translation;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.geo.GeoPrepModel;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.geo.view.dialog.GridGeneratorDialog;
import br.ufmg.dees.insane.ui.rich.prep.view.command.auxiliar.FaceTools;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This command is used to draw a grid.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 19/09/2007
 * @version 03/01/2008
 */
public class DrawGridCommand implements Command, Cloneable {

	private InternalInterfaceGeo	intFrame;
	private InsaneInterface			frame;
	private GeoPrepController		controller;
	private ArrayList<Vertex>		vertexList;
	private ArrayList<Edge>			edgesList;
	private ArrayList<Face>			facesList;
	private double					dimX, dimZ, espX, espZ;
	private int						nEspX, nEspZ, nvX, nvZ;
	private Vertex					newV;
	private Vertex[][]				arrayVertex;
	private ResourceBundle			bundle;
	private GeoPrepModel			model;

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo.
	 */
	public DrawGridCommand(InternalInterfaceGeo parent) {
		this.intFrame = parent;
	}

// ****************************************************************************

	/** The execute method. */
	public void execute() {
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.controller = (GeoPrepController) this.intFrame.getView().getController();
		this.model = this.intFrame.getModel();
		this.vertexList = new ArrayList<Vertex>();
		this.edgesList = new ArrayList<Edge>();
		this.facesList = new ArrayList<Face>();

		IPoint3d p3d;

		GridGeneratorDialog dlg = new GridGeneratorDialog(intFrame);
		dlg.setVisible(true);

		if (dlg.getOptionButton() == 0) {
			dimX = dlg.getDimX();
			dimZ = dlg.getDimZ();
			nEspX = dlg.getNEspX();
			nEspZ = dlg.getNEspZ();
			double x0 = dlg.getX0();
			double y0 = dlg.getY0();
			double z0 = dlg.getZ0();

			espX = dimX / nEspX;
			espZ = dimZ / nEspZ;

			nvX = nEspX + 1;
			nvZ = nEspZ + 1;

			arrayVertex = new Vertex[nvZ][nvX];

			// Making the vertex
			
			for (int i = 0; i < nvZ; i++) {
				for (int j = 0; j < nvX; j++) {
					p3d = new IPoint3d((x0 + j * espX), y0, z0 + i * espZ);
					OpEulerMV opMVFS = new OpEulerMV(model.getDataStructure());
					newV = opMVFS.makeVertex(p3d);
					arrayVertex[i][j] = newV;
					vertexList.add(newV);
				}
			}

			
			// Making the edges and faces.
			OpEulerME opMEV;
			OpEulerMF opMF;
			
			int faceCont = 0;
			for (int i = 0; i < nvZ - 1; i++) {
				for (int j = 0; j < nvX - 1; j++) {
					
					faceCont++;
					
					Vertex v0 = arrayVertex[i][j];
					Vertex v1 = arrayVertex[i + 1][j];
					Vertex v2 = arrayVertex[i + 1][j + 1];
					Vertex v3 = arrayVertex[i][j + 1];

					opMEV = new OpEulerME(model.getDataStructure());
					Edge ed1 = opMEV.makeEdge(v0, v1);
					if (!edgesList.contains(ed1)) {
						edgesList.add(ed1);
					}

					opMEV = new OpEulerME(model.getDataStructure());
					Edge ed2 = opMEV.makeEdge(v1, v2);
					if (!edgesList.contains(ed2)) {
						edgesList.add(ed2);
					}

					opMEV = new OpEulerME(model.getDataStructure());
					Edge ed3 = opMEV.makeEdge(v2, v3);
					if (!edgesList.contains(ed3)) {
						edgesList.add(ed3);
					}

					opMEV = new OpEulerME(model.getDataStructure());
					Edge ed4 = opMEV.makeEdge(v3, v0);
					if (!edgesList.contains(ed4)) {
						edgesList.add(ed4);
					}

					if (dlg.getChkMakeRegion().isSelected()) {
						ArrayList<Edge> tempEdgesList = new ArrayList<Edge>();
						tempEdgesList.add(ed1); tempEdgesList.add(ed2); tempEdgesList.add(ed3); tempEdgesList.add(ed4);

						LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
						heList = FaceTools.getHalfEdgesToFace(tempEdgesList);

						 
						 String msg = "Face " + faceCont + " [" + i + "," + j + "] created. ";
						 msg += "Half-Edges: ";
						 for (int h = 0; h < heList.size(); h++) {
							 msg += " | " + heList.get(h).getId() + "(" 
									 + heList.get(h).getVertex().getId() + ")";
						 }
						 frame.getStatusBar().addText(msg);
						 
						 
						ArrayList<Vertex> vertexFace = new ArrayList<Vertex>();
						vertexFace.add(v0); vertexFace.add(v1); vertexFace.add(v2); vertexFace.add(v3);

						opMF = new OpEulerMF(model.getDataStructure());
						Face face = opMF.makeFace(heList);
						Vertex vC = ComputationalGeometry.barycentre(vertexFace);
						face.setValue("CENTER", vC.getCoords());
						facesList.add(face);
					}
				}
			}

			controller.getModel().update();

			frame.addToUndo((Command) this.clone());

			String msg = bundle.getString("cmdDrawGrid_msg1") + dimX + bundle.getString("cmdDrawGrid_msg2") + dimZ + bundle.getString("cmdDrawGrid_msg3") + espX + bundle.getString("cmdDrawGrid_msg4")
					+ espZ;
			frame.getStatusBar().addText(msg);

			this.setPerspective();
		}

	} // end execute
	
// ***************************************************************************
	
	/**
	 * Sets a perspective view (= perspectiveSE).
	 */
	private void setPerspective() {
		ViewState viewState = intFrame.getView().getViewState();
		Vertex baricenter = controller.computeBarycenter();
		
		double t1 = baricenter.getCoords().getX();
		double t2 = baricenter.getCoords().getY();
		double t3 = baricenter.getCoords().getZ();
		
		Translation translation1 = new Translation(-t1, -t2, -t3);
		Projection projection = new Axonometric(-45, 35.26);
		Translation translation2 = new Translation(t1, t2, t3);
		
		viewState.getGeoTransform().clearTransformation();
		viewState.getGeoTransform().addTransformation(new Axonometric(0, 0));
		viewState.getGeoTransform().addTransformation(translation1);
		viewState.getGeoTransform().addTransformation(projection);
		viewState.getGeoTransform().addTransformation(translation2);
		
		controller.compose();
		intFrame.getView().getDrawingArea().repaint();
		controller.fit();
		
		viewState.setSnap(false);
		intFrame.getView().getDrawingArea().setSnap(false);
		frame.getStatusBar().setStateButtons();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void undo() {
		for (int i = 0; i < facesList.size(); i++) {
			model.getDataStructure().removeFaceList(facesList.get(i));
		}
		
		for (int i = 0; i < edgesList.size(); i++) {
			model.getDataStructure().removeEdgeList(edgesList.get(i));
		}
		
		for (int i = 0; i < vertexList.size(); i++) {
			model.getDataStructure().removeVertexList(vertexList.get(i));
		}

		controller.renumElements();
		controller.getModel().update();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void redo() {
		for (int i = 0; i < vertexList.size(); i++) {
			OpEulerMV opMV = new OpEulerMV(model.getDataStructure());
			opMV.addVertex(vertexList.get(i));
		}

		
		for (int i = 0; i < edgesList.size(); i++) {
			OpEulerME opME = new OpEulerME(model.getDataStructure());
			opME.addEdge(edgesList.get(i));
		}
		
		
		for (int i = 0; i < facesList.size(); i++) {
			OpEulerMF opMF = new OpEulerMF(model.getDataStructure());
			opMF.addFace(facesList.get(i));
		}

		controller.renumElements();
		controller.getModel().update();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public Object clone() {
		try {
			DrawGridCommand cmd = (DrawGridCommand) super.clone();
			return cmd;
		} catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}

// ****************************************************************************
}
