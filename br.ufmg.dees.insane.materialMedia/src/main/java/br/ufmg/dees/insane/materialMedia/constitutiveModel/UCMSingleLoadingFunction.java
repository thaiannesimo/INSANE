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
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFEPCMVonMises;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFOCMSODamageDeBorstFilter;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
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
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		Tensor tangentOperator;
		Tensor secantOperator = new Tensor(this.getFilter().getSecantTensor(am, mat, cv));
		Tensor loadingGrad = new Tensor(this.getFilter().getLoadingFunctionPotential(am, mat, cv));
		Tensor damageGrad = new Tensor(this.getFilter().getInelasticPotential(am, mat, cv));
		double hardSoft = this.getFilter().getHardeningSofteningPotential(am, mat, cv).getElement(0, 0);
		Tensor delta = new Tensor(damageGrad.ijVECkl(loadingGrad));
		IMatrix r ;
		if(this.getFilter() instanceof ElastoPlasticConstitutiveModelFilter){
			if(((Double)cv.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER)) == 0.0){
				tangentOperator = new Tensor(secantOperator);
				r = am.reduceToMatrix(tangentOperator);
//				r = (am.getDualInternalVariablesOperator(mat.getPt()));
			}else{
//				IMatrix algorMod = (IMatrix) cv.get(ElastoPlasticConstitutiveModelFilter.ALGOR_MOD);
//				IVector v1 = ((SLFEPCMVonMises)this.getFilter()).getYieldGradStress(am, mat, cv, null);
//				IVector aux = algorMod.mul(v1);
//				r = new IMatrix(algorMod.getNumRow(),algorMod.getNumCol());
//				for (int i = 0; i < am.getNumberOfDualInternalVariables(); i++) {
//					for (int j = 0; j < am.getNumberOfDualInternalVariables(); j++) {
//						r.setElement(i, j, algorMod.getElement(i, j) - ((aux.getElement(i) * aux.getElement(j))*hardSoft) );
//					}
//				}
//				System.out.println("ln");
				Tensor aux = delta.scale2(hardSoft);
				Tensor aux1 = secantOperator.add2(aux);
				tangentOperator = new Tensor(aux1);
				r = am.reduceToMatrix(tangentOperator);
			}
		} else{
			tangentOperator = new Tensor(secantOperator.add2(delta.scale2(hardSoft)));
			r = am.reduceToMatrix(tangentOperator);
		}
		
		if (cv.containsKey(SLFOCMSODamageDeBorstFilter.TRANSFORMATION_MATRIX)) {
			IMatrix t = new IMatrix((IMatrix) cv.get(SLFOCMSODamageDeBorstFilter.TRANSFORMATION_MATRIX));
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
	public IMatrix mountCt(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		Tensor tangentOperator;
		Tensor secantOperator = this.getFilter().getSecantTensor(cpm, mat, cv);
		Tensor loadingGrad = new Tensor(this.getFilter().getLoadingFunctionPotential(null, mat, cv));
		Tensor damageGrad = new Tensor(this.getFilter().getInelasticPotential(cpm, mat, cv));
		double hardSoft = this.getFilter().getHardeningSofteningPotential(null, mat, cv).getElement(0, 0);
		Tensor delta = new Tensor(damageGrad.ijVECkl(loadingGrad));
		Tensor deltaL = new Tensor(delta.scale(hardSoft));
		tangentOperator = new Tensor(secantOperator.add2(deltaL));
		IMatrix r = cpm.reduceToMatrix(tangentOperator);
			
		IMatrix pointCoords = new IMatrix(3, 1);
		IPoint3d mpCoords = ((IPoint3d) cv.get(OnePointConstModel.COORDS));
		pointCoords.setElement(0, 0, mpCoords.getX());
		pointCoords.setElement(1, 0, mpCoords.getY());
		pointCoords.setElement(2, 0, mpCoords.getZ());
		IMatrix l = cpm.getInternalVariableOperator(null, null, null, pointCoords);
		IMatrix matProps = mat.getPt(cpm.toTensor((IVector) cv.get(OnePointConstModel.STRAINS)));
		
		IMatrix ct = new IMatrix(l.getNumCol(), l.getNumCol());
		IMatrix aux = new IMatrix(l.getNumCol(), l.getNumRow());
		aux.mulTransposeLeft(l, r);
		ct.mul(aux, l);
		cpm.modifyInternalVariableOperator(ct, matProps);
		return ct;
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
