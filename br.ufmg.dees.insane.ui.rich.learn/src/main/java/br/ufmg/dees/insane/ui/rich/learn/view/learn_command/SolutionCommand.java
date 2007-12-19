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

package br.ufmg.dees.insane.ui.rich.learn.view.learn_command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;

public class SolutionCommand implements Command {

	private SteadyState sol;
	private final InternalInterfaceLearn parent;

	public SolutionCommand(InternalInterfaceLearn parent) {
		this.parent = parent;
	}

	public void execute() {
		
		if (!parent.isSolved()) {
			((InsaneInterface) parent.getOwner()).getStatusBar().addText("Processing... please wait.");
			long startTime = System.currentTimeMillis();
			try {
				sol.execute();
			} catch (Exception e) {
				System.out.println("Exception occurred: " + e.getClass());
			}
			long endTime = System.currentTimeMillis();
			((InsaneInterface) parent.getOwner()).getStatusBar().addText("It took " + (endTime - startTime) + " milliseconds to process.");
			parent.setSolved(true);
		}
		
		setVisibleComposers();

		parent.getView().getDrawingArea().setClickedCommand(new DoesNothingCommand());
		parent.getView().getDrawingArea().setRightClickedCommand(new DoesNothingCommand());

		parent.clearWestToolBarList();
		parent.setWestToolBarList(parent.getToolBarElementSolution());
		parent.setWestToolBarList(parent.getToolBarModelSolution());

		parent.updateOwner();
		parent.getView().getController().compose();
		parent.getView().getDrawingArea().repaint();
	}

	public void undo() {
	}

	public void redo() {
	}

	public SteadyState getSolution() {
		return sol;
	}

	public void setSolution(SteadyState sol) {
		this.sol = sol;
	}

	public void setVisibleComposers(){
		((LearnController) parent.getView().getController()).init();
	}
}
