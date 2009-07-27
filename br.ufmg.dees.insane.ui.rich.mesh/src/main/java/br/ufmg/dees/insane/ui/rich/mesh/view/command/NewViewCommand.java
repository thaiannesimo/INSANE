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
package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import br.ufmg.dees.insane.commons.command.CascadeViewCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.TileViewCommand;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.view.ViewState;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/**
 * This class adds a new view to the current model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque.
 * @since 04/08/2007
 * @version 04/08/2007
 */
public class NewViewCommand implements Command {

	private InternalInterfaceMesh	intFrame;

// *****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceMesh
	 */
	public NewViewCommand(InternalInterfaceMesh parent) {
		this.intFrame = parent;
	}

// *****************************************************************************

	/** The execute method. */
	public void execute() {
		// Gets de current model
		MeshPrepModel mdlAtual = intFrame.getController().getMeshModel();
		int nViews = mdlAtual.countObservers();
		String mdlName = mdlAtual.getName();
		String viewName = "v" + (nViews + 1);

		// Makes a new view for the current model
		InternalInterfaceMesh newIntFrame = new InternalInterfaceMesh();
		newIntFrame.setMeshModel(mdlAtual);
		newIntFrame.setTitle(mdlName + " - " + viewName);
		newIntFrame.setName(viewName);
		
		
		// Coping the ViewState
		IView meshView = intFrame.getView();
		ViewState meshViewState =  meshView.getViewState();
		IView newMeshView = newIntFrame.getView();
		ViewState newMeshViewState = newMeshView.getViewState();
		
		newMeshView.getDrawingArea().setBackground(meshView.getDrawingArea().getBackground());
		newMeshView.getDrawingArea().setGridColor(meshView.getDrawingArea().getGridColor());
	
		newMeshViewState.getVertexVisualizable().setColor(meshViewState.getVertexVisualizable().getColor());
		newMeshViewState.getEdgeVisualizable().setColor(meshViewState.getEdgeVisualizable().getColor());
		newMeshViewState.getFaceVisualizable().setColor(meshViewState.getFaceVisualizable().getColor());
		newMeshViewState.getGeneralVisualizable().setSelectColor(meshViewState.getGeneralVisualizable().getSelectColor());
		
		
		mdlAtual.addObserver(newIntFrame);
		intFrame.getOwner().addInternalFrame(newIntFrame);

		// Organize the windows
		int nIntFrames = intFrame.getOwner().getDesktop().getAllFrames().length;

		if (nIntFrames <= 6) {
			TileViewCommand cmd = new TileViewCommand(intFrame);
			cmd.execute();
		} else {
			CascadeViewCommand cmd = new CascadeViewCommand(intFrame);
			cmd.execute();
		}
	}

// *****************************************************************************

	/**
	 * Impossible to undo - Not implemented.
	 */
	public void undo() {
	}

// *****************************************************************************

	/**
	 * Impossible to redo - Not implemented.
	 */
	public void redo() {
	}

// *****************************************************************************
}
