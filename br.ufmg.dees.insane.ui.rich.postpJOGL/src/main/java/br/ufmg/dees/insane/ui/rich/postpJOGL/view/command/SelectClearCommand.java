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

import java.awt.Color;
import java.awt.Cursor;
import java.util.ArrayList;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postpJOGL.GeneralInternalInterfacePostpJOGL;

/**
 * This command calls the controller to unselect all elements.
 * @author Samuel Penna, Roque Pitangueira
 */
public class SelectClearCommand implements Command {

	private GeneralInternalInterfacePostpJOGL parent;

	/**
	 * The Constructor method for this class.
	 * @param parent The parent interface.
	 */
	public SelectClearCommand(GeneralInternalInterfacePostpJOGL parent) {
		this.parent = parent;
	}

	/**
	 * The Constructor method for this class.
	 */
	public SelectClearCommand() {

	}

	/** {@inheritDoc} */
	public void execute() {
		((IViewJOGL) this.parent.getView()).getControllerJOGL().deSelectAll();
		((IViewJOGL) this.parent.getView()).getDrawingAreaJOGL().display();

		((IViewJOGL) this.parent.getView()).getViewStateJOGL().getFaceVisualizable().setSelectable(false);
		((IViewJOGL) this.parent.getView()).getViewStateJOGL().getEdgeVisualizable().setSelectable(false);
		((IViewJOGL) this.parent.getView()).getViewStateJOGL().getVertexVisualizable().setSelectable(false);
		((IViewJOGL) this.parent.getView()).getViewStateJOGL().getDegenerationVisualizable().setSelectable(false);

		((IViewJOGL) this.parent.getView()).getControllerJOGL().setSelectedEdgesList(new ArrayList<Edge>());
		((IViewJOGL) this.parent.getView()).getControllerJOGL().setSelectedFacesList(new ArrayList<Face>());
		((IViewJOGL) this.parent.getView()).getControllerJOGL().setSelectedVerticesList(new ArrayList<Vertex>());
		
		((IViewJOGL) this.parent.getView()).getDrawingAreaJOGL().setCursor(new Cursor(Cursor.DEFAULT_CURSOR));

		GeneralInternalInterfacePostpJOGL.getElementSelectButton().setBackground(Color.LIGHT_GRAY);
		GeneralInternalInterfacePostpJOGL.getNodeSelectButton().setBackground(Color.LIGHT_GRAY);
		GeneralInternalInterfacePostpJOGL.getDegenerationSelectButton().setBackground(Color.LIGHT_GRAY);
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

}
