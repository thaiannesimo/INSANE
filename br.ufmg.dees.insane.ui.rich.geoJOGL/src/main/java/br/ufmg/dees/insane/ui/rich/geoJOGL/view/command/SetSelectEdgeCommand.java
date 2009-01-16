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

import java.awt.Color;
import java.awt.Cursor;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectMouseCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLView;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLViewState;

/**
 * Command which prepares the Interface to select only edges / frame elements.
 * @author Vilela, Carlos Henrique Belém
 * @since 16 jan 2009
 */
public class SetSelectEdgeCommand implements Command {

	private InternalInterfaceGeoJOGL	intFrame;
	private DrawingAreaJOGL				da;
	private GeoJOGLView 				view;
	private GeoJOGLViewState			viewState;

// *****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeoJOGL
	 */
	public SetSelectEdgeCommand(InternalInterfaceGeoJOGL parent) {
		this.intFrame = parent;
		this.view = (GeoJOGLView) intFrame.getView();
		this.viewState = (GeoJOGLViewState) view.getViewStateJOGL();
		this.da = (DrawingAreaJOGL) view.getDrawingAreaJOGL();
	}

// ***************************************************************************

	/** The execute method. */
	public void execute() {
		da.removeAllCommands();
		da.setClickedCommand(new SelectMouseCommandJOGL(intFrame));
		da.setRightClickedCommand(new SelectClearCommand(intFrame));
		da.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
		da.setShape(null);
		
		viewState.getVertexVisualizable().setSelectable(false);
		viewState.getEdgeVisualizable().setSelectable(true);
		viewState.getFaceVisualizable().setSelectable(false);
		
		intFrame.getBtnSelectVertex().setBackground(Color.LIGHT_GRAY);
		intFrame.getBtnSelectEdge().setBackground(new Color(204, 255, 204));
		intFrame.getBtnSelectFace().setBackground(Color.LIGHT_GRAY);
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
