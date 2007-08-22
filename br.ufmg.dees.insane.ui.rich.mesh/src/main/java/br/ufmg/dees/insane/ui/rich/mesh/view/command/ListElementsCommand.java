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

package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import javax.swing.JTextArea;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.dialogs.TextAreaDialog;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.StatusBar;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/** This command lists the elements of the half-edge structure.
* @author Ferreira Reginaldo & Pitangueira, Roque
* @since november 2006
* @version 17/08/2007
*/
public class ListElementsCommand implements Command {
	 

	private InternalInterfaceMesh intFrame;
	
//  ****************************************************************************
	
	/** This command prints in the desktop's message field the list of nodes. */
	public ListElementsCommand(InternalInterfaceMesh parent)
	{
        this.intFrame = parent;
	}

//  ****************************************************************************	
	
	public void execute()
	{
		StatusBar statusBar = ((InsaneInterface)intFrame.getOwner()).getStatusBar();
		String resumeDataStructure = this.intFrame.getController().getMeshModel().getDataStructure().getResume();
		
		statusBar.addText(resumeDataStructure);
		JTextArea results = statusBar.getTextArea().getTextArea();

    	new TextAreaDialog(intFrame.getOwner(), true, results);
	}
	
//  ****************************************************************************
	
	public void undo() {
	}

//  ****************************************************************************
	
	public void redo() {
	}

//  ****************************************************************************	
}



