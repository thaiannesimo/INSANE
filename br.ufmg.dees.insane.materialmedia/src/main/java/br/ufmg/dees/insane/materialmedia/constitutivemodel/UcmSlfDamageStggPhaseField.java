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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.compositefilter.UnifiedConstitutiveModelCompositeFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * This class represents a unified constitutive model damage and phase field.
 * @author Livia Ramos
 * @since 13/09/2020
 */
public class UcmSlfDamageStggPhaseField extends UnifiedConstitutiveModel implements Serializable, PhaseFieldConstitutiveModel {

  private static final long serialVersionUID = 1L;
  //private UnifiedConstitutiveModelCompositeFilter compositeFilter; //intead of creating this variable, I could do casts in my filter to call a composite filter?

  /** Constructs this Constitutive Model. */
  public UcmSlfDamageStggPhaseField() {
  }

@Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    Tensor tangentOperator;
    Tensor secantOperator = new Tensor(this.getFilter().getSecantTensor(am, mat, cv));
    Tensor loadingGrad = new Tensor(this.getFilter().getLoadingFunctionPotential(am, mat, cv));
    Tensor damageGrad = new Tensor(this.getFilter().getInelasticPotential(am, mat, cv));
    double hardSoft = this.getFilter().getHardeningSofteningPotential(am, mat, cv).getElement(0, 0);
    Tensor delta = new Tensor(damageGrad.ijveckl(loadingGrad)); // ijVECkl is replaced by tensProd
    IMatrix r;
    if (this.getFilter() instanceof ElastoPlasticConstitutiveModelFilter) {
      if (((Double) cv.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER)) == 0.0) {
        tangentOperator = new Tensor(secantOperator);
        r = am.reduceToMatrix(tangentOperator);
      } else {
        Tensor aux = delta.scale2(hardSoft);
        Tensor aux1 = secantOperator.add2(aux);
        tangentOperator = new Tensor(aux1);
        r = am.reduceToMatrix(tangentOperator);

        // r =
        // am.reduceToMatrix((Tensor)(((ElastoPlasticConstitutiveModelFilter)
        // this.getFilter()).getTangentConsistent(am, mat, cv)));
      }
    } else {
      tangentOperator = new Tensor(secantOperator.add2(delta.scale2(hardSoft)));
      r = am.reduceToMatrix(tangentOperator);
    }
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
    double hardSoft = this.getFilter().getHardeningSofteningPotential(am, mat, cv).getElement(0, 0);
    Tensor delta = new Tensor(damageGrad.ijveckl(loadingGrad));
    Tensor tangentOperator;
    if (this.getFilter() instanceof ElastoPlasticConstitutiveModelFilter) {
      if (((Double) cv.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER)) == 0.0) {
        tangentOperator = new Tensor(secantOperator);
      } else {
        Tensor aux = delta.scale2(hardSoft);
        Tensor aux1 = secantOperator.add2(aux);
        tangentOperator = new Tensor(aux1);
      }
    } else {
      tangentOperator = new Tensor(secantOperator.add2(delta.scale2(hardSoft)));
    }
    return tangentOperator;
  }
  
  //Is it necessary to override mountCt?
  //This method already exists in the class (UnifiedConstitutiveModel) --> see how to treat it
  @Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    IVector stress = super.mountDualInternalVariableVector(e, am, mat, cv, previous);
    /*UnifiedConstitutiveModelCompositeFilter compositeFilter = (UnifiedConstitutiveModelCompositeFilter) this.getFilter();
    compositeFilter.getFilterPf().historicalPfVariable(e, am, mat, cv, previous);*/
    this.getFilterPf().historicalPfVariable(e, am, mat, cv, previous);
    return stress; 
  }

  @Override
  public IMatrix mountPfCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
	/*UnifiedConstitutiveModelCompositeFilter compositeFilter = (UnifiedConstitutiveModelCompositeFilter) this.getFilter();
	IMatrix cTpF = compositeFilter.getFilterPf().mountPfCt(am, mat, cv);*/
	IMatrix cTpF = this.getFilterPf().mountPfCt(am, mat, cv);
    return cTpF;
  }

  @Override
  public IMatrix mountPfCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    /*UnifiedConstitutiveModelCompositeFilter compositeFilter = (UnifiedConstitutiveModelCompositeFilter) this.getFilter();
    IMatrix cSpF = compositeFilter.getFilterPf().mountPfCs(am, mat, cv);*/
	IMatrix cSpF = this.getFilterPf().mountPfCs(am, mat, cv);
    return cSpF;
  }

  @Override
  public void updatePfDualInternalVariable(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
	  //UnifiedConstitutiveModelCompositeFilter compositeFilter = (UnifiedConstitutiveModelCompositeFilter) this.getFilter();
	  //compositeFilter.getFilterPf().updatePfDualInternalVariable(e, am, mat, cv, previous);
	  this.getFilterPf().updatePfDualInternalVariable(e, am, mat, cv, previous);
    
  }
  
}