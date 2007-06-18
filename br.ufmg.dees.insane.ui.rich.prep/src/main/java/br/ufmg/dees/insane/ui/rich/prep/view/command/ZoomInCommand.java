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

import java.awt.geom.Rectangle2D;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/**
 * @author 	Ferreira, Reginaldo & Fonseca, Flavio & Pitangueira, Roque
 * @since 	January 2004
 * @version 15/05/2007
 */
public class ZoomInCommand implements Command {
    
    private InternalInterfacePrep intFrame;
    
//  ****************************************************************************
	
    /** Creates new ZoomInCommand */
    public ZoomInCommand(InternalInterfacePrep parent) {
        this.intFrame = parent;
    }
    
//  ****************************************************************************
	
    public void execute() {
        Rectangle2D curr = intFrame.getView().getDrawingArea().getCurrentZoom();
        double w = (curr.getWidth() - curr.getX())/4;
        double h = (curr.getHeight() - curr.getY())/4;
        curr = new Rectangle2D.Double(curr.getX() + w, curr.getY() + h, curr.getWidth() - w, curr.getHeight() - h);
		intFrame.getView().getViewState().setLimits(curr);
		intFrame.getView().getDrawingArea().setZoom(curr);
		((InsaneInterface)intFrame.getOwner()).getStatusBar().addText("Zoom In executed.");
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
	
//	****************************************************************************
}
