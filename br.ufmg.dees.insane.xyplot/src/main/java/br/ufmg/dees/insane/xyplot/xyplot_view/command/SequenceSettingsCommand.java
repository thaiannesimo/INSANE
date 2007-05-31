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


/*
 * Created on 13/06/2005
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package br.ufmg.dees.insane.xyplot.xyplot_view.command;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.xyplot.xyplot_view.InternalInterfaceXYPlot;
import br.ufmg.dees.insane.xyplot.xyplot_view.dialog.SequenceSettingsDialog;


/**
 * @author  Samuel Silva Penna  TODO To change the template for this generated type comment go to  Window - Preferences - Java - Code Style - Code Templates
 */
public class SequenceSettingsCommand implements Command {
    
    private InternalInterfaceXYPlot parent;
    
//*****************************************************************************
    
    /** Creates new GeneralSettingsCommand */
    public SequenceSettingsCommand(JInternalFrame parent) {
        this.parent = (InternalInterfaceXYPlot)parent;
    }
    
//*****************************************************************************
    
    public void execute() {
        SequenceSettingsDialog dlg = new SequenceSettingsDialog(parent, parent.getView().getViewState());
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


