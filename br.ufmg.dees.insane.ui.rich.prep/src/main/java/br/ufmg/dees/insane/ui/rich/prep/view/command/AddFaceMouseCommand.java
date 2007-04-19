/*
 * > /*
>  * INSANE - Interactive Structural Analysis Environment
>  *
>  * Copyright (C) 2003-2004
>  * Universidade Federal de Minas Gerais
>  * Escola de Engenharia
>  * Departamento de Engenharia de Estruturas
>  *
>  * Author's email :     insane@dees.ufmg.br
>  * Author's Website :   http://www.dees.ufmg.br/insane
>  *
>  * This program is free software; you can redistribute it and/or
>  * modify it under the terms of the GNU General Public License
>  * as published by the Free Software Foundation; either version 2
>  * of the License, or any later version.
>  *
>  * This program is distributed in the hope that it will be useful,
>  * but WITHOUT ANY WARRANTY; without even the implied warranty of
>  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
>  * GNU General Public License for more details.
>  *
>  * You should have received a copy of the GNU General Public License
>  * along with this program; if not, write to the Free Software
>  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
> 1307, USA.
 *
 */

package br.ufmg.dees.insane.ui.rich.prep.view.command;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepControllerHE;
import br.ufmg.dees.insane.ui.rich.prep.view.DesktopPrep;
import br.ufmg.dees.insane.ui.rich.prep.view.InterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.TextAreaPanel;

/**
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 11/04/2007
 */
public class AddFaceMouseCommand implements Command, Cloneable {
	
    private InterfacePrep intFrame;
    private DesktopPrep desktop;
    private PrepControllerHE controller;
    private ArrayList selected;
    private ArrayList<Vertex> vertexList;
    private ArrayList<Edge> edgeList;
    private LinkedList<HalfEdge> heList;
    private TextAreaPanel DesktopTextArea;
    private DrawingArea da;
	private HalfEdgePrepModel modelHE;
	private Boolean edgesConected;
	@SuppressWarnings("unused")
	private Boolean closedPolygon;
	private Face face;
    
//  ****************************************************************************
	
    /** The defalut Constructor */
    public AddFaceMouseCommand() {}  
    
//  ****************************************************************************
	
    /** The execute method. */
    public void execute()
    {
        this.controller = (PrepControllerHE)this.intFrame.getView().getController();
        this.selected = new ArrayList();
        this.selected = controller.getSelection();
        
        this.da = this.intFrame.getView().getDrawingArea();
        this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
        this.DesktopTextArea = this.desktop.getDesktopTextArea();
        
        this.vertexList = new ArrayList<Vertex>();
        this.edgeList = new ArrayList<Edge>();
        this.heList = new LinkedList<HalfEdge>();
        
    	if (!selected.isEmpty() && (selected.size()>=3))
    	{	
    		edgeList = this.makeListOfEdges();

    		if ( (edgeList.size() >= 3) && (closedPolygon == true))
    		{
    			this.makeTheFace();
    		}
    		else
    		{
            	String msg = "The selection don't define a closed polygon. You must" +
            	           "\nselect the edges in sequence (Clockwise or Counterclockwise).";
            	this.printMessage(msg);
                controller.unSelectAll();
                da.repaint();
    		}	
    	}
    	else
    	{
        	String msg = "You must select at least 3 edges.";
        	this.printMessage(msg);
        	controller.unSelectAll();
        	da.repaint();
    	}
    }  
    
//  ****************************************************************************
    
    /** Makes a list with the selected edges. */
    private ArrayList<Edge> makeListOfEdges()
    {
        this.closedPolygon = false;
    	Object obj;
    	ArrayList<Edge> edgeList  = new ArrayList<Edge>();
    	
		for (int i=0; i<selected.size(); i++)
		{
			obj = (Object)selected.get(i);
			if (obj instanceof Edge)
			{
				edgeList.add((Edge)obj);
			}
		}
		
		// Verify if the forms a closed polygon.
		Edge edFirst = edgeList.get(0);
		Edge edLast  = edgeList.get(edgeList.size()-1);
		Edge edLast2 = edgeList.get(edgeList.size()-2);
		
		Vertex edFirstVi = edFirst.getVStart();
		Vertex edFirstVf = edFirst.getVEnd();
		Vertex edLastVi = edLast.getVStart();
		Vertex edLastVf = edLast.getVEnd();
		Vertex edLast2Vi = edLast2.getVStart();
		Vertex edLast2Vf = edLast2.getVEnd();
		
		if ( (edLastVi.equals(edFirstVi)) || (edLastVf.equals(edFirstVi)) ||
			 (edLastVi.equals(edFirstVf)) || (edLastVf.equals(edFirstVf)))
		{
			if ((edLastVi.equals(edLast2Vi)) || (edLastVf.equals(edLast2Vi)) ||
				(edLastVi.equals(edLast2Vf)) || (edLastVf.equals(edLast2Vf)))
			{
				closedPolygon = true;
			}
			else
			{
				closedPolygon = false;
			}	
		}
		else
		{
			closedPolygon = false;
		}
		
		return edgeList;
    }
    
//  ****************************************************************************
	
	/** Makes the face. */
	private void makeTheFace()
	{
		this.vertexList = this.getVertexList(edgeList);
		
		if (edgesConected == true)
		{
			this.heList = this.getHalfEdgeList();
			
			OpEulerMF opMF = new OpEulerMF(modelHE);
			face = opMF.makeFace(heList);
			if (!controller.contains(face))
			{
				controller.add(face);
				this.printFaceHalfEdge(heList);
				updateModel();
				controller.unSelectAll();
				selected.clear();
				desktop.addToUndo((Command)this.clone());
			}
			else
			{
				String msg = "Aleady exist a face in this place.";
				this.printMessage(msg);
			}	
		}
		else
		{
        	String msg = "The selection don't define a closed polygon. You must" +
	           "\nselect the edges in sequence (Clockwise or Counterclockwise).";
        	this.printMessage(msg);
        	controller.unSelectAll();
        	da.repaint();
		}
	}    
    
//  ****************************************************************************
	
    /** Return the face's vertex by the selection sequence. */
	private ArrayList<Vertex> getVertexList(ArrayList<Edge> edgeList)
	{
        this.edgesConected = true;
		Vertex vFirst = null;
		Vertex vLast = null;
		Vertex vi, vf;
		ArrayList<Vertex> vertexList = new ArrayList<Vertex>();
		
		vFirst = edgeList.get(0).getVStart();
		vLast  = edgeList.get(0).getVEnd();
		
		vertexList.add(vFirst);

		for (int i=1; i<edgeList.size(); i++)
		{
			vi = edgeList.get(i).getVStart();
			vf = edgeList.get(i).getVEnd();
			
			if (vi.equals(vLast))
			{
				if(!vertexList.contains(vLast))
				{
					vertexList.add(vLast);
				}
				vertexList.add(vf);
				vFirst = vi;
				vLast = vf;
			}
			else if (vf.equals(vLast))
			{
				if(!vertexList.contains(vLast))
				{					
					vertexList.add(vLast);
				}
				vertexList.add(vi);
				vFirst = vf;
				vLast = vi;
			}
			else if (vi.equals(vFirst))
			{
				if(!vertexList.contains(vFirst))
				{					
					vertexList.add(vFirst);
				}
				vertexList.add(vf);
				vFirst = vi;
				vLast = vf;
			}
			else if (vf.equals(vFirst))
			{
				if(!vertexList.contains(vFirst))
				{					
					vertexList.add(vFirst);	
				}
				vertexList.add(vi);
				vFirst = vf;
				vLast = vi;
			}
			else
			{
				edgesConected = false;
			}
		}// for
		
		if (vertexList.size() < edgeList.size()+1)
		{
			vertexList.add(vertexList.get(0));
		}

		return vertexList;
	}
		
//  ****************************************************************************
	
	/** Gets the half-edges that form the face's loop. */
	private LinkedList<HalfEdge> getHalfEdgeList()
	{
		HalfEdge heL, heR;
		HalfEdge heToBeUsed = null;
		LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
		Vertex vStart, vEnd;
		String msg = "\nMaking Face >> sequence of vertex:\n";

		for (int i=0; i<edgeList.size(); i++)
		{
			msg += "Edge: " + edgeList.get(i).getId() + "  (v" + vertexList.get(i).getId() + ")  |  ";
			vStart = edgeList.get(i).getVStart();
			vEnd   = edgeList.get(i).getVEnd();
			heL = edgeList.get(i).getLeftHalfEdge();
			heR = edgeList.get(i).getRightHalfEdge();
			
			Boolean isInAnotherFace = checkHalfEdgesInFaces(heL);
			if (isInAnotherFace == true)
			{
				heToBeUsed = heR;
			}
			else
			{
				if (vertexList.get(i).equals(vStart))
				{
					if( vertexList.get(i).equals(heL.getVertex()) ) 
					{ 
						heToBeUsed = heL;
						//if (i == 0) { heToBeUsed = heR; }
					}
					if( vertexList.get(i).equals(heR.getVertex()) )  { heToBeUsed = heR; }
				}
				if (vertexList.get(i).equals(vEnd))
				{
					if( vertexList.get(i).equals(heL.getVertex()) )  { heToBeUsed = heR; }
					if( vertexList.get(i).equals(heR.getVertex()) )  { heToBeUsed = heL; }
				}
			}
			heList.add(heToBeUsed);
		}
		DesktopTextArea.addText(msg);
		
		return heList;
	}	
	
//  ****************************************************************************
	
	/** Verify if the half-edges are in any face. */
	private Boolean checkHalfEdgesInFaces(HalfEdge he)
	{
		Face face;
		HalfEdge halfEdge;
		List<Face> listFace = modelHE.getPlanarSubdivision().getFaceList();
		
		for (int i=0; i<listFace.size(); i++)
		{
			face = listFace.get(i);
			LinkedList<HalfEdge> halfEdgesFace = new LinkedList<HalfEdge>();
			halfEdgesFace = modelHE.getFaceHalfEdges(face);
	        ListIterator itr = halfEdgesFace.listIterator();
	        while(itr.hasNext())
	        {
	        	halfEdge = (HalfEdge)itr.next();
	        	if (halfEdge.equals(he))
	        	{
	        		return true;
	        	}
	        }
		}
		return false;
	}
	
//  ****************************************************************************
	
	/** Prints in the desktop text area the half-edges of a face. */
	private void printFaceHalfEdge(LinkedList<HalfEdge> heList)
	{
		HalfEdge he;
    	String msg = "Face " + face.getId() + " >> loop [  ";
    	for (int i=0; i<heList.size(); i++)
    	{
    		he = heList.get(i);
    		msg += he.getId() + " (v" + he.getVertex().getId() + ")   ";
    	}
    	msg += "]";
    	DesktopTextArea.addText(msg);
	}	
	  
//  ****************************************************************************    
    
    /** Updates de model and drawing area. */
    private void updateModel()
    {    
		controller.renumElements();
		controller.compose();
		controller.getModel().update();
		da.repaint();
    }
    
//  ****************************************************************************  
    
    /** It prints a message in a desktop text area and in a message dialog. */
    private void printMessage(String msg)
    {
    	DesktopTextArea.addText(msg);
    	JOptionPane.showMessageDialog(null, msg,
				"Alert Message", JOptionPane.INFORMATION_MESSAGE);
    }
    
//  ****************************************************************************
	
    /** Removes the last face. */
    public void undo()
    {
        controller.remove(face);
    	String msg = "The last face was removed.";
    	DesktopTextArea.addText(msg);
    }
	
//  ****************************************************************************
	
    /** The [redo] command - Not implemented yet. */
    public void redo()
    {
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
	public Object clone() {
        try {
        	AddFaceMouseCommand cmd = (AddFaceMouseCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
    
//	****************************************************************************
	
    /** Sets the desktop and the current internalFrame */
	public void setParent(InterfacePrep currentIntFrame, DesktopPrep dsk)
	{
		this.intFrame = currentIntFrame;
		this.desktop = (DesktopPrep)dsk;
	}    
	
//	****************************************************************************  
}


//------------------------------------------------------------------------------
//
//      NÃO APAGAR, POR ENQUANTO. (FASE DE TESTES)
//
//------------------------------------------------------------------------------
////if (orientedArea > 0)
////{
//	if (vertexList.get(i).equals(edgeList.get(i).getVStart()) )
//		{ heList.add(heL); }
//	if (vertexList.get(i).equals(edgeList.get(i).getVEnd()))
//		{ heList.add(heR); }
////}
////else
////{
////	if (vertexList.get(i).equals(heL.getVertex()) )
////		{ heList.add(heL); }
////	if (vertexList.get(i).equals(heR.getVertex()) )
////		{ heList.add(heR); }
////}




//if (vertexList.get(i).equals(edgeList.get(i).getVStart()) )
//{
//	Boolean chk = checkHalfEdgesInFaces(heL);
//	if (chk == false)
//		heList.add(heL);
//	else
//		heList.add(heR);
//}
//if (vertexList.get(i).equals(edgeList.get(i).getVEnd()))
//{ 
//	Boolean chk = checkHalfEdgesInFaces(heR);
//	if (chk == false)
//		heList.add(heR);
//	else
//		heList.add(heL);
//}				
//}

//int cont = 0;
//for (int j=0; j<heList.size(); j++)
//{
//if(!heList.get(j).getVertex().equals(vertexList.get(j)))
//	cont ++; 
//}
//
//if (cont > 0)
//heList.clear();



//if( vertexList.get(i).equals(heR.getVertex()) )
//{
//	heToBeUsed = heL;
//}
//else
//{
//	if( vertexList.get(i).equals(heL.getVertex()) )
//	{
//		heToBeUsed = heL;
//	}
//	else
//	{
//		heToBeUsed = heL;
//	}
//}
//}
//heList.add(heToBeUsed);
//vLast = vertexList.get(i);