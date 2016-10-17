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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.controller.AttributesController;
import br.ufmg.dees.insane.ui.rich.attributes.view.dialog.LoadingNodesDialog;

import java.util.ArrayList;

/**
 * This command sets the loads to selected nodes.
 * 
 * @author Vilela, Carlos & Pitangueira, Roque
 * @since 17 August 2009
 */
public class NodalLoadsCommand implements Command, Cloneable {

  private /* General */InternalInterfaceAttributes intFrame;
  private AttributesController controller;

  // *****************************************************************************

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceAttributes
   */
  public NodalLoadsCommand(/* General */InternalInterfaceAttributes parent) {
    this.intFrame = parent;
  }

  // ****************************************************************************

  /** Execute method. */
  public void execute() {
    this.controller = (AttributesController) ((IView) this.intFrame.getView()).getController();

    ArrayList<Vertex> selected = new ArrayList<Vertex>();
    selected.addAll(controller.getSelectedVerticesList());

    ArrayList<Vertex> verticesList = new ArrayList<Vertex>();
    verticesList.addAll(controller.getModel().getVerticesList());

    if (!selected.isEmpty()) {
      new LoadingNodesDialog(intFrame, selected);
    } else {
      controller.getSelectedVerticesList().addAll(verticesList);
      ((IView) intFrame.getView()).getDrawingArea().recompose();
      ((IView) intFrame.getView()).getDrawingArea().display();

      new LoadingNodesDialog(intFrame, verticesList);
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

  // *****************************************************************************

  /** {@inheritDoc} */
  public Object clone() {
    try {
      NodalLoadsCommand cmd = (NodalLoadsCommand) super.clone();
      return cmd;
    } catch (CloneNotSupportedException e) {
      throw new Error("Clonning ERROR - This should never happen!");
    }
  }

  // *****************************************************************************
}
