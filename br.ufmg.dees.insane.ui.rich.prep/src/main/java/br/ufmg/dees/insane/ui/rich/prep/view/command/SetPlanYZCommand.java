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

import java.util.ArrayList;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.model.geo.geometricTransformations.GeoTransform;
import br.ufmg.dees.insane.model.geo.geometricTransformations.projections.Axonometric;
import br.ufmg.dees.insane.model.geo.geometricTransformations.projections.OrtographicsXZ;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.RotationInY;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.Translation;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/** This command makes a projection at YZ plane.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 */
public class SetPlanYZCommand implements Command {
    
    private InternalInterfacePrep intFrame;
    private double Tx = 0;

//  *****************************************************************************
	
    /** Sets a YZ projection. */
    public SetPlanYZCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;
    }

//  *****************************************************************************
	
    /** The execute method.*/
    public void execute()
    {
    	Vertex baricenter = intFrame.getController().getBaricenter();
    	
    	double T1 = baricenter.getCoords().x;
    	double T2 = baricenter.getCoords().y;
    	double T3 = baricenter.getCoords().z;
    	
    	Translation translation1 = new Translation(-T1,-T2,-T3);
    	Translation	translation2 = new Translation(T1,T2,T3);
    	
    	((PrepViewState)intFrame.getView().getViewState()).getGeoTransformViewState().getGeoTransform().setTransformations(new ArrayList<GeoTransform>());
    	((PrepViewState)intFrame.getView().getViewState()).getGeoTransformViewState().getGeoTransform().addTransformation(new Axonometric(0,0));
    	intFrame.getView().getDrawingArea().setZoom(((PrepViewState)intFrame.getView().getViewState()).getLimits());
        
    	((PrepViewState)intFrame.getView().getViewState()).getGeoTransformViewState().getGeoTransform().addTransformation(translation1);
    	 ((PrepViewState)intFrame.getView().getViewState()).getGeoTransformViewState().getGeoTransform().addTransformation(new RotationInY(90));
    	((PrepViewState)intFrame.getView().getViewState()).getGeoTransformViewState().getGeoTransform().addTransformation(new OrtographicsXZ(Tx));
    	((PrepViewState)intFrame.getView().getViewState()).getGeoTransformViewState().getGeoTransform().addTransformation(translation2);
    	
    	intFrame.getView().getController().compose();
    	intFrame.getView().getDrawingArea().repaint();
     }
    
    
//  ****************************************************************************   
    
    /** It receives the distance of the projection plane at X  axis. */
	public void setTx(double tx) 
	{
		this.Tx = tx;
	}       
	
//  *****************************************************************************
	
    /**
     * Impossible to undo - Not implemented.
     */
    public void undo() {
    }
	
//  *****************************************************************************
	
    /**
     * Impossible to redo - Not implemented.
     */
    public void redo() {
    }
   
//  ****************************************************************************
}



