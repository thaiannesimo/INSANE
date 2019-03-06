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

package br.ufmg.dees.insane.materialmedia.material;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.MicromorphicMedia;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.util.documentation.Documentable;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing MicromorphicLinearElasticIsotropic.
 * @author Leandro Lopes
 * @since 24/02/2019, last modified February 2019
 */
public class MicromorphicLinearElasticIsotropic extends Material implements MicromorphicMaterial, Serializable, Documentable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Micromorphic Linear Elastic Isotropic Material and sets its label to "MicromorphicLinearElasticIsotropic".
   */
  public MicromorphicLinearElasticIsotropic() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(18));
  }

  /**
   * Constructs a Micromorphic Linear Elastic Isotropic Material and sets its label to "MicromorphicLinearElasticIsotropic" and its parameters.
   * @param lambda lambda
   * @param mu mu
   * @param kappa kappa
   * @param nu nu
   * @param sigma sigma
   * @param tau tau
   * @param eta eta
   * @param tau1 tau1
   * @param tau2 tau2
   * @param tau3 tau3
   * @param tau4 tau4
   * @param tau5 tau5
   * @param tau6 tau6
   * @param tau7 tau7
   * @param tau8 tau8
   * @param tau9 tau9
   * @param tau10 tau10
   * @param tau11 tau11
   */
  public MicromorphicLinearElasticIsotropic(double lambda, double mu, double kappa, double nu, double sigma, double tau, double eta, double tau1, double tau2, double tau3, double tau4, double tau5, double tau6, double tau7, double tau8, double tau9, double tau10, double tau11) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(18));
    this.setMaterialValues(MaterialKeys.LAMBDA, lambda);
    this.setMaterialValues(MaterialKeys.MU, mu);
    this.setMaterialValues(MaterialKeys.KAPPA, kappa);
    this.setMaterialValues(MaterialKeys.NU, nu);
    this.setMaterialValues(MaterialKeys.SIGMA, sigma);
    this.setMaterialValues(MaterialKeys.TAU, tau);
    this.setMaterialValues(MaterialKeys.ETA, eta);
    this.setMaterialValues(MaterialKeys.TAU_1, tau1);
    this.setMaterialValues(MaterialKeys.TAU_2, tau2);
    this.setMaterialValues(MaterialKeys.TAU_3, tau3);
    this.setMaterialValues(MaterialKeys.TAU_4, tau4);
    this.setMaterialValues(MaterialKeys.TAU_5, tau5);
    this.setMaterialValues(MaterialKeys.TAU_6, tau6);
    this.setMaterialValues(MaterialKeys.TAU_7, tau7);
    this.setMaterialValues(MaterialKeys.TAU_8, tau8);
    this.setMaterialValues(MaterialKeys.TAU_9, tau9);
    this.setMaterialValues(MaterialKeys.TAU_10, tau10);
    this.setMaterialValues(MaterialKeys.TAU_11, tau11);
  }
  
  @Override
  public IMatrix getPs(IMatrix e) {
    return this.getPt();
  }
  
  @Override
  public IMatrix getPt(IMatrix e) {
    return this.getPt();
  }

  @Override
  public IMatrix getPt() {
    // Checking if the values are set
    double lambda = 0.0;
    double mu = 0.0;
    double kappa = 0.0;
    double nu = 0.0;
    double sigma = 0.0;
    double tau = 0.0;
    double eta = 0.0;
    double tau1 = 0.0;
    double tau2 = 0.0;
    double tau3 = 0.0;
    double tau4 = 0.0;
    double tau5 = 0.0;
    double tau6 = 0.0;
    double tau7 = 0.0;
    double tau8 = 0.0;
    double tau9 = 0.0;
    double tau10 = 0.0;
    double tau11 = 0.0; 
    
    if (this.getMaterialValues().containsKey(MaterialKeys.LAMBDA)) {
      lambda = this.getMaterialValues(MaterialKeys.LAMBDA);
    }
    if (this.getMaterialValues().containsKey(MaterialKeys.MU)) {
      mu = this.getMaterialValues(MaterialKeys.MU);
    }
    if (this.getMaterialValues().containsKey(MaterialKeys.KAPPA)) {
      kappa = this.getMaterialValues(MaterialKeys.KAPPA);
    }
    if (this.getMaterialValues().containsKey(MaterialKeys.NU)) {
      nu = this.getMaterialValues(MaterialKeys.NU);
    }
    if (this.getMaterialValues().containsKey(MaterialKeys.SIGMA)) {
      sigma = this.getMaterialValues(MaterialKeys.SIGMA);
    }
    if (this.getMaterialValues().containsKey(MaterialKeys.TAU)) {
      tau = this.getMaterialValues(MaterialKeys.TAU);
    }
    if (this.getMaterialValues().containsKey(MaterialKeys.ETA)) {
      eta = this.getMaterialValues(MaterialKeys.ETA);
    }
    if (this.getMaterialValues().containsKey(MaterialKeys.TAU_1)) {
      tau1 = this.getMaterialValues(MaterialKeys.TAU_1);
    }
    if (this.getMaterialValues().containsKey(MaterialKeys.TAU_2)) {
      tau2 = this.getMaterialValues(MaterialKeys.TAU_2);
    }
    if (this.getMaterialValues().containsKey(MaterialKeys.TAU_3)) {
      tau3 = this.getMaterialValues(MaterialKeys.TAU_3);
    }
    if (this.getMaterialValues().containsKey(MaterialKeys.TAU_4)) {
      tau4 = this.getMaterialValues(MaterialKeys.TAU_4);
    }
    if (this.getMaterialValues().containsKey(MaterialKeys.TAU_5)) {
      tau5 = this.getMaterialValues(MaterialKeys.TAU_5);
    }
    if (this.getMaterialValues().containsKey(MaterialKeys.TAU_6)) {
      tau6 = this.getMaterialValues(MaterialKeys.TAU_6);
    }
    if (this.getMaterialValues().containsKey(MaterialKeys.TAU_7)) {
      tau7 = this.getMaterialValues(MaterialKeys.TAU_7);
    }
    if (this.getMaterialValues().containsKey(MaterialKeys.TAU_8)) {
      tau8 = this.getMaterialValues(MaterialKeys.TAU_8);
    }
    if (this.getMaterialValues().containsKey(MaterialKeys.TAU_9)) {
      tau9 = this.getMaterialValues(MaterialKeys.TAU_9);
    }
    if (this.getMaterialValues().containsKey(MaterialKeys.TAU_10)) {
      tau10 = this.getMaterialValues(MaterialKeys.TAU_10);
    }
    if (this.getMaterialValues().containsKey(MaterialKeys.TAU_11)) {
      tau11 = this.getMaterialValues(MaterialKeys.TAU_11);
    }
    
    IMatrix pt = new IMatrix(1, 18);
    
    pt.setElement(0, 0, lambda);
    pt.setElement(0, 1, mu);
    pt.setElement(0, 2, kappa);
    pt.setElement(0, 3, nu);
    pt.setElement(0, 4, sigma);
    pt.setElement(0, 5, tau);
    pt.setElement(0, 6, eta);
    pt.setElement(0, 7, tau1);
    pt.setElement(0, 8, tau2);
    pt.setElement(0, 9, tau3);
    pt.setElement(0, 10, tau4);
    pt.setElement(0, 11, tau5);
    pt.setElement(0, 12, tau6);
    pt.setElement(0, 13, tau7);
    pt.setElement(0, 14, tau8);
    pt.setElement(0, 15, tau9);
    pt.setElement(0, 16, tau10);
    pt.setElement(0, 17, tau11);
    
    return pt;
  }
  
  /**
   * Verifies the consistency of the material parameters.
   * 
   * @return The message
   */
  public Boolean verifyNegativityOfStrainEnergy() {
    
    IMatrix e = this.getPt();
    
    final double lambda = e.getElement(0, 0);
    final double mu =     e.getElement(0, 1);
    final double kappa =  e.getElement(0, 2);
    final double nu =     e.getElement(0, 3);
    final double sigma =  e.getElement(0, 4);
    final double tau =    e.getElement(0, 5);
    final double eta =    e.getElement(0, 6);
    final double tau1 =   e.getElement(0, 7);
    final double tau2 =   e.getElement(0, 8);
    final double tau3 =   e.getElement(0, 9);
    final double tau4 =   e.getElement(0, 10);
    final double tau5 =   e.getElement(0, 11);
    final double tau6 =   e.getElement(0, 12);
    final double tau7 =   e.getElement(0, 13);
    final double tau8 =   e.getElement(0, 14);
    final double tau9 =   e.getElement(0, 15);
    final double tau10 =  e.getElement(0, 16);
    final double tau11 =  e.getElement(0, 17);
    
    // κ > 0    
    if (kappa <= 0) {
      return true;
    }
    
    // 6µ + κ + 8σ + 4η  > 0
    if (6 * mu + kappa + 8 * sigma + 4 * eta <= 0) {
      return true;
    }
    
    // (µ + 2σ + 2η)(2µ + κ) - (2µ + 2σ)^2 > 0
    if ((mu + 2 * sigma + 2 * eta) * (2 * mu + kappa) - Math.pow((2 * mu + 2 * sigma), 2) <= 0) {
      return true;
    }
    
    // µ + 2σ + η > 0
    if (mu + 2 * sigma + eta <= 0) {
      return true;
    }
    
    // 2µ + κ > 0
    if (2 * mu + kappa <= 0) {
      return true;
    }
    
    // (2µ + κ)(µ + 2σ + η) - 2(µ + σ)^2 > 0
    if ((2 * mu + kappa) * (mu + 2 * sigma + eta)  - 2 * Math.pow((mu + sigma), 2) <= 0) {
      return true;
    }
    
    // 3λ + 2µ + 6ν + 3τ + 4σ + 2η > 0
    if (3 * lambda + 2 * mu + 6 * nu + 3 * tau + 4 * sigma + 2 * eta <= 0) {
      return true;
    }
    
    // 3λ + 2µ + κ > 0
    if (3 * lambda + 2 * mu + kappa <= 0) {
      return true;
    }
    
    // (3λ + 2µ + κ)(3λ + 2µ + 6ν + 3τ + 4σ + 2η) - (3λ + 2µ + 3ν + 2σ)^2 > 0
    if ((3 * lambda + 2 * mu + kappa) * (3 * lambda + 2 * mu + 6 * nu + 3 * tau + 4 * sigma + 2 * eta) - Math.pow((3 * lambda + 2 * mu + 3 * nu + 2 * sigma), 2) <= 0) {
      return true;
    }
    
    // τ7 + 2τ8 > |τ9 + τ10 + τ11|
    if (tau7 + 2 * tau8 <= Math.abs(tau9 + tau10 + tau11)) {
      return true;
    }
    
    // τ7 - τ8 > 1/√2[(τ9 - τ10)^2 + (τ10 - τ11)^2 + (τ11 - τ9)^2]^(1/2)
    if (tau7 - tau8 <= 1 / Math.sqrt(2) * Math.pow((Math.pow((tau9 - tau10), 2) + Math.pow((tau10 - tau11), 2) + Math.pow((tau11 - tau9), 2)), (1 / 2))) {
      return true;
    }
    
    IMatrix matrixT = new IMatrix(3, 3);
    matrixT.setElement(0, 0, (tau1 + tau2 + 3 * tau3 + tau7 + tau10));
    matrixT.setElement(0, 1, (3 * tau1 + tau4 + tau5 + tau8 + tau11));
    matrixT.setElement(0, 2, (3 * tau2 + tau5 + tau6 + tau8 + tau9));
    matrixT.setElement(1, 0, (3 * tau1 + tau2 + tau3 + tau8 + tau11));
    matrixT.setElement(1, 1, (tau1 + 3 * tau4 + tau5 + tau7 + tau9));
    matrixT.setElement(1, 2, (tau2 + 3 * tau5 + tau6 + tau8 + tau10));
    matrixT.setElement(2, 0, (tau1 + 3 * tau2 + tau3 + tau8 + tau9));
    matrixT.setElement(2, 1, (tau1 + tau4 + 3 * tau5 + tau8 + tau10));
    matrixT.setElement(2, 2, (tau2 + tau5 + 3 * tau6 + tau7 + tau11));
    
    // tr(T) > 0
    if (matrixT.getTrace() <= 0) {
      return true;
    }
    
    // tr(cofactor(T)) > 0
    if (matrixT.getCofactorMatrix().getTrace() <= 0) {
      return true;
    }
    
    // det(T) > 0
    if (matrixT.determinantLu() <= 0) {
      return true;
    }
       
    return false;
  }
  
  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    ArrayList<ConstitutiveModel> al = new ArrayList<ConstitutiveModel>();
    al.add(new LinearElasticConstModel());
    return al;
  }

  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    if (constModel instanceof LinearElasticConstModel && am instanceof MicromorphicMedia) {
      return true;
    }
    return false;
  }

}