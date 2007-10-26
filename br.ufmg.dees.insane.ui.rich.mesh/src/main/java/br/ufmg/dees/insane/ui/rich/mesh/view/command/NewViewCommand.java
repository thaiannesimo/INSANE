/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import br.ufmg.dees.insane.commons.command.CascadeViewCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.TileViewCommand;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/** 
 * This class adds a new view to the current model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque.
 * @since 04/08/2007
 * @version 04/08/2007
 */
public class NewViewCommand implements Command {
    
    private InternalInterfaceMesh intFrame;
	
//*****************************************************************************
	
	/** The constructor. */
    public NewViewCommand(InternalInterfaceMesh parent)
    {
        this.intFrame = parent;
    }
	
//*****************************************************************************
	
	/** The execute method. */
    public void execute()
    {
    	// Gets de current model
    	MeshPrepModel mdl_atual = intFrame.getController().getMeshModel();
    	int nViews = mdl_atual.countObservers();
		String mdl_name = mdl_atual.getName();
 	    String view_name = "v" + (nViews+1);
 	   
 	    // Makes a new view for the current model
    	InternalInterfaceMesh newIntFrame = new InternalInterfaceMesh();
    	newIntFrame.setMeshModel(mdl_atual);
    	newIntFrame.setTitle(mdl_name + " - " + view_name);
    	newIntFrame.setName(view_name);
		mdl_atual.addObserver(newIntFrame);
		intFrame.getOwner().addInternalFrame(newIntFrame);
		
		// Organize the windows
		int nIntFrames = intFrame.getOwner().getDesktop().getAllFrames().length;
		
		if (nIntFrames <= 6)
		{
			TileViewCommand cmd = new TileViewCommand(intFrame);
			cmd.execute();
		}
		else
		{
			CascadeViewCommand cmd = new CascadeViewCommand(intFrame);
			cmd.execute();
		}
     }
	
//*****************************************************************************
	
    /**
     * Impossible to undo - Not implemented.
     */
    public void undo() {
    }
	
//*****************************************************************************
	
    /**
     * Impossible to redo - Not implemented.
     */
    public void redo() {
    }
    
//*****************************************************************************
}

