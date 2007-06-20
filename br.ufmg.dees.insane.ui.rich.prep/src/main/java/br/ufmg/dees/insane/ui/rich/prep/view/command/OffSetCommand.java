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

import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.command.auxiliar.FaceTools;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerKFMRH;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerMEV;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerMF;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerMVFS;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.OffsetDialog;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 23/02/2007
 * @version 25/05/2007
 */
public class OffSetCommand implements Command, Cloneable {
	
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private DrawingArea da;
    private PrepGeoController controller;
    private HalfEdgePrepModel modelHE;
    private ArrayList selected = new ArrayList();
    private Vertex newV1, newV2;
    private Edge newEdge;
    private ArrayList<Vertex> vertexToRemove = new ArrayList<Vertex>();
    private ArrayList<Edge> edgeBroken = new ArrayList<Edge>();
    private int copyNun, contOverlap, numObjSelected;
    private String AxisDir;
    private double dist, dx, dy, dz;
    
//  ****************************************************************************
	
    /** The default constructor */
    public OffSetCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;   
    } 
    
//  ****************************************************************************
	
    /** Make copies of the selected edges. */
    public void execute()
    {
    	String msg1;
    	Object obj;
    	int totalCopies;
    	this.frame = (InsaneInterface)intFrame.getOwner();
        this.controller = (PrepGeoController)this.intFrame.getView().getController();
        this.da = this.intFrame.getView().getDrawingArea();
        this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
        this.selected = controller.getSelection();
        this.contOverlap = 0;
        this.vertexToRemove.clear();
        this.edgeBroken.clear();
        
		// percorre todos os elementos selecionados para copiar...
    	if (!selected.isEmpty())
    	{	
    		numObjSelected = selected.size();
    		OffsetDialog dlg = new OffsetDialog(intFrame);
			if (dlg.getOptionButton() == 0 )
			{
				totalCopies = dlg.getNumCopies();
				this.dist    = dlg.getDistance();
				this.AxisDir = dlg.getAxisDirecion();
				msg1 = "Copy Frame:  Axis [ " + AxisDir + " ]  /  Distance [ " + dist + " ]"; 
				frame.getStatusBar().addText(msg1);
				
				copyNun = 1;
    		
				while (copyNun <= totalCopies)
				{
					for (int i=0; i<selected.size(); i++)
					{
						obj = (Object)selected.get(i);
						if (obj instanceof Edge)
						{
							Edge edge = (Edge)obj;
							this.copyEdge(edge);
						}
						if (obj instanceof Face)
						{
							Face face = (Face)obj;
							this.copyFace(face);
						}
					}// for i
					copyNun++;	
				}
				da.repaint();
				controller.getModel().update();
				frame.addToUndo((Command)this.clone());
				selected.clear();
				this.checkVertexOverlap();
			}// if 2
    	}// if 1
    	else
    	{
    		msg1 = "First, is necessary to select any edges.";
    		frame.getStatusBar().addText(msg1);
			JOptionPane.showMessageDialog(frame, msg1,
					"Alert Message", JOptionPane.INFORMATION_MESSAGE);
    	}

    }
    
//  ****************************************************************************
    
    /** Makes a parallel copy of an edge.
     *  Returns a new edge or a exist edge. */
    private Edge copyEdge(Edge edge)
    {
    	Point p;
    	IPoint3d p1e, p2e, p1n, p2n, midPoint;
    	String msg2 = "";
    	Object obj = null;
    	Edge edgeToReturn = null;
    	
    	
    	dx = 0; dy = 0; dz = 0;
    	
    	if (AxisDir == "X")// eixo x
    		dx = (copyNun * dist);
    	
    	if (AxisDir == "Y")// eixo Y
    		dy = (copyNun * dist);
    	
    	if (AxisDir == "Z")// Eixo z
    		dz = (copyNun * dist);

    	
    	// obtem as coordenadas dos v�rtices da aresta corrente
    	p1e = edge.getVStart().getCoords();
    	p2e = edge.getVEnd().getCoords();
 
    	
    	// cria novos pontos com o afastamento indicado
    	p1n = changePointCoords(p1e);
		p2n = changePointCoords(p2e);
		

		// Verifica se pn1 representa um v�rtice
		p = InquiryView.getPointTransformed(intFrame.getView(), p1n);
		obj = (Object)controller.getRepresents(p);
		newV1 = this.getObjectAtPoint(obj, p1n);
		
		
		// Verifica se pn2 representa um v�rtice
		p = InquiryView.getPointTransformed(intFrame.getView(), p2n);
		obj = (Object)controller.getRepresents(p);
		newV2 = this.getObjectAtPoint(obj, p2n);


		// cria a aresta
		OpEulerMEV EulerOperator = new OpEulerMEV(modelHE);
		newEdge = EulerOperator.makeEdge(newV1, newV2);
		
		if (!controller.contains(newEdge))
		{
			controller.add(newEdge);
			controller.compose();
			controller.renumElements();
			controller.fit();
			edgeToReturn = newEdge;
		}
		else
		{
	    	p1e = newEdge.getVStart().getCoords();
	    	p2e = newEdge.getVEnd().getCoords();
	    	midPoint = new IPoint3d( (p1e.x + p2e.x)/2, (p1e.y + p2e.y) /2, (p1e.z + p2e.z) /2 );
			p = InquiryView.getPointTransformed(intFrame.getView(), midPoint);
			obj = (Object)controller.getRepresents(p);
			edgeToReturn = (Edge)obj;

			msg2 = "Some objects already exist at the new position";
			frame.getStatusBar().addText(msg2);
		}
		return edgeToReturn;
    }
    
//  ****************************************************************************
    
    /** Make a parallel copy of a Face. */
    private void copyFace(Face face)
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
    			edge = this.copyEdge(edgesLoop.get(j));
    			newEdgesList.add(edge);
    		}
    		
    		newHalfEdges = new LinkedList<HalfEdge>();
    		newHalfEdges = FaceTools.getHalfEdgesToFace(newEdgesList);
    		OpEulerMF opMF = new OpEulerMF(modelHE);
    		Face newFace = opMF.makeFace(newHalfEdges);

    		if (!controller.contains(newFace)) 
    		{ 
    			controller.add(newFace);
    			controller.compose();
    			holeList.add(newFace);
    		}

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
    
    /** Verify the kind of object that are under the 3d point. */
    private Vertex getObjectAtPoint(Object obj, IPoint3d pt)
    {
    	Vertex v = null;
    	OpEulerMVFS opMVFS = new OpEulerMVFS(this.modelHE);
    	
    	// Se o ponto est� sobre uma aresta...
    	if ((obj != null) && (obj instanceof Edge))
    	{
			v = opMVFS.makeVertex(pt);
			controller.add(v);
			vertexToRemove.add(v);
			this.breakAtIntersection( (Edge)obj, v);
			contOverlap ++;
    	}
    	// Se o ponto (pt) � um v�rtice existente...
    	else if ((obj != null) && (obj instanceof Vertex))
    	{
			v = (Vertex)obj;
    	}
    	// Caso n�o seja, cria um novo v�rtice com as coordenadas de pt.
		else
		{
			v = opMVFS.makeVertex(pt);
			controller.add(v);
			vertexToRemove.add(v);
		}  
    	
		return v;
    }  
    
//  ****************************************************************************
    
    /** Break de edge at vertex intersection. */
    private void breakAtIntersection(Edge edge, Vertex vn)
    {
    	Vertex eV1, eV2;
    	Edge newEdge1, newEdge2;
    	
    	eV1 = edge.getVStart();
    	eV2 = edge.getVEnd();
    	
		OpEulerMEV op = new OpEulerMEV(modelHE);
		newEdge1 = op.makeEdge(eV1, vn);
		newEdge2 = op.makeEdge(vn, eV2);
				
		controller.add(newEdge1);
		controller.add(newEdge2);
		
		edgeBroken.add(edge);
		controller.remove(edge);
		
		controller.compose();
		controller.renumElements();
    }    

//  ****************************************************************************

    /** Remove the edges that was copied. */
    public void undo()
    {
    	String msg = "";
    	
		for (int j=0; j<vertexToRemove.size(); j++)
		{
			controller.remove(vertexToRemove.get(j));		
		}
		
		if (edgeBroken.size() > 0)
		{
			for (int k=0; k<numObjSelected+1; k++)
			{
				controller.add(edgeBroken.get(k));
			}
		}
    	frame.getStatusBar().addText("selected: " + selected.size());
		controller.renumElements();
		controller.compose();
		da.repaint();
		controller.fit();
		controller.getModel().update();	
		msg = "[Undo] The edges was removed.";
		frame.getStatusBar().addText(msg);    	
    }
	
//  ****************************************************************************
	
    /** Impossible to redo - not implemented. */
    public void redo() {
    }
    
//  ****************************************************************************
    
    /** Change the coords of the point by the increments dx, dy and dz. */
    private IPoint3d changePointCoords(IPoint3d p3d)
    {
    	IPoint3d pChanged = new IPoint3d(p3d.x + dx, p3d.y + dy, p3d.z + dz);
    	return pChanged;
    }
    
//  ****************************************************************************
    
    /** Verify if exist elements overlap*/
    private void checkVertexOverlap()
    {
    	String msg = "";
		if (contOverlap != 0)
		{
			msg = "[ " + contOverlap + " ] vertex overlap edges.";
			frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(frame, msg,
					"Alert Message", JOptionPane.INFORMATION_MESSAGE);
		}// if 3
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
    @SuppressWarnings("unchecked")
	public Object clone() {
        try {
        	OffSetCommand cmd = (OffSetCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
    
//	****************************************************************************  
}
