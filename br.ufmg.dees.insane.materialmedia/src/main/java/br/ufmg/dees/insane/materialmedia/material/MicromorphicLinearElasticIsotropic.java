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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.util.documentation.Documentable;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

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
    
    Tensor A_klmn = new Tensor(4, 3);
    Tensor E_klmn = new Tensor(4, 3);
    Tensor B_klmn = new Tensor(4, 3);
    Tensor C_klmnpq = new Tensor(6, 3);
    
    double value = 0.0;
    
    // Building the constitutive modulus A_klmn
    for (int k = 0; k < 3; k++) {
      
      for (int l = 0; l < 3; l++) {
        
        for (int m = 0; m < 3; m++) {
          
          for (int n = 0; n < 3; n++) {
            
            value = lambda * Tensor.kroneckerDelta(k, l) * Tensor.kroneckerDelta(m, n) + (mu + kappa) * Tensor.kroneckerDelta(k, m) * Tensor.kroneckerDelta(l, n) + mu * Tensor.kroneckerDelta(k, n) * Tensor.kroneckerDelta(l, m);
            
            A_klmn.setValue(k, l, m, n, value);
            
          }
        
        }
      
      }
      
    }
    
    // Building the constitutive modulus E_klmn
    for (int k = 0; k < 3; k++) {
      
      for (int l = 0; l < 3; l++) {
        
        for (int m = 0; m < 3; m++) {
          
          for (int n = 0; n < 3; n++) {
            
            value = (lambda + nu) * Tensor.kroneckerDelta(k, l) * Tensor.kroneckerDelta(m, n) + (mu + sigma) * (Tensor.kroneckerDelta(k, m) * Tensor.kroneckerDelta(l, n) + Tensor.kroneckerDelta(k, n) * Tensor.kroneckerDelta(l, m));
            
            E_klmn.setValue(k, l, m, n, value);
            
          }
        
        }
      
      }
      
    }

    // Building the constitutive modulus B_klmn
    for (int k = 0; k < 3; k++) {
      
      for (int l = 0; l < 3; l++) {
        
        for (int m = 0; m < 3; m++) {
          
          for (int n = 0; n < 3; n++) {
            
            value = (lambda + 2 * nu + tau) * Tensor.kroneckerDelta(k, l) * Tensor.kroneckerDelta(m, n) + (mu + 2 * sigma + eta) * (Tensor.kroneckerDelta(k, m) * Tensor.kroneckerDelta(l, n) + Tensor.kroneckerDelta(k, n) * Tensor.kroneckerDelta(l, m));
            
            B_klmn.setValue(k, l, m, n, value);
            
          }
        
        }
      
      }
      
    }
 
    // Building the constitutive modulus C_klmnpq
    for (int k = 0; k < 3; k++) {
      
      for (int l = 0; l < 3; l++) {
        
        for (int m = 0; m < 3; m++) {
          
          for (int n = 0; n < 3; n++) {
            
            for (int p = 0; p < 3; p++) {
              
              for (int q = 0; q < 3; q++) {
                
                value = tau1 * (Tensor.kroneckerDelta(k, l) * Tensor.kroneckerDelta(m, n) * Tensor.kroneckerDelta(p, q) + Tensor.kroneckerDelta(k, q) * Tensor.kroneckerDelta(l, m) * Tensor.kroneckerDelta(n, p)) + tau2 * (Tensor.kroneckerDelta(k, l) * Tensor.kroneckerDelta(m, p) * Tensor.kroneckerDelta(n, q) + Tensor.kroneckerDelta(k, m) * Tensor.kroneckerDelta(l, q) * Tensor.kroneckerDelta(n, p)) 
                
                      + tau3 * Tensor.kroneckerDelta(k, l) * Tensor.kroneckerDelta(m, q) * Tensor.kroneckerDelta(n, p) + tau4 * Tensor.kroneckerDelta(k, n) * Tensor.kroneckerDelta(l, m) * Tensor.kroneckerDelta(p, q) + tau5 * (Tensor.kroneckerDelta(k, m) * Tensor.kroneckerDelta(l, n) * Tensor.kroneckerDelta(p, q) + Tensor.kroneckerDelta(k, p) * Tensor.kroneckerDelta(l, m) * Tensor.kroneckerDelta(n, q))
                      
                      + tau6 * Tensor.kroneckerDelta(k, m) * Tensor.kroneckerDelta(l, p) * Tensor.kroneckerDelta(n, q) + tau7 * Tensor.kroneckerDelta(k, n) * Tensor.kroneckerDelta(l, p) * Tensor.kroneckerDelta(m, q) + tau8 * (Tensor.kroneckerDelta(k, p) * Tensor.kroneckerDelta(l, q) * Tensor.kroneckerDelta(m, n) + Tensor.kroneckerDelta(k, q) * Tensor.kroneckerDelta(l, n) * Tensor.kroneckerDelta(m, p))
                      
                      + tau9 * Tensor.kroneckerDelta(k, n) * Tensor.kroneckerDelta(l, q) * Tensor.kroneckerDelta(m, p) + tau10 * Tensor.kroneckerDelta(k, p) * Tensor.kroneckerDelta(l, n) * Tensor.kroneckerDelta(m, q) + tau11 * Tensor.kroneckerDelta(k, q) * Tensor.kroneckerDelta(l, p) * Tensor.kroneckerDelta(m, n);
                                     
                C_klmnpq.setValue(k, l, m, n, p, q, value);
                
              }
              
            }
            
          }
        
        }
      
      }
      
    }
    
    return pt;
  }

  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    ArrayList<ConstitutiveModel> al = new ArrayList<ConstitutiveModel>();
    al.add(new LinearElasticConstModel());
    return al;
  }

  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    if (constModel instanceof LinearElasticConstModel) {
      return true;
    }
    return false;
  }

}