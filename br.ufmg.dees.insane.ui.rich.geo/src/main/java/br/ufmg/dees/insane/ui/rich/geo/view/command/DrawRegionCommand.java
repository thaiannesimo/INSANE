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

package br.ufmg.dees.insane.ui.rich.geo.view.command;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMF;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.util.IPoint3d;

/** This command makes a region (face) with the selected edges.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 11/04/2007
 * @version 11/09/2007
 */

public class DrawRegionCommand implements Command, Cloneable {
	
    private InternalInterfaceGeo intFrame;
    private InsaneInterface frame;
    private GeoPrepController controller;
    private ArrayList<Object> selected;
    private LinkedList<Vertex> vertexList;
    private ArrayList<Edge> edgeSortedList;
    private LinkedList<HalfEdge> heList;
    private DrawingArea da;
	private HalfEdgeDataStructure dataStructure;
	private Boolean closedPolygon;
	private Face face;
	private ResourceBundle bundle;
    
//  ****************************************************************************
	
    /** The defalut Constructor */
    public DrawRegionCommand(InternalInterfaceGeo parent)
    {
        this.intFrame = parent;   
    } 
    
//  ****************************************************************************
	
    /** The execute method. */
    public void execute()
    {
    	
    	bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.frame = (InsaneInterface) intFrame.getOwner();
        this.controller = (GeoPrepController) this.intFrame.getView().getController();
        this.selected = new ArrayList<Object>();
        this.selected = controller.getSelection(); 
        this.da = this.intFrame.getView().getDrawingArea();
        this.dataStructure = (this.intFrame.getModel()).getDataStructure();
        this.vertexList = new LinkedList<Vertex>();
        this.edgeSortedList = new ArrayList<Edge>();
        this.heList = new LinkedList<HalfEdge>();
        
    	if (!selected.isEmpty() && (selected.size() >= 3)) {	
    		this.putEdgesInOrder();

    		if ((edgeSortedList.size() >= 3) && (closedPolygon == true)) {
    			this.makeTheFace();
    		} else {
            	String msg = bundle.getString("cmdFace_msg3");
            	this.printMessage(msg);
                controller.unSelectAll();
                da.repaint();
    		}	
    	} else {
        	String msg = bundle.getString("cmdFace_msg5");
        	this.printMessage(msg);
        	controller.unSelectAll();
        	da.repaint();
    	}
    } 
    
//  ****************************************************************************
    
    /** It puts in order the selected edges (clockwise or counter-clockwise).*/
	private void putEdgesInOrder()
    {
		//----------------------------------------------------------------------
    	// Makes a list of edges.
    	ArrayList<Edge> edgeList  = new ArrayList<Edge>();
    	Object obj;
    	for (int i=0; i<selected.size(); i++)
		{
			obj = selected.get(i);
			if (obj instanceof Edge)
			{
				edgeList.add((Edge)obj);
			}
		}
				
		//----------------------------------------------------------------------
		// Puts in order the edgeList.

		Vertex vLast = edgeList.get(0).getVStart();
		vertexList.add(vLast);
		
		int cont = 0;
		int maxLoop = edgeList.size();

		for (int i=0; i<maxLoop; i++)
		{ 
			cont = i + 1;
			for (int j=0; j<edgeList.size(); j++) 
			{
				Edge ed = edgeList.get(j);

				if ((ed.getVStart().equals(vLast)) || (ed.getVEnd().equals(vLast)))
				{
					if (ed.getVStart().equals(vLast))
					{ vLast = ed.getVEnd(); }
					else  
					{ vLast = ed.getVStart(); }
					if (!edgeSortedList.contains(ed)) { edgeSortedList.add(ed); }
					if (!vertexList.contains(vLast)) { vertexList.add(vLast); }
				}
			}
			if (edgeSortedList.size() == edgeList.size()) { maxLoop = i+1; }
		}

		//----------------------------------------------------------------------
    	this.closedPolygon = false;
    	
    	if (edgeSortedList.size() >= 3)
    	{
    		// Verify if the edges forms a closed polygon.
    		Edge edFirst = edgeSortedList.get(0);
    		Edge edLast  = edgeSortedList.get(edgeSortedList.size()-1);
    		Edge edLast2 = edgeSortedList.get(edgeSortedList.size()-2);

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
    			{ closedPolygon = true; }
    			else
    			{ closedPolygon = false; }	
    		}
    		else
    		{ closedPolygon = false; }	
    		
    		
    		// make the list of vertex
    		if (vertexList.size() < edgeList.size()+1)
    		{ vertexList.add(vertexList.get(0)); }
    	}
    	
		String msg = "";
		System.out.println("--------------------------------------------------");
		System.out.println("Number of searches = " + cont);
		for (int i=0; i<edgeList.size(); i++) 
		{
			msg += "ed[" + i + "]= " + edgeList.get(i).getId() + "   ";
		}
		System.out.println(msg);
    }

//  ****************************************************************************
	
	/** Makes the face. */
	private void makeTheFace() {
		this.heList = this.getHalfEdgeList();
		OpEulerMF opMF = new OpEulerMF(dataStructure);
		face = opMF.makeFace(heList);
		Vertex vC = ComputationalGeometry.barycentre(dataStructure.getVerticesFace(face));
		face.setValue("CENTER", vC.getCoords());

		if (opMF.isNewFace()) {
			this.printFaceHalfEdge(heList);
			updateModel();
			controller.unSelectAll();
			da.repaint();
			selected.clear();
			frame.getStatusBar().addText(bundle.getString("cmdFace_msg6"));
			frame.addToUndo((Command) this.clone());
		} else {
			String msg = bundle.getString("dlgExistFace");
			this.printMessage(msg);
			controller.unSelectAll();
			da.repaint();
		}	
	}    
    
//  ****************************************************************************
	
	/** Gets the half-edges that form the face's loop. */
	private LinkedList<HalfEdge> getHalfEdgeList()
	{
		HalfEdge heL, heR;
		LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
		LinkedList<HalfEdge> heListTemp = new LinkedList<HalfEdge>();
		Vertex vI, vF;
		Edge edge;
		Vertex v1, v2, v3;
		double deter;
		
		v1 = vertexList.get(0);
		v2 = vertexList.get(1);
		v3 = vertexList.get(2);
		
		deter = ComputationalGeometry.crossProductAtVectorPlane(v1,v2,v3);
		
		
		for (int i=0; i<vertexList.size()-1; i++)
		{	
			vI 	 = vertexList.get(i);
			vF   = vertexList.get(i+1);
			
			// Pesquisa qual aresta possui os v�rtices vI e VF
			for (int j=0; j<edgeSortedList.size(); j++)
			{
				edge = edgeSortedList.get(j);
				heL = edge.getLeftHalfEdge();
				heR = edge.getRightHalfEdge();
				if ( edge.getVStart().equals(vI) && edge.getVEnd().equals(vF) || 
					 edge.getVStart().equals(vF) && edge.getVEnd().equals(vI) )
				{
					if (deter >= 0)
					{
						if (heL.getVertex().equals(vI))
						{ heListTemp.add(heL); }
						else
						{ heListTemp.add(heR); }
					}
					else
					{
						if (heL.getVertex().equals(vI))
							{ heListTemp.add(heR); }
						else
							{ heListTemp.add(heL); }	
					}
				}				
			}
		}
		
		if (deter >= 0)
		{
			System.out.print("Deter >= 0  (" + deter + ")");
			heList = heListTemp;
		}
		else
		{
			System.out.print("Deter < 0  (" + deter + ")");
			Iterator<HalfEdge> itr = heListTemp.descendingIterator();
			while(itr.hasNext())
			{
				heList.add(itr.next());
			}
		}
		
		System.out.println();
		System.out.print("half-Edge list: ");
		for (int i=0; i<heList.size(); i++)
		{
			System.out.print(" | " + heList.get(i).getId() + "(" + heList.get(i).getVertex().getId() + ")" );
		}
		System.out.println();
		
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
    	OpEulerMF opMF = new OpEulerMF(dataStructure);
    	PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();
    	if (!plnSub.getFaceList().contains(face)) { opMF.addFace(face); }
    	this.updateModel();
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
	@Override
	public Object clone() {
        try {
        	DrawRegionCommand cmd = (DrawRegionCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
    
//	****************************************************************************  
}
