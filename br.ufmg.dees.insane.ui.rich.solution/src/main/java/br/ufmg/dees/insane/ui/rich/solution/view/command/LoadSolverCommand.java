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

package br.ufmg.dees.insane.ui.rich.solution.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.solution.view.SolverInterface;

/**
 * This class is an implementation of the interface Command. It's unabled to
 * undo or redo. Its "execute" opens a stored model calling a file chooser to
 * get the file.
 *
 * @author Samuel Penna
 * @since 29/05/2007
 * @see gui.command.Command
 */
public class LoadSolverCommand implements Command {

  private InsaneInterface parent;

  /**
   * .
   * @param frame A parent interface
   */
  public LoadSolverCommand(InsaneInterface frame) {
    super();
    this.parent = frame;
  }

  /**
   * {@inheritDoc}.
   **/

  public void execute() {
    SolverInterface dlg = new SolverInterface(this.parent);
    dlg.setVisible(true);
    dlg.setLocationRelativeTo(this.parent);
  }

  /**
   * {@inheritDoc}.
   **/

  public void redo() {

  }

  /**
   * {@inheritDoc}.
   **/

  public void undo() {

  }

  /**
   * Return the InsaneInterface.
   * 
   * @return the parent the InsaneInterface.
   */
  public InsaneInterface getParent() {
    return parent;
  }

  /**
   * Set the InsaneInterface to parent.
   * 
   * @param parent the parent to set
   */
  public void setParent(InsaneInterface parent) {
    this.parent = parent;
  }

}
