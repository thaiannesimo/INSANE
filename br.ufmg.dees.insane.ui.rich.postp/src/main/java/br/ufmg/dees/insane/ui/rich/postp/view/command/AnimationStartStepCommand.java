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

import java.text.DecimalFormat;
import java.util.ArrayList;

import javax.swing.JInternalFrame;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.controller.PostpController;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

/**
 * @author Samuel Penna, Roque Pitangueira
 * @since January 2004
 */
public class AnimationStartStepCommand implements Command {

	private InternalInterfacePostp parent;
	private Thread thread;

	/** Creates new GridCommand. */
	public AnimationStartStepCommand(JInternalFrame parent) {
		this.parent = (InternalInterfacePostp) parent;
	}

	/** Creates new GridCommand. */
	public AnimationStartStepCommand() {

	}

	public synchronized void execute() {
		if (((PostpViewState) this.parent.getView().getViewState()).isDeformedOn()) {
			if (this.parent.getModel().getStepValue(StepPostp.getSolutionType()).equals("StaticEquilibriumPath")) {
				StartStaticEquilibriumPath start = new StartStaticEquilibriumPath(this.parent);
				thread = new Thread(start);
				thread.start();
			} else if (this.parent.getModel().getStepValue(StepPostp.getSolutionType()).equals("DirectIntegration")) {
				StartStaticEquilibriumPath start = new StartStaticEquilibriumPath(this.parent);
				thread = new Thread(start);
				thread.start();
			} else if (this.parent.getModel().getStepValue(StepPostp.getSolutionType()).equals("ModalVibration")) {
				// ((PostpController)this.parent.getView().getController()).getModalAnalysisComposer().reset();
				((PostpController) this.parent.getView().getController()).getModalAnalysisComposer().getVisualizable().setIsOn(true);
				((PostpViewState) this.parent.getView().getViewState()).getMeshVisualizable().setMeshStateOnOff(false);
				((PostpViewState) this.parent.getView().getViewState()).setAnimationActiveted(true);
				StartModalVibration start = new StartModalVibration(this.parent);
				thread = new Thread(start);
				thread.start();
			} else {
				StartStaticEquilibriumPath start = new StartStaticEquilibriumPath(this.parent);
				thread = new Thread(start);
				thread.start();
			}
		} else {
			String message = "You must set Deformed shape!";
			JOptionPane.showMessageDialog(this.parent.getOwner(), message, "Error Message", JOptionPane.ERROR_MESSAGE);
		}
	}

	public void undo() {
	}

	public void redo() {
	}

	public InternalInterfacePostp getParent() {
		return parent;
	}

	public void setParent(InternalInterfacePostp parent) {
		this.parent = parent;
	}

}

class StartStaticEquilibriumPath implements Runnable {

	private InternalInterfacePostp parent;
	private PostpModel postpModel = new PostpModel();
	private StepPostp stepPostp = new StepPostp();
	private DecimalFormat fmt = new DecimalFormat();
	private ArrayList<String> steps;
	private StepPostp current;

	public StartStaticEquilibriumPath(InternalInterfacePostp parent) {
		this.parent = parent;
	}

	public synchronized void run() {
		int index = 0;
		int cont = 0;

		if (((PostpViewState) parent.getView().getViewState()).isOnMemoryOpt()) {
			((PostpViewState) parent.getView().getViewState()).setAnimationActiveted(true);
			while (((PostpViewState) parent.getView().getViewState()).isAnimationActiveted()) {
				current = (this.parent.getModel());
				index = this.parent.getPostpModel().getStepList().indexOf(current);
				cont = (int) InternalInterfacePostp.getCurrentStepField().getValue();
				while (index < this.parent.getPostpModel().getStepList().size() - 1) {
					if (((PostpViewState) parent.getView().getViewState()).isAnimationActiveted()) {

						InternalInterfacePostp.getCurrentStepField().setValue(cont);
						this.parent.setStep((this.parent.getPostpModel().getStepList().get(index)));
						try {
							Thread.sleep(100);
						} catch (Exception e) {

						}
						index++;
						cont++;
					} else {
						InternalInterfacePostp.getCurrentStepField().setValue(1);
						this.parent.setStep((this.parent.getPostpModel().getStepList().get(0)));
						break;
					}
				}
				InternalInterfacePostp.getCurrentStepField().setValue(this.parent.getPostpModel().getStepList().size());
				this.parent.setStep((this.parent.getPostpModel().getStepList().get(this.parent.getPostpModel().getStepList().size() - 1)));
				current = (this.parent.getModel());
				index = this.parent.getPostpModel().getStepList().indexOf(current);
				cont = (int) InternalInterfacePostp.getCurrentStepField().getValue();
				while (index != 0) {
					if (((PostpViewState) parent.getView().getViewState()).isAnimationActiveted()) {
						InternalInterfacePostp.getCurrentStepField().setValue(cont);
						this.parent.setStep((this.parent.getPostpModel().getStepList().get(index)));
						try {
							Thread.sleep(100);
						} catch (Exception e) {

						}
						index--;
						cont--;
					} else {
						InternalInterfacePostp.getCurrentStepField().setValue(1);
						this.parent.setStep((this.parent.getPostpModel().getStepList().get(0)));
						break;
					}
				}
				InternalInterfacePostp.getCurrentStepField().setValue(1);
				this.parent.setStep((this.parent.getPostpModel().getStepList().get(0)));
			}
		}
		// else if(((PostpViewState)parent.getView().getViewState()).getLoadViewState().isOnDiskOpt()){
		// ((PostpViewState)parent.getView().getViewState()).getStepState().setAnimationActiveted(true);
		// while(((PostpViewState)parent.getView().getViewState()).getStepState().isAnimationActiveted()){

		// steps = ((PostpViewState)this.parent.getView().getViewState()).getLoadViewState().getStepLoaded();
		// PostpPersistenceAsXML p = new PostpPersistenceAsXML();
		// int currentStep = (int)InternalInterfacePostp.getCurrentStepField().getValue();

		// while(currentStep < steps.size()){
		// if(((PostpViewState)parent.getView().getViewState()).getStepState().isAnimationActiveted()){
		// p = new PostpPersistenceAsXML();
		// p.fillInsaneFromFile(steps.get(currentStep - 1));
		// stepPostp = new StepPostp();
		// stepPostp = p.getStep();
		// postpModel = new PostpModel();
		// postpModel.addStep(stepPostp);
		// parent.setStep(postpModel.getStepList().get(0));
		// parent.setPostpModel(postpModel);
		// currentStep++;
		// try{
		// Thread.sleep(100);
		// }catch(Exception e){

		// }
		// }else{
		// currentStep = 1;
		// p = new PostpPersistenceAsXML();
		// p.fillInsaneFromFile(steps.get(currentStep - 1));
		// stepPostp = new StepPostp();
		// stepPostp = p.getStep();
		// postpModel = new PostpModel();
		// postpModel.addStep(stepPostp);
		// parent.setStep(postpModel.getStepList().get(0));
		// parent.setPostpModel(postpModel);
		// InternalInterfacePostp.getCurrentStepField().setValue(currentStep);
		// break;
		// }
		// }

		// currentStep = steps.size();
		// InternalInterfacePostp.getCurrentStepField().setValue(currentStep);
		// p = new PostpPersistenceAsXML();
		// p.fillInsaneFromFile(steps.get(currentStep - 1));
		// stepPostp = new StepPostp();
		// stepPostp = p.getStep();
		// postpModel = new PostpModel();
		// postpModel.addStep(stepPostp);
		// parent.setStep(postpModel.getStepList().get(0));
		// parent.setPostpModel(postpModel);
		// currentStep--;

		// while(currentStep != 0){
		// if(((PostpViewState)parent.getView().getViewState()).getStepState().isAnimationActiveted()){
		// p = new PostpPersistenceAsXML();
		// p.fillInsaneFromFile(steps.get(currentStep - 1));
		// stepPostp = new StepPostp();
		// stepPostp = p.getStep();
		// postpModel = new PostpModel();
		// postpModel.addStep(stepPostp);
		// parent.setStep(postpModel.getStepList().get(0));
		// parent.setPostpModel(postpModel);
		// InternalInterfacePostp.getCurrentStepField().setValue(currentStep);
		// currentStep--;
		// try{
		// Thread.sleep(100);
		// }catch(Exception e){

		// }
		// }else{
		// currentStep = 1;
		// p = new PostpPersistenceAsXML();
		// p.fillInsaneFromFile(steps.get(currentStep - 1));
		// stepPostp = new StepPostp();
		// stepPostp = p.getStep();
		// postpModel = new PostpModel();
		// postpModel.addStep(stepPostp);
		// parent.setStep(postpModel.getStepList().get(0));
		// parent.setPostpModel(postpModel);
		// InternalInterfacePostp.getCurrentStepField().setValue(currentStep);
		// break;
		// }

		// }
		// currentStep = 1;
		// p = new PostpPersistenceAsXML();
		// p.fillInsaneFromFile(steps.get(currentStep - 1));
		// stepPostp = new StepPostp();
		// stepPostp = p.getStep();
		// postpModel = new PostpModel();
		// postpModel.addStep(stepPostp);
		// parent.setStep(postpModel.getStepList().get(0));
		// parent.setPostpModel(postpModel);
		// InternalInterfacePostp.getCurrentStepField().setValue(currentStep);
		// }

		// }

	}

	/**
	 * @return the parent
	 */
	public InternalInterfacePostp getParent() {
		return parent;
	}

	/**
	 * @param parent the parent to set
	 */
	public void setParent(InternalInterfacePostp parent) {
		this.parent = parent;
	}

	/**
	 * @return the postpModel
	 */
	public PostpModel getPostpModel() {
		return postpModel;
	}

	/**
	 * @param postpModel the postpModel to set
	 */
	public void setPostpModel(PostpModel postpModel) {
		this.postpModel = postpModel;
	}

	/**
	 * @return the stepPostp
	 */
	public StepPostp getStepPostp() {
		return stepPostp;
	}

	/**
	 * @param stepPostp the stepPostp to set
	 */
	public void setStepPostp(StepPostp stepPostp) {
		this.stepPostp = stepPostp;
	}

	/**
	 * @return the fmt
	 */
	public DecimalFormat getFmt() {
		return fmt;
	}

	/**
	 * @param fmt the fmt to set
	 */
	public void setFmt(DecimalFormat fmt) {
		this.fmt = fmt;
	}

	/**
	 * @return the steps
	 */
	public ArrayList<String> getSteps() {
		return steps;
	}

	/**
	 * @param steps the steps to set
	 */
	public void setSteps(ArrayList<String> steps) {
		this.steps = steps;
	}

	/**
	 * @return the current
	 */
	public StepPostp getCurrent() {
		return current;
	}

	/**
	 * @param current the current to set
	 */
	public void setCurrent(StepPostp current) {
		this.current = current;
	}
} // End of this thread

class StartModalVibration extends Thread {

	private InternalInterfacePostp parent;

	public StartModalVibration(InternalInterfacePostp parent) {
		this.parent = parent;
	}

	/** {@inheritDoc} */
	@Override
	@SuppressWarnings("deprecation")
	public synchronized void run() {
		while (((PostpViewState) this.parent.getView().getViewState()).isAnimationActiveted()) {
			parent.getView().getController().compose();
			parent.getView().getDrawingArea().repaint();
			try {
				Thread.sleep(100);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			if (!((PostpViewState) this.parent.getView().getViewState()).isAnimationActiveted()) {
				this.stop();
			}
		}
	}

	/**
	 * @return the parent
	 */
	public InternalInterfacePostp getParent() {
		return parent;
	}

	/**
	 * @param parent the parent to set
	 */
	public void setParent(InternalInterfacePostp parent) {
		this.parent = parent;
	}

}

