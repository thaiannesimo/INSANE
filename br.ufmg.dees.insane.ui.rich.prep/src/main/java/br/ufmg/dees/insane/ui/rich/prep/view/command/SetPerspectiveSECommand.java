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

import java.util.LinkedList;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.geo.geometricTransformations.projections.Axonometric;
import br.ufmg.dees.insane.model.geo.geometricTransformations.projections.Projection;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.Translation;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/**
 * @author Fonseca, Flavio & Pitangueira, Roque & Ferreira, Reginaldo
 */
public class SetPerspectiveSECommand implements Command {
    
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    
//  ****************************************************************************
	
    /**
     * Sets a Axonometric Projection (angle 1: -45,  angle 2: 35.26).
     */
    public SetPerspectiveSECommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;
    }

//  ****************************************************************************
	
    /** The execute method. */
//    public void execute()
//    {        
//    	this.frame = (InsaneInterface)intFrame.getOwner();
//    	PrepGeoController controller = (PrepGeoController)intFrame.getView().getController();
//    	PrepViewState viewState = (PrepViewState)intFrame.getView().getViewState();
//    	
//    	Projection projection = new Axonometric(-45,35.26);
//    	
//    	((PrepViewState)intFrame.getView().getViewState()).getGeoTransformViewState().getGeoTransform().clearTransformation();
//    	((PrepViewState)intFrame.getView().getViewState()).getGeoTransformViewState().getGeoTransform().addTransformation(projection);
//    	
//    	controller.compose();
//    	controller.fit();
//    	
//    	viewState.setSnap(false);
//		intFrame.getView().getDrawingArea().setSnap(false);
//		
//    	((PrepViewState)intFrame.getView().getViewState()).setIdLastTransform(" Last transform: Projection [ SE ].");
//    	frame.getStatusBar().setStateButtons();
//    }
    
//  ****************************************************************************
    
    /** The execute method. */
    public void execute()
    {
    	this.frame = (InsaneInterface)intFrame.getOwner();

    	PrepGeoController controller = (PrepGeoController)intFrame.getView().getController();
    	PrepViewState viewState = (PrepViewState)intFrame.getView().getViewState();

    	PlanarSubdivision plnSub = intFrame.getModel().getDataStructure().getPlanarSubdivision();
    	Vertex baricenter = ComputationalGeometry.barycentre((LinkedList<Vertex>) plnSub.getVertexList());

    	double t1 = baricenter.getCoords().x;
    	double t2 = baricenter.getCoords().y;
    	double t3 = baricenter.getCoords().z;

    	Translation translation1 = new Translation(-t1,-t2,-t3);
    	Projection projection = new Axonometric(-45,35.26);
    	Translation	translation2 = new Translation(t1,t2,t3);

    	intFrame.getView().getDrawingArea().setZoom(((PrepViewState)intFrame.getView().getViewState()).getLimits());
    	viewState.getGeoTransformViewState().getGeoTransform().clearTransformation();
    	viewState.getGeoTransformViewState().getGeoTransform().addTransformation(translation1);
    	viewState.getGeoTransformViewState().getGeoTransform().addTransformation(projection);
    	viewState.getGeoTransformViewState().getGeoTransform().addTransformation(translation2);

    	controller.compose();
    	intFrame.getView().getDrawingArea().repaint();

    	viewState.setSnap(false);
    	intFrame.getView().getDrawingArea().setSnap(false);
    	frame.getStatusBar().setStateButtons();		
    	((PrepViewState)intFrame.getView().getViewState()).setIdLastTransform(" Last transform: Projection [ SE ].");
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

