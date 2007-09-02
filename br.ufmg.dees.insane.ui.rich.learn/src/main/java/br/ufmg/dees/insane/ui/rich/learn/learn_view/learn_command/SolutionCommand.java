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
package br.ufmg.dees.insane.ui.rich.learn.learn_view.learn_command;

import java.util.ListIterator;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;

/**
 *
 * @author Moreira, Renata & Pitangueira, Roque
 * @since May 2005
 */
public class SolutionCommand implements Command {

	private InternalInterfaceLearn parent;
	
//*****************************************************************************
	
    /** Creates new ElmLiberationsCommand */
    public SolutionCommand(InternalInterfaceLearn parent) {
        this.parent = parent;
    }
	
//*****************************************************************************
	
	/** Execute method. */
    public void execute() {
    	System.out.println("ANTES");
    	ListIterator<Node> nodesList = parent.getAssembler().getModel().getNodesList().listIterator();
    	while(nodesList.hasNext()){
    		Node node = nodesList.next();
    		for(int i = 0; i<node.getNodeValues(Node.EQUATIONS).getSize(); i++){
    			System.out.println(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i));
    		}
    	}
    	((InsaneInterface)parent.getOwner()).getStatusBar().addText("Processing... please wait.");
    	SteadyState sol = new SteadyState();
    	sol.setAssembler(parent.getAssembler());
    	long startTime = System.currentTimeMillis();
    	sol.execute();
    	long endTime = System.currentTimeMillis();
    	parent.setSolved(true);
    	System.out.println("DEPOIS");
    	nodesList = parent.getAssembler().getModel().getNodesList().listIterator();
    	while(nodesList.hasNext()){
    		Node node = nodesList.next();
    		for(int i = 0; i<node.getNodeValues(Node.EQUATIONS).getSize(); i++){
    			System.out.println(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i));
    		}
    	}
    	((InsaneInterface)parent.getOwner()).getStatusBar().addText("It took "+(endTime-startTime)+" milliseconds to process.");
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
