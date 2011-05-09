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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldPostpModel;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldStepPostp;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;

/**
 * Command to back to the next step.
 * @author Samuel Silva Penna, Roque Pitangueira
 * @since December 2006
 */
public class StepForwardCommand implements Command {

	private InternalInterfacePostp parent;
	private OldPostpModel postpModel = new OldPostpModel();
	private OldStepPostp stepPostp = new OldStepPostp();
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
	
	public void execute() {
	//	if (((PostpViewState) this.parent.getView().getViewState()).isDeformedOn()) {
			OldStepPostp current = (this.parent.getModel());
			int index = this.parent.getPostpModel().getStepList().indexOf(current);
			int cont = (int) InternalInterfacePostp.getCurrentStepField().getValue();
			InternalInterfacePostp.getCurrentStepField().setValue(cont);
			if (index == this.parent.getPostpModel().getStepList().size() - 1) {
				index = 0;
				cont = 1;
				InternalInterfacePostp.getCurrentStepField().setText((this.parent.getPostpModel().getStepList().get(index)).getLabel());
				this.parent.setStep((this.parent.getPostpModel().getStepList().get(index)));
			} else {
				cont += 1;
				InternalInterfacePostp.getCurrentStepField().setText((this.parent.getPostpModel().getStepList().get(index + 1)).getLabel());
				this.parent.setStep((this.parent.getPostpModel().getStepList().get(index + 1)));
			}
			this.parent.getView().getDrawingArea().repaint();
//		} else {
//			String message = "You must set Deformed shape!";
//			JOptionPane.showMessageDialog(this.parent.getOwner(), message, "Error Message", JOptionPane.ERROR_MESSAGE);
//		}
		//((PostpViewState) this.parent.getView().getViewState()).getMeshVisualizable().setMeshStateOnOff(true);
		this.parent.getView().getController().compose();
		this.parent.getView().getDrawingArea().repaint();
	}

	/** {@inheritDoc} */
	
	public void undo() {

	}

	/** {@inheritDoc} */
	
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
	public OldPostpModel getPostpModel() {
		return postpModel;
	}

	/**The method sets the PostpModel.
	 * @param postpModel the postpModel to set
	 */
	public void setPostpModel(OldPostpModel postpModel) {
		this.postpModel = postpModel;
	}

	/**The method return the getStepPostp.
	 * @return the stepPostp
	 */
	public OldStepPostp getStepPostp() {
		return stepPostp;
	}

	/**The method sets the StepPostp.
	 * @param stepPostp the stepPostp to set
	 */
	public void setStepPostp(OldStepPostp stepPostp) {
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
