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
import br.ufmg.dees.insane.ui.rich.prep.view.command.auxiliar.CurveTools;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.MoveNodeOrFrameDialog;
import br.ufmg.dees.insane.util.IPoint3d;

/** This command is used to move the selected vertex.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 02/03/2007
 * @version 09/08/2007
 */

public class MoveNodesCommand implements Command, Cloneable {
	
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private PrepGeoController controller;
    private ArrayList<Object> selected = new ArrayList<Object>();
    ArrayList<Vertex> vertexMoved = new ArrayList<Vertex>();
    private double dx, dy, dz;
    private ResourceBundle bundle;
	private ArrayList<Edge> curveList, oldCurveList;
    
//  ****************************************************************************
	
    /** The default constructor */
    public MoveNodesCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;   
    } 
    
//  ****************************************************************************
	
    /** Moves the selected nodes. */
    public void execute()
    {
    	String msg1 = "";
    	Object obj;
    	this.frame = (InsaneInterface)intFrame.getOwner();
        this.controller = (PrepGeoController)this.intFrame.getView().getController();
        bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        this.selected = controller.getSelection();
        this.vertexMoved.clear();
        this.curveList = new ArrayList<Edge>();
        this.oldCurveList = new ArrayList<Edge>();
                		
    	if (!selected.isEmpty())
    	{	
    		MoveNodeOrFrameDialog dlg = 
    			new MoveNodeOrFrameDialog( bundle.getString("cmdMove_msg5"), intFrame);
    		
    		if (dlg.getOptionButton() == 0 )
    		{
    			this.dx  = dlg.getDeltaX();
    			this.dy  = dlg.getDeltaY();
    			this.dz  = dlg.getDeltaZ();
    			msg1 = bundle.getString("cmdMove_msg4") + " dx = " + dx + "  | dy = " + dy + "  | dz = " + dz;
    			frame.getStatusBar().addText(msg1);
    		
    			for (int i=0; i<selected.size(); i++)
    			{
    				obj = (Object)selected.get(i);
    				if (obj instanceof Vertex)
    					this.moveVertex((Vertex)obj);
    			}
    			controller.getModel().update();
    			frame.addToUndo((Command)this.clone());
    			selected.clear();
    		}// if 2
    	}// if 1
    	else
    	{
    		msg1 = bundle.getString("cmdSelect_msg18");
    		frame.getStatusBar().addText(msg1);
			JOptionPane.showMessageDialog(frame, msg1, 
			 bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
    	}
    
    }
    
//  ****************************************************************************
    
    /** Move each vertex to the new position. */
    private void moveVertex(Vertex v)
    {
    	IPoint3d pIni, pNew;
    	Point pView;
    	Object obj;
    	String msg = "";

    	pIni = v.getCoords();
    	pNew = this.changePointCoords(pIni);
    	
    	// verifica se j� existe um v�rtice naquela posi��o
    	pView = InquiryView.getPointTransformed(intFrame.getView(), pNew);
		obj = (Object)controller.getRepresents(pView);
		if ((obj == null) || (obj instanceof Edge))
		{
			this.filterCurves(v);
	    	v.setCoords(pNew);
	    	vertexMoved.add(v);
	    	if (!curveList.isEmpty()) { CurveTools.updateCurveEdges(curveList, v, dx, dy); }
		}
		else
		{
			Vertex vExist = (Vertex)obj;
			Toolkit.getDefaultToolkit().beep();
			msg = bundle.getString("cmdMove_msg1") + InquiryView.getVertexInfo(v, bundle) +
			       bundle.getString("cmdMove_msg2") + InquiryView.getVertexInfo(vExist, bundle);
			frame.getStatusBar().addText(msg);
		}
    }    	
    
    
//  ****************************************************************************
	
	/** Filters the edges that share a vertex and represents a curve. */
	public void filterCurves(Vertex v)
	{
		HalfEdgePrepModel modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
		curveList = modelHE.getCurveListAtVertex(v);
		if (!curveList.isEmpty())
			{ oldCurveList = CurveTools.makeCopyOfTheCurves(curveList); }
	}  

//  ****************************************************************************

    /** The vertex will be moved back to the original position. */
    public void undo()
    {
    	Vertex v;
    	IPoint3d pIni, pNew;
    	
    	dx = dx * -1;
    	dy = dy * -1;
    	dz = dz * -1;
    	
		for (int j=0; j<vertexMoved.size(); j++)
		{
			v = (vertexMoved.get(j));
	    	pIni = v.getCoords();
	    	pNew = this.changePointCoords(pIni);
	    	v.setCoords(pNew);			
		}
		
    	if (!curveList.isEmpty())
    		{ CurveTools.remakeOriginalCurves(curveList, oldCurveList); }
		
    	controller.getModel().update();	
		frame.getStatusBar().addText(bundle.getString("cmdMove_msg3"));
    }

    
//  ****************************************************************************
	
    /** Impossible to redo - not implemented. */
    public void redo()
    {
    	frame.nothingToUndo();
    }    
    
//  ****************************************************************************
    
    /** Change the coords of the point by the increments at X, Y and Z. */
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
        	MoveNodesCommand cmd = (MoveNodesCommand)super.clone();
            cmd.vertexMoved = (ArrayList)vertexMoved.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }    
    
//	****************************************************************************  
}
