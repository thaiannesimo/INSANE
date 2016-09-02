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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.controller.PostpController;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;

/**
 * Command to show or ride the selected objects.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since January 2004
 */
public class ShowSelectionCommand implements Command {

  private GeneralInternalInterfacePostp parent;
  private PostpViewState state;

  /**
   * The Constructor method for this class.
   * 
   * @param parent The parent interface.
   */
  public ShowSelectionCommand(GeneralInternalInterfacePostp parent) {
    this.parent = parent;
  }

  /**
   * The Constructor method for this class.
   */
  public ShowSelectionCommand() {

  }

  /** {@inheritDoc} */

  public void execute() {
    state = (PostpViewState) ((IView) this.parent.getView()).getViewState();
    ArrayList<Object> selections = ((IView) this.parent.getView()).getController().getSelections();
    Iterator<Object> it = selections.iterator();
    while (it.hasNext()) {
      Object obj = it.next();
      if (obj instanceof Vertex) {
        state.getVertexVisualizable().getInvisibleList().add(obj);
        if (!((PostpController) ((IView) parent.getView()).getController()).getVisibleVerticesList()
            .contains(obj)) {
          ((PostpController) ((IView) parent.getView()).getController()).getVisibleVerticesList()
              .add((Vertex) obj);
        }
      }
      if (obj instanceof Face) {
        state.getFaceVisualizable().getInvisibleList().add(obj);
        if (!((PostpController) ((IView) parent.getView()).getController()).getVisibleFacesList()
            .contains(obj)) {
          ((PostpController) ((IView) parent.getView()).getController()).getVisibleFacesList()
              .add((Face) obj);
        }
        HalfEdgeDataStructure dtSt = new HalfEdgeDataStructure();
        LinkedList<Edge> edges = dtSt.getEdges((Face) obj);
        for (Iterator<Edge> iterator = edges.iterator(); iterator.hasNext();) {
          Edge ed = (Edge) iterator.next();
          state.getEdgeVisualizable().getInvisibleList().add(ed);
          if (!((PostpController) ((IView) parent.getView()).getController()).getVisibleEdgesList()
              .contains(ed)) {
            ((PostpController) ((IView) parent.getView()).getController()).getVisibleEdgesList()
                .add((Edge) ed);
          }
        }

        // LinkedList<Vertex> vertices = dtSt.getVerticesFace((Face) obj);
        // for (Iterator<Vertex> iterator = vertices.iterator();
        // iterator.hasNext();) {
        // Vertex v = (Vertex) iterator.next();
        // state.getEdgeVisualizable().getInvisibleList().add(ed);
        // if (!((PostpJOGLController) ((IViewJOGL)
        // parent.getView()).getControllerJOGL()).getVisibleVerticesList().contains(v))
        // {
        // ((PostpJOGLController) ((IViewJOGL)
        // parent.getView()).getControllerJOGL()).getVisibleVerticesList().add((Vertex)
        // v);
        // }
        // }

      }
    }
    ((IView) this.parent.getView()).getDrawingArea().recompose();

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

  /**
   * The method return the getState.
   * 
   * @return the state
   */
  public PostpViewState getState() {
    return state;
  }

  /**
   * The method sets the PostpViewStateJOGL.
   * 
   * @param state the state to set
   */
  public void setState(PostpViewState state) {
    this.state = state;
  }

}
