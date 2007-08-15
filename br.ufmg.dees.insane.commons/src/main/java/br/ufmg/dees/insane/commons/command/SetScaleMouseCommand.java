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

import java.awt.Image;
import java.awt.Point;
import java.awt.Toolkit;

import br.ufmg.dees.insane.commons.view.InternalInterface;

/** Command which prepares the Interface to receive data to add lines.
 *
 * @author Ferreira Reginaldo &, Fonseca, Flavio & Pitangueira, Roque
 * @since november 2006
 * @version 15/05/2007
 */
public class SetScaleMouseCommand implements Command {
    
    private InternalInterface intFrame;
	
//*****************************************************************************************************
	
    /** This constructor receives a desktop */
    public SetScaleMouseCommand(InternalInterface parent)
    {
    	this.intFrame = parent;   
    } 

//*****************************************************************************************************
	
	/** The execute method.<br>
	* Prepares the Interface to receive data to add lines.
	*/
    public void execute(){
    	Image img = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ScaleCursor16.gif"));
		try{
			intFrame.getView().getDrawingArea().setCursor(Toolkit.getDefaultToolkit().createCustomCursor(img, new Point(0, 0), new String()));
		}catch(IndexOutOfBoundsException obe){
			System.out.println(obe.toString());
		}
		intFrame.getView().getDrawingArea().setPressedCommand(new DoesNothingCommand());
    	intFrame.getView().getDrawingArea().setDraggedCommand(new ScaleMouseCommand(intFrame));
    	intFrame.getView().getDrawingArea().setReleasedCommand(new SetScaleMouseCommand(intFrame));
    	SetRelasedMouseCommand rlsCmd =  new SetRelasedMouseCommand(intFrame, new SetScaleMouseCommand(intFrame));
    	rlsCmd.execute();
    }
    
//*****************************************************************************************************
	
    /** Impossible to undo - not implemented. */
    public void undo() {}
    
//*****************************************************************************************************
	
    /** Impossible to redo - not implemented. */
    public void redo() {}
 
//***************************************************************************************************** 
}

