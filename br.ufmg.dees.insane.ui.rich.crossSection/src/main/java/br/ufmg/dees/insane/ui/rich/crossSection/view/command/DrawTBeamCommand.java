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
package br.ufmg.dees.insane.ui.rich.crossSection.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.CrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionViewState;
import br.ufmg.dees.insane.ui.rich.crossSection.view.dialog.DrawTBeamDialog;

/**
 * This class is an implementation of the interface Command. It's unabled to undo or redo. 
 * @author Carlos Henrique Belém Vilela
 * @since 2008
 */
public class DrawTBeamCommand implements Command {

	private InternalInterfaceCrossSection parent;
	
	/**
	 * the {@link Constructor#}.
	 * @param parent the internal interface
	 */
	public DrawTBeamCommand(InternalInterfaceCrossSection parent) {
		this.parent = parent;
	}

	/**
	 * Calls the dialog.
	 */
	public void execute() {
		
		((IViewJOGL) parent.getView()).getControllerJOGL().setDataStructure(((CrossSectionController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getCrossSection().getDataStructure());
		
		((CrossSectionViewState) ((IViewJOGL) parent.getView()).getViewStateJOGL()).getPolygonVisualizable().setIsOn(false);
		((CrossSectionViewState) ((IViewJOGL) parent.getView()).getViewStateJOGL()).getEdgeVisualizable().setIsOn(true);
		((CrossSectionViewState) ((IViewJOGL) parent.getView()).getViewStateJOGL()).getFaceVisualizable().setIsOn(true);
		((CrossSectionViewState) ((IViewJOGL) parent.getView()).getViewStateJOGL()).getVertexVisualizable().setIsOn(true);
		
		DrawTBeamDialog dlg = new DrawTBeamDialog(parent, false);
		dlg.setVisible(true);
		
		((CrossSectionController) ((IViewJOGL) parent.getView()).getControllerJOGL()).setAlreadyHasCS(true);
		
		((CrossSectionController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getCrossSection().setDataStructure(((IViewJOGL) parent.getView()).getControllerJOGL().getDataStructure());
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
	 * @return the parent
	 */
	public InternalInterfaceCrossSection getParent() {
		return parent;
	}

	/**
	 * @param parent the parent to set
	 */
	public void setParent(InternalInterfaceCrossSection parent) {
		this.parent = parent;
	}

}
