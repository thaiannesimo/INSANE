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

package br.ufmg.dees.insane.ui.rich.learn.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.ui.rich.learn.view.learn_command.SolutionCommand;

/**
 * PreviusStepCommand is a command for setting previus step of a Non-Linear Solution.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class PreviusStepCommand implements Command {

	private InternalInterfaceLearn parent;

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public PreviusStepCommand(InternalInterfaceLearn parent) {
		this.parent = parent;
	}    

	/** {@inheritDoc} */
	@Override
	public void execute() {
		if (parent.getCurrentStepField().getValue() > 0) {
			parent.getCurrentStepField().setValue(parent.getCurrentStepField().getValue() - 1);
			((StaticEquilibriumPath) parent.getSolution()).setCurrentStep(0);
			((StaticEquilibriumPath) parent.getSolution()).setNumMaxSteps((int) parent.getCurrentStepField().getValue());
			SolutionCommand solutionCmd = new SolutionCommand(parent);
			solutionCmd.execute();
		}
	}

	/** {@inheritDoc} */
	@Override
	public void redo() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	@Override
	public void undo() {
		// TODO Auto-generated method stub
	}
}
