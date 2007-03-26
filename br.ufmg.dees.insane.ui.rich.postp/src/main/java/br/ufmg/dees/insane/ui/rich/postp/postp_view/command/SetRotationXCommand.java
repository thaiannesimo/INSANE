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
package br.ufmg.dees.insane.ui.rich.postp.postp_view.command;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.RotationInX;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.DesktopPostp;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.InterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.PostpViewState;

/**
 * This class is a implementation of the interface Command.
 * its unabled to undo or redo.
 * its "execute" method simple closes the current model and
 * exits the system by calling <pre>System.exit(0);</pre>
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @see gui.command.Command
 */
public class SetRotationXCommand implements Command {
    
    private InterfacePostp parent;
    private RotationInX rotation;
    
//*****************************************************************************
	
    /**
     * Creates new ExitCommand
     *
     * @see gui.command.Command#execute()
     * @param parent The JFrame parent.
     */
    public SetRotationXCommand(JInternalFrame parent) {
        this.parent = (InterfacePostp)parent;
       // this.rotation = new RotationInX(((PostpViewState)this.parent.getView().getViewState()).getGeoTransformViewState().getAngleStep());

    }
    
    public SetRotationXCommand() {

    }
	
//*****************************************************************************
	
    /**
     * Closes the model and exits the system.
     */
    public void execute() {
        this.rotation = new RotationInX( ((DesktopPostp)((InterfacePostp)this.parent).getDesktop()).getSetAngleStepField().getValue());
    	((PostpViewState)parent.getView().getViewState()).getGeoTransformViewState().getGeoTransform().addTransformation(rotation);
    	if(this.parent.getView().getViewState().isDistort()){
    		parent.getView().getController().fit();
        	parent.getView().getController().compose();
        	parent.getView().getDrawingArea().repaint();
    	}else{
    		parent.getView().getController().compose();
        	parent.getView().getDrawingArea().repaint();
    	}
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

	public InterfacePostp getParent() {
		return parent;
	}

	public void setParent(InterfacePostp parent) {
		this.parent = parent;
	}
    
//*****************************************************************************
}

