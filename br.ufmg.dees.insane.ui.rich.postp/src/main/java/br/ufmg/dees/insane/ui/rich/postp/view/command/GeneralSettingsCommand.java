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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.ViewState;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldPostpModel;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldStepPostp;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.dialog.GeneralSettingsDialog;

/**
 * Commad to create and load the general settings dialog..
 * @author Samuel Penna, Roque Pitangueira
 * @since January 2005
 */
public class GeneralSettingsCommand implements Command {

	private InternalInterfacePostp parent;
	private OldStepPostp model;
	private OldPostpModel postpModel;
	private final ViewState vs;

	/**
	 * The Constructor method for this class.
	 * @param parent The parent interface.
	 */
	public GeneralSettingsCommand(InternalInterfacePostp parent) {
		this.parent = parent;
		this.vs = parent.getView().getViewState();
	}

	/** {@inheritDoc} */
	public void execute() {
		GeneralSettingsDialog dlg = new GeneralSettingsDialog(this.vs, parent);
		dlg.setDesktop((InsaneInterface) this.parent.getOwner());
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

	/**The method return the getParent.
	 * @return the parent
	 */
	public InternalInterfacePostp getParent() {
		return parent;
	}

	/**The method sets the InternalInterfacePostp.
	 * @param parent the parent to set
	 */
	public void setParent(InternalInterfacePostp parent) {
		this.parent = parent;
	}

}
