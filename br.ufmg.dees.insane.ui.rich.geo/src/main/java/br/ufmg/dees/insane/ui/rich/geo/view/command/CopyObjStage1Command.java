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
import java.util.LinkedList;
import java.util.List;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerKFMH;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.prep.view.command.auxiliar.FaceTools;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/** This command is the first stage to the copy command.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 09/09/2007
 * @version 17/09/2007
 */
public class CopyObjStage1Command implements Command, Cloneable {
	
    private final InternalInterfaceGeo intFrame;
    private final InsaneInterface frame;
    private final GeoPrepController controller;
    private final HalfEdgeDataStructure dataStructure;
    private ArrayList<Vertex> vertexList;
    private ArrayList<Edge> edgeList;
    private final ArrayList<Object> selected;
    private final ResourceBundle bundle;
    private int clicks = 0;
    private final DrawingArea da;
    private IPoint3d p3di;
    private CopyObjStage2Command cmdCopy2;
    
//  ****************************************************************************
	
    /** The default constructor */
    public CopyObjStage1Command(InternalInterfaceGeo parent)
    {
        this.intFrame = parent; 
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        this.controller = (GeoPrepController)this.intFrame.getView().getController();
    	this.da = this.intFrame.getView().getDrawingArea();
        this.dataStructure = (this.intFrame.getModel()).getDataStructure();
        this.selected = controller.getSelection();		
    } 
    
//  ****************************************************************************
	
    /** Make copies of the selected edges. */
    public void execute()
    {
    	clicks++;

    	this.vertexList = new ArrayList<Vertex>();
    	this.edgeList = new ArrayList<Edge>();

    	if (clicks == 1)
    	{
    		p3di = new IPoint3d(da.getWorldPoint());
    		for (int i=0; i<selected.size(); i++)
    		{
    			Object obj = selected.get(i);
    			if (obj instanceof Face) { this.copyFace((Face)obj); }
    			if (obj instanceof Edge) { this.copyEdge((Edge)obj); }
    		}
    		controller.getModel().update();
    		this.cmdCopy2 = new CopyObjStage2Command(intFrame);
    		cmdCopy2.setBasePoint(changePointCoords(p3di));
    		cmdCopy2.setVertexList(vertexList);
    		cmdCopy2.setEdgeList(edgeList);
    		da.setMovedCommand(cmdCopy2);
    		da.setRepainting(true);
    		frame.getStatusBar().addText(bundle.getString("cmdCopyObj_msg1"));	
    		frame.addToUndo((Command)this.clone());
    	}
    	else
    	{
    		frame.addToUndo((Command)this.clone());
    		selected.clear();
    		CancelCommand cmdCancel = new CancelCommand(intFrame);
    		cmdCancel.execute();
    	}
    }
        
//  ****************************************************************************
    
    /** Makes a list of vertex from the edges that will be copied. */
    private Edge copyEdge(Edge edge)
    {		
    	// Getting the coords and sets the new position.
    	IPoint3d p1e = edge.getVStart().getCoords();
    	IPoint3d p2e = edge.getVEnd().getCoords();
    	
    	IPoint3d p1n = changePointCoords(p1e);
    	IPoint3d p2n = changePointCoords(p2e);

    	// Making the new vertex and adding it to Planar Subdivision.
		OpEulerMV opMVFS = new OpEulerMV(dataStructure);
		
		Vertex newV1 = opMVFS.makeVertex(p1n);
		if (!vertexList.contains(newV1)) { vertexList.add(newV1); }
		
		Vertex newV2 = opMVFS.makeVertex(p2n);
		if (!vertexList.contains(newV2)) { vertexList.add(newV2); }
		
		// Making the new edge  and adding it to Planar Subdivision.
		OpEulerME opMEV = new OpEulerME(dataStructure);
		Edge newEdge = opMEV.makeEdge(newV1, newV2);
		
		// Verify if the edge contain a curve.
		if (edge.getShapeCurve() instanceof QuadraticCurve)
		{
			QuadraticCurve quadCurve = (QuadraticCurve)edge.getShapeCurve();
			IPoint3d ctrl1n = this.changePointCoords(quadCurve.getControlPoint());
			Curve newCurve = new QuadraticCurve(p1n, ctrl1n, p2n);
			newEdge.setShapeCurve(newCurve);
		}
		else if (edge.getShapeCurve() instanceof CubicCurve)
		{
			CubicCurve cubCurve = (CubicCurve)edge.getShapeCurve();
			IPoint3d ctrl1n = this.changePointCoords(cubCurve.getControlPoint1());
			IPoint3d ctrl2n = this.changePointCoords(cubCurve.getControlPoint2());
			Curve newCurve = new CubicCurve(p1n, ctrl1n, ctrl2n, p2n);
			newEdge.setShapeCurve(newCurve);
		}
		else if (edge.getShapeCurve() instanceof Arc)
		{
			Arc arcCurve = (Arc)edge.getShapeCurve();
			IPoint3d pcn = this.changePointCoords(arcCurve.getCenter());
			IPoint3d pax = this.changePointCoords(arcCurve.getAuxiliarPoint());
			Curve newCurve = new Arc(pcn, p1n, p2n, pax);
			newEdge.setShapeCurve(newCurve);
		}
		else if (edge.getShapeCurve() instanceof Circle)
		{
			Circle circle = (Circle)edge.getShapeCurve();
			IPoint3d pc = this.changePointCoords(circle.getCenter());
			Curve newCurve = new Circle(pc, p1n);
			newEdge.setShapeCurve(newCurve);
		}
		else
		{
			Curve newCurve = null;
			newEdge.setShapeCurve(newCurve);
		}		
		
		if (!edgeList.contains(newEdge)) { edgeList.add(newEdge); }
		
		return newEdge;
    } 
    
//  ****************************************************************************
    
    /** Makes a list of vertex and edges from the face that will be copied. */
    private void copyFace(Face face)
    {		
    	LinkedList<HalfEdge> newHalfEdges;
    	List<HalfEdge> heLoop;
		ArrayList<Edge> edgesLoop;
		ArrayList<Edge> newEdgesList;
    	ArrayList<Face> tempFaceList = new ArrayList<Face>();
    	int nLoop = face.getLoopList().size();
    	
    	for (int m=0; m<nLoop; m++)
    	{
    		heLoop = new LinkedList<HalfEdge>();
    		heLoop = face.getLoopList().get(m).getHalfEdgeList();
    		
    		// make a list with the edges from the loop m.
    		edgesLoop = new ArrayList<Edge>();
    		for (int i=0; i<heLoop.size(); i++) { edgesLoop.add(heLoop.get(i).getEdge()); }

    		// copy each edge and added it to the edgeList.
    		newEdgesList = new ArrayList<Edge>();
    		for (int j=0; j<edgesLoop.size(); j++)
    		{
    			Edge newEdge = this.copyEdge(edgesLoop.get(j));
    			newEdgesList.add(newEdge);
    		}
    		
    		// Filter the half-edges to make a new face.
    		newHalfEdges = new LinkedList<HalfEdge>();
    		if ( (newEdgesList.size() == 1) && (newEdgesList.get(0).getShapeCurve() instanceof Circle ))
    		{
    			newHalfEdges.add(newEdgesList.get(0).getLeftHalfEdge());
    		}
    		else
    		{
    			newHalfEdges = FaceTools.getHalfEdgesToFace(newEdgesList);
    		}
    		OpEulerMF opMF = new OpEulerMF(dataStructure);
    		Face tempFace = opMF.makeFace(newHalfEdges);
    		tempFaceList.add(tempFace);
    	}// end for
    	    	
    	// cria os furos
    	OpEulerKFMH opKFMRH = new OpEulerKFMH(this.dataStructure);
    	if (nLoop > 1)
		{
			for (int n=1; n<tempFaceList.size(); n++)
			{
	    		opKFMRH.makeHole(tempFaceList.get(0), tempFaceList.get(n));
			}
		}
    }      
    
//  ****************************************************************************
    
    /** Change the coords of the point by the increments dx, dy and dz. */
    private IPoint3d changePointCoords(IPoint3d p3d)
    {
    	IPoint3d pChanged = new IPoint3d(p3d.getX() + 1.0, p3d.getY() + 1.0, p3d.getZ());
    	return pChanged;
    }      
    
//  ****************************************************************************

    /** Impossible to undo - not implemented. */
    public void undo()
    {
    	ArrayList<Vertex> vList = cmdCopy2.getVertexList();
		for (int j=0; j<vList.size(); j++)
		{
			controller.remove(vList.get(j));		
		}

		controller.renumElements();
		controller.getModel().update();
    }
	
//  ****************************************************************************
	
    /** Impossible to redo - not implemented. */
    public void redo() 
    {
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
	@Override
	public Object clone() {
        try {
        	CopyObjStage1Command cmd = (CopyObjStage1Command)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
    
//	****************************************************************************  
}
