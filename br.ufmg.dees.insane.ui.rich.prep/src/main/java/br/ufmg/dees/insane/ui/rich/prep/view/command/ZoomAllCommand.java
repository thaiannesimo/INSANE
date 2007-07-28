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
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/**
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @version 26/07/2007
 */
public class ZoomAllCommand implements Command {
	
    private InternalInterfacePrep intFrame;
    
//  ****************************************************************************
	
    /** Creates new ZoomAllCommand */
    public ZoomAllCommand(InternalInterfacePrep parent) {
        this.intFrame = parent;
    }
    
//  ****************************************************************************
	
    public void execute()
    {
    	Rectangle2D.Double limitsIni = ((PrepViewState)intFrame.getView().getViewState()).getLimitsIni();
		intFrame.getView().getViewState().setLimits(limitsIni);
    	intFrame.getView().getDrawingArea().setZoom(limitsIni);
		intFrame.getView().getDrawingArea().setDraggedCommand(new DoesNothingCommand());
		intFrame.getView().getDrawingArea().setReleasedCommand(new DoesNothingCommand());
    	intFrame.getView().getDrawingArea().setCursor();
    	intFrame.getView().getDrawingArea().repaint();
    	((InsaneInterface)intFrame.getOwner()).getStatusBar().addText("Zoom All executed.");
    }
	
//  ****************************************************************************
	
    public void redo() {}
    
//  ****************************************************************************
	
    public void undo() {}
    
//  ****************************************************************************    
}
