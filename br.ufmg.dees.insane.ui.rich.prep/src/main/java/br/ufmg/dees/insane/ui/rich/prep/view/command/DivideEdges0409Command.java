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
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.eulerOperators.OpEulerKEV;
import br.ufmg.dees.insane.model.geo.eulerOperators.OpEulerKF;
import br.ufmg.dees.insane.model.geo.eulerOperators.OpEulerKFMRH;
import br.ufmg.dees.insane.model.geo.eulerOperators.OpEulerMEV;
import br.ufmg.dees.insane.model.geo.eulerOperators.OpEulerMF;
import br.ufmg.dees.insane.model.geo.eulerOperators.OpEulerMVFS;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgePrepModel;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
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
 * @version 04/09/2007
 */
public class DivideEdges0409Command implements Command, Cloneable {
	
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private GeoPrepController controller;
    private ArrayList<Object> selected = new ArrayList<Object>();
    private ArrayList<Vertex> vertexAdded;
    private ArrayList<Edge> tempEdgesAdded;
    private ArrayList<Face> originalFaces;
    private ArrayList<Face> newFaces;
    private HalfEdgePrepModel modelHE;
    private Edge newEdge;
    private int nParts;
    private ResourceBundle bundle;
    
//  ****************************************************************************
	
    /** This command divide a frame at n parts. */
    public DivideEdges0409Command(InternalInterfacePrep parent)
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
        this.originalFaces = new ArrayList<Face>();
        this.newFaces = new ArrayList<Face>();
     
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
		ArrayList<Face> faceList = modelHE.getFacesWithTheEdge(edge);
		
		for (int j=0; j<faceList.size(); j++)
		{
			Face face = faceList.get(j);
			if (!originalFaces.contains(face)) { originalFaces.add(face); }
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
			tempEdgesAdded.add(newEdge);
			
			lastV = newV;
		}
		newEdge = opMEV.makeEdge(lastV, vf);
		tempEdgesAdded.add(newEdge);
			
		
		if (originalFaces.isEmpty())
		{ 
			controller.remove(edge);
			controller.getModel().update();
		}
		else
		{ 	
			updateFaces(edge); 
		}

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
			newFaces.add(opMF.makeFace(newHalfEdges));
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
		        newEdgesSet.add(edgeToStore);
	        }
		}
		
		return newEdgesSet;
	}    
	
//  ****************************************************************************
    
    /** It returns a list of the edges of each face that will be used
     * to compose the new faces. */
	private void updateFaces(Edge edge)
	{
		HalfEdge heL = edge.getLeftHalfEdge();
		HalfEdge heR = edge.getRightHalfEdge();
		
		OpEulerMF opMF = new OpEulerMF(modelHE);
		OpEulerKF opKF = new OpEulerKF(this.modelHE);
		OpEulerKEV opKEV = new OpEulerKEV(this.modelHE);
		OpEulerKFMRH opKFMRH = new OpEulerKFMRH(this.modelHE);
		
		List<HalfEdge> halfEdgesLoop;
		LinkedList<HalfEdge> newHalfEdges;
		ArrayList<Edge> edgeToStore;
		ArrayList<Edge> newEdgesList;
		ArrayList<Face> tempFaceList;
		ArrayList<ArrayList<Edge>> newEdgesSet = new ArrayList<ArrayList<Edge>>();
		
		Face face;
		for (int i=0; i<originalFaces.size(); i++)
		{
			face = originalFaces.get(i);
	
			int loop_counter = 0;
            int loopKey = 0;
            Loop loop = new Loop();
			Iterator<Loop> itr_loop = face.getLoopList().iterator();
			while(itr_loop.hasNext())
			{
				loop = itr_loop.next();
				System.out.println("\nLoop nº " + loop_counter);
				halfEdgesLoop = new LinkedList<HalfEdge>();
				halfEdgesLoop = loop.getHalfEdgeList(); 
				
				if ( (halfEdgesLoop.contains(heL)) || (halfEdgesLoop.contains(heR)) )
				{ 
					System.out.println("Chave " + loop_counter);
					loopKey = loop_counter;
				}
				
				if (halfEdgesLoop.contains(heL)) { halfEdgesLoop.remove(heL); }
				if (halfEdgesLoop.contains(heR)) { halfEdgesLoop.remove(heR); }

				edgeToStore = new ArrayList<Edge>();
				for (int j=0; j<halfEdgesLoop.size(); j++)
				{
					edgeToStore.add(halfEdgesLoop.get(j).getEdge());
				}
				
				newEdgesSet.add(edgeToStore);
				loop_counter ++;
			}// while
			
			
			// remove the face
			opKF.removeFace(face);
			
			
			// remake the face with the new edges.
			System.out.println();
			tempFaceList = new ArrayList<Face>();
			for (int m=0; m<newEdgesSet.size(); m++)
			{
				System.out.println("Updating the face loop nº " + m);
				newEdgesList = new ArrayList<Edge>();
				newEdgesList = newEdgesSet.get(m);

				if (m == loopKey)
				{
					for (int k=0; k<tempEdgesAdded.size(); k++)
					{
						newEdgesList.add(tempEdgesAdded.get(k));
					}
				}
				// >>> remover
				for (int x=0; x<newEdgesList.size(); x++)
				{
					System.out.println("Edge [" + x + "]: " + newEdgesList.get(x).getId());
				}
				// <<<
				
				newHalfEdges = new LinkedList<HalfEdge>();
				newHalfEdges = FaceTools.getHalfEdgesToFace(newEdgesList);
				tempFaceList.add(opMF.makeFace(newHalfEdges));
			}

			System.out.println("\nTemp face list = " + tempFaceList.size() + " loops.");
			Face newFace = tempFaceList.get(0);
			
			// Recompose the holes
			if (tempFaceList.size() > 1)
			{
				for (int r=1; r<tempFaceList.size(); r++)
				{
					opKFMRH.makeHole(newFace, tempFaceList.get(r));
				}
			}
			
			newFaces.add(newFace);
		}// for
		
		// remove the edge;
		opKEV.removeEdge(edge);
		
		controller.renumElements();
		controller.getModel().update();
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
    		tempEdgesAdded.add(newEdge);
    	}
    	
    	// Verify if the curve is a circle.
    	if (cv instanceof Circle)
    	{
			Vertex v1 = vertexList.get(vertexList.size()-1);
			Vertex v2 = vertexList.get(0);
			newEdge = opMEV.makeEdge(v1, v2);
			tempEdgesAdded.add(newEdge);
    	}
    	
		// Verify if this edge is a boundary of some face.
    	ArrayList<ArrayList<Edge>> newEdgesSet = this.getEdgesToStore(edge);
    		
        // remove a aresta selecionada;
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
    	OpEulerMEV opMEV = new OpEulerMEV(modelHE);
		OpEulerMF opMF   = new OpEulerMF(modelHE);
		
		
    	// Remove the edges of the new faces
		LinkedList<Edge> edgeList = new LinkedList<Edge>();
    	for (int m=0; m<newFaces.size(); m++)
		{
    		Face face = newFaces.get(m);
    		edgeList = modelHE.getFaceEdges(face);
        	for (int p=0; p<edgeList.size(); p++)
    		{
    			controller.remove(edgeList.get(p));
    		}
		}    
    	
    	
    	// Remove the vertex that was created to the new edges.
    	for (int n=0; n<vertexAdded.size(); n++)
    	{ 
    		controller.remove(vertexAdded.get(n)); 
    	}
    	
    	
    	// Remake the original edges and faces.
    	LinkedList<HalfEdge> heLoop;
    	ArrayList<Edge> newEdgesList;
    	ArrayList<Face> newFacesList;
    	
    	for (int q=0; q<originalFaces.size(); q++)
		{
    		Face face = originalFaces.get(q);
 
    		newFacesList = new ArrayList<Face>();
    		
    		Iterator<Loop> itr_loop = face.getLoopList().iterator();
    		while(itr_loop.hasNext())
    		{
        		heLoop = new LinkedList<HalfEdge>();
    			heLoop = (LinkedList<HalfEdge>)itr_loop.next().getHalfEdgeList();
    			
    			newEdgesList = new ArrayList<Edge>();
    			
    			Iterator<HalfEdge> itr_he = heLoop.iterator(); 
    			while(itr_he.hasNext())
    			{
    				Edge ed = itr_he.next().getEdge();
    				newEdgesList.add(opMEV.makeEdge(ed.getVStart(), ed.getVEnd(), ed.getShapeCurve()));
    			}
    			newFacesList.add(opMF.makeFace(FaceTools.getHalfEdgesToFace(newEdgesList)));
    		}
    		Face newFace = newFacesList.get(0);
    		
    		if (newFacesList.size() >1)
    		{
    			OpEulerKFMRH opKFMRH = new OpEulerKFMRH(this.modelHE);
    			for (int r=1; r<newFacesList.size(); r++)
    			{
    				newFace = opKFMRH.makeHole(newFace, newFacesList.get(r));
    			}
    		}
		}// for q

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
