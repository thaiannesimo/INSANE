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
package br.ufmg.dees.insane.ui.rich.prep.view.command;

import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.CascadeViewCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.TileViewCommand;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/** This class makes a new view to the current model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 * @version 04/08/2007
 */
public class NewViewCommand implements Command {
    
    private InternalInterfacePrep intFrame;
	
//*****************************************************************************
	
    /** Creates new NewViewCommand */

    public NewViewCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;
    }
	
//*****************************************************************************
	
    /**
     * Closes the model and exits the system.
     */
    public void execute()
    {
    	ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", 
    			                               intFrame.getOwner().getLocale());
    	
    	// Gets de current model
    	GeoPrepModel mdl_atual = intFrame.getModel();
    	int nViews = mdl_atual.countObservers();
		String mdl_name = mdl_atual.getName();
 	    String view_name = "v" + (nViews+1);
 	   
 	    // Makes a new view for the current model
    	InternalInterfacePrep newIntFrame = new InternalInterfacePrep();
    	newIntFrame.setModel(mdl_atual);
    	newIntFrame.setTitle(bundle.getString("gIntFrameGeo") + mdl_name + " - " + view_name);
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

