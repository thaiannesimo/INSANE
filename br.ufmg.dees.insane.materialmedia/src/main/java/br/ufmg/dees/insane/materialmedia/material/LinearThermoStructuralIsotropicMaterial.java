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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearHeatTransferConstitutiveModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing a thermo-structural material.
 * @author Guilherme Botelho, Rodrigo Peixoto, Roque Pitangueira
 * @since November 2017
 */
public class LinearThermoStructuralIsotropicMaterial extends MultiphysicsMaterial {
  
  private static final long serialVersionUID = 1L;
  
  //Keys to change the acive properties
  public static boolean THERMAL = true;
  public static boolean STRUCTURAL = false;
  
  private boolean activePhysics;
  
  //Inner references to both materials
  private ThermalIsotropicMaterial thermalMaterial;
  private LinearElasticIsotropic structuralMaterial;
  
  /**
   * Inform the user the active physics as a String.
   * @return The active physics.
   */
  public String getActivePhysics() {
    if (activePhysics == THERMAL) {
      return "THERMAL";
    } else {
      return "STRUCTURAL";
    }
  }

  /**
   * Set the active physics. Use one of the static variables of this class as the parameter.
   * @param activePhysics The physics to be activated. 
   */
  public void setActivePhysics(boolean activePhysics) {   
    this.activePhysics = activePhysics;
  }

  /**
   * Constructs a Linear Thermo-structural Isotropic Material and sets its
   * label to "LinearThermoStructuralMaterial".
   */
  public LinearThermoStructuralIsotropicMaterial() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    thermalMaterial = new ThermalIsotropicMaterial();
    structuralMaterial = new LinearElasticIsotropic();
    activePhysics = THERMAL;
  }
  
  /**
   * Constructs a Linear Thermo-structural Isotropic Material and sets its
   * label to "LinearThermoStructuralMaterial".
   */
  public LinearThermoStructuralIsotropicMaterial(
      double elast, double shearmod,double ni, double shearfactor,
      double thermalcoeff, double density, double conductivity, 
      double specificHeat, double emissivity) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.thermalMaterial =
        new ThermalIsotropicMaterial(conductivity, density, specificHeat, emissivity);
    this.structuralMaterial =
        new LinearElasticIsotropic(elast, shearmod, ni, shearfactor, thermalcoeff, density);
    activePhysics = THERMAL;
  }
  
  /**
   * isCombinable.
   * @param a cm
   * @return true or false
   */
  public boolean isCombinable(ConstitutiveModel a) {
    if (a instanceof LinearElasticConstModel) {
      return true;
    } else if (a instanceof LinearHeatTransferConstitutiveModel) {
      return true;
    }
    return false;
  }
  
  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    if (activePhysics == THERMAL) {
      return thermalMaterial.isCombinable(constModel, am);
    } else {
      return structuralMaterial.isCombinable(constModel, am);
    }
  }
  
  
  
  @Override
  public IMatrix getPt() {
    if (activePhysics == THERMAL) {
      return thermalMaterial.getPt();
    } else {
      return structuralMaterial.getPt();
    }
  }
  
  @Override
  public IMatrix getPt(IMatrix e) {
    if (activePhysics == THERMAL) {
      return thermalMaterial.getPt(e);
    } else {
      return structuralMaterial.getPt(e);
    }
  }
  
  @Override
  public IMatrix getPs(IMatrix e) {
    if (activePhysics == THERMAL) {
      return thermalMaterial.getPs();
    } else {
      return structuralMaterial.getPs();
    }
  }
  
  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    if (activePhysics == THERMAL) {
      return thermalMaterial.getConstitutiveModels();
    } else {
      return structuralMaterial.getConstitutiveModels();
    }
  }
  
  @Override
  public Double getMaterialValues(String key) {
    if (activePhysics == THERMAL) {
      return thermalMaterial.getMaterialValues(key);
    } else {
      return structuralMaterial.getMaterialValues(key);
    }
  }
  
  @Override
  public HashMap<String, Double> getMaterialValues() {
    if (activePhysics == THERMAL) {
      return thermalMaterial.getMaterialValues();
    } else {
      return structuralMaterial.getMaterialValues();
    }
  }
  
  @Override
  public HashMap<String, Double> getMaterialValues(AnalysisModel am) {
    if (activePhysics == THERMAL) {
      return thermalMaterial.getMaterialValues(am);
    } else {
      return structuralMaterial.getMaterialValues(am);
    }
  }
  
  /**
   * Sets a material value at a key of material Values.
   * @param key The key to set the material values.
   * @param d The values to set.
   */
  public void setMaterialValues(String key, double d) {
    //Check if key is structural or thermal
    if (key.equalsIgnoreCase(Material.ELASTICITY)
        || key.equalsIgnoreCase(Material.SHEAR_MODULUS)
        || key.equalsIgnoreCase(Material.POISSON)
        || key.equalsIgnoreCase(Material.SHEAR_FACTOR) 
        || key.equalsIgnoreCase(Material.THERMAL_COEFF)) {  
      structuralMaterial.setMaterialValues(key, d);
      return;  
    } 
    if (key.equalsIgnoreCase(Material.CONDUCTIVITY) 
        || key.equalsIgnoreCase(Material.SPECIFIC_HEAT) 
        || key.equalsIgnoreCase(Material.EMISSIVITY)) {      
      thermalMaterial.setMaterialValues(key, d);
      return;
    }
    if (key.equalsIgnoreCase(Material.DENSITY)) {
      structuralMaterial.setMaterialValues(key, d);
      thermalMaterial.setMaterialValues(key, d);
      return;
    }
  }

}
