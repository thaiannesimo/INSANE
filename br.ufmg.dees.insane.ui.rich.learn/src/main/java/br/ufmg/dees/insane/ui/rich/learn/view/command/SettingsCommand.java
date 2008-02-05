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
import br.ufmg.dees.insane.commons.dialogs.SettingsDialog;
import br.ufmg.dees.insane.commons.view.AxisPanelSettings;
import br.ufmg.dees.insane.commons.view.DegenerationSettingsPanel;
import br.ufmg.dees.insane.commons.view.FaceSettingsPanel;
import br.ufmg.dees.insane.commons.view.GridPanelSettings;
import br.ufmg.dees.insane.commons.view.VertexSettingsPanel;
import br.ufmg.dees.insane.ui.rich.learn.view.ComposerPanelSettings;
import br.ufmg.dees.insane.ui.rich.learn.view.ElementLoadPanelSettings;
import br.ufmg.dees.insane.ui.rich.learn.view.EquationPanelSettings;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.ui.rich.learn.view.NodalLoadPanelSettings;
import br.ufmg.dees.insane.ui.rich.learn.view.PointsSettingsPanel;

/**
 * SettingsCommand is a command that makes the settings dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class SettingsCommand implements Command {
	
	private InternalInterfaceLearn parent;
	
	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public SettingsCommand(InternalInterfaceLearn parent) {
		this.parent = parent;
	}

	/** {@inheritDoc} */
	@Override
	public void execute() {
		this.parent = (InternalInterfaceLearn) parent.getOwner().getDesktop().getSelectedFrame();
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
		
		SettingsDialog dlg = new SettingsDialog(this.parent);
		dlg.addSettingsPanel(new ComposerPanelSettings(parent));
		dlg.addSettingsPanel(new GridPanelSettings(parent));
		dlg.addSettingsPanel(new AxisPanelSettings(parent));
		dlg.addSettingsPanel(new VertexSettingsPanel(parent, bundle.getString("uiNodesSettingsDialog")));
		dlg.addSettingsPanel(new DegenerationSettingsPanel(parent, bundle.getString("uiGaussSettingsDialog")));
		dlg.addSettingsPanel(new PointsSettingsPanel(parent,  bundle.getString("uiPointsSettingsDialog")));
		dlg.addSettingsPanel(new FaceSettingsPanel(parent, bundle.getString("uiElementsSettingsDialog")));
		dlg.addSettingsPanel(new NodalLoadPanelSettings(parent));
		dlg.addSettingsPanel(new ElementLoadPanelSettings(parent));
		dlg.addSettingsPanel(new EquationPanelSettings(parent));
		dlg.showDialog();
	}

	/** {@inheritDoc} */
	@Override
	public void undo() {
	}
	
	/** {@inheritDoc} */
	@Override
	public void redo() {
	}
}
