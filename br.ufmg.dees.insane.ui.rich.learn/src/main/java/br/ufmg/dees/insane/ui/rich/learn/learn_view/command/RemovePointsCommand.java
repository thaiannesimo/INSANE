/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2005
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.ui.rich.learn.learn_view.command;

import java.util.ArrayList;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;

/** Command which prepares the Interface to receive data to add points.
 *
 * @author Fernández, Luiz
 * @since September 2007
 */
public class RemovePointsCommand implements Command {

	private InternalInterfaceLearn parent;

	public RemovePointsCommand(InternalInterfaceLearn parent)
	{
		this.parent = parent;
	}    

	/** The execute method.
	 * Prepares the Interface to receive data to add points.
	 */
	public void execute(){

		ArrayList<Vertex> pointsSelection = ((LearnController)parent.getView().getController()).getPointsSelection();
		
		for(int count = 0; count < pointsSelection.size(); count++) {
			((LearnController)parent.getView().getController()).getPoints().remove(pointsSelection.get(count));
		}
		
		parent.getView().getDrawingArea().setCursor();
		parent.getView().getController().unSelectAll();
		parent.getView().getDrawingArea().setRightClickedCommand(new DoesNothingCommand());
		parent.getView().getDrawingArea().setClickedCommand(new DoesNothingCommand());
		parent.getView().getController().compose();
		parent.getView().getDrawingArea().repaint();
	}

//	****************************************************************************

	/** Impossible to undo - not implemented. */
	public void undo() {
	}

//	****************************************************************************

	/** Impossible to redo - not implemented. */
	public void redo() {
	}

//	****************************************************************************    
}  // end of this class
