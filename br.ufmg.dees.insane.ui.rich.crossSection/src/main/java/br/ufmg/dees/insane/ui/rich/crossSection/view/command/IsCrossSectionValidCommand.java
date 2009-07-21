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
package br.ufmg.dees.insane.ui.rich.crossSection.view.command;

import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.CrossSectionController;

/**
 * This command allows the user to verify if the drawn crossSection is valid.
 * @author Debora Cordeiro
 *  
 */
public class IsCrossSectionValidCommand implements Command {

	private InternalInterface parent;

	/**
	 * The constructor.
	 * @param parent the InternalInterfaceCrossSection
	 */
	public IsCrossSectionValidCommand(InternalInterface parent) {
		this.parent = parent;
		
	}
	/**
	 * Verifies.
	 */	
	public void execute() {
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichCrossSection", parent.getLocale());
		
		if (!((CrossSectionController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getCrossSection().isModelValid()) {
			JOptionPane.showMessageDialog(parent, bundle.getString("intersectionWarning1"), bundle.getString("discretizeWarningTitle"), JOptionPane.WARNING_MESSAGE);
		} else {
			JOptionPane.showMessageDialog(parent, bundle.getString("intersectionWarning2"), bundle.getString("discretizeWarningTitle2"), JOptionPane.INFORMATION_MESSAGE);
		}

	}

	/**
	 * Impossible to undo - not implemented.
	 */
	public void undo() {
	}

	/**
	 * Impossible to redo - not implemented.
	 */
	public void redo() {
	}

}
