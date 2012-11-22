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

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.materialMedia.equivalentStrain.EquivalentStrain;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a Microplane Constitutive Model Filter.
 * 
 * @author Anderson Renato Vobornik Wolenski, Samuel Penna, Roque Pitangueira
 * @since 19/07/2012
 * @version 22/11/2012, last modified November 2012
 */
public abstract class MicroplaneConstitutiveModelFilter extends UnifiedConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	/** The Stress Vector of a microplane. */
	public static final String STRESS = "STRESS";

	/** The Strain Vector of a microplane. */
	public static final String STRAINS = "STRAINS";

	/** The normal vector of a microplane. */
	public static final String NORMAL = "NORMAL"; // Mover esta chave para o ponto Material (MaterialPointLeukart)

	/** The Equivalent Strain of a microplane. */
	private EquivalentStrain equivalentStrain;

	/**
	 * Constructs one null MicroplaneConstitutiveModelFilter.
	 */
	public MicroplaneConstitutiveModelFilter() {
	}

	/**
	 * Returns the Equivalent Strain of this filter.
	 * 
	 * @return The EquivalentStrain of this filter.
	 */
	public EquivalentStrain getEquivalentStrain() {
		return equivalentStrain;
	}

	/**
	 * Sets the Equivalent Strain of this filter.
	 * 
	 * @param equivalentStrain The EquivalentStrain of this filter.
	 */
	public void setEquivalentStrain(EquivalentStrain equivalentStrain) {
		this.equivalentStrain = equivalentStrain;
	}
	
	/** 
	 * This method split the Strain Tensor, and throws the exception, if necessary.
	 * 
	 * @param cpm The Continuous Point Model.
	 * @param strainTensor The Second Order Strain Tensor.
	 * @param cv Constitutive Variables.
	 * @return splitStrain Returns the split of the Strain Tensor.
	 * @throws Exception - An Exception can be thrown.
	 */
	public abstract IVector getSplitStrain(Tensor strainTensor, ContinuousPointModel cpm, HashMap<Object, Object> cv) throws Exception;

//	/** 
//	 * This method calculated the Volumetric Parcel of the Strain Tensor, and throws the exception, if necessary.
//	 * 
//	 * @param cpm The ContinuousPointModel.
//	 * @param strainTensor The Second Order Strain Tensor.
//	 * @return eV Returns the Volumetric Parcel of the Zero Order Strain Tensor.
//	 * @throws Exception - An Exception can be thrown.
//	 */
//	public abstract Tensor getVolumetricStrain(Tensor strainTensor, ContinuousPointModel cpm) throws Exception;

//	/** 
//	 * This method calculated the Deviatoric Parcel of the Strain Tensor, and throws the exception, if necessary.
//	 * 
//	 * @param cpm The Continuous Point Model.
//	 * @param strainTensor The Second Order Strain Tensor.
//	 * @param cv Constitutive Variables.
//	 * @return eD Returns the Deviatoric Parcel of the First Order Strain Tensor.
//	 * @throws Exception - An Exception can be thrown.
//	 */
//	public abstract Tensor getDeviatoricStrain(Tensor strainTensor, ContinuousPointModel cpm, HashMap<Object, Object> cv) throws Exception;
}