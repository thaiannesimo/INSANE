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
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.ConfigureMeshElementsDialog;

/**
 * This class is an implementation of the interface Command. It's unabled to
 * undo or redo.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 4 August 2009
 */
public class ConfigureMeshElementsCommand implements Command {

  private InternalInterface parent;

  /**
   * Constructor.
   * @param parent the parent internal interface
   */
  public ConfigureMeshElementsCommand(InternalInterface parent) {
    this.parent = parent;

  }

  /**
   * The execute method.
   */
  public void execute() {
    ConfigureMeshElementsDialog dlg = new ConfigureMeshElementsDialog(parent, false);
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

}
