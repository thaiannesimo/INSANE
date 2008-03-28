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

import javax.swing.JOptionPane;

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
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.geo.view.dialog.MirrorDialog;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.ui.rich.prep.view.command.auxiliar.FaceTools;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** This command is to mirror the selected objects.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 29/05/2007
 * @version 11/09/2007
 */
public class MirrorCommand implements Command, Cloneable {
    
    private final InternalInterfaceGeo intFrame;
    private InsaneInterface frame;
    private GeoPrepController controller;
    private DrawingArea da;
    private HalfEdgeDataStructure dataStructure;
    private ArrayList<Object> selected;
    private PrepViewState state;
    private ArrayList<Edge> newEdgesList, edgesList;
    private ArrayList<Face> newFaceList, faceList;
    private ArrayList<Vertex> newVertexList, vertexList;
    private MirrorDialog dlg;

    
//  *****************************************************************************
    
    /** This constructor receives an internal frame. */
    public MirrorCommand(InternalInterfaceGeo parent)
    {
        this.intFrame = parent;
    }
	
//  ****************************************************************************
    
	public void execute()
    {
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.da = this.intFrame.getView().getDrawingArea();
    	this.controller = (GeoPrepController)this.intFrame.getView().getController();
		this.dataStructure = (this.intFrame.getModel()).getDataStructure();
		this.state = (PrepViewState)this.intFrame.getView().getViewState();
		this.selected = new ArrayList<Object>();
		this.selected = controller.getSelection();
		this.newEdgesList = new ArrayList<Edge>();
		this.edgesList = new ArrayList<Edge>();
		this.newFaceList = new ArrayList<Face>();
		this.faceList = new ArrayList<Face>();
		this.newVertexList = new ArrayList<Vertex>();
		this.vertexList = new ArrayList<Vertex>();
		
		if (!selected.isEmpty())
		{
			state.getVertexVisualizable().setCoordsOn(true);
			da.repaint();
			
			dlg = new MirrorDialog(frame);
			dlg.setVisible(true);

			if (dlg.getOptionButton() == 0 )
			{				
				Object obj;
				for (int i=0; i<selected.size(); i++)
				{
					obj = selected.get(i);
					if (obj instanceof Edge) { this.getEdgeReflexion((Edge)obj); }
					if (obj instanceof Face) { this.getFaceReflexion((Face)obj); }					
				}
				if (dlg.isDeleteOriginal())
				{ this.deleteSelection(); }
				
				selected.clear();
				controller.renumElements();
				controller.getModel().update();
				state.getVertexVisualizable().setCoordsOn(false);
				da.removeAllCommands();
				frame.addToUndo((Command)this.clone());	
				
				CancelCommand cancel = new CancelCommand(intFrame);
				cancel.execute();
			}
			else
			{
				state.getVertexVisualizable().setCoordsOn(false);
				da.repaint();
			}
		}
		else
		{
        	String msg = bundle.getString("dlgSelectMsg");
        	JOptionPane.showMessageDialog(null, msg,
            	    bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
		}
    }
	
//  ****************************************************************************
	
	private Edge getEdgeReflexion(Edge edge)
	{
		Edge newEdge = null;
		OpEulerMV opMVFS = new OpEulerMV(dataStructure);
		OpEulerME opMEV = new OpEulerME(dataStructure);
		
        // guarda a aresta e os v�rtices originais; 
		Vertex vStart = edge.getVStart();
		Vertex vEnd   = edge.getVEnd();
		if (!vertexList.contains(vStart)) { vertexList.add(vStart); }
		if (!vertexList.contains(vEnd)) { vertexList.add(vEnd); }
		if (!edgesList.contains(edge)) { edgesList.add(edge); }
		
		// cria novos v�rtices fun��o do espelhamento.
		IPoint3d p1 = this.getPointReflexion(vStart.getCoords());
		IPoint3d p2 = this.getPointReflexion(vEnd.getCoords());
		
		Vertex v1 = opMVFS.makeVertex(p1);
		Vertex v2 = opMVFS.makeVertex(p2);
		if (!newVertexList.contains(v1)) { newVertexList.add(v1); }
		if (!newVertexList.contains(v2)) { newVertexList.add(v2); }
		
    	// verifica se a aresta cont�m uma curva
		if (edge.getShapeCurve() instanceof QuadraticCurve)
		{
			QuadraticCurve quadCurve = (QuadraticCurve)edge.getShapeCurve();
			IPoint3d ctrl1n = this.getPointReflexion(quadCurve.getControlPoint());
			Curve newCurve = new QuadraticCurve(p1, ctrl1n, p2);
			newEdge = opMEV.makeEdge(v1, v2, newCurve);
		}
		else if (edge.getShapeCurve() instanceof CubicCurve)
		{
			CubicCurve cubCurve = (CubicCurve)edge.getShapeCurve();
			IPoint3d ctrl1n = this.getPointReflexion(cubCurve.getControlPoint1());
			IPoint3d ctrl2n = this.getPointReflexion(cubCurve.getControlPoint2());
			Curve newCurve = new CubicCurve(p1, ctrl1n, ctrl2n, p2);
			newEdge = opMEV.makeEdge(v1, v2, newCurve);
		}
		else if (edge.getShapeCurve() instanceof Arc)
		{
			Arc arcCurve = (Arc)edge.getShapeCurve();
			IPoint3d pcn = this.getPointReflexion(arcCurve.getCenter());
			IPoint3d pax = new IPoint3d(pcn.getX() + 5.0, pcn.getY(), pcn.getZ());
			Curve newCurve = new Arc(pcn, p2, p1, pax);
			newEdge = opMEV.makeEdge(v2, v1, newCurve);
		}
		else if (edge.getShapeCurve() instanceof Circle)
		{
			Circle circle = (Circle)edge.getShapeCurve();
			IPoint3d pc = this.getPointReflexion(circle.getCenter());
			Curve newCurve = new Circle(pc, p1);
			newEdge = opMEV.makeEdge(v1, v2, newCurve);
		}
		else
		{
			Curve newCurve = null;
			newEdge = opMEV.makeEdge(v1, v2, newCurve);
		}
		if (!newEdgesList.contains(newEdge)) { newEdgesList.add(newEdge); }

		controller.getModel().update();
		return newEdge;
	}
	
//  ****************************************************************************
    
    /** Make a parallel copy of a Face. */
    private void getFaceReflexion(Face face)
    {
    	OpEulerKFMH opKFMRH = new OpEulerKFMH(this.dataStructure);
    	
    	if (!faceList.contains(face)) { faceList.add(face); }
    	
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
    		
    		// monta uma lista com as arestas do loop m.
    		edgesLoop = new ArrayList<Edge>();
    		for (int i=0; i<heLoop.size(); i++) { edgesLoop.add(heLoop.get(i).getEdge()); }

    		// copia as arestas de cada loop e adiciona numa lista. 
    		Edge edge;
    		newEdgesList = new ArrayList<Edge>();
    		for (int j=0; j<edgesLoop.size(); j++)
    		{
    			edge = this.getEdgeReflexion(edgesLoop.get(j));
    			newEdgesList.add(edge);
    		}
    		
    		
    		// Filtra as half-edges para criar a nova face.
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
    	Face newFace = null;
    	if (nLoop > 1)
		{
			for (int n=1; n<tempFaceList.size(); n++)
			{
	    		newFace = opKFMRH.makeHole(tempFaceList.get(0), tempFaceList.get(n));
	    		controller.compose();
	    		da.repaint();
			}
		}
    	
		if (!newFaceList.contains(newFace)) { newFaceList.add(newFace); }
    }	
    
//  ****************************************************************************
    
    /** Return a point of the view in the current transformed. */
    private IPoint3d getPointReflexion(IPoint3d p3d)
    { 
		IMatrix matPt = new IMatrix(1,4);
	
        matPt.setElement(0,0,p3d.getX());
        matPt.setElement(0,1,p3d.getY());
        matPt.setElement(0,2,p3d.getZ());
        matPt.setElement(0,3,1);
 
        matPt.mul(dlg.getMatrixTransform());

        double x = matPt.getElement(0,0);
        double y = matPt.getElement(0,1);
        double z = matPt.getElement(0,2);

        return new IPoint3d(x,y,z);
    }
    
//  ****************************************************************************    
    
    /** Deletes the vertex of the original elements. */
    private void deleteSelection()
    {
		for (int i=0; i<vertexList.size(); i++) 
			{ controller.remove(vertexList.get(i)); }

    }
    
//  ****************************************************************************
	
    /** The undo method.*/
    public void undo()
    {
		OpEulerMV opMVFS = new OpEulerMV(dataStructure);
		OpEulerME opMEV   = new OpEulerME(dataStructure);
		OpEulerMF opMF     = new OpEulerMF(dataStructure);
		PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();
    	
    	// Remove os v�rtices novos
		for (int i=0; i<newVertexList.size(); i++)
			{ controller.remove(newVertexList.get(i)); }
		
		// Verifica se os objetos originais precisam ser redesenhados.
		if (dlg.isDeleteOriginal())
		{
			for (int i=0; i<vertexList.size(); i++)
			{ 
				Vertex v = vertexList.get(i);
				if (!plnSub.getVertexList().contains(v)) { opMVFS.addVertex(v); }
			}
			for (int i=0; i<edgesList.size(); i++)
			{ 
				Edge edge = edgesList.get(i);
				if (!plnSub.getEdgeList().contains(edge)) { opMEV.addEdge(edge); }
			}
			for (int i=0; i<faceList.size(); i++)
			{ 
				Face face = faceList.get(i);
				if (!plnSub.getFaceList().contains(face)) { opMF.addFace(face); }
			}
		}	
		
		controller.renumElements();
		controller.compose();
		da.repaint();
		controller.getModel().update();
    }
    
//*****************************************************************************
	
    /** The redo method. */
    public void redo()
    {
		OpEulerMV opMVFS = new OpEulerMV(dataStructure);
		OpEulerME opMEV = new OpEulerME(dataStructure);
		OpEulerMF opMF = new OpEulerMF(dataStructure);
    	
    	// Redesenha os v�rtices novos
		for (int i=0; i<newVertexList.size(); i++)
			{ opMVFS.addVertex(newVertexList.get(i));}
    	
    	// Redesenha as arestas novas
		for (int j=0; j<newEdgesList.size(); j++)
			{ opMEV.addEdge(newEdgesList.get(j)); }
		
    	// Redesenha as arestas novas
		for (int k=0; k<newFaceList.size(); k++)
			{ opMF.addFace(newFaceList.get(k));	}

		// Verifica se os objetos originais precisam ser apagados.
		if (dlg.isDeleteOriginal())
		{
			for (int i=0; i<vertexList.size(); i++)
				{ controller.remove(vertexList.get(i)); }
		}
		
		controller.compose();
		controller.renumElements();
		da.repaint();
		controller.getModel().update();
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
	@Override
	public Object clone() {
        try {
        	MirrorCommand cmd = (MirrorCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }      
    
//  ****************************************************************************
}  // end of this class
