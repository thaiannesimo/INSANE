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
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.commons.view.jogl.ViewStateJOGL;

/**
 * Command which prepares the Interface to receive data to add lines, it works for OpenGl.
 * @author Penna, Samuel & Cordeiro, Debora
 * @since December 2008
 * @version 27/04/09
 */
public class SelectMouseCommandJOGL implements Command {
	
	private InternalInterface intFrame;
	private IViewJOGL 			view;
	private ViewStateJOGL		viewState;

		
	/** This constructor receives a desktop.
	  * @param parent The parent InternalInterface
	 */
	public SelectMouseCommandJOGL(InternalInterface parent) {
		this.intFrame = parent;
		this.view = (IViewJOGL) intFrame.getView();
		this.viewState = (ViewStateJOGL) view.getViewStateJOGL();
	}
	
	/**
	 * The execute method.<br>
	 * Prepares the Interface to receive data to add lines.
	 */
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
			((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().removeAllCommands();
			viewState.getVertexVisualizable().setSelectable(true);
			viewState.getEdgeVisualizable().setSelectable(true);
			viewState.getFaceVisualizable().setSelectable(true);
			
			try {
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
			} catch (IndexOutOfBoundsException obe) {
				System.out.println(obe.toString());
			}
			((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().setClickedCommand(new SelectCommandJOGL(intFrame));
			((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().setRightClickedCommand(new CancelCommandJOGL(intFrame));			
		}

	}
	
	/** Impossible to undo - not implemented. */
	public void undo() {
	}
	
	/** Impossible to redo - not implemented. */
	public void redo() {
	}
	
}
