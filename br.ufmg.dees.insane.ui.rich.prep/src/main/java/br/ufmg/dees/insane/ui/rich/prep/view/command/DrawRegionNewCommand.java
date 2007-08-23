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
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.StatusBar;
import br.ufmg.dees.insane.model.geo.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.geo.eulerOperators.OpEulerMF;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgePrepModel;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.prep.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 11/04/2007
 * @version 14/05/2007
 */
@SuppressWarnings("unused")
public class DrawRegionNewCommand implements Command, Cloneable {
	
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private GeoPrepController controller;
    private ArrayList<Object> selected;
    private LinkedList<Vertex> vertexList;
    private ArrayList<Edge> edgeList;
    private LinkedList<HalfEdge> heList;
    private StatusBar DesktopTextArea;
    private DrawingArea da;
	private HalfEdgePrepModel modelHE;
	private Boolean edgesConected;
	private Boolean closedPolygon;
	private Face face;
	private ResourceBundle bundle;
    
//  ****************************************************************************
	
    /** The defalut Constructor */
    public DrawRegionNewCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;   
    } 
    
//  ****************************************************************************
	
    /** The execute method. */
    public void execute()
    {
    	
    	bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.frame = (InsaneInterface)intFrame.getOwner();
        this.controller = (GeoPrepController)this.intFrame.getView().getController();
        this.selected = new ArrayList<Object>();
        this.selected = controller.getSelection();
        
        this.da = this.intFrame.getView().getDrawingArea();
        this.modelHE = (this.intFrame.getModel()).getDataStructure();
        
        this.vertexList = new LinkedList<Vertex>();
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
			obj = selected.get(i);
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
			
			if (opMF.isNewFace())
			{
				this.printFaceHalfEdge(heList);
				updateModel();
				controller.unSelectAll();
				selected.clear();
				frame.addToUndo((Command)this.clone());
				
				CancelCommand cancel = new CancelCommand(intFrame);
				cancel.execute();
			}
			else
			{
            	String msg = bundle.getString("dlgExistFace");
				this.printMessage(msg);
				controller.unSelectAll();
				da.repaint();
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
	private LinkedList<Vertex> getVertexList(ArrayList<Edge> edgeList)
	{
        this.edgesConected = true;
		Vertex vFirst = null;
		Vertex vLast = null;
		Vertex vi, vf;
		LinkedList<Vertex> vertexList = new LinkedList<Vertex>();
		
		vFirst = edgeList.get(0).getVStart();
		vLast  = edgeList.get(0).getVEnd();
		
		vertexList.add(vFirst);

		for (int i=1; i<edgeList.size(); i++)
		{
			vi = edgeList.get(i).getVStart();
			vf = edgeList.get(i).getVEnd();
			
			if (vi.equals(vLast))
			{
				if(!vertexList.contains(vLast)) { vertexList.add(vLast); }
				vertexList.add(vf);
				vFirst = vi;
				vLast = vf;
			}
			else if (vf.equals(vLast))
			{
				if(!vertexList.contains(vLast)) { vertexList.add(vLast); }
				vertexList.add(vi);
				vFirst = vf;
				vLast = vi;
			}
			else if (vi.equals(vFirst))
			{
				if(!vertexList.contains(vFirst)) { vertexList.add(vFirst); }
				vertexList.add(vf);
				vFirst = vi;
				vLast = vf;
			}
			else if (vf.equals(vFirst))
			{
				if(!vertexList.contains(vFirst)) { vertexList.add(vFirst); }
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
		
        //for (int i=0; i<vertexList.size(); i++) 
		//{ System.out.println("Vertex sequence: " + vertexList.get(i).getId()); }

		return vertexList;
	}
		
//  ****************************************************************************
	
	/** Gets the half-edges that form the face's loop. */
	private LinkedList<HalfEdge> getHalfEdgeList()
	{
		HalfEdge heL, heR;
		LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
		Vertex vI, vF;
		Edge edge;
		Vertex v1, v2, v3;
		double deter;
		
		v1 = vertexList.get(0);
		v2 = vertexList.get(1);
		v3 = vertexList.get(2);
		
		deter = ComputationalGeometry.crossProduct(v1,v2,v3);
		
		for (int i=0; i<edgeList.size(); i++)
		{
			edge = edgeList.get(i);
			heL = edge.getLeftHalfEdge();
			heR = edge.getRightHalfEdge();
			
			vI = vertexList.get(i);
			if (i == edgeList.size()-1) { vF = vertexList.get(0); }
			else { vF = vertexList.get(i+1); }
				
			if (deter > 0)
			{
				//if ( edge.getVStart().equals(vI) && edge.getVEnd().equals(vF))
				//{ heList.add(heL); }

				if ( edge.getVStart().equals(vI) )
				{ heList.add(heR); }
				
				if ( edge.getVStart().equals(vF) )
				{ heList.add(heL); }
				
				if ( edge.getVEnd().equals(vI) )
				{ heList.add(heL); }
				
				if ( edge.getVEnd().equals(vF) )
				{ heList.add(heR); }
			}
			else
			{
				//if ( edge.getVStart().equals(vI) && edge.getVEnd().equals(vF))
				//{ heList.add(heR); }

				if ( edge.getVStart().equals(vI) )
				{ heList.add(heL); }
				
				if ( edge.getVStart().equals(vF) )
				{ heList.add(heR); }
				
				if ( edge.getVEnd().equals(vI) )
				{ heList.add(heR); }
				
				if ( edge.getVEnd().equals(vF) )
				{ heList.add(heR); }
			}

		}
		
		System.out.println("----------");
		System.out.print("HE sequence: " + heList.get(0).getId());
        for (int i=0; i<edgeList.size(); i++) 
		{ System.out.print("   | " + heList.get(i).getId()); }
			
		//++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
			
			
//		for (int i=0; i<vertexList.size()-1; i++)
//		{
//			vI 	 = vertexList.get(i);
//			vF   = vertexList.get(i+1);
//			for (int j=0; j<edgeList.size(); j++)
//			{
//				edge = edgeList.get(j);
//				heL = edge.getLeftHalfEdge();
//				heR = edge.getRightHalfEdge();
//				if ( edge.getVStart().equals(vI) && edge.getVEnd().equals(vF) || edge.getVStart().equals(vF) && edge.getVEnd().equals(vI) )
//				{
//					if (deter > 0)
//					{
//						if (heL.getVertex().equals(vI))
//						{ heList.add(heL); }
//						else
//						{ heList.add(heR); }
//					}
//					else
//					{
//						if (heL.getVertex().equals(vI))
//							{ heList.add(heR); }
//						else
//							{ heList.add(heL); }	
//					}
//				}				
//			}
//		}
	
		return heList;
	}	
	
//  ****************************************************************************
	
	/** Prints in the desktop text area the half-edges of a face. */
	private void printFaceHalfEdge(LinkedList<HalfEdge> heList)
	{
		HalfEdge he;
    	String msg = "Face " + face.getId() + "  [  ";
    	
    	for (int j=0; j<heList.size(); j++)
    	{
    		he = heList.get(j);
    		msg += "e" + he.getEdge().getId() + "  ";
    	}
    	msg += " |  ";
    	for (int j=0; j<heList.size(); j++)
    	{
    		he = heList.get(j);
    		msg += "v" + he.getVertex().getId() + "  ";
    	}
    	msg += "]";
    	((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(msg);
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
    	((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(msg);
    	JOptionPane.showMessageDialog(null, msg,
    			bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
    }
    
//  ****************************************************************************
	
    /** Removes the last face. */
    public void undo()
    {
        controller.remove(face);
        this.updateModel();
    }
	
//  ****************************************************************************
	
    /** The [redo] command - Not implemented yet. */
    public void redo()
    {
    	OpEulerMF opMF = new OpEulerMF(modelHE);
    	PlanarSubdivision plnSub = modelHE.getPlanarSubdivision();
    	if (!plnSub.getFaceList().contains(face)) { opMF.addFace(face); }
    	this.updateModel();
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
	@Override
	public Object clone() {
        try {
        	DrawRegionNewCommand cmd = (DrawRegionNewCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
    
//	****************************************************************************  
}
