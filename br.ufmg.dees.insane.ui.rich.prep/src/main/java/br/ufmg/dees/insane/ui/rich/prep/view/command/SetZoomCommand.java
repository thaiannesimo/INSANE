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

import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/** The SetZoom command.
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since February 2004
 * @version 09/08/2007
 */
public class SetZoomCommand implements Command {
    
	private InternalInterfacePrep intFrame;
    private int click = 0;
    private Point2D po;
    
//*****************************************************************************
	
    /** Constructor method. */
    public SetZoomCommand(InternalInterfacePrep parent) {
        this.intFrame = parent;
    }
    
//*****************************************************************************
	
	/** Execute method. */
    public void execute() {
        
        Point2D p2d = intFrame.getView().getDrawingArea().getWorldPoint();
        
        click ++;
        
        if (click % 2 != 0)
        {
            po = p2d;
            PreviewZoomCommand pz = new PreviewZoomCommand(intFrame);
            pz.setInitialPoint(intFrame.getView().getDrawingArea().getViewPoint());
            intFrame.getView().getDrawingArea().setMovedCommand(pz);
            intFrame.getView().getDrawingArea().setRepainting(true);
            
        }
        else
        {
			Rectangle2D.Double ret = new Rectangle2D.Double(Math.min(po.getX(), p2d.getX()),
					Math.min(po.getY(), p2d.getY()),
					Math.max(po.getX(), p2d.getX()),
					Math.max(po.getY(), p2d.getY()));
        	
        	intFrame.getView().getViewState().setLimits(ret);
        	intFrame.getView().getDrawingArea().setZoom(ret);
			
			intFrame.getView().getController().compose();
			intFrame.getView().getDrawingArea().removeAllCommands();
			intFrame.getView().getDrawingArea().setClickedCommand(new SelectObjsCommand(intFrame));
			intFrame.getView().getDrawingArea().setRightClickedCommand(new SelectObjsCommand(intFrame));
			intFrame.getView().getDrawingArea().setCursor();
			
			intFrame.getView().getDrawingArea().setMovedCommand(null);
			intFrame.getView().getDrawingArea().setRepainting(false);
			intFrame.getView().getDrawingArea().setShape(null);
			intFrame.getView().getDrawingArea().repaint();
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
