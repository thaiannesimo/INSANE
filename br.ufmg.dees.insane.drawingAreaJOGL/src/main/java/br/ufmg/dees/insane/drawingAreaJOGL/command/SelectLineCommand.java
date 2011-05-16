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

//import java.awt.Cursor;
import java.awt.Image;
import java.awt.Point;
import java.awt.Toolkit;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;

/**
 * This class is a implementation of the interface Command.
 * @author Carlos Belem, Debora Cordeiro, Samuel Penna, Marco Túlio Silveira
 */
public class SelectLineCommand implements Command {

	private InternalInterface parent;

	/**
	 * Creates new ZoomCommand.
	 * @param parent The parent JInternalFrame
	 */
	public SelectLineCommand(JInternalFrame parent) {
		this.parent = (InternalInterface) parent;
	}

	/** Constructor method. */
	public SelectLineCommand() {

	}

	/** Execute method. */
	public void execute() {
		/*((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setClickedCommand(new SetSelectLineCommand(parent));
		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setRightClickedCommand(new CancelCommandJOGL(parent));
		Image img = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom24.gif"));
		try {
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setCursor(Toolkit.getDefaultToolkit().createCustomCursor(img, new Point(0, 0), new String()));
		} catch (IndexOutOfBoundsException obe) {
			System.out.println(obe.toString());
		}*/

		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().removeAllCommands();
		((IViewJOGL) parent.getView()).getViewState().getVertexVisualizable().setSelectable(true);
		((IViewJOGL) parent.getView()).getViewState().getEdgeVisualizable().setSelectable(true);
		((IViewJOGL) parent.getView()).getViewState().getFaceVisualizable().setSelectable(true);
		Image img = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Zoom24.gif"));
		
		try {
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setCursor(Toolkit.getDefaultToolkit().createCustomCursor(img, new Point(0, 0), new String()));
		} catch (IndexOutOfBoundsException obe) {
			System.out.println(obe.toString());
		}
		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setClickedCommand(new SetSelectLineCommand(parent));
		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setRightClickedCommand(new CancelCommandJOGL(parent));
		
		
		
	}

	/**
	 * Impossible to undo - not implemented.
	 */
	public void undo() {
	}

	/**
	 * Impossible to redo - not implemented.
	 */
	public void redo() {
	}

	/**
	 * Gets the parent InternalInterface of the command.
	 * @return return the parent InternalInterface of the command
	 */
	public InternalInterface getParent() {
		return parent;
	}

	/**
	 * Sets the parent InternalInterface of the command.
	 * @param parent The parent InternalInterface to be set
	 */
	public void setParent(InternalInterface parent) {
		this.parent = parent;
	}

}
