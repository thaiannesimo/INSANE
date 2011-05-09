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

import java.io.File;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.persistence.StepModel;
import br.ufmg.dees.insane.solution.DynamicEquilibriumPath;
import br.ufmg.dees.insane.solution.ModalVibration;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.dialog.LoadXMLFileDialog;

/**
 * This command load the post-processor module.
 * @author Samuel Penna & Pitangueira, Roque
 * @since 08/02/2008
 */

public class PostProcessorCommandJOGL implements Command {

	// private InternalInterfacePostp intFrame;
	private InsaneInterface frame;

	// private PostpModel postpModelMesh;

	// private ResourceBundle bundle;

	/**
	 * This constructor receives frame.
	 * @param owner The owner InsaneInterface
	 */
	public PostProcessorCommandJOGL(InsaneInterface owner) {
		this.frame = owner;
	}

	/**
	 * Makes the model.
	 */
	public void execute() {
		frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_POSTPROCESSOR);
		// Creating the parser to set the model
		// FemModel femModel = (FemModel) ((StepModel)
		// frame.getStepModel()).getModel();
		Solution solution = ((StepModel) frame.getStepModel()).getSolution();

		if (solution instanceof SteadyState) {
			String path = ((InsaneInternalInterface) frame.getActiveInternalFrame()).getPath();
			String modelName = ((InsaneInternalInterface) frame.getActiveInternalFrame()).getModelName();

			String m = "";
			if (modelName.contains(".")) {
				m = modelName.substring(0, modelName.indexOf("."));
			} else {
				m = modelName;
			}
			m = m + "-LOAD_COMBINATION-001";

			path += File.separator + "RESULTS" + File.separator + "XMLs";

			LoadXMLFileDialog dlg = new LoadXMLFileDialog(this.frame, path, m);
			dlg.setCombinable(((InsaneInternalInterface) frame.getActiveInternalFrame()).getCombinable());
			dlg.setVisible(true);
			dlg.loadCombinationApprovedPerform();

			// ParserState parserState = new ParserState();
			// parserState.setInternalVariableOn(frame.getImportSettings().isInternalVariableOn());
			// parserState.setInternalDualVariableOn(frame.getImportSettings().isInternalDualVariableOn());
			// parserState.setExtrapolatedInternalVariableOn(frame.getImportSettings().isExtrapolatedInternalVariableOn());
			// parserState.setExtrapolatedInternalDualVariableOn(frame.getImportSettings().isExtrapolatedInternalDualVariableOn());
			//
			// FemModelToPostpModel parserPostpModel = new
			// FemModelToPostpModel(femModel, solution);
			// parserPostpModel.setCombinable(frame.getActiveFrame().getCombinable());
			// parserPostpModel.setParserState(parserState);
			//
			// postpModelMesh = new PostpModel();
			// try {
			// postpModelMesh.addStep(parserPostpModel.getStepPostp());
			// } catch (Exception e) {
			// e.printStackTrace();
			// }
			// postpModelMesh.setLabel(frame.getMeshName());
			//
			// // Creating the internal frame
			// InternalInterfacePostp intFrame = new InternalInterfacePostp();
			// intFrame.getView().getViewState().setInitialLimits(null);
			// intFrame.validate();
			// intFrame.setPostpModel(postpModelMesh);
			// intFrame.setModel(postpModelMesh.getStepList().get(0));
			// intFrame.setTitle(postpModelMesh.getLabel());
			// intFrame.setCombinable(this.frame.getActiveInternalFrame().getCombinable());
			// this.frame.addInternalFrame(intFrame);
			// intFrame.toFront();
			// ((PostpController) intFrame.getView().getController()).fit();
			//
			// if
			// (ModelList.getModelList().containsKey(postpModelMesh.getLabel()))
			// {
			// ModelList.getModelList().remove(postpModelMesh.getLabel());
			// ModelList.getModelList().put(postpModelMesh.getLabel(),
			// postpModelMesh);
			// String message =
			// "A model with same name was found and overrided!";
			// JOptionPane.showMessageDialog(frame, message, "Warning",
			// JOptionPane.INFORMATION_MESSAGE);
			//
			// } else {
			// ModelList.getModelList().put(postpModelMesh.getLabel(),
			// postpModelMesh);
			// }
		} else {
			String path = ((InsaneInternalInterface) frame.getActiveInternalFrame()).getPath();
			String modelName = ((InsaneInternalInterface) frame.getActiveInternalFrame()).getModelName();

			String m = "";
			if (modelName.contains(".")) {
				m = modelName.substring(0, modelName.indexOf("."));
			} else {
				m = modelName;
			}

			path += File.separator + "RESULTS" + File.separator + "XMLs";

			
			if (solution instanceof StaticEquilibriumPath) {
				m = m + "-STEP-000";
			}
			if (solution instanceof DynamicEquilibriumPath) {
				m = m + "-STEP-000";
			}
			if (solution instanceof ModalVibration) {
				m = m + "-MODE-001";
			}
			LoadXMLFileDialog dlg = new LoadXMLFileDialog(this.frame, path, m);
			
//			if (solution instanceof StaticEquilibriumPath) {
//				dlg.stepsApprovedPerform();
//			}
//			if (solution instanceof DynamicEquilibriumPath) {
//				dlg.stepsApprovedPerform();
//			}
//			if (solution instanceof ModalVibration) {
				dlg.modesApprovedPerform();
//			}
			dlg.setVisible(true);
			
		} 

	}

	/** {@inheritDoc} */
	public void undo() {
	}

	/** {@inheritDoc} */
	public void redo() {
	}

}
