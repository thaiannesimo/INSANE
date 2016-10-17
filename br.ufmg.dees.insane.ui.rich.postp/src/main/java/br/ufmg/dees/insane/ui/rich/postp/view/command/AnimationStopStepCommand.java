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
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.controller.PostpController;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

import javax.swing.JInternalFrame;

/**
 * Command to control the animation interaction.
 * 
 * @author Samuel Silva Penna, Roque Pitangueira
 * @since December 2006
 */
public class AnimationStopStepCommand implements Command {

  private GeneralInternalInterfacePostp parent;

  /**
   * The Constructor method for this class.
   * 
   * @param parent The parent interface.
   */
  public AnimationStopStepCommand(JInternalFrame parent) {
    this.parent = (GeneralInternalInterfacePostp) parent;
  }

  /**
   * The Constructor method for this class.
   */
  public AnimationStopStepCommand() {

  }

  /** {@inheritDoc} */
  public void execute() {
    ((PostpController) ((IView) this.parent.getView()).getController()).getModalAnalysisComposer().reset();
    ((PostpViewState) ((IView) this.parent.getView()).getViewState()).setAnimationActiveted(false);
    ((PostpViewState) ((IView) this.parent.getView()).getViewState()).getMeshVisualizable().setMeshStateOnOff(true);
    ((IView) this.parent.getView()).getController().compose();
    ((IView) this.parent.getView()).getDrawingArea().display();
  }

  /** {@inheritDoc} */
  public void undo() {
  }

  /** {@inheritDoc} */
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

}
