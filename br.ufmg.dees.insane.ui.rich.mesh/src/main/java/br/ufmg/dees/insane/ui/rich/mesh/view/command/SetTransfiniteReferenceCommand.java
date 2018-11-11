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
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.SetTransfiniteReferenceDialog;

import javax.swing.JOptionPane;

/**
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel Silva Penna
 * @since May, 2016.
 */
public class SetTransfiniteReferenceCommand implements Command {

  private InternalInterface intFrame;
  private Controller controller;

  /**
   * Constructor.
   * @param parent parent InternalInterface
   */
  public SetTransfiniteReferenceCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    controller.deSelectAll();
  }

  /**
   * @see br.ufmg.dees.insane.commons.command.Command#execute()
   */
  public void execute() {

    int e = controller.getSelectedEdgesList().size();
    int v = controller.getSelectedVerticesList().size();

    if (e != 0 && v == 1) {

      SetTransfiniteReferenceDialog dlg = new SetTransfiniteReferenceDialog(intFrame, false);
      dlg.setVisible(true);

    } else {
      JOptionPane.showMessageDialog(intFrame,
          "Select some edeges and one vertex (wich must be start or end to all the selected edges).", "Info", 1);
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
