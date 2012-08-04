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

package br.ufmg.dees.insane.materialMedia.equivalentStrain;

import java.io.Serializable;

import br.ufmg.dees.insane.materialMedia.material.Leukart;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents the de Vree's Equivalent Strain.
 * @author Anderson Renato Vobornik Wolenski, Samuel Silva Penna, Roque Pitangueira
 * @since 02/08/2012
 * @version 03/08/2012, last modified August 2012
 */
public class VreeEquivalentStrain extends VDSplitEqvStrain implements Serializable {

	private static final long serialVersionUID = 1L;

	// Alterar todos getElement para getValue.
	
	/** 
	 * Constructs one null VreeEquivalentStrain for Constitutive Model based in Equivalent Strains.
	 */
	public VreeEquivalentStrain() {
	}


	/** {@inheritDoc} */
	public double getEquivalentStrain(Tensor splitTensor, Material mat) {
		double k0k1 = ((Leukart) mat).getK0K1();
		double k2 = ((Leukart) mat).getK2();

		double eV = splitTensor.getValue(1, 1) +splitTensor.getValue(2, 2) + splitTensor.getValue(3, 3);
		double aux0 = (3.0 * k0k1 * eV);
		double aux1 = (9.0 * k0k1 * k0k1 * eV * eV);

		Tensor eD = new Tensor(1);
		eD.setValue(1, splitTensor.getValue(1, 2) + splitTensor.getValue(2, 1));
		eD.setValue(2, splitTensor.getValue(1, 3) + splitTensor.getValue(3, 1));
		eD.setValue(3, splitTensor.getValue(2, 3) + splitTensor.getValue(3, 2));
		
		Tensor aux2 = (eD.pDOTp(eD));
		double aux3 = (1.5 * k2 * aux2.getElement(0, 0));
		double aux4 = aux0 * Math.sqrt(aux1 + aux3);
		return (Double) aux4; // Implementing Unit Test
	}
	
	
	/** {@inheritDoc} */
	public double getDerEqvStrainEv(Tensor splitTensor, Material mat) {
		double k0k1 = ((Leukart) mat).getK0K1();
		double k2 = ((Leukart) mat).getK2();

		double eV = splitTensor.getValue(1, 1) +splitTensor.getValue(2, 2) + splitTensor.getValue(3, 3);

		Tensor eD = new Tensor(1);
		eD.setValue(1, splitTensor.getValue(1, 2) + splitTensor.getValue(2, 1));
		eD.setValue(2, splitTensor.getValue(1, 3) + splitTensor.getValue(3, 1));
		eD.setValue(3, splitTensor.getValue(2, 3) + splitTensor.getValue(3, 2));
		Tensor tEd = (eD.pDOTp(eD));
		
		double aux0 = 3.0 * k0k1 * (k2 * tEd.getElement(0, 0) + 12 * k0k1 * k0k1 * eV * eV);
		double aux1 = (4.0 * k0k1 * k0k1 * eV * eV);
		double aux2 = (1.5 * k2 * tEd.getElement(0, 0));
		double aux3 =  aux0 / Math.sqrt(aux1 + aux2);	
		return (Double) aux3;  // Implementing Unit Test
	}


	/** {@inheritDoc} */
	public double getDerEqvStrainEd(Tensor splitTensor, Material mat) {
		double k0k1 = ((Leukart) mat).getK0K1();
		double k2 = ((Leukart) mat).getK2();

		double eV = splitTensor.getValue(1, 1) +splitTensor.getValue(2, 2) + splitTensor.getValue(3, 3);

		Tensor eD = new Tensor(1);
		eD.setValue(1, splitTensor.getValue(1, 2) + splitTensor.getValue(2, 1));
		eD.setValue(2, splitTensor.getValue(1, 3) + splitTensor.getValue(3, 1));
		eD.setValue(3, splitTensor.getValue(2, 3) + splitTensor.getValue(3, 2));
		
		double aux0 = (9.0 * k2 * k0k1 * eD.getElement(0, 0) * eV);	
		double aux1 = (2.0 / (3.0 * k0k1 * eV)) * this.getEquivalentStrain(splitTensor, mat);
		double aux2 = aux0 / aux1;
		return (Double) aux2;  // Implementing Unit Test
	}

}
