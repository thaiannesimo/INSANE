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
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.RotationInY;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.Transformation;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.Translation;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/**
 * @author Fonseca, Flavio & Pitangueira, Roque & Ferreira, Reginaldo
 */
public class SetRotationYCommand implements Command {
    
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    
//  ****************************************************************************
	
    /**
     * Sets Rotation in Y with 5 units of increment.
     */
    public SetRotationYCommand(InternalInterfacePrep parent)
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
    	   
    	double T1 = ComputationalGeometry.barycentre((LinkedList<Vertex>) intFrame.getModel().getDataStructure().getPlanarSubdivision().getVertexList()).getCoords().x;
    	double T2 = ComputationalGeometry.barycentre((LinkedList<Vertex>) intFrame.getModel().getDataStructure().getPlanarSubdivision().getVertexList()).getCoords().y;
    	double T3 = ComputationalGeometry.barycentre((LinkedList<Vertex>) intFrame.getModel().getDataStructure().getPlanarSubdivision().getVertexList()).getCoords().z;
    	
    	Translation translation1 = new Translation(-T1,-T2,-T3);
    	Transformation	rotation = new RotationInY(5);
    	Translation	translation2 = new Translation(T1,T2,T3);
        
    	((PrepViewState)intFrame.getView().getViewState()).getGeoTransformViewState().getGeoTransform().addTransformation(translation1);
    	((PrepViewState)intFrame.getView().getViewState()).getGeoTransformViewState().getGeoTransform().addTransformation(rotation);
    	((PrepViewState)intFrame.getView().getViewState()).getGeoTransformViewState().getGeoTransform().addTransformation(translation2);
    	
    	intFrame.getView().getController().compose();
    	intFrame.getView().getDrawingArea().repaint();
    	frame.getStatusBar().addText("Rotations in Y axis.");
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

