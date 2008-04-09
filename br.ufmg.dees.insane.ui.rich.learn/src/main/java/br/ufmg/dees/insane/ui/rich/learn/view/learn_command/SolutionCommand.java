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

import java.awt.Color;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;

/**
 * SolutionCommand is a class responsible to set the environment for solution commands.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class SolutionCommand implements Command {

	private InternalInterfaceLearn parent;

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public SolutionCommand(InternalInterfaceLearn parent) {
		this.parent = parent;
	}

	/** {@inheritDoc} */
	public void execute() {
		this.parent = (InternalInterfaceLearn) parent.getOwner().getDesktop().getSelectedFrame();
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());

		((InsaneInterface) parent.getOwner()).getStatusBar().addText(bundle.getString("uiMsgProcessing"));
		long startTime = System.currentTimeMillis();
		try {
			parent.getSolution().execute();
		} catch (Exception e) {
			System.out.println("Exception occurred: " + e.getClass());
		}
		long endTime = System.currentTimeMillis();
		((InsaneInterface) parent.getOwner()).getStatusBar().addText(bundle.getString("uiMsgSolution1") + (endTime - startTime) + bundle.getString("uiMsgSolution2"));
		parent.setSolved(true);
		
		setButtonsColor();

		parent.clearWestToolBarList();
		parent.setWestToolBarList(parent.getToolBarElementSolution());
		parent.setWestToolBarList(parent.getToolBarModelSolution());

		parent.updateOwner();
		parent.getView().getController().compose();
		parent.getView().getDrawingArea().repaint();
	}
	
	/**
     * The method that sets button's color.
     */
    private void setButtonsColor() {
    	InternalInterfaceLearn.getBtnElement().setBackground(new Color(238, 238, 238));
    	InternalInterfaceLearn.getBtnEquations().setBackground(new Color(238, 238, 238));
    	InternalInterfaceLearn.getBtnModel().setBackground(new Color(238, 238, 238));
    	InternalInterfaceLearn.getBtnSolution().setBackground(new Color(204, 255, 204));
    }

	/** {@inheritDoc} */
	public void undo() {
	}

	/** {@inheritDoc} */
	public void redo() {
	}
}
