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
package br.ufmg.dees.insane.commons.command;

import br.ufmg.dees.insane.commons.view.InternalInterface;

/** Command which prepares the Interface to receive data to add lines.
 *
 * @author Ferreira Reginaldo &, Fonseca, Flavio & Pitangueira, Roque
 * @since november 2006
 * @version 15/05/2007
 */
public class SetRelasedMouseCommand implements Command {
    
    private InternalInterface intFrame;
    private Command cmd;
	
//  ****************************************************************************
	
    /** This constructor receives a desktop */
    public SetRelasedMouseCommand(InternalInterface parent, Command cmd){
    	this.intFrame = parent;   
    	this.cmd = cmd;
    } 

//  ****************************************************************************
	
	/** The execute method.<br>
	* Prepares the Interface to receive data to add lines.
	*/
    public void execute(){
    	intFrame.getView().getDrawingArea().setReleasedCommand(cmd);
    	intFrame.getView().getViewState().setInAction(false);
    	intFrame.getView().getDrawingArea().repaint();
    }
    
//  ****************************************************************************
	
    /** Impossible to undo - not implemented. */
    public void undo() {}
    
//  ****************************************************************************
	
    /** Impossible to redo - not implemented. */
    public void redo() {}
 
//  **************************************************************************** 
}

