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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UcmSingleLoadingFunction;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.VonMisesConstModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmRankine;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmVMisesMixHardening;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmVonMises;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.PlasticEnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing Von Mises material with phase-field.
 * @author Livia Ramos
 * @since 02/07/2020
 * @version 02/07/2020
 */
public class VonMisesPhaseField extends VonMises implements PhaseFieldGeneralMaterial, PlasticEnergeticDegradationFunction {

  private static final long serialVersionUID = 1L;
  
  /**
   * The length scale parameter.
   */
  public static final String LENGTH_SCALE = "LENGTH_SCALE";
  
  /**
   * The energy fracture.
   */
  public static final String FRACTURE_ENERGY = "FRACTURE_ENERGY";

  private EnergeticDegradationFunction g;
  
  /**
   * Plastic degradation function.
   */
  private EnergeticDegradationFunction gp;
  
  private GeometricCrackFunction alpha;

  /**
   * Constructs a Von Mises Material and sets its type to "VonMises".
   */
  public VonMisesPhaseField() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6));//atualizar aqui? mudar de 4 para...
  }

  /**
   * Constructs a Von Mises Material and sets its type to "VonMises", its elasticity modulus to elast, its poisson ratio
   * to ni, its yielding stress to fy and its hardening modulus to hardening.
   * @param elast elast
   * @param hardening hardening
   * @param ni ni
   * @param fy fy
   */
  public VonMisesPhaseField(double elast, double hardening, double ni, double fy,  double l0, double gf) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6));
    this.setMaterialValues(Material.ELASTICITY, elast);
    this.setMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS, hardening);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(ElastoPlasticMaterial.YIELDING, fy);
    this.setMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE, l0);
    this.setMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY, gf);
  }

  /**
   * Constructs a Von Mises Material and sets its type to "VonMises", its elasticity modulus to elast, its poisson ratio
   * to ni, its yielding stress to fy Kinematic Hardening to mixed hardening and its hardening modulus to hardening.
   * @param elast elast
   * @param hardening hardening
   * @param kinematichardening kinematichardening
   * @param ni ni
   * @param fy fy
   */
  public VonMisesPhaseField(double elast, double hardening, double kinematichardening, double ni, double fy, double l0, double gf) {
    this.setLabel("VonMises");
    this.setMaterialValues(new HashMap<String, Double>(4));
    this.setMaterialValues(Material.ELASTICITY, elast);
    this.setMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS, hardening);
    this.setMaterialValues(ElastoPlasticMaterial.KINEMATIC_HARDENING_MODULUS, kinematichardening);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(ElastoPlasticMaterial.YIELDING, fy);
    this.setMaterialValues(PhaseFieldMaterial.LENGTH_SCALE, l0);
    this.setMaterialValues(PhaseFieldMaterial.FRACTURE_ENERGY, gf);
  }


  @Override //Sobrescrever?
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    ArrayList<ConstitutiveModel> al = new ArrayList<ConstitutiveModel>();
    al.add(new VonMisesConstModel());
    return al;

  }

  @Override
  public boolean isCombinable(ConstitutiveModel a, AnalysisModel am) { //Sobrescrever?
    if (a instanceof VonMisesConstModel) {
      return true;
    } else if (a instanceof UcmSingleLoadingFunction) {
      if (((UcmSingleLoadingFunction) a).getFilter() instanceof SlfepCmVonMises && !(this.getMaterialValues().containsKey(ElastoPlasticMaterial.KINEMATIC_HARDENING_MODULUS))) {
        return true;
      }

      if (((UcmSingleLoadingFunction) a).getFilter() instanceof SlfepCmRankine && !(this.getMaterialValues().containsKey(ElastoPlasticMaterial.KINEMATIC_HARDENING_MODULUS))) {
        return true;
      }

      if (((UcmSingleLoadingFunction) a).getFilter() instanceof SlfepCmVMisesMixHardening && this.getMaterialValues().containsKey(ElastoPlasticMaterial.KINEMATIC_HARDENING_MODULUS)) {
        return true;
      }
    }
    return false;
  }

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
   * Get Plastic Energetic Degradation Function of this phase-field material.
   * @return The Plastic Energetic Degradation Function.
   */
  public EnergeticDegradationFunction getGp() {
    return gp;
  }

  /**
   * Modify Plastic Energetic Degradation Function of this phase-field material.
   * @param g The new plastic energetic degradation function.
   */
  public void setGp(EnergeticDegradationFunction gp) {
    this.gp = gp;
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
  
  

}