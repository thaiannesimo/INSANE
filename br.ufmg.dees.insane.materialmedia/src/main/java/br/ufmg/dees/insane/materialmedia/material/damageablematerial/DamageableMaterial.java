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
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * This class represents a maerial applied to damage models.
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
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(4, 1));
  }

  /**
   * The Constructor method for this class.
   * @param e0 e0
   * @param ni ni
   * @param shearFactor shearFactor
   */
  public DamageableMaterial(double e0, double ni, double shearFactor) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(3));
    this.setMaterialValues(Material.ELASTICITY, e0);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(Material.SHEAR_FACTOR, 1.0);
  }

  @Override
  public IMatrix getPs() {
    IMatrix ps = new IMatrix(6, 6);
    ps.setElement(0, 0, getPs(this.getMaterialValues(Material.ELASTICITY).doubleValue()));
    ps.setElement(0, 1, this.getMaterialValues(Material.POISSON).doubleValue());
    ps.setElement(0, 2, this.getMaterialValues(Material.POISSON).doubleValue());
    ps.setElement(1, 0, this.getMaterialValues(Material.POISSON).doubleValue());
    ps.setElement(1, 1, getPs(this.getMaterialValues(Material.ELASTICITY).doubleValue()));
    ps.setElement(1, 2, this.getMaterialValues(Material.POISSON).doubleValue());
    ps.setElement(2, 0, this.getMaterialValues(Material.POISSON).doubleValue());
    ps.setElement(2, 1, this.getMaterialValues(Material.POISSON).doubleValue());
    ps.setElement(2, 2, getPs(this.getMaterialValues(Material.ELASTICITY).doubleValue()));
    ps.setElement(3, 3, this.getMaterialValues(Material.ELASTICITY).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
    ps.setElement(4, 4, this.getMaterialValues(Material.ELASTICITY).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
    ps.setElement(5, 5, this.getMaterialValues(Material.ELASTICITY).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
    return ps;
  }

  @Override
  public IMatrix getPs(IMatrix e) {
    return this.getPs();
  }

  /**
   * getPs.
   * @param e11 e11
   * @return ps
   */
  protected double getPs(double e11) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.ELASTICITY).doubleValue();
    return e0;
  }

  @Override
  public IMatrix getPt() {
    return this.getPs();
  }

  @Override
  public IMatrix getPt(IMatrix e) {
    return this.getPt();
  }

  /**
   * getPt.
   * @param e11 e11
   * @return pt
   */
  protected double getPt(double e11) {
    return 0.0;
  }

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
    return false;
  }

}