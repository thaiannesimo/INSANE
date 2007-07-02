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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.ui.rich.prep.view.command.auxiliar.FaceTools;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerKFMRH;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerMEV;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerMF;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerMVFS;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.MirrorDialog;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 29/05/2007
 * @version 18/06/2007
 */
public class MirrorCommand implements Command, Cloneable {
    
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private PrepGeoController controller;
    private DrawingArea da;
    private HalfEdgePrepModel modelHE;
    private ArrayList selected;
    private PrepViewState state;
    private ArrayList<Edge> newEdgesList;
    private ArrayList<Face> newFaceList;
    private ArrayList<Vertex> newVertexList;
    private ArrayList<Vertex> vertexOriginalList;
    private MirrorDialog dlg;

    
//  *****************************************************************************
    
    /** This constructor receives an internal frame. */
    public MirrorCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;
    }
	
//  ****************************************************************************
    
	public void execute()
    {
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.da = this.intFrame.getView().getDrawingArea();
    	this.controller = (PrepGeoController)this.intFrame.getView().getController();
		this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
		this.state = (PrepViewState)this.intFrame.getView().getViewState();
		this.selected = new ArrayList();
		this.selected = controller.getSelection();
		this.newEdgesList = new ArrayList<Edge>();
		this.newFaceList = new ArrayList<Face>();
		this.newVertexList = new ArrayList<Vertex>();
		this.vertexOriginalList = new ArrayList<Vertex>();
		
		if (!selected.isEmpty())
		{
			state.getVertexViewState().setCoordsOn(true);
			da.repaint();
			
			dlg = new MirrorDialog(frame);
			dlg.setVisible(true);

			if (dlg.getOptionButton() == 0 )
			{				
				Object obj;
				for (int i=0; i<selected.size(); i++)
				{
					obj = (Object)selected.get(i);
					
					if (obj instanceof Edge)
					{
						Edge edge = (Edge)obj;
						this.getEdgeReflexion(edge);
					}
					if (obj instanceof Face)
					{
						Face face = (Face)obj;
						this.getFaceReflexion(face);
					}					
				}
				if (dlg.isDeleteOriginal())
				{ this.deleteSelection(); }
				
				selected.clear();
				controller.compose();
				controller.renumElements();
				state.getVertexViewState().setCoordsOn(false);
				da.repaint();
				controller.getModel().update();
				da.removeAllCommands();
				frame.addToUndo((Command)this.clone());
			}
			else
			{
				state.getVertexViewState().setCoordsOn(false);
				da.repaint();
			}
		}
		else
		{
        	String msg = bundle.getString("dlgSelectMsg");
        	JOptionPane.showMessageDialog(null, msg,
        		bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
		}
    }
	
//  ****************************************************************************
	
	private Edge getEdgeReflexion(Edge edge)
	{
		IPoint3d p1, p2;
		Vertex vStart, vEnd;
			
		vStart = edge.getVStart();
		vEnd = edge.getVEnd();
		
		if (!vertexOriginalList.contains(vStart)) { vertexOriginalList.add(vStart); }
	
		if (!vertexOriginalList.contains(vEnd)) { vertexOriginalList.add(vEnd); }
		
		p1 = this.getPointReflexion(vStart.getCoords());
		p2 = this.getPointReflexion(vEnd.getCoords());
		
    	Curve shapeCurve = edge.getShapeCurve();
    	Curve newCurve = null;
    	
		if (shapeCurve instanceof QuadraticCurve)
		{
			QuadraticCurve quadCurve = (QuadraticCurve)shapeCurve;
			IPoint3d ctrl1 = quadCurve.getControlPoint();
			IPoint3d ctrl1n = this.getPointReflexion(ctrl1);
			newCurve = new QuadraticCurve(p1, ctrl1n, p2);
		}
		if (shapeCurve instanceof CubicCurve)
		{
			CubicCurve cubCurve = (CubicCurve)shapeCurve;
			IPoint3d ctrl1 = cubCurve.getControlPoint1();
			IPoint3d ctrl2 = cubCurve.getControlPoint2();
			IPoint3d ctrl1n = this.getPointReflexion(ctrl1);
			IPoint3d ctrl2n = this.getPointReflexion(ctrl2);
			newCurve = new CubicCurve(p1, ctrl1n, ctrl2n, p2);
		}
		
		OpEulerMVFS opMVFS = new OpEulerMVFS(modelHE);
		
		Vertex v1 = opMVFS.makeVertex(p1);
		if (!newVertexList.contains(v1)) { newVertexList.add(v1); }
		
		Vertex v2 = opMVFS.makeVertex(p2);
		if (!newVertexList.contains(v2)) { newVertexList.add(v2); }
		
		OpEulerMEV EulerOperator = new OpEulerMEV(modelHE);
		Edge newEdge = EulerOperator.makeEdge(v1, v2, newCurve);

		newEdgesList.add(newEdge);

		return newEdge;
	}
	
//  ****************************************************************************
    
    /** Make a parallel copy of a Face. */
    private void getFaceReflexion(Face face)
    {
    	LinkedList<HalfEdge> newHalfEdges;
    	List<HalfEdge> heLoop;
		ArrayList<Edge> edgesLoop;
		ArrayList<Edge> newEdgesList;
    	ArrayList<Face> holeList = new ArrayList<Face>();
    	int nLoops = face.getLoopList().size();
    	
    	for (int m=0; m<nLoops; m++)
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
    		
    		newHalfEdges = new LinkedList<HalfEdge>();
    		newHalfEdges = FaceTools.getHalfEdgesToFace(newEdgesList);
    		OpEulerMF opMF = new OpEulerMF(modelHE);
    		Face newFace = opMF.makeFace(newHalfEdges);
    		holeList.add(newFace);

    	}// end for
    	
    	// cria os furos
    	if (nLoops > 1)
		{
			for (int n=1; n<holeList.size(); n++)
			{
	    		OpEulerKFMRH opKFMRH = new OpEulerKFMRH(this.modelHE);
	    		opKFMRH.makeHole(holeList.get(0), holeList.get(n));
	    		controller.compose();
	    		da.repaint();
			}
		}
    }	
    
//  ****************************************************************************
    
    /** Return a point of the view in the current transformed. */
    private IPoint3d getPointReflexion(IPoint3d p3d)
    { 
		IMatrix matPt = new IMatrix(1,4);
	
        matPt.setElement(0,0,p3d.x);
        matPt.setElement(0,1,p3d.y);
        matPt.setElement(0,2,p3d.z);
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
		for (int i=0; i<vertexOriginalList.size(); i++)
		{
			controller.remove(vertexOriginalList.get(i));
		}
    }
    
//  ****************************************************************************
	
    /** The undo method.*/
    public void undo()
    {
    	Vertex v1, v2;
    	Edge edge;
    	Face face;
		OpEulerMVFS opMVFS = new OpEulerMVFS(modelHE);
		OpEulerMEV opMEV = new OpEulerMEV(modelHE);
		PlanarSubdivision plnSub = modelHE.getPlanarSubdivision();
    	
    	// Remove os vértices novos
		for (int i=0; i<newVertexList.size(); i++)
		{
			controller.remove(newVertexList.get(i));		
		}
		
		// Verifica se os objetos originais precisam ser redesenhados.
		if (dlg.isDeleteOriginal())
		{
			Object obj;
			for (int i=0; i<selected.size(); i++)
			{
				obj = (Object)selected.get(i);
				
				if (obj instanceof Edge)
				{
					edge = (Edge)obj;
					v1 = edge.getVStart();
					v2 = edge.getVEnd();
					if (!plnSub.getVertexList().contains(v1)) { opMVFS.addVertex(v1); }
					if (!plnSub.getVertexList().contains(v2)) { opMVFS.addVertex(v2); }
					if (!plnSub.getEdgeList().contains(edge)) { opMEV.addEdge(edge); }
				}
				if (obj instanceof Face)
				{
					face = (Face)obj;

					LinkedList edgesFace = modelHE.getFaceEdges(face);
					for (int j=0; j<edgesFace.size(); j++)
					{
						edge = (Edge)edgesFace.get(j);
						v1 = edge.getVStart();
						v2 = edge.getVEnd();
						if (!plnSub.getVertexList().contains(v1)) { opMVFS.addVertex(v1); }
						if (!plnSub.getVertexList().contains(v2)) { opMVFS.addVertex(v2); }
						if (!plnSub.getEdgeList().contains(edge)) { opMEV.addEdge(edge); }
					}
					OpEulerMF opMF = new OpEulerMF(modelHE);
					if (!plnSub.getFaceList().contains(face)) { opMF.addFace(face); }
				}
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
    	Vertex v1, v2;
    	Edge edge;
    	Face face;
		OpEulerMVFS opMVFS = new OpEulerMVFS(modelHE);
		OpEulerMEV opMEV = new OpEulerMEV(modelHE);
		OpEulerMF opMF = new OpEulerMF(modelHE);
    	
    	// Redesenha os vértices novos
		for (int i=0; i<newVertexList.size(); i++)
		{
			opMVFS.addVertex(newVertexList.get(i));		
		}
    	
    	// Redesenha as arestas novas
		for (int j=0; j<newEdgesList.size(); j++)
		{
			opMEV.addEdge(newEdgesList.get(j));		
		}
		
    	// Redesenha as arestas novas
		for (int k=0; k<newFaceList.size(); k++)
		{
			opMF.addFace(newFaceList.get(k));		
		}

		// Verifica se os objetos originais precisam ser apagados.
		if (dlg.isDeleteOriginal())
		{
			Object obj;
			for (int i=0; i<selected.size(); i++)
			{
				obj = (Object)selected.get(i);
				
				if (obj instanceof Edge)
				{
					edge = (Edge)obj;
					v1 = edge.getVStart();
					v2 = edge.getVEnd();
					controller.remove(v1);
					controller.remove(v2);
				}
				if (obj instanceof Face)
				{
					face = (Face)obj;
					controller.remove(face);
				}
			}
		}
		
		controller.compose();
		controller.renumElements();
		da.repaint();
		controller.getModel().update();
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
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
