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
import java.awt.Rectangle;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.LineDraw;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepControllerHE;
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
	private Rectangle2D rec2d;
    private int clicks = 0;
	private Point pV1, pV2;
    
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
    	this.pointsDrawList = this.controller.getPointsDraw();
    	this.linesDrawList = this.controller.getLinesDraw();
    	clicks++;
    	Point pView = new Point();
    	pView = da.getViewPoint();

    	if (clicks == 1)
    	{
        	pV1 = pView;
            PreviewZoomCommand pz = new PreviewZoomCommand(intFrame);
            pz.setInitialPoint(intFrame.getView().getDrawingArea().getViewPoint());
    		da.setMovedCommand(pz);
    		da.setRepainting(true);
    		frame.getStatusBar().addText("Other corner...");
    	}
    	if (clicks == 2)
    	{
        	pV2 = pView;   
        	da.setMovedCommand(null);
        	da.setRepainting(false);
        	da.setShape(null);
        	rec2d = new Rectangle((int)Math.min(pV1.getX(), pV2.getX()),
        			(int)Math.min(pV1.getY(), pV2.getY()),
        			(int)Math.abs(pV1.getX()- pV2.getX()),
        			(int)Math.abs(pV1.getY()- pV2.getY())
    				);
        	this.selectObjects();
        	frame.getStatusBar().addText("First corner...");
        	clicks = 0;
    	}
    }
    
//  ****************************************************************************
    
    private void selectObjects()
    {
    	int cont = 0;
    	Draw draw;
    	Line2D ln2d;

    	ListIterator itrP = pointsDrawList.listIterator();
    	while (itrP.hasNext())
    	{
    		draw = (Draw)itrP.next();
    		if (rec2d.contains(draw.getLocation()))
    		{
    			draw.setSelected(true);
    			cont++;
    		}
    	}  
    	
    	// verifica as arestas dentro da janela.
    	ListIterator itrL = linesDrawList.listIterator();
    	while (itrL.hasNext())
    	{
    		draw = (Draw)itrL.next();
    		ln2d = new Line2D.Double(new Point2D.Double(((LineDraw)draw).getX1(),((LineDraw)draw).getY1()),
    				new Point2D.Double(((LineDraw)draw).getX2(),((LineDraw)draw).getY2()));
    		if (rec2d.intersectsLine(ln2d) == true)	
    		{
    			draw.setSelected(true);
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
