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
import br.ufmg.dees.insane.ui.rich.prep.view.DesktopPrep;
import br.ufmg.dees.insane.ui.rich.prep.view.InterfacePrep;

/**
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since January 2004
 */
public class DistortCommand implements Command {
	
    private InterfacePrep intFrame;
    private DesktopPrep desktop;
    
//	**************************************************************************** 
	
    /** Creates new DistortCommand */
    public DistortCommand() {}  
    
//	**************************************************************************** 
	
    public void execute() {
        if (intFrame.getView().getViewState().isDistort())
        {
        	intFrame.getView().getViewState().setDistort(false);
        	intFrame.getView().getDrawingArea().setRepainting(false);
        	intFrame.getView().getDrawingArea().setDistort(false);
        	intFrame.getView().getController().fit();
        	desktop.getDesktopTextArea().addText("Distort off.");
        } else
        {
        	intFrame.getView().getViewState().setDistort(true);
        	intFrame.getView().getDrawingArea().setDistort(true);
        	intFrame.getView().getController().fit();
        	desktop.getDesktopTextArea().addText("Distort on.");
        }
        desktop.setStateButtons();
        intFrame.getView().getDrawingArea().repaint();
    }
    
//	**************************************************************************** 
	
    public void undo() {
    }
	
//	**************************************************************************** 
	
    public void redo() {
    }
    
//	**************************************************************************** 
    
	public void setParent(InterfacePrep currentIntFrame, DesktopPrep dsk)
	{
		this.intFrame = currentIntFrame;
		this.desktop = (DesktopPrep)dsk;
	}    
	
//	****************************************************************************      
}
