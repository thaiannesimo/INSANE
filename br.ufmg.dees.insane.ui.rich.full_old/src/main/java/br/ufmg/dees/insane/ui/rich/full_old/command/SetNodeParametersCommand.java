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
import br.ufmg.dees.insane.ui.rich.full_old.dialogs.NodesAttributesDialog;

/**
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since March 2004
 */
public class SetNodeParametersCommand implements Command, Cloneable {
	
	private InsaneInternalInterface parent;
	private Controller controller;
	private DrawingArea da;
	
//*****************************************************************************
	
	/** Creates new SetNodeParametersCommand */
	public SetNodeParametersCommand(JInternalFrame parent) {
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
		
        NodesAttributesDialog dlg = new NodesAttributesDialog(parent);
        int retVal = dlg.showDialog();
        if (retVal == TabbedDialog.OK_OPTION){
			
			ListIterator nodes = nds.listIterator();
			while(nodes.hasNext()) {
				Node node = (Node)nodes.next();
				
				if (node.getAngle() != dlg.Angle)
					changed = true;
				
				node.setAngle(dlg.Angle);
				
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
				
				if (dlg.Angle != 0) {
					
					if (node.getSpring(0) != 0)
						changed = true;
					if (node.getSpring(1) != 0)
						changed = true;
					if (node.getSpring(2) != 0)
						changed = true;
					if (node.getSpring(3) != 0)
						changed = true;
					if (node.getSpring(4) != 0)
						changed = true;
					if (node.getSpring(5) != 0)
						changed = true;
					
					node.setSpring(0, 0);
					node.setSpring(1, 0);
					node.setSpring(2, 0);
					node.setSpring(3, 0);
					node.setSpring(4, 0);
					node.setSpring(5, 0);
				} else {
					
					if (node.getSpring(0) != dlg.Kx)
						changed = true;
					if (node.getSpring(1) != dlg.Ky)
						changed = true;
					if (node.getSpring(2) != dlg.Kz)
						changed = true;
					if (node.getSpring(3) != dlg.Krx)
						changed = true;
					if (node.getSpring(4) != dlg.Kry)
						changed = true;
					if (node.getSpring(5) != dlg.Krz)
						changed = true;
					
					node.setSpring(0, dlg.Kx);
					node.setSpring(1, dlg.Ky);
					node.setSpring(2, dlg.Kz);
					node.setSpring(3, dlg.Krx);
					node.setSpring(4, dlg.Kry);
					node.setSpring(5, dlg.Krz);
				}
				
				if (node.getPreDisplacement(0) != dlg.Dx)
					changed = true;
				if (node.getPreDisplacement(1) != dlg.Dy)
					changed = true;
				if (node.getPreDisplacement(2) != dlg.Dz)
					changed = true;
				if (node.getPreDisplacement(3) != dlg.Rx)
					changed = true;
				if (node.getPreDisplacement(4) != dlg.Ry)
					changed = true;
				if (node.getPreDisplacement(5) != dlg.Rz)
					changed = true;
				
				node.setPreDisplacement(0, dlg.Dx);
				node.setPreDisplacement(1, dlg.Dy);
				node.setPreDisplacement(2, dlg.Dz);
				node.setPreDisplacement(3, dlg.Rx);
				node.setPreDisplacement(4, dlg.Ry);
				node.setPreDisplacement(5, dlg.Rz);
				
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

