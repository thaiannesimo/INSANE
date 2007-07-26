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
package br.ufmg.dees.insane.ui.rich.learn.learn_view.equations_command;

import java.util.ArrayList;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.command.CancelCommand;

//********************************************************************************************************
	
/**
 * @author Nicoliello, Renata & Pitangueira, Roque
 * @since	Junho 2005
 */
public class NodeByNodeEquationsCommand implements Command {

	
	private InternalInterfaceLearn parent;

//********************************************************************************************************
			
    /** Creates new ElmLiberationsCommand */
    public NodeByNodeEquationsCommand(InternalInterfaceLearn parent) {
        this.parent = parent;
    }

//********************************************************************************************************
  		
	/** Execute method. */
    public void execute() {
    	ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
		
    	((InsaneInterface)parent.getOwner()).getStatusBar().addText(bundle.getString("uiCmdNodeByNodeEquations"));
    	parent.getView().getDrawingArea().setRightClickedCommand(new CancelCommand(parent));
    	parent.getView().getDrawingArea().setClickedCommand(new CancelCommand(parent));
    	parent.getView().getDrawingArea().setCursor();
    	
    	parent.getAssembler().getModel().clean();
    	
    	
    	
		ArrayList<Node> ndsSelection = ((LearnController)parent.getView().getController()).getNodesSelection();
		ArrayList<Node> ndsList = ((FemModel)parent.getAssembler().getModel()).getNodesList();
		
		if(ndsSelection.size() > 0){
			for(int i = ndsSelection.size()-1; i >= 0; i--){
				if(ndsList.contains(ndsSelection.get(i))){
					ndsList.remove(ndsList.indexOf(ndsSelection.get(i)));
					ndsList.add(0, ndsSelection.get(i));
				}
			}
			for(int j = 0; j < ndsList.size();j++){
				System.out.println(ndsList.get(j).getLabel());
			}
			
			parent.getAssembler().numberEquations(ndsList);
			parent.getView().getController().selectAll();
			parent.getView().getController().compose();
			parent.getView().getDrawingArea().repaint();
			((InsaneInterface)parent.getOwner()).getStatusBar().addText(bundle.getString("uiMsgCommand"));
		}
		else{
			((InsaneInterface)parent.getOwner()).getStatusBar().addText(bundle.getString("uiMsgNoSelectedNodes"));
			((InsaneInterface)parent.getOwner()).getStatusBar().addText(bundle.getString("uiMsgCommand"));
    		return;
		}
	}

//********************************************************************************************************
  		
    /**
     * Impossible to undo - not implemented.
     */
    public void undo() {}

//********************************************************************************************************
  		
    /**
     * Impossible to redo - not implemented.
     */
    public void redo() {}

//********************************************************************************************************
}
