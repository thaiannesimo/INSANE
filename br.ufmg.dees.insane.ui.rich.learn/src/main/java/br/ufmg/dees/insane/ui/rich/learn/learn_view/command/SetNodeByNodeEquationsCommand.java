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
package br.ufmg.dees.insane.ui.rich.learn.learn_view.command;

import java.util.ArrayList;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;

/**
 * @author Nicoliello, Renata & Pitangueira, Roque
 * @since	Junho 2005
 */
public class SetNodeByNodeEquationsCommand implements Command{
	
	private InternalInterfaceLearn parent;
	
//*****************************************************************************
	
    /** Creates new AutomaticEquationsCommand */
    public SetNodeByNodeEquationsCommand(InternalInterfaceLearn parent) {
        this.parent = parent;
    }
	
//*****************************************************************************
	
	/** Execute method. */
    public void execute() {
		
		ArrayList<Object> ndsSelection = ((LearnController)parent.getView().getController()).getNodesSelection();
		ArrayList ndsList = parent.getAssembler().getModel().getNodesList();
		
		if(ndsSelection.size() > 0){
			for(int i=0; i<ndsList.size(); i++){
				boolean add = false;
				for(int j=0; j<ndsSelection.size(); j++){
					if(((Node)ndsList.get(i)).getLabel().equals(((Node)ndsSelection.get(j)).getLabel())){
						add = false;
						break;
					}
					else{
						add = true;
					}
				}
				if(add){
					ndsSelection.add((Node)ndsList.get(i));
				}
			}
			parent.getAssembler().numberEquations(ndsSelection);
		}
		else{
			((InsaneInterface)parent.getOwner()).getStatusBar().addText("There are no nodes selected.");
			return;
		}
		
		parent.getView().getController().compose();
		parent.getView().getDrawingArea().repaint();
	}
    
//*****************************************************************************
	
    /**
     * Impossible to undo - not implemented.
     */
    public void undo() {}
    
//*****************************************************************************
	
    /**
     * Impossible to redo - not implemented.
     */
    public void redo() {}
	
//*****************************************************************************


}
