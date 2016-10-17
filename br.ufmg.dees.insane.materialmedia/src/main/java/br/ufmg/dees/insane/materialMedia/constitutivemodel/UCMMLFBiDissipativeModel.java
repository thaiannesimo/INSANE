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

package br.ufmg.dees.insane.materialMedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a unified constitutive model with multiples loading
 * function.
 * 
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class UCMMLFBiDissipativeModel extends UnifiedConstitutiveModel implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public UCMMLFBiDissipativeModel() {

  }

  /** {@inheritDoc} */
  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    // int jact = (Integer)cv.get(MLFICMBiDissipativeDamageModelFilter.J_ACT);
    IMatrix r;
    // if(jact!=0){
    Tensor tangentOperator;
    Tensor secantOperator = new Tensor(this.getFilter().getSecantTensor(am, mat, cv));
    Tensor loadingGrad = new Tensor(this.getFilter().getLoadingFunctionPotential(am, mat, cv));
    Tensor damageGrad = new Tensor(this.getFilter().getInelasticPotential(am, mat, cv));
    Tensor hardSoft = this.getFilter().getHardeningSofteningPotential(am, mat, cv);
    Tensor delta = new Tensor(damageGrad.mijVECnkl(loadingGrad));
    Tensor deltaL = new Tensor(hardSoft.nmDOTnmijkl(delta));
    tangentOperator = new Tensor(secantOperator.add2(deltaL));
    r = am.reduceToMatrix(tangentOperator);
    // IMatrix rt = new IMatrix(r);
    // rt.transpose();
    // r.add(rt);
    // r.scale(0.5);

    // IMatrix aux =
    // am.reduceToMatrix(((MLFICMBiDissipativeDamageModelFilter)this.getFilter()).getTangentOperator(am,
    // mat, cv));
    // IMatrix rt1 = new IMatrix(aux);
    // rt1.transpose();
    // aux.add(rt1);
    // aux.scale(0.5);
    // r = aux;

    // }else{
    // Tensor secantOperator = new Tensor(this.getFilter().getSecantTensor(am,
    // mat, cv));
    // r = am.reduceToMatrix(secantOperator);
    // }

    return r;
  }

  /** {@inheritDoc} */
  @Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    this.getFilter().updateConstitutivesVariables(e, am, mat, cv, previous);
    Tensor s = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR);
    IVector stress = am.getActiveDualInternalVariablesVector(s.getTensor());
    return stress;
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
