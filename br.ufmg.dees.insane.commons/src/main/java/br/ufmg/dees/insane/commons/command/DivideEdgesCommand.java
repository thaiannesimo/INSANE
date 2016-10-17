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

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.dialogs.DivideEdgesDialog;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;

/**
 * A command to break edges into smaller edges.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 17 fev 2009
 */
public class DivideEdgesCommand implements Command {

  private InternalInterface intFrame;
  private Controller controller;
  private DrawingArea da;

  /**
   * 
   * Default constructor.
   * 
   * @param parent The InternalInterfaceGeo
   */
  public DivideEdgesCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) parent.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
  }

  /**
   * The execute method.<br>
   */
  public void execute() {
    boolean e = controller.getSelectedEdgesList().size() == 0;

    da.removeAllCommands();

    if (e) {
      new DivideEdgesNoneSelectedCommand(intFrame).execute();
    } else {
      DivideEdgesDialog dlg = new DivideEdgesDialog(intFrame, false);
      dlg.setVisible(true);
    }

    da.setRightClickedCommand(new CancelCommand(intFrame));
    da.setCursor();
    da.setShape(null);
    da.setMovedCommand(new DoesNothingCommand());
  }

  /** Impossible to undo - not implemented. */
  public void undo() {
  }

  /** Impossible to redo - not implemented. */
  public void redo() {
  }

} // end of this class
