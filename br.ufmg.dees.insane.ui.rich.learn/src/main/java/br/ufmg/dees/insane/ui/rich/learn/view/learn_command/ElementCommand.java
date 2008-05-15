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
 * ElementCommand is a class responsible to set the environment for element commands.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class ElementCommand implements Command, Cloneable {
	
    private InternalInterfaceLearn parent;
	
	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
    public ElementCommand(InternalInterfaceLearn parent) {
        this.parent = parent;
    }

	/** {@inheritDoc} */
    public void execute() {
		this.parent = (InternalInterfaceLearn) parent.getOwner().getDesktop().getSelectedFrame();
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
    	
		setButtonsColor();
		
    	parent.clearWestToolBarList();
    	parent.setWestToolBarList(parent.getToolBarDisplacements());
    	parent.setWestToolBarList(parent.getToolBarStrainXDisplacements());
    	parent.setWestToolBarList(parent.getToolBarStressXStrain());
    	parent.setWestToolBarList(parent.getToolBarElementEquilibrium());
    	parent.setWestToolBarList(parent.getToolBarElementLocalEquilibrium());
    	parent.updateOwner();
    	parent.getView().getController().compose();
		parent.getView().getDrawingArea().repaint();
    	((InsaneInterface) parent.getOwner()).getStatusBar().addText(bundle.getString("uiMsgCommand"));
	}
    
    /**
     * The method that sets button's color.
     */
    private void setButtonsColor() {
    	InternalInterfaceLearn.getBtnElement().setBackground(new Color(204, 255, 204));
    	InternalInterfaceLearn.getBtnEquations().setBackground(new Color(238, 238, 238));
    	InternalInterfaceLearn.getBtnModel().setBackground(new Color(238, 238, 238));
    	InternalInterfaceLearn.getBtnSolution().setBackground(new Color(238, 238, 238));
    }

	/** {@inheritDoc} */
    public void redo() {
    }

	/** {@inheritDoc} */
    public void undo() {
    }
}
