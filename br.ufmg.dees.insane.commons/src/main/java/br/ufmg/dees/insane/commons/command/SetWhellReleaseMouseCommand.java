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

/** This command sets the default cursor to the drawing area and
 *  sets commands to the WheelMouse.
 * @author Ferreira Reginaldo & Pitangueira, Roque
 * @since 29/08/2007
 * @version 29/08/2007
 */
public class SetWhellReleaseMouseCommand implements Command {
    
    private InternalInterface intFrame;
	
//  ****************************************************************************
	
    /** This constructor receives a desktop */
    public SetWhellReleaseMouseCommand(InternalInterface parent)
    {
    	this.intFrame = parent;   
    } 

//  ****************************************************************************
	
	/** The execute method.<br> */
    public void execute()
    {
		intFrame.getView().getDrawingArea().removeAllCommands();
    	intFrame.getView().getDrawingArea().setCursor();
		intFrame.getView().getDrawingArea().setWheelCommand(new ZoomWheelCommand(intFrame));
		intFrame.getView().getDrawingArea().setMouseWheelDraggedCmd(new SetWheelMoveMouseB2Command(intFrame));
    }
    
//  ****************************************************************************
	
    /** Impossible to undo - not implemented. */
    public void undo() {}
    
//  ****************************************************************************
	
    /** Impossible to redo - not implemented. */
    public void redo() {}
 
//  **************************************************************************** 
}

