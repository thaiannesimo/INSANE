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

import java.awt.Color;

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.ViewState;

/**
 *
 * @author Penna, Samuel & Pitangueira, Roque
 * @since January 2006
 */
public class DistortCommand implements Command {

	private InternalInterface parent;
	private ViewState state;

	/** Creates new GridCommand */
	public DistortCommand(InternalInterface parent) {
		this.parent = parent;
	}

	/** Creates new GridCommand */
	public DistortCommand() {
	}

	public void execute() {
		Color c = new Color(238,238,238);
		state = (ViewState)parent.getView().getViewState();
		if (((InternalInterface)((InternalInterface)parent).getOwner().getDesktop().getSelectedFrame()).getView().getViewState().isDistort()) {
			((InternalInterface)((InternalInterface)parent).getOwner().getDesktop().getSelectedFrame()).getView().getViewState().setDistort(false);
			((InternalInterface)((InternalInterface)parent).getOwner().getDesktop().getSelectedFrame()).getView().getDrawingArea().setDistort(false);
			((InternalInterface)((InternalInterface)parent).getOwner().getDesktop().getSelectedFrame()).getView().getController().fit();
		} else {
			((InternalInterface)((InternalInterface)parent).getOwner().getDesktop().getSelectedFrame()).getView().getViewState().setDistort(true);
			((InternalInterface)((InternalInterface)parent).getOwner().getDesktop().getSelectedFrame()).getView().getDrawingArea().setDistort(true);
			((InternalInterface)((InternalInterface)parent).getOwner().getDesktop().getSelectedFrame()).getView().getController().fit();
		}
		((InternalInterface)((InternalInterface)parent).getOwner().getDesktop().getSelectedFrame()).getView().getDrawingArea().repaint();
	}

	public void undo() {
	}

	public void redo() {
	}

	public InternalInterface getParent() {
		return parent;
	}

	public void setParent(InternalInterface parent) {
		this.parent = parent;
	}

	public ViewState getState() {
		return state;
	}

	public void setState(ViewState state) {
		this.state = state;
	}

//	*****************************************************************************
}
