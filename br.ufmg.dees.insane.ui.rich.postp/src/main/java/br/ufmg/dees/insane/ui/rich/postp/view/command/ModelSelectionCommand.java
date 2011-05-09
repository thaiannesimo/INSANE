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
package br.ufmg.dees.insane.ui.rich.postp.view.command;

import java.util.ArrayList;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldPostpModel;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldStepPostp;
import br.ufmg.dees.insane.ui.rich.postp.view.dialog.ModelSelectionDialog;

/**
 * Command to select a modelo to show.
 * @author Samuel Penna, Roque Pitangueira
 * @since January 2005
 */
public class ModelSelectionCommand implements Command {

	private InsaneInterface parent;
	private InternalInterface intFrame;
	private OldStepPostp model;
	private OldPostpModel postpModel;

	/**
	 * The Constructor method for this class.
	 * @param intFrame The parent internal interface.
	 */
	public ModelSelectionCommand(InternalInterface intFrame) {
		this.intFrame = intFrame;
	}

	/**
	 * The Constructor method for this class.
	 * @param parent The parent interface.
	 */
	public ModelSelectionCommand(InsaneInterface parent) {
		this.parent = parent;
	}

	/** {@inheritDoc} */
	public void execute() {
		if (parent != null) {
			ModelSelectionDialog dlg = new ModelSelectionDialog(parent);
			dlg.setVisible(true);
		}
		if (intFrame != null) {
			ModelSelectionDialog dlg = new ModelSelectionDialog((InsaneInterface) intFrame.getOwner());
			dlg.setVisible(true);
		}
	}

	/**
	 * Check if a key is in an specified list.
	 * @param list The list.
	 * @param s The specified key.
	 * @return true or false.
	 */
	public boolean checkKey(ArrayList<String> list, String s) {
		for (int i = 0; i < list.size(); i++) {
			if ((list.get(i)).equals(s)) {
				return true;
			}
		}
		return false;
	}

	/** {@inheritDoc} */
	public void undo() {
		
	}

	/** {@inheritDoc} */
	public void redo() {
		
	}

	/**
	 * The method return the model.
	 * @return Returns The model.
	 */
	public OldStepPostp getModel() {
		return model;
	}

	/**
	 * The method set the field model from the parameter model.
	 * @param model The model to set.
	 */
	public void setModel(OldStepPostp model) {
		this.model = model;
	}

	/**
	 * The method return the postpModel.
	 * @return Returns The postpModel.
	 */
	public OldPostpModel getPostpModel() {
		return postpModel;
	}

	/**
	 * The method set the field postpModel from the parameter postpModel.
	 * @param postpModel The postpModel to set.
	 */
	public void setPostpModel(OldPostpModel postpModel) {
		this.postpModel = postpModel;
	}

}
