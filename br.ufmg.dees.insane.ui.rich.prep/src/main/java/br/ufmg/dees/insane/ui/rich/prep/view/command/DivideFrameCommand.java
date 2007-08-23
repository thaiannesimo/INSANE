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
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.eulerOperators.OpEulerMEV;
import br.ufmg.dees.insane.model.geo.eulerOperators.OpEulerMVFS;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgePrepModel;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.prep.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.DivideFrameDialog;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.Curve;

/** This command is used to divide a frame.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 07/03/2007
 * @version 20/08/2007
 */
public class DivideFrameCommand implements Command, Cloneable {
	
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private GeoPrepController controller;
    private ArrayList<Object> selected = new ArrayList<Object>();
    private ArrayList<Vertex> vertexAdded;
    private ArrayList<Edge> edgesAdded;
    private ArrayList<Edge> edgesRemoved;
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
        this.controller = (GeoPrepController)this.intFrame.getView().getController();
        this.modelHE = (this.intFrame.getModel()).getDataStructure();
        this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        this.selected = controller.getSelection();
        this.vertexAdded = new ArrayList<Vertex>();
        this.edgesAdded = new ArrayList<Edge>();
        this.edgesRemoved = new ArrayList<Edge>();
     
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
				controller.getModel().update();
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
		controller.compose();
		controller.renumElements();
		String msg = "[ " + this.nParts + " ] nodes was inserted over the bar."; 
		frame.getStatusBar().addText(msg);
    }        
    
//  ****************************************************************************
    
    /** Divides a edge in nParts and creates new edges.*/
    private void divideAndBreak(Edge edge)
    {
    	// prepara o operador que cria os novos v�rtices e as novas arestas
    	OpEulerMEV opMEV = new OpEulerMEV(modelHE);
    	OpEulerMVFS opMVFS = new OpEulerMVFS(modelHE);
    	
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
    	
    	// remove a aresta selecionada;
    	edgesRemoved.add(edge);
    	controller.remove(edge);

    	lastV = vi;
    	
    	// cria as novas arestas
		for (int j=0; j<nParts-1; j++)
		{
	    	// cria as coordenadas do v�rtice final da nova aresta 
	    	xEnd = lastV.getCoords().x + incX;
	    	yEnd = lastV.getCoords().y + incY;
	    	zEnd = lastV.getCoords().z + incZ;
	    	p3d = new IPoint3d(xEnd, yEnd, zEnd);
	    	newV = opMVFS.makeVertex(p3d);
	    	
	    	if (opMVFS.isNewVertex()) { vertexAdded.add(newV); }

			// adiciona a aresta no modelo.
			newEdge = opMEV.makeEdge(lastV, newV);
			edgesAdded.add(newEdge);
			
			lastV = newV;
		}
		// cria a �ltima aresta
		newEdge = opMEV.makeEdge(lastV, vf);
		edgesAdded.add(newEdge);
		
		controller.compose();
		controller.renumElements();
		String msg = "The bar was divided into [ " + this.nParts + " ] segments."; 
		frame.getStatusBar().addText(msg);		
		
    }
    
//  ****************************************************************************     
    
    /** Divides a curve edge in nParts and creates new edges.*/
    private void divideAndBreakCurve(Edge edge, Curve cv)
    { 
    	cv.setNParts(this.nParts);

    	OpEulerMEV opMEV = new OpEulerMEV(modelHE);
    	OpEulerMVFS opMVFS = new OpEulerMVFS(modelHE);

    	ArrayList<Vertex> vertexList = new ArrayList<Vertex>();

    	for (int i=0; i<cv.getDiscrete().length; i++)
    	{ 
    		Vertex newV = opMVFS.makeVertex(cv.getDiscrete()[i]);
    		if (opMVFS.isNewVertex()) { vertexAdded.add(newV); } 
    		vertexList.add(newV);	
    	}

    	for (int i=0; i<vertexList.size()-1; i++)
    	{
    		Vertex v1 = vertexList.get(i);
    		Vertex v2 = vertexList.get(i+1);
    		newEdge = opMEV.makeEdge(v1, v2);
    		edgesAdded.add(newEdge);
    	}
    	if (cv instanceof Circle)
    	{
			Vertex v1 = vertexList.get(vertexList.size()-1);
			Vertex v2 = vertexList.get(0);
			newEdge = opMEV.makeEdge(v1, v2);
			edgesAdded.add(newEdge);
    	}
    		
        // remove a aresta selecionada;
        edgesRemoved.add(edge);
        controller.remove(edge);

        controller.compose();
        controller.renumElements();
    }
    
//  ****************************************************************************     
    
    /** Divides a curve edge in nParts and creates new edges.*/
    private void divideOnlyCurve(Edge edge, Curve cv)
    { 
    	cv.setNParts(this.nParts);

    	OpEulerMVFS opMVFS = new OpEulerMVFS(modelHE);

    	for (int i=0; i<cv.getDiscrete().length; i++)
    	{ 
    		Vertex newV = opMVFS.makeVertex(cv.getDiscrete()[i]);
    		if (opMVFS.isNewVertex()) { vertexAdded.add(newV); } 	
    	}
    	controller.compose();
    	controller.renumElements();
    }    
     
//  ****************************************************************************
	
    /** Remake the old edge. */
    public void undo()
    {    	
    	Edge edge;
    	PlanarSubdivision plnSub = modelHE.getPlanarSubdivision();
    	OpEulerMEV opMEV = new OpEulerMEV(modelHE);
    	
    	// remove os v�rtices que foram criados para as novas arestas.
    	for (int m=0; m<vertexAdded.size(); m++)
    	{ controller.remove(vertexAdded.get(m)); }

    	// remove as arestas que foram adicionadas.
    	for (int n=0; n<edgesAdded.size(); n++)
    	{ controller.remove(edgesAdded.get(n)); }

    	// recompoe as arestas originais
    	for (int p=0; p<edgesRemoved.size(); p++)
		{
			edge = edgesRemoved.get(p);
			if (!plnSub.getEdgeList().contains(edge)) { opMEV.addEdge(edge); }
		}
    	
		// renumera os elementos
		controller.compose();
		controller.renumElements();
		controller.getModel().update();
    }
	
//  ****************************************************************************
	
    /** The redo method. */
    public void redo()
    {
    	PlanarSubdivision plnSub = modelHE.getPlanarSubdivision();
    	OpEulerMEV opMEV = new OpEulerMEV(modelHE);
    	OpEulerMVFS opMVFS = new OpEulerMVFS(modelHE);
    	Vertex vert;
    	Edge edge;
    	
    	// adiciona os novos v�rtices
    	for (int m=0; m<vertexAdded.size(); m++)
    	{
    		vert = vertexAdded.get(m);
    		if (!plnSub.getVertexList().contains(vert)) { opMVFS.addVertex(vert); }
    	}

    	// adiciona as arestas que foram removidas.
    	for (int n=0; n<edgesAdded.size(); n++)
    	{
    		edge = edgesAdded.get(n);
    		if (!plnSub.getEdgeList().contains(edge)) { opMEV.addEdge(edge); }
    	}

    	
    	// remove as arestas originais
    	for (int p=0; p<edgesRemoved.size(); p++)
		{
			edge = edgesRemoved.get(p);
			controller.remove(edge);
		}
    	
    	
		// renumera os elementos
		controller.compose();
		controller.renumElements();
		controller.getModel().update();
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
	@Override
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
