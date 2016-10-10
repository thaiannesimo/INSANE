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
import br.ufmg.dees.insane.ui.rich.solution.InternalInterfaceSolution;

/**
 * This class is an implementation of the interface Command. It's unabled to
 * undo or redo. Its "execute" opens a stored model calling a file chooser to
 * get the file.
 *
 * @author Samuel Penna
 * @since 29/05/2007
 * @see gui.command.Command
 */
public class OpenSolutionCommand implements Command {

  private InsaneInterface owner;

  /**
   * Creates new OpenCommand and sets the FileFilter do FileChooser.
   * 
   * @param parent The JFrame parent.
   */
  public OpenSolutionCommand(InsaneInterface parent) {
    this.owner = parent;
  }

  /**
   * Constructor method.
   */
  public OpenSolutionCommand() {

  }

  /**
   * {@inheritDoc}.
   **/

  public void execute() {

    InternalInterfaceSolution intFrame = new InternalInterfaceSolution();
    intFrame.validate();
    intFrame.setInitialInterface();
    owner.addInternalFrame(intFrame);
    owner.getDesktop().remove(intFrame);
    owner.getItemSave().setVisible(true);
    owner.getItemSaveAs().setVisible(true);
    intFrame.toFront();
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
   * .
   * @return the owner
   */
  public InsaneInterface getOwner() {
    return owner;
  }

  /**
   * .
   * @param owner the owner to set
   */
  public void setOwner(InsaneInterface owner) {
    this.owner = owner;
  }

}
