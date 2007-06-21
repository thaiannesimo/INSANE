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

import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.EquationsController;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;

/**
 * @author Nicoliello, Renata & Pitangueira, Roque
 * @since Junho 2005
 */
public class AutomaticEquationsCommand implements Command {

	private InternalInterfaceLearn parent;

	//*****************************************************************************

	/** Creates new AutomaticEquationsCommand */
	public AutomaticEquationsCommand(InternalInterfaceLearn parent) {
		this.parent = (InternalInterfaceLearn) parent;
	}
	
	/** Creates new AutomaticEquationsCommand */
	public AutomaticEquationsCommand() {

	}

	//*****************************************************************************

	/** Execute method. */
	public void execute() {
		FemAssembler fema = (FemAssembler) parent.getAssembler();
		//System.out.print(((LearnController) parent.getView().getController()).getSolution().getAssembler());
		EquationsController eq = new EquationsController(parent.getView());
		eq.setAssembler(fema);
		parent.getView().setController(eq);
		
		((EquationsController) parent.getView().getController()).getAssembler().init();
		//(((LearnController) parent.getView().getController()).getSolution()).getAssembler().numberEquations();
		parent.getView().getController().compose();
		parent.getView().getController().selectAll();
		parent.getView().getDrawingArea().repaint();
		parent.getView().getController().unSelectAll();
		
	//	System.out.print("Passou");
		
	}

	//*****************************************************************************

	/**
	 * Impossible to undo - not implemented.
	 */
	public void undo() {
	}

	//*****************************************************************************

	/**
	 * Impossible to redo - not implemented.
	 */
	public void redo() {
	}

	//*****************************************************************************

}
