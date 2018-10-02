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
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * A class representing Material where there is a dependence of its properties with the temperature.
 * This class is abstract because it does not state how the properties depend upon the temperature.
 * @author Guilherme Botelho, Rodrigo Peixoto, Roque Pitangueira
 * @since 21/09/2018
 */
public abstract class TempDependableMaterial extends Material implements TemperatureDependable {
  
  private static final long serialVersionUID = 1L;
  
  
  protected Material material; //The inner object that will be temperature dependent.
  protected Double temperature; //The temperature at which the properties are evaluated.
  
  public Material getMaterial() {
    return material;
  }

  public void setMaterial(Material material) {
    this.material = material;
  }
  
  @Override
  public void setTemperature(double temperature) {
    this.temperature = temperature;
  }
  
  public double getTemperature() {
    return temperature;
  }
  
  protected abstract void setPropertiesAtTemperature();
  
  protected abstract void setDerivedPropertiesAtTemperature();
  
  public double getBulkModulus(AnalysisModel am) {
    setPropertiesAtTemperature();
    return material.getBulkModulus(am);
  }
  
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    setPropertiesAtTemperature();
    return material.getConstitutiveModels();
  }
  
  public InelasticLaw getDamageLaw() {
    setPropertiesAtTemperature();
    return material.getDamageLaw();
  }
  
  public HashMap<String, String> getDocument() {
    setPropertiesAtTemperature();
    return material.getDocument();
  }
  
  public HashMap<String, Double> getMaterialValues() {
    setPropertiesAtTemperature();
    return material.getMaterialValues();
  }
  
  public HashMap<String, Double> getMaterialValues(AnalysisModel am) {
    setPropertiesAtTemperature();
    return material.getMaterialValues(am);
  }
  
  public Double getMaterialValues(String key) {
    setPropertiesAtTemperature();
    return material.getMaterialValues(key);
  }
  
  public IMatrix getPs() {
    setPropertiesAtTemperature();
    return material.getPs();
  }
  
  public IMatrix getPs(IMatrix e) {
    setPropertiesAtTemperature();
    return material.getPs(e);
  }
  
  public IMatrix getPt() {
    setPropertiesAtTemperature();
    return material.getPt();
  }

  public IMatrix getPt(IMatrix e) {
    setPropertiesAtTemperature();
    return material.getPt(e);
  }
  
  public double getShearModulus() {
    setPropertiesAtTemperature();
    return material.getShearModulus();
  }
  
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    return material.isCombinable(constModel, am);
  }
  
  public boolean materialValuesContainsKey(String key) {
    return material.materialValuesContainsKey(key);
  }
  
  public void setDamageLaw(InelasticLaw damageLaw) {
    material.setDamageLaw(damageLaw);
  }
    
  public void setMaterialValues(HashMap<String, Double> materialValues) {
    material.setMaterialValues(materialValues);
  } 
  
  public void setActivePhysics(boolean activePhysics) {
    material.setActivePhysics(activePhysics);
  } 
  
  
}
