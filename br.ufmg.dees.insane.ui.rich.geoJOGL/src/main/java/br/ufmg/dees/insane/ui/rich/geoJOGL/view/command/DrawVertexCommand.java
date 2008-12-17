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
package br.ufmg.dees.insane.ui.rich.geoJOGL.view.command;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLView;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.dialog.DrawVertexDialog;

/**
 * Command which prepares the Interface to receive data to add points.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since January 2004
 * @version 31/07/2007
 */
public class DrawVertexCommand implements Command {

	private InternalInterfaceGeoJOGL	intFrame;

// *****************************************************************************

	/** This constructor default. */
	public DrawVertexCommand() {
	}

	/**
	 * 
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public DrawVertexCommand(InternalInterfaceGeoJOGL parent) {
		this.intFrame = parent;
	}

// ***************************************************************************

	/**
	 * The execute method.<br>
	 * Prepares the Interface to receive data to add points.
	 */
	public void execute() {
		((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().removeAllCommands();

		if (intFrame.isKeyboardOn()) {
			DrawVertexDialog dlg = new DrawVertexDialog(intFrame, false);
			dlg.setVisible(true);
		} else {
			((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().setClickedCommand(new MAddVertexCommand(intFrame));
		}

		((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().setRightClickedCommand(new CancelCommand(intFrame));
		((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().setCursor();
		((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().setShape(null);
		((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().setMovedCommand(new DoesNothingCommand());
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
