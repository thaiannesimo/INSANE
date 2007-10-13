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
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/** This command turns to true the state of visibility of the selected elements.
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 16/03/2007
 * @version 10/10/2007
 */
public class ShowOnlyCommand implements Command {
	
    private InternalInterfaceMesh intFrame;
    private InsaneInterface frame;
    private DrawingArea da;
    private MeshPrepController controller;
    private HalfEdgeDataStructure dataStructure;
    private ArrayList<Object> selected;
    private LinkedList<HalfEdge> halfEdgesList;
    private ArrayList<Node> nodeList;
    private ArrayList<Vertex> vertexList;
    private ArrayList<Edge> edgeList;
    
// *****************************************************************************
    
    /** This constructor receives an internal frame. */
    public ShowOnlyCommand(InternalInterfaceMesh parent)
    {
    	this.intFrame = parent;
    }
    
//*****************************************************************************
	
	/** The execute method. */
    public void execute()
    {
        selected = new ArrayList<Object>();
        halfEdgesList = new LinkedList<HalfEdge>();
        vertexList = new ArrayList<Vertex>();
        nodeList = new ArrayList<Node>();
        edgeList = new ArrayList<Edge>();
    	
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.controller = (MeshPrepController)this.intFrame.getView().getController();
    	this.dataStructure = (this.intFrame.getController().getMeshModel()).getDataStructure();
        this.da = this.intFrame.getView().getDrawingArea();
        this.selected = controller.getSelection();
        
        if (!selected.isEmpty())
        {
        	this.turnAllInvisible();
        	
        	for (int i=0; i<selected.size(); i++)
        	{
        		Object obj = selected.get(i);
        		
        		if (obj instanceof Face)
        		{
        			Face face = (Face)obj;
        			((PrepViewState)this.intFrame.getView().getViewState()).getFaceVisualizable().getInvisibleList().remove(face);
        			LinkedList<HalfEdge> halfEdgesFace = new LinkedList<HalfEdge>(dataStructure.getHalfEdgesFace(face));
        			for (int j=0; j<halfEdgesFace.size(); j++)
        			{
        				halfEdgesList.add(halfEdgesFace.get(j));
        			}
        			this.edgeFilter();
        		}
        		
        		if (obj instanceof Edge)
        		{
        			((PrepViewState)this.intFrame.getView().getViewState()).getEdgeVisualizable().getInvisibleList().remove(obj);
        			this.vertexFilter((Edge)obj);
        		}
        		
        		if (obj instanceof Element)
        		{
        			((PrepViewState)this.intFrame.getView().getViewState()).getEdgeVisualizable().getInvisibleList().remove(obj);
        			this.nodeFilter((Element)obj);
        		}
        		
        		if ((obj instanceof Vertex) || (obj instanceof Node))
        		{
        			((PrepViewState)this.intFrame.getView().getViewState()).getVertexVisualizable().getInvisibleList().remove(obj);
        		}
      
        	}// end for i
        	
        	//------------------------------------------------------------------
        	for (int j=0; j<edgeList.size(); j++)
        	{
        		Edge edge = edgeList.get(j);
        		((PrepViewState)this.intFrame.getView().getViewState()).getEdgeVisualizable().getInvisibleList().remove(edge);
        	}
        	
        	for (int k=0; k<nodeList.size(); k++)
        	{
        		Node no = nodeList.get(k);
        	    ((PrepViewState)this.intFrame.getView().getViewState()).getVertexVisualizable().getInvisibleList().remove(no);
        	}
        	
        	for (int l=0; l<vertexList.size(); l++)
        	{
        		Vertex v = vertexList.get(l);
        	    ((PrepViewState)this.intFrame.getView().getViewState()).getVertexVisualizable().getInvisibleList().remove(v);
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
    
//  ****************************************************************************    
    
    /** Stores the vertex of the selected edge in a list. */
    private void vertexFilter(Edge edge)
    {
    	Vertex v1, v2;
    	
		v1 = edge.getVStart();
		if (!vertexList.contains(v1)) { vertexList.add(v1); }
	
		v2 = edge.getVEnd();
		if (!vertexList.contains(v2)) { vertexList.add(v2); }
    }
    
//  ****************************************************************************    
    
    /** Stores the node of the selected element in a list. */
    private void nodeFilter(Element elem)
    {
    	Node n0, n1;

		n0 = elem.getIncidence().get(0).getNode();
		if (!nodeList.contains(n0)) { nodeList.add(n0); }
	
		n1 = elem.getIncidence().get(1).getNode();
		if (!nodeList.contains(n1)) { nodeList.add(n1); }	
    }      
    
//  *****************************************************************************		
		
    private void turnAllInvisible()
    {
    	FemModel femModel = controller.getMeshModel().getFemModel();
    	
    	// Turn all faces invisible
		if (femModel == null)
		{ 
			ListIterator<Face> itrf = dataStructure.getPlanarSubdivision().getFaceList().listIterator(); 
			while (itrf.hasNext())
			{
				((PrepViewState)this.intFrame.getView().getViewState()).getFaceVisualizable().getInvisibleList().add(itrf.next());
			}
		}
		
		// Turn all edges or elements  invisible
		if (femModel == null)
		{ 
			ListIterator<Edge> itre = dataStructure.getPlanarSubdivision().getEdgeList().listIterator(); 
			while (itre.hasNext())
			{
				((PrepViewState)this.intFrame.getView().getViewState()).getEdgeVisualizable().getInvisibleList().add(itre.next());
			}
		}
		else
		{ 
			ListIterator<Element> itre = femModel.getElementsList().listIterator();
			while (itre.hasNext())
			{
				((PrepViewState)this.intFrame.getView().getViewState()).getEdgeVisualizable().getInvisibleList().add(itre.next());
			}
		}

    	
		// Turn all vertex or nodes invisible
		if (femModel == null)
		{ 
			ListIterator<Vertex> itrv = dataStructure.getPlanarSubdivision().getVertexList().listIterator(); 
			while (itrv.hasNext())
			{
				((PrepViewState)this.intFrame.getView().getViewState()).getVertexVisualizable().getInvisibleList().add(itrv.next());
			}
		}
		else
		{ 
			ListIterator<Node> itrn = femModel.getNodesList().listIterator();
			while (itrn.hasNext())
			{
				((PrepViewState)this.intFrame.getView().getViewState()).getVertexVisualizable().getInvisibleList().add(itrn.next());
			}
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
