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
package br.ufmg.dees.insane.ui.rich.geo.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.geo.view.dialog.GeoModelListDialog;

/**
 * This class represents a command to open the GeoModelListDialog.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 * @version 16/06/2008
 */
public class GeoModelListCommand implements Command {

	private InternalInterfaceGeo	intFrame;

	/**
	 * 
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public GeoModelListCommand(InternalInterfaceGeo parent) {
		this.intFrame = parent;
	}

// ****************************************************************************

	/** Creates a dialog to manager the models and views. */
	public void execute() {
		GeoModelListDialog dlg = new GeoModelListDialog(intFrame.getOwner());
		dlg.setVisible(true);
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void undo() {
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void redo() {
	}

// ****************************************************************************
}
