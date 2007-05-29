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
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepControllerHE;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 07/05/2007
 * @version 14/05/2007
 */
public class SelectLineCommand implements Command {
    
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private PrepControllerHE controller;
    private DrawingArea da;
    private ArrayList<Draw> linesDrawList;
    private ArrayList<Object> selection;
	private Line2D.Double ln2d, ln2d_temp;
    private int clicks = 0;
	private Point2D lnP1, lnP2;
    
//  *****************************************************************************
    
    /** This constructor receives an internal frame. */
    public SelectLineCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.da = this.intFrame.getView().getDrawingArea();
    	this.controller = (PrepControllerHE)this.intFrame.getView().getController();
    	this.selection = this.controller.getSelection();
    	this.linesDrawList = this.controller.getLinesDraw();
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
    		frame.getStatusBar().addText("Especify the second point: ");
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
        	frame.getStatusBar().addText("\nEspecify the first point: ");
        	clicks = 0;
    	}
    }
    
//  ****************************************************************************
    
    private void selectObjects()
    {
    	Point p1, p2;
    	int cont = 0;
    	Draw draw;
    	Edge edge;

    	ArrayList<Line2D> lines2dList = new ArrayList<Line2D>();
    	
    	ListIterator itr = linesDrawList.listIterator();
    	while (itr.hasNext())
    	{
    		draw = (Draw)itr.next();
    		edge = (Edge)draw.getRepresents();
    		p1 = InquiryView.getPointTransformed(intFrame, edge.getVStart().getCoords());
    		p2 = InquiryView.getPointTransformed(intFrame, edge.getVEnd().getCoords());
    		ln2d = new Line2D.Double(da.getWorldPoint(p1), da.getWorldPoint(p2));
    		lines2dList.add(ln2d);
    	}
    	for (int i=0; i<lines2dList.size(); i++)
    	{
    		if (ln2d_temp.intersectsLine(lines2dList.get(i)))
    		{
    			draw = linesDrawList.get(i);
    			draw.setSelected(true);
    			selection.add(draw.getRepresents());
    			cont++;
    		}
    	}
    	if (cont > 0)
    	{
    		frame.getStatusBar().addText("\n" + cont + " objects was selected.");
    	}
    	else
    	{
    		frame.getStatusBar().addText("\nThe line don�t intersect any elements.");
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
