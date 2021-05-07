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

package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * This class represents a unified constitutive model damage and phase field.
 * @author Livia Ramos
 * @since 12/04/2020
 */
public class UcmMlfDamageStggPhaseField extends UnifiedCompoundConstitutiveModel implements Serializable, PhaseFieldConstitutiveModel  {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public UcmMlfDamageStggPhaseField() {

  }
  
  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    Tensor secantOperator = this.getFilter().getSecantTensor(am, mat, cv);
    IMatrix c = am.reduceToMatrix(secantOperator);
    if (cv.containsKey(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX)) {
      IMatrix t = new IMatrix((IMatrix) cv.get(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX));
      IMatrix tt = new IMatrix(t);
      tt.transpose();
      tt.mul(c);
      tt.mul(t);
      c = tt;
    }
    if (cv.containsKey("ELEMENT_TRANSFORMATION_MATRIX")) {
      IMatrix t = new IMatrix((IMatrix) cv.get("ELEMENT_TRANSFORMATION_MATRIX"));
      IMatrix tt = new IMatrix(t);
      tt.transpose();
      tt.mul(c);
      tt.mul(t);
      c = tt;
    }
    return c;
  }

  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    Tensor tangentOperator;
    Tensor secantOperator = new Tensor(this.getFilter().getSecantTensor(am, mat, cv));
      
    Tensor loadingGrad = new Tensor(this.getFilter().getLoadingFunctionPotential(am, mat, cv));
    Tensor damageGrad = new Tensor(this.getFilter().getInelasticPotential(am, mat, cv));
    Tensor hardSoft = this.getFilter().getHardeningSofteningPotential(am, mat, cv);
    Tensor delta = new Tensor(damageGrad.mijvecnkl(loadingGrad));
    Tensor deltaL = new Tensor(hardSoft.nmdotnmijkl(delta));
    tangentOperator = new Tensor(secantOperator.add2(deltaL));
        
    IMatrix r = am.reduceToMatrix(tangentOperator);
    if (cv.containsKey(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX)) {
      IMatrix t = new IMatrix((IMatrix) cv.get(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX));
      IMatrix tt = new IMatrix(t);
      tt.transpose();
      tt.mul(r);
      tt.mul(t);
      r = tt;
    }
    if (cv.containsKey("ELEMENT_TRANSFORMATION_MATRIX")) {
      IMatrix t = new IMatrix((IMatrix) cv.get("ELEMENT_TRANSFORMATION_MATRIX"));
      IMatrix tt = new IMatrix(t);
      tt.transpose();
      tt.mul(r);
      tt.mul(t);
      r = tt;
    }
    if (this.getFilter().isSymmetrized()) {
      IMatrix rt = new IMatrix(r);
      rt.transpose();
      r.add(rt);
      r.scale(0.5);
    }
    return r;
  }
  
  @Override
  public Tensor mountCtTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor secantOperator = this.getFilter().getSecantTensor(am, mat, cv);
    secantOperator = am.getDualInternalVariablesOperatorTensorExpanded(secantOperator);
    Tensor loadingGrad = new Tensor(this.getFilter().getLoadingFunctionPotential(am, mat, cv));
    Tensor damageGrad = new Tensor(this.getFilter().getInelasticPotential(am, mat, cv));
    Tensor hardSoft = this.getFilter().getHardeningSofteningPotential(am, mat, cv);
    Tensor delta = new Tensor(damageGrad.mijvecnkl(loadingGrad));
    Tensor deltaL = new Tensor(hardSoft.nmdotnmijkl(delta));
    Tensor tangentOperator = new Tensor(secantOperator.add2(deltaL));
    return tangentOperator;
  }

  @Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    IVector stress = super.mountDualInternalVariableVector(e, am, mat, cv, previous);
    this.getFilterPf().historicalPfVariable(e, am, mat, cv, previous);
    return stress; 
  }

  @Override
  public IMatrix mountPfCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
	IMatrix cTpF = this.getFilterPf().mountPfCt(am, mat, cv);
    return cTpF;
  }

  @Override
  public IMatrix mountPfCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
	IMatrix cSpF = this.getFilterPf().mountPfCs(am, mat, cv);
    return cSpF;
  }

  @Override
  public void updatePfDualInternalVariable(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
	  this.getFilterPf().updatePfDualInternalVariable(e, am, mat, cv, previous);
    
  }

}