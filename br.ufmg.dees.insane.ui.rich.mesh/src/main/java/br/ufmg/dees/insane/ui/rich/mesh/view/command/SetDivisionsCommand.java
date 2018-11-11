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

package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.SetDivisionsNonSelectedDialog;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.SetDivisionsSelectedDialog;

/**
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel Silva Penna
 * @since September, 2014.
 */
public class SetDivisionsCommand implements Command {

  private InternalInterface intFrame;
  private Controller controller;

  /**
   * Constructor.
   * @param parent parent InternalInterface
   */
  public SetDivisionsCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    controller.deSelectAll();
  }

  /**
   * @see br.ufmg.dees.insane.commons.command.Command#execute()
   */
  public void execute() {

    int e = controller.getSelectedEdgesList().size();

    if (e != 0) {

      SetDivisionsSelectedDialog dlg = new SetDivisionsSelectedDialog(intFrame, false);
      dlg.setVisible(true);

    } else {
      new SetDivisionsNonSelectedDialog(intFrame).execute();
    }

  }

  /**
   * @see br.ufmg.dees.insane.commons.command.Command#undo()
   */
  public void undo() {

  }

  /**
   * @see br.ufmg.dees.insane.commons.command.Command#redo()
   */
  public void redo() {

  }

}
