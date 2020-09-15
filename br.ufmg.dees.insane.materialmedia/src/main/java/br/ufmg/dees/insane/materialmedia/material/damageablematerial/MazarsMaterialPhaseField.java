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

import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;

import java.io.Serializable;
import java.util.HashMap;

/**
 * MazarsMaterial with phase field parameters.
 * @author Livia Ramos
 * @since 13/09/2020
 */
public class MazarsMaterialPhaseField extends MazarsMaterial implements PhaseFieldGeneralMaterial, Damageable, Serializable {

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
   * Constructs a Concrete bilinear Material.
   */
  public MazarsMaterialPhaseField() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(4, 1));
  }

  /**
   * The Constructor method for this class.
   * @param e0 e0
   * @param ni ni
   * @param ko ko
   */
  public MazarsMaterialPhaseField(double e0, double ni, double ko, double l0, double gf) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(5));
    this.setMaterialValues(Material.ELASTICITY, e0);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(MazarsMaterial.KAPPA_0, ko);
    this.setMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE, l0);
    this.setMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY, gf);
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
   * @param gp The new plastic energetic degradation function.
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