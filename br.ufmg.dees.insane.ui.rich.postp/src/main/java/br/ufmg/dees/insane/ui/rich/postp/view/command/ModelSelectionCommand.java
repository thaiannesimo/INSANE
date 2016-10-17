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
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.ui.rich.postp.view.dialog.ModelSelectionDialog;

import java.util.ArrayList;

/**
 * Command to select a modelo to show.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since January 2005
 */
public class ModelSelectionCommand implements Command {

  private InsaneInterface parent;
  private InternalInterface intFrame;

  /**
   * The Constructor method for this class.
   * 
   * @param intFrame The parent internal interface.
   */
  public ModelSelectionCommand(InternalInterface intFrame) {
    this.intFrame = intFrame;
  }

  /**
   * The Constructor method for this class.
   * 
   * @param parent The parent interface.
   */
  public ModelSelectionCommand(InsaneInterface parent) {
    this.parent = parent;
  }

  /** {@inheritDoc} */
  public void execute() {
    if (parent != null) {
      ModelSelectionDialog dlg = new ModelSelectionDialog(parent);
      dlg.setVisible(true);
    }
    if (intFrame != null) {
      ModelSelectionDialog dlg = new ModelSelectionDialog((InsaneInterface) intFrame.getOwner());
      dlg.setVisible(true);
    }
  }

  /**
   * Check if a key is in an specified list.
   * 
   * @param list The list.
   * @param s The specified key.
   * @return true or false.
   */
  public boolean checkKey(ArrayList<String> list, String s) {
    for (int i = 0; i < list.size(); i++) {
      if ((list.get(i)).equals(s)) {
        return true;
      }
    }
    return false;
  }

  /** {@inheritDoc} */
  public void undo() {

  }

  /** {@inheritDoc} */
  public void redo() {

  }

}
