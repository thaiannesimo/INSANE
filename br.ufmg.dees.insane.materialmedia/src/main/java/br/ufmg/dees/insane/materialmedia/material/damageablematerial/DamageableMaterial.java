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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmDeVree;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmLemaitreChaboche;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmMazars;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmMazarsLemaitre;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmSiDamageMazars;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmSiDamageMazarsCrackCsda;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmSimoJu;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * This class represents a maerial applied to damage models.
 * @author Samuel Silva Penna
 * @since november 2015
 */
public class DamageableMaterial extends Material implements Damageable, PhaseFieldGeneralMaterial, Serializable {

  private static final long serialVersionUID = 1L;

  private InelasticLaw damageLaw;

/**
   * The length scale parameter.
   */
  public static final String LENGTH_SCALE = "LENGTH_SCALE";
  
  /**
   * The energy fracture.
   */
  public static final String FRACTURE_ENERGY = "FRACTURE_ENERGY";

  /**
   * Energetic degradation function.
   */
  private EnergeticDegradationFunction g;
  
  /**
   * Geometric crack function.
   */
  private GeometricCrackFunction alpha;
  
  /**
   * Get Energetic Degradation Function of this phase-field material.
   * @return The Energetic Degradation Function.
   */
  public EnergeticDegradationFunction getG() {
    return g;
  }

  /**
   * Modify Energetic Degradation Function of this phase-field material.
   * @param g The new energetic degradation function.
   */
  public void setG(EnergeticDegradationFunction g) {
    this.g = g;
  }

  /**
   * Get Geometric Crack Function of this phase-field material.
   * @return The geometric crack function.
   */
  public GeometricCrackFunction getAlpha() {
    return alpha;
  }

  /**
   * Modify geometric crack function of this phase-field material.
   * @param alpha The new geometric crack function.
   */
  public void setAlpha(GeometricCrackFunction alpha) {
    this.alpha = alpha;
  }
  //new Livia - end
  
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
  }


  @Override
  public IMatrix getPs() {
    double elasticity = 0;
    double poisson = 0;
    double shearModulus = 0;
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

    IMatrix ps = new IMatrix(6, 6);
    ps.setElement(0, 0, elasticity);
    ps.setElement(0, 1, poisson);
    ps.setElement(0, 2, poisson);
    ps.setElement(1, 0, poisson);
    ps.setElement(1, 1, elasticity);
    ps.setElement(1, 2, poisson);
    ps.setElement(2, 0, poisson);
    ps.setElement(2, 1, poisson);
    ps.setElement(2, 2, elasticity);
    ps.setElement(3, 3, shearModulus);
    ps.setElement(4, 4, shearModulus);
    ps.setElement(5, 5, shearModulus);
    return ps;
  }

  @Override
  public IMatrix getPs(IMatrix e) {
    return this.getPs();
  }

  protected double getPs(double e11) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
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
    if (constModel instanceof UcmSingleLoadingFunction) {
      if (((UcmSingleLoadingFunction) constModel).getFilter() instanceof SlfiCmSiDamageMazars) {
        return true;
      }
      if (((UcmSingleLoadingFunction) constModel).getFilter() instanceof SlfiCmSiDamageMazarsCrackCsda) {
        return true;
      }
      if (((UcmSingleLoadingFunction) constModel).getFilter() instanceof SlfiCmSimoJu) {
        return true;
      }
      if (((UcmSingleLoadingFunction) constModel).getFilter() instanceof SlfiCmMazarsLemaitre) {
        return true;
      }
      if (((UcmSingleLoadingFunction) constModel).getFilter() instanceof SlfiCmDeVree) {
        return true;
      }
      if (((UcmSingleLoadingFunction) constModel).getFilter() instanceof SlfiCmLemaitreChaboche) {
        return true;
      }
    }
    return false;
  }

}