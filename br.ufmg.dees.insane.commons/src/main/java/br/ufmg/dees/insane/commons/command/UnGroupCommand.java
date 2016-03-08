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

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Group;

/**
 * @author gabriel
 *
 */
public class UnGroupCommand implements Command {

	private InternalInterface parent;

	/**
	 * @param parent the parent internal interface
	 */
	public UnGroupCommand(InternalInterface parent) {
		this.parent = parent;
	}

	/**
	 * 	
	 */
	public void execute() {
		for (int i = 0; i < parent.getView().getController().getSelectedEdgesList().size(); i++) {			
			try {
				Group group = (Group) parent.getView().getController().getSelectedEdgesList().get(i).getValue("group");
				group.unGroup();
			} catch (Exception e) {
				// TODO: handle exception
			}			
		}
		
		parent.getView().getController().deSelectAll();
		parent.getView().getDrawingArea().recompose();
		parent.getView().getDrawingArea().display();
		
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

}
