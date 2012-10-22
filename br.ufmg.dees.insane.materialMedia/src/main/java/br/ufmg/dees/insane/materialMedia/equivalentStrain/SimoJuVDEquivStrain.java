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

import br.ufmg.dees.insane.materialMedia.material.LeukartRammMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents the Simo's and Ju's Equivalent Strain.
 * 
 * @author Anderson Renato Vobornik Wolenski, Samuel Penna, Roque Pitangueira
 * @since 26/07/2012
 * @version 22/10/2012, last modified October 2012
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
		double kMIC = ((LeukartRammMaterial) mat).getEvo(); // Generalizar para MicroplaneMaterial
		double gMIC = ((LeukartRammMaterial) mat).getEdo();

		double eV = splitStrainTensor.getValue(1, 1);
		double aux0 = 3.0 * kMIC * eV * eV;
		Tensor eD = new Tensor(1);
		eD.setValue(1, splitStrainTensor.getValue(2, 2));
		eD.setValue(2, (splitStrainTensor.getValue(1, 2) / 2.0 + splitStrainTensor.getValue(2, 1) / 2.0));
		eD.setValue(3, splitStrainTensor.getValue(3, 3));
		double tEd = eD.pDOTp(eD).getValue();

		double aux1 = 6.0 * gMIC * tEd;
		double aux2 = Math.sqrt(aux1 + aux0);
		return aux2;
	}

	/** {@inheritDoc} */
	public double getDerEqvStrainEv(Tensor splitStrainTensor, Material mat) {
		double kMIC = ((LeukartRammMaterial) mat).getEvo();
		double eV = splitStrainTensor.getValue(1, 1);

		double aux2 = 0.0;
		if (eV == 0.0) {
			aux2 = 0.0;
		} else {
			double aux0 = 3.0 * kMIC * eV;
			double aux1 = this.getEquivalentStrain(splitStrainTensor, mat);
			aux2 = aux0 / aux1;
		}
		return aux2;
	}

	/** {@inheritDoc} */
	public Tensor getDerEqvStrainEd(Tensor splitStrainTensor, Material mat) {
		double gMIC = ((LeukartRammMaterial) mat).getEdo();
		Tensor eD = new Tensor(1);
		eD.setValue(1, splitStrainTensor.getValue(2, 2));
		eD.setValue(2, (splitStrainTensor.getValue(1, 2) / 2.0 + splitStrainTensor.getValue(2, 1) / 2.0));
		eD.setValue(3, splitStrainTensor.getValue(3, 3));

		Tensor aux2 = new Tensor(1);
		if (eD.getValue(1) == 0.0 & eD.getValue(2) == 0.0 & eD.getValue(3) == 0.0) {
			aux2.setZero();
		} else {
			Tensor aux0 = eD.scale(6.0 * gMIC);
			double aux1 = this.getEquivalentStrain(splitStrainTensor, mat);
			aux2 = aux0.scale(1.0 / aux1);
		}
		return aux2;
	}
}