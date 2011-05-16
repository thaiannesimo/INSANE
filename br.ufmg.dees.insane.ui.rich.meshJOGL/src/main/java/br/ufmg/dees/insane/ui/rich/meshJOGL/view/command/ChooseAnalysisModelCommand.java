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
import br.ufmg.dees.insane.ui.rich.meshJOGL.InternalInterfaceMeshJOGL;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.dialog.ChooseAnalysisModelDialog;

/**
 * A command to open the "Choose Analysis Model" dialog.
 * @author Carlos Henrique Belem Vilela
 * @since 28 July 2009
 */
public class ChooseAnalysisModelCommand implements Command {
	
	private /*InternalInterfaceUnidimensionalMesh*/InternalInterfaceMeshJOGL	intFrame;

    
    /**
     *  @param parent The parent InternalInterface
     */
    public ChooseAnalysisModelCommand(/*InternalInterfaceUnidimensionalMesh*/InternalInterfaceMeshJOGL parent) {
    	this.intFrame = parent;
	
    }
    
    /** {@inheritDoc} */
    public void execute() {
    	ChooseAnalysisModelDialog dlg = new ChooseAnalysisModelDialog(intFrame);
		dlg.setVisible(true);
	}
	
	/** Impossible to redo - Not implemented. */
    public void redo() {
    }
    
	/** Impossible to undo - Not implemented. */
    public void undo() {
    }
}
