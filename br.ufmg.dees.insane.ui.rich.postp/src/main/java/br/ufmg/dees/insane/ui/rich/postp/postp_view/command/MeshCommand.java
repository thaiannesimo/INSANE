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

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.InterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.PostpViewState;

/**
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since January 2004
 */
public class MeshCommand implements Command {
	
    private InterfacePostp parent;
    
//*****************************************************************************
	
    /** Creates new GridCommand */
    public MeshCommand(JInternalFrame parent) {
        this.parent = (InterfacePostp)parent;
    }
	
//*****************************************************************************
	
    public synchronized void execute() {
        
        if (((PostpViewState)parent.getView().getViewState()).getMeshStateViewState().isMeshOnOff()) {
            ((PostpViewState)parent.getView().getViewState()).getMeshStateViewState().setMeshOnOff(false);
            parent.getView().getDrawingArea().setRepainting(false);
        } else {
            ((PostpViewState)parent.getView().getViewState()).getMeshStateViewState().setMeshOnOff(true);
            parent.getView().getDrawingArea().setRepainting(true);
            parent.getView().getDrawingArea().repaint();
        }
        parent.getView().getDrawingArea().repaint();    
    }
    
//*****************************************************************************
	
    public void undo() {
    }
	
//*****************************************************************************
	
    public void redo() {
    }
    
//*****************************************************************************
}
