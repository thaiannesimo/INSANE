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
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.prep.view.command.auxiliar.FaceTools;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This class is used to triangulate a region.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 04/01/2008
 * @version 04/01/2008
 */
public class TriangulateCommand implements Command, Cloneable {

	private InternalInterfaceMesh	intFrame;
	private InsaneInterface			frame;
	private MeshPrepController		controller;
	private ArrayList<Object>		selected;
	private ResourceBundle			bundle;
	private Face					region;
	private ArrayList<Vertex>		newVertexList;
	private ArrayList<Edge>			newEdgesList;
	private ArrayList<Face>			newFacesList;
	private HalfEdgeDataStructure	dataStructure;

// *****************************************************************************

	/**
	 * The default constructor.
	 * @param parent The InternalInterfaceMesh.
	 */
	public TriangulateCommand(InternalInterfaceMesh parent) {
		this.intFrame = parent;
	}

// *****************************************************************************

	/** */
	public void execute() {
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.controller = (MeshPrepController) this.intFrame.getView().getController();
		this.dataStructure = controller.getMeshModel().getDataStructure();
		this.selected = new ArrayList<Object>();
		this.newVertexList = new ArrayList<Vertex>();
		this.newEdgesList = new ArrayList<Edge>();
		this.newFacesList = new ArrayList<Face>();

		this.selected = controller.getSelection();

		// Getting the region.
		if (!selected.isEmpty()) {
			for (int i = 0; i < selected.size(); i++) {
				Object obj = selected.get(i);
				if (obj instanceof Face) {
					Face face = (Face) obj;
					String faceType = (String) face.getValue("FACETYPE");
					if (faceType.equalsIgnoreCase("AREA")) {
						region = face;
						i = selected.size();
					}
				}
			}
		}

		String shape = (String) region.getValue("SHAPE");
		if ((region != null) && ((shape.equalsIgnoreCase("Q4")) || (shape.equalsIgnoreCase("T3")))) {
			LinkedList<Vertex> vertexList = dataStructure.getVerticesFace(region);
			vertexList.add(vertexList.getFirst());
			
			OpEulerMV opMV = new OpEulerMV(this.dataStructure);
			Vertex vC = opMV.makeVertex((IPoint3d) region.getValue("CENTER"));
			if (opMV.isNewVertex()) {
				newVertexList.add(vC);
			}
			
			for (int i = 0; i < vertexList.size() - 1; i++) {
				Vertex vS = vertexList.get(i);
				Vertex vNext = vertexList.get(i + 1);

				OpEulerME opME = new OpEulerME(this.dataStructure);
				Edge ed1 = opME.makeEdge(vS, vNext);
				if (!newEdgesList.contains(ed1)) {
					newEdgesList.add(ed1);
				}
				Edge ed2 = opME.makeEdge(vNext, vC);
				if (!newEdgesList.contains(ed2)) {
					newEdgesList.add(ed2);
				}
				Edge ed3 = opME.makeEdge(vC, vS);
				if (!newEdgesList.contains(ed3)) {
					newEdgesList.add(ed3);
				}
				ArrayList<Edge> tempEdgesList = new ArrayList<Edge>();
				tempEdgesList.add(ed1); 
				tempEdgesList.add(ed2); 
				tempEdgesList.add(ed3);

				// Making the list of vertex to the new face.
				ArrayList<Vertex> vertexFace = new ArrayList<Vertex>();
				vertexFace.add(vS); vertexFace.add(vNext); vertexFace.add(vC);
				
				// Making the incidence list.
				ArrayList<String> incidence = new ArrayList<String>();
				for (int j = 0; j < vertexFace.size(); j++) { 
					incidence.add(vertexFace.get(j).getId());
				}

				// Making the list of half-edges to the new face.
				LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
				heList = FaceTools.getHalfEdgesToFace(tempEdgesList);
				
				// Making the new face.
				OpEulerMF opMF = new OpEulerMF(dataStructure);
				Face newFace = opMF.makeFace(heList);
				IPoint3d pc = (ComputationalGeometry.barycentre(vertexFace)).getCoords();
				newFace.setValue("CENTER", pc);
				newFace.setValue("FACETYPE", "AREA");
				newFace.setValue("SHAPE",  "T3");
				newFace.setValue("INCIDENCE", incidence);
				newFace.setValue("INTVERTEX", null);
				newFace.setValue("ANALYSISMODEL", null);
				newFace.setValue("CROSSSECTION", null);

				newFacesList.add(newFace);
				
				/* Just for remember >> the list of face's keys		
					newFace.setValue("CENTER", IPoint3d);
					newFace.setValue("FACETYPE",  "AREA");
					newFace.setValue("SHAPE",  null);
					newFace.setValue("INCIDENCE", incidence = ArrayList<String>);
					newFace.setValue("INTVERTEX", internalVertex = ArrayList<String>);
					newFace.setValue("ANALYSISMODEL", null);
					newFace.setValue("CROSSSECTION", null);
				 */
			}
			
			// Finishing the command.
			controller.remove(region);
			controller.getMeshModel().update();
			
			String msg = bundle.getString("cmdTriang_msg1");
			frame.getStatusBar().addText(msg);
			frame.addToUndo((Command) this.clone());
			
    		SelectClearCommand cmd = new SelectClearCommand(intFrame);
    		cmd.execute();
		} else {
			String msg = bundle.getString("cmdSelect_msg35");
			JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);

			SelectClearCommand cmd = new SelectClearCommand(intFrame);
			cmd.execute();
		}
	}
	
	// Delaunay triangulate = new Delaunay(vertexList);
	// triangulate.compute();
	// triangulate.getNewPoints();
	
// ****************************************************************************

	/** {@inheritDoc} */
	public void undo() {
		for (int i = 0; i < newFacesList.size(); i++) {
			dataStructure.removeFaceList(newFacesList.get(i));
		}
		
		for (int i = 0; i < newEdgesList.size(); i++) {
			dataStructure.removeEdgeList(newEdgesList.get(i));
		}
		
		for (int i = 0; i < newVertexList.size(); i++) {
			dataStructure.removeVertexList(newVertexList.get(i));
		}
		
		OpEulerMF opMF = new OpEulerMF(dataStructure);
		opMF.addFace(region);
		
		controller.renumerate(region);
		controller.getMeshModel().update();
	}

// *****************************************************************************

	/** {@inheritDoc} */
	public void redo() {
		this.execute();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public Object clone() {
		try {
			TriangulateCommand cmd = (TriangulateCommand) super.clone();
			return cmd;
		} catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}

// ****************************************************************************
}
