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

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;

import java.util.ArrayList;

/**
 * Command that shows only the selected objects.
 * 
 * @author Debora Cordeiro
 * @since March 2009
 */
public class ShowSelectionCommand implements Command {

  private InternalInterface parent;

  /**
   * The Constructor method for this class.
   * 
   * @param parent The parent interface.
   */
  public ShowSelectionCommand(InternalInterface parent) {
    this.parent = parent;
  }

  /**
   * The Constructor method for this class.
   */
  public ShowSelectionCommand() {

  }

  /** {@inheritDoc} */

  public void execute() {
    HalfEdgeDataStructure dataStructure = ((IView) parent.getView()).getController().getModel();

    ArrayList<Vertex> selectedVList = ((IView) parent.getView()).getController().getSelectedVerticesList();
    ArrayList<Edge> selectedEList = ((IView) parent.getView()).getController().getSelectedEdgesList();
    ArrayList<Face> selectedFList = ((IView) parent.getView()).getController().getSelectedFacesList();

    ArrayList<Object> invisibleVList = ((IView) parent.getView()).getViewState().getVertexVisualizable()
        .getInvisibleList();
    ArrayList<Object> invisibleEList = ((IView) parent.getView()).getViewState().getEdgeVisualizable()
        .getInvisibleList();
    ArrayList<Object> invisibleFList = ((IView) parent.getView()).getViewState().getFaceVisualizable()
        .getInvisibleList();

    for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
      if (!selectedVList.contains(dataStructure.getVerticesList().get(i))) {
        invisibleVList.add(dataStructure.getVerticesList().get(i));
      } else {
        if (invisibleVList.contains(dataStructure.getVerticesList().get(i))) {
          invisibleVList.remove(dataStructure.getVerticesList().get(i));
        }
      }
    }

    for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
      if (!selectedEList.contains(dataStructure.getEdgesList().get(i))) {
        invisibleEList.add(dataStructure.getEdgesList().get(i));
      } else {
        if (invisibleEList.contains(dataStructure.getEdgesList().get(i))) {
          invisibleEList.remove(dataStructure.getEdgesList().get(i));
        }
      }
    }

    for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
      if (!selectedFList.contains(dataStructure.getFacesList().get(i))) {
        invisibleFList.add(dataStructure.getFacesList().get(i));
      } else {
        if (invisibleFList.contains(dataStructure.getFacesList().get(i))) {
          invisibleFList.remove(dataStructure.getFacesList().get(i));
        }
      }
    }

    ((IView) parent.getView()).getViewState().getVertexVisualizable().setInvisibleList(invisibleVList);
    ((IView) parent.getView()).getViewState().getEdgeVisualizable().setInvisibleList(invisibleEList);
    ((IView) parent.getView()).getViewState().getFaceVisualizable().setInvisibleList(invisibleFList);
    ((IView) parent.getView()).getDrawingArea().recompose();
  }

  /** {@inheritDoc} */

  public void undo() {

  }

  /** {@inheritDoc} */

  public void redo() {

  }

}
