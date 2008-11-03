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
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceDiscreteCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.DiscreteCrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.dialog.DiscreteCrossSectionPropertiesDialog;
import br.ufmg.dees.insane.util.geometricProperties.DomainDiscretizedGeometricProperties;

/**
 * Gives the cross section properties through discretization.
 * @author Débora Cordeiro
 * @since 2008 
 */
public class DiscreteCrossSectionPropertiesCommand implements Command {

	private InternalInterfaceDiscreteCrossSection parent;
	
	/**
	 * @param parent the parent internal interface
	 */
	public DiscreteCrossSectionPropertiesCommand(InternalInterfaceDiscreteCrossSection parent) {
		this.parent = parent;
	}
	
	/** 
	 * Executes this command.
	 */
	public void execute() {
		DiscreteCrossSectionPropertiesDialog dlg = new DiscreteCrossSectionPropertiesDialog(parent, false);
		dlg.setVisible(true);
		
//		DiscreteCrossSectionModel model = ((DiscreteCrossSectionController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getModel(); 
//		Degeneration dg = model.getDg();
//		DomainDiscretizedGeometricProperties domainDiscretizedGeoProp  = new DomainDiscretizedGeometricProperties(dg.getGeometricPoints());
//
//		double a = domainDiscretizedGeoProp.getArea();
//		double iz = domainDiscretizedGeoProp.getInertiaZ();
//		double iy = domainDiscretizedGeoProp.getInertiaY();
//		double ix = domainDiscretizedGeoProp.getInertiaX();
//		double fy = domainDiscretizedGeoProp.getFormFactorY();
//		double fz = domainDiscretizedGeoProp.getFormFactorZ();
//		
//		JOptionPane.showMessageDialog(null, 
//				"Area:" + "\t" + a +  "\n" + "Iz:" + "\t" + iz + "\n" + "Iy:"
//				+ "\t" + iy + "\n" + "Ix:" + "\t" +  ix + "\n" + "fy:" + "\t" +  fy + "\n" + "fz:" + "\t" +  fz + "\n" , "Cross Section Properties",JOptionPane.INFORMATION_MESSAGE);
//		
		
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
