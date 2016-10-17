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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMMicropolarDeVree;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing a "de Vree" material for a micro-polar continuum model.
 * 
 * @author Lapo Gori
 * @since May 2015
 */
public class DeVreeMicropolarMaterial extends DeVreeMaterial implements MicromorphicMaterial, Serializable, Damageable {

  private static final long serialVersionUID = 1L;

  // private InelasticLaw damageLaw;

  // public static final String K_R = "Kr";

  /**
   * Constructs a Concrete bilinear Material.
   */
  public DeVreeMicropolarMaterial() {
    this.setLabel("DeVreeMicropolarMaterial");
    this.setMaterialValues(new HashMap<String, Double>(7, 1));
  }

  /**
   * Constructs a micro-polar Mazars-Lemaitre material, defines its label to
   * <tt>MazarsLemaitreMicropolarMaterial</tt> and initializes the map of
   * material values with the informed values.
   * 
   * @param elasticity the elasticity coefficient
   * @param poisson the Poisson's modulus
   * @param bendingLength the bending length
   * @param torsionLength the torsion length
   * @param alpha the proportionality coefficient among strain and stress
   *          antisymmetric tensors
   * @param eta the proportionality coefficient among strain and couple-stress
   *          antisymmetric tensors
   * @param kr proportionality factor between compression and traction behavior
   */
  public DeVreeMicropolarMaterial(double elasticity, double poisson, double bendingLength, double torsionLength,
      double alpha, double eta, double kr) {
    this.setLabel("DeVreeMicropolarMaterial");
    this.setMaterialValues(new HashMap<String, Double>(4));
    this.setMaterialValues(Material.ELASTICITY, elasticity);
    this.setMaterialValues(Material.POISSON, poisson);
    this.setMaterialValues(MicromorphicMaterial.LENGTH_BENDING, bendingLength);
    this.setMaterialValues(MicromorphicMaterial.LENGTH_TORSION, torsionLength);
    this.setMaterialValues(MicromorphicMaterial.ALPHA, alpha);
    this.setMaterialValues(MicromorphicMaterial.ETA, eta);
    this.setMaterialValues(DeVreeMaterial.K_R, kr);
  }

  /**
   * Constructs a micro-polar Mazars-Lemaitre material, defines its label to
   * <tt>MazarsLemaitreMicropolarMaterial</tt> and initializes the map of
   * material values with the informed values.
   * 
   * @param elasticity the elasticity coefficient
   * @param poisson the Poisson's modulus
   * @param bendingLength the bending length
   * @param alpha the proportionality coefficient among strain and stress
   *          antisymmetric tensors
   * @param kr proportionality factor between compression and traction behavior
   */
  public DeVreeMicropolarMaterial(double elasticity, double poisson, double bendingLength, double alpha, double kr) {
    this.setLabel("DeVreeMicropolarMaterial");
    this.setMaterialValues(new HashMap<String, Double>(4));
    this.setMaterialValues(Material.ELASTICITY, elasticity);
    this.setMaterialValues(Material.POISSON, poisson);
    this.setMaterialValues(MicromorphicMaterial.LENGTH_BENDING, bendingLength);
    this.setMaterialValues(MicromorphicMaterial.ALPHA, alpha);
    this.setMaterialValues(DeVreeMaterial.K_R, kr);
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

  /** {@inheritDoc} */
  protected double getPt(double e11) {
    return 0.0;
  }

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
  // public double getDamage(double eps) {
  // return damageLaw.getDamage(eps);
  // }

  /**
   * Return the Tangent Damage.
   * 
   * @param eps strain.
   * @return damage
   */
  // public double getInelasticModulus(double eps) {
  // return damageLaw.getInelasticModulus(eps);
  // }

  /**
   * Return the DamageLaw.
   * 
   * @return the damageLaw the DamageLaw.
   */
  // public InelasticLaw getDamageLaw() {
  // return damageLaw;
  // }

  /**
   * Set the DamageLaw to damageLaw.
   * 
   * @param damageLaw the damageLaw to set
   */
  // public void setDamageLaw(InelasticLaw damageLaw) {
  // this.damageLaw = damageLaw;
  // }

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
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    if (constModel instanceof UCMSingleLoadingFunction) {
      if (((UCMSingleLoadingFunction) constModel).getFilter() instanceof SLFICMMicropolarDeVree) {
        return true;
      }
    }
    return false;
  }

}
