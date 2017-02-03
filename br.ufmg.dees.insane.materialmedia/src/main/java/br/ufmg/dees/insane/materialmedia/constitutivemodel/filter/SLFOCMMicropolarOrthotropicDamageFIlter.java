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

import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GeneralizedContinuum;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * Class representing an orthotropic damage model for micropolar media 
 * based on a single loading function. 
 * 
 * @author Lapo Gori
 * @since february 2017
 *
 */
public class SLFOCMMicropolarOrthotropicDamageFIlter extends SLFConstitutiveModelFilter {

  /**
   * 
   */
  private static final long serialVersionUID = 1L;
  /**
   * The generalized strain tensor <b>Gamma</b>, a second-order 
   * order tensor with dimension 6.
   */
  public static final String GENERALIZED_STRAIN_TENSOR = "GENERALIZED_STRAIN_TENSOR";
  /**
   * The strain tensor <b>gamma</b> the local system, i.e., the 
   * principal system of its symmetric part.
   */
  public static final String LOCAL_STRAIN_TENSOR = "LOCAL_STRAIN_TENSOR";
  /**
   * The micro-curvature tensor <b>kappa</b> in the local system, i.e., 
   * the principal system of the symmetric part of the strain tensor.
   */
  public static final String LOCAL_MICROCURVATURE_TENSOR = "LOCAL_MICROCURVATURE_TENSOR";

  /**
   * 
   */
  public SLFOCMMicropolarOrthotropicDamageFIlter() {
    // TODO Auto-generated constructor stub
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter#getSecantTensor(br.ufmg.dees.insane.analysismodel.AnalysisModel, br.ufmg.dees.insane.materialmedia.material.Material, java.util.HashMap)
   */
  @Override
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    //Scalar damage variable
    double damage = (Double) cv.get(SLFOCMMicropolarOrthotropicDamageFIlter.SDAMAGE);
    double w1 = Math.sqrt(1.0 - damage);
    //Micropolar elastic tensors
    Tensor elasticTensorA = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs(), 1));
    Tensor elasticTensorC = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs(), 2));
    /*
     * The second-order squared integrity tensor 
     * 
     * w = | sqrt(1 - D)  0  0 |
     *     |     0        1  0 |
     *     |     0        0  1 |
     */
    Tensor w = new Tensor(2, 3);
    w.setValue(1, 1, w1); 
    w.setValue(2, 2, 1.0);
    w.setValue(3, 3, 1.0);
    
    /*
     * The fourth-order integrity tensor, obtained as a 
     * product-type symmetrization of the stress tensor 
     * using a second-order integrity tensor as:
     * 
     * alpha_ijkl = w_ik w_lj
     */
    Tensor alpha = w.ikVEClj(w);
    
    Tensor secantTensor = new Tensor(4, 6);
    Tensor secantTensorA = new Tensor(4, 3);
    Tensor secantTensorC = new Tensor(4, 3);

    /*
     * Secant tensor as: 
     * 
     * As = alpha * A0 * alphaT, As_ijkl = alpha_ijmn A0_mnrs alpha_klrs
     * 
     */
    secantTensorA = alpha.ijmnDOTmnkl(elasticTensorA.ijmnDOTklmn(alpha));
    secantTensorC = alpha.ijmnDOTmnkl(elasticTensorC.ijmnDOTklmn(alpha));
    
    ((GeneralizedContinuum) am).setSubTensor(secantTensor, secantTensorA, 1);
    ((GeneralizedContinuum) am).setSubTensor(secantTensor, secantTensorC, 2);

    return secantTensor;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter#getInelasticPotential(br.ufmg.dees.insane.analysismodel.AnalysisModel, br.ufmg.dees.insane.materialmedia.material.Material, java.util.HashMap)
   */
  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    // Scalar damage variable
    double damage = (double) cv.get(SLFOCMMicropolarOrthotropicDamageFIlter.SDAMAGE);
    //Micropolar elastic tensors
    Tensor elasticTensorA = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs(), 1));
    Tensor elasticTensorC = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs(), 2));
    //Micropolar deformation operators
//    Tensor generalizedStrainTensor = (Tensor) cv.get(SLFOCMMicropolarOrthotropicDamageFIlter.GENERALIZED_STRAIN_TENSOR);
//    Tensor gamma = ((GeneralizedContinuum) am).getSubTensor(generalizedStrainTensor, 1);
//    Tensor kappa = ((GeneralizedContinuum) am).getSubTensor(generalizedStrainTensor, 2);
    Tensor gamma = (Tensor) cv.get(SLFOCMMicropolarOrthotropicDamageFIlter.LOCAL_STRAIN_TENSOR);
    Tensor kappa = (Tensor) cv.get(SLFOCMMicropolarOrthotropicDamageFIlter.LOCAL_MICROCURVATURE_TENSOR);
    
    /*
     * The second-order squared integrity tensor 
     * 
     * w = | sqrt(1 - D)  0  0 |
     *     |     0        1  0 |
     *     |     0        0  1 |
     */
    Tensor w = new Tensor(2, 3);
    w.setValue(1, 1, Math.sqrt(1.0 - damage)); 
    w.setValue(2, 2, 1.0);
    w.setValue(3, 3, 1.0);
    
    /*
     * Derivative with respect to the damage variable of the 
     * second-order squared integrity tensor:
     * 
     * dw = | - 1 / (2 sqrt(1 - D))  0  0  |
     *      |            0           0  0  |
     *      |            0           0  0  |
     * 
     */
    Tensor dw = new Tensor(2, 3);
    dw.setValue(1, 1, - 1.0 / (2.0 * Math.sqrt(1.0 - damage)));
    
    /*
     * The fourth-order integrity tensor, obtained as a 
     * product-type symmetrization of the stress tensor 
     * using a second-order integrity tensor as:
     * 
     * alpha_ijkl = w_ik w_lj
     */
    Tensor alpha = w.ikVEClj(w);
    
    /*
     * The derivative of the tensor alpha
     * 
     * dalpha_ijkl = dw_ik w_lj + w_ik dw_lj
     * 
     */
    Tensor dalpha = dw.ikVEClj(w);
    dalpha.add(w.ikVEClj(dw));
    
    /*
     * Directions of degradation of the constitutive operators:
     * 
     * Ma* = dalpha * A0 * alphaT + alpha * A0 * dalphaT, 
     * Ma*_ijkl = dalpha_ijmn A0_mnrs * alpha_klrs + alpha_ijmn A0_mnrs * dalpha_klrs
     * 
     */
    Tensor Ma = new Tensor(4, 3);
    Ma = dalpha.ijmnDOTmnkl(elasticTensorA.ijmnDOTklmn(alpha));
    Ma.add(alpha.ijmnDOTmnkl(elasticTensorA.ijmnDOTklmn(dalpha)));
    Tensor Mc = new Tensor(4, 3);
    Mc = dalpha.ijmnDOTmnkl(elasticTensorC.ijmnDOTklmn(alpha));
    Mc.add(alpha.ijmnDOTmnkl(elasticTensorC.ijmnDOTklmn(dalpha)));
    
    /*
     * The directions of degradation of the degrading part 
     * of the stress and couple-stress tensors:
     * 
     * ma* = Ma* * gamma, mc* = Mc* * kappa
     * 
     */
    Tensor ma = Ma.ijklDOTkl(gamma);
    Tensor mc = Mc.ijklDOTkl(kappa);
    
    Tensor m = new Tensor(2, 6);
    
    ((GeneralizedContinuum) am).setSubTensor(m, ma, 1);
    ((GeneralizedContinuum) am).setSubTensor(m, mc, 2);
    
    return m;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter#getLoadingFunctionPotential(br.ufmg.dees.insane.analysismodel.AnalysisModel, br.ufmg.dees.insane.materialmedia.material.Material, java.util.HashMap)
   */
  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor n = new Tensor(2, 6);
    n.setValue(1, 1, 1.0);
    return n;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter#getHardeningSofteningPotential(br.ufmg.dees.insane.analysismodel.AnalysisModel, br.ufmg.dees.insane.materialmedia.material.Material, java.util.HashMap)
   */
  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = (double) cv.get(SLFOCMMicropolarOrthotropicDamageFIlter.TDAMAGE);
    h.setValue(dwdk);
    return h;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter#updateConstitutivesVariables(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.analysismodel.AnalysisModel, br.ufmg.dees.insane.materialmedia.material.Material, java.util.HashMap, java.util.HashMap)
   */
  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    // TODO Auto-generated method stub
    super.updateConstitutivesVariables(e, am, mat, cv, previous);
  }
  
  
  
  
  
  
  
  
  
  

}
