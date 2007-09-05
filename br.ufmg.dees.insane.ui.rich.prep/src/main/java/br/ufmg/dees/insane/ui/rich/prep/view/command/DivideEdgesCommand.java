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
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.eulerOperators.OpEulerMEV;
import br.ufmg.dees.insane.model.geo.eulerOperators.OpEulerMF;
import br.ufmg.dees.insane.model.geo.eulerOperators.OpEulerMVFS;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgePrepModel;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.prep.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.command.auxiliar.FaceTools;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.DivideFrameDialog;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.Curve;

/** This command is used to divide a frame.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 07/03/2007
 * @version 05/09/2007
 */
public class DivideEdgesCommand implements Command, Cloneable {
	
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private GeoPrepController controller;
    private ArrayList<Object> selected = new ArrayList<Object>();
    private ArrayList<Vertex> vertexAdded;
    private ArrayList<Edge> allEdgesAdded, tempEdgesAdded;
    private ArrayList<Edge> edgesRemoved;
    private ArrayList<ArrayList<Edge>> newEdgesSet;
    private ArrayList<Face> originalFaces;
    private HalfEdgePrepModel modelHE;
    private Edge newEdge;
    private int nParts;
    private ResourceBundle bundle;
    
//  ****************************************************************************
	
    /** This command divide a frame at n parts. */
    public DivideEdgesCommand(InternalInterfacePrep parent)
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
        this.modelHE = (this.intFrame.getModel()).getDataStructure();
        this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        this.selected = controller.getSelection();
        this.vertexAdded = new ArrayList<Vertex>();
        this.allEdgesAdded = new ArrayList<Edge>();
        this.edgesRemoved = new ArrayList<Edge>();
        this.newEdgesSet = new ArrayList<ArrayList<Edge>>();
        this.originalFaces = new ArrayList<Face>();
     
		if (!selected.isEmpty())
		{    
			DivideFrameDialog dlg = new DivideFrameDialog(intFrame);
			if (dlg.getOptionButton() == 0 )
			{		
				this.nParts = dlg.getNumDivisions();
    		
				for (int i=0; i<selected.size(); i++)
				{
					obj = selected.get(i);
					
					if (obj instanceof Edge) 
					{
						Edge edge = (Edge)obj;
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
			OpEulerMVFS opMVFS = new OpEulerMVFS(modelHE);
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
	    this.tempEdgesAdded = new ArrayList<Edge>();
    	
    	// Make the Euler operators to make new edges and vertex.
    	OpEulerMEV opMEV = new OpEulerMEV(modelHE);
    	OpEulerMVFS opMVFS = new OpEulerMVFS(modelHE);
    	
    	Vertex vi, vf, lastV, newV;
    	double deltaX, deltaY, deltaZ;
    	double incX, incY, incZ;
    	double xEnd, yEnd, zEnd;
    	IPoint3d p3d;

    	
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
			allEdgesAdded.add(newEdge);
			tempEdgesAdded.add(newEdge);
			
			lastV = newV;
		}
		newEdge = opMEV.makeEdge(lastV, vf);
		allEdgesAdded.add(newEdge);
		tempEdgesAdded.add(newEdge);
		
		
		// Verify if this edge is a boundary of some face.
		newEdgesSet = this.getEdgesToStore(edge);
		
		// Remove the edge.
	    edgesRemoved.add(edge);
	    controller.remove(edge);

		// If exist, recompose the faces.
		if (!newEdgesSet.isEmpty()) {updateTheFaces(newEdgesSet); }

	    // Finish the command.
		controller.getModel().update();
		
		String msg = bundle.getString("cmdDivide_msg1") + this.nParts + bundle.getString("cmdDivide_msg2"); 
		frame.getStatusBar().addText(msg);		
    }
    
//  ****************************************************************************
    
    /** Updates the faces with the new edges. */
    private void updateTheFaces(ArrayList<ArrayList<Edge>> newEdgesSet)
    {
		ArrayList<Edge> newEdgesList;
		LinkedList<HalfEdge> newHalfEdges;

		OpEulerMF opMF = new OpEulerMF(modelHE);

		for (int i=0; i<newEdgesSet.size(); i++)
		{
			newEdgesList = new ArrayList<Edge>();
			newEdgesList = newEdgesSet.get(i);
			for (int j=0; j<tempEdgesAdded.size(); j++)
			{
				newEdgesList.add(tempEdgesAdded.get(j));
			}
			newHalfEdges = new LinkedList<HalfEdge>();
			newHalfEdges = FaceTools.getHalfEdgesToFace(newEdgesList);
			opMF.makeFace(newHalfEdges);
		}
    }
        
//  ****************************************************************************
    
    /** It returns a list of the edges of each face that will be used
     * to compose the new faces. */
	private ArrayList<ArrayList<Edge>> getEdgesToStore(Edge edge)
	{
		Face face;
		HalfEdge heL = edge.getLeftHalfEdge();
		HalfEdge heR = edge.getRightHalfEdge();
		List<HalfEdge> halfEdgesFace;
		ArrayList<Edge> edgeToStore;
		ArrayList<ArrayList<Edge>> newEdgesSet = new ArrayList<ArrayList<Edge>>();
		
		List<Face> listFace = modelHE.getPlanarSubdivision().getFaceList();
		for (int i=0; i<listFace.size(); i++)
		{
			face = listFace.get(i);
			halfEdgesFace = new LinkedList<HalfEdge>();
			edgeToStore = new ArrayList<Edge>();
			
			halfEdgesFace = modelHE.getFaceHalfEdges(face);
			
			// verify the half-edges list of each face
	        if ( (halfEdgesFace.contains(heL)) || (halfEdgesFace.contains(heR)) )
	        {
	        	if (halfEdgesFace.contains(heL)) { halfEdgesFace.remove(heL); }
	        	if (halfEdgesFace.contains(heR)) { halfEdgesFace.remove(heR); }
	        	
	        	for (int j=0; j<halfEdgesFace.size(); j++)
	        	{
	        		edgeToStore.add(halfEdgesFace.get(j).getEdge());
	        	}
		        originalFaces.add(face);
		        newEdgesSet.add(edgeToStore);
	        }
		}
		
		return newEdgesSet;
	}    
    
//  ****************************************************************************     
    
    /** Divides a curve edge in nParts and creates new edges.*/
    private void divideAndBreakCurve(Edge edge, Curve cv)
    { 
	    // Discretes the curve
    	cv.setNParts(this.nParts);

    	// make the Euler Operators.
    	OpEulerMEV opMEV = new OpEulerMEV(modelHE);
    	OpEulerMVFS opMVFS = new OpEulerMVFS(modelHE);

    	ArrayList<Vertex> vertexList = new ArrayList<Vertex>();

    	// Make new vertex list.
    	vertexList.add(edge.getVStart());
    	for (int i=1; i<cv.getDiscrete().length-1; i++)
    	{ 
    		Vertex newV = opMVFS.makeVertex(cv.getDiscrete()[i]);
    		if (opMVFS.isNewVertex()) { vertexAdded.add(newV); } 
    		vertexList.add(newV);	
    	}
    	vertexList.add(edge.getVEnd());
    	
	    this.tempEdgesAdded = new ArrayList<Edge>();

	    // Use the vertex list to make new edges.
    	for (int i=0; i<vertexList.size()-1; i++)
    	{
    		Vertex v1 = vertexList.get(i);
    		Vertex v2 = vertexList.get(i+1);
    		newEdge = opMEV.makeEdge(v1, v2);
    		allEdgesAdded.add(newEdge);
    		tempEdgesAdded.add(newEdge);
    	}
    	
    	// Verify if the curve is a circle.
    	if (cv instanceof Circle)
    	{
			Vertex v1 = vertexList.get(vertexList.size()-1);
			Vertex v2 = vertexList.get(0);
			newEdge = opMEV.makeEdge(v1, v2);
			allEdgesAdded.add(newEdge);
			tempEdgesAdded.add(newEdge);
    	}
    	
		// Verify if this edge is a boundary of some face.
    	ArrayList<ArrayList<Edge>> newEdgesSet = this.getEdgesToStore(edge);
    		
        // remove a aresta selecionada;
        edgesRemoved.add(edge);
        controller.remove(edge);
        
		// If exist, recompose the faces.
		if (!newEdgesSet.isEmpty()) {updateTheFaces(newEdgesSet); }

		controller.getModel().update();
		
		String msg = bundle.getString("cmdDivide_msg1") + this.nParts + bundle.getString("cmdDivide_msg2"); 
		frame.getStatusBar().addText(msg);	
    }
    
//  ****************************************************************************     
    
    /** Divides a curve edge in nParts and creates new edges.*/
    private void divideOnlyCurve(Edge edge, Curve cv)
    { 
    	cv.setNParts(this.nParts);

    	OpEulerMVFS opMVFS = new OpEulerMVFS(modelHE);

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
    	OpEulerMEV opMEV = new OpEulerMEV(modelHE);
		OpEulerMF opMF = new OpEulerMF(modelHE);
		
    	// Remove the vertex that was created to the new edges.
    	for (int m=0; m<vertexAdded.size(); m++)
    	{ controller.remove(vertexAdded.get(m)); }
    	
    	// Recompose the original edges.
    	for (int p=0; p<edgesRemoved.size(); p++)
		{
			edge = edgesRemoved.get(p);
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
