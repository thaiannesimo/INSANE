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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UCMSingleLoadingFunction;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFGICMDeviatoricVolumetricMicroPolarMazars;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing a damageable micro-polar material, to be used in
 * combination with the filter "SLFGICMDeviatoricVolumetricMicroPolarMazars",
 * with an equivalent deformation defined as the one of Mazars and Cabot 1989.
 * The reductive factors Bk, Bg, and Ba (with values from 1 to 0), are used to
 * obtain three different damage variable from a scalar function F(D), depending
 * on a single scalar damage variable one as
 * 
 * Dk = Bk * F(D); Dg = Bg * F(D); Da = Ba * F(D)
 * 
 * These damage variables are applied, respectively, to the volumetric, shear,
 * and Cosserat shear moduli.
 * 
 * @author Lapo Gori
 * @since May 2016
 *
 */
public class GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial extends
    GeneralIsotropicDeviatoricVolumetricDamageableMaterial implements MicromorphicMaterial, Damageable, Serializable {

  private static final long serialVersionUID = 1L;

  private InelasticLaw damageLaw;

  /**
   * Default constructor.
   */
  public GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial() {
    this.setLabel("GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial");
    this.setMaterialValues(new HashMap<String, Double>(6, 1));
  }

  /**
   * Constructor for plane-case.
   * 
   * @param e0 The initial elasticity modulus
   * @param ni The Poisson's modulus
   * @param bendingLength The bending length
   * @param alpha The proportionality coefficient among strain and stress
   *          antisymmetric tensors
   * @param bK The volumetric reductive factor
   * @param bG The shear reductive factor
   * @param bA The Cosserat shear reductive factor
   */
  public GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial(double e0, double ni, double bendingLength,
      double alpha, double bK, double bG, double bA) {
    this.setLabel("GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial");
    this.setMaterialValues(new HashMap<String, Double>(9));
    this.setMaterialValues(Material.ELASTICITY, e0);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(MicromorphicMaterial.LENGTH_BENDING, bendingLength);
    this.setMaterialValues(MicromorphicMaterial.ALPHA, alpha);
    this.setMaterialValues(GeneralIsotropicDeviatoricVolumetricDamageableMaterial.BETA_VOLUMETRIC_DAMAGE_FACTOR, bK);
    this.setMaterialValues(GeneralIsotropicDeviatoricVolumetricDamageableMaterial.BETA_DEVIATORIC_DAMAGE_FACTOR, bG);
    this.setMaterialValues(GeneralIsotropicDeviatoricVolumetricDamageableMaterial.BETA_SHEAR_COSSERAT_DAMAGE_FACTOR,
        bA);
  }

  /**
   * General three-dimensional constructor.
   * 
   * @param elasticity the elasticity coefficient
   * @param poisson the Poisson's modulus
   * @param bendingLength the bending length
   * @param torsionLength the torsion length
   * @param alpha the proportionality coefficient among strain and stress
   *          antisymmetric tensors
   * @param eta the proportionality coefficient among strain and couple-stress
   *          antisymmetric tensors
   * @param bK The volumetric reductive factor
   * @param bG The shear reductive factor
   * @param bA The Cosserat shear reductive factor
   */
  public GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial(double elasticity, double poisson,
      double bendingLength, double torsionLength, double alpha, double eta, double bK, double bG, double bA) {

    this.setLabel("GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial");
    this.setMaterialValues(new HashMap<String, Double>(6));
    this.setMaterialValues(Material.ELASTICITY, elasticity);
    this.setMaterialValues(Material.POISSON, poisson);
    this.setMaterialValues(MicromorphicMaterial.LENGTH_BENDING, bendingLength);
    this.setMaterialValues(MicromorphicMaterial.LENGTH_TORSION, torsionLength);
    this.setMaterialValues(MicromorphicMaterial.ALPHA, alpha);
    this.setMaterialValues(MicromorphicMaterial.ETA, eta);
    this.setMaterialValues(GeneralIsotropicDeviatoricVolumetricDamageableMaterial.BETA_VOLUMETRIC_DAMAGE_FACTOR, bK);
    this.setMaterialValues(GeneralIsotropicDeviatoricVolumetricDamageableMaterial.BETA_DEVIATORIC_DAMAGE_FACTOR, bG);
    this.setMaterialValues(GeneralIsotropicDeviatoricVolumetricDamageableMaterial.BETA_SHEAR_COSSERAT_DAMAGE_FACTOR,
        bA);

  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getPs() {

    /*
     * Returns the 6 x 6 matrix of material values
     * 
     * | E v v Lt eta eta | | v E v eta Lt eta | | v v E eta eta Lf | | Lf alpha
     * alpha G 0 0 | | alpha Lf alpha 0 G 0 | | alpha alpha Lf 0 0 G |
     */

    double elasticity = 0.0;
    double poisson = 0.0;
    double shearModulus = 0.0;
    double bendingLength = 0.0;
    double alpha = 0.0;
    double torsionLength = 0.0;
    double eta = 0.0;

    if (this.getMaterialValues().containsKey(Material.ELASTICITY)) {
      elasticity = this.getMaterialValues(Material.ELASTICITY);
    }

    if (this.getMaterialValues().containsKey(Material.POISSON)) {
      poisson = this.getMaterialValues(Material.POISSON);
    }

    if (this.getMaterialValues().containsKey(Material.SHEAR_MODULUS)) {
      shearModulus = this.getMaterialValues(Material.SHEAR_MODULUS);
    } else {
      shearModulus = elasticity / (2.0 * (1.0 + poisson));
    }

    if (this.getMaterialValues().containsKey(MicromorphicMaterial.LENGTH_BENDING)) {
      bendingLength = this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING);
    }

    if (this.getMaterialValues().containsKey(MicromorphicMaterial.ALPHA)) {
      alpha = this.getMaterialValues(MicromorphicMaterial.ALPHA);
    }

    if (this.getMaterialValues().containsKey(MicromorphicMaterial.LENGTH_TORSION)) {
      torsionLength = this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION);
    }

    if (this.getMaterialValues().containsKey(MicromorphicMaterial.ETA)) {
      eta = this.getMaterialValues(MicromorphicMaterial.ETA);
    }

    IMatrix ps = new IMatrix(6, 6);

    ps.setElement(0, 0, elasticity);
    ps.setElement(0, 1, poisson);
    ps.setElement(0, 2, poisson);
    ps.setElement(0, 3, torsionLength);
    ps.setElement(0, 4, eta);
    ps.setElement(0, 5, eta);

    ps.setElement(1, 0, poisson);
    ps.setElement(1, 1, elasticity);
    ps.setElement(1, 2, poisson);
    ps.setElement(1, 3, eta);
    ps.setElement(1, 4, torsionLength);
    ps.setElement(1, 5, eta);

    ps.setElement(2, 0, poisson);
    ps.setElement(2, 1, poisson);
    ps.setElement(2, 2, elasticity);
    ps.setElement(2, 3, eta);
    ps.setElement(2, 4, eta);
    ps.setElement(2, 5, torsionLength);

    ps.setElement(3, 0, bendingLength);
    ps.setElement(3, 1, alpha);
    ps.setElement(3, 2, alpha);
    ps.setElement(3, 3, shearModulus);

    ps.setElement(4, 0, alpha);
    ps.setElement(4, 1, bendingLength);
    ps.setElement(4, 2, alpha);
    ps.setElement(4, 4, shearModulus);

    ps.setElement(5, 0, alpha);
    ps.setElement(5, 1, alpha);
    ps.setElement(5, 2, bendingLength);
    ps.setElement(5, 5, shearModulus);

    return ps;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getPt() {
    return this.getPs();
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getPt(IMatrix e) {
    return this.getPt();
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getPs(IMatrix e) {
    return this.getPs();
  }

  // ????????????????????????????
  /** {@inheritDoc} */
  protected double getPt(double e11) {
    return 0.0;
  }

  // ????????????????????????????
  /** {@inheritDoc} */
  protected double getPs(double e11) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    return e0;
  }

  /**
   * Return the Secant Damage.
   * 
   * @param eps strain.
   * @return damage
   */
  public double getDamage(double eps) {
    return damageLaw.getDamage(eps);
  }

  /**
   * Return the Tangent Damage.
   * 
   * @param eps strain.
   * @return damage
   */
  public double getInelasticModulus(double eps) {
    return damageLaw.getInelasticModulus(eps);
  }

  /**
   * Return the DamageLaw.
   * 
   * @return the damageLaw the DamageLaw.
   */
  public InelasticLaw getDamageLaw() {
    return damageLaw;
  }

  /**
   * Set the DamageLaw to damageLaw.
   * 
   * @param damageLaw the damageLaw to set
   */
  public void setDamageLaw(InelasticLaw damageLaw) {
    this.damageLaw = damageLaw;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.material.Material#getConstitutiveModels()
   * @return list.
   */
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    // TODO Auto-generated method stub
    return null;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.material.Material#isCombinable(br.ufmg.dees.insane.materialMedia.constitutivemodel.ConstitutiveModel,
   *      br.ufmg.dees.insane.analysismodel.AnalysisModel)
   * @param constModel const model
   * @param am am.
   * @return true or false
   */
  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    if (constModel instanceof UCMSingleLoadingFunction) {
      if (((UCMSingleLoadingFunction) constModel).getFilter() instanceof SLFGICMDeviatoricVolumetricMicroPolarMazars) {
        return true;
      }
    }
    return false;
  }

}
