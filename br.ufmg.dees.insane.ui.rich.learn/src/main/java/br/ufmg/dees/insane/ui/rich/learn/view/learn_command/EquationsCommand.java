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

import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;

public class EquationsCommand implements Command, Cloneable {
	
    private InternalInterfaceLearn parent;

    public EquationsCommand(InternalInterfaceLearn parent) {
        this.parent = parent;
    }

    public void execute() {
    	ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
    	
    	setVisibleComposers();
    	
    	parent.getView().getDrawingArea().setClickedCommand(new DoesNothingCommand());
    	parent.getView().getDrawingArea().setRightClickedCommand(new DoesNothingCommand());
    	
    	parent.clearWestToolBarList();
    	parent.setWestToolBarList(parent.getToolBarEquations());
    	parent.updateOwner();
    	parent.getView().getController().compose();
		parent.getView().getDrawingArea().repaint();
    	
    	((InsaneInterface) parent.getOwner()).getStatusBar().addText(bundle.getString("uiMsgCommand"));
	}

    public void redo() {
    }

    public void undo() {
    }

	public Object clone() {
        try {
        	EquationsCommand cmd = (EquationsCommand) super.clone();
			return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }
	
	public void setVisibleComposers() {
		((LearnController) parent.getView().getController()).init();
	}
}
