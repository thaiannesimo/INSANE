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
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.GeoControlPoint;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerMEV;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerMF;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerMVFS;

/**
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since October 2006
 * @version 26/06/2007
 */
public class DeleteCommand implements Command, Cloneable {
    
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private PrepGeoController controller;
    private ArrayList objectsRemoved;
    private HalfEdgePrepModel modelHE;
    
//  ****************************************************************************
	
    /** Creates new DeleteCommand */
    public DeleteCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;
    	
    }
    
    public DeleteCommand() {}
    
//  ****************************************************************************
	
	/** Execute method. */
    public void execute()
    {
    	frame = (InsaneInterface)intFrame.getOwner();
        controller = this.intFrame.getController();
        this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
        objectsRemoved = new ArrayList();
        
        if (controller.isSelected()) 
        {
            objectsRemoved = (ArrayList)controller.removeSelection();
            controller.renumElements();
            controller.getModel().update();
            frame.addToUndo((Command)this.clone());
            frame.getStatusBar().addText("\nObjects was deleted.");
        }
    }
    
//  ****************************************************************************
	
	/** Undo method. */
    public void undo()
    {
    	ArrayList subListObj;
    	Object obj;
    	GeoPrepModel mdl = controller.getModel();
    	PlanarSubdivision plnSub = modelHE.getPlanarSubdivision();
		OpEulerMVFS opMVFS = new OpEulerMVFS(modelHE);
		OpEulerMEV opMEV = new OpEulerMEV(modelHE);
		OpEulerMF opMF = new OpEulerMF(modelHE);
    	
        ListIterator itr1 = objectsRemoved.listIterator();
        while (itr1.hasNext())
        {
        	subListObj = new ArrayList();
        	subListObj = (ArrayList)itr1.next();
        	
        	ListIterator itr2 = subListObj.listIterator();
            while (itr2.hasNext())
            {
            	obj = itr2.next();
            	
            	if (obj instanceof Vertex)
            	{
            		Vertex v = (Vertex)obj;
            		if (!plnSub.getVertexList().contains(v)) { opMVFS.addVertex(v); }
            	}
            	if (obj instanceof GeoControlPoint)
            	{
            		GeoControlPoint gcp = (GeoControlPoint)obj;
            		if (!mdl.getCrtlPointsList().contains(gcp)) { mdl.getCrtlPointsList().add(gcp); }
            	}
            	
            	if (obj instanceof Edge)
            	{
            		Edge edge = (Edge)obj;
            		if (!plnSub.getEdgeList().contains(edge)) { opMEV.addEdge(edge); }
            	}
            	if (obj instanceof Face)
            	{
            		Face face = (Face)obj;
            		if (!plnSub.getFaceList().contains(face)) { opMF.addFace(face); }
            	}            	
            }// end While
        }
        intFrame.getView().getController().compose();
        controller.renumElements();
        controller.getModel().update();
    }
    
//  ****************************************************************************
	
    /**
     * Impossible to redo - Not implemented.
     */
    public void redo() {}
    
//  ****************************************************************************    
   
    public Object clone() {
        try {
            DeleteCommand cmd = (DeleteCommand)super.clone();
            cmd.objectsRemoved = (ArrayList)objectsRemoved.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }
    
//  ****************************************************************************
}

