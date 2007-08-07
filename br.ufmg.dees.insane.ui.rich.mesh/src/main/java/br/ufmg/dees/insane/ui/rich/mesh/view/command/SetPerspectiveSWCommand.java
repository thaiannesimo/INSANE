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
package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import java.util.ArrayList;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.geometricTransformations.GeoTransform;
import br.ufmg.dees.insane.model.geo.geometricTransformations.projections.Axonometric;
import br.ufmg.dees.insane.model.geo.geometricTransformations.projections.Projection;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.Translation;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.mesh.controller.PrepMeshController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.MeshViewState;

/** 
 * This class is used to aplly a geometric transformation over the elements.
 * @author Ferreira, Reginaldo & Pitangueira, Roque.
 * @since 04/08/2007
 * @version 04/08/2007
 */
public class SetPerspectiveSWCommand implements Command {
    
    private InternalInterfaceMesh intFrame;
    private InsaneInterface frame;
    
//  ****************************************************************************
	
    /**
     * Sets a Axonometric Projection (angle 1: 45,  angle 2: 35.26).
     */
    public SetPerspectiveSWCommand(InternalInterfaceMesh parent)
    {
        this.intFrame = parent;
    }

//  ****************************************************************************
	
    /**
     * The execute method.
     */
    public void execute()
    {        
    	this.frame = (InsaneInterface)intFrame.getOwner();

    	PrepMeshController controller = (PrepMeshController)intFrame.getView().getController();
    	MeshViewState viewState = (MeshViewState)intFrame.getView().getViewState();

    	Vertex baricenter = controller.getBaricenter();
    	
    	double t1 = baricenter.getCoords().x;
    	double t2 = baricenter.getCoords().y;
    	double t3 = baricenter.getCoords().z;

    	Translation translation1 = new Translation(-t1,-t2,-t3);
    	Projection projection = new Axonometric(45,35.26);
    	Translation	translation2 = new Translation(t1,t2,t3);

    	viewState.getGeoTransformViewState().getGeoTransform().setTransformations(new ArrayList<GeoTransform>());
    	viewState.getGeoTransformViewState().getGeoTransform().addTransformation(new Axonometric(0,0));
    	viewState.getGeoTransformViewState().getGeoTransform().addTransformation(translation1);
    	viewState.getGeoTransformViewState().getGeoTransform().addTransformation(projection);
    	viewState.getGeoTransformViewState().getGeoTransform().addTransformation(translation2);

    	controller.compose();
    	intFrame.getView().getDrawingArea().repaint();

    	viewState.setSnap(false);
    	intFrame.getView().getDrawingArea().setSnap(false);
    	frame.getStatusBar().setStateButtons();		
    	((MeshViewState)intFrame.getView().getViewState()).setIdLastTransform(" Last transform: Projection [ SW ].");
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

