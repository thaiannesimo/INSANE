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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.controller.GeoJOGLPrepController;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLView;

/**
 * @author Vilela, Carlos Henrique Belém
 * @since 19 jan 2009
 */
public class SelectAllVerticesCommand implements Command {

	private InternalInterfaceGeoJOGL	intFrame;
	private GeoJOGLPrepController		controller;
	private DrawingAreaJOGL				da;

// ****************************************************************************

	/**
	 * Creates new SelectAllVerticesCommand.
	 * @param parent the parent Internal Interface GeoJOGL
	 */
	public SelectAllVerticesCommand(InternalInterfaceGeoJOGL parent) {
		this.intFrame = parent;
		this.controller = (GeoJOGLPrepController) ((IViewJOGL) parent.getView()).getControllerJOGL();
		this.da = ((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL();
	}

// ****************************************************************************

	/**
	 * The execute method.
	 */
	public void execute() {
		controller.deSelectAll();
		da.repaint();
		
		controller.getVertexComposer().selectAll();
		da.repaint();
	}

// ****************************************************************************

	/** The undo method. */
	public void undo() {
		controller.deSelectAll();
		da.repaint();
	}

// ****************************************************************************

	/** The redo method. */
	public void redo() {
		this.execute();
	}

// ****************************************************************************
} // end of this class

