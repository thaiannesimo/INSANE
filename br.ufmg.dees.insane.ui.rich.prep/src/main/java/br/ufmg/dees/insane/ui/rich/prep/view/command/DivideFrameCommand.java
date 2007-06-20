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
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerMEV;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerMVFS;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.DivideFrameDialog;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 07/03/2007
 * @version 31/05/2007
 */
public class DivideFrameCommand implements Command, Cloneable {
	
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private PrepGeoController controller;
    private ArrayList selected = new ArrayList();
    private ArrayList<Vertex> vertexAdded = new ArrayList<Vertex>();
    private ArrayList<Edge> edgesAdded = new ArrayList<Edge>();
    private ArrayList<Edge> edgesRemoved = new ArrayList<Edge>();
    private HalfEdgePrepModel modelHE;
    private Edge newEdge;
    private int nParts;
    private ResourceBundle bundle;
    
//  ****************************************************************************
	
    /** This command divide a frame at n parts. */
    public DivideFrameCommand(InternalInterfacePrep parent)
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
        this.controller = (PrepGeoController)this.intFrame.getView().getController();
        this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
        bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        this.selected = controller.getSelection();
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
				frame.addToUndo((Command)this.clone());
			}// if 2
		}// if 1
		else
		{
			msg = "It's necessary to select frames.";
			frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(frame, msg,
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
		for (int j=0; j<nParts; j++)
		{
	    	// cria as coordenadas do v�rtice final da nova aresta 
	    	xEnd = lastV.getCoords().x + incX;
	    	yEnd = lastV.getCoords().y + incY;
	    	zEnd = lastV.getCoords().z + incZ;
	    	p3d = new IPoint3d(xEnd, yEnd, zEnd);
	    	
	    	// cria o novo v�rtice final
			OpEulerMVFS mvfs = new OpEulerMVFS(modelHE);
			newV = mvfs.makeVertex(p3d);	
			vertexAdded.add(newV);
			controller.add(newV);

			lastV = newV;
		}
		String msg = "[ " + this.nParts + " ] nodes was inserted over the bar."; 
		frame.getStatusBar().addText(msg);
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
    	
    	// remove a aresta selecionada;
    	edgesRemoved.add(edge);
    	controller.remove(edge);

    	// prepara o operador que cria novas arestas
    	OpEulerMEV mev = new OpEulerMEV(modelHE);
    	
    	lastV = vi;
    	
    	// cria as novas arestas
		for (int j=0; j<nParts; j++)
		{
	    	// cria as coordenadas do v�rtice final da nova aresta 
	    	xEnd = lastV.getCoords().x + incX;
	    	yEnd = lastV.getCoords().y + incY;
	    	zEnd = lastV.getCoords().z + incZ;
	    	p3d = new IPoint3d(xEnd, yEnd, zEnd);
	    	
			// Verifica se p3d j� representa um v�rtice
			p = InquiryView.getPointTransformed(intFrame.getView(), p3d);
			obj = (Object)controller.getRepresents(p);
			newV = this.getObjectAtPoint(obj, p3d);
	    	
			// adiciona a aresta no modelo.
			newEdge = mev.makeEdge(lastV, newV);
			edgesAdded.add(newEdge);
			controller.add(newEdge);
			lastV = newV;
		}
		String msg = "The bar was divided into [ " + this.nParts + " ] segments."; 
		frame.getStatusBar().addText(msg);		
		
    }
    
//  ****************************************************************************
    
    /** Verify the kind of object that are under the 3d point. */
    private Vertex getObjectAtPoint(Object obj, IPoint3d pt)
    {
    	Vertex v = null;
    	
    	// Verifica se o ponto (pt) � um objeto do tipo Vertex.
    	if ((obj != null) && (obj instanceof Vertex))
    	{
			v = (Vertex)obj;
			String msg = "The exist node " + InquiryView.getCoordsStr(v, bundle) + " was used."; 
			frame.getStatusBar().addText(msg);
    	}

    	// Caso n�o seja, cria um novo v�rtice com as coordenadas de pt.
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
    	    	
		// remove os v�rtices e as aresta criadas durante a divis�o.
    	if (vertexAdded.size() != 0)
    	{
    		// remove os v�rtices que foram criados para as novas arestas.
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
		frame.getStatusBar().addText(msg);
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
}
