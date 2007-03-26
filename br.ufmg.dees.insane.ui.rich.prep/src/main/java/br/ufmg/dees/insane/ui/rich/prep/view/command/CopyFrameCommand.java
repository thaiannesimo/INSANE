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
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepControllerHE;
import br.ufmg.dees.insane.ui.rich.prep.view.DesktopPrep;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.InterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.TextAreaPanel;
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
    private PrepControllerHE controller;
    private HalfEdgePrepModel modelHE;
    private ArrayList selected = new ArrayList();
    private Vertex newV1, newV2;;
    private Edge newEdge;
    private ArrayList<Vertex> vertexToRemove = new ArrayList<Vertex>();
    private TextAreaPanel DesktopTextArea;
    private int nCopy, contOverhead;
    private String AxisDir;
    private double dist, dx, dy, dz;
    
//  ****************************************************************************
	
    /** The default constructor */
    public CopyFrameCommand() {}  
    
//  ****************************************************************************
	
    /** Make copies of the selected edges. */
    public void execute()
    {
    	String msg1 = "";
    	Object obj;
        this.controller = (PrepControllerHE)this.intFrame.getView().getController();
        this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
        this.selected = controller.getSelection();
        this.DesktopTextArea = this.desktop.getDesktopTextArea();
        this.contOverhead = 0;
        this.vertexToRemove.clear();

		// percorre todos os elementos selecionados para copiar...
    	if (!selected.isEmpty())
    	{	
    		// abre o diálogo para definições.
    		CopyFrameDialog dlg = new CopyFrameDialog(intFrame);
    		this.nCopy   = dlg.getNumCopies();
    		this.dist    = dlg.getDistance();
    		this.AxisDir = dlg.getAxisDirecion();
    		msg1 = "Copy Frame:  Axis [ " + AxisDir + " ]  /  Distance [ " + dist + " ]"; 
    		DesktopTextArea.addText(msg1);
    		
    		while (nCopy != 0)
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
    		nCopy--;	
    		}// while
    	}// if
    	else
    	{
    		msg1 = "First, is necessary to select any edges.";
    		desktop.getDesktopTextArea().addText(msg1);
			JOptionPane.showMessageDialog(desktop, msg1,
					"Alert Message", JOptionPane.INFORMATION_MESSAGE);
    	}
		selected.clear();
		
		if (contOverhead != 0)
		{
			Toolkit.getDefaultToolkit().beep();
			msg1 = "[ " + contOverhead + " ] objects couldn't be copied." +
					" To pay attention to the overcome!";
			DesktopTextArea.addText(msg1);
		}
		
		desktop.addToUndo((Command)this.clone());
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
    		dx = (nCopy * dist);
    	
    	if (AxisDir == "Y")// eixo Y
    		dy = (nCopy * dist);
    	
    	if (AxisDir == "Z")// Eixo z
    		dz = (nCopy * dist);

    	
    	// obtem as coordenadas dos vértices da aresta corrente
    	p1e = edge.getVStart().getCoords();
    	p2e = edge.getVEnd().getCoords();
 
    	
    	// cria novos pontos com o afastamento indicado
    	p1n = changePointCoords(p1e);
		p2n = changePointCoords(p2e);
		

		// Verifica se pn1 representa um vértice
		p = InquiryView.getPointTransformed(intFrame, p1n);
		obj = (Object)controller.getRepresents(p);
		newV1 = this.checkPoint(obj, p1n);
		
		
		// Verifica se pn2 representa um vértice
		p = InquiryView.getPointTransformed(intFrame, p2n);
		obj = (Object)controller.getRepresents(p);
		newV2 = this.checkPoint(obj, p2n);


		// cria a aresta
		if ((newV1 != null) && (newV2 != null))
		{
			OpEulerMEV EulerOperator = new OpEulerMEV(modelHE);
			newEdge = EulerOperator.makeEdge(newV1, newV2);
			if (!controller.contains(newEdge))
			{
				controller.add(newEdge);
				controller.compose();
				controller.fit();
				controller.getModel().update();
			}
			else
			{
				Toolkit.getDefaultToolkit().beep();
				msg2 = "The edge " + InquiryView.getEdgeInfo(edge) + 
			       " can't be copied because exist another at the new position.";
				DesktopTextArea.addText(msg2);
			}
		}// if
    }

//  ****************************************************************************
    
    /** Make a vertex with the point modified. */
    private Vertex checkPoint(Object obj, IPoint3d p3d)
    {
    	Vertex v = null;
    	
    	if ((obj != null) && (obj instanceof Edge) && (this.AxisDir == "Y"))
    	{
    		v = null;
    		contOverhead ++;	
    	}
    	else if ((obj != null) && (obj instanceof Vertex))
		{
			v = (Vertex)obj;
		}
		else
		{
			OpEulerMVFS op1 = new OpEulerMVFS(modelHE, p3d);
			op1.execute();
			v = op1.getNewVertex();
			vertexToRemove.add(v);
			controller.add(v);
		}  
		return v;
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
		controller.compose();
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
    
    /** Clone this command. */
    @SuppressWarnings("unchecked")
	public Object clone() {
        try {
        	CopyFrameCommand cmd = (CopyFrameCommand)super.clone();
            cmd.vertexToRemove = (ArrayList)vertexToRemove.clone();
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
