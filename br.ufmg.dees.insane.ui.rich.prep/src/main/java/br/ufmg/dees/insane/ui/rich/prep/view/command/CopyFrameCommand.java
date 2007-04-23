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
import java.awt.Toolkit;
import java.util.ArrayList;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepControllerHE;
import br.ufmg.dees.insane.ui.rich.prep.view.DesktopPrep;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.InterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.TextAreaPanel;
import br.ufmg.dees.insane.ui.rich.prep.view.command.EulerOperators.OpEulerMEV;
import br.ufmg.dees.insane.ui.rich.prep.view.command.EulerOperators.OpEulerMVFS;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.CopyFrameDialog;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 23/02/2007
 */
public class CopyFrameCommand implements Command, Cloneable {
	
    private InterfacePrep intFrame;
    private DesktopPrep desktop;
    private DrawingArea da;
    private PrepControllerHE controller;
    private HalfEdgePrepModel modelHE;
    private ArrayList selected = new ArrayList();
    private Vertex newV1, newV2;
    private Edge newEdge;
    private ArrayList<Vertex> vertexToRemove = new ArrayList<Vertex>();
    private ArrayList<Edge> edgeBroken = new ArrayList<Edge>();
    private TextAreaPanel DesktopTextArea;
    private int copyNun, contOverlap, numObjSelected;
    private String AxisDir;
    private double dist, dx, dy, dz;
    
//  ****************************************************************************
	
    /** The default constructor */
    public CopyFrameCommand() {}  
    
//  ****************************************************************************
	
    /** Make copies of the selected edges. */
    public void execute()
    {
    	String msg1;
    	Object obj;
    	int totalCopies;
    	
        this.controller = (PrepControllerHE)this.intFrame.getView().getController();
        this.da = this.intFrame.getView().getDrawingArea();
        this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
        this.selected = controller.getSelection();
        this.DesktopTextArea = this.desktop.getDesktopTextArea();
        this.contOverlap = 0;
        this.vertexToRemove.clear();
        this.edgeBroken.clear();
        
		// percorre todos os elementos selecionados para copiar...
    	if (!selected.isEmpty())
    	{	
    		numObjSelected = selected.size();
    		CopyFrameDialog dlg = new CopyFrameDialog(intFrame);
			if (dlg.getOptionButton() == 0 )
			{
				totalCopies = dlg.getNumCopies();
				this.dist    = dlg.getDistance();
				this.AxisDir = dlg.getAxisDirecion();
				msg1 = "Copy Frame:  Axis [ " + AxisDir + " ]  /  Distance [ " + dist + " ]"; 
				DesktopTextArea.addText(msg1);
				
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
					}// for i
					copyNun++;	
				}
				controller.renumElements();
				controller.compose();
				da.repaint();
				controller.getModel().update();
				controller.fit();
				desktop.addToUndo((Command)this.clone());
				selected.clear();
				this.checkVertexOverlap();
			}// if 2
    	}// if 1
    	else
    	{
    		msg1 = "First, is necessary to select any edges.";
    		desktop.getDesktopTextArea().addText(msg1);
			JOptionPane.showMessageDialog(desktop, msg1,
					"Alert Message", JOptionPane.INFORMATION_MESSAGE);
    	}

    }
    
//  ****************************************************************************
    
    /** Make a parallel copy of an edge. */
    private void copyEdge(Edge edge)
    {
    	Point p;
    	IPoint3d p1e, p2e, p1n, p2n;
    	String msg2 = "";
    	Object obj = null;
    	
    	dx = 0; dy = 0; dz = 0;
    	
    	if (AxisDir == "X")// eixo x
    		dx = (copyNun * dist);
    	
    	if (AxisDir == "Y")// eixo Y
    		dy = (copyNun * dist);
    	
    	if (AxisDir == "Z")// Eixo z
    		dz = (copyNun * dist);

    	
    	// obtem as coordenadas dos vértices da aresta corrente
    	p1e = edge.getVStart().getCoords();
    	p2e = edge.getVEnd().getCoords();
 
    	
    	// cria novos pontos com o afastamento indicado
    	p1n = changePointCoords(p1e);
		p2n = changePointCoords(p2e);
		

		// Verifica se pn1 representa um vértice
		p = InquiryView.getPointTransformed(intFrame, p1n);
		obj = (Object)controller.getRepresents(p);
		newV1 = this.getObjectAtPoint(obj, p1n);
		
		
		// Verifica se pn2 representa um vértice
		p = InquiryView.getPointTransformed(intFrame, p2n);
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
		}
		else
		{
			Toolkit.getDefaultToolkit().beep();
			msg2 = "The edge " + InquiryView.getEdgeInfo(edge) + 
			      " can't be copied because exist another at the new position.";
			DesktopTextArea.addText(msg2);
		}
    }

    
//  ****************************************************************************
    
    /** Verify the kind of object that are under the 3d point. */
    private Vertex getObjectAtPoint(Object obj, IPoint3d pt)
    {
    	Vertex v = null;
    	OpEulerMVFS opMVFS = new OpEulerMVFS(this.modelHE);
    	
    	// Se o ponto está sobre uma aresta...
    	if ((obj != null) && (obj instanceof Edge))
    	{
			v = opMVFS.makeVertex(pt);
			controller.add(v);
			vertexToRemove.add(v);
			this.breakAtIntersection( (Edge)obj, v);
			contOverlap ++;
    	}
    	// Se o ponto (pt) é um vértice existente...
    	else if ((obj != null) && (obj instanceof Vertex))
    	{
			v = (Vertex)obj;
    	}
    	// Caso não seja, cria um novo vértice com as coordenadas de pt.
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
		
		controller.renumElements();
		controller.compose();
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
		
    	for (int k=0; k<numObjSelected+1; k++)
    	{
    		controller.add(edgeBroken.get(k));
    		
    	}
    	DesktopTextArea.addText("selected: " + selected.size());
		controller.renumElements();
		controller.compose();
		da.repaint();
		controller.fit();
		controller.getModel().update();	
		msg = "[Undo] The edges was removed.";
		DesktopTextArea.addText(msg);    	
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
			DesktopTextArea.addText(msg);
			JOptionPane.showMessageDialog(desktop, msg,
					"Alert Message", JOptionPane.INFORMATION_MESSAGE);
		}// if 3
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
    @SuppressWarnings("unchecked")
	public Object clone() {
        try {
        	CopyFrameCommand cmd = (CopyFrameCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
    
//	****************************************************************************
	
    /** Set the current internalFrame */
	public void setParent(InterfacePrep currentIntFrame, DesktopPrep dsk)
	{
		this.intFrame = currentIntFrame;
		this.desktop = (DesktopPrep)dsk;
	}    
	
//	****************************************************************************  
}
