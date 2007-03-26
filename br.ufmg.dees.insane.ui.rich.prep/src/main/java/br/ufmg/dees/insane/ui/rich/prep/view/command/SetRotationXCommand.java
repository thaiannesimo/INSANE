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

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.RotationInX;
import br.ufmg.dees.insane.ui.rich.prep.view.DesktopPrep;
import br.ufmg.dees.insane.ui.rich.prep.view.InterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/**
 * This class is a implementation of the interface Command.
 * its unabled to undo or redo.
 * its "execute" method simple closes the current model and
 * exits the system by calling <pre>System.exit(0);</pre>
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @see gui.command.AAAcommand
 */
public class SetRotationXCommand implements Command {
    
    private InterfacePrep intFrame;
    private DesktopPrep desktop;
    private RotationInX rotation;
    
//  ****************************************************************************
	
    /**
     * Creates new ExitCommand
     *
     * @see gui.command.AAAcommand#execute()
     * @param intFrame The JFrame intFrame.
     */
    public SetRotationXCommand(JInternalFrame intFrame) {
        this.intFrame = (InterfacePrep)intFrame;

    }
    
    public SetRotationXCommand() {}
	
//  ****************************************************************************
	
    /**
     * Closes the model and exits the system.
     */
    public void execute() {
        this.rotation = new RotationInX(((PrepViewState)this.intFrame.getView().getViewState()).getGeoTransformViewState().getAngleStep());
    	((PrepViewState)intFrame.getView().getViewState()).getGeoTransformViewState().getGeoTransform().addTransformation(rotation);
    	intFrame.getView().getController().compose();
    	intFrame.getView().getController().fit();
    	desktop.getDesktopTextArea().addText("Rotations in X axis.");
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

	public void setParent(InterfacePrep currentintFrame, DesktopPrep dsk)
	{
		this.intFrame = currentintFrame;
		this.desktop = (DesktopPrep)dsk;
	} 
	
//  ****************************************************************************
}

