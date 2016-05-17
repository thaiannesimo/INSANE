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
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * A class representing a general isotropic constitutive model, where the secant constitutive operator 
 * is represented as the sum of the initial constitutive operator (E^0) and of the degradation direction (M) scaled 
 * with a certain parameters depending on a scalar damage variable (F(D)).
 * 
 * E^S = E^0 + F(D) * M
 * 
 * @author Lapo Gori
 * @since May 2016
 *
 */
public class GeneralIsotropicConstitutiveModelFilter extends SLFConstitutiveModelFilter {

	private static final long serialVersionUID = 1L;
	
	public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

	/**
	 * 
	 */
	public GeneralIsotropicConstitutiveModelFilter() {
		// TODO Auto-generated constructor stub
	}

	/**
	 * For the GeneralIsotropicConstitutiveModelFilter, the inelastic potential, i.e., the 
	 * direction of degradation for the degrading part of the 
	 * stress rate tensor, is represented as the contraction of the direction of degradation of 
	 * the secant constitutive operator with the strain tensor.
	 * 
	 * @param am The analysis model.
	 * @param mat The material model.
	 * @param cv The constitutives variables.
	 * @return The Inelastic Potential tensor.
	 */
	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor secantDirection = this.getSecantDegradation(am, mat, cv);
		Tensor strainTensor = new Tensor(((Tensor) cv.get(GeneralIsotropicConstitutiveModelFilter.STRAIN_TENSOR)));
		Tensor m = new Tensor(secantDirection.ijklDOTkl(strainTensor));
		return m;
	}
	
	/**
	 * Returns the direction of degradation of the secant constitutive operator.
	 * @param am The analysis model.
	 * @param mat The material model.
	 * @param cv The constitutives variables.
	 * @return The direction of degradation of the secant constitutive operator
	 */
	public Tensor getSecantDegradation(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		throw new UnsupportedOperationException("Operation not supported");
	}
	
}
