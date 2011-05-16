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

import javax.media.opengl.GL;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This class is a implementation of the interface Command, it works for JOGL.
 * @author Samuel Penna, Roque Pitangueira, Debora Cordeiro
 * @see br.ufmg.dees.insane.commons.command.Commad
 */
public class SelectCommandJOGL implements Command {

	private InternalInterface parent;
	private boolean isSelected;

	/**
	 * Creates new SelectCommand.
	 * @param parent The parent InternalInterface
	 */
	public SelectCommandJOGL(InternalInterface parent) {
		this.parent = parent;
	}

	/** {@inheritDoc} */
	public void execute() {
		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
//		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setPick(true);
		IPoint3d p = ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().getPickCoord();
		((IViewJOGL) parent.getView()).getControllerJOGL().select(p);
		
		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().recompose();
		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().display();
	}

	/** {@inheritDoc} */
	public void undo() {

	}

	/** {@inheritDoc} */
	public void redo() {

	}

	/**
	 * Return the boolean.
	 * @return the isSelected the boolean.
	 */
	public boolean isSelected() {
		return isSelected;
	}

	/**
	 * Set the boolean to isSelected.
	 * @param isSelected the isSelected to set
	 */
	public void setSelected(boolean isSelected) {
		this.isSelected = isSelected;
	}

}
