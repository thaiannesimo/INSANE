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
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepControllerHE;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 07/05/2007
 * @version 14/05/2007
 */
public class SelectWindowCommand implements Command {
    
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private PrepControllerHE controller;
    private DrawingArea da;
    private ArrayList<Draw> pointsDrawList;
    private ArrayList<Draw> linesDrawList;
    private ArrayList<Object> selection;
	private Rectangle2D rec2d;
    private int clicks = 0;
	private Point2D pW1, pW2;
    
//  *****************************************************************************
    
    /** This constructor receives an internal frame. */
    public SelectWindowCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.da = this.intFrame.getView().getDrawingArea();
    	this.controller = (PrepControllerHE)this.intFrame.getView().getController();
    }
	
//  ****************************************************************************
    
	public void execute()
    {
    	this.selection = this.controller.getSelection();
    	this.pointsDrawList = this.controller.getPointsDraw();
    	this.linesDrawList = this.controller.getLinesDraw();
    	clicks++;
    	Point2D p2d = new Point2D.Double();
    	p2d = da.getWorldPoint();

    	if (clicks == 1)
    	{
        	pW1 = p2d;
            PreviewZoomCommand pz = new PreviewZoomCommand(intFrame);
            pz.setInitialPoint(intFrame.getView().getDrawingArea().getViewPoint());
    		da.setMovedCommand(pz);
    		da.setRepainting(true);
    		frame.getStatusBar().addText("Other corner...");
    	}
    	if (clicks == 2)
    	{
        	pW2 = p2d;   
        	da.setMovedCommand(null);
        	da.setRepainting(false);
        	da.setShape(null);
        	rec2d = new Rectangle2D.Double(Math.min(pW1.getX(), pW2.getX()),
    				Math.min(pW1.getY(), pW2.getY()),
    				Math.max(pW1.getX(), pW2.getX()),
    				Math.max(pW1.getY(), pW2.getY())
    				);

        	this.selectObjects();
        	frame.getStatusBar().addText("First corner...");
        	clicks = 0;
    	}
    }
    
//  ****************************************************************************
    
    private void selectObjects()
    {
    	Point2D p2d;
    	Point p1, p2;
    	int cont = 0;
    	Draw draw;
    	Vertex vert;
    	Edge edge;
    	Line2D ln2d;

    	// verifica os vértices dentro da janela.
        ArrayList<Point> pointsList = new ArrayList<Point>(); 
    	
    	ListIterator itrP = pointsDrawList.listIterator();
    	while (itrP.hasNext())
    	{
    		draw = (Draw)itrP.next();
    		vert = (Vertex)draw.getRepresents();
    		p1 = InquiryView.getPointTransformed(intFrame, vert.getCoords());
    		pointsList.add(p1);
    	}  
    		   	
    	for (int i=0; i<pointsList.size(); i++)
    	{
    		p2d = da.getWorldPoint(pointsList.get(i));
    		if (rec2d.contains(p2d.getX(), p2d.getY()))
    		{
    			draw = pointsDrawList.get(i);
    			draw.setSelected(true);
    			selection.add(draw.getRepresents());
    			cont++;
    		}
    	}    	
    	
    	
    	// verifica as arestas dentro da janela.
    	ArrayList<Line2D> lines2dList = new ArrayList<Line2D>();
    	ListIterator itrL = linesDrawList.listIterator();
    	while (itrL.hasNext())
    	{
    		draw = (Draw)itrL.next();
    		edge = (Edge)draw.getRepresents();
    		p1 = InquiryView.getPointTransformed(intFrame, edge.getVStart().getCoords());
    		p2 = InquiryView.getPointTransformed(intFrame, edge.getVEnd().getCoords());
    		ln2d = new Line2D.Double(da.getWorldPoint(p1), da.getWorldPoint(p2));
    		lines2dList.add(ln2d);
    	}
    	
    	for (int j=0; j<lines2dList.size(); j++)
    	{
    		if (rec2d.intersectsLine(lines2dList.get(j)) == true)	
    		{
    			draw = linesDrawList.get(j);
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
    		frame.getStatusBar().addText("\nThe line donï¿½t intersect any elements.");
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
