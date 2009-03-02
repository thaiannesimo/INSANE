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

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.CrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.model.CrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.model.GenericPolygonCrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.dialog.CrossSectionPropertiesDialog;
import br.ufmg.dees.insane.ui.rich.crossSection.view.dialog.DiscretizeCrossSectionDialog;

/**
 * This command calculates the cross section's properties.
 * @author Débora Cordeiro
 * @since 2008 
 */
public class CrossSectionPropertiesCommand implements Command {

	private InternalInterfaceCrossSection parent;
	
	/**
	 * @param parent
	 */
	public CrossSectionPropertiesCommand(InternalInterfaceCrossSection parent) {
		this.parent = parent;

	}

	public void execute() {
					
		int size = ((CrossSectionController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getCrossSection().getDataStructure().getFacesList().size();
		if (size == 0) {
			JOptionPane.showMessageDialog(parent, "The model does not contain a face." + "\n" + "The discretization is not possible." , "Invalid Cross Section", 1);
		} else {
			CrossSectionPropertiesDialog dlg = new CrossSectionPropertiesDialog(parent, false);
			dlg.setVisible(true);
		}
		
		
//		CrossSectionGeometricModel model = ((CrossSectionController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getCrossSection(); 
//		if (model instanceof GenericPolygonCrossSectionGeometricModel) {
//			System.out.println("GenericPolygonCrossSectionGeometricModel");
//		}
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
