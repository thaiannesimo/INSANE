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
import br.ufmg.dees.insane.model.disc.element.FrameElement;
import br.ufmg.dees.insane.ui.rich.full_old.InsaneInternalInterface;
import br.ufmg.dees.insane.ui.rich.full_old.dialogs.ElmPreStrainsDialog;

/**
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since April 2004
 */
public class SetElmPreStrainsCommand implements Command, Cloneable {
	
	private InsaneInternalInterface parent;
	private Controller controller;
	private DrawingArea da;
	
//*****************************************************************************
	
	/** Creates new SetElmPreStrainsCommand */
	public SetElmPreStrainsCommand(JInternalFrame parent) {
		this.parent = (InsaneInternalInterface)parent;
		controller = this.parent.getController();
		da = this.parent.getDrawing();
	}
	
//*****************************************************************************
	
	/** Execute method. */
	public void execute() {
		
		boolean changed = false;
		
		ArrayList elms = controller.getSelection();
		if ( elms.size() < 1 ) {
			controller.selectAll();
			elms = controller.getSelection();
		}
		
		if (elms.size() == 0) {
			parent.addOutputText("There is no elements in model.");
			return;
		}
		
        ElmPreStrainsDialog dlg = new ElmPreStrainsDialog(parent);
        int retVal = dlg.showDialog();
        if (retVal == TabbedDialog.OK_OPTION){
			
			ListIterator elements = elms.listIterator();
			while(elements.hasNext()) {
				FrameElement elm = (FrameElement)elements.next();
				
				if (elm.getElmPreDisplacement(0) != dlg.psDx1)
					changed = true;
				if (elm.getElmPreDisplacement(1) != dlg.psDy1)
					changed = true;
				if (elm.getElmPreDisplacement(2) != dlg.psDz1)
					changed = true;
				if (elm.getElmPreDisplacement(3) != dlg.psRx1)
					changed = true;
				if (elm.getElmPreDisplacement(4) != dlg.psRy1)
					changed = true;
				if (elm.getElmPreDisplacement(5) != dlg.psRz1)
					changed = true;
				if (elm.getElmPreDisplacement(6) != dlg.psDx2)
					changed = true;
				if (elm.getElmPreDisplacement(7) != dlg.psDy2)
					changed = true;
				if (elm.getElmPreDisplacement(8) != dlg.psDz2)
					changed = true;
				if (elm.getElmPreDisplacement(9) != dlg.psRx2)
					changed = true;
				if (elm.getElmPreDisplacement(10) != dlg.psRy2)
					changed = true;
				if (elm.getElmPreDisplacement(11) != dlg.psRz2)
					changed = true;
				
				//Setting elmPreDisplacement
				elm.setElmPreDisplacement(0, dlg.psDx1);
				elm.setElmPreDisplacement(1, dlg.psDy1);
				elm.setElmPreDisplacement(2, dlg.psDz1);
				elm.setElmPreDisplacement(3, dlg.psRx1);
				elm.setElmPreDisplacement(4, dlg.psRy1);
				elm.setElmPreDisplacement(5, dlg.psRz1);
				elm.setElmPreDisplacement(6, dlg.psDx2);
				elm.setElmPreDisplacement(7, dlg.psDy2);
				elm.setElmPreDisplacement(8, dlg.psDz2);
				elm.setElmPreDisplacement(9, dlg.psRx2);
				elm.setElmPreDisplacement(10, dlg.psRy2);
				elm.setElmPreDisplacement(11, dlg.psRz2);
				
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
			SetElmPreStrainsCommand cmd = (SetElmPreStrainsCommand)super.clone();
			return cmd;
		}catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}
	
//*****************************************************************************
}

