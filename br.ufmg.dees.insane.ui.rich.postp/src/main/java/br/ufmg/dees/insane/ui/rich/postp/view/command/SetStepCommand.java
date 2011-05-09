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
 * Command to a specified step.
 * This class is a implementation of the interface Command.
 * @author Samuel Penna, Roque Pitangueira
 * @see br.ufmg.dees.insane.commons.command.Command
 * @since December 2006
 */
public class SetStepCommand implements Command {

	private InternalInterfacePostp parent;
	private OldPostpModel postpModel = new OldPostpModel();
	private OldStepPostp stepPostp = new OldStepPostp();
	private ArrayList<String> steps;

	/**
	 * The Constructor method for this class.
	 * @param parent The parent interface.
	 */
	public SetStepCommand(JInternalFrame parent) {
		this.parent = (InternalInterfacePostp) parent;
	}

	/**
	 * The Constructor method for this class.
	 */
	public SetStepCommand() {

	}

	/** {@inheritDoc} */
	public void execute() {
		int index = InternalInterfacePostp.getSetStepField().getSelectedIndex();
		OldStepPostp current = (this.parent.getPostpModel().getStep(this.parent.getStepLabels()[index]));
		this.parent.setStep(current);
		InternalInterfacePostp.getCurrentStepField().setText(current.getLabel());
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
