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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.RotationInZ;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/**
 * @author Fonseca, Flavio & Pitangueira, Roque & Ferreira, Reginaldo
 */
public class SetRotationZCommand implements Command {
    
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private RotationInZ rotation;
    
//  ****************************************************************************
	
    /**
     * Sets Rotation in Z with 5 units of increment.
     */
    public SetRotationZCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;
    }

//  ****************************************************************************
	
    /**
     * Closes the model and exits the system.
     */
    public void execute() 
    {
    	this.frame = (InsaneInterface)intFrame.getOwner();
        this.rotation = new RotationInZ(5);
    	((PrepViewState)intFrame.getView().getViewState()).getGeoTransformViewState().getGeoTransform().addTransformation(rotation);
    	intFrame.getView().getController().compose();
    	intFrame.getView().getController().fit();
    	frame.getStatusBar().addText("Rotations in Z axis.");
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
}

