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
package br.ufmg.dees.insane.ui.rich.postpJOGL.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.InternalInterfacePostpJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpViewStateJOGL;

/**
 * Command to set on/off the element labels.
 * @author Samuel Penna, Roque Pitangueira
 * @since December 2006
 */
public class ElementLabelCommand implements Command {

	private InternalInterfacePostpJOGL parent;

	/**
	 * The Constructor method for this class.
	 * @param parent The parent interface
	 */
	public ElementLabelCommand(InternalInterfacePostpJOGL parent) {
		this.parent = parent;
	}

	/** {@inheritDoc} */
	public void execute() {
		if (((PostpViewStateJOGL) ((IViewJOGL) this.parent.getView()).getViewStateJOGL()).getFaceVisualizable().isLabelOn()) {
			((PostpViewStateJOGL) ((IViewJOGL) this.parent.getView()).getViewStateJOGL()).getFaceVisualizable().setLabelOn(false);
			parent.getView().getDrawingArea().setRepainting(false);
		} else {
			((PostpViewStateJOGL) ((IViewJOGL) this.parent.getView()).getViewStateJOGL()).getFaceVisualizable().setLabelOn(true);
			parent.getView().getDrawingArea().setRepainting(true);
			parent.getView().getDrawingArea().repaint();
		}
		parent.getView().getDrawingArea().repaint();
	}

	/** {@inheritDoc} */
	public void undo() {

	}

	/** {@inheritDoc} */
	public void redo() {

	}

}
