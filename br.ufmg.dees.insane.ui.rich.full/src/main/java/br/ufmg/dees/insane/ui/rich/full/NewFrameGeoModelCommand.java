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

package br.ufmg.dees.insane.ui.rich.full;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;

/**
 * NewFrameGeoModelCommand.
 * 
 * @author Silveira, Marco Tulio
 */
public class NewFrameGeoModelCommand implements Command {

  private final InsaneInterface frame;

  /**
   * This constructor receives frame.
   * 
   * @param owner The owner InsaneInterface
   */
  public NewFrameGeoModelCommand(InsaneInterface owner) {
    this.frame = owner;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.commons.command.Command#execute()
   */
  public void execute() {
    NewFrameGeoModelDialog dlg = new NewFrameGeoModelDialog(this.frame);
    dlg.setVisible(true);
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.commons.command.Command#redo()
   */
  public void redo() {
    // TODO Auto-generated method stub

  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.commons.command.Command#undo()
   */
  public void undo() {
    // TODO Auto-generated method stub

  }

}
