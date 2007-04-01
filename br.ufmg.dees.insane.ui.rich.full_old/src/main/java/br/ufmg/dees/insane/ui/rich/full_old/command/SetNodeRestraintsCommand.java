/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.ui.rich.full_old.command;

import java.util.ArrayList;
import java.util.ListIterator;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.model.disc.node.Node;
import br.ufmg.dees.insane.ui.rich.full_old.InsaneInternalInterface;
import br.ufmg.dees.insane.ui.rich.full_old.dialogs.NodeRestraintsDialog;

/**
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since March 2004
 */
public class SetNodeRestraintsCommand implements Command, Cloneable {
	
	private InsaneInternalInterface parent;
	private Controller controller;
	private DrawingArea da;
	
//*****************************************************************************
	
	/** Creates new SetNodeRestraintsCommand */
	public SetNodeRestraintsCommand(JInternalFrame parent) {
		this.parent = (InsaneInternalInterface)parent;
		controller = this.parent.getController();
		da = this.parent.getDrawing();
	}
	
//*****************************************************************************
	
	/** Execute method. */
	public void execute() {
		
		boolean changed = false;
		
		ArrayList nds = controller.getSelection();
		if ( nds.size() < 1 ) {
			controller.selectAll();
			nds = controller.getSelection();
		}
		
		if (nds.size() == 0) {
			parent.addOutputText("There is no nodes in model.");
			return;
		}
		
        NodeRestraintsDialog dlg = new NodeRestraintsDialog(parent);
        int retVal = dlg.showDialog();
        if (retVal == TabbedDialog.OK_OPTION){
			
			ListIterator nodes = nds.listIterator();
			while(nodes.hasNext()) {
				Node node = (Node)nodes.next();
				
				if (node.getRestraint(0) != dlg.Rdx)
					changed = true;
				if (node.getRestraint(1) != dlg.Rdy)
					changed = true;
				if (node.getRestraint(2) != dlg.Rdz)
					changed = true;
				if (node.getRestraint(3) != dlg.Rrx)
					changed = true;
				if (node.getRestraint(4) != dlg.Rry)
					changed = true;
				if (node.getRestraint(5) != dlg.Rrz)
					changed = true;
				
				node.setRestraint(0, dlg.Rdx);
				node.setRestraint(1, dlg.Rdy);
				node.setRestraint(2, dlg.Rdz);
				node.setRestraint(3, dlg.Rrx);
				node.setRestraint(4, dlg.Rry);
				node.setRestraint(5, dlg.Rrz);
			}
			
		}
		
		//parent.addToUndo((Command)this.clone());
		controller.unSelectAll();
		controller.compose();
		da.repaint();
		
		if (changed)
			parent.cleanResults();
		
	}
	
//*****************************************************************************
	
	/** Impossible to undo - not implemented. */
	public void undo() {
	}
	
//*****************************************************************************
	
	/** Impossible to redo - not implemented. */
	public void redo() {
	}
	
//*****************************************************************************
	
	/** Clone method. */
	public Object clone() {
		try {
			SetNodeParametersCommand cmd = (SetNodeParametersCommand)super.clone();
			return cmd;
		}catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}
	
//*****************************************************************************
}
