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

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.command.auxiliar.ArcTools;

/**
 * @author Ferreira Reginaldo & Pitangueira, Roque
 * @since 04/07/2007
 * @version 07/07/2007
 */
public class PreviewArcCommand implements Command {
    
    private InternalInterfacePrep intFrame;
    private DrawingArea da;
    private Point center, start, end, aux;
 
    
//  ****************************************************************************
	
    /**
     * Creates new PreviewLineCommand and gets the
     * DrawingArea from parent.
     *
     * @param   parent The parent JInternalFrame
     * @see   InsaneInternalInterface#getDrawing
     */
    public PreviewArcCommand(InternalInterfacePrep parent) {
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
            end = da.getViewPoint();
            da.setShape(ArcTools.getPreviousArcShape(center, start, end, aux)); 
        }
        catch (NullPointerException e)
        {
            Toolkit.getDefaultToolkit().beep();
            System.out.print(e.toString());
            JOptionPane.showMessageDialog(intFrame, e.toString(), "ERROR Message", JOptionPane.ERROR_MESSAGE);
        }
    }
    
//  ****************************************************************************
	
    /** Sets the arc center point. */
    public void setCenterPoint(Point c)
    {
    	this.center = c;
    }
    
//  ****************************************************************************
	
    /** Sets the arc start point. */
    public void setStartPoint(Point s)
    {
        this.start = s;
    }
    
//  ****************************************************************************
	
    /** Sets the arc start point. */
    public void setAuxPoint(Point aux)
    {
        this.aux = aux;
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
