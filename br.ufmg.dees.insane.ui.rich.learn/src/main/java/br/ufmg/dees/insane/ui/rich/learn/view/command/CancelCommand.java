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
import br.ufmg.dees.insane.commons.command.SelectCommand;
import br.ufmg.dees.insane.commons.command.SetWheelMoveMouseB2Command;
import br.ufmg.dees.insane.commons.command.ZoomWheelCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;

/**
 * CancelCommand is a command that cancel all other commands.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class CancelCommand implements Command {
	
    private InternalInterface intFrame;
	
	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
    public CancelCommand(InternalInterface parent) {
        this.intFrame = parent;
    }

	/** {@inheritDoc} */
	@Override
    public void execute() {
    	ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", intFrame.getOwner().getLocale());
        intFrame.getView().getController().compose();
		intFrame.getView().getDrawingArea().removeAllCommands();
		intFrame.getView().getDrawingArea().setRightClickedCommand(this);
		intFrame.getView().getDrawingArea().setClickedCommand(new SelectCommand(intFrame));
		intFrame.getView().getDrawingArea().setWheelCommand(new ZoomWheelCommand(intFrame));
		intFrame.getView().getDrawingArea().setMouseWheelDraggedCmd(new SetWheelMoveMouseB2Command(intFrame));
    	intFrame.getView().getDrawingArea().setCursor();
    	((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdCancel"));
	}

	/** {@inheritDoc} */
	@Override
    public void redo() {
    }

	/** {@inheritDoc} */
	@Override
    public void undo() {
    }
}

