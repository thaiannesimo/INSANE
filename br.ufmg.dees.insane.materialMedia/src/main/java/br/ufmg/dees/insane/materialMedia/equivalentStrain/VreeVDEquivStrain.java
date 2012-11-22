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

import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneMaterial;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents the de Vree's Equivalent Strain.
 * 
 * @author Anderson Renato Vobornik Wolenski, Samuel Penna, Roque Pitangueira
 * @since 02/08/2012
 * @version 18/11/2012, last modified November 2012
 */
public class VreeVDEquivStrain extends VDSplitEqvStrain implements Serializable {

	private static final long serialVersionUID = 1L;

	/** The value of used zero to verify the loading. */
	private final double zero = 1.0e-10;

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
	public double getEquivalentStrain(IVector splitStrain, Material mat) {
		double k0k1 = this.getk0k1(mat);
		double k2 = this.getk2(mat);

		double eV = splitStrain.getElement(0);
		double aux0 = 3.0 * k0k1 * eV;
		double aux1 = aux0 * aux0;
		Tensor eD = new Tensor(1);
		eD.setValue(1, splitStrain.getElement(1));
		eD.setValue(2, splitStrain.getElement(2));
		eD.setValue(3, splitStrain.getElement(3));
		double tEd = eD.pDOTp(eD).getValue();

		double aux2 = 1.5 * k2 * tEd;
		double aux3 = aux0 + Math.sqrt(aux1 + aux2);
		return aux3;
	}

	/** {@inheritDoc} */
	public double getDerEqvStrainEv(IVector splitStrain, Material mat) {
		double k0k1 = this.getk0k1(mat);

		double eV = splitStrain.getElement(0);
		Tensor eD = new Tensor(1);
		eD.setValue(1, splitStrain.getElement(1));
		eD.setValue(2, splitStrain.getElement(2));
		eD.setValue(3, splitStrain.getElement(3));
		double tEd = eD.pDOTp(eD).getValue();

		double aux3 = 0.0;
		if (eV < this.zero) {  // Avaliar este if com eD == 0.0
			aux3 = 3.0 * k0k1;
		} else if (eV > this.zero & tEd < this.zero) {  // Avaliar este if com eD == 0.0
			double aux0 = 3.0 * k0k1;
			double aux1 = aux0 * aux0 * eV;
			double aux2 = aux1 * eV;
			aux3 = aux0 + (aux1 / Math.sqrt(aux2));
		} else {
			double aux0 = 3.0 * k0k1;
			double aux1 = aux0 * aux0 * eV;
			double aux2 = this.getEquivalentStrain(splitStrain, mat) - (3.0 * k0k1 * eV);
			aux3 = aux0 + (aux1 / aux2);
		}
		return aux3;
	}

	/** {@inheritDoc} */
	public Tensor getDerEqvStrainEd(IVector splitStrain, Material mat) {
		double k0k1 = this.getk0k1(mat);
		double k2 = this.getk2(mat);

		double eV = splitStrain.getElement(0);
		Tensor eD = new Tensor(1);
		eD.setValue(1, splitStrain.getElement(1));
		eD.setValue(2, splitStrain.getElement(2));
		eD.setValue(3, splitStrain.getElement(3));

		Tensor aux3 = new Tensor(1);
		if (eD.getValue(1) < this.zero & eD.getValue(2) < this.zero & eD.getValue(3) < this.zero || eV < this.zero) { // Avaliar este if com eD == 0.0
			aux3.setZero();
		} else {
			Tensor aux1 = eD.scale2(3.0 * k2);
			double aux2 = this.getEquivalentStrain(splitStrain, mat) - 3.0 * k0k1 * eV;
			aux3 = aux1.scale2(1.0 / (2.0 * aux2));
		}
		return aux3;
	}
}