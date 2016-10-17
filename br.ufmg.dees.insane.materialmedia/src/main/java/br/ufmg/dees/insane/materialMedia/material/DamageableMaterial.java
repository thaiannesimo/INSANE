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

package br.ufmg.dees.insane.materialMedia.material;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.materialMedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * This class represents a maerial applied to damage models.
 * 
 * @author Samuel Silva Penna
 * @since november 2015
 */
public class DamageableMaterial extends Material implements Damageable, Serializable {

  private static final long serialVersionUID = 1L;

  private InelasticLaw damageLaw;

  /**
   * Constructs a Concrete bilinear Material.
   */
  public DamageableMaterial() {
    this.setLabel("DamageableMaterial");
    this.setMaterialValues(new HashMap<String, Double>(4, 1));
  }

  /**
   * The Constructor method for this class.
   * 
   * @param e0 e0
   * @param ni ni
   * @param shearFactor shearFactor
   */
  public DamageableMaterial(double e0, double ni, double shearFactor) {
    this.setLabel("DamageableMaterial");
    this.setMaterialValues(new HashMap<String, Double>(3));
    this.setMaterialValues(Material.ELASTICITY, e0);
    this.setMaterialValues(Material.POISSON, ni);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getPs() {

    return null;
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
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {

    return false;
  }

}
