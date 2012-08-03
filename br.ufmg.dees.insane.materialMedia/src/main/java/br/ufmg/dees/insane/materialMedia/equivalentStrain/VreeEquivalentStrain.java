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

import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.materialMedia.material.Leukart;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents the de Vree's Equivalent Strain.
 * @author Anderson Renato Vobornik Wolenski
 * @since 02/08/2012
 * @version 02/08/2012, last modified August 2012
 */
public class VreeEquivalentStrain extends VDSplitEqvStrain implements Serializable {

	private static final long serialVersionUID = 1L;

	
	/** 
	 * Constructs one null VreeEquivalentStrain for Constitutive Model based in Equivalent Strains.
	 */
	public VreeEquivalentStrain() {
	}


	/** {@inheritDoc} */
	public double getEquivalentStrain(Tensor eqvStrain, Tensor eV, Tensor eD, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {

		double k0k1 = ((Leukart) mat).getK0K1();
		double k2 = ((Leukart) mat).getK2();

		double aux0 = (3.0 * k0k1 * eV.getElement(0, 0));

		double aux1 = (9.0 * k0k1 * k0k1 * eV.getElement(0, 0) * eV.getElement(0, 0));

		Tensor aux2 = (eD.pDOTp(eD));
		double aux3 = (1.5 * k2 * aux2.getElement(0, 0));

		double aux4 = aux0 * Math.sqrt(aux1 + aux3);

		return (Double) aux4; // Implementing Unit Test
	}
	
	
	/** {@inheritDoc} */
	public double getDerEqvStrainEv(Tensor eqvStrain, Tensor eV, Tensor eD, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {

		double k0k1 = ((Leukart) mat).getK0K1();
		double k2 = ((Leukart) mat).getK2();
		
		Tensor tEd = (eD.pDOTp(eD));
		double aux0 = 3.0 * k0k1 * (k2 * tEd.getElement(0, 0) + 12 * k0k1 * k0k1 * eV.getElement(0, 0) * eV.getElement(0, 0));

		double aux1 = (4.0 * k0k1 * k0k1 * eV.getElement(0, 0) * eV.getElement(0, 0));

		double aux2 = (1.5 * k2 * tEd.getElement(0, 0));

		double aux3 =  aux0 / Math.sqrt(aux1 + aux2);
				
		return (Double) aux3;  // Implementing Unit Test
	}


	/** {@inheritDoc} */
	public double getDerEqvStrainEd(Tensor eqvStrain, Tensor eV, Tensor eD, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {

		double k0k1 = ((Leukart) mat).getK0K1();
		double k2 = ((Leukart) mat).getK2();

		double aux0 = (9.0 * k2 * k0k1 * eD.getElement(0, 0) * eV.getElement(0, 0));
		
		double aux1 = (2.0 / (3.0*k0k1*eV.getElement(0, 0))) * this.getEquivalentStrain(eqvStrain, eV, eD, cpm, mat, cv);

		double aux2 = aux0 / aux1;
				
		return (Double) aux2;  // Implementing Unit Test
	}

}
