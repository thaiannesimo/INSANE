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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/**
 * A class representing a general isotropic constitutive model, where the secant
 * constitutive operator is represented as the sum of the initial constitutive
 * operator (E^0) and of the degradation direction (M) scaled with a certain
 * parameters depending on a scalar damage variable (F(D)).
 * 
 * E^S = E^0 + F(D) * M
 * 
 * @author Lapo Gori
 * @since May 2016
 *
 */
public class SLFGeneralIsotropicConstitutiveModelFilter extends SLFConstitutiveModelFilter {

  private static final long serialVersionUID = 1L;

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  /**
   * 
   */
  public SLFGeneralIsotropicConstitutiveModelFilter() {
    // TODO Auto-generated constructor stub
  }

  /**
   * For the GeneralIsotropicConstitutiveModelFilter, the inelastic potential,
   * i.e., the direction of degradation for the degrading part of the stress
   * rate tensor, is represented as the contraction of the direction of
   * degradation of the secant constitutive operator with the strain tensor.
   * 
   * @param am The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return The Inelastic Potential tensor.
   */
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor secantDirection = this.getSecantDegradation(am, mat, cv);
    Tensor strainTensor = new Tensor(((Tensor) cv.get(SLFGeneralIsotropicConstitutiveModelFilter.STRAIN_TENSOR)));
    Tensor m = new Tensor(secantDirection.ijkldotkl(strainTensor));
    return m;
  }

  /**
   * Returns the direction of degradation of the secant constitutive operator.
   * 
   * @param am The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return The direction of degradation of the secant constitutive operator
   */
  public Tensor getSecantDegradation(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the secant (generalized) constitutive operator according to the
   * expression
   * 
   * E^S = E^0 + F(D) * M
   * 
   * where "M" is the direction of degradation of the secant operator
   * (getSecantDegradation) and "F(D)" is a scaling function depending on a
   * single damage variable.
   * 
   * @param am The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return The secant operator
   */
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    double fD = this.getIsotropicScalingFunction(am, mat, cv);
    Tensor m = this.getSecantDegradation(am, mat, cv);

    Tensor secantTensor = new Tensor(elasticTensor.add2(m.scale2(fD)));
    return secantTensor;
  }

  /**
   * Returns the scaling function F(D) appearing in the equation
   * 
   * E^S = E^0 + F(D) * M
   * 
   * Such function depends on a single damage variable "D", and must be
   * specified for each peculiar filter.
   * 
   * @param am The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return The scaling function.
   */
  public double getIsotropicScalingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    throw new UnsupportedOperationException("Operation not supported");
  }

}
