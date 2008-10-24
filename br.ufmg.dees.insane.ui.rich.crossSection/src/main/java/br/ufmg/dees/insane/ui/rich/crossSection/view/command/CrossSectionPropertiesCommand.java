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
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.CrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.model.CrossSectionGeometricModel;

/**
 * @author Débora Cordeiro
 * @since 2008 
 */
public class CrossSectionPropertiesCommand implements Command {

	private InternalInterfaceCrossSection parent;
	private PrescribedDegeneration prescribedDegeneration;

	/**
	 * @param parent
	 */
	public CrossSectionPropertiesCommand(InternalInterfaceCrossSection parent) {
		this.parent = parent;

	}

	public void execute() {
		
	CrossSectionGeometricModel model = ((CrossSectionController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getCrossSection(); 
	prescribedDegeneration = model.calculateProperties();
   
	model.setDegeneration(prescribedDegeneration);
    
	double a = prescribedDegeneration.getArea();
	double ix = prescribedDegeneration.getIx();
	double iy = prescribedDegeneration.getIy();
	double iz = prescribedDegeneration.getIz();
	double f = prescribedDegeneration.getFormFactorY();
	
	
	JOptionPane.showMessageDialog(null, 
			"Area:" + "\t" + a +  "\n" + "Iz:" + "\t" + iz + "\n" + "Iy:"
			+ "\t" + iy + "\n" + "Ix:" + "\t" +  ix + "\n" + "f:" + "\t" +  f + ("don't know yet"), "Cross Section Properties",
			   JOptionPane.INFORMATION_MESSAGE);
	//System.out.println("Area:" + "\t" + a +  "\n" + "Ix:" +"\t" + ix + "\n" + "Iy:" +"\t" + iy + "\n" + "Iz:" + "\t" +  iz);		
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

	/**
	 * @return the prescibedDegenaration
	 */
	public PrescribedDegeneration getPrescibedDegeneration() {
		return prescribedDegeneration;
	}

	/**
	 * @param prescibedDegenaration the prescibedDegenaration to set
	 */
	public void setPrescibedDegenaration(PrescribedDegeneration prescibedDegenaration) {
		this.prescribedDegeneration = prescibedDegenaration;
	}

}
