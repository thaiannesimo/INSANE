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
package br.ufmg.dees.insane.materialMedia.constitutiveModel.filter;

import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MicromorphicMaterial;
import br.ufmg.dees.insane.materialMedia.material.MixedDeviatoricVolumetricMicroPolarMazarsMaterial;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * A class representing a mixed deviatoric-volumetric isotropic damage model for 
 * micro-polar continua, based on the Mazars equivalent deformation. The direction 
 * of degradation for the constitutive operator A^S is represented by
 * 
 * Ma = -3 * Bk * K0 * Pv - 2 * Bg * G0 * PdSym - 2 * Ba * a0 * PdSkew
 * 
 * where K0 is the volumetric modulus, G0 the shear modulus, a0 the Cosserat 
 * shear modulus, Pv_ijkl = 1/3 id_ij id_kl the volumetric projector, 
 * PdSym_ijkl = IDSym_ijkl - Pv_ijkl the deviatoric symmetric projector, and 
 * PdSkew_ijkl = IDSkew_ijkl the deviatoric skew-symmetric projector. 
 * The factors Bk, Bg and Ba are reduction factors, varying from 1 to 0, and 
 * are used to mitigate the effect of the scalar damage variable on the different 
 * material moduli.
 * The direction of degradation of the constitutive operator C^S is represented by 
 * 
 * Mc = - Bg C^0
 * 
 * @author Lapo Gori
 * @since May 2016
 *
 */
public class MixedDeviatoricVolumetricMicroPolarMazars extends
		GeneralIsotropicConstitutiveModelFilter {


	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	public MixedDeviatoricVolumetricMicroPolarMazars() {
		// TODO Auto-generated constructor stub
	}

	
	/** {@inheritDoc} */
	public Tensor getSecantDegradation(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor secantDegradation = new Tensor(4, 6);
		
		//The elasticity modulus
		double e0 = ((MixedDeviatoricVolumetricMicroPolarMazarsMaterial) mat).getMaterialValues(Material.ELASTICITY);
		//The shear modulus
		double g0 = ((MixedDeviatoricVolumetricMicroPolarMazarsMaterial) mat).getMaterialValues(Material.SHEAR_MODULUS);
		//The Cosserat's shear modulus
		double a0 = ((MixedDeviatoricVolumetricMicroPolarMazarsMaterial) mat).getMaterialValues(MicromorphicMaterial.ALPHA);
		//The volumetric modulus
		double k0 = mat.getBulkModulus(am);
		
		
		return secantDegradation;
	}
}
