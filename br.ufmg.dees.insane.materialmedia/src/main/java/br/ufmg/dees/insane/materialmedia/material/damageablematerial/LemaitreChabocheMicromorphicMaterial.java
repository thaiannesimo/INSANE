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

package br.ufmg.dees.insane.materialmedia.material.damageablematerial;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UcmSingleLoadingFunction;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmMicromorphicLemaitreChaboche;
import br.ufmg.dees.insane.materialmedia.material.MaterialKeys;
import br.ufmg.dees.insane.materialmedia.material.MicromorphicMaterial;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * A class representing a Lemaitre-Chaboche model for a micromorphic material.
 * @author Pamela Nogueira
 * @since September 2020
 */
public class LemaitreChabocheMicromorphicMaterial extends DamageableMaterial implements MicromorphicMaterial, Damageable, Serializable {

  private static final long serialVersionUID = 1L;

  private InelasticLaw damageLaw;

  /**
   * Constructs a micromorphic Lemaitre-Chaboche material, defines its label to
   * <tt>LemaitreChabocheMicromorphicMaterial</tt> and initializes an empty map of material values.
   */
  public LemaitreChabocheMicromorphicMaterial() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6));

  }

  /**
   * Constructs a micromorphic Lemaitre-Chaboche material, defines its label to
   * <tt>LemaitreChabocheMicromorphicMaterial</tt> and initializes the map of material values with the informed values.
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
  public LemaitreChabocheMicromorphicMaterial(double lambda, double mu, double kappa, double nu, double sigma, double tau, double eta, double tau1, double tau2, double tau3, double tau4, double tau5, double tau6, double tau7, double tau8, double tau9, double tau10, double tau11) {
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
  public IMatrix getPs() {

    /*
     * Returns a vector with the material properties
     */
    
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
    
    IMatrix ps = new IMatrix(1, 18);

    ps.setElement(0, 0, lambda);
    ps.setElement(0, 1, mu);
    ps.setElement(0, 2, kappa);
    ps.setElement(0, 3, nu);
    ps.setElement(0, 4, sigma);
    ps.setElement(0, 5, tau);
    ps.setElement(0, 6, eta);
    ps.setElement(0, 7, tau1);
    ps.setElement(0, 8, tau2);
    ps.setElement(0, 9, tau3);
    ps.setElement(0, 10, tau4);
    ps.setElement(0, 11, tau5);
    ps.setElement(0, 12, tau6);
    ps.setElement(0, 13, tau7);
    ps.setElement(0, 14, tau8);
    ps.setElement(0, 15, tau9);
    ps.setElement(0, 16, tau10);
    ps.setElement(0, 17, tau11);

    return ps;
  }

  @Override
  public IMatrix getPs(IMatrix e) {
    return this.getPs();
  }

//  protected double getPs(double e11) {
//    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
//    return e0;
//  }

  @Override
  public IMatrix getPt() {
    return this.getPs();
  }

  @Override
  public IMatrix getPt(IMatrix e) {
    return this.getPt();
  }

//  protected double getPt(double e11) {
//    return 0.0;
//  }

  /**
   * Return the Secant Damage.
   * @param eps strain.
   * @return damage
   */
  public double getDamage(double eps) {
    return damageLaw.getDamage(eps);
  }

  /**
   * Return the Tangent Damage.
   * @param eps strain.
   * @return damage
   */
  public double getInelasticModulus(double eps) {
    return damageLaw.getInelasticModulus(eps);
  }

  /**
   * Return the DamageLaw.
   * @return the damageLaw the DamageLaw.
   */
  public InelasticLaw getDamageLaw() {
    return damageLaw;
  }

  /**
   * Set the DamageLaw to damageLaw.
   * @param damageLaw the damageLaw to set
   */
  public void setDamageLaw(InelasticLaw damageLaw) {
    this.damageLaw = damageLaw;
  }

  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    if (constModel instanceof UcmSingleLoadingFunction) {
      if (((UcmSingleLoadingFunction) constModel).getFilter() instanceof SlfiCmMicromorphicLemaitreChaboche) {
        return true;
      }
    }
    return false;
  }

}