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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.Interface;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 * @version 14/05/2007
 */

public class CascadeViewCommand implements Command {
    
    private InternalInterfacePrep intFrame;
	
//*****************************************************************************
	
    /**
     * This command organizes all internal frames in a cascace form.
     * @param InternalInterfacePrep.
     */
    public CascadeViewCommand(InternalInterfacePrep parent) {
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
    	int w = frame.getWidth();
    	int h = frame.getHeight();
    	int x = 0;
    	int y = 0;
    	int nf = intFrames.length;

    	for (int i=nf; i>0; i--)
    	{
    		try {
    			intFrames[i-1].setIcon(false);
    		} catch (PropertyVetoException e) {
    			e.printStackTrace();
    		}
    		intFrames[i-1].reshape(x,y,w/2,h/2);
    		x = x + 50;
    		y = y + 30;
    	}
    	((InsaneInterface)intFrame.getOwner()).getStatusBar().addText("Views in a cascade form.");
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

