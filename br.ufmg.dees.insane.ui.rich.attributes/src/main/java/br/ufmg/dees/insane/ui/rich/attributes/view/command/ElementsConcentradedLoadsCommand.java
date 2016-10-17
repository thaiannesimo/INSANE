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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.controller.AttributesController;
import br.ufmg.dees.insane.ui.rich.attributes.view.dialog.LoadingElementsConcentratedDialog;

import java.util.ArrayList;

/**
 * This command sets the loads to selected nodes.
 * 
 * @author Debora Cordeiro
 * @since 27 Oct 2009
 */
public class ElementsConcentradedLoadsCommand implements Command, Cloneable {

  private InternalInterfaceAttributes intFrame;
  private AttributesController controller;
  private ArrayList<Edge> selected;

  // *****************************************************************************

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceAttributes
   */
  public ElementsConcentradedLoadsCommand(/* General */InternalInterfaceAttributes parent) {
    this.intFrame = parent;
  }

  // ****************************************************************************

  /** Execute method. */
  public void execute() {
    this.controller = (AttributesController) ((IView) this.intFrame.getView()).getController();
    this.selected = controller.getSelectedEdgesList();

    ArrayList<Edge> edgesList = new ArrayList<Edge>();
    edgesList.addAll(controller.getModel().getEdgesList());

    if (!selected.isEmpty()) {
      new LoadingElementsConcentratedDialog(intFrame, selected);
    } else {
      controller.getSelectedEdgesList().addAll(edgesList);
      ((IView) intFrame.getView()).getDrawingArea().recompose();
      ((IView) intFrame.getView()).getDrawingArea().display();

      new LoadingElementsConcentratedDialog(intFrame, edgesList);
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
