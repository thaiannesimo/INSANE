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

package br.ufmg.dees.insane.ui.rich.full.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.full.view.dialog.NewStartMenuDialog;

/**
 * A command to open a new star menu.
 */
public class NewStartMenuCommand implements Command {

  private InsaneInterface frame;
  private NewStartMenuDialog dlg;

  /**
   * The constructor of this class.
   * 
   * @param frame frame.
   */
  public NewStartMenuCommand(InsaneInterface frame) {
    this.frame = frame;
  }

  /**
   * open the menu.
   */
  public void execute() {
    dlg = new NewStartMenuDialog(frame);
    dlg.setVisible(true);
  }

  /**
   * Returns the dialog.
   * @return the dialog
   */
  public NewStartMenuDialog getDialog() {
    return dlg;
  }

  /**
   * set the dialog.
   * 
   * @param dialog dlg
   */
  public void setDialog(NewStartMenuDialog dialog) {
    this.dlg = dialog;
  }

  /**
   * Impossible to undo - Not implemented.
   */
  public void undo() {
  }

  /**
   * Impossible to redo - Not implemented.
   */
  public void redo() {
  }
}
