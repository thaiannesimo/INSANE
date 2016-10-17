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
import br.ufmg.dees.insane.ui.rich.attributes.view.dialog.ModelMaterialListDialog;

import javax.swing.JOptionPane;

/**
 * This command is used to create a new material.
 * 
 * @author deboracordeiro
 * @since 2009
 */
public class CreateMaterialCommand implements Command {

  private InternalInterface parent;

  /**
   * The Constructor.
   * 
   * @param parent the {@link InternalInterface}
   */
  public CreateMaterialCommand(InternalInterface parent) {
    this.parent = parent;
  }

  /**
   * The execute method.<br>
   * Initializes the {@link ModelMaterialListDialog}.
   */
  public void execute() {
    if (parent.getCombinable().getConstitutiveModel() != null) {
      ModelMaterialListDialog dlg = new ModelMaterialListDialog(parent);
      dlg.setVisible(true);
    } else {
      JOptionPane.showMessageDialog(parent, "You have to select the constitutive model first.",
          "Missing Constitutive Model", JOptionPane.WARNING_MESSAGE);
    }
  }

  /**
   * Impossible to redo - not implemented.
   */
  public void redo() {
    // TODO Auto-generated method stub

  }

  /**
   * Impossible to undo - not implemented.
   */
  public void undo() {
    // TODO Auto-generated method stub

  }

}
