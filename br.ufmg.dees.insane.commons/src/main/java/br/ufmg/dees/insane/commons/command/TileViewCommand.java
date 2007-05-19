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

import java.beans.PropertyVetoException;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.Interface;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 * @version 14/05/2007
 */

public class TileViewCommand implements Command {
    
    private Interface frame;
	
//*****************************************************************************
	
    /**
     * This command organizes all internal frames in a tile form.
     * @param InternalInterfacePrep.
     */
    public TileViewCommand(Interface parent)
    {
        this.frame = parent;
    }
	
//*****************************************************************************
	
    /**
     * Closes the model and exits the system.
     */
    
    public void execute() 
    {
    	JInternalFrame intFrames[] = frame.getDesktop().getAllFrames();

    	for (int i=0; i<intFrames.length; i++)
    	{
    		try {
    			intFrames[i].setIcon(false);
    		} catch (PropertyVetoException e) {
    			e.printStackTrace();
    		}
    	}

    	int w, h;

    	w = frame.getWidth()  - (frame.getToolPaneW().getWidth() + frame.getToolPaneE().getWidth() + 5); 
    	h = (frame.getHeight() - (frame.getJMenuBar().getHeight() + frame.getToolPaneN().getHeight() + 95));

    	if (intFrames.length == 2)
    	{
    		intFrames[0].reshape(intFrames[0].getLocation().x, intFrames[0].getLocation().y,  w/2, h);
    		intFrames[1].reshape(intFrames[0].getLocation().x+w/2,  0,  w/2, h);
    		//intFrames[0].reshape(0+w/2,  0,  w/2, 2*h);
    	}
    	else if (intFrames.length == 3)
    	{
    		intFrames[2].reshape(0,       0,     w/2, h/2);
    		intFrames[1].reshape(intFrames[2].getLocation().x+w/2,   0,     w/2, h);
    		intFrames[0].reshape(0,       intFrames[2].getLocation().y+h/2,   w/2, h/2);    		   
    	}
    	else if (intFrames.length == 4) // 4 views
    	{
    		intFrames[3].reshape(0,       0,     w/2, h);
    		intFrames[2].reshape(0+w/2,   0,     w/2, h);
    		intFrames[1].reshape(0,       0+h,   w/2, h);
    		intFrames[0].reshape(0+w/2,   0+h,   w/2, h);       		   
    	}
    	else if (intFrames.length == 5) // 5 views
    	{
    		intFrames[4].reshape(0,       0,        w/3, 2*h);
    		intFrames[3].reshape(0+w/3,     0,      w/3, h);
    		intFrames[2].reshape(0+2*w/3,   0,      w/3, h);
    		intFrames[1].reshape(0+w/3,     0+h,    w/3, h);
    		intFrames[0].reshape(0+2*w/3,   0+h,    w/3, h);       		   
    	}
    	else  if (intFrames.length == 6) // 6 views
    	{
    		intFrames[5].reshape(0,         0,      w/3, h);
    		intFrames[4].reshape(0+w/3,     0,      w/3, h);
    		intFrames[3].reshape(0+2*w/3,   0,      w/3, h);
    		intFrames[2].reshape(0,         0+h,    w/3, h);
    		intFrames[1].reshape(0+w/3,     0+h,    w/3, h);
    		intFrames[0].reshape(0+2*w/3,   0+h,    w/3, h);       		   
    	}      	
    	((InsaneInterface)(frame)).getStatusBar().addText("Views in a tile form.");
     }
	
//*****************************************************************************
	
    /**
     * Impossible to undo - Not implemented.
     */
    public void undo() {
    }
	
//*****************************************************************************
	
    /**
     * Impossible to redo - Not implemented.
     */
    public void redo() {
    }
    
//*****************************************************************************
}

