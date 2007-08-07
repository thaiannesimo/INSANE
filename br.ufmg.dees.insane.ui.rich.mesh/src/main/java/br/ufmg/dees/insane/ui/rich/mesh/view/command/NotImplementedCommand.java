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
package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/** This command open a dialog information to indicate that some command is not implemented yet.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 03/08/2007
 * @version 03/08/2007
 */
public class NotImplementedCommand implements Command {
	
    private InternalInterfaceMesh intFrame;
	
//*****************************************************************************
	
    /** Cancel all commands and sets the cursor to the selection mode. */
    public NotImplementedCommand(InternalInterfaceMesh parent)
    {
        this.intFrame = parent;
    }
    
//*****************************************************************************
	
	/** The execute method. */
    public void execute()
    {
    	String msg = "Este comando ainda não está implementado.";
		JOptionPane.showMessageDialog(intFrame, msg, "Informação", JOptionPane.INFORMATION_MESSAGE);
	}
	
//  ****************************************************************************
	
	/** Impossible to redo - Not implemented */
    public void redo() {
    }
    
//  ****************************************************************************
	
	/** Impossible to undo - Not implemented */
    public void undo() {
    }
 
    
//  ****************************************************************************     
}

