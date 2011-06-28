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
package br.ufmg.dees.insane.ui.rich.postpJOGL.view.command;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postpJOGL.GeneralInternalInterfacePostpJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.controller.PostpJOGLController;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpViewStateJOGL;

/**
 * Command to show or ride the selected objects.
 * @author Samuel Penna, Roque Pitangueira
 * @since January 2004
 */
public class ShowSelectionCommand implements Command {

	private GeneralInternalInterfacePostpJOGL parent;
	private PostpViewStateJOGL state;

	/**
	 * The Constructor method for this class.
	 * @param parent The parent interface.
	 */
	public ShowSelectionCommand(GeneralInternalInterfacePostpJOGL parent) {
		this.parent = parent;
	}

	/**
	 * The Constructor method for this class.
	 */
	public ShowSelectionCommand() {

	}

	/** {@inheritDoc} */

	public void execute() {
		state = (PostpViewStateJOGL) ((IViewJOGL) this.parent.getView()).getViewStateJOGL();
		ArrayList<Object> selections = ((IViewJOGL) this.parent.getView()).getControllerJOGL().getSelection();
		Iterator<Object> it = selections.iterator();
		while (it.hasNext()) {
			Object obj = it.next();
			if (obj instanceof Vertex) {
				state.getVertexVisualizable().getInvisibleList().add(obj);
				if (!((PostpJOGLController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getVisibleVerticesList().contains(obj)) {
					((PostpJOGLController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getVisibleVerticesList().add((Vertex) obj);
				}
			}
			if (obj instanceof Face) {
				state.getFaceVisualizable().getInvisibleList().add(obj);
				if (!((PostpJOGLController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getVisibleFacesList().contains(obj)) {
					((PostpJOGLController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getVisibleFacesList().add((Face) obj);
				}
				PlanarSubdivision pln = ((Face) obj).getPlanarSubdivision();
				HalfEdgeDataStructure dtSt = new HalfEdgeDataStructure();
				dtSt.setPlanarSubdivision(pln);
				LinkedList<Edge> edges = dtSt.getEdges((Face) obj);
				for (Iterator<Edge> iterator = edges.iterator(); iterator.hasNext();) {
					Edge ed = (Edge) iterator.next();
					state.getEdgeVisualizable().getInvisibleList().add(ed);
					if (!((PostpJOGLController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getVisibleEdgesList().contains(ed)) {
						((PostpJOGLController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getVisibleEdgesList().add((Edge) ed);
					}
				}

//				LinkedList<Vertex> vertices = dtSt.getVerticesFace((Face) obj);
//				for (Iterator<Vertex> iterator = vertices.iterator(); iterator.hasNext();) {
//					Vertex v = (Vertex) iterator.next();
//					state.getEdgeVisualizable().getInvisibleList().add(ed);
//					if (!((PostpJOGLController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getVisibleVerticesList().contains(v)) {
//						((PostpJOGLController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getVisibleVerticesList().add((Vertex) v);
//					}
//				}

			}
		}
		((IViewJOGL) this.parent.getView()).getDrawingAreaJOGL().recompose();

	}

	/** {@inheritDoc} */

	public void undo() {

	}

	/** {@inheritDoc} */

	public void redo() {

	}

	/**
	 * The method return the getParent.
	 * @return the parent
	 */
	public GeneralInternalInterfacePostpJOGL getParent() {
		return parent;
	}

	/**
	 * The method sets the InternalInterfacePostp.
	 * @param parent the parent to set
	 */
	public void setParent(GeneralInternalInterfacePostpJOGL parent) {
		this.parent = parent;
	}

	/**
	 * The method return the getState.
	 * @return the state
	 */
	public PostpViewStateJOGL getState() {
		return state;
	}

	/**
	 * The method sets the PostpViewStateJOGL.
	 * @param state the state to set
	 */
	public void setState(PostpViewStateJOGL state) {
		this.state = state;
	}

}
