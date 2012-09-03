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
 * This class represents the Simo's and Ju's Equivalent Strain.
 * @author Anderson Renato Vobornik Wolenski, Samuel Penna, Roque Pitangueira
 * @since 26/07/2012
 * @version 10/09/2012, last modified September 2012
 */
public class SimoJuVDEquivStrain extends VDSplitEqvStrain implements Serializable {

	private static final long serialVersionUID = 1L;

	/** 
	 * Constructs one null SimoJuEquivalentStrain for Constitutive Model based in Equivalent Strains.
	 */
	public SimoJuVDEquivStrain() {
	}


	/** {@inheritDoc} */
	public double getEquivalentStrain(Tensor splitStrainTensor, Material mat) {
		double kMIC = ((Leukart) mat).getEvo();
		double gMIC = ((Leukart) mat).getEdo();

		double eV = splitStrainTensor.getValue(1, 1) + splitStrainTensor.getValue(2, 2) + splitStrainTensor.getValue(3, 3);
		
		double aux0 = (3.0 * kMIC * eV * eV);

		Tensor eD = new Tensor(1);
		eD.setValue(1, splitStrainTensor.getValue(1, 2) + splitStrainTensor.getValue(2, 1));
		eD.setValue(2, splitStrainTensor.getValue(1, 3) + splitStrainTensor.getValue(3, 1));
		eD.setValue(3, splitStrainTensor.getValue(2, 3) + splitStrainTensor.getValue(3, 2));
		
		Tensor aux1 = (eD.pDOTp(eD));
		double aux2 = (6.0 * gMIC * aux1.getValue());

		double aux3 = Math.sqrt(aux0 + aux2);

		return (Double) aux3; // Implementing Unit Test
	}
	
	/** {@inheritDoc} */
	public double getDerEqvStrainEv(Tensor splitStrainTensor, Material mat) {

		double kMIC = ((Leukart) mat).getEvo();

		double eV = splitStrainTensor.getValue(1, 1) + splitStrainTensor.getValue(2, 2) + splitStrainTensor.getValue(3, 3);

		double aux0 = (3.0 * kMIC * eV);

		double aux1 = this.getEquivalentStrain(splitStrainTensor, mat);

		double aux2 = aux0 / aux1;

		return (Double) aux2; // Implementing Unit Test
	}

	/** {@inheritDoc} */
	public Tensor getDerEqvStrainEd(Tensor splitStrainTensor, Material mat) {

		double gMIC = ((Leukart) mat).getEdo();

		Tensor eD = new Tensor(1);
		eD.setValue(1, splitStrainTensor.getValue(1, 2) + splitStrainTensor.getValue(2, 1));
		eD.setValue(2, splitStrainTensor.getValue(1, 3) + splitStrainTensor.getValue(3, 1));
		eD.setValue(3, splitStrainTensor.getValue(2, 3) + splitStrainTensor.getValue(3, 2));

		Tensor aux0 = eD.scale2(6.0 * gMIC);
		
		double aux1 = this.getEquivalentStrain(splitStrainTensor, mat);

		Tensor aux2 = aux0.scale2(1.0 / aux1);

		return (Tensor) aux2; // Implementing Unit Test
	}
}
