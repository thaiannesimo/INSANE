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
package br.ufmg.dees.insane.ui.rich.learn.learn_view.command;

import java.awt.Cursor;
import java.awt.Image;
import java.awt.Point;
import java.awt.Toolkit;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;

//********************************************************************************************************
	
/** Command which prepares the Interface to receive data to add lines.
 *
 * @author Ferreira Reginaldo &, Fonseca, Flavio & Pitangueira, Roque
 * @since november 2006
 * @version 15/05/2007
 */
public class SetSpinMouseCommand implements Command {
    
    private InternalInterfaceLearn parent;

//********************************************************************************************************
  		
    /** This constructor receives a desktop */
    public SetSpinMouseCommand(InternalInterfaceLearn parent)
    {
    	this.parent = parent;   
    } 

//********************************************************************************************************
  	
	/** The execute method.<br>
	* Prepares the Interface to receive data to add lines.
	*/
    public void execute(){
    	parent.getView().getDrawingArea().setDraggedCommand(new SpinMouseCommand(parent));
    	parent.getView().getDrawingArea().setReleasedCommand(new SetSpinMouseCommand(parent));
    	parent.getView().getDrawingArea().setRightClickedCommand(new CancelCommand(parent));
		try{
			Image img = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SpinCursor.gif"));
			Cursor c = Toolkit.getDefaultToolkit().createCustomCursor(img, new Point(0, 0), new String());
			parent.getView().getDrawingArea().setCursor(c);
		}catch(IndexOutOfBoundsException obe){
			System.out.println(obe.toString());
		}
		//((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("msg"));
    }

//********************************************************************************************************
  	
    /** Impossible to undo - not implemented. */
    public void undo() {}

//********************************************************************************************************
  	
    /** Impossible to redo - not implemented. */
    public void redo() {}

//********************************************************************************************************
}

