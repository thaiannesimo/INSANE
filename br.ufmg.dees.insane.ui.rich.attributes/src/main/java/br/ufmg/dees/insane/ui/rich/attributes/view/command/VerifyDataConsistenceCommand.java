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
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;

import java.util.ResourceBundle;

import javax.swing.JOptionPane;

/**
 * A command to call the combinable's method that verifies the DataStructure's
 * consistency.
 * 
 * @author Carlos Henrique Belem Vilela & Debora Coelho Cordeiro
 * @since 8 January 2009
 */
public class VerifyDataConsistenceCommand implements Command {

  private InternalInterfaceAttributes intFrame;
  private ResourceBundle bundle;

  /**
   * Constructor.
   * @param parent The parent InternalInterface
   */
  public VerifyDataConsistenceCommand(InternalInterfaceAttributes parent) {
    this.intFrame = parent;
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.mesh.langpack.UiRichMeshJogl",
        intFrame.getLocale());
  }

  @Override
  public void execute() {
    String msg = intFrame.getCombinable()
        .verifyDataConsistency(((IView) intFrame.getView()).getController().getModel());

    if (msg.equals("")) {
      JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdVerifyDataOk"), "Ok!",
          JOptionPane.INFORMATION_MESSAGE);
    } else {
      JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdVerifyDataProblem") + "\n\n" + msg,
          bundle.getString("warning"), JOptionPane.ERROR_MESSAGE);
    }
  }

  /** Impossible to redo - Not implemented. */
  public void redo() {
  }

  /** Impossible to undo - Not implemented. */
  public void undo() {
  }
}