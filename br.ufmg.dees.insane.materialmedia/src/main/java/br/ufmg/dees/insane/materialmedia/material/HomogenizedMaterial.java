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

import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * A class representing a homogenized heterogeneous biphasic material.
 * @author Pamela Nogueira
 * @since November, 2020
 */

public class HomogenizedMaterial extends Material {

  private static final long serialVersionUID = 1L;
  
  /** Macroscale material (controls the macro process). */
  private Material macroscaleMat;
  
  /** Granular microscale material (stores the properties of the heterogeneous structure). */
  private GranularMaterial microscaleMat;
  
  /** Elastic tensor obtained after homogenization. */
  private Tensor elasticTensorHomogenized;
  
  /**
   * Constructs a homogenized biphasic material.
   */
  public HomogenizedMaterial() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(1));
  }

  /**
   * Constructor method for this class.
   * @param macroscaleMat The macroscale material
   * @param microscaleMat The microscale (granular) material 
   */
  public HomogenizedMaterial(Material macroscaleMat, GranularMaterial microscaleMat) {

    String label = this.getClass().getSimpleName();
    this.setLabel(label);

    this.setMacroscaleMat(macroscaleMat);
    this.setMicroscaleMat(microscaleMat);
  }

  /**
   * Return the macroscale material
   * 
   * @return the macroscale material
   */
  public Material getMacroscaleMat() {
    return macroscaleMat;
  }

  /**
   * Set the macroscale material
   * 
   * @param macroscaleMat the macroscale material
   */
  public void setMacroscaleMat(Material macroscaleMat) {
    this.macroscaleMat = macroscaleMat;
  }

  /**
   * Return the microscale (granular) material
   * 
   * @return the microscale material
   */
  public GranularMaterial getMicroscaleMat() {
    return microscaleMat;
  }

  /**
   * Set the microscale (granular) material
   * 
   * @param microscaleMat the microscale material
   */
  public void setMicroscaleMat(GranularMaterial microscaleMat) {
    this.microscaleMat = microscaleMat;
  }

  /**
   * Return the DamageLaw for the macroscale material.
   * @return the damageLaw the DamageLaw.
   */
  public InelasticLaw getDamageLaw() {
    return this.macroscaleMat.getDamageLaw();
  }

  /**
   * Return the elastic tensor obtained by homogenization of the microcontinuum.
   * @return the homogenized elastic tensor.
   */
  public Tensor getElasticTensorHomogenized() {
    return elasticTensorHomogenized;
  }

  /**
   * Set the elastic tensor obtained by homogenization of the microcontinuum.
   * @param elasticTensorHomogenized the homogenized elastic tensor.
   */
  public void setElasticTensorHomogenized(Tensor elasticTensorHomogenized) {
    this.elasticTensorHomogenized = elasticTensorHomogenized;
  }

  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    // TODO Auto-generated method stub
    return null;
  }

}