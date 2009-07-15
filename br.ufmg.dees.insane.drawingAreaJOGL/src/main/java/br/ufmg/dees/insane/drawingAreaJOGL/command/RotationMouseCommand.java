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

import java.awt.Point;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;

/**
 * Command which prepares the Interface to receive data to add lines.
 * @author Samuel Silva Penna.
 * @since 12/04/2009
 */
public class RotationMouseCommand implements Command {

	private InternalInterface intFrame;
	private boolean first = true;

	/**
	 * Creates new RotationMouseCommand.
	 * @param parent The parent InternalInterface
	 */
	public RotationMouseCommand(InternalInterface parent) {
		this.intFrame = parent;
	}

	/** {@inheritDoc} */
	public void execute() {
//		((IViewJOGL) intFrame.getView()).getControllerJOGL().computeBarycenter();
//		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().display();
		
		((IViewJOGL) intFrame.getView()).getViewStateJOGL().setInAction(true);
		if (first) {
			Point pp = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().getEventMousePressed().getPoint();
			((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().startDrag(pp);
			first = false;
		} else {
			Point pd = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().getEventMouseDragged().getPoint();
			((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().drag(pd);
		}
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().display();
	}

	/** Impossible to redo - Not implemented. */
	public void redo() {
	}

	/** Impossible to undo - Not implemented. */
	public void undo() {
	}

}
