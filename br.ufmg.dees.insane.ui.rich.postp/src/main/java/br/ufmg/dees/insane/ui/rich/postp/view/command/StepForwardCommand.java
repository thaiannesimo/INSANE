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
package br.ufmg.dees.insane.ui.rich.postp.view.command;

import java.util.ArrayList;

import javax.swing.JInternalFrame;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.persistence.PostpPersistence.PostpPersistenceAsXML;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

/**
 * Command to back to the next step.
 * @author Samuel Silva Penna, Roque Pitangueira
 * @since December 2006
 */
public class StepForwardCommand implements Command {

	private InternalInterfacePostp parent;
	private PostpModel postpModel = new PostpModel();
	private StepPostp stepPostp = new StepPostp();
	private ArrayList<String> steps;

	/**
	 * The Constructor method for this class.
	 * @param parent The parent interface.
	 */
	public StepForwardCommand(JInternalFrame parent) {
		this.parent = (InternalInterfacePostp) parent;

	}

	/**
	 * The Constructor method for this class.
	 */
	public StepForwardCommand() {

	}

	/** {@inheritDoc} */
	@Override
	public void execute() {
		if (((PostpViewState) this.parent.getView().getViewState()).isDeformedOn()) {
			if (((PostpViewState) this.parent.getView().getViewState()).isOnMemoryOpt()) {
				StepPostp current = (this.parent.getModel());
				int index = this.parent.getPostpModel().getStepList().indexOf(current);
				int cont = (int) InternalInterfacePostp.getCurrentStepField().getValue();
				InternalInterfacePostp.getCurrentStepField().setValue(cont);
				if (index == this.parent.getPostpModel().getStepList().size() - 1) {
					index = 0;
					cont = 1;
					InternalInterfacePostp.getCurrentStepField().setValue(cont);
					this.parent.setStep((this.parent.getPostpModel().getStepList().get(index)));
				} else {
					cont += 1;
					InternalInterfacePostp.getCurrentStepField().setValue(cont);
					this.parent.setStep((this.parent.getPostpModel().getStepList().get(index + 1)));
				}
			} else if (((PostpViewState) this.parent.getView().getViewState()).isOnDiskOpt()) {
				// Funcionando somente para postpXML
				steps = ((PostpViewState) this.parent.getView().getViewState()).getStepLoaded();
				int currentStep = (int) InternalInterfacePostp.getCurrentStepField().getValue();
				if (InternalInterfacePostp.getCurrentStepField().getValue() >= steps.size()) {
					currentStep = 1;
					PostpPersistenceAsXML p = new PostpPersistenceAsXML();
					p.fillInsaneFromFile(steps.get(currentStep - 1));
					stepPostp = new StepPostp();
					stepPostp = p.getStep();
					postpModel = new PostpModel();
					postpModel.addStep(stepPostp);
					parent.setStep(postpModel.getStepList().get(0));
					parent.setPostpModel(postpModel);
					parent.toFront();
					InternalInterfacePostp.getCurrentStepField().setValue(currentStep);
				} else {
					PostpPersistenceAsXML p = new PostpPersistenceAsXML();
					p.fillInsaneFromFile(steps.get(currentStep));
					stepPostp = new StepPostp();
					stepPostp = p.getStep();
					postpModel = new PostpModel();
					postpModel.addStep(stepPostp);
					parent.setStep(postpModel.getStepList().get(0));
					parent.setPostpModel(postpModel);
					parent.toFront();
					InternalInterfacePostp.getCurrentStepField().setValue((int) InternalInterfacePostp.getCurrentStepField().getValue() + 1);
				}
			}
			this.parent.getView().getDrawingArea().repaint();
		} else {
			String message = "You must set Deformed shape!";
			JOptionPane.showMessageDialog(this.parent.getOwner(), message, "Error Message", JOptionPane.ERROR_MESSAGE);
		}
		((PostpViewState) this.parent.getView().getViewState()).getMeshVisualizable().setMeshStateOnOff(true);
		this.parent.getView().getController().compose();
		this.parent.getView().getDrawingArea().repaint();
	}

	/** {@inheritDoc} */
	@Override
	public void undo() {
		
	}

	/** {@inheritDoc} */
	@Override
	public void redo() {
		
	}

	/**The method return the getParent.
	 * @return the parent
	 */
	public InternalInterfacePostp getParent() {
		return parent;
	}

	/**The method sets the InternalInterfacePostp.
	 * @param parent the parent to set
	 */
	public void setParent(InternalInterfacePostp parent) {
		this.parent = parent;
	}

	/**The method return the getPostpModel.
	 * @return the postpModel
	 */
	public PostpModel getPostpModel() {
		return postpModel;
	}

	/**The method sets the PostpModel.
	 * @param postpModel the postpModel to set
	 */
	public void setPostpModel(PostpModel postpModel) {
		this.postpModel = postpModel;
	}

	/**The method return the getStepPostp.
	 * @return the stepPostp
	 */
	public StepPostp getStepPostp() {
		return stepPostp;
	}

	/**The method sets the StepPostp.
	 * @param stepPostp the stepPostp to set
	 */
	public void setStepPostp(StepPostp stepPostp) {
		this.stepPostp = stepPostp;
	}

	/**The method return the getSteps.
	 * @return the steps
	 */
	public ArrayList<String> getSteps() {
		return steps;
	}

	/**The method sets the ArrayList.
	 * @param steps the steps to set
	 */
	public void setSteps(ArrayList<String> steps) {
		this.steps = steps;
	}

	
}
