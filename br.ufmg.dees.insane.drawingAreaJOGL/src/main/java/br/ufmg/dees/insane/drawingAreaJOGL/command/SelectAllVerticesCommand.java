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
package br.ufmg.dees.insane.drawingAreaJOGL.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.ViewStateJOGL;

/**
 * @author Vilela, Carlos Henrique Belem
 * @since 19 jan 2009
 */
public class SelectAllVerticesCommand implements Command {

	private InternalInterface	intFrame;
	private ControllerJOGL		controller;
	private DrawingAreaJOGL		da;
	private IViewJOGL 			view;
	private ViewStateJOGL		viewState;
	private static final String VERTEX_COMPOSER = "VERTEX_COMPOSER";
	private int clicks = 0;
// ****************************************************************************

	/**
	 * Creates new SelectAllEdgesCommand.
	 * @param parent the parent Internal Interface GeoJOGL
	 */
	public SelectAllVerticesCommand(InternalInterface parent) {
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL();
		this.view = (IViewJOGL) intFrame.getView();
		this.viewState = (ViewStateJOGL) view.getViewStateJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
	}

// ****************************************************************************

	/**
	 * The execute method.
	 */
	public void execute() {
		
		viewState.getVertexVisualizable().setSelectable(true);
		
		clicks++;
		if (clicks % 2 != 0) {
			controller.getComposer(VERTEX_COMPOSER).selectAll();
			da.recompose();
			da.display();	
		} else {
			controller.getComposer(VERTEX_COMPOSER).deSelectAll();
			da.recompose();
			da.display();
		}
	}

// ****************************************************************************

	/** The undo method. */
	public void undo() {
		controller.deSelectAll();
		da.recompose();
		da.display();
	}

// ****************************************************************************

	/** The redo method. */
	public void redo() {
		this.execute();
	}

// ****************************************************************************
} // end of this class

