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
package br.ufmg.dees.insane.ui.rich.meshJOGL.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.controller.ControllerJOGL;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.dialog.DivideAndCreateMeshNonSelectedDialog;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.dialog.DivideAndCreateMeshSelectedDialog;

public class DivideAndCreateMeshCommand implements Command {
	
	private InternalInterface			intFrame;
	private ControllerJOGL				controller;

	public DivideAndCreateMeshCommand(InternalInterface parent) {		
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		controller.deSelectAll();
	}

	public void execute() {
		
		int e = controller.getSelectedEdgesList().size();
		
		if (e == 1) {
			
			DivideAndCreateMeshSelectedDialog dlg = new DivideAndCreateMeshSelectedDialog(intFrame, false);
			dlg.setVisible(true);
			
		}else{
			new DivideAndCreateMeshNonSelectedDialog (intFrame).execute();					
		}
		
	}

	public void undo() {
		
	}

	public void redo() {
		
	}
	
	
	

}
