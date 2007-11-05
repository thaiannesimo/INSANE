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

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMEV;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMF;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMVFS;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.geo.view.dialog.DivideFrameDialog;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/** This command is used to divide a edge.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 07/03/2007
 * @version 11/09/2007
 */
public class DivideEdgesCommand implements Command, Cloneable {
	
    private InternalInterfaceGeo intFrame;
    private InsaneInterface frame;
    private GeoPrepController controller;
    private ArrayList<Object> selected = new ArrayList<Object>();
    private ArrayList<Vertex> vertexAdded;
    private ArrayList<Edge> tempEdgesAdded;
    private ArrayList<Edge> edgesRemoved;
    private ArrayList<Face> originalFaces, facesToUpdate;
    private HalfEdgeDataStructure dataStructure;
    private Edge newEdge;
    private int nParts;
    private ResourceBundle bundle;
    
//  ****************************************************************************
	
    /** This command divide a frame at n parts. */
    public DivideEdgesCommand(InternalInterfaceGeo parent)
    {
        this.intFrame = parent;   
    }
    
//  ****************************************************************************
	
    /** The execute method. */
    public void execute()
    {
    	String msg = "";
    	Object obj;
    	this.frame = (InsaneInterface)intFrame.getOwner();
        this.controller = (GeoPrepController)this.intFrame.getView().getController();
        this.dataStructure = (this.intFrame.getModel()).getDataStructure();
        this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        this.selected = controller.getSelection();
        this.vertexAdded = new ArrayList<Vertex>();
        this.edgesRemoved = new ArrayList<Edge>();
        this.originalFaces = new ArrayList<Face>();
        this.facesToUpdate = new ArrayList<Face>();
     
		if (!selected.isEmpty())
		{    
			DivideFrameDialog dlg = new DivideFrameDialog(intFrame);
			if (dlg.getOptionButton() == 0 )
			{		
				this.nParts = dlg.getNumDivisions();
				
				ArrayList<Edge> edgesSelected = new ArrayList<Edge>();
				for (int i=0; i<selected.size(); i++)
				{
					obj = selected.get(i);
					if (obj instanceof Edge) 
					{
						Edge edge = (Edge)obj;
						edgesSelected.add(edge);
						this.storeFacesWithTheEdge(edge);
					}
				}
    		
				for (int i=0; i<edgesSelected.size(); i++)
				{
					Edge edge = edgesSelected.get(i);
					Curve curve = edge.getShapeCurve();
					if (curve == null)
					{
						if (dlg.getDivideType() == 1) { this.divideOnly(edge);}
						if (dlg.getDivideType() == 2) { this.divideAndBreak(edge); }
					}
					else
					{
						if (dlg.getDivideType() == 1) { this.divideOnlyCurve(edge, curve);}
						if (dlg.getDivideType() == 2) { this.divideAndBreakCurve(edge, curve); }
					}
				}// for
				selected.clear();
				frame.addToUndo((Command)this.clone());
			}// if 2
			else
			{
				CancelCommand cmd = new CancelCommand(intFrame);
				cmd.execute();
			}
		}// if 1
		else
		{
			msg = bundle.getString("cmdSelect_msg19");
			frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(frame, msg,
	        	    bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
		}

    }   
    
//  ****************************************************************************
    
    /** Stores the original faces. */
    private void storeFacesWithTheEdge(Edge edge)
    {
		ArrayList<Face> faceList = dataStructure.getFacesWithTheEdge(edge);

		for (int j=0; j<faceList.size(); j++)
		{
			Face face = faceList.get(j);
			System.out.println(face.getId() + " = " + face);
			if (!originalFaces.contains(face))
			{
				originalFaces.add(face);
				facesToUpdate.add(face);
				System.out.println("Face added to facesToUpdate.\n");
			}
		}
    }    
    
//  ****************************************************************************
    
    /** Divides a edge in nParts and creates only new vertex.*/
    private void divideOnly(Edge edge)
    {
    	Vertex vi, vf, lastV, newV;
    	double deltaX, deltaY, deltaZ;
    	double incX, incY, incZ;
    	double xEnd, yEnd, zEnd;
    	IPoint3d p3d;
    	
    	// captura os v�rtices de cada aresta
    	vi = edge.getVStart();
    	vf = edge.getVEnd();
    	
    	// calcula os valores de delta X, Y, Z e os incrementos p/ as coordenadas.
    	deltaX = vf.getCoords().x - vi.getCoords().x;
    	deltaY = vf.getCoords().y - vi.getCoords().y;
    	deltaZ = vf.getCoords().z - vi.getCoords().z;
    	incX = (deltaX / nParts);
    	incY = (deltaY / nParts);
    	incZ = (deltaZ / nParts);
    	
    	lastV = vi;
    	
    	// cria os v�rtices que dividem a aresta
		for (int j=0; j<nParts-1; j++)
		{
	    	// cria as coordenadas do v�rtice final da nova aresta 
	    	xEnd = lastV.getCoords().x + incX;
	    	yEnd = lastV.getCoords().y + incY;
	    	zEnd = lastV.getCoords().z + incZ;
	    	p3d = new IPoint3d(xEnd, yEnd, zEnd);
	    	
	    	// cria o novo v�rtice final
			OpEulerMVFS opMVFS = new OpEulerMVFS(dataStructure);
			newV = opMVFS.makeVertex(p3d);
			
			if (opMVFS.isNewVertex()) { vertexAdded.add(newV); }

			lastV = newV;
		}
		controller.getModel().update();
		
		String msg = this.nParts + bundle.getString("cmdDivide_msg3"); 
		frame.getStatusBar().addText(msg);	
    }        
    
//  ****************************************************************************
    
    /** Divides a edge in nParts and creates new edges.*/
    private void divideAndBreak(Edge edge)
    {
    	Vertex vi, vf, lastV, newV;
    	double deltaX, deltaY, deltaZ;
    	double incX, incY, incZ;
    	double xEnd, yEnd, zEnd;
    	IPoint3d p3d;
	    this.tempEdgesAdded = new ArrayList<Edge>();
	           	
    	// Make the Euler operators to make new edges and vertex.
    	OpEulerMEV opMEV = new OpEulerMEV(dataStructure);
    	OpEulerMVFS opMVFS = new OpEulerMVFS(dataStructure);

    	
		// Remove the edge.
	    edgesRemoved.add(edge);
	    controller.remove(edge);

	    
    	// Gets the edge's vertex
    	vi = edge.getVStart();
    	vf = edge.getVEnd();
    	
    	
    	// calc the increments.
    	deltaX = vf.getCoords().x - vi.getCoords().x;
    	deltaY = vf.getCoords().y - vi.getCoords().y;
    	deltaZ = vf.getCoords().z - vi.getCoords().z;
    	incX = (deltaX / nParts);
    	incY = (deltaY / nParts);
    	incZ = (deltaZ / nParts);

    	lastV = vi;
    	
    	// Make new edges.
		for (int j=0; j<nParts-1; j++)
		{
	    	// Make the coordinates of the last vertex. 
	    	xEnd = lastV.getCoords().x + incX;
	    	yEnd = lastV.getCoords().y + incY;
	    	zEnd = lastV.getCoords().z + incZ;
	    	p3d = new IPoint3d(xEnd, yEnd, zEnd);
	    	newV = opMVFS.makeVertex(p3d);
	    	
	    	if (opMVFS.isNewVertex()) { vertexAdded.add(newV); }

			// Adds the edge to the planar subdivision
			newEdge = opMEV.makeEdge(lastV, newV);
			tempEdgesAdded.add(newEdge);
			
			lastV = newV;
		}
		newEdge = opMEV.makeEdge(lastV, vf);
		tempEdgesAdded.add(newEdge);
				
		// Verify if this edge is a boundary of some face.
		if (!originalFaces.isEmpty()) { this.updateFaces(edge); }
		
		// Renumerate all elements of the Planar-Subdivision.
		controller.renumElements();
		
	    // Finish the command.
		controller.getModel().update();
		
		String msg = bundle.getString("cmdDivide_msg1") + this.nParts + bundle.getString("cmdDivide_msg2"); 
		frame.getStatusBar().addText(msg);		
    }
    
//  ****************************************************************************
    
    /** Updates the faces using the new edges. */
	private void updateFaces(Edge edge)
	{
		OpEulerMF opMF = new OpEulerMF(dataStructure);
		HalfEdge heL = edge.getLeftHalfEdge();
		HalfEdge heR = edge.getRightHalfEdge();
		LinkedList<HalfEdge> newHalfEdges;
		LinkedList<Loop> newLoopList;
		Boolean faceChanged;
		
		System.out.println("\n--------------------------------------------------");
		System.out.println("Verifing " + edge);
		
		for (int i=0; i<facesToUpdate.size(); i++)
		{
			Face face = facesToUpdate.get(i);
			
			faceChanged = false;
			System.out.println("\nUpdating: " + face);

			newLoopList = new LinkedList<Loop>();

			int loop_counter = 0;
			Iterator<Loop> itr_loop = face.getLoopList().iterator();
			while(itr_loop.hasNext())
			{
				Loop loop = itr_loop.next();
				System.out.println("Loop nº " + loop_counter);
				LinkedList<HalfEdge> halfEdgesLoop = (LinkedList<HalfEdge>)loop.getHalfEdgeList(); 
				
				// Making a copy of each half-edge to a new list. 
				newHalfEdges = new LinkedList<HalfEdge>();
				for (int k=0; k<halfEdgesLoop.size(); k++)
				{
					newHalfEdges.add(halfEdgesLoop.get(k));
				}

				// Making a new loop.
				Loop newLoop = new Loop();
			
				// Verify if the new loop will receive new half-edges.
				if ( (newHalfEdges.contains(heL)) || (newHalfEdges.contains(heR)) )
				{
					if (newHalfEdges.contains(heL))
					{ 
						int index = newHalfEdges.indexOf(heL);
						newHalfEdges.remove(index);
						
						for (int j=0; j<tempEdgesAdded.size(); j++)
						{
							Edge ed = tempEdgesAdded.get(j);
							System.out.println("Adding " + ed.getLeftHalfEdge().getId());
							newHalfEdges.add(index, ed.getLeftHalfEdge());
							
							newLoop.setHalfEdgeList((LinkedList<HalfEdge>)newHalfEdges);
							index++;
						}
					}
					else if (newHalfEdges.contains(heR))
					{ 
						int index = newHalfEdges.indexOf(heR);
						newHalfEdges.remove(index);
						
						for (int j=tempEdgesAdded.size()-1; j>=0; j--)
						{
							Edge ed = tempEdgesAdded.get(j);
							System.out.println("Adding " + ed.getRightHalfEdge().getId());
							newHalfEdges.add(index, ed.getRightHalfEdge());
							
							newLoop.setHalfEdgeList((LinkedList<HalfEdge>)newHalfEdges);
							index++;
						}
					}
					
					newLoop.setId(loop.getId());
					newLoopList.add(newLoop);
					faceChanged = true;
					
				}// if
				else
				{
					newLoop.setHalfEdgeList(newHalfEdges);
					newLoop.setId(loop.getId());
					newLoopList.add(newLoop);
				}
				
			    System.out.println();
				loop_counter ++;
			}// while
			
			// Makes a new face.
			if (faceChanged)
			{
				Face newFace = new Face();
				newFace.setIndex(face.getId());
				newFace.setPlanarSubdivision(face.getPlanarSubdivision());
				newFace.setLoopList(newLoopList);
				opMF.addFace(newFace);
				facesToUpdate.set(i, newFace);
				System.out.println("Face added: " + newFace);
			}
			
		}// for
	}    
    
//  ****************************************************************************     
    
    /** Divides a curve edge in nParts and creates new edges.*/
    private void divideAndBreakCurve(Edge edge, Curve cv)
    { 
    	// Store the curve
    	controller.getModel().getTempCurveList().add(cv);
    	
	    // Discretes the curve
    	cv.setNParts(this.nParts);
    	
		// Remove the edge.
	    edgesRemoved.add(edge);
	    controller.remove(edge);

    	// make the Euler Operators.
    	OpEulerMEV opMEV = new OpEulerMEV(dataStructure);
    	OpEulerMVFS opMVFS = new OpEulerMVFS(dataStructure);

    	ArrayList<Vertex> vertexList = new ArrayList<Vertex>();
		this.tempEdgesAdded = new ArrayList<Edge>();

    	if ((cv instanceof Arc) || (cv instanceof QuadraticCurve) || (cv instanceof CubicCurve))
    	{
    		// Make new vertex list.
    		vertexList.add(edge.getVStart());
    		for (int i=1; i<cv.getDiscrete().length-1; i++)
    		{ 
    			Vertex newV = opMVFS.makeVertex(cv.getDiscrete()[i]);
    			if (opMVFS.isNewVertex()) { vertexAdded.add(newV); } 
    			vertexList.add(newV);	
    		}
    		vertexList.add(edge.getVEnd());

    		// Use the vertex list to make new edges.
    		for (int i=0; i<vertexList.size()-1; i++)
    		{
    			Vertex v1 = vertexList.get(i);
    			Vertex v2 = vertexList.get(i+1);
    			newEdge = opMEV.makeEdge(v1, v2);
    			tempEdgesAdded.add(newEdge);
    		}
    	}
    	
    	
    	// Verify if the curve is a circle.
    	if (cv instanceof Circle)
    	{
    		// Make new vertex list.
    		//vertexList.add(edge.getVStart());
    		for (int i=0; i<cv.getDiscrete().length; i++)
    		{ 
    			Vertex newV = opMVFS.makeVertex(cv.getDiscrete()[i]);
    			if (opMVFS.isNewVertex()) { vertexAdded.add(newV); } 
    			vertexList.add(newV);	
    		}
    		
       		// Use the vertex list to make new edges.
    		for (int i=0; i<vertexList.size()-1; i++)
    		{
    			Vertex v1 = vertexList.get(i);
    			Vertex v2 = vertexList.get(i+1);
    			newEdge = opMEV.makeEdge(v1, v2);
    			tempEdgesAdded.add(newEdge);
    		}
    		
			Vertex v1 = vertexList.get(vertexList.size()-1);
			Vertex v2 = vertexList.get(0);
			newEdge = opMEV.makeEdge(v1, v2);
			tempEdgesAdded.add(newEdge);
    	}
    	
		// Renumerate all elements of the Planar-Subdivision.
		controller.renumElements();
    	
		// Verify if this edge is a boundary of some face.
		if (!originalFaces.isEmpty()) { this.updateFaces(edge); }

	    // Finish the command.
		controller.getModel().update();
		
		String msg = bundle.getString("cmdDivide_msg1") + this.nParts + bundle.getString("cmdDivide_msg2"); 
		frame.getStatusBar().addText(msg);	
    }
    
//  ****************************************************************************     
    
    /** Divides a curve edge in nParts and creates new edges.*/
    private void divideOnlyCurve(Edge edge, Curve cv)
    { 
    	cv.setNParts(this.nParts);

    	OpEulerMVFS opMVFS = new OpEulerMVFS(dataStructure);

    	for (int i=1; i<cv.getDiscrete().length-1; i++)
    	{ 
    		Vertex newV = opMVFS.makeVertex(cv.getDiscrete()[i]);
    		if (opMVFS.isNewVertex()) { vertexAdded.add(newV); } 	
    	}
    	
		controller.getModel().update();
		
		String msg = this.nParts + bundle.getString("cmdDivide_msg3"); 
		frame.getStatusBar().addText(msg);	
    }  
         
//  ****************************************************************************
	
    /** Remake the old edge. */
    public void undo()
    {    	
    	Edge edge;
    	OpEulerMEV opMEV = new OpEulerMEV(dataStructure);
		OpEulerMF opMF = new OpEulerMF(dataStructure);
		
    	// Remove the vertex that was created to the new edges.
    	for (int m=0; m<vertexAdded.size(); m++)
    	{ controller.remove(vertexAdded.get(m)); }
    	
    	// Recompose the original edges.
    	for (int p=0; p<edgesRemoved.size(); p++)
		{
			edge = edgesRemoved.get(p);
			if (edge.getShapeCurve() != null)
			{ 
				Curve cv = edge.getShapeCurve();
				controller.getModel().getTempCurveList().remove(cv);
			}
			opMEV.addEdge(edge);
		}    	
    	
    	// restaura as faces originais.
		if (!originalFaces.isEmpty())
    	{
    		for (int i=0; i<originalFaces.size(); i++)
    		{
    			Face face = originalFaces.get(i);
    			opMF.addFace(face);
    		}
    	}

    	controller.renumElements();
		controller.getModel().update();
    }
	
//  ****************************************************************************
	
    /** The redo method. */
    public void redo()
    {
    	frame.nothingToUndo();
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
	@Override
	public Object clone() {
        try {
        	DivideEdgesCommand cmd = (DivideEdgesCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
   
//	****************************************************************************  
}
