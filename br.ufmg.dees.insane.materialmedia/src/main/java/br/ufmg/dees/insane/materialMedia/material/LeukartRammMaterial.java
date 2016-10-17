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
import br.ufmg.dees.insane.materialMedia.constitutivemodel.UCMMLFBiDissipativeModel;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.UCMMultipleLoadingFunction;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.UCMSingleLoadingFunction;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.IsotropicConstitutiveModelFilter;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.MLFICMBiDissipativeDamageModelFilter;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.MLFICMVolumetricDamageModelFilter;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.MLFICMVolumetricDeviatoricDamageModelFilter;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.MLFOCMFixedSCAxisymmetricFilter;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.MLFOCMFixedSCPlaneStrainFilter;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.MLFOCMFixedSCPlaneStressFilter;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.MLFOCMRotationalSCAxisymmetricFilter;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.MLFOCMRotationalSCPlaneStrainFilter;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.MLFOCMRotationalSCPlaneStressFilter;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.MLFOCMThemodynamicalForceDamageModelFilter;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.SLFOCMPseudoRankine;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.SLFOCMSODamageDeBorstFilter;
import br.ufmg.dees.insane.materialMedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.materialMedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing Leukart's and Ramm's material.
 * 
 * @author Anderson Renato Vobornik Wolenski
 * @since 18/09/2012
 * @version 15/09/2013, last modified September 2013
 */
public class LeukartRammMaterial extends MicroplaneMaterial implements Serializable, Damageable {

  private static final long serialVersionUID = 1L;

  /** Parameter that represents the Evolution Damage Function. */
  private InelasticLaw inelasticLaw;

  /**
   * Return the DamageLaw.
   * 
   * @return damageLaw The Evolution Damage Function.
   */
  public InelasticLaw getDamageLaw() {
    return inelasticLaw;
  }

  /**
   * Set the DamageLaw to damageLaw.
   * 
   * @param damageLaw The Evolution Damage Function.
   */
  public void setDamageLaw(InelasticLaw damageLaw) {
    this.inelasticLaw = damageLaw;
  }

  /**
   * Return the Secant Damage.
   * 
   * @param eps strain.
   * @return damage
   */
  public double getDamage(double eps) {
    return inelasticLaw.getDamage(eps);
  }

  /**
   * Return the Tangent Damage.
   * 
   * @param eps strain.
   * @return damage
   */
  public double getInelasticModulus(double eps) {
    return inelasticLaw.getInelasticModulus(eps);
  }

  /**
   * Constructs a material used in the microplane constitutive model and sets
   * its type to "LeukartRammMaterial".
   */
  public LeukartRammMaterial() {
    this.setLabel("LeukartRammMaterial");
    this.setMaterialValues(new HashMap<String, Double>(3));
  }

  /**
   * Constructs a material used in the microplane constitutive model and sets
   * its type to "LeukartRammMaterial".
   * 
   * @param elast The modulus of elasticity of this Material.
   * @param nu The modulus of Poisson of this Material.
   * @param ratio Its Parameter that represents the ratio between the uniaxial
   *          compressive and tensile strength.
   */
  public LeukartRammMaterial(double elast, double nu, double ratio) {
    this.setLabel("LeukartRammMaterial");
    this.setMaterialValues(new HashMap<String, Double>(3));
    this.setMaterialValues(Material.ELASTICITY, elast);
    this.setMaterialValues(Material.POISSON, nu);
    this.setMaterialValues(MicroplaneMaterial.RATIO, ratio);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getPs(IMatrix e) {
    return this.getPt();
  }

  /**
   * Returns the initial volumetric elasticity module.
   * 
   * @return The initial volumetric elasticity module.
   */
  public double getEvo() {
    return 0.0;
  }

  /**
   * Returns the initial deviatoric elasticity module.
   * 
   * @return The initial deviatoric elasticity module.
   */
  public double getEdo() {
    return 0.0;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getPt() {
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    ArrayList<ConstitutiveModel> al = new ArrayList<ConstitutiveModel>();
    al.add(new UnifiedConstitutiveModel());
    return al;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(ConstitutiveModel a, AnalysisModel am) {
    if (a instanceof UCMMLFBiDissipativeModel) {
      return true;
    }
    if (a instanceof UCMMultipleLoadingFunction) {
      if (!(((UCMMultipleLoadingFunction) a).getFilter() instanceof MLFOCMFixedSCPlaneStressFilter)
          && !(((UCMMultipleLoadingFunction) a).getFilter() instanceof MLFOCMFixedSCPlaneStrainFilter)
          && !(((UCMMultipleLoadingFunction) a).getFilter() instanceof MLFOCMFixedSCAxisymmetricFilter)
          && !(((UCMMultipleLoadingFunction) a).getFilter() instanceof MLFOCMRotationalSCPlaneStressFilter)
          && !(((UCMMultipleLoadingFunction) a).getFilter() instanceof MLFOCMRotationalSCPlaneStrainFilter)
          && !(((UCMMultipleLoadingFunction) a).getFilter() instanceof MLFOCMRotationalSCAxisymmetricFilter)
          && !(((UCMMultipleLoadingFunction) a).getFilter() instanceof MLFOCMThemodynamicalForceDamageModelFilter)
          && !(((UCMMultipleLoadingFunction) a).getFilter() instanceof MLFICMBiDissipativeDamageModelFilter)
          && !(((UCMMultipleLoadingFunction) a).getFilter() instanceof MLFICMVolumetricDamageModelFilter)
          && !(((UCMMultipleLoadingFunction) a).getFilter() instanceof MLFICMVolumetricDeviatoricDamageModelFilter)) {
        return true;
      }
    }
    if (a instanceof UCMSingleLoadingFunction) {
      if (!(((UCMSingleLoadingFunction) a).getFilter() instanceof IsotropicConstitutiveModelFilter)
          && !(((UCMSingleLoadingFunction) a).getFilter() instanceof ElastoPlasticConstitutiveModelFilter)
          && !(((UCMSingleLoadingFunction) a).getFilter() instanceof SLFOCMPseudoRankine)
          && !(((UCMSingleLoadingFunction) a).getFilter() instanceof SLFOCMSODamageDeBorstFilter)) {
        return true;
      }
    }
    return false;
  }
}