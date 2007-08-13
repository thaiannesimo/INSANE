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
import java.util.LinkedList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/** This command turns to true the state of visibility of the selected elements.
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 16/03/2007
 * @version 15/05/2007
 */
public class ShowOnlyCommand implements Command {
	
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private DrawingArea da;
    private PrepGeoController controller;
    private HalfEdgePrepModel modelHE;
    private ArrayList<Object> selected;
    private ArrayList<Vertex> vertexList;
    private ArrayList<Edge> edgeList;
    private LinkedList<HalfEdge> halfEdgesList;
   
// *****************************************************************************
    
    /** This constructor receives an internal frame. */
    public ShowOnlyCommand(InternalInterfacePrep parent)
    {
    	this.intFrame = parent;
    }
    
//*****************************************************************************
	
	/** The execute method. */
    public void execute()
    {
    	Object obj;
    	Face face;
    	Edge edge;
    	Vertex v;
        selected = new ArrayList<Object>();
        vertexList = new ArrayList<Vertex>();
        edgeList = new ArrayList<Edge>();
        halfEdgesList = new LinkedList<HalfEdge>();
    	
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.controller = (PrepGeoController)this.intFrame.getView().getController();
    	this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
        this.da = this.intFrame.getView().getDrawingArea();
        this.selected = (ArrayList<Object>)controller.getSelection();
        
        if (!selected.isEmpty())
        {
        	this.turnAllInvisible();
        	
        	for (int i=0; i<selected.size(); i++)
        	{
        		obj = (Object)selected.get(i);
        		
        		if (obj instanceof Face)
        		{
        			face = (Face)obj;
        			((PrepViewState)this.intFrame.getView().getViewState()).getFaceViewState().getInvisibleList().remove(face);
        			LinkedList<HalfEdge> halfEdgesFace = new LinkedList<HalfEdge>(modelHE.getFaceHalfEdges(face));
        			for (int j=0; j<halfEdgesFace.size(); j++)
        			{
        				halfEdgesList.add(halfEdgesFace.get(j));
        			}
        		}
        		
        		if (obj instanceof Edge)
        		{
        			edge = (Edge)obj;
        			((PrepViewState)this.intFrame.getView().getViewState()).getEdgeViewState().getInvisibleList().remove(edge);
        			this.vertexFilter(edge);
        		}
        		
        		if (obj instanceof Vertex)
        		{
        			v = (Vertex)obj;
        			((PrepViewState)this.intFrame.getView().getViewState()).getVertexViewState().getInvisibleList().remove(v);
        		}
        	}// end for i
        	
        	
        	//------------------------------------------------------------------
        	// Show the edges of all faces selected.
        	this.edgeFilter();
        	
        	for (int k=0; k<edgeList.size(); k++)
        	{
        		edge = edgeList.get(k);
        		((PrepViewState)this.intFrame.getView().getViewState()).getEdgeViewState().getInvisibleList().remove(edge);
        	}
        	
        	
        	//------------------------------------------------------------------
        	// Show the vertex of all edges selected.
        	for (int l=0; l<vertexList.size(); l++)
        	{
        		v = vertexList.get(l);
        		((PrepViewState)this.intFrame.getView().getViewState()).getVertexViewState().getInvisibleList().remove(v);
        	}
        	
        	//------------------------------------------------------------------
    		controller.unSelectAll();
    		controller.getModel().update();
    		da.repaint();
    		selected.clear();
    		frame.getStatusBar().addText("\nSome elements are invisible.");
     	}
        else
        	frame.getStatusBar().addText("\nSelect some elements.");
	}
    
//  ****************************************************************************    
    
    /** Stores the vertex of the selected edge in a list. */
    private void vertexFilter(Edge edge)
    {
    	Vertex v1, v2;
    	
		v1 = edge.getVStart();
		if (!vertexList.contains(v1))
			vertexList.add(v1);
	
		v2 = edge.getVEnd();
		if (!vertexList.contains(v2))
			vertexList.add(v2);	
    }
    
//  ****************************************************************************    
    
    /** Stores the edges of the selected face in a list. */
    private void edgeFilter()
    {
		Edge edge;
		
    	for (int i=0; i<halfEdgesList.size(); i++)
    	{
    		edge = halfEdgesList.get(i).getEdge();
    		if (!edgeList.contains(edge))
    		{
    			edgeList.add(edge);
    			this.vertexFilter(edge);
    		}
    	}
    }    
    
//  *****************************************************************************		
		
    private void turnAllInvisible()
    {
    	Face face;
		ListIterator<Face> itrf = modelHE.getPlanarSubdivision().getFaceList().listIterator();
		while (itrf.hasNext())
		{
			face = (Face)itrf.next();
			((PrepViewState)this.intFrame.getView().getViewState()).getFaceViewState().getInvisibleList().add(face);
		}
    	
    	
    	Edge edge;
		ListIterator<Edge> itre = modelHE.getPlanarSubdivision().getEdgeList().listIterator();
		while (itre.hasNext())
		{
			edge = (Edge)itre.next();
			((PrepViewState)this.intFrame.getView().getViewState()).getEdgeViewState().getInvisibleList().add(edge);
		}
    	
		
		Vertex v;
		ListIterator<Vertex> itrv = modelHE.getPlanarSubdivision().getVertexList().listIterator();
		while (itrv.hasNext())
		{
			v = (Vertex)itrv.next();
			((PrepViewState)this.intFrame.getView().getViewState()).getVertexViewState().getInvisibleList().add(v);
		}
		da.repaint();
    }
	
// *****************************************************************************
	
	/** Impossible to redo - Not implemented */
    public void redo() {
    }
    
//*****************************************************************************
	
	/** Impossible to undo - Not implemented */
    public void undo() {
    }
      
//  **************************************************************************** 	
}
