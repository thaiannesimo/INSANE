/*
 * > /*
>  * INSANE - Interactive Structural Analysis Environment
>  *
>  * Copyright (C) 2003-2004
>  * Universidade Federal de Minas Gerais
>  * Escola de Engenharia
>  * Departamento de Engenharia de Estruturas
>  *
>  * Author's email :     insane@dees.ufmg.br
>  * Author's Website :   http://www.dees.ufmg.br/insane
>  *
>  * This program is free software; you can redistribute it and/or
>  * modify it under the terms of the GNU General Public License
>  * as published by the Free Software Foundation; either version 2
>  * of the License, or any later version.
>  *
>  * This program is distributed in the hope that it will be useful,
>  * but WITHOUT ANY WARRANTY; without even the implied warranty of
>  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
>  * GNU General Public License for more details.
>  *
>  * You should have received a copy of the GNU General Public License
>  * along with this program; if not, write to the Free Software
>  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
> 1307, USA.
 *
 */

package br.ufmg.dees.insane.commons.command;

import java.util.ResourceBundle;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;

/**
 * This class is a implementation of the interface Command.
 * @author Penna, Samuel & Pitangueira, Roque
 * @see br.ufmg.dees.insane.commons.command.Commad
 */
public class ZoomAllCommand implements Command {

	private InternalInterface parent;

	/** Creates new ZoomAllCommand */
	public ZoomAllCommand(JInternalFrame parent) {
		this.parent =(InternalInterface)parent;
	}

	/** Creates new ZoomAllCommand */
	public ZoomAllCommand() {
	}

	public void execute() {
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", parent.getOwner().getLocale());
		((InsaneInterface)parent.getOwner()).getStatusBar().addText(bundle.getString("cmdZoomAll"));
		parent.getView().getViewState().setLimits(parent.getView().getViewState().getLimitsInitial());
		parent.getView().getDrawingArea().setZoom(parent.getView().getViewState().getLimitsInitial());
		parent.getView().getDrawingArea().repaint();
	}

	public void redo() {}

	public void undo() {}

	public InternalInterface getParent() {
		return parent;
	}

	public void setParent(InternalInterface parent) {
		this.parent = parent;
	}

//	*****************************************************************************
}