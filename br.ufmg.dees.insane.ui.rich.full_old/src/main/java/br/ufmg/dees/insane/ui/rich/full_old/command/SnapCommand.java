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

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.full_old.InsaneInternalInterface;

/**
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since January 2004
 */
public class SnapCommand implements Command {
	
    private InsaneInternalInterface parent;
    
//*****************************************************************************
	
    /** Creates new SnapCommand */
    public SnapCommand(JInternalFrame parent) {
        this.parent = (InsaneInternalInterface)parent;
    }
	
//*****************************************************************************
	
	/** Execute method. */
    public void execute() {
        if (parent.getModel().getState().getSnap()) {
            parent.getModel().getState().setSnap(false);
            parent.getDrawing().setRepainting(false);
        	parent.getDrawing().setSnap(false);
			parent.addOutputText("Snap is now off.");
        } else {
            parent.getModel().getState().setSnap(true);
        	parent.getDrawing().setSnap(true);
			parent.addOutputText("Snap is now on.");
        }
        parent.getDrawing().repaint();
		parent.setStateButtons();
    }
	
//*****************************************************************************
	
	/** Impossible to undo - Not implemented. */
    public void redo() {}
    
//*****************************************************************************
	
	/** Impossible to redo - Not implemented. */
    public void undo() {}
    
//*****************************************************************************
}

