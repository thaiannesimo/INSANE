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

import java.util.ArrayList;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceDiscreteCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.DiscreteCrossSectionController;
import br.ufmg.dees.insane.util.geometry.IPolygon;

/**
 * This commands sets an empty ArrayList of IPolygons on the SelectedPolygonsList.
 * @author Débora Cordeiro
 *  
 */
public class ClearSelectionCommand implements Command {

	private InternalInterfaceDiscreteCrossSection parent;

	/**
	 * The constructor.
	 * @param parent the InternalInterfaceCrossSection
	 */
	public ClearSelectionCommand(InternalInterfaceDiscreteCrossSection parent) {
		this.parent = parent;

	}
	/**
	 * Calls the Set Limits dialog.
	 */	
	public void execute() {
		ArrayList<MaterialPoint> newEmptylist = new ArrayList <MaterialPoint>();
		((DiscreteCrossSectionController) ((IViewJOGL) parent.getView()).getControllerJOGL()).setSelectedMatPList(newEmptylist);
		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setClickedCommand(null);
		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().recompose();
		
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

}
