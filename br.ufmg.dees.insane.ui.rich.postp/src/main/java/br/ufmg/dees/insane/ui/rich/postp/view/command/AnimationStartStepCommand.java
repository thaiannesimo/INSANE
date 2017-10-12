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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

import java.text.DecimalFormat;
import java.util.ArrayList;

import javax.swing.JInternalFrame;

/**
 * Command to control the animation interaction.
 * 
 * @author Samuel Silva Penna, Roque Pitangueira
 * @since December 2006
 */
public class AnimationStartStepCommand implements Command {

  private GeneralInternalInterfacePostp parent;
  private Thread thread;
  private StepForwardCommand sf = new StepForwardCommand();

  /**
   * The Constructor method for this class.
   * 
   * @param parent The parent interface.
   */
  public AnimationStartStepCommand(JInternalFrame parent) {
    this.parent = (GeneralInternalInterfacePostp) parent;
  }

  /**
   * The Constructor method for this class.
   */
  public AnimationStartStepCommand() {

  }

  @Override
  public synchronized void execute() {
    // if (((PostpViewStateJOGL) ((IViewJOGL)
    // this.parent.getView()).getViewStateJOGL()).isDeformedOn()) {
    // if (this.parent.getModel().getStepValue(StepPostp.getSolutionType())
    // ==
    // "StaticEquilibriumPath") {
    // StartStaticEquilibriumPath start = new
    // StartStaticEquilibriumPath(this.parent);
    // ((PostpViewStateJOGL) ((IViewJOGL)
    // this.parent.getView()).getViewStateJOGL()).setAnimationActiveted(true);
    // thread = new Thread(start);
    // thread.start();
    // } else if
    // (this.parent.getModel().getStepValue(StepPostp.getSolutionType()) ==
    // "NewmarkBeta") {
    // StartStaticEquilibriumPath start = new
    // StartStaticEquilibriumPath(this.parent);
    // ((PostpViewStateJOGL) ((IViewJOGL)
    // this.parent.getView()).getViewStateJOGL()).setAnimationActiveted(true);
    // thread = new Thread(start);
    // thread.start();
    // } else if
    // (this.parent.getModel().getStepValue(StepPostp.getSolutionType()).equals("ModalVibration"))
    // {
    // // ((PostpJOGLController)
    // //
    // ((IViewJOGL)this.parent.getView()).getControllerJOGL())).getModalAnalysisComposer
    // // ().getVisualizable().setIsOn(true);
    // ((PostpViewStateJOGL) ((IViewJOGL)
    // this.parent.getView()).getViewStateJOGL()).getMeshVisualizable().setMeshStateOnOff(false);
    // ((PostpViewStateJOGL) ((IViewJOGL)
    // this.parent.getView()).getViewStateJOGL()).setAnimationActiveted(true);
    // StartModalVibration start = new StartModalVibration(this.parent);
    // thread = new Thread(start);
    // thread.start();
    // } else {
    // StartStaticEquilibriumPath start = new
    // StartStaticEquilibriumPath(this.parent);
    // ((PostpViewStateJOGL) ((IViewJOGL)
    // this.parent.getView()).getViewStateJOGL()).setAnimationActiveted(true);
    // thread = new Thread(start);
    // thread.start();
    // }
    // } else {
    // String message = "You must set Deformed shape!";
    // JOptionPane.showMessageDialog(this.parent.getOwner(), message,
    // "Error Message",
    // JOptionPane.ERROR_MESSAGE);
    // }

    ((PostpViewState) ((IView) this.parent.getView()).getViewState()).setAnimationActiveted(true);
    StartStaticEquilibriumPath start = new StartStaticEquilibriumPath(parent);
    start.setSf(sf);
    thread = new Thread(start);
    thread.start();

  }

  @Override
  public void undo() {
  }

  @Override
  public void redo() {
  }

  /**
   * The method return the getParent.
   * 
   * @return the parent
   */
  public GeneralInternalInterfacePostp getParent() {
    return parent;
  }

  /**
   * The method sets the InternalInterfacePostp.
   * 
   * @param parent the parent to set
   */
  public void setParent(GeneralInternalInterfacePostp parent) {
    this.parent = parent;
  }

  /**
   * The method return the getThread.
   * 
   * @return the thread
   */
  public Thread getThread() {
    return thread;
  }

  /**
   * The method sets the Thread.
   * 
   * @param thread the thread to set
   */
  public void setThread(Thread thread) {
    this.thread = thread;
  }

  /**
   * This inner class controls the animation for a static equilibrium path.
   * 
   * @author Samuel Silva Penna, Roque Pitangueira
   * @since December 2006
   */
  class StartStaticEquilibriumPath extends Thread {
  
    private GeneralInternalInterfacePostp parent;
    private PostpModel postpModel = new PostpModel();
    private StepPostp stepPostp = new StepPostp();
    private DecimalFormat fmt = new DecimalFormat();
    private ArrayList<String> steps;
    private StepPostp current;
    private StepForwardCommand sf;
  
    /**
     * The Constructor method for this class.
     * 
     * @param parent The parent interface
     */
    public StartStaticEquilibriumPath(GeneralInternalInterfacePostp parent) {
      this.parent = parent;
    }
  
    @Override
    public synchronized void run() {
      while (((PostpViewState) ((IView) this.parent.getView()).getViewState()).isAnimationActiveted()) {
        int index = (int) Integer.parseInt(GeneralInternalInterfacePostp.getCurrentStepField().getText());
        int cont = (int) Integer.parseInt(GeneralInternalInterfacePostp.getCurrentStepField().getText());
        if (index == this.parent.getPostpModel().getModelList().size() - 1) {
          cont = 0;
          GeneralInternalInterfacePostp.getCurrentStepField()
              .setText((this.parent.getPostpModel().getModelList().get(cont)).getLabel());
          this.parent.setStep((this.parent.getPostpModel().getModelList().get(index)).getModel());
        } else {
          cont += 1;
          GeneralInternalInterfacePostp.getCurrentStepField()
              .setText((this.parent.getPostpModel().getModelList().get(cont)).getLabel());
          this.parent.setStep((this.parent.getPostpModel().getModelList().get(cont)).getModel());
        }
        GeneralInternalInterfacePostp.getCurrentStepField().setText("" + cont);
        ((IView) this.parent.getView()).getController().compose();
        ((IView) this.parent.getView()).getDrawingArea().display();
  
        try {
          Thread.sleep(100);
        } catch (Exception e) {
          //does nothing
        }
      }
  
      // int index = 0;
      // int cont = 0;
      // String stepLabel;
      //
      // while (((PostpViewStateJOGL) ((IViewJOGL)
      // this.parent.getView()).getViewStateJOGL()).isAnimationActiveted()) {
      // current = (this.parent.getModel());
      // index = this.parent.getPostpModel().getStepList().indexOf(current);
      // cont = (int)
      // InternalInterfacePostpJOGL.getCurrentStepField().getValue();
      // while (index < this.parent.getPostpModel().getStepList().size() - 1)
      // {
      // if (((PostpViewStateJOGL) ((IViewJOGL)
      // this.parent.getView()).getViewStateJOGL()).isAnimationActiveted()) {
      // stepLabel =
      // (this.parent.getPostpModel().getStepList().get(index)).getLabel();
      // InternalInterfacePostpJOGL.getCurrentStepField().setText(stepLabel);
      // this.parent.setStep((this.parent.getPostpModel().getStepList().get(index)));
      // try {
      // Thread.sleep(100);
      // } catch (Exception e) {
      //
      // }
      // index++;
      // cont++;
      // } else {
      // InternalInterfacePostpJOGL.getCurrentStepField().setValue(1);
      // this.parent.setStep((this.parent.getPostpModel().getStepList().get(0)));
      // break;
      // }
      //
      // }
      //
      // InternalInterfacePostpJOGL.getCurrentStepField().setValue(this.parent.getPostpModel().getStepList().size());
      // this.parent.setStep((this.parent.getPostpModel().getStepList().get(this.parent.getPostpModel().getStepList().size()
      // - 1)));
      // current = (this.parent.getModel());
      // index = this.parent.getPostpModel().getStepList().indexOf(current);
      // cont = (int)
      // InternalInterfacePostpJOGL.getCurrentStepField().getValue();
      //
      // while (index != 0) {
      // if (((PostpViewStateJOGL) ((IViewJOGL)
      // this.parent.getView()).getViewStateJOGL()).isAnimationActiveted()) {
      // stepLabel =
      // (this.parent.getPostpModel().getStepList().get(index)).getLabel();
      // InternalInterfacePostpJOGL.getCurrentStepField().setText(stepLabel);
      // this.parent.setStep((this.parent.getPostpModel().getStepList().get(index)));
      // try {
      // Thread.sleep(100);
      // } catch (Exception e) {
      //
      // }
      // index--;
      // cont--;
      // } else {
      // InternalInterfacePostpJOGL.getCurrentStepField().setValue(1);
      // this.parent.setStep((this.parent.getPostpModel().getStepList().get(0)));
      // break;
      // }
      // }
      // InternalInterfacePostpJOGL.getCurrentStepField().setValue(1);
      // this.parent.setStep((this.parent.getPostpModel().getStepList().get(0)));
      // }
  
    }
  
    /**
     * The method return the getParent.
     * 
     * @return the parent
     */
    public GeneralInternalInterfacePostp getParent() {
      return parent;
    }
  
    /**
     * The method sets the InternalInterfacePostp.
     * 
     * @param parent the parent to set
     */
    public void setParent(GeneralInternalInterfacePostp parent) {
      this.parent = parent;
    }
  
    /**
     * The method return the getPostpModel.
     * 
     * @return the postpModel
     */
    public PostpModel getPostpModel() {
      return postpModel;
    }
  
    /**
     * The method sets the PostpModel.
     * 
     * @param postpModel the postpModel to set
     */
    public void setPostpModel(PostpModel postpModel) {
      this.postpModel = postpModel;
    }
  
    /**
     * The method return the getStepPostp.
     * 
     * @return the stepPostp
     */
    public StepPostp getStepPostp() {
      return stepPostp;
    }
  
    /**
     * The method sets the StepPostp.
     * 
     * @param stepPostp the stepPostp to set
     */
    public void setStepPostp(StepPostp stepPostp) {
      this.stepPostp = stepPostp;
    }
  
    /**
     * The method return the getFmt.
     * 
     * @return the fmt
     */
    public DecimalFormat getFmt() {
      return fmt;
    }
  
    /**
     * The method sets the DecimalFormat.
     * 
     * @param fmt the fmt to set
     */
    public void setFmt(DecimalFormat fmt) {
      this.fmt = fmt;
    }
  
    /**
     * The method return the getSteps.
     * 
     * @return the steps
     */
    public ArrayList<String> getSteps() {
      return steps;
    }
  
    /**
     * The method sets the ArrayList.
     * 
     * @param steps the steps to set
     */
    public void setSteps(ArrayList<String> steps) {
      this.steps = steps;
    }
  
    /**
     * The method return the getCurrent.
     * 
     * @return the current
     */
    public StepPostp getCurrent() {
      return current;
    }
  
    /**
     * The method sets the StepPostp.
     * 
     * @param current the current to set
     */
    public void setCurrent(StepPostp current) {
      this.current = current;
    }
  
    /**
     * Return the Command.
     * 
     * @return the cmd the Command.
     */
    public StepForwardCommand getSf() {
      return sf;
    }
  
    /**
     * Set the Command to cmd.
     * 
     * @param sf the cmd to set
     */
    public void setSf(StepForwardCommand sf) {
      this.sf = sf;
    }
  
  }
  
  /**
   * This inner class controls the animation for a modal analysis.
   * 
   * @author Samuel Silva Penna, Roque Pitangueira
   * @since December 2006
   */
  class StartModalVibration extends Thread {
  
    private GeneralInternalInterfacePostp parent;
    private boolean isRunning = false;
  
    /**
     * The Constructor method for this class.
     * 
     * @param parent The parent interface
     */
    public StartModalVibration(GeneralInternalInterfacePostp parent) {
      this.parent = parent;
    }
  
    @Override
    public synchronized void run() {
      while (((PostpViewState) ((IView) this.parent.getView()).getViewState()).isAnimationActiveted()) {
        parent.getView().getController().compose();
        parent.getView().getDrawingArea().display();
        try {
          Thread.sleep(100);
        } catch (InterruptedException e) {
          e.printStackTrace();
        }
        if (!((PostpViewState) ((IView) this.parent.getView()).getViewState()).isAnimationActiveted()) {
          this.isRunning = false;
        }
      }
    }
  
    @Override
    public void start() {
      super.start();
      this.isRunning = true;
    }
  
    /**
     * The method returns the parent.
     * 
     * @return the parent
     */
    public GeneralInternalInterfacePostp getParent() {
      return parent;
    }
  
    /**
     * The method sets the InternalInterfacePostp.
     * 
     * @param parent the parent to set
     */
    public void setParent(GeneralInternalInterfacePostp parent) {
      this.parent = parent;
    }
  
    /**
     * Returns if is running.
     * @return the isRunning
     */
    public boolean isRunning() {
      return isRunning;
    }
  
    /**
     * Sets if is running.
     * @param isRunning the isRunning to set
     */
    public void setRunning(boolean isRunning) {
      this.isRunning = isRunning;
    }
  
  }
  
  /**
   * This inner class controls the animation for a modal analysis.
   * 
   * @author Samuel Silva Penna, Roque Pitangueira
   * @since December 2006
   */
  class StartNonLinearAnalysis extends Thread {
  
    private GeneralInternalInterfacePostp parent;
    private boolean isRunning = false;
  
    /**
     * The Constructor method for this class.
     * 
     * @param parent The parent interface
     */
    public StartNonLinearAnalysis(GeneralInternalInterfacePostp parent) {
      this.parent = parent;
    }
  
    @Override
    public synchronized void run() {
      while (((PostpViewState) ((IView) this.parent.getView()).getViewState()).isAnimationActiveted()) {
        parent.getView().getController().compose();
        parent.getView().getDrawingArea().display();
        try {
          Thread.sleep(100);
        } catch (InterruptedException e) {
          e.printStackTrace();
        }
        if (!((PostpViewState) ((IView) this.parent.getView()).getViewState()).isAnimationActiveted()) {
          this.isRunning = false;
        }
      }
    }
  
    @Override
    public void start() {
      super.start();
      this.isRunning = true;
    }
  
    /**
     * The method returns the parent.
     * 
     * @return the parent
     */
    public GeneralInternalInterfacePostp getParent() {
      return parent;
    }
  
    /**
     * The method sets the InternalInterfacePostp.
     * 
     * @param parent the parent to set
     */
    public void setParent(GeneralInternalInterfacePostp parent) {
      this.parent = parent;
    }
  
    /**
     * Returns if is running.
     * @return the isRunning
     */
    public boolean isRunning() {
      return isRunning;
    }
  
    /**
     * Sets if is running.
     * @param isRunning the isRunning to set
     */
    public void setRunning(boolean isRunning) {
      this.isRunning = isRunning;
    }
  
  }

}