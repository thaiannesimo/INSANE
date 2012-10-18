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
 * @version 18/10/2012, last modified October 2012
 */
public class VreeVDEquivStrain extends VDSplitEqvStrain implements Serializable {

	private static final long serialVersionUID = 1L;
	
	/** 
	 * Constructs one null VreeEquivalentStrain for Constitutive Model based in Equivalent Strains.
	 */
	public VreeVDEquivStrain() {
	}

	/** 
	 * Returns one from the parameters that defines the equivalent strain described for modified von Mises.
	 * 
	 * @param mat Material
	 * @return One from the parameters that defines the equivalent strain described for modified von Mises.
	 */
	private double getk0k1(Material mat) {
		double ratio = mat.getMaterialValues(MicroplaneMaterial.RATIO);
		double poisson = mat.getMaterialValues(Material.POISSON);
		double k0k1 = (ratio - 1.0) / (2.0 * ratio * (1.0 - 2.0 * poisson));
		return k0k1;
	}
	
	/** 
	 * Returns one from the parameters that defines the equivalent strain described for modified von Mises.
	 * 
	 * @param mat Material
	 * @return One from the parameters that defines the equivalent strain described for modified von Mises.
	 */
	private double getk2(Material mat) {
		double ratio = mat.getMaterialValues(MicroplaneMaterial.RATIO);
		double poisson = mat.getMaterialValues(Material.POISSON);
		double k2 = 3.0 / (ratio * Math.pow((1.0 + poisson), 2));
		return k2;
	}
	
	/** {@inheritDoc} */
	public double getEquivalentStrain(Tensor splitStrainTensor, Material mat) {
		double k0k1 = this.getk0k1(mat);
		double k2 = this.getk2(mat);
		
		double eV = splitStrainTensor.getValue(1, 1);
//		double eV = (splitStrainTensor.getValue(1, 1) + splitStrainTensor.getValue(2, 2) + splitStrainTensor.getValue(3, 3));
		double aux0 = (3.0 * k0k1 * eV);
		double aux1 = (9.0 * k0k1 * k0k1 * eV * eV);

		Tensor eD = new Tensor(1);
		eD.setValue(1, splitStrainTensor.getValue(2, 2));
		eD.setValue(2, (splitStrainTensor.getValue(1, 2) / 2.0 + splitStrainTensor.getValue(2, 1) / 2.0));
		eD.setValue(3, splitStrainTensor.getValue(3, 3));
//		eD.setValue(1, (splitStrainTensor.getValue(1, 2) / 2.0 + splitStrainTensor.getValue(2, 1) / 2.0));
//		eD.setValue(2, (splitStrainTensor.getValue(1, 3) / 2.0 + splitStrainTensor.getValue(3, 1) / 2.0));
//		eD.setValue(3, (splitStrainTensor.getValue(2, 3) / 2.0 + splitStrainTensor.getValue(3, 2) / 2.0));
		
		Tensor aux2 = (eD.pDOTp(eD));
		double aux3 = (1.5 * k2 * aux2.getValue());
		double aux4 = aux0 * Math.sqrt(aux3 + aux1);
		return (Double) aux4; // Implementing Unit Test
	}
	
	/** {@inheritDoc} */
	public double getDerEqvStrainEv(Tensor splitStrainTensor, Material mat) {
		double k0k1 = this.getk0k1(mat);
		double k2 = this.getk2(mat);

		double eV = splitStrainTensor.getValue(1, 1);

		Tensor eD = new Tensor(1);
		eD.setValue(1, splitStrainTensor.getValue(2, 2));
		eD.setValue(2, (splitStrainTensor.getValue(1, 2) / 2.0 + splitStrainTensor.getValue(2, 1) / 2.0));
		eD.setValue(3, splitStrainTensor.getValue(3, 3));
		Tensor tEd = eD.pDOTp(eD);

		double aux0 = 3.0 * k0k1 * (k2 * tEd.getValue() + (12 * k0k1 * k0k1 * eV * eV));
		double aux1 = (2.0 / 3.0) * k2 * tEd.getValue();
		double aux2 = 4.0 * k0k1 * k0k1 * eV * eV;
		double aux3 =  aux0 / Math.sqrt(aux1 + aux2);
		return (Double) aux3; // Implementing Unit Test
	}

	/** {@inheritDoc} */
	public Tensor getDerEqvStrainEd(Tensor splitStrainTensor, Material mat, HashMap<Object, Object> cv) { // Retirar parametro cv
		double k0k1 = this.getk0k1(mat);
		double k2 = this.getk2(mat);
		
		double eV = splitStrainTensor.getValue(1, 1);
		
		Tensor eD = new Tensor(1);
		eD.setValue(1, splitStrainTensor.getValue(2, 2));
		eD.setValue(2, (splitStrainTensor.getValue(1, 2) / 2.0 + splitStrainTensor.getValue(2, 1) / 2.0));
		eD.setValue(3, splitStrainTensor.getValue(3, 3));
		
		Tensor aux0 = eD.scale2(9.0 * k2 * k0k1 * eV);
		double aux1 = (2.0 / (3.0 * k0k1 * eV));
		double aux2 = this.getEquivalentStrain(splitStrainTensor, mat);
		Tensor aux3 = aux0.scale2(aux1 / aux2);
		return (Tensor) aux3; // Implementing Unit Test
	}
}