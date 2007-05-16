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
package br.ufmg.dees.insane.ui.rich.prep.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.ProjTransfDialog;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 * @version 14/05/2007
 */
public class TransformCommand implements Command {
    
	private InternalInterfacePrep intFrame;
    
//  ****************************************************************************
	
    /**
     * The default constructor.
     */
    public TransformCommand(InternalInterfacePrep parent)
    {
    	this.intFrame = parent;
    }
	
//  ****************************************************************************
	
    /**
     * Shows a dialog to choose a view transformation.
     */
    public void execute()
    {
		ProjTransfDialog dlg = new ProjTransfDialog(intFrame);
		dlg.setVisible(true);
     }
	
//  ****************************************************************************
	
    /**
     * Impossible to undo - Not implemented.
     */
    public void undo() {
    }
	
//  ****************************************************************************
	
    /**
     * Impossible to redo - Not implemented.
     */
    public void redo() {
    }
    
//  ****************************************************************************
}

