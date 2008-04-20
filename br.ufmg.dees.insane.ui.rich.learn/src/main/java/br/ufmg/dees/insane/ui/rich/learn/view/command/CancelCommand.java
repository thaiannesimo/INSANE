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

import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.commons.command.SetWheelMoveMouseB2Command;
import br.ufmg.dees.insane.commons.command.ZoomWheelCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.ui.rich.learn.view.LearnViewState;

/**
 * CancelCommand is a command that cancel all other commands.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class CancelCommand implements Command {
	
    private InternalInterfaceLearn parent;
	
	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
    public CancelCommand(InternalInterfaceLearn parent) {
        this.parent = parent;
    }

	/** {@inheritDoc} */
    public void execute() {
		this.parent = (InternalInterfaceLearn) parent.getOwner().getDesktop().getSelectedFrame();
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", parent.getOwner().getLocale());
        parent.getView().getController().compose();
        parent.getView().getViewState().getDegenerationVisualizable().setSelectable(false);
    	parent.getView().getViewState().getVertexVisualizable().setSelectable(false);
    	parent.getView().getViewState().getFaceVisualizable().setSelectable(false);
    	((LearnViewState) parent.getView().getViewState()).getPointVisualizable().setSelectable(false);
		parent.getView().getDrawingArea().removeAllCommands();
		parent.getView().getDrawingArea().setRightClickedCommand(this);
		parent.getView().getDrawingArea().setClickedCommand(new DoesNothingCommand());
		parent.getView().getDrawingArea().setWheelCommand(new ZoomWheelCommand(parent));
		parent.getView().getDrawingArea().setMouseWheelDraggedCmd(new SetWheelMoveMouseB2Command(parent));
    	((InsaneInterface) parent.getOwner()).getStatusBar().addText(bundle.getString("cmdCancel"));
	}

	/** {@inheritDoc} */
    public void redo() {
    }

	/** {@inheritDoc} */
    public void undo() {
    }
}

