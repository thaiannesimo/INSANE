/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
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

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;

import java.beans.PropertyVetoException;

import javax.swing.JInternalFrame;

/**
 * This class is a implementation of the interface Command.
 * its unabled to undo or redo.
 * its "execute" method simple closes the current model.
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since January 2004
 * @see gui.command.AAAcommand
 * @version 18/05/2007
 */
public class CloseCommand implements Command {
    
    private InternalInterface intFrame;
	
    /**
     * Creates new CloseCommand.
     *
     * @see gui.command.AAAcommand#execute()
     * @param parent The JInternalFrame parent.
     */
    public CloseCommand(InternalInterface parent) {
        this.intFrame = parent;
    }
	
    /**
     * Closes the current model.
     */
    public void execute() {
    	JInternalFrame interAux = ((InsaneInterface) intFrame.getOwner()).getDesktop().getSelectedFrame();
    	try {
			interAux.setIcon(true);
		} catch (PropertyVetoException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
    	interAux.dispose();
    	try {
			((InsaneInterface) intFrame.getOwner()).getDesktop().getAllFrames()[0].setSelected(true);
		} catch (PropertyVetoException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    	((InsaneInterface) intFrame.getOwner()).getStatusBar().disableStateButtons();
    	((InsaneInterface) intFrame.getOwner()).getItemClose().setCommand(new DoesNothingCommand());
    	((InsaneInterface) intFrame.getOwner()).getItemSave().setCommand(new DoesNothingCommand());
    	((InsaneInterface) intFrame.getOwner()).getItemSaveAs().setCommand(new DoesNothingCommand());
    }
 
    /**
     * Impossible to undo - Not implemented.
     */
    public void undo() {
    }
	
    /**
     * Impossible to redo - Not implemented.
     */
    public void redo() {
    }
    
}
