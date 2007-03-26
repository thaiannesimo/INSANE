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

package br.ufmg.dees.insane.ui.rich.postp.postp_view.command;

import java.awt.Color;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.DesktopPostp;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.InterfacePostp;

/**
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since January 2004
 */
public class DistortCommand implements Command {
	
	private DesktopPostp parent;
    //private PostpViewState state;
    
//*****************************************************************************
	
    /** Creates new GridCommand */
    public DistortCommand(DesktopPostp parent) {
    	this.parent = parent;
    }
    
    /** Creates new GridCommand */
    public DistortCommand() {
    }
	
//*****************************************************************************
	
    public void execute() {
    	Color c = new Color(238,238,238);
       // this.state = (PostpViewState)((InterfacePostp)((DesktopPostp)parent).getDesktop().getSelectedFrame()).getView().getViewState();
        if (((InterfacePostp)((DesktopPostp)parent).getDesktop().getSelectedFrame()).getView().getViewState().isDistort()) {
        	((InterfacePostp)((DesktopPostp)parent).getDesktop().getSelectedFrame()).getView().getViewState().setDistort(false);
        	((InterfacePostp)((DesktopPostp)parent).getDesktop().getSelectedFrame()).getView().getDrawingArea().setDistort(false);
        	((InterfacePostp)((DesktopPostp)parent).getDesktop().getSelectedFrame()).getView().getController().fit();
        	((DesktopPostp)parent).getDistortButton().setBackground(c);
        } else {
        	((InterfacePostp)((DesktopPostp)parent).getDesktop().getSelectedFrame()).getView().getViewState().setDistort(true);
        	((InterfacePostp)((DesktopPostp)parent).getDesktop().getSelectedFrame()).getView().getDrawingArea().setDistort(true);
        	((InterfacePostp)((DesktopPostp)parent).getDesktop().getSelectedFrame()).getView().getController().fit();
        	((DesktopPostp)parent).getDistortButton().setBackground(Color.cyan);
        }
        ((InterfacePostp)((DesktopPostp)parent).getDesktop().getSelectedFrame()).getView().getDrawingArea().repaint();
    }
    
//*****************************************************************************
	
    public void undo() {
    }
	
//*****************************************************************************
	
    public void redo() {
    }
    
//*****************************************************************************
}
