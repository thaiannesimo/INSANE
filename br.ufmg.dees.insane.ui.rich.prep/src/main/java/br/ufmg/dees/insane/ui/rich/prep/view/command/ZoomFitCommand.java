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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/**
 *
 * @author Ferreira, Reginaldo & Fonseca, Flavio & Pitangueira, Roque
 * @version 15/05/2007
 */
public class ZoomFitCommand implements Command {
	
	private InternalInterfacePrep intFrame;

//  ****************************************************************************
	
    /** Creates new FitCommand */
    public ZoomFitCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;
    }
  
//  ****************************************************************************
	
    public void execute() {
    	intFrame.getView().getController().fit();
		intFrame.getView().getDrawingArea().setDraggedCommand(new DoesNothingCommand());
		intFrame.getView().getDrawingArea().setReleasedCommand(new DoesNothingCommand());
    	intFrame.getView().getDrawingArea().setCursor();
    	intFrame.getView().getDrawingArea().repaint();
    	((InsaneInterface)intFrame.getOwner()).getStatusBar().addText("Zoom Extents executed.");
    }
	
//  ****************************************************************************
	
    public void redo() {
    }
    
//  ****************************************************************************
	
    public void undo() {
    }
    
//  ****************************************************************************	
}
