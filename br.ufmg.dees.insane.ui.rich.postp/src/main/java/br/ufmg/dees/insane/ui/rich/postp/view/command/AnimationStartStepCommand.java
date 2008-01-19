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
 * Command to control the animation interaction.
 * @author Samuel Silva Penna, Roque Pitangueira
 * @since December 2006
 */
public class AnimationStartStepCommand implements Command {

	private InternalInterfacePostp parent;
	private Thread thread;

	/**
	 * The Constructor method for this class.
	 * @param parent The parent interface.
	 */
	public AnimationStartStepCommand(JInternalFrame parent) {
		this.parent = (InternalInterfacePostp) parent;
	}

	/**
	 * The Constructor method for this class.
	 */
	public AnimationStartStepCommand() {

	}

	/** {@inheritDoc} */
	@Override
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

	/**The method return the getThread.
	 * @return the thread
	 */
	public Thread getThread() {
		return thread;
	}

	/**The method sets the Thread.
	 * @param thread the thread to set
	 */
	public void setThread(Thread thread) {
		this.thread = thread;
	}

	

} // End of this class


/**
 * This inner class controls the animation for a static equilibrium path.
 * @author Samuel Silva Penna, Roque Pitangueira
 * @since December 2006
 */
class StartStaticEquilibriumPath implements Runnable {

	private InternalInterfacePostp parent;
	private PostpModel postpModel = new PostpModel();
	private StepPostp stepPostp = new StepPostp();
	private DecimalFormat fmt = new DecimalFormat();
	private ArrayList<String> steps;
	private StepPostp current;

	/**
	 * The Constructor method for this class.
	 * @param parent The parent interface
	 */
	public StartStaticEquilibriumPath(InternalInterfacePostp parent) {
		this.parent = parent;
	}

	/** {@inheritDoc} */
	@Override
	public synchronized void run() {
		int index = 0;
		int cont = 0;

		//if (((PostpViewState) parent.getView().getViewState()).isOnMemoryOpt()) {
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
		//}
		// else
		// if(((PostpViewState)parent.getView().getViewState()).getLoadViewState().isOnDiskOpt()){
		// ((PostpViewState)parent.getView().getViewState()).getStepState().setAnimationActiveted(true);
		// while(((PostpViewState)parent.getView().getViewState()).getStepState().isAnimationActiveted()){

		// steps =
		// ((PostpViewState)this.parent.getView().getViewState()).getLoadViewState().getStepLoaded();
		// PostpPersistenceAsXML p = new PostpPersistenceAsXML();
		// int currentStep =
		// (int)InternalInterfacePostp.getCurrentStepField().getValue();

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

	/**The method return the getFmt.
	 * @return the fmt
	 */
	public DecimalFormat getFmt() {
		return fmt;
	}

	/**The method sets the DecimalFormat.
	 * @param fmt the fmt to set
	 */
	public void setFmt(DecimalFormat fmt) {
		this.fmt = fmt;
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

	/**The method return the getCurrent.
	 * @return the current
	 */
	public StepPostp getCurrent() {
		return current;
	}

	/**The method sets the StepPostp.
	 * @param current the current to set
	 */
	public void setCurrent(StepPostp current) {
		this.current = current;
	}
	
} // End of this thread

/**
 * This inner class controls the animation for a modal analysis.
 * @author Samuel Silva Penna, Roque Pitangueira
 * @since December 2006
 */
class StartModalVibration extends Thread {

	private InternalInterfacePostp parent;

	/**
	 * The Constructor method for this class.
	 * @param parent The parent interface
	 */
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

} // End of this thread

