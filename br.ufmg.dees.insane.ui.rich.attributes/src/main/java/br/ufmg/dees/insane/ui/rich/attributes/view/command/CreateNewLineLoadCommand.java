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

package br.ufmg.dees.insane.ui.rich.attributes.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.ui.rich.attributes.view.dialog.CreateNewLineLoadDialog;
import br.ufmg.dees.insane.ui.rich.attributes.view.dialog.LoadingElementsDistributedDialog;

/**
 * A command to open the CreateNewLineLoadDialog.
 * 
 * @author Debora Cordeiro
 * @since 28 oct 2009
 */
public class CreateNewLineLoadCommand implements Command {

  private InternalInterface intFrame;
  private LoadingElementsDistributedDialog dlg;

  /**
   * Constructor.
   * @param parent The parent InternalInterface
   * @param dlg the dialog
   */
  public CreateNewLineLoadCommand(InternalInterface parent, LoadingElementsDistributedDialog dlg) {
    this.intFrame = parent;
    this.dlg = dlg;
  }

  @Override
  public void execute() {
    CreateNewLineLoadDialog dlg1 = new CreateNewLineLoadDialog(intFrame, dlg);
    dlg1.setVisible(true);
  }

  /** Impossible to redo - Not implemented. */
  public void redo() {

  }

  /** Impossible to undo - Not implemented. */
  public void undo() {

  }
}
