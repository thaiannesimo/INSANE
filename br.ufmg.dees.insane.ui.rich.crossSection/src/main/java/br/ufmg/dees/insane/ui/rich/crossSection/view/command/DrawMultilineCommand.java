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
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawMultilineKeyboardCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.DrawMultilineMouseCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.CrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionViewState;

/**
 * A command to add multilines.
 * @author Vilela, Carlos Henrique Belém
 * @since 18 dez 2008
 */
public class DrawMultilineCommand implements Command {

	private InternalInterfaceCrossSection	intFrame;

// *****************************************************************************

	/** This constructor default. */
	public DrawMultilineCommand() {
	}

	/**
	 * 
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public DrawMultilineCommand(InternalInterfaceCrossSection parent) {
		this.intFrame = parent;
	}

// ***************************************************************************

	/**
	 * The execute method.<br>
	 * Prepares the Interface to receive data to add points.
	 */
	public void execute() {
		
		((IViewJOGL) intFrame.getView()).getControllerJOGL().setDataStructure(((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getCrossSection().getDataStructure());
		
		((CrossSectionViewState) ((IViewJOGL) intFrame.getView()).getViewStateJOGL()).getPolygonVisualizable().setIsOn(false);
		((CrossSectionViewState) ((IViewJOGL) intFrame.getView()).getViewStateJOGL()).getEdgeVisualizable().setIsOn(true);
		((CrossSectionViewState) ((IViewJOGL) intFrame.getView()).getViewStateJOGL()).getFaceVisualizable().setIsOn(false);
		((CrossSectionViewState) ((IViewJOGL) intFrame.getView()).getViewStateJOGL()).getVertexVisualizable().setIsOn(true);
		
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().removeAllCommands();
		
		if (((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).isAlreadyHasCS()) {
			((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).clearCS();
		}
		
		if (intFrame.isKeyboardOn()) {
			new DrawMultilineKeyboardCommand(intFrame).execute();
		} else {
			((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().setClickedCommand(new DrawMultilineMouseCommand(intFrame));
		}

		
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().setRightClickedCommand(new CancelCommandJOGL(intFrame));
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().setCursor();
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().setShape(null);
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().setMovedCommand(new DoesNothingCommand());
	
		((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setAlreadyHasCS(false);
		
		((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getCrossSection().setDataStructure(((IViewJOGL) intFrame.getView()).getControllerJOGL().getDataStructure());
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
