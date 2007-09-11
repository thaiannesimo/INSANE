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
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMEV;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMF;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMVFS;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.prep.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/** This command removes an element from the model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since October 2006
 * @version 11/09/2007
 */
public class DeleteCommand implements Command, Cloneable {
    
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private GeoPrepController controller;
    private ArrayList<ArrayList<Object>> objectsRemoved;
    private HalfEdgeDataStructure dataStructure;
    
//  ****************************************************************************
	
    /** Creates new DeleteCommand */
    public DeleteCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;
    	
    }
    
    public DeleteCommand() {}
    
//  ****************************************************************************
	
	/** Execute method. */
	@SuppressWarnings("unchecked")
	public void execute()
    {
    	frame = (InsaneInterface)intFrame.getOwner();
        controller = this.intFrame.getController();
        this.dataStructure = (this.intFrame.getModel()).getDataStructure();
        objectsRemoved = new ArrayList<ArrayList<Object>>();
        
        if (controller.isSelected()) 
        {
            objectsRemoved = (ArrayList<ArrayList<Object>>)controller.removeSelection();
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
    	ArrayList<Object> subListObj;
    	Object obj;
    	PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();
		OpEulerMVFS opMVFS = new OpEulerMVFS(dataStructure);
		OpEulerMEV opMEV = new OpEulerMEV(dataStructure);
		OpEulerMF opMF = new OpEulerMF(dataStructure);
    	
        ListIterator<ArrayList<Object>> itr1 = objectsRemoved.listIterator();
        while (itr1.hasNext())
        {
        	subListObj = new ArrayList<Object>();
        	subListObj = itr1.next();
        	
        	ListIterator<Object> itr2 = subListObj.listIterator();
            while (itr2.hasNext())
            {
            	obj = itr2.next();
            	
            	if (obj instanceof Vertex)
            	{
            		Vertex v = (Vertex)obj;
            		if (!plnSub.getVertexList().contains(v)) { opMVFS.addVertex(v); }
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
   
    @Override
	@SuppressWarnings("unchecked")
	public Object clone() {
        try {
            DeleteCommand cmd = (DeleteCommand)super.clone();
            cmd.objectsRemoved = (ArrayList<ArrayList<Object>>)objectsRemoved.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }
    
//  ****************************************************************************
}

