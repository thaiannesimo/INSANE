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

package br.ufmg.dees.insane.commons.command;

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.SetLimitsDialog;

/**
 * This class is a implementation of the interface Command.
 * 
 * @author Debora Cordeiro, Samuel Penna, Roque Pitangueira
 * @see br.ufmg.dees.insane.commons.command.Commad
 */
public class LimitsDialogCommand implements Command {

  private InternalInterface parent;

  /**
   * The constructor.
   */
  public LimitsDialogCommand() {

  }

  /**
   * The constructor.
   * 
   * @param parent the InternalInterfaceCrossSection
   */
  public LimitsDialogCommand(InternalInterface parent) {
    this.parent = parent;
  }

  @Override
  public void execute() {
    SetLimitsDialog dlg = new SetLimitsDialog(parent, (IView) parent.getView());
    dlg.setVisible(true);
  }

  /**
   * Impossible to undo - not implemented.
   */
  public void undo() {
  }

  /**
   * Impossible to redo - not implemented.
   */
  public void redo() {
  }

  /**
   * Returns the parent.
   * @return the parent
   */
  public InternalInterface getParent() {
    return parent;
  }

  /**
   * Sets the parent.
   * @param parent the parent to set
   */
  public void setParent(InternalInterface parent) {
    this.parent = parent;
  }

}