/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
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
package br.ufmg.dees.insane.ui.rich.meshJOGL.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;

/**
 * This command open a dialog to set a cross section to a FEM Model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque 
 * @since 28/09/2007
 * @version 27/11/2007
 */
public class ModelCrossSectionCommand implements Command {
	
    private InternalInterface intFrame;
    
//*****************************************************************************
	
    /** 
     * Creates new LimitsSettingsCommand.
     * @param parent the InternalInterfaceMesh
     */
    public ModelCrossSectionCommand(InternalInterface parent) {
    	this.intFrame = parent;
    }
    
//*****************************************************************************
	
    /** {@inheritDoc} */
    public void execute() {
   //    InternalInterfaceCrossSection parent = new InternalInterfaceCrossSection();
    }
	
//*****************************************************************************
	
    
    /** {@inheritDoc} */
    public void undo() {
    }
    
//*****************************************************************************
	
    /** {@inheritDoc} */
    public void redo() {
    }
    
//*****************************************************************************
}
