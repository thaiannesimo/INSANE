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
import br.ufmg.dees.insane.ui.rich.full_old.dialogs.ElmLiberationsDialog;

/**
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since April 2004
 */
public class SetElmLiberationsCommand implements Command, Cloneable {
	
	private InsaneInternalInterface parent;
	private Controller controller;
	private DrawingArea da;
	
//*****************************************************************************
	
	/** Creates new SetElmLiberationsCommand */
	public SetElmLiberationsCommand(JInternalFrame parent) {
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
		
        ElmLiberationsDialog dlg = new ElmLiberationsDialog(parent);
        int retVal = dlg.showDialog();
        if (retVal == TabbedDialog.OK_OPTION){
			
			ListIterator elements = elms.listIterator();
			while(elements.hasNext()) {
				FrameElement elm = (FrameElement)elements.next();
				
				if (elm.getLiberation(0) != dlg.Ldx1)
					changed = true;
				if (elm.getLiberation(1) != dlg.Ldy1)
					changed = true;
				if (elm.getLiberation(2) != dlg.Ldz1)
					changed = true;
				if (elm.getLiberation(3) != dlg.Lrx1)
					changed = true;
				if (elm.getLiberation(4) != dlg.Lry1)
					changed = true;
				if (elm.getLiberation(5) != dlg.Lrz1)
					changed = true;
				if (elm.getLiberation(6) != dlg.Ldx2)
					changed = true;
				if (elm.getLiberation(7) != dlg.Ldy2)
					changed = true;
				if (elm.getLiberation(8) != dlg.Ldz2)
					changed = true;
				if (elm.getLiberation(9) != dlg.Lrx2)
					changed = true;
				if (elm.getLiberation(10) != dlg.Lry2)
					changed = true;
				if (elm.getLiberation(11) != dlg.Lrz2)
					changed = true;
				
				//Setting LiberationsAtExtremities
				elm.setLiberation(0, dlg.Ldx1);
				elm.setLiberation(1, dlg.Ldy1);
				elm.setLiberation(2, dlg.Ldz1);
				elm.setLiberation(3, dlg.Lrx1);
				elm.setLiberation(4, dlg.Lry1);
				elm.setLiberation(5, dlg.Lrz1);
				elm.setLiberation(6, dlg.Ldx2);
				elm.setLiberation(7, dlg.Ldy2);
				elm.setLiberation(8, dlg.Ldz2);
				elm.setLiberation(9, dlg.Lrx2);
				elm.setLiberation(10, dlg.Lry2);
				elm.setLiberation(11, dlg.Lrz2);
				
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
			SetElmLiberationsCommand cmd = (SetElmLiberationsCommand)super.clone();
			return cmd;
		}catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}
	
//*****************************************************************************
}

