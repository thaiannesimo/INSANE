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
import br.ufmg.dees.insane.commons.view.ThreePanelsTableLlr;
import br.ufmg.dees.insane.ui.rich.attributes.view.dialog.CreateNewLoadingAndLoadCaseDialog;
import br.ufmg.dees.insane.ui.rich.attributes.view.dialog.CreateNewLoadingAndLoadCaseIncDialog;
import br.ufmg.dees.insane.ui.rich.attributes.view.dialog.LoadCaseDialog;
import br.ufmg.dees.insane.ui.rich.attributes.view.dialog.LoadCaseIncDialog;

/**
 * A command to open the CreateNewLoadingAndLoadCaseDialog.
 * 
 * @author Carlos Belem
 * @since 16 November 2009
 */
public class CreateNewLoadingAndLoadCaseCommand implements Command {

  private InternalInterface intFrame;
  private LoadCaseDialog loadCaseDialog;
  private LoadCaseIncDialog loadCaseIncDialog;

  private CreateNewLoadingAndLoadCaseDialog dlg;
  private CreateNewLoadingAndLoadCaseIncDialog dlgInc;

  /**
   * Constructor.
   * @param parent The parent InternalInterface
   * @param loadCaseDialog The LoadCaseDialog that invokes this command
   */
  public CreateNewLoadingAndLoadCaseCommand(InternalInterface parent, LoadCaseDialog loadCaseDialog) {
    this.intFrame = parent;
    this.loadCaseDialog = loadCaseDialog;
  }

  /**
   * Constructor.
   * @param parent The parent InternalInterface
   * @param loadCaseIncDialog The LoadCaseDialog that invokes this command
   */
  public CreateNewLoadingAndLoadCaseCommand(InternalInterface parent, LoadCaseIncDialog loadCaseIncDialog) {
    this.intFrame = parent;
    this.loadCaseIncDialog = loadCaseIncDialog;
  }

  @Override
  public void execute() {
    if (loadCaseDialog != null) {
      dlg = new CreateNewLoadingAndLoadCaseDialog(intFrame, loadCaseDialog);
      dlg.setVisible(true);
    } else {

      dlgInc = new CreateNewLoadingAndLoadCaseIncDialog(intFrame, loadCaseIncDialog);
      dlgInc.setVisible(true);
    }

  }

  /** Impossible to redo - Not implemented. */
  public void redo() {
  }

  /** Impossible to undo - Not implemented. */
  public void undo() {
  }

  /**
   * Returns ThreePanelsTableLLR.
   * @return the ThreePanelsTableLLR
   */
  public ThreePanelsTableLlr getTable() {
    return dlg.getTable();
  }
}
