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
package br.ufmg.dees.insane.ui.rich.full;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.ViewState;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.prep.ModelList;
import br.ufmg.dees.insane.model.prep.geo.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.parser.ParserGeoToMesh;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.Curve;

/**
 * This command makes a new MeshModel using a copy of Planar Subdivision 
 * from the Geometric Model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 * @version 19/11/2007
 */

public class NewMeshModelCommand implements Command {

	private InternalInterface intFrame;
	private InsaneInterface frame;
	private MeshPrepModel meshModel;
	private ResourceBundle bundle;

//  ****************************************************************************	
	
	/**
	 * This constructor receives frame.
	 * @param owner The owner InsaneInterface
	 */
	public NewMeshModelCommand(InsaneInterface owner) {
		this.frame = owner;
	}

//  ****************************************************************************	
	/**
	 * Makes the model.
	 */
	public void execute() {		
		this.intFrame = this.frame.getActiveInternalFrame();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		
		if (intFrame instanceof InternalInterfaceGeo) {
			this.makeMeshModel();
		} else if (intFrame instanceof InternalInterfaceMesh) {
			frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_MESH);
		}
	}
	
//  ****************************************************************************
	
	/**
	 * Makes a mesh model.
	 */
	private void makeMeshModel() {
		String combOption;

		// Making a new MeshPrepModel
		meshModel = new MeshPrepModel();

		// Getting the GeoDataStructure. 
		GeoPrepModel geoModel = ((InternalInterfaceGeo) intFrame).getModel();
		HalfEdgeDataStructure geoDataStructure = geoModel.getDataStructure();
		
		
		// Verifying if exist edges in the GeoDataStructure that represents a circle.
		ArrayList<Curve> circleList = new ArrayList<Curve>();
		LinkedList<Edge> edgeList = geoDataStructure.getEdgesList();
		for (int i = 0; i < edgeList.size(); i++) {
			Edge edge = edgeList.get(i);
			Curve curve = edge.getShapeCurve();
			if (curve instanceof Circle) { circleList.add(curve); } 
		}

		// Opening a dialog to choose the mesh composition.
		int nV = geoModel.getDataStructure().getNumberOfVertex();
		int nEd = geoModel.getDataStructure().getNumberOfEdge();
		int nFc = geoModel.getDataStructure().getNumberOfFaces();
		NewMeshModelDialog dlg = new NewMeshModelDialog(frame, nV, nEd, nFc);
		
		if (dlg.getOptionButton() == 0) {
			
			if (!circleList.isEmpty()) {
				String msg = bundle.getString("cmdParserGM_msg9");
				frame.getStatusBar().addText(msg);
				JOptionPane.showMessageDialog(frame, msg,
						bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE); 
				frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_GEOMETRY);
			} else {
				combOption = dlg.getCombOption(); 
				ParserGeoToMesh parser = new ParserGeoToMesh();
				parser.setCombineElements(combOption); 
				meshModel.setCombinedElemType(combOption); // FRAMED or PLANE or COMB

				// Copying the GeoDataStructure
				HalfEdgeDataStructure copyDataStructure = parser.copyDataStructure(geoModel);

				// Setting the copy of GeoDataStructure to the MeshModel
				meshModel.setDataStructure(copyDataStructure);

				// Setting another attributes
				meshModel.setIsModified(false);
				meshModel.setHasAttributes(false);
				int nMdl = ModelList.getMeshModelList().size() + 1; //
				meshModel.setName(geoModel.getName().replace(".geo", "") + "@M" + nMdl);
				meshModel.setPath(geoModel.getPath());
				meshModel.setFileParent(geoModel.getFileParent());
				
				// Setting the mesh name and path to the frame
				frame.setMeshName(meshModel.getName());
				frame.setPath(geoModel.getFileParent());

				// Makes the Internal Interface Mesh
				InternalInterfaceMesh newIntFrame = new InternalInterfaceMesh();
				String path = ((InsaneInternalInterface)intFrame).getPath();
				String modelName = ((InsaneInternalInterface)intFrame).getModelName();
				newIntFrame.setPath(path);
				newIntFrame.setModelName(modelName);
				
				newIntFrame.setMeshModel(meshModel);
				newIntFrame.setTitle(bundle.getString("gIntFrameMesh") + meshModel.getName() + " - v1");
				newIntFrame.setName("v1");
				
				// Getting the geoViewState and setting the mesh visualizables
				IView geoView = intFrame.getView();
				IView meshView = newIntFrame.getView();
				ViewState geoViewState =  geoView.getViewState();
				ViewState meshViewState = meshView.getViewState();
				
				newIntFrame.getView().getDrawingArea().setBackground(geoView.getDrawingArea().getBackground());
				newIntFrame.getView().getDrawingArea().setGridColor(geoView.getDrawingArea().getGridColor());
				
				meshViewState.getVertexVisualizable().setColor(geoViewState.getVertexVisualizable().getColor());
				meshViewState.getEdgeVisualizable().setColor(geoViewState.getEdgeVisualizable().getColor());
				meshViewState.getFaceVisualizable().setColor(geoViewState.getFaceVisualizable().getColor());
				meshViewState.getGeneralVisualizable().setSelectColor(geoViewState.getGeneralVisualizable().getSelectColor());
				
				// Adding the observer and the internal frame.
				meshModel.addObserver(newIntFrame);
				frame.addInternalFrame(newIntFrame);
				ModelList.getMeshModelList().add(meshModel);

				frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_MESH);
				frame.getStatusBar().addText(bundle.getString("cmdNew_msg1") + meshModel.getName() + bundle.getString("cmdNew_msg2"));
				
				// Clear the undo list.
				frame.getUndoCmd().getUndoList().clear();
			}
		} else {
			frame.getStatusBar().addText(bundle.getString("cmdCancel_msg2"));
			frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_GEOMETRY);
		}
	}

//  ****************************************************************************
	
	/**
	 * Impossible to undo - Not implemented.
	 */
	public void undo() {
	}

//  ****************************************************************************
	
	/**
	 * Impossible to redo - Not implemented.
	 */
	public void redo() {
	}
	
//  ****************************************************************************	
}
