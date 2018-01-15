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

package br.ufmg.dees.insane.commons.command;

import br.ufmg.dees.insane.commons.dialogs.DrawBuiltUpGridDialog;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;

/**
 * DrawBuildedUpGridDialog - Dialog to create a Grid.
 * 
 * @author Silveira, Marco Tulio
 * @since 15 February 2011
 */

public class DrawBuiltUpGridCommand implements Command {

  private InternalInterface intFrame;
  private InsaneInterface frame;
  private boolean owner = false;
  private DrawBuiltUpGridDialog dlg;

  /**
   * Constructor.
   * @param parent the parent internal interface
   */
  public DrawBuiltUpGridCommand(InternalInterface parent) {
    this.intFrame = parent;

  }

  /**
   * Constructor.
   * @param parent the parent insane interface
   */
  public DrawBuiltUpGridCommand(InsaneInterface parent) {
    this.frame = parent;
    owner = true;

  }

  /**
   * The execute method.
   */
  public void execute() {
    if (!owner) {
      this.dlg = new DrawBuiltUpGridDialog(intFrame, false);
    } else {
      this.dlg = new DrawBuiltUpGridDialog(frame, false);
    }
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

  /**
   * DrawBuiltUpGridDialog.
   * @return dlg.
   */
  public DrawBuiltUpGridDialog getDlg() {
    return dlg;
  }

}
