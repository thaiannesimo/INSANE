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

package br.ufmg.dees.insane.ui.rich.crosssection.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.ui.rich.crosssection.InternalInterfaceDegeneration;
import br.ufmg.dees.insane.ui.rich.crosssection.view.dialog.DrawUniversalBeamDialog2;

/**
 * This class is an implementation of the interface Command. It's unabled to
 * undo or redo.
 * 
 * @author Carlos Henrique Belem Vilela & Debora Coelho cordeiro; Edited:
 *         Procopio, Carlos & Amorim, Maria & Sales, Gabriel (02/07/2015).
 * @since 2008
 */
public class DrawUniversalBeamCommand2 implements Command {

  private InternalInterfaceDegeneration parent;

  /**
   * the {@link Constructor#}.
   * 
   * @param parent the internal interface
   */
  public DrawUniversalBeamCommand2(InternalInterfaceDegeneration parent) {
    this.parent = parent;

  }

  /**
   * Calls the dialog to draw the I beam.
   */
  public void execute() {
    ((IView) parent.getView()).getDrawingArea().removeAllCommands();

    DrawUniversalBeamDialog2 dlg = new DrawUniversalBeamDialog2(parent, false);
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
