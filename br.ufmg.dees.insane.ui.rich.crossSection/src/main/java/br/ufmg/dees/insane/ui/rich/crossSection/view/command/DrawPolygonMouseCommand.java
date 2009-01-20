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
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionView;

/**
 * A command to add multilines, now addapted to be used to draw cross sections.
 * @author Vilela, Carlos & Cordeiro, Debora
 * @since 20 jan 2009
 */
public class DrawPolygonMouseCommand implements Command {

	private InternalInterfaceCrossSection	intFrame;

	/** This constructor default. */
	public DrawPolygonMouseCommand() {
	}

	/**
	 * 
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public DrawPolygonMouseCommand(InternalInterfaceCrossSection parent) {
		this.intFrame = parent;
	}

	/**
	 * The execute method.<br>
	 * Prepares the Interface to receive data to add points.
	 */
	public void execute() {
		((CrossSectionView) intFrame.getView()).getDrawingAreaJOGL().removeAllCommands();

//		if (intFrame.isKeyboardOn()) {
//			new DrawMultilineKeyboardCommand(intFrame).execute();
//		} else {
			//((CrossSectionView) intFrame.getView()).getDrawingAreaJOGL().setClickedCommand(new DrawMultilineMouseCommand(intFrame));
//		}

		((CrossSectionView) intFrame.getView()).getDrawingAreaJOGL().setRightClickedCommand(new CancelCommandJOGL(intFrame));
		((CrossSectionView) intFrame.getView()).getDrawingAreaJOGL().setCursor();
		((CrossSectionView) intFrame.getView()).getDrawingAreaJOGL().setShape(null);
		((CrossSectionView) intFrame.getView()).getDrawingAreaJOGL().setMovedCommand(new DoesNothingCommand());
	}

	/** Impossible to undo - not implemented. */
	public void undo() {
	}


	/** Impossible to redo - not implemented. */
	public void redo() {
	}

} // end of this class