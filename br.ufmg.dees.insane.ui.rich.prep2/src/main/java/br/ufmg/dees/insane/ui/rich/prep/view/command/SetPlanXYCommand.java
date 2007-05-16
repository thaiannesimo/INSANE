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
import br.ufmg.dees.insane.model.geo.geometricTransformations.projections.Axonometric;
import br.ufmg.dees.insane.model.geo.geometricTransformations.projections.Projection;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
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
public class SetPlanXYCommand implements Command {
    
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private Projection projection;
    
//  ****************************************************************************
	
    /**
     * Sets a XY projection.
     */
    public SetPlanXYCommand(InternalInterfacePrep parent) {
        this.intFrame = parent;
        this.projection = new Axonometric(0,0);
    }
	
//  ****************************************************************************
	
    /**
     * Closes the model and exits the system.
     */
    public void execute()
    {
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	((PrepViewState)intFrame.getView().getViewState()).getGeoTransformViewState().getGeoTransform().clearTransformation();
    	((PrepViewState)intFrame.getView().getViewState()).getGeoTransformViewState().getGeoTransform().addTransformation(projection);
		intFrame.getView().getController().compose();
    	intFrame.getView().getDrawingArea().setZoom(intFrame.getView().getViewState().getLimits());
		intFrame.getView().getViewState().setSnap(true);
		intFrame.getView().getDrawingArea().setSnap(true);
    	intFrame.getView().getViewState().setGrid(true);
    	intFrame.getView().getDrawingArea().setGrid(true);
    	intFrame.getView().getDrawingArea().repaint();
    	((PrepViewState)intFrame.getView().getViewState()).setIdLastTransform(" Last transform: Projection [ XY ].");
    	frame.getStatusBar().setStateButtons();
    	frame.getStatusBar().addText("Projection in XY plane.");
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

