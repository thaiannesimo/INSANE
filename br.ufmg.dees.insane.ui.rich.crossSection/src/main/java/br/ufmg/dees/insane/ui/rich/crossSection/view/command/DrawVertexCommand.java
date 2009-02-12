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
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.CancelCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawVertexKeyboardCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawVertexMouseCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.CrossSectionController;

/**
 * A command to add vertices.
 * @author Vilela, Carlos Henrique Belém
 * @since 17 dez 2008
 */
public class DrawVertexCommand implements Command {

	private InternalInterfaceCrossSection	intFrame;

// *****************************************************************************

	/** This constructor default. */
	public DrawVertexCommand() {
	}

	/**
	 * 
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public DrawVertexCommand(InternalInterfaceCrossSection parent) {
		this.intFrame = parent;
	}

// ***************************************************************************

	/**
	 * The execute method.<br>
	 * Prepares the Interface to receive data to add points.
	 */
	public void execute() {
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().removeAllCommands();
		
		((IViewJOGL) intFrame.getView()).getControllerJOGL().setDataStructure(((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getCrossSection().getDataStructure());
		
				
		if (intFrame.isKeyboardOn()) {
			new DrawVertexKeyboardCommand(intFrame).execute();
		} else {
			((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().setClickedCommand(new DrawVertexMouseCommand(intFrame));
		}

		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().setRightClickedCommand(new CancelCommandJOGL(intFrame));
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().setCursor();
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().setShape(null);
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().setMovedCommand(new DoesNothingCommand());
		
		((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getCrossSection().setDataStructure(((IViewJOGL) intFrame.getView()).getControllerJOGL().getDataStructure());
		((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setCrossSection(((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getCrossSection());
	}

// ****************************************************************************

	/** Impossible to undo - not implemented. */
	public void undo() {
	}

// ****************************************************************************

	/** Impossible to redo - not implemented. */
	public void redo() {
	}

// ****************************************************************************

} // end of this class
