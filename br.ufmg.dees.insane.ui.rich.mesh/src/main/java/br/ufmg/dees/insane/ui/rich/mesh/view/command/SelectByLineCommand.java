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

package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import java.awt.Point;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.PreviewLineCommand;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.prep.mesh.element.MeshElement;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 07/05/2007
 * @version 27/08/2007
 */
public class SelectByLineCommand implements Command {
    
    private InternalInterfaceMesh intFrame;
    private InsaneInterface frame;
    private MeshPrepController controller;
    private DrawingArea da;
    private ArrayList<Draw> linesDrawList;
    private ArrayList<Draw> arcDrawList, quadDrawList, cubicDrawList;
    private ArrayList<Object> selection;
	private Line2D.Double ln2d, ln2d_temp;
    private int clicks = 0;
	private Point2D lnP1, lnP2;
	private ResourceBundle bundle;
	private int cont;
    
//  *****************************************************************************
    
    /** This constructor receives an internal frame. */
    public SelectByLineCommand(InternalInterfaceMesh parent)
    {
        this.intFrame = parent;
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.da = this.intFrame.getView().getDrawingArea();
    	this.controller = (MeshPrepController)this.intFrame.getView().getController();
    	this.selection = this.controller.getSelection();
    	
		if (intFrame.getController().getMeshModel().getElementsList().isEmpty())
		{
	    	this.linesDrawList = this.controller.getLinesDraw();
	    	this.quadDrawList  = this.controller.getQuadsDraw();
	    	this.cubicDrawList = this.controller.getCubicsDraw();
	    	this.arcDrawList   = this.controller.getArcDraw();
		}
		else
		{
	    	this.linesDrawList = this.controller.getLinesDraw();
	    	this.quadDrawList  = new ArrayList<Draw>();
	    	this.cubicDrawList = new ArrayList<Draw>();
	    	this.arcDrawList   = new ArrayList<Draw>();
		}

    	this.cont = 0;
    	bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    }
	
//  ****************************************************************************
    
    public void execute()
    {
    	clicks++;

    	if (clicks == 1)
    	{
    		IPoint3d p3d = new IPoint3d(da.getWorldPoint());
    		lnP1 = new Point2D.Double(p3d.x, p3d.y);

    		PreviewLineCommand pl = new PreviewLineCommand(intFrame);
    		pl.setInitialPoint(da.getViewPoint());
    		da.setMovedCommand(pl);
    		da.setRepainting(true);
    		frame.getStatusBar().addText(bundle.getString("cmdSelect_msg3"));
    	}
    	if (clicks == 2)
    	{
    		IPoint3d p3d = new IPoint3d(da.getWorldPoint());
    		lnP2 = new Point2D.Double(p3d.x, p3d.y);
    		ln2d_temp = new Line2D.Double(lnP1,lnP2);
    		
			da.setMovedCommand(null);
			da.setRepainting(false);
			da.setShape(null);
			
        	this.selectObjects();
        	frame.getStatusBar().addText(bundle.getString("cmdSelect_msg1"));
        	frame.getStatusBar().addText(bundle.getString("cmdSelect_msg2"));
        	clicks = 0;
    	}
    }
    
//  ****************************************************************************
    
    private void selectObjects()
    {
    	PrepViewState state = (PrepViewState)intFrame.getView().getViewState();
    	
    	if (state.getEdgeVisualizable().isSelectable())
    	{
    		ListIterator<Draw> itr;

    		itr = linesDrawList.listIterator();
    		while (itr.hasNext()) { verifyDraw(itr.next()); } 
    		
    		itr = arcDrawList.listIterator();
    		while (itr.hasNext()) { verifyDraw(itr.next()); } 
    		
    		itr = quadDrawList.listIterator();
    		while (itr.hasNext()) { verifyDraw(itr.next()); }   
    		
    		itr = cubicDrawList.listIterator();
    		while (itr.hasNext()) { verifyDraw(itr.next()); } 
    		
    	}
    	if (cont > 0) 
    		{ frame.getStatusBar().addText(cont + bundle.getString("cmdSelect_msg4")); }
    	else
    		{ frame.getStatusBar().addText(bundle.getString("cmdSelect_msg5")); }
    }
    
//  ****************************************************************************
    
    // Verify if the line intercepts the draw.
    private void verifyDraw(Draw draw)
    {
    	int index;
    	
    	if (controller.getMeshModel().getElementsList().isEmpty())
    	{
    		Edge edge = (Edge)draw.getRepresents();
    		Point p1 = InquiryView.getPointTransformed(intFrame.getView(), edge.getVStart().getCoords());
    		Point p2 = InquiryView.getPointTransformed(intFrame.getView(), edge.getVEnd().getCoords());
    		ln2d = new Line2D.Double(da.getWorldPoint(p1), da.getWorldPoint(p2));
    	}
    	else
    	{
    		MeshElement elem = (MeshElement)draw.getRepresents();
    		Point p1 = InquiryView.getPointTransformed(intFrame.getView(), elem.getNode(0).getPoint());
    		Point p2 = InquiryView.getPointTransformed(intFrame.getView(), elem.getNode(1).getPoint());
    		ln2d = new Line2D.Double(da.getWorldPoint(p1), da.getWorldPoint(p2));
    	}


		if (ln2d_temp.intersectsLine(ln2d) == true)	
		{
			if (draw.isSelected())
			{ 
		        draw.setSelected(false);
		        index = selection.indexOf(draw.getRepresents());
		        selection.remove(index);
			}
			else
			{ 
		        draw.setSelected(true);
		        selection.add(draw.getRepresents());
			}
			cont++;
		}
    }

//  ****************************************************************************
	
    /**
     * Impossible to undo - not implemented.
     */
    public void undo() {}
    
//*****************************************************************************
	
    /**
     * Impossible to redo - not implemented.
     */
    public void redo() {}
    

//  ****************************************************************************
}  // end of this class
