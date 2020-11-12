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

/**
 * A class representing a homogenized non-linear heterogeneous biphasic material.
 * @author Pamela Nogueira
 * @since November, 2020
 */
public class HomogenizedMaterial extends Material {

  private static final long serialVersionUID = 1L;
  
  /** Non-linear material (controls the macro non-linear process). */
  private Material nonLinearMat;
  
  /** Granular material (stores the properties of the heterogeneous structure). */
  private GranularMaterial granularMat;
  
  /**
   * Constructs a homogenized non-linear biphasic material.
   */
  public HomogenizedMaterial() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(1));
  }

  /**
   * Constructor method for this class.
   * @param nonLinearMat The non-linear material
   * @param granularMat The granular material
   */
  public HomogenizedMaterial(Material nonLinearMat, GranularMaterial granularMat) {

    String label = this.getClass().getSimpleName();
    this.setLabel(label);

    this.setNonLinearMat(nonLinearMat);
    this.setGranularMat(granularMat);
    
  }

  /**
   * Return the non-linear material.
   * 
   * @return the non-linear material
   */
  public Material getNonLinearMat() {
    return nonLinearMat;
  }


  /**
   * Set the non-linear material.
   * 
   * @param nonLinearMat The non-linear material
   */
  public void setNonLinearMat(Material nonLinearMat) {
    this.nonLinearMat = nonLinearMat;
  }
  

  /**
   * Return the granular material.
   * 
   * @return The granular material
   */
  public GranularMaterial getGranularMat() {
    return granularMat;
  }


  /**
   * Set the granular material.
   * 
   * @param granularMat The granular material
   */
  public void setGranularMat(GranularMaterial granularMat) {
    this.granularMat = granularMat;
  }
  

  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    // TODO Auto-generated method stub
    return false;
  }

}