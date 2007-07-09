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
package br.ufmg.dees.insane.ui.rich.prep.view.command;

import java.awt.Point;
import java.awt.Toolkit;
import java.awt.geom.Ellipse2D;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/**
 * @author Ferreira Reginaldo & Pitangueira, Roque
 * @since 04/07/2007
 * @version 04/07/2007
 */
public class PreviewCircleCommand implements Command {
    
    private InternalInterfacePrep intFrame;
    private DrawingArea da;
    private Point cen, fin;
 
    
//  ****************************************************************************
	
    /**
     * Creates new PreviewLineCommand and gets the
     * DrawingArea from parent.
     *
     * @param   parent The parent JInternalFrame
     * @see   InsaneInternalInterface#getDrawing
     */
    public PreviewCircleCommand(InternalInterfacePrep parent) {
        this.intFrame = parent;
        this.da = this.intFrame.getView().getDrawingArea();
    }
    
//  ****************************************************************************
	
    /**
     * Gets the DrawingArea current view point and sets
     * its Shape as a line from the initial set point to this one.
     */
    public void execute() {
        try
        {
            fin = da.getViewPoint();
        	
            double w, h;
            if ( fin.getX() != cen.getX())
            {
            	w = Math.abs( ( fin.getX() - this.cen.getX() ) ) * 2;
            	h = w;
            }
            else
            {
            	h = Math.abs( ( fin.getY() - this.cen.getY() ) ) * 2;
            	w = h;
            }
        	double x = this.cen.getX() - w/2;
        	double y = this.cen.getY() - h/2;
  
            da.setShape(new Ellipse2D.Double(x,y,w,h));
        }
        catch (NullPointerException e)
        {
            Toolkit.getDefaultToolkit().beep();
            System.out.print(e.toString());
            JOptionPane.showMessageDialog(intFrame, e.toString(), "ERROR Message", JOptionPane.ERROR_MESSAGE);
        }
    }
    
//  ****************************************************************************
	
    /**
     * Sets the initial point to the preview line.
     *
     * @param po The desired point
     * @see java.awt.Point
     */
    public void setCenterPoint(Point pc)
    {
        cen = pc;
    }
    
//  ****************************************************************************
	
    /**
     * Impossible to undo - not implemented.
     */
    public void undo() {}
    
//  ****************************************************************************
	
    /**
     * Impossible to redo - not implemented.
     */
    public void redo() {}
    
//  ****************************************************************************
}

