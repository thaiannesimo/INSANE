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
package br.ufmg.dees.insane.ui.rich.postpJOGL.view.command;

import java.util.ArrayList;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.InternalInterfacePostpJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.model.PostpModel;
import br.ufmg.dees.insane.ui.rich.postpJOGL.model.StepPostp;

/**
 * Command to back to the previous step.
 * @author Samuel Silva Penna, Roque Pitangueira
 * @since December 2006
 */
public class StepBackwardCommand implements Command {

	private InternalInterfacePostpJOGL parent;
	private PostpModel postpModel = new PostpModel();
	private StepPostp stepPostp = new StepPostp();
	private ArrayList<String> steps;

	/**
	 * The Constructor method for this class.
	 * @param parent The parent interface.
	 */
	public StepBackwardCommand(JInternalFrame parent) {
		this.parent = (InternalInterfacePostpJOGL) parent;
	}

	/**
	 * The Constructor method for this class.
	 */
	public StepBackwardCommand() {

	}

	/** {@inheritDoc} */

	public void execute() {
//		if (((PostpViewStateJOGL) ((IViewJOGL) this.parent.getView()).getViewStateJOGL()).isDeformedOn()) {
		int index = InternalInterfacePostpJOGL.getSetStepField().getSelectedIndex();
			int cont = (int) InternalInterfacePostpJOGL.getCurrentStepField().getValue();
			
			if (index == this.parent.getPostpModel().getModelList().size() - 1) {
				index = this.parent.getPostpModel().getModelList().size() - 1;
				cont = this.parent.getPostpModel().getModelList().size();
				InternalInterfacePostpJOGL.getCurrentStepField().setText((this.parent.getPostpModel().getModelList().get(index)).getLabel());
				this.parent.setStep( (this.parent.getPostpModel().getModelList().get(index)).getModel());
			} else {
				cont -= 1;
				InternalInterfacePostpJOGL.getCurrentStepField().setText((this.parent.getPostpModel().getModelList().get(index + 1)).getLabel());
				this.parent.setStep( (this.parent.getPostpModel().getModelList().get(index+1)).getModel());
			}
			InternalInterfacePostpJOGL.getCurrentStepField().setValue(cont);
			//this.parent.getView().getDrawingArea().repaint();
//		} else {
//			String message = "You must set Deformed shape!";
//			JOptionPane.showMessageDialog(this.parent.getOwner(), message, "Error Message", JOptionPane.ERROR_MESSAGE);
//		}
		((IViewJOGL) this.parent.getView()).getDrawingAreaJOGL().recompose();
		
		
//		if (((PostpViewStateJOGL) ((IViewJOGL) this.parent.getView()).getViewStateJOGL()).isDeformedOn()) {
//			StepPostp current = (this.parent.getModel());
//			int index = this.parent.getPostpModel().getStepList().indexOf(current);
//			int cont = (int) InternalInterfacePostpJOGL.getCurrentStepField().getValue();
//			if (index == 0) {
//				index = this.parent.getPostpModel().getStepList().size() - 1;
//				cont = this.parent.getPostpModel().getStepList().size();
//				InternalInterfacePostpJOGL.getCurrentStepField().setText((this.parent.getPostpModel().getStepList().get(index)).getLabel());
//				this.parent.setStep((this.parent.getPostpModel().getStepList().get(index)));
//			} else {
//				cont -= 1;
//				InternalInterfacePostpJOGL.getCurrentStepField().setText((this.parent.getPostpModel().getStepList().get(index - 1)).getLabel());
//				this.parent.setStep((this.parent.getPostpModel().getStepList().get(index - 1)));
//			}
//			this.parent.getView().getDrawingArea().repaint();
//		} else {
//			String message = "You must set Deformed shape!";
//			JOptionPane.showMessageDialog(this.parent.getOwner(), message, "Error Message", JOptionPane.ERROR_MESSAGE);
//		}
//		((IViewJOGL) this.parent.getView()).getDrawingAreaJOGL().recompose();
	}

	/** {@inheritDoc} */

	public void undo() {

	}

	/** {@inheritDoc} */

	public void redo() {

	}

	/**
	 * The method return the getParent.
	 * @return the parent
	 */
	public InternalInterfacePostpJOGL getParent() {
		return parent;
	}

	/**
	 * The method sets the InternalInterfacePostp.
	 * @param parent the parent to set
	 */
	public void setParent(InternalInterfacePostpJOGL parent) {
		this.parent = parent;
	}

	/**
	 * The method return the getPostpModel.
	 * @return the postpModel
	 */
	public PostpModel getPostpModel() {
		return postpModel;
	}

	/**
	 * The method sets the PostpModel.
	 * @param postpModel the postpModel to set
	 */
	public void setPostpModel(PostpModel postpModel) {
		this.postpModel = postpModel;
	}

	/**
	 * The method return the getStepPostp.
	 * @return the stepPostp
	 */
	public StepPostp getStepPostp() {
		return stepPostp;
	}

	/**
	 * The method sets the StepPostp.
	 * @param stepPostp the stepPostp to set
	 */
	public void setStepPostp(StepPostp stepPostp) {
		this.stepPostp = stepPostp;
	}

	/**
	 * The method return the getSteps.
	 * @return the steps
	 */
	public ArrayList<String> getSteps() {
		return steps;
	}

	/**
	 * The method sets the ArrayList.
	 * @param steps the steps to set
	 */
	public void setSteps(ArrayList<String> steps) {
		this.steps = steps;
	}

}
