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
import br.ufmg.dees.insane.commons.draw.FaceDraw;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.ui.rich.attributes.controller.AttributesController;

import java.util.ArrayList;

import javax.swing.JInternalFrame;

/**
 * This class is a implementation of the interface Command.
 * 
 * @author Carlos Belem, Debora Cordeiro, Samuel Penna, Marco Tulio Silveira
 */
public class SelectInterfacesCommand implements Command {

  private InternalInterface parent;

  /**
   * Creates new ZoomCommand.
   * 
   * @param parent The parent JInternalFrame
   */
  public SelectInterfacesCommand(JInternalFrame parent) {
    this.parent = (InternalInterface) parent;
  }

  /** Execute method. */
  public void execute() {
    AttributesController controller = ((AttributesController) parent.getView().getController());
    ArrayList<FaceDraw> facesDrawList = controller.getFacesComposer().getFacesList();
    for (int i = 0; i < facesDrawList.size(); i++) {
      FaceDraw draw = facesDrawList.get(i);
      Face face = (Face) draw.getRepresents();

      if (face.getValues().containsKey("Interface")) {
        controller.getSelectedFacesList().add((Face) draw.getRepresents());
      }
    }
    parent.getView().getDrawingArea().display();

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
   * Gets the parent InternalInterface of the command.
   * 
   * @return return the parent InternalInterface of the command
   */
  public InternalInterface getParent() {
    return parent;
  }

  /**
   * Sets the parent InternalInterface of the command.
   * 
   * @param parent The parent InternalInterface to be set
   */
  public void setParent(InternalInterface parent) {
    this.parent = parent;
  }

}
