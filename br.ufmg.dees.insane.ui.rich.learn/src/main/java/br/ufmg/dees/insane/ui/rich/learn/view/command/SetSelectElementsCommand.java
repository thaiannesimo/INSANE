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

import java.awt.Color;
import java.awt.Cursor;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.SelectCommand;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.ui.rich.learn.view.LearnViewState;

/**
 * SetSelectElementsCommand is a command that pre-sets the configuration for selecting elements.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class SetSelectElementsCommand implements Command {

	private InternalInterfaceLearn parent;
	
	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
    public SetSelectElementsCommand(InternalInterfaceLearn parent) {
        this.parent = parent;
    }

	/** {@inheritDoc} */
    public void execute() {
		this.parent = (InternalInterfaceLearn) parent.getOwner().getDesktop().getSelectedFrame();
		parent.getView().getViewState().getDegenerationVisualizable().setSelectable(false);
    	parent.getView().getViewState().getVertexVisualizable().setSelectable(false);
    	parent.getView().getViewState().getFaceVisualizable().setSelectable(true);
    	((LearnViewState) parent.getView().getViewState()).getPointVisualizable().setSelectable(false);
    	
    	setButtonsColor();
    	
		parent.getView().getDrawingArea().setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
		parent.getView().getDrawingArea().setRightClickedCommand(new CancelCommand(parent));
		parent.getView().getDrawingArea().setClickedCommand(new SelectCommand(parent));
	}
    
    /**
     * The method that sets button's color.
     */
    private void setButtonsColor() {
    	InternalInterfaceLearn.getBtnAddPoints().setBackground(new Color(238, 238, 238));
    	InternalInterfaceLearn.getBtnSelectElements().setBackground(new Color(204, 255, 204));
    	InternalInterfaceLearn.getBtnSelectPoints().setBackground(new Color(238, 238, 238));
    	InternalInterfaceLearn.getBtnAddBarPoints().setBackground(new Color(238, 238, 238));
    }

	/** {@inheritDoc} */
    public void undo() {
    }

	/** {@inheritDoc} */
    public void redo() {
    }
}
