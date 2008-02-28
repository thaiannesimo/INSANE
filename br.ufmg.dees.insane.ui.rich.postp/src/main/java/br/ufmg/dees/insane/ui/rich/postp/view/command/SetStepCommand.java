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
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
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
	private PostpModel postpModel = new PostpModel();
	private StepPostp stepPostp = new StepPostp();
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
	@Override
	public void execute() {

		int index = InternalInterfacePostp.getSetStepField().getSelectedIndex();

		StepPostp current = (StepPostp) (this.parent.getPostpModel().getStep(this.parent.getStepLabels()[index]));

		if (current != null) {
			this.parent.setStep(current);
			InternalInterfacePostp.getCurrentStepField().setText(current.getLabel());
		} else {
		//	JOptionPane.showMessageDialog(parent, "", "The step doesn't exist", JOptionPane.INFORMATION_MESSAGE);
		}

		////		if (((PostpViewState) this.parent.getView().getViewState()).isOnMemoryOpt()) {
		//			if (InternalInterfacePostp.getSetStepField().getValue() <= 0) {
		//				StepPostp current = ((this.parent.getPostpModel().getStepList().get(0)));
		//				this.parent.setStep(current);
		//				InternalInterfacePostp.getSetStepField().setValue(1);
		//				InternalInterfacePostp.getCurrentStepField().setText(current.getLabel());
		//			} else if (InternalInterfacePostp.getSetStepField().getValue() <= this.parent.getPostpModel().getStepList().size()) {
		//				StepPostp current = ((this.parent.getPostpModel().getStepList().get((int) (InternalInterfacePostp.getSetStepField().getValue() - 1))));
		//				this.parent.setStep(current);
		//				InternalInterfacePostp.getCurrentStepField().setText(current.getLabel());
		//			} else if (InternalInterfacePostp.getSetStepField().getValue() > this.parent.getPostpModel().getStepList().size()) {
		//				StepPostp current = ((this.parent.getPostpModel().getStepList().get((this.parent.getPostpModel().getStepList().size() - 1))));
		//				this.parent.setStep(current);
		//				InternalInterfacePostp.getSetStepField().setValue(this.parent.getPostpModel().getStepList().size());
		//				InternalInterfacePostp.getCurrentStepField().setText(current.getLabel());
		//			}
		//
		//		this.parent.getView().getDrawingArea().repaint();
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
