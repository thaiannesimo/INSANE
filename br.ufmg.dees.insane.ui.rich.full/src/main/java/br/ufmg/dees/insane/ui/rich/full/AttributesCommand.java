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

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.ViewStateJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.prep.ModelList;
import br.ufmg.dees.insane.parser.ParserMeshToAttributes;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.InternalInterfaceMeshJOGL;

/**
 * This command makes a new AttributesModel using a copy of Planar Subdivision 
 * from the MeshModel (OpenGL).
 * @author Vilela, Carlos & Ferreira, Reginaldo & Pitangueira, Roque & Cordeiro, Debora
 * @since 31 July 2009
 */

public class AttributesCommand implements Command {

	private InternalInterface intFrame;
	private InsaneInterface frame;

//  ****************************************************************************	
	
	/**
	 * This constructor receives frame.
	 * @param owner The owner InsaneInterface
	 */
	public AttributesCommand(InsaneInterface owner) {
		this.frame = owner;
	}

//  ****************************************************************************	
	/**
	 * Makes the model.
	 */
	public void execute() {		
		this.intFrame = this.frame.getActiveInternalFrame();
		
		if (intFrame instanceof InternalInterfaceMeshJOGL) {
			if (intFrame.getCombinable().getAnalysisModel() != null) {
				this.makeModel();
			} else {
				frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_MESH);
				JOptionPane.showMessageDialog(intFrame, "You have to select the analysis model first.", "Missing Analysis Model", JOptionPane.WARNING_MESSAGE);
			}
		} else if (intFrame instanceof InternalInterfaceAttributes) {
			frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_ATTRIBUTES);
		}
	}
	
//  ****************************************************************************
	
	/**
	 * Makes a model.
	 */
	private void makeModel() {
				
		// Making a new AttributesModel
		HalfEdgeDataStructure attbModel = new HalfEdgeDataStructure();

		// Getting the MeshDataStructure.
		HalfEdgeDataStructure meshModel = ((IViewJOGL) intFrame.getView()).getControllerJOGL().getDataStructure();
						
		// Makes the Internal Interface Attributes
		InternalInterfaceAttributes newIntFrame = new InternalInterfaceAttributes();
		newIntFrame.setCombinable(intFrame.getCombinable());
				
		intFrame.getCombinable().addMaterial("Material", "LinearElasticIsotropic", intFrame.getCombinable().getValidMaterialMap("LinearElasticIsotropic"));
				
		intFrame.getCombinable().addDegeneration("PrescribedDegeneration", "PrescribedDegeneration", intFrame.getCombinable().getValidDegenerationMap("PrescribedDegeneration"));
		intFrame.getCombinable().setMaterialAtDegeneration("PrescribedDegeneration", "PrescribedDegeneration", "Material");
		intFrame.getCombinable().setDegenerationValues("PrescribedDegeneration", "AREA", 8e-2);
		intFrame.getCombinable().setDegenerationValues("PrescribedDegeneration", "INERTIA_X", 15e-5);
		intFrame.getCombinable().setDegenerationValues("PrescribedDegeneration", "INERTIA_y", 15e-5);
		intFrame.getCombinable().setDegenerationValues("PrescribedDegeneration", "INERTIA_Z", 1.067e-3);
		
		((IViewJOGL) newIntFrame.getView()).getViewStateJOGL().setLimits(((IViewJOGL) intFrame.getView()).getViewStateJOGL().getLimits());
		((IViewJOGL) newIntFrame.getView()).getViewStateJOGL().setLimitsHasChanged(true);
		
		// Getting the meshViewState and setting the attributes visualizables
		IViewJOGL meshView = ((IViewJOGL) intFrame.getView());
		IViewJOGL attbView = ((IViewJOGL) newIntFrame.getView());
		
		ViewStateJOGL meshViewState = meshView.getViewStateJOGL();
		ViewStateJOGL attbViewState = attbView.getViewStateJOGL();
		
		attbViewState.setBgcolor(meshViewState.getBgcolor());
		attbViewState.setGridColor(meshViewState.getGridColor());
		
		((IViewJOGL) newIntFrame.getView()).getDrawingAreaJOGL().setBackground(meshView.getDrawingAreaJOGL().getBackground());
		((IViewJOGL) newIntFrame.getView()).getDrawingAreaJOGL().setGridColor(meshView.getDrawingAreaJOGL().getGridColor());
		
		// setting the visualizables
		attbViewState.setVertexVisualizable(meshViewState.getVertexVisualizable());
		attbViewState.setVertexStateVisualizable(meshViewState.getVertexStateVisualizable());
		attbViewState.setEdgeVisualizable(meshViewState.getEdgeVisualizable());
		attbViewState.setEdgeStateVisualizable(meshViewState.getEdgeStateVisualizable());
		attbViewState.setFaceVisualizable(meshViewState.getFaceVisualizable());
		attbViewState.setFaceStateVisualizable(meshViewState.getFaceStateVisualizable());
		attbViewState.setGeneralVisualizable(meshViewState.getGeneralVisualizable());
		attbViewState.setAxisVisualizable(meshViewState.getAxisVisualizable());
		attbViewState.setSelectionVisualizable(meshViewState.getSelectionVisualizable());
		
		// Copying the GeoDataStructure
	 	ParserMeshToAttributes parser = new ParserMeshToAttributes();
		attbModel = parser.copyDataStructure(meshModel);
		
		intFrame.getOwner().addInternalFrame(newIntFrame);

		// Setting the copy of GeoDataStructure to the MeshModel
		//meshModel.setDataStructure(copyDataStructure);

		// Setting other attributes
		//meshModel.setIsModified(false);
		//meshModel.setHasAttributes(false);
		int nMdl = ModelList.getMeshModelList().size() + 1; //
		
		//meshModel.setName(geoModel.getName().replace(".geo", "") + "@M" + nMdl);
		//meshModel.setPath(geoModel.getPath());
		//meshModel.setFileParent(geoModel.getFileParent());
		meshModel.setId(meshModel.getId().replace("", "") + "@A" + nMdl);
		
		// Setting the mesh name and path to the frame
		((InsaneInterface) intFrame.getOwner()).setMeshName(meshModel.getId());
		//frame.setPath(geoModel.getFileParent());
				
		newIntFrame.setModel(attbModel);
		//newIntFrame.setTitle(bundle2.getString("gIntFrameMesh") + meshModel.getId() + " - v1");
		newIntFrame.setTitle("" + attbModel.getId() + " - v1");
		newIntFrame.setName("v1");
		
		// setting the IViewJOGL and the ViewStateJOGL
		newIntFrame.setView(attbView);
		((IViewJOGL) newIntFrame.getView()).setViewStateJOGL(attbViewState);
							
		((InsaneInterface) intFrame.getOwner()).getStatusBar().setModuleButtons(InsaneConstants.MODULE_ATTRIBUTES);
		//((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle2.getString("cmdNew_msg1") + meshModel.getId() + bundle2.getString("cmdNew_msg2"));
							
		// Clear the undo list.
		((InsaneInterface) intFrame.getOwner()).getUndoCmd().getUndoList().clear();
		((IViewJOGL) newIntFrame.getView()).getDrawingAreaJOGL().display();
					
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
