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
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;

/**
 * A command to add vertices.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 17 dez 2008
 */
public class ObjectsInfoCommand implements Command {

  private InternalInterface intFrame;
  private Controller controller;
  private DrawingArea da;
  private boolean hasFaces;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceGeo
   * @param hasFaces a boolean indicating whether the model has faces or not
   */
  public ObjectsInfoCommand(InternalInterface parent, boolean hasFaces) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) parent.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.hasFaces = hasFaces;
  }

  /**
   * The execute method.<br>
   */
  public void execute() {
    boolean v = controller.getSelectedVerticesList().size() == 0;
    boolean e = controller.getSelectedEdgesList().size() == 0;
    boolean f = controller.getSelectedFacesList().size() == 0;
    boolean b = controller.getSelectedBarsList().size() == 0;

    da.removeAllCommands();

    if (v && e && f && b) {
      new ObjectsInfoNoneSelectedCommand(intFrame, hasFaces).execute();
    } else {
      new ObjectsInfoSelectedCommand(intFrame, hasFaces);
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
