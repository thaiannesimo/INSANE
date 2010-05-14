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
package br.ufmg.dees.insane.materialMedia.constitutiveModel;

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ConstitutiveModelFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a unified constitutive model with a single loading function. 
 * @author Samuel Silva Penna  
 * @since 12/05/2010
 */
public class UCMSingleLoadingFunction extends ConstitutiveModel implements Serializable {

	private static final long serialVersionUID = 1L;

	/** The secant material properties.*/
	public static final String MAT_CS = "MAT_CS";

	/** The tangent material properties.*/
	public static final String MAT_CT = "MAT_CT";

	public static final double ZERO = 0.000000001;
	
	private UnifiedConstitutiveModelFilter filter; 

	/**Constructs this Constitutive Model.*/
	public UCMSingleLoadingFunction() {

	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "UnifiedConstitutiveModel";
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> mp) throws Exception {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		Tensor secantOperator = new Tensor(4); 
		secantOperator = filter.getSecantTensor(am, mat, cv);
		return filter.getReducedTensor(secantOperator, am, mat, cv);
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		Tensor tangentOperator = new Tensor(4); 
		Tensor secantOperator = filter.getSecantTensor(am, mat, cv); 
		Tensor loadingGrad = new Tensor(2);
		Tensor damageGrad = new Tensor(2);
		double hardSoft = 1.0;
		
		Tensor delta = damageGrad.ijVECkl(loadingGrad);
		Tensor deltaL = delta.scale(1.0/hardSoft);
		
		tangentOperator =  secantOperator.add2(deltaL); 
		
		return tangentOperator.getTensor();
	}

	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		throw new UnsupportedOperationException("Constituive model not valid!");
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfPreviousVariables() {
		throw new UnsupportedOperationException("This is not a valid parameter!");
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfVariables() {
		throw new UnsupportedOperationException("This is not a valid parameter!");
	}
	
	/** {@inheritDoc} */
	@Override
	public void check(AnalysisModel am) throws AnalysisModelNotValid {
		throw new UnsupportedOperationException("This is not a valid parameter!");
	}

	/** {@inheritDoc} */
	@Override
	public void check(Material mat) throws MaterialNotValid {
		throw new UnsupportedOperationException("This is not a valid parameter!");
	}

	/** {@inheritDoc} */
	@Override
	public boolean isCombinable(AnalysisModel am) {
		throw new UnsupportedOperationException("This is not a valid parameter!");
	}

	/**
	 * @return the filter
	 */
	public ConstitutiveModelFilter getFilter() {
		return ((UnifiedConstitutiveModelFilter)filter);
	}

	/**
	 * @param filter the filter to set
	 */
	public void setFilter(UnifiedConstitutiveModelFilter filter) {
		this.filter = filter;
	}

}
