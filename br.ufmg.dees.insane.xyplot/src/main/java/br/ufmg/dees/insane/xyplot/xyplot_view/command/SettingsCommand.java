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

package br.ufmg.dees.insane.xyplot.xyplot_view.command;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.xyplot.xyplot_view.InternalInterfaceXYPlot;
import br.ufmg.dees.insane.xyplot.xyplot_view.XYPlotViewState;
import br.ufmg.dees.insane.xyplot.xyplot_view.dialog.StateSettingsDialog;

/**
 * @author  Fonseca, Flavio & Pitangueira, Roque
 * @since  January 2004
 */
public class SettingsCommand implements Command {
	
    private InternalInterfaceXYPlot parent;
    
//*****************************************************************************
	
    /** Creates new settingCommand */
    public SettingsCommand(JInternalFrame parent) {
        this.parent = (InternalInterfaceXYPlot)parent;
    }
    
//*****************************************************************************
	
    public void execute() {
        StateSettingsDialog dlg = new StateSettingsDialog(parent, (XYPlotViewState)parent.getView().getViewState());
        dlg.showDialog();
    }
	
//*****************************************************************************
	
    public void undo() {
    }
    
//*****************************************************************************
	
    public void redo() {
    }
    
//*****************************************************************************
}
