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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * This class represents a unified constitutive model with a single loading function and phase-field using the staggered solver.
 * @author Livia Ramos
 * @since 17/09/2020
 * @version 17/09/2020
 */
public class UcmSingleLoadingFunctionStaggeredAmorPhaseFieldYin2020 extends UcmSingleLoadingFunctionStaggeredPhaseFieldYin2020 implements Serializable, PhaseFieldConstitutiveModel {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public UcmSingleLoadingFunctionStaggeredAmorPhaseFieldYin2020() {
  }
  
 //this method needs to be adapted for deviatoric-volumetric split
  public void historicalVariable(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {  
    //Calculating psi0
    double elasticity = (Double) mat.getMaterialValues(Material.ELASTICITY);
    double v = (Double) mat.getMaterialValues(Material.POISSON);
    double lambda = elasticity * v / ((1 + v) * (1 - 2 * v));
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(am.getActiveInternalVariablesTensor(e));
    IMatrix values = r3.getD();
    double tr = values.getElement(0, 0) + values.getElement(1, 1) + values.getElement(2, 2);
    double psi0 = 0.5 * lambda * tr * tr;
    double ei2 = values.getElement(0, 0) * values.getElement(0, 0) + values.getElement(1, 1) * values.getElement(1, 1) + values.getElement(2, 2) * values.getElement(2, 2);
    double mi = (Double) mat.getShearModulus();
    psi0 = psi0 + mi * ei2;
    cv.put(ElastoPlasticConstitutiveModelFilter.PSI_0, psi0);
    
    //Computing historical variable (elastic portion)
    double ycur = psi0;
    double yElasticMax = (Double)previous.get(ElastoPlasticConstitutiveModelFilter.Y_MAX);
    if (ycur > yElasticMax) {
      cv.put(ElastoPlasticConstitutiveModelFilter.Y_MAX, ycur);
    } else {
      cv.put(ElastoPlasticConstitutiveModelFilter.Y_MAX, yElasticMax);
    }
    yElasticMax = (Double)cv.get(ElastoPlasticConstitutiveModelFilter.Y_MAX);
        
    //For a historical based solver - Computing historical variable 
    cv.put(ElastoPlasticConstitutiveModelFilter.Y, yElasticMax);
  }

}