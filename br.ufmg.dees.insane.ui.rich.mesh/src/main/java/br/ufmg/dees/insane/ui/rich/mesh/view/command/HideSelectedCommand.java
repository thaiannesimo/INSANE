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
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.element.MeshElement;
import br.ufmg.dees.insane.model.prep.mesh.node.MeshNode;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/** This command turns to true the state of visibility of the selected elements.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 16/03/2007
 * @version 11/10/2007
 */
public class HideSelectedCommand implements Command {
	
    private InternalInterfaceMesh intFrame;
    private InsaneInterface frame;
    private MeshPrepController controller;
    private HalfEdgeDataStructure HalfEdgeDataStructure;
    private ArrayList<Object> selected;
    private ArrayList<Edge> edgeList;
    private ArrayList<MeshElement> elementList;
    private ArrayList<Face> faceList;
   
// *****************************************************************************

    /** This constructor receives an internal frame. */
    public HideSelectedCommand(InternalInterfaceMesh parent)
    {
    	this.intFrame = parent;
    }
    
//*****************************************************************************
	
	/** The execute method. */
    public void execute()
    {
        selected = new ArrayList<Object>();
        edgeList = new ArrayList<Edge>();
        faceList = new ArrayList<Face>();
        elementList = new ArrayList<MeshElement>();
    	
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.controller = (MeshPrepController)this.intFrame.getView().getController();
    	this.HalfEdgeDataStructure = (this.intFrame.getController().getMeshModel()).getDataStructure();
        this.selected = controller.getSelection();
        
        if (!selected.isEmpty())
        {
        	for (int i=0; i<selected.size(); i++)
        	{
        		Object obj = selected.get(i);
        		
        		if (obj instanceof Face)
        		{
        			Face face = (Face)obj;
        			((PrepViewState)this.intFrame.getView().getViewState()).getFaceVisualizable().getInvisibleList().add(face);
        			
        		}
        		
        		if (obj instanceof Edge)
        		{
        			Edge edge = (Edge)obj;
        			((PrepViewState)this.intFrame.getView().getViewState()).getEdgeVisualizable().getInvisibleList().add(edge);
        			this.facesToHidden(edge);
        		}
        		
        		if (obj instanceof MeshElement)
        		{
        			MeshElement elem = (MeshElement)obj;
        			((PrepViewState)this.intFrame.getView().getViewState()).getEdgeVisualizable().getInvisibleList().add(elem);
        		}
        		
        		if (obj instanceof Vertex)
        		{
        			Vertex v = (Vertex)obj;
        			((PrepViewState)this.intFrame.getView().getViewState()).getVertexVisualizable().getInvisibleList().add(v);
        			this.edgesToHidden(v);
        		}
        		
        		if (obj instanceof MeshNode)
        		{
        			MeshNode no = (MeshNode)obj;
        			((PrepViewState)this.intFrame.getView().getViewState()).getVertexVisualizable().getInvisibleList().add(no);
        			this.elementsToHidden(no);
        		}
        	}// end for i
        	
        	
        	//------------------------------------------------------------------
        	//Hide the faces the contains the hidden edges.
        	for (int k=0; k<faceList.size(); k++)
        	{
        		Face face = faceList.get(k);
        		((PrepViewState)this.intFrame.getView().getViewState()).getFaceVisualizable().getInvisibleList().add(face);
        	}
        	
        	
        	//------------------------------------------------------------------
        	// Hide the edges the contains the hidden vertex.
        	for (int l=0; l<edgeList.size(); l++)
        	{
        		Edge edge = edgeList.get(l);
        		((PrepViewState)this.intFrame.getView().getViewState()).getEdgeVisualizable().getInvisibleList().add(edge);
        	}
        	
        	
        	//------------------------------------------------------------------
        	// Hide the edges the contains the hidden vertex.
        	for (int m=0; m<elementList.size(); m++)
        	{
        		MeshElement elem = elementList.get(m);
        		((PrepViewState)this.intFrame.getView().getViewState()).getEdgeVisualizable().getInvisibleList().add(elem);
        	}
        	
        	//------------------------------------------------------------------
    		controller.unSelectAll();
    		controller.getMeshModel().update();
    		selected.clear();
    		frame.getStatusBar().addText("\nSome elements are invisible.");
     	}
        else
        	frame.getStatusBar().addText("\nSelect some elements.");
	}
    
   
//  *****************************************************************************		
		
    /** Stores the faces that must be hidden. */
    private void facesToHidden(Edge edge)
    {
		HalfEdge heL = edge.getLeftHalfEdge();
		HalfEdge heR = edge.getRightHalfEdge();
		Face face;
		
		List<Face> listFace = HalfEdgeDataStructure.getPlanarSubdivision().getFaceList();
		for (int i=0; i<listFace.size(); i++)
		{
			face = listFace.get(i);
			LinkedList<HalfEdge> halfEdgesFace = new LinkedList<HalfEdge>(HalfEdgeDataStructure.getHalfEdgesFace(face));
	        if ( (halfEdgesFace.contains(heL)) || (halfEdgesFace.contains(heR)) )
	        {
	        	faceList.add(face);
	        }
		}
    }
    
//  *****************************************************************************		
	
    /** Stores the edges that must be hidden. */
    private void edgesToHidden(Vertex v)
    {
		Edge edge;
		ListIterator<Edge> itr = HalfEdgeDataStructure.getPlanarSubdivision().getEdgeList().listIterator();
		while (itr.hasNext())
		{
			edge = itr.next();
			if ((edge.getVStart().equals(v)) || (edge.getVEnd().equals(v)))
			{
				edgeList.add(edge);
			}
		}
    }   
    
//  *****************************************************************************		
	
    /** Stores the elements that must be hidden. */
    private void elementsToHidden(MeshNode no)
    {
    	MeshPrepModel meshModel = this.intFrame.getController().getMeshModel();

		ListIterator<MeshElement> itr = meshModel.getElementsList().listIterator();
		while (itr.hasNext())
		{
			MeshElement elem = itr.next();
			if(elem.getNode(no.getLabel()) != null) { elementList.add(elem); }
		}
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
