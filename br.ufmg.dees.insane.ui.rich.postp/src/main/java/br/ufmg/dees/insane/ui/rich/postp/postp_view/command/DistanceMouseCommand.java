/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
* 
* This program is free software; you can redistribute it and/or
* modify it under the terms of the GNU General Public License
* as published by the Free Software Foundation; either version 2
* of the License, or any later version.
* 
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU General Public License for more details.
* 
* You should have received a copy of the GNU General Public License
* along with this program; if not, write to the Free Software
* Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
*/
package br.ufmg.dees.insane.ui.rich.postp.postp_view.command;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.postp_controller.PostpController;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * A command to add lines, or just the initial or final point of a line,
 * using the mouse to enter data (the coords of the points).
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 15/02/2007
 * @version 15/05/2007
 * 
 */
public class DistanceMouseCommand implements Command, Cloneable {
    
    private InternalInterfacePostp intFrame;
    private InsaneInterface frame;
    private PostpController controller;
    private DrawingArea da;
    private int clicks = 0;
    private IPoint3d last, p3d;
    private Point pView;
    
//*****************************************************************************
	
    /** Constructor method */
    public DistanceMouseCommand(InternalInterfacePostp parent)
    { 
        this.intFrame = parent;
    }
    
//*****************************************************************************
    
	/** Calc the distance between tuo points */
    
    public void execute()
    {
    	this.frame = (InsaneInterface)intFrame.getOwner();
        this.controller = (PostpController)this.intFrame.getView().getController();
        this.da = this.intFrame.getView().getDrawingArea(); 
    	
        // remove as marcas de sele��o
    	controller.unSelectAll();
    	
    	// contador de cliques do mouse
        clicks++;
        
        // captura um ponto da �rea de desenho
        this.getPoint();

        
        // define o ponto inicial
        if (clicks % 2 != 0)
        {
    		last = p3d;
            PreviewLineCommand pl = new PreviewLineCommand(intFrame);
            pl.setInitialPoint(pView);
			da.setMovedCommand(pl);
            da.setRepainting(true);
        	frame.getStatusBar().addText("Distance >> Especify the second point: ");
        }
        // define o ponto final
        else
        {
			if(p3d.getX()!=last.getX() || p3d.getY()!=last.getY() || p3d.getZ()!=last.getZ() )
			{
				da.setMovedCommand(null);
				da.setRepainting(false);
				da.setShape(null);
				
				double tv = last.y-p3d.y;
				double th = last.x-p3d.x;
				
				System.out.println("v = "+tv+" h = "+th);
				
				Rectangle2D.Double ret = intFrame.getView().getViewState().getLimits();
				intFrame.getView().getViewState().setLimits(new Rectangle2D.Double(ret.getX()+th,ret.getY()+tv,ret.getWidth()+th,ret.getHeight()+tv));
				intFrame.getView().getDrawingArea().setZoom(new Rectangle2D.Double(ret.getX()+th,ret.getY()+tv,ret.getWidth()+th,ret.getHeight()+tv));
				intFrame.getView().getDrawingArea().repaint();
				
			}
			else
			{
				frame.getStatusBar().addText("The point must be diferent...");
				clicks--;
			}
			
			
		}// else
    }// execute

//  ****************************************************************************  
    
    /** Gets a point of the view and verify if it's a vertex.
     *  If it's not, makes a new vertex with the points coordinates.
     */ 
    private void getPoint()
    {
    	pView = da.getViewPoint();
    	Point2D vStart = da.getWorldPoint(pView);
    	if (vStart != null)
    	{
    		p3d = new IPoint3d(vStart);
    	}
    	else
    	{
    		p3d = new IPoint3d(da.getWorldPoint(pView));
    	}
    }
    
//  ****************************************************************************
    
    
    
//  ****************************************************************************    
	
    /**
     * Impossible to undo - Not implemented.
     */
    public void undo() {
    }
    
//  ****************************************************************************
	
    /**
     * Impossible to redo - Not implemented.
     */
    public void redo() {
    }
    
//  ****************************************************************************
}

