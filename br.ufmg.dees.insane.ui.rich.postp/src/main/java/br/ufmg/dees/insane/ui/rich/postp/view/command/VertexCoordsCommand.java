/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.insane.dees.ufmg.br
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
 *
 */
package br.ufmg.dees.insane.ui.rich.postp.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

/**
 * This class is a implementation of the interface Command.
 * @author Penna, Samuel & Pitangueira, Roque
 * @see br.ufmg.dees.insane.commons.command.Commad
 */
public class VertexCoordsCommand implements Command{
	
	private final InternalInterfacePostp parent;
	
	/** Creates new GridCommand */
	public VertexCoordsCommand(InternalInterfacePostp parent){
		this.parent = parent;
	}
	
	public void execute(){
		if(((PostpViewState)parent.getView().getViewState()).getVertexVisualizable().isCoordsOn()){
			((PostpViewState)parent.getView().getViewState()).getVertexVisualizable().setCoordsOn(false);
			parent.getView().getDrawingArea().setRepainting(false);
			parent.getView().getController().compose();
			parent.getView().getDrawingArea().repaint();
		}else{
			((PostpViewState)parent.getView().getViewState()).getVertexVisualizable().setCoordsOn(true);
			parent.getView().getDrawingArea().setRepainting(true);
			parent.getView().getController().compose();
			parent.getView().getDrawingArea().repaint();
		}
		parent.getView().getDrawingArea().repaint();
	}
	
	public void undo(){
	}
	
	public void redo(){
	}
	
// *****************************************************************************
}