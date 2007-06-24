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
 * @author Fonseca, Flavio & Pitangueira, Roque & Ferreira, Reginaldo
 */
public class SetPerspectiveCommand implements Command {
    
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private Projection projection;
    
//  ****************************************************************************
	
    /**
     * Sets a Axonometric Projection (angle 1: -45,  angle 2: 35.26).
     */
    public SetPerspectiveCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;
        this.projection = new Axonometric(-45,35.26);
    }

//  ****************************************************************************
	
    /**
     * The execute method.
     */
    public void execute()
    {        
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	((PrepViewState)intFrame.getView().getViewState()).getGeoTransformViewState().getGeoTransform().clearTransformation();
    	((PrepViewState)intFrame.getView().getViewState()).getGeoTransformViewState().getGeoTransform().addTransformation(projection);
    	intFrame.getView().getController().compose();
    	intFrame.getView().getController().fit();
		intFrame.getView().getViewState().setSnap(false);
		intFrame.getView().getDrawingArea().setSnap(false);
    	intFrame.getView().getViewState().setGrid(false);
    	intFrame.getView().getDrawingArea().setGrid(false);
    	((PrepViewState)intFrame.getView().getViewState()).setIdLastTransform(" Last transform: Projection [ SE ].");
    	frame.getStatusBar().setStateButtons();
    	frame.getStatusBar().addText("Perspective defined.");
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

