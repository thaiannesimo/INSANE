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

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.MoveNodeOrFrameDialog;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/**
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 02/03/2007
 * @version 15/05/2007
 */

public class MoveFramesCommand implements Command, Cloneable {
	
	private InternalInterfacePrep intFrame;
	private InsaneInterface frame;
    private PrepGeoController controller;
    private ArrayList selected = new ArrayList();
    private double deltaX, deltaY, deltaZ;
    //private ResourceBundle bundle;
    private ArrayList<Vertex> vertexList;
    private ArrayList<Edge> edgeList;
    //private HalfEdgePrepModel modelHE;
    
//  ****************************************************************************
	
    /** The default constructor */
    public MoveFramesCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;   
    } 
    
//  ****************************************************************************
	
    /** Moves the selected edges. */
    public void execute()
    {
    	String msg1 = "";
    	Object obj;
    	this.frame = (InsaneInterface)intFrame.getOwner();
        this.controller = (PrepGeoController)this.intFrame.getView().getController();
        //bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        //this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
        this.selected = controller.getSelection();
        this.vertexList = new ArrayList<Vertex>();
        this.edgeList = new ArrayList<Edge>();

    	if (!selected.isEmpty())
    	{	
    		MoveNodeOrFrameDialog dlg = new MoveNodeOrFrameDialog("Move Frame", intFrame);
    		if (dlg.getOptionButton() == 0 )
    		{
    			this.deltaX  = dlg.getDeltaX();
    			this.deltaY  = dlg.getDeltaY();
    			this.deltaZ  = dlg.getDeltaZ();
    			msg1 = "Moving Frames:  dx = " + deltaX + "  | dy = " + deltaY + "  | dz = " + deltaZ;
    			frame.getStatusBar().addText(msg1);
    		
    			// guarda os v�rtices selecionados em uma lista.
    			for (int i=0; i<selected.size(); i++)
    			{
    				obj = (Object)selected.get(i);
    				if (obj instanceof Edge)
    				{
    					this.moveEdge((Edge)obj);
    				}
    			}
    			this.selected.clear();
    		}// if 2
    	}// if 1
    	else
    	{
    		msg1 = "First, is necessary to select any edges.";
    		frame.getStatusBar().addText(msg1);
			JOptionPane.showMessageDialog(frame, msg1,
					"Alert Message", JOptionPane.INFORMATION_MESSAGE);
    	}
    	
		// atualiza o modelo
		controller.compose();
		controller.getModel().update();
		frame.addToUndo((Command)this.clone());
    }
    
//  ****************************************************************************
    
    private void moveEdge(Edge edge)
    {
    	if (!edgeList.contains(edge)) { edgeList.add(edge); }
    	
		IPoint3d p1 = null;
		IPoint3d p2 = null;
		Vertex v1 = edge.getVStart();
		Vertex v2 = edge.getVEnd();
			
		if (!vertexList.contains(v1))
		{ 
			vertexList.add(v1);
			p1 = this.changePointCoords(v1.getCoords());
			v1.setCoords(p1);
			
//			v = controller.searchVertex(p1);
//			if (v != null)
//			   { v1 = v; }
//			else
//			   { v1.setCoords(p1); }

		}
		if (!vertexList.contains(v2)) 
		{ 
			vertexList.add(v2); 
			p2 = this.changePointCoords(v2.getCoords());
			v2.setCoords(p2);
			
//			v = controller.searchVertex(p2);
//			if (v != null)
//			   { v2 = v; }
//			else
//			   { v2.setCoords(p2); }
		}
			
		// atualiza a aresta
		edge.setVStart(v1);
		edge.setVEnd(v2);

		// verifica se a aresta contem 
		if (edge.getShapeCurve() instanceof QuadraticCurve)
		{
			QuadraticCurve quadCurve = (QuadraticCurve)edge.getShapeCurve();
			IPoint3d ctrl1n = this.changePointCoords(quadCurve.getControlPoint());
			Curve newCurve = new QuadraticCurve(edge.getVStart().getCoords(), ctrl1n, edge.getVEnd().getCoords());
			edge.setShapeCurve(newCurve);
		}
		else if (edge.getShapeCurve() instanceof CubicCurve)
		{
			CubicCurve cubCurve = (CubicCurve)edge.getShapeCurve();
			IPoint3d ctrl1n = this.changePointCoords(cubCurve.getControlPoint1());
			IPoint3d ctrl2n = this.changePointCoords(cubCurve.getControlPoint2());
			Curve newCurve = new CubicCurve(edge.getVStart().getCoords(), ctrl1n, ctrl2n, edge.getVEnd().getCoords());
			edge.setShapeCurve(newCurve);
		}
    	
    }    

//  ****************************************************************************

    /** The frames will be moved back to the original position. */
    public void undo()
    {
    	String msg = "";

    	deltaX = deltaX * -1;
    	deltaY = deltaY * -1;
    	deltaZ = deltaZ * -1;
    	
    	this.vertexList = new ArrayList<Vertex>();
		
		for (int i=0; i<edgeList.size(); i++)
		{
			this.moveEdge(edgeList.get(i));
		}
		controller.compose();
		controller.getModel().update();
		msg = "[Undo] The frames came back to the original position.";
		frame.getStatusBar().addText(msg);
    }

	
//  ****************************************************************************
	
    /** The redo method. */
    public void redo()
    {
    	this.vertexList = new ArrayList<Vertex>();
		
		for (int i=0; i<edgeList.size(); i++)
		{
			this.moveEdge(edgeList.get(i));
		}
		controller.compose();
		controller.getModel().update();
    }
    
    
//  ****************************************************************************
    
    /** Change the coords of the point by the increments at X, Y and Z. */
    private IPoint3d changePointCoords(IPoint3d p3d)
    {
    	IPoint3d pChanged = new IPoint3d(p3d.x + deltaX, p3d.y + deltaY, p3d.z + deltaZ);
    	return pChanged;
    }
    
    
//  ****************************************************************************    
    
    /** Clone this command. */
    @SuppressWarnings("unchecked")
	public Object clone() {
        try {
        	MoveFramesCommand cmd = (MoveFramesCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
    
//	****************************************************************************  
}
