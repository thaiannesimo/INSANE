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
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.controller.AttributesController;
import br.ufmg.dees.insane.ui.rich.attributes.view.dialog.LoadingElementsAreaDialog;

import java.util.ArrayList;

/**
 * This command sets the area loads to selected faces.
 * 
 * @author Debora Cordeiro
 * @since 27 Oct 2009
 */
public class ElementsAreaLoadsCommand implements Command, Cloneable {

  private /* General */InternalInterfaceAttributes intFrame;
  protected AttributesController controller;
  protected ArrayList<Face> selected;

  // *****************************************************************************

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceAttributes
   */
  public ElementsAreaLoadsCommand(/* General */InternalInterfaceAttributes parent) {
    this.intFrame = parent;
  }

  // ****************************************************************************

  /** Execute method. */
  public void execute() {
    this.controller = (AttributesController) ((IView) this.intFrame.getView()).getController();
    this.selected = controller.getSelectedFacesList();

    ArrayList<Face> facesList = new ArrayList<Face>();
    facesList.addAll(controller.getModel().getFacesList());

    if (!selected.isEmpty()) {
      new LoadingElementsAreaDialog(intFrame, selected);
    } else {
      controller.getSelectedFacesList().addAll(facesList);
      ((IView) intFrame.getView()).getDrawingArea().recompose();
      ((IView) intFrame.getView()).getDrawingArea().display();

      new LoadingElementsAreaDialog(intFrame, facesList);
    }

    controller.deSelectAll();
  }

  // ****************************************************************************

  /** Impossible to undo - not implemented. */
  public void undo() {
  }

  // ****************************************************************************

  /** Impossible to redo - not implemented. */
  public void redo() {
  }
}
