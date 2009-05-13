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
package br.ufmg.dees.insane.drawingAreaJOGL.command;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKE;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;

/**
 * A command to break edges (at a selected vertex).
 * @author Vilela, Carlos Henrique Belem
 * @since 27 abr 2009
 */
public class BreakEdgeUsingVertexCommand implements Command {

	private InternalInterface		intFrame;
	private ControllerJOGL			controller;
	private DrawingAreaJOGL			da;
	private ResourceBundle			bundle;
	private HalfEdgeDataStructure	dataStructure;

	/**
	 * 
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public BreakEdgeUsingVertexCommand(InternalInterface parent) {
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.DrawingAreaJOGL", intFrame.getLocale());
		this.dataStructure = controller.getDataStructure();
	}

	/**
	 * The execute method.<br>
	 */
	public void execute() {
		boolean v = controller.getSelectedVerticesList().size() == 1;
		boolean e = controller.getSelectedEdgesList().size() == 1;
		boolean f = controller.getSelectedFacesList().size() == 0;
		
		da.removeAllCommands();

		if (v && e && f) {
			// getting the original edge and its faces (if they exist)
			Edge edge = controller.getSelectedEdgesList().get(0);
			ArrayList<Face> facesList = dataStructure.getFacesWithTheEdge(edge);
			
			// getting the vertex
			Vertex vertex = controller.getSelectedVerticesList().get(0);
			
			// removing the original edge
			EulerOperatorKE opKE = new EulerOperatorKE(dataStructure);
			opKE.removeEdge(dataStructure.getPlanarSubdivision(), edge.getId());
			
			// creating the new edges
			EulerOperatorME opME = new EulerOperatorME(dataStructure);
			opME.addEdge(edge.getVStart(), vertex);
			Edge e1 = dataStructure.getEdgesList().getLast();
			opME.addEdge(vertex, edge.getVEnd());
			Edge e2 = dataStructure.getEdgesList().getLast();
			
			// recreating the faces that use the broken edge (if they exist)
			for (int j = 0; j < facesList.size(); j++) {
				
				// getting the original edges, without the divided edge
				ArrayList<Edge> eList = new ArrayList<Edge>();
				String id = facesList.get(j).getId();
				for (int k = 0; k < facesList.get(j).getLoopList().size(); k++) {
					for (int l = 0; l < facesList.get(j).getLoopList().get(k).getHalfEdgeList().size(); l++) {
						Edge edgeOld = facesList.get(j).getLoopList().get(k).getHalfEdgeList().get(l).getEdge();
						double edgeOldID = Double.parseDouble(edgeOld.getId().trim());
						double edgeID = Double.parseDouble(edge.getId().trim());
						if (edgeOldID != edgeID) {
							eList.add(edgeOld);
						}
					}
				}

				// adding the new edges
				eList.add(e1);
				eList.add(e2);
				
				// recreating the old face
				LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
				heList = dataStructure.getHalfEdgesToFace(eList);
				EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
				opMF.addFace(heList);
				dataStructure.getFacesList().getLast().setIndex(id);
				
			} // end of "for j"
			
			da.recompose();
			da.display();
			controller.deSelectAll();
			
		} else {
			JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdBEUVMsg"), "Ooops...", 1);
		}

		da.setRightClickedCommand(new CancelCommandJOGL(intFrame));
		da.setCursor();
		da.setShape(null);
		da.setMovedCommand(new DoesNothingCommand());
	}

	/** Impossible to undo - not implemented. */
	public void undo() {
	}

	/** Impossible to redo - not implemented. */
	public void redo() {
	}

} // end of this class
