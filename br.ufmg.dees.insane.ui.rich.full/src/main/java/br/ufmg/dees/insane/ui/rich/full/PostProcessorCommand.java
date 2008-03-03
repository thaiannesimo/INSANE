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

import java.util.Iterator;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.ModelList;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.load.LoadCombination;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.parser.FemModelToPostpModel;
import br.ufmg.dees.insane.parser.ParserState;
import br.ufmg.dees.insane.persistence.PersistenceAsInsane;
import br.ufmg.dees.insane.persistence.PersistenceAsXML;
import br.ufmg.dees.insane.persistence.StepModel;
import br.ufmg.dees.insane.solution.AccelerationSuperposition;
import br.ufmg.dees.insane.solution.DisplacementSuperposition;
import br.ufmg.dees.insane.solution.EquilibriumPath;
import br.ufmg.dees.insane.solution.ModalVibration;
import br.ufmg.dees.insane.solution.NewmarkBeta;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.solution.WilsonTheta;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.controller.PostpController;
import br.ufmg.dees.insane.ui.rich.postp.view.LoadingSplashScreen;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

/**
 * This command calls a dialog to set processor parameters. from the Geometric
 * Model.
 * 
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 08/02/2008
 * @version 08/02/2008
 */

public class PostProcessorCommand implements Command {

	private InternalInterfacePostp intFrame;
	private InsaneInterface frame;
	private PostpModel postpModelMesh;

	private ResourceBundle bundle;

	/**
	 * This constructor receives frame.
	 * 
	 * @param owner
	 *            The owner InsaneInterface
	 */
	public PostProcessorCommand(InsaneInterface owner) {
		this.frame = owner;
	}

	/**
	 * Makes the model.
	 */
	public void execute() {
		frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_POSTPROCESSOR);
		// Creating the parser to set the model
		FemModel femModel = (FemModel) ((StepModel) frame.getStepModel()).getModel();
		Solution solution = ((StepModel) frame.getStepModel()).getSolution();

		ParserState parserState = new ParserState();
		parserState.setInternalVariableOn(frame.getImportSettings().isInternalVariableOn());
		parserState.setInternalDualVariableOn(frame.getImportSettings().isInternalDualVariableOn());
		parserState.setExtrapolatedInternalVariableOn(frame.getImportSettings().isExtrapolatedInternalVariableOn());
		parserState.setExtrapolatedInternalDualVariableOn(frame.getImportSettings().isExtrapolatedInternalDualVariableOn());

		FemModelToPostpModel parserPostpModel = new FemModelToPostpModel(femModel, solution);
		parserPostpModel.setParserState(parserState);

		postpModelMesh = new PostpModel();
		try {
			postpModelMesh.addStep(parserPostpModel.getStepPostp());
		} catch (Exception e) {
			e.printStackTrace();
		}
		postpModelMesh.setLabel(frame.getStepModel().getStepLabel() + "");

		// Creating the internal frame
		InternalInterfacePostp intFrame = new InternalInterfacePostp();
		intFrame.getView().getViewState().setInitialLimits(null);
		// intFrame.getView().getViewState().setPath(fileChooser.getSelectedFile().getPath());
		// intFrame.getView().getViewState().setName(fileChooser.getSelectedFile().getName());
		intFrame.validate();
		intFrame.setPostpModel(postpModelMesh);
		intFrame.setModel(postpModelMesh.getStepList().get(0));
		intFrame.setTitle(postpModelMesh.getLabel());
		this.frame.addInternalFrame(intFrame);
		intFrame.toFront();
		((PostpController) intFrame.getView().getController()).fit();

		if (ModelList.getModelList().containsKey(postpModelMesh.getLabel())) {
			ModelList.getModelList().remove(postpModelMesh.getLabel());
			ModelList.getModelList().put(postpModelMesh.getLabel(), postpModelMesh);
			String message = "A model with same name was found and overrided!";
			JOptionPane.showMessageDialog(frame, message, "Warning", JOptionPane.INFORMATION_MESSAGE);

		} else {
			ModelList.getModelList().put(postpModelMesh.getLabel(), postpModelMesh);
		}
	}

	/** {@inheritDoc} */
	public void undo() {
	}

	/** {@inheritDoc} */
	public void redo() {
	}

}
