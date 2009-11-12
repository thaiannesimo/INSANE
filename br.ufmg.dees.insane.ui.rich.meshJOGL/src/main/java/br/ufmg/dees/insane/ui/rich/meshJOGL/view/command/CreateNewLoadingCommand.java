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
package br.ufmg.dees.insane.ui.rich.meshJOGL.view.command;

import java.util.ArrayList;
import java.util.HashMap;

import javax.swing.JComboBox;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.dialog.CreateNewLoadingDialog;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.loads.PontualLoad;

/**
 * A command to open the CreateNewLoadingDialog.
 * @author Debora Cordeiro
 * @since 22 oct 2009
 */
public class CreateNewLoadingCommand implements Command {
	
	private InternalInterface intFrame;
	private JComboBox loading;
	private HashMap<String, ArrayList<PontualLoad>> map;

	/**
	 * @param parent The parent InternalInterface
	 * @param loading The loading JComboBox
	 */
	public CreateNewLoadingCommand(InternalInterface parent, JComboBox loading, HashMap<String, ArrayList<PontualLoad>> map) {
		this.intFrame = parent;
		this.loading = loading;
		this.map = map;

	}

	/** {@inheritDoc} */
	public void execute() {
		CreateNewLoadingDialog dlg = new CreateNewLoadingDialog(intFrame, loading, map);
		dlg.setVisible(true);
	}

	/** Impossible to redo - Not implemented. */
    public void redo() {
    }
    
	/** Impossible to undo - Not implemented. */
    public void undo() {
    }
}
