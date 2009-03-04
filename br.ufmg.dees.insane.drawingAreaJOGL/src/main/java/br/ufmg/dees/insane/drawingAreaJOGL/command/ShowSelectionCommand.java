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
package br.ufmg.dees.insane.drawingAreaJOGL.command;

import java.util.ArrayList;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.ViewStateJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;

/**
 * Command that shows only the selected objects.
 * @author Debora Cordeiro
 * @since March 2009 
 */
public class ShowSelectionCommand implements Command {

	private InternalInterface parent;
	private ViewStateJOGL state;

	/**
	 * The Constructor method for this class.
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
		(((IViewJOGL) parent.getView()).getViewStateJOGL()).getEdgeVisualizable().setIsOn(true);
		(((IViewJOGL) parent.getView()).getViewStateJOGL()).getFaceVisualizable().setIsOn(true);
		(((IViewJOGL) parent.getView()).getViewStateJOGL()).getVertexVisualizable().setIsOn(true);
		
		HalfEdgeDataStructure dataStructure = ((IViewJOGL) parent.getView()).getControllerJOGL().getDataStructure();		
		
		ArrayList<Vertex> selectedVList = ((IViewJOGL) parent.getView()).getControllerJOGL().getSelectedVerticesList();
		ArrayList<Edge> selectedEList = ((IViewJOGL) parent.getView()).getControllerJOGL().getSelectedEdgesList();
		ArrayList<Face> selectedFList = ((IViewJOGL) parent.getView()).getControllerJOGL().getSelectedFacesList();
		
		ArrayList<Object> invisibleVList = ((IViewJOGL) parent.getView()).getViewStateJOGL().getVertexVisualizable().getInvisibleList();
		ArrayList<Object> invisibleEList = ((IViewJOGL) parent.getView()).getViewStateJOGL().getEdgeVisualizable().getInvisibleList();
		ArrayList<Object> invisibleFList = ((IViewJOGL) parent.getView()).getViewStateJOGL().getFaceVisualizable().getInvisibleList();
		
		for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
			if (!selectedVList.contains(dataStructure.getVerticesList().get(i))) {
				invisibleVList.add(dataStructure.getVerticesList().get(i));
			}
		}
		
		for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
			if (!selectedEList.contains(dataStructure.getEdgesList().get(i))) {
				invisibleEList.add(dataStructure.getEdgesList().get(i));
			}
		}
		
		for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
			if (!selectedFList.contains(dataStructure.getFacesList().get(i))) {
				invisibleFList.add(dataStructure.getFacesList().get(i));
			}
		}
		
		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().recompose();
		
		ArrayList<Object> invisibleList = new ArrayList<Object>();
		
		((IViewJOGL) parent.getView()).getViewStateJOGL().getVertexVisualizable().setInvisibleList(invisibleList);
		((IViewJOGL) parent.getView()).getViewStateJOGL().getEdgeVisualizable().setInvisibleList(invisibleList);
		((IViewJOGL) parent.getView()).getViewStateJOGL().getFaceVisualizable().setInvisibleList(invisibleList);
		
		
	}

	/** {@inheritDoc} */

	public void undo() {

	}

	/** {@inheritDoc} */

	public void redo() {

	}


	

}
