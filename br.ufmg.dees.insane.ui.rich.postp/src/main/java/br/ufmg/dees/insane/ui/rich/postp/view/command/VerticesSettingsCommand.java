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
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.dialog.VerticesSettingsDialog;

/**
 * Creates and load the vetices settings dialog.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @see br.ufmg.dees.insane.commons.command.Command
 * @since December 2006.
 */
public class VerticesSettingsCommand implements Command {

  private GeneralInternalInterfacePostp intFrame;
  private StepPostp model;
  private PostpModel postpModel;

  /**
   * The Constructor method for this class.
   * 
   * @param parent The parent interface
   */
  public VerticesSettingsCommand(GeneralInternalInterfacePostp parent) {
    this.intFrame = parent;
  }

  /** {@inheritDoc} */

  public void execute() {
    VerticesSettingsDialog dlg = new VerticesSettingsDialog(intFrame, true);
    dlg.setVisible(true);
  }

  /** {@inheritDoc} */

  public void undo() {

  }

  /** {@inheritDoc} */

  public void redo() {

  }

  /**
   * The method return the model.
   * 
   * @return Returns The model.
   */
  public StepPostp getModel() {
    return model;
  }

  /**
   * The method set the field model from the parameter model.
   * 
   * @param model The model to set.
   */
  public void setModel(StepPostp model) {
    this.model = model;
  }

  /**
   * The method return the postpModel.
   * 
   * @return Returns The postpModel.
   */
  public PostpModel getPostpModel() {
    return postpModel;
  }

  /**
   * The method set the field postpModel from the parameter postpModel.
   * 
   * @param postpModel The postpModel to set.
   */
  public void setPostpModel(PostpModel postpModel) {
    this.postpModel = postpModel;
  }

  /**
   * The method return the getIntFrame.
   * 
   * @return the intFrame
   */
  public GeneralInternalInterfacePostp getIntFrame() {
    return intFrame;
  }

  /**
   * The method sets the InternalInterfacePostp.
   * 
   * @param intFrame the intFrame to set
   */
  public void setIntFrame(GeneralInternalInterfacePostp intFrame) {
    this.intFrame = intFrame;
  }

}
