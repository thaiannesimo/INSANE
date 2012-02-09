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

import br.ufmg.dees.insane.commons.dialogs.MoveObjectsDialog;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;

/**
 * A command to move objects.
 * @author Vilela, Carlos Henrique Belem
 * @since 04 mar 2009
 */
public class MoveObjectsCommand implements Command {

	private InternalInterface	intFrame;
	private boolean hasFaces;

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 * @param hasFaces a boolean indicating whether the model has faces or not
	 */
	public MoveObjectsCommand(InternalInterface parent, boolean hasFaces) {
		this.intFrame = parent;
		this.hasFaces = hasFaces;
	}

	/**
	 * The execute method.
	 */
	public void execute() {
		boolean v = ((IViewJOGL) intFrame.getView()).getControllerJOGL().getSelectedVerticesList().size() == 0;
		boolean e = ((IViewJOGL) intFrame.getView()).getControllerJOGL().getSelectedEdgesList().size() == 0;
		boolean f = ((IViewJOGL) intFrame.getView()).getControllerJOGL().getSelectedFacesList().size() == 0;
		
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().removeAllCommands();

		if (v && e && f) {
			MoveObjectsDialog dlg = new MoveObjectsDialog(intFrame, false, hasFaces);
			dlg.setVisible(true);
		} else {
			((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().setClickedCommand(new MoveObjectsSelectedCommand(intFrame));
		}

		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().setRightClickedCommand(new CancelCommandJOGL(intFrame));
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().setCursor();
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().setShape(null);
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().setMovedCommand(new DoesNothingCommand());
	}

	/** Impossible to undo - not implemented. */
	public void undo() {
	}

	/** Impossible to redo - not implemented. */
	public void redo() {
	}

} // end of this class
