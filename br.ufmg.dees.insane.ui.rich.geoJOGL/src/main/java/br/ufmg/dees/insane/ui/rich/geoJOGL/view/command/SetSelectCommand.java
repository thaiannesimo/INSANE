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

import java.awt.Cursor;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectCommandJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLView;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLViewState;

/**
 * A command to select objects.
 * @author Vilela, Carlos Henrique Belém
 * @since 19 dez 2008
 */
public class SetSelectCommand implements Command {

	private InternalInterfaceGeoJOGL	intFrame;

// *****************************************************************************

	/**
     * Default constructor.
     * @param   parent The parent JFrame
     */
    public SetSelectCommand(InternalInterfaceGeoJOGL parent) {
        this.intFrame = parent;
    }
	
 // ***************************************************************************
    
    /**
	 * The execute method.<br>
	 * Prepares the Interface to select objects.
	 */
	public void execute() {
		((GeoJOGLViewState) ((GeoJOGLView) intFrame.getView()).getViewStateJOGL()).getVertexVisualizable().setSelectable(true);
		((GeoJOGLViewState) ((GeoJOGLView) intFrame.getView()).getViewStateJOGL()).getEdgeVisualizable().setSelectable(true);
		((GeoJOGLViewState) ((GeoJOGLView) intFrame.getView()).getViewStateJOGL()).getFaceVisualizable().setSelectable(true);

		((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().removeAllCommands();
		((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().setClickedCommand(new SelectCommandJOGL(intFrame));
		((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().setRightClickedCommand(new DoesNothingCommand());
		((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
		((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().setShape(null);
	}

// ***************************************************************************

	/** Impossible to undo - not implemented. */
	public void undo() {
	}

// ****************************************************************************

	/** Impossible to redo - not implemented. */
	public void redo() {
	}

// ****************************************************************************

} // end of this class
