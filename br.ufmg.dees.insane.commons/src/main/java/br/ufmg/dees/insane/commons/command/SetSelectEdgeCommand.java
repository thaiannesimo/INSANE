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
package br.ufmg.dees.insane.commons.command;

import java.awt.Cursor;

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingAreaJOGL;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.commons.view.jogl.ViewStateJOGL;

/**
 * Command which prepares the Interface to select only edges / frame elements.
 * @author Vilela, Carlos Henrique Belem
 * @since 16 jan 2009
 */
public class SetSelectEdgeCommand implements Command {

	private InternalInterface	intFrame;
	private DrawingAreaJOGL		da;
	private IViewJOGL 			view;
	private ViewStateJOGL		viewState;

// *****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterface
	 */
	public SetSelectEdgeCommand(InternalInterface parent) {
		this.intFrame = parent;
		this.view = (IViewJOGL) intFrame.getView();
		this.viewState = (ViewStateJOGL) view.getViewStateJOGL();
		this.da = (DrawingAreaJOGL) view.getDrawingAreaJOGL();
	}

// ***************************************************************************

	/** The execute method. */
	public void execute() {
		if (intFrame.isKeyboardOn()) {
			boolean hasFace;
			if (intFrame.getView().getControllerJOGL().getModel().getFacesList().size() == 0) {
				hasFace = false;
			} else {
				hasFace = true;
			}
			new SelectByNameCommand(intFrame, hasFace).execute();		
		} else {
			da.removeAllCommands();
			try {
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
			} catch (IndexOutOfBoundsException obe) {
				System.out.println(obe.toString());
			}
			da.setClickedCommand(new SelectCommandJOGL(intFrame));
			da.setRightClickedCommand(new SelectClearCommand(intFrame));
			da.setShape(null);
			
			viewState.getVertexVisualizable().setSelectable(false);
			viewState.getEdgeVisualizable().setSelectable(true);
			viewState.getFaceVisualizable().setSelectable(false);
			
			//intFrame.getBtnSelectVertex().setBackground(Color.LIGHT_GRAY);
			//intFrame.getBtnSelectEdge().setBackground(new Color(204, 255, 204));
			//intFrame.getBtnSelectFace().setBackground(Color.LIGHT_GRAY);			
		}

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
