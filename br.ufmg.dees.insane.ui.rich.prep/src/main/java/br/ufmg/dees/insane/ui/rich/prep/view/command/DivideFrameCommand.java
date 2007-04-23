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
import br.ufmg.dees.insane.ui.rich.prep.view.command.EulerOperators.OpEulerMEV;
import br.ufmg.dees.insane.ui.rich.prep.view.command.EulerOperators.OpEulerMVFS;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.DivideFrameDialog;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 07/03/2007
 */
public class DivideFrameCommand implements Command, Cloneable {
	
    private InterfacePrep intFrame;
    private DesktopPrep desktop;
    private PrepControllerHE controller;
    private ArrayList selected = new ArrayList();
    private ArrayList<Vertex> vertexAdded = new ArrayList<Vertex>();
    private ArrayList<Edge> edgesAdded = new ArrayList<Edge>();
    private ArrayList<Edge> edgesRemoved = new ArrayList<Edge>();
    private TextAreaPanel DesktopTextArea;
    private HalfEdgePrepModel modelHE;
    private Edge newEdge;
    private int nParts;
    
//  ****************************************************************************
	
    /** This command divide a frame at n parts. */
    public DivideFrameCommand() {}  
    
//  ****************************************************************************
	
    /** The execute method. */
    public void execute()
    {
    	String msg = "";
    	Object obj;
    	
        this.controller = (PrepControllerHE)this.intFrame.getView().getController();
        this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
        this.selected = controller.getSelection();
        this.DesktopTextArea = this.desktop.getDesktopTextArea();
        this.edgesRemoved.clear();
        this.edgesAdded.clear();
        this.vertexAdded.clear();
     
		if (!selected.isEmpty())
		{    
			DivideFrameDialog dlg = new DivideFrameDialog(intFrame);
			if (dlg.getOptionButton() == 0 )
			{		
				this.nParts = dlg.getNumDivisions();
    		
				for (int i=0; i<selected.size(); i++)
				{
					obj = (Object)selected.get(i);
					
					if ((obj instanceof Edge) && (dlg.getDivideType() == 1))
						this.divideOnly((Edge)obj);
					
					if ((obj instanceof Edge) && (dlg.getDivideType() == 2))
						this.divideAndBreak((Edge)obj);
				}// for
				selected.clear();
				controller.renumElements();
				controller.compose();
				controller.getModel().update();
				desktop.addToUndo((Command)this.clone());
			}// if 2
		}// if 1
		else
		{
			msg = "It's necessary to select frames.";
			desktop.getDesktopTextArea().addText(msg);
			JOptionPane.showMessageDialog(desktop, msg,
					"Alert Message", JOptionPane.INFORMATION_MESSAGE);
		}

    }   
    
//  ****************************************************************************
    
    private void divideOnly(Edge edge)
    {
    	Vertex vi, vf, lastV, newV;
    	double deltaX, deltaY, deltaZ;
    	double incX, incY, incZ;
    	double xEnd, yEnd, zEnd;
    	IPoint3d p3d;
    	
    	// captura os vértices de cada aresta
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
    	
    	// cria os vértices que dividem a aresta
		for (int j=0; j<nParts; j++)
		{
	    	// cria as coordenadas do vértice final da nova aresta 
	    	xEnd = lastV.getCoords().x + incX;
	    	yEnd = lastV.getCoords().y + incY;
	    	zEnd = lastV.getCoords().z + incZ;
	    	p3d = new IPoint3d(xEnd, yEnd, zEnd);
	    	
	    	// cria o novo vértice final
			OpEulerMVFS mvfs = new OpEulerMVFS(modelHE);
			newV = mvfs.makeVertex(p3d);	
			vertexAdded.add(newV);
			controller.add(newV);

			lastV = newV;
		}
		String msg = "[ " + this.nParts + " ] nodes was inserted over the bar."; 
		DesktopTextArea.addText(msg);
    }        
    
//  ****************************************************************************
    
    private void divideAndBreak(Edge edge)
    {
    	Vertex vi, vf, lastV, newV;
    	double deltaX, deltaY, deltaZ;
    	double incX, incY, incZ;
    	double xEnd, yEnd, zEnd;
    	IPoint3d p3d;
    	Point p;
    	Object obj = null;
    	
    	// captura os vértices de cada aresta
    	vi = edge.getVStart();
    	vf = edge.getVEnd();
    	
    	// calcula os valores de delta X, Y, Z e os incrementos p/ as coordenadas.
    	deltaX = vf.getCoords().x - vi.getCoords().x;
    	deltaY = vf.getCoords().y - vi.getCoords().y;
    	deltaZ = vf.getCoords().z - vi.getCoords().z;
    	incX = (deltaX / nParts);
    	incY = (deltaY / nParts);
    	incZ = (deltaZ / nParts);
    	
    	// remove a aresta selecionada;
    	edgesRemoved.add(edge);
    	controller.remove(edge);

    	// prepara o operador que cria novas arestas
    	OpEulerMEV mev = new OpEulerMEV(modelHE);
    	
    	lastV = vi;
    	
    	// cria as novas arestas
		for (int j=0; j<nParts; j++)
		{
	    	// cria as coordenadas do vértice final da nova aresta 
	    	xEnd = lastV.getCoords().x + incX;
	    	yEnd = lastV.getCoords().y + incY;
	    	zEnd = lastV.getCoords().z + incZ;
	    	p3d = new IPoint3d(xEnd, yEnd, zEnd);
	    	
			// Verifica se p3d já representa um vértice
			p = InquiryView.getPointTransformed(intFrame, p3d);
			obj = (Object)controller.getRepresents(p);
			newV = this.getObjectAtPoint(obj, p3d);
	    	
			// adiciona a aresta no modelo.
			newEdge = mev.makeEdge(lastV, newV);
			edgesAdded.add(newEdge);
			controller.add(newEdge);
			lastV = newV;
		}
		String msg = "The bar was divided into [ " + this.nParts + " ] segments."; 
		DesktopTextArea.addText(msg);		
		
    }
    
//  ****************************************************************************
    
    /** Verify the kind of object that are under the 3d point. */
    private Vertex getObjectAtPoint(Object obj, IPoint3d pt)
    {
    	Vertex v = null;
    	
    	// Verifica se o ponto (pt) é um objeto do tipo Vertex.
    	if ((obj != null) && (obj instanceof Vertex))
    	{
			v = (Vertex)obj;
			String msg = "The exist node " + InquiryView.getCoordsStr(v) + " was used."; 
			DesktopTextArea.addText(msg);
    	}

    	// Caso não seja, cria um novo vértice com as coordenadas de pt.
		else
		{
			OpEulerMVFS mvfs = new OpEulerMVFS(modelHE);
			v = mvfs.makeVertex(pt);
			vertexAdded.add(v);
			controller.add(v);
		}  
	
		return v;
    }    
   
        
//  ****************************************************************************
	
    /** Remake the old edge. */
    public void undo()
    {
    	String msg = "";
    	    	
		// remove os vértices e as aresta criadas durante a divisão.
    	if (vertexAdded.size() != 0)
    	{
    		// remove os vértices que foram criados para as novas arestas.
    		for (int m=0; m<vertexAdded.size(); m++)
    		{
    			controller.remove(vertexAdded.get(m));
    		}
    	}
    	else
    	{
    		// remove as arestas que foram adicionadas.
    		for (int n=0; n<edgesAdded.size(); n++)
    		{
    			controller.remove(edgesAdded.get(n));
    		}
    	}
    	
		// recompoe as arestas originais
		for (int p=0; p<edgesRemoved.size(); p++)
		{
			controller.add(edgesRemoved.get(p));
		}
		this.edgesRemoved.clear();
    	
		// renumera os elementos
		controller.renumElements();
		
		// recompoe o modelo
		controller.compose();
		controller.getModel().update();
		
	
		msg = "[Undo] The fames was recomposed.";
		DesktopTextArea.addText(msg);
    }
	
//  ****************************************************************************
	
    /** Impossible to redo - not implemented yet */
    public void redo()
    {
    	
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
	public Object clone() {
        try {
        	DivideFrameCommand cmd = (DivideFrameCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
    
    
//	****************************************************************************
	
    /** Sets the desktop and the current internalFrame */
	public void setParent(InterfacePrep currentIntFrame, DesktopPrep dsk)
	{
		this.intFrame = currentIntFrame;
		this.desktop = (DesktopPrep)dsk;
	}    
	
//	****************************************************************************  
}
