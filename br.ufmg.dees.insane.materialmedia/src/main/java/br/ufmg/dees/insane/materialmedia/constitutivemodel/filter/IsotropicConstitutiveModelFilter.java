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

package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.phasefield.IsotropicConstitutiveModelPhaseFieldFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.phasefield.PhaseFieldConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DamageableMaterial;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * This class represents a unified constitutive model filter.
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class IsotropicConstitutiveModelFilter extends UnifiedConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String SDAMAGE = "SDAMAGE";

  public static final String TDAMAGE = "TDAMAGE";

  public static final String LOADING_FUNCTION = "LOADING_FUNCTION";

  public static final String KAPPA = "KAPPA";

  /** Constructs this Constitutive Model. */
  public IsotropicConstitutiveModelFilter() {

  }
   
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
	Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
	double damage = (Double) cv.get(IsotropicConstitutiveModelFilter.SDAMAGE);
	Tensor secantTensor = elasticTensor;
	double aux = 0.0;
	if ( ((DamageableMaterial)mat).isCoupledDegradationKey() == true) {
		double phi = (Double) cv.get(PhaseFieldConstitutiveModelFilter.PHI);
	    PhaseFieldGeneralMaterial material = (PhaseFieldGeneralMaterial) mat;
	    double gPhi = material.getG().getFunctionValue(phi);
	    if(gPhi > 1.0) {
	    	gPhi = 1.0;
	    }
	    aux = Math.sqrt((gPhi)) * Math.sqrt((1.0-damage));
	    cv.put(PhaseFieldConstitutiveModelFilter.COUPLED_INTEGRITY, aux);
	} else {
		aux = (1.0 - damage);
	}
	 secantTensor = secantTensor.scale(aux);
    return secantTensor;
  }
  
  //@Override
  public Tensor getSecantTensorOriginal(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    double damage = (Double) cv.get(IsotropicConstitutiveModelFilter.SDAMAGE);
    Tensor secantTensor = new Tensor(elasticTensor.scale(1.0 - damage));
    return secantTensor;
  }

  @Override
  public Tensor getSecantTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(cpm.getDualInternalVariablesOperatorTensor(mat.getPs()));
    double damage = (Double) cv.get(IsotropicConstitutiveModelFilter.SDAMAGE);
    Tensor secantTensor = new Tensor(elasticTensor.scale(1.0 - damage));
    return secantTensor;
  }

  @Override
  public Tensor getElasticTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(cpm.getDualInternalVariablesOperatorTensor(mat.getPs()));
    return elasticTensor;
  }
  
  /**
   * Computes the stress tensor.
   * 
   * @param am AnalysisModel
   * @param mat Material
   * @param cv Constitutive variables
   * @return the stress tensor
   */
  public Tensor computeStress(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor secantTensor = this.getSecantTensor(am, mat, cv);
    Tensor strainTensor = ((Tensor) cv.get(UnifiedConstitutiveModelFilter.STRAIN_TENSOR));
    Tensor stressTensor = secantTensor.ijkldotkl(strainTensor);
    return stressTensor;
  }
  
}