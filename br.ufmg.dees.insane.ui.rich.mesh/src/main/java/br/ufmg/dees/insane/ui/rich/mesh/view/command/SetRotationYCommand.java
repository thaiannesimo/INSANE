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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.RotationInY;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.Transformation;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.Translation;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/** 
 * This class is used to aplly a rotation over the view elements.
 * @author Ferreira, Reginaldo & Pitangueira, Roque.
 * @since 04/08/2007
 * @version 04/08/2007
 */
public class SetRotationYCommand implements Command {
    
    private final InternalInterfaceMesh intFrame;
    private InsaneInterface frame;
    
//  ****************************************************************************
	
    /**
     * Sets Rotation in Y with 5 units of increment.
     */
    public SetRotationYCommand(InternalInterfaceMesh parent)
    {
    	this.intFrame = parent;        
    }

	
//  ****************************************************************************
	
    /** The Execute method.*/
    public void execute() 
    {
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	   
    	Vertex baricenter = intFrame.getController().computeBarycenter();
 	   
    	double T1 = baricenter.getCoords().getX();
    	double T2 = baricenter.getCoords().getY();
    	double T3 = baricenter.getCoords().getZ();
    	
    	Translation translation1 = new Translation(-T1,-T2,-T3);
    	Transformation	rotation = new RotationInY(intFrame.getAngIncr());
    	Translation	translation2 = new Translation(T1,T2,T3);
        
    	((PrepViewState)intFrame.getView().getViewState()).getGeoTransform().addTransformation(translation1);
    	((PrepViewState)intFrame.getView().getViewState()).getGeoTransform().addTransformation(rotation);
    	((PrepViewState)intFrame.getView().getViewState()).getGeoTransform().addTransformation(translation2);
    	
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

