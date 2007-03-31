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
import br.ufmg.dees.insane.model.disc.element.ParametricElement;
import br.ufmg.dees.insane.model.disc.integrationorder.IntegrationOrder;
import br.ufmg.dees.insane.ui.rich.full_old.InsaneInternalInterface;
import br.ufmg.dees.insane.ui.rich.full_old.dialogs.ElmGaussPointDialog;

/**
*
* @author Moreira, Renata & Pitangueira, Roque
* @since August 2005
*/
public class SetElmGaussPointCommand implements Command, Cloneable {
	
	private InsaneInternalInterface parent;
	private Controller controller;
	private DrawingArea da;
	
//*****************************************************************************
	
	/** Creates new SetElmAnalysisModelCommand */
	public SetElmGaussPointCommand(JInternalFrame parent) {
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
		
		if (elms.get(0) instanceof FrameElement){
	     	parent.addOutputText("Not implemented for Frame Element");
			return;
	     }
	     
        ElmGaussPointDialog dlg = new ElmGaussPointDialog(parent);
        int retVal = dlg.showDialog();
        if (retVal == TabbedDialog.OK_OPTION){
			ListIterator elements = elms.listIterator();
			while(elements.hasNext()){
			    ParametricElement elm = (ParametricElement)elements.next();
			    IntegrationOrder io = new IntegrationOrder(1, 1, 1);
			  
				    if (dlg.anlTypeChosen == null) {
						return;
					} else if (dlg.anlTypeChosen.equals("1 Point")) {
						 io = new IntegrationOrder(1, 1, 1);
					}
					else if (dlg.anlTypeChosen.equals("2 Points")) {
						 io = new IntegrationOrder(2, 2, 1);
					}
					else if (dlg.anlTypeChosen.equals("3 Points")) {
						 io = new IntegrationOrder(3, 3, 1);
					}
					else if (dlg.anlTypeChosen.equals("4 Points")) {
						 io = new IntegrationOrder(4, 4, 1);
					}
					else if (dlg.anlTypeChosen.equals("5 Points")) {
						 io = new IntegrationOrder(5, 5, 1);
					}
					else if (dlg.anlTypeChosen.equals("6 Points")) {
						 io = new IntegrationOrder(6, 6, 1);
					}
					//boolean existentAnl = false;
			   elm.setIntegrationOrder(io);
			   elm.generateIntegrationPoints();
			}
        }
//      parent.addToUndo((Command)this.clone());
		controller.unSelectAll();
		controller.compose();
		da.repaint();
		if (changed)parent.cleanResults();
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
			SetElmGaussPointCommand cmd = (SetElmGaussPointCommand)super.clone();
			return cmd;
		}catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}
	
//*****************************************************************************
}


