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
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.commons.view.jogl.Matrix4f;
import br.ufmg.dees.insane.commons.view.jogl.ViewStateJOGL;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.RotationInX;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.RotationInZ;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.parser.combinations.PlateStaticLinearAnalysis;
import br.ufmg.dees.insane.ui.rich.attributes.GeneralInternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.meshJOGL.InternalInterfaceFramedStaticLinearMesh;
import br.ufmg.dees.insane.ui.rich.meshJOGL.InternalInterfacePlaneMesh;
import br.ufmg.dees.insane.ui.rich.meshJOGL.InternalInterfaceUnidimensionalMesh;

/**
 * This command makes a new AttributesModel using a copy of Planar Subdivision from the MeshModel
 * (OpenGL).
 * @author Vilela, Carlos & Pitangueira, Roque & Cordeiro, Debora
 * @since 31 July 2009
 */

public class AttributesCommand implements Command {

	private InternalInterface intFrame;
	private InsaneInterface frame;

	/**
	 * This constructor receives frame.
	 * @param owner The owner InsaneInterface
	 */
	public AttributesCommand(InsaneInterface owner) {
		this.frame = owner;
	}

	/**
	 * Makes the model.
	 */
	public void execute() {
		this.intFrame = this.frame.getActiveInternalFrame();

		if (intFrame instanceof InternalInterfaceUnidimensionalMesh) {
			if (intFrame.getCombinable().getAnalysisModel() != null) {
				this.makeModel();
			} else {
				frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_MESH);
				JOptionPane.showMessageDialog(intFrame, "You have to select the analysis model first.", "Missing Analysis Model", JOptionPane.WARNING_MESSAGE);
			}
		} else if (intFrame instanceof InternalInterfaceFramedStaticLinearMesh) {
			if (intFrame.getCombinable().getAnalysisModel() != null) {
				this.makeModel();
			} else {
				frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_MESH);
				JOptionPane.showMessageDialog(intFrame, "You have to select the analysis model first.", "Missing Analysis Model", JOptionPane.WARNING_MESSAGE);
			}
		} else if (intFrame instanceof InternalInterfacePlaneMesh) {
			if (intFrame.getCombinable().getAnalysisModel() != null) {
				this.makeModel();
			} else {
				frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_MESH);
				JOptionPane.showMessageDialog(intFrame, "You have to select the analysis model first.", "Missing Analysis Model", JOptionPane.WARNING_MESSAGE);
			}
		} else if (intFrame instanceof GeneralInternalInterfaceAttributes) {
			frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_ATTRIBUTES);
		}
	}

	/**
	 * Makes a model.
	 */
	private void makeModel() {
		//Makes the Internal Interface Attributes:
		InternalInterfaceAttributes newIntFrame = new GeneralInternalInterfaceAttributes();
		
		//Creating newCombinable from combinable and assigning to the newIntFrame:
		Combinable combinable = intFrame.getCombinable();
		Combinable newCombinable = Combinable.getInstance(combinable.getLabel(), combinable.getAnalysisModelLabel());
		newIntFrame.setCombinable(newCombinable);
		
		//Setting location and model name in newIntFrame:
		newIntFrame.setPath(((InsaneInternalInterface) intFrame).getPath());
		newIntFrame.setModelName(((InsaneInternalInterface) intFrame).getModelName());

		//Setting limits in view state of newIntFrame:
		((IViewJOGL) newIntFrame.getView()).getViewStateJOGL().setLimits(((IViewJOGL) intFrame.getView()).getViewStateJOGL().getLimits());
		((IViewJOGL) newIntFrame.getView()).getViewStateJOGL().setLimitsHasChanged(true);

		// Getting the meshViewState and setting the attributes visualizables:
		IViewJOGL meshView = ((IViewJOGL) intFrame.getView());
		IViewJOGL attbView = ((IViewJOGL) newIntFrame.getView());

		ViewStateJOGL meshViewState = meshView.getViewStateJOGL();
		ViewStateJOGL attbViewState = attbView.getViewStateJOGL();

		attbViewState.setBgcolor(meshViewState.getBgcolor());
		attbViewState.setGridColor(meshViewState.getGridColor());

		((IViewJOGL) newIntFrame.getView()).getDrawingAreaJOGL().setBackground(meshView.getDrawingAreaJOGL().getBackground());
		((IViewJOGL) newIntFrame.getView()).getDrawingAreaJOGL().setGridColor(meshView.getDrawingAreaJOGL().getGridColor());

		//Completion of the creation of the Internal Interface Attributes:
		newIntFrame.validate();
		newIntFrame.setModel(this.intFrame.getView().getControllerJOGL().getModel().clone());		
		newIntFrame.setInitialInterface();
		this.intFrame.getOwner().addInternalFrame(newIntFrame);		
		newIntFrame.toFront();	
	
		if (combinable instanceof PlateStaticLinearAnalysis) {
			RotationInX rotationX = new RotationInX(70);
			((IViewJOGL) newIntFrame.getView()).getViewStateJOGL().getGeoTransform().addTransformation(rotationX);

			RotationInZ rotationZ = new RotationInZ(30);
			((IViewJOGL) newIntFrame.getView()).getViewStateJOGL().getGeoTransform().addTransformation(rotationZ);
			
			Matrix4f thisRot = new Matrix4f(((IViewJOGL) newIntFrame.getView()).getViewStateJOGL().getGeoTransform().getMatrix());
			((IViewJOGL) newIntFrame.getView()).getDrawingAreaJOGL().setThisRot(thisRot);			
		}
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
