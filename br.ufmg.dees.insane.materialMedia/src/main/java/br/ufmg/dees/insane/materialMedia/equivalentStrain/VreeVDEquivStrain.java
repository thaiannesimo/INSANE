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
import java.util.HashMap;

import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneMaterial;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents the de Vree's Equivalent Strain.
 * @author Anderson Renato Vobornik Wolenski, Samuel Penna, Roque Pitangueira
 * @since 02/08/2012
 * @version 15/10/2012, last modified October 2012
 */
public class VreeVDEquivStrain extends VDSplitEqvStrain implements Serializable {

	private static final long serialVersionUID = 1L;
	
	/** 
	 * Constructs one null VreeEquivalentStrain for Constitutive Model based in Equivalent Strains.
	 */
	public VreeVDEquivStrain() {
	}

	/** {@inheritDoc} */
	public double getEquivalentStrain(Tensor splitStrainTensor, Material mat) {
		double ratio = mat.getMaterialValues(MicroplaneMaterial.RATIO);
		double poisson = mat.getMaterialValues(Material.POISSON);
		double k0k1 = (ratio - 1.0) / (2.0 * ratio * (1.0 - 2.0 * poisson));
		double k2 = 3.0 / (ratio * Math.pow(1.0 + poisson, 2));

		double eV = (splitStrainTensor.getValue(1, 1) + splitStrainTensor.getValue(2, 2) + splitStrainTensor.getValue(3, 3));
//		double eV = splitStrainTensor.getValue(1, 1);
		double aux0 = (3.0 * k0k1 * eV);
		double aux1 = (9.0 * k0k1 * k0k1 * eV * eV);

		Tensor eD = new Tensor(1);
		eD.setValue(1, (splitStrainTensor.getValue(1, 2) / 2.0 + splitStrainTensor.getValue(2, 1) / 2.0));
		eD.setValue(2, (splitStrainTensor.getValue(1, 3) / 2.0 + splitStrainTensor.getValue(3, 1) / 2.0));
		eD.setValue(3, (splitStrainTensor.getValue(2, 3) / 2.0 + splitStrainTensor.getValue(3, 2) / 2.0));
//		eD.setValue(1, splitStrainTensor.getValue(1, 2));
//		eD.setValue(2, splitStrainTensor.getValue(1, 3));
//		eD.setValue(3, splitStrainTensor.getValue(2, 3));
		
		Tensor aux2 = (eD.pDOTp(eD));
		double aux3 = (1.5 * k2 * aux2.getValue());
		double aux4 = aux0 * Math.sqrt(aux1 + aux3);
		return (Double) aux4; // Implementing Unit Test
	}
	
	/** {@inheritDoc} */
	public double getDerEqvStrainEv(Tensor splitStrainTensor, Material mat) {
		double ratio = mat.getMaterialValues(MicroplaneMaterial.RATIO);
		double poisson = mat.getMaterialValues(Material.POISSON);
		double k0k1 = (ratio - 1.0) / (2.0 * ratio * (1.0 - 2.0 * poisson));
		double k2 = 3.0 / (ratio * Math.pow(1.0 + poisson, 2));

		double eV = (splitStrainTensor.getValue(1, 1) + splitStrainTensor.getValue(2, 2) + splitStrainTensor.getValue(3, 3));

		Tensor eD = new Tensor(1);
		eD.setValue(1, (splitStrainTensor.getValue(1, 2) / 2.0 + splitStrainTensor.getValue(2, 1) / 2.0));
		eD.setValue(2, (splitStrainTensor.getValue(1, 3) / 2.0 + splitStrainTensor.getValue(3, 1) / 2.0));
		eD.setValue(3, (splitStrainTensor.getValue(2, 3) / 2.0 + splitStrainTensor.getValue(3, 2) / 2.0));
		Tensor tEd = (eD.pDOTp(eD));

		double aux0 = 3.0 * k0k1 * (k2 * tEd.getValue() + (12 * k0k1 * k0k1 * eV * eV));
		double aux1 = ((2.0 / 3.0) * k2 * tEd.getValue());
		double aux2 = (4.0 * k0k1 * k0k1 * eV * eV);
		double aux3 =  aux0 / Math.sqrt(aux1 + aux2);	
		return (Double) aux3; // Implementing Unit Test
	}

	/** {@inheritDoc} */
	public Tensor getDerEqvStrainEd(Tensor splitStrainTensor, Material mat, HashMap<Object, Object> cv) { // Retirar parâmetro cv
		double ratio = mat.getMaterialValues(MicroplaneMaterial.RATIO);
		double poisson = mat.getMaterialValues(Material.POISSON);
		double k0k1 = (ratio - 1.0) / (2.0 * ratio * (1.0 - 2.0 * poisson));
		double k2 = 3.0 / (ratio * Math.pow(1.0 + poisson, 2));
		
		double eV = (splitStrainTensor.getValue(1, 1) + splitStrainTensor.getValue(2, 2) + splitStrainTensor.getValue(3, 3));
		
		Tensor eD = new Tensor(1);
		eD.setValue(1, (splitStrainTensor.getValue(1, 2) / 2.0 + splitStrainTensor.getValue(2, 1) / 2.0));
		eD.setValue(2, (splitStrainTensor.getValue(1, 3) / 2.0 + splitStrainTensor.getValue(3, 1) / 2.0));
		eD.setValue(3, (splitStrainTensor.getValue(2, 3) / 2.0 + splitStrainTensor.getValue(3, 2) / 2.0));
		Tensor tEd = (eD.pDOTp(eD));
		
		Tensor aux0 = eD.scale2(9.0 * k2 * k0k1 * eV);
//		double equivStrain = (Double) cv.get(SLFMMLeukartRamm.EQUIVALENT_STRAIN);
//		double aux1 = (2.0 / (3.0 * k0k1 * eV)) * equivStrain;
		double aux1 = (1.5 * k2 * tEd.getValue());
		double aux2 = (9.0 * k0k1 * k0k1 * eV * eV);
		double aux3 = (2.0 * Math.sqrt(aux1 + aux2));
		Tensor aux4 = aux0.scale2(1.0 / aux3);
		return (Tensor) aux4; // Implementing Unit Test
	}
}