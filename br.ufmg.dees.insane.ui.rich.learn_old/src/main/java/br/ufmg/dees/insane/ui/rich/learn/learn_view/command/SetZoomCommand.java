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
package br.ufmg.dees.insane.ui.rich.learn.learn_view.command;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

import javax.swing.JFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.DrawingArea;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnInterface;

/** The SetZoom command.
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since February 2004
 */
public class SetZoomCommand implements Command {
    
    private LearnInterface parent;
    private DrawingArea da;
    private int click = 0;
    private Point2D po;
    
//*****************************************************************************
	
    /** Constructor method. */
    public SetZoomCommand(JFrame parent) {
        this.parent = (LearnInterface)parent;
        da = this.parent.getView().getDrawingArea();
    }
    
//*****************************************************************************
	
	/** Execute method. */
    public void execute() {
        
        Point2D point = da.getWorldPoint();
        
        click ++;
        
        if (click % 2 != 0){
            po = point;
            parent.addOutputText("First corner at: " + da.getWorldPoint().getX() + ", " + da.getWorldPoint().getY());
            PreviewZoomCommand pz = new PreviewZoomCommand(parent);
            pz.setInitialPoint(da.getViewPoint());
            da.setMovedCommand(pz);
            da.setRepainting(true);
			parent.addOutputText("Specify second corner.");
        }else{
            da.setZoom(new Rectangle2D.Double(Math.min(po.getX(), point.getX()),
				Math.min(po.getY(), point.getY()),
				Math.max(po.getX(), point.getX()),
				Math.max(po.getY(), point.getY())
				));
            parent.addOutputText("Second corner at: " + point.getX() + ", " + point.getY() + ".");
            
			parent.getView().getController().compose();
			da.removeAllCommands();
			da.setClickedCommand(null);
			da.setRightClickedCommand(new SelectCommand(parent));
			da.setCursor();
			
			da.setMovedCommand(null);
            da.setRepainting(false);
            da.setShape(null);
            da.repaint();
			
        }
    }
    
//*****************************************************************************
	
    /**
     * Impossible to undo - not implemented.
     */
    public void undo() {}
    
//*****************************************************************************
	
    /**
     * Impossible to redo - not implemented.
     */
    public void redo() {}
	
//*****************************************************************************
}

