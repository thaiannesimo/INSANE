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

import java.awt.Cursor;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.ViewStateJOGL;

/**
 * This command calls the controller to deselect all elements.
 * @author Vilela, Carlos Henrique Belem
 * @version 16 jan 2009
 */
public class SelectClearCommand implements Command {

	private InternalInterface	intFrame;
	private DrawingAreaJOGL		da;
	private IViewJOGL			view;
	private ViewStateJOGL		viewState;

// *****************************************************************************

	/**
	 * This constructor receives an internal frame.
	 * @param parent The InternalInterfaceGeoJOGL.
	 */
	public SelectClearCommand(InternalInterface parent) {
		this.intFrame = parent;
		this.view = (IViewJOGL) intFrame.getView();
		this.viewState = (ViewStateJOGL) view.getViewStateJOGL();
		this.da = (DrawingAreaJOGL) view.getDrawingAreaJOGL();
	}

	/**
	 * Default constructor.
	 */
	public SelectClearCommand() {
		
	}

// *****************************************************************************

	/** {@inheritDoc} */
	public void execute() {
		view.getControllerJOGL().deSelectAll();
		da.recompose();
		da.display();

		viewState.getVertexVisualizable().setSelectable(true);
		viewState.getEdgeVisualizable().setSelectable(true);
		viewState.getFaceVisualizable().setSelectable(true);
		
		//intFrame.getBtnSelectVertex().setBackground(new Color(238, 238, 238));
		//intFrame.getBtnSelectEdge().setBackground(new Color(238, 238, 238));
		//intFrame.getBtnSelectFace().setBackground(new Color(238, 238, 238));
		
		da.removeAllCommands();
		da.setClickedCommand(new CancelCommandJOGL(intFrame));
		da.setRightClickedCommand(new SelectClearCommand(intFrame));
		da.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
		da.setShape(null);
	}

// *****************************************************************************

	/** {@inheritDoc} */
	public void undo() {
		view.getController().selectAll();
		da.recompose();
		da.display();
	}

// *****************************************************************************
	
	/** {@inheritDoc} */
	public void redo() {
		this.execute();
	}

// ****************************************************************************
} // end of this class

