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
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.view.dialog.CreateNewLoadCombinationDialog;

import javax.swing.JList;

/**
 * A command to open the CreateNewLoadingDialog.
 * 
 * @author Carlos Belem
 * @since 10 November 2009
 */
public class CreateNewLoadCombinationCommand implements Command {

  private InternalInterfaceAttributes intFrame;
  private JList<String> combinationsList;
  private JList<String> usedLoadCasesList;
  private JList<String> notUsedLoadCasesList;

  /**
   * @param parent The parent InternalInterfaceAttributes
   * @param combinationsList The list of LoadCombinations of the "Set
   *          Combinations" dialog
   * @param usedLoadCasesList The list of used LoadCases of the "Set
   *          Combinations" dialog
   * @param notUsedLoadCasesList The list of not used LoadCases of the "Set
   *          Combinations" dialog
   */
  public CreateNewLoadCombinationCommand(InternalInterfaceAttributes parent, JList<String> combinationsList,
      JList<String> usedLoadCasesList, JList<String> notUsedLoadCasesList) {
    this.intFrame = parent;
    this.combinationsList = combinationsList;
    this.usedLoadCasesList = usedLoadCasesList;
    this.notUsedLoadCasesList = notUsedLoadCasesList;
  }

  /** {@inheritDoc} */
  public void execute() {
    CreateNewLoadCombinationDialog dlg = new CreateNewLoadCombinationDialog(intFrame, combinationsList,
        usedLoadCasesList, notUsedLoadCasesList);
    dlg.setVisible(true);
  }

  /** Impossible to redo - Not implemented. */
  public void redo() {
  }

  /** Impossible to undo - Not implemented. */
  public void undo() {
  }
}
