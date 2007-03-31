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
import br.ufmg.dees.insane.ui.rich.full_old.dialogs.NodeForcesDialog;

/**
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since March 2004
 */
public class SetNodeForcesCommand implements Command, Cloneable {
	
	private InsaneInternalInterface parent;
	private Controller controller;
	private DrawingArea da;
	
//*****************************************************************************
	
	/** Creates new SetNodeForcesCommand */
	public SetNodeForcesCommand(JInternalFrame parent) {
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
		
        NodeForcesDialog dlg = new NodeForcesDialog(parent);
        int retVal = dlg.showDialog();
        if (retVal == TabbedDialog.OK_OPTION){
			
			ListIterator nodes = nds.listIterator();
			while(nodes.hasNext()) {
				Node node = (Node)nodes.next();
				
				if (node.getForce(0) != dlg.Fx)
					changed = true;
				if (node.getForce(1) != dlg.Fy)
					changed = true;
				if (node.getForce(2) != dlg.Fz)
					changed = true;
				if (node.getForce(3) != dlg.Mx)
					changed = true;
				if (node.getForce(4) != dlg.My)
					changed = true;
				if (node.getForce(5) != dlg.Mz)
					changed = true;
				
				node.setForce(0, dlg.Fx);
				node.setForce(1, dlg.Fy);
				node.setForce(2, dlg.Fz);
				node.setForce(3, dlg.Mx);
				node.setForce(4, dlg.My);
				node.setForce(5, dlg.Mz);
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
