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
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFOCMFixedEPTScalarDamageFilter;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a unified constitutive model with a single loading function. 
 * @author Samuel Silva Penna  
 * @since 12/05/2010
 */
public class UCMSingleLoadingFunction extends UnifiedConstitutiveModel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**Constructs this Constitutive Model.*/
	public UCMSingleLoadingFunction() {

	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		Tensor secantOperator = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs())); 
		return am.getReducedTensor(secantOperator);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		Tensor secantOperator = new Tensor(this.getFilter().getSecantTensor(am, mat, cv)); 
		IMatrix c = am.getReducedTensor(secantOperator);
		if(cv.containsKey(SLFOCMFixedEPTScalarDamageFilter.TRANSFORMATION_MATRIX)){
			IMatrix t = new IMatrix((IMatrix)cv.get(SLFOCMFixedEPTScalarDamageFilter.TRANSFORMATION_MATRIX));
			IMatrix tt = new IMatrix(t);
			tt.transpose();
			tt.mul(c);
			tt.mul(t);
			c = tt;
		}
		return c;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		Tensor tangentOperator; 
		Tensor secantOperator = new Tensor(this.getFilter().getSecantTensor(am, mat, cv)); 
		Tensor loadingGrad = new Tensor(this.getFilter().getLoadingFunctionPotential(am, mat, cv));
		Tensor damageGrad = new Tensor(this.getFilter().getInelasticPotential(am, mat, cv));
		double hardSoft = this.getFilter().getHardeningSofteningPotential(am, mat, cv).getElement(0, 0);
		Tensor delta= new Tensor(damageGrad.ijVECkl(loadingGrad));
		Tensor deltaL = new Tensor(delta.scale(hardSoft));
		tangentOperator =  new Tensor(secantOperator.add2(deltaL)); 
		IMatrix r = am.getReducedTensor(tangentOperator); 
		if(cv.containsKey(SLFOCMFixedEPTScalarDamageFilter.TRANSFORMATION_MATRIX)){
			IMatrix t = new IMatrix((IMatrix)cv.get(SLFOCMFixedEPTScalarDamageFilter.TRANSFORMATION_MATRIX));
			IMatrix tt = new IMatrix(t);
			tt.transpose();
			tt.mul(r);
			tt.mul(t);
			r = tt;
		}
		return r;
	}

	/** {@inheritDoc} */
	@Override
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		this.getFilter().updateConstitutivesVariables(e, am, mat, cv, previous);
		IMatrix secantTensor = this.mountCs(am, mat, cv);
		IVector stress = secantTensor.mul(e);
		return stress;
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		this.getFilter().init(previous, cv, am, mat);
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		this.getFilter().update(previous, cv);
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfPreviousVariables() {
		return this.getFilter().getNumberOfPreviousVariables();
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfVariables() {
		return this.getFilter().getNumberOfVariables();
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

}
