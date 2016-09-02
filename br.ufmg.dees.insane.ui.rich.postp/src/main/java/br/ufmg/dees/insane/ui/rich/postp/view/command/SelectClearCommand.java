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

package br.ufmg.dees.insane.ui.rich.postp.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;

import java.awt.Color;
import java.awt.Cursor;
import java.util.ArrayList;

/**
 * This command calls the controller to unselect all elements.
 * 
 * @author Samuel Penna, Roque Pitangueira
 */
public class SelectClearCommand implements Command {

  private GeneralInternalInterfacePostp parent;

  /**
   * The Constructor method for this class.
   * 
   * @param parent The parent interface.
   */
  public SelectClearCommand(GeneralInternalInterfacePostp parent) {
    this.parent = parent;
  }

  /**
   * The Constructor method for this class.
   */
  public SelectClearCommand() {

  }

  /** {@inheritDoc} */
  public void execute() {
    ((IView) this.parent.getView()).getController().deSelectAll();
    ((IView) this.parent.getView()).getDrawingArea().display();

    ((IView) this.parent.getView()).getViewState().getFaceVisualizable().setSelectable(false);
    ((IView) this.parent.getView()).getViewState().getEdgeVisualizable().setSelectable(false);
    ((IView) this.parent.getView()).getViewState().getVertexVisualizable().setSelectable(false);
    ((IView) this.parent.getView()).getViewState().getDegenerationVisualizable()
        .setSelectable(false);

    ((IView) this.parent.getView()).getController().setSelectedEdgesList(new ArrayList<Edge>());
    ((IView) this.parent.getView()).getController().setSelectedFacesList(new ArrayList<Face>());
    ((IView) this.parent.getView()).getController()
        .setSelectedVerticesList(new ArrayList<Vertex>());

    ((IView) this.parent.getView()).getDrawingArea().setCursor(new Cursor(Cursor.DEFAULT_CURSOR));

    GeneralInternalInterfacePostp.getElementSelectButton().setBackground(Color.LIGHT_GRAY);
    GeneralInternalInterfacePostp.getNodeSelectButton().setBackground(Color.LIGHT_GRAY);
    GeneralInternalInterfacePostp.getDegenerationSelectButton().setBackground(Color.LIGHT_GRAY);
  }

  /** {@inheritDoc} */
  public void undo() {

  }

  /** {@inheritDoc} */
  public void redo() {
  }

  /**
   * The method return the getParent.
   * 
   * @return the parent
   */
  public GeneralInternalInterfacePostp getParent() {
    return parent;
  }

  /**
   * The method sets the InternalInterfacePostp.
   * 
   * @param parent the parent to set
   */
  public void setParent(GeneralInternalInterfacePostp parent) {
    this.parent = parent;
  }

}
