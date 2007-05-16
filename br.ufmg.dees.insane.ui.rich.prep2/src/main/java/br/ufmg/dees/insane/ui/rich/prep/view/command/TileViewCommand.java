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

import java.beans.PropertyVetoException;

import javax.swing.JInternalFrame;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.Interface;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 * @version 14/05/2007
 */

public class TileViewCommand implements Command {
    
    private InternalInterfacePrep intFrame;
	
//*****************************************************************************
	
    /**
     * This command organizes all internal frames in a tile form.
     * @param InternalInterfacePrep.
     */
    public TileViewCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;
    }
	
//*****************************************************************************
	
    /**
     * Closes the model and exits the system.
     */
    
    public void execute() 
    {
    	Interface frame = intFrame.getOwner();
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
    	h = (frame.getHeight() - (frame.getJMenuBar().getHeight() + frame.getToolPaneN().getHeight() + 100)) / 2;

    	if (intFrames.length == 2)
    	{
    		intFrames[1].reshape(0,      0,  w/2, 2*h);
    		intFrames[0].reshape(0+w/2,  0,  w/2, 2*h);
    	}
    	else if (intFrames.length == 3)
    	{
    		intFrames[2].reshape(0,       0,     w/2, h);
    		intFrames[1].reshape(0+w/2,   0,     w/2, 2*h);
    		intFrames[0].reshape(0,       0+h,   w/2, h);    		   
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
    	else
    	{
    		String msg = "Tile command is possible only for 2 or 6 views.";
    		((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(msg);
    		JOptionPane.showMessageDialog(null, msg, "Alert Message", JOptionPane.INFORMATION_MESSAGE);
    	}
    	((InsaneInterface)intFrame.getOwner()).getStatusBar().addText("Views in a tile form.");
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

