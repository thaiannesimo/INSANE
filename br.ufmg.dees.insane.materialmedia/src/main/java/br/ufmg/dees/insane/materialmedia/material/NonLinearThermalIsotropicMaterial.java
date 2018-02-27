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
import br.ufmg.dees.insane.analysismodel.HeatTransfer;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.NonLinearHeatTransferCm;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * A class representing non linear thermal materials.
 * @author Guilherme Botelho, Rodrigo Peixoto, Roque Pitangueira
 * @since Jan 2018.
 */
public class NonLinearThermalIsotropicMaterial extends ThermalIsotropicMaterial {

  private static final long serialVersionUID = 1L;

  //Arrays for the polynomials coefficients 
  double[] conductivity;
  double[] density;
  double[] specificHeat;
  double[] emissivity;
  
  /**
   * The constructor of this class.
   */
  public NonLinearThermalIsotropicMaterial() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(4));
    double conductivity = 1.0;
    double density = 1.0;
    double specificHeat = 1.0;
    double emissivity = 1.0;

    this.setMaterialValues(Material.CONDUCTIVITY, conductivity);
    this.setMaterialValues(Material.DENSITY, density);
    this.setMaterialValues(Material.SPECIFIC_HEAT, specificHeat);
    this.setMaterialValues(Material.EMISSIVITY, emissivity);
  }
  
  /**
   * The complete constructor of this class.
   */
  public NonLinearThermalIsotropicMaterial (double[] conductivity, double[] density, double[] specificHeat, double[] emissivity) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(4));
    this.conductivity = conductivity;
    this.density = density;
    this.specificHeat = specificHeat;
    this.emissivity = emissivity;
    
    //Initialize the map using default values
    this.setMaterialValues(Material.CONDUCTIVITY, 1.0);
    this.setMaterialValues(Material.DENSITY, 1.0);
    this.setMaterialValues(Material.SPECIFIC_HEAT, 1.0);
    this.setMaterialValues(Material.EMISSIVITY, 1.0);   
  }
  
  /**
   * Returns the matrix containing the secant properties of this material.
   * @param temperature The temperature on which the properties will be evaluated.
   * @return A IMatrix object containing the material secant properties at the informed temperature.
   */
  public IMatrix getPs(double temperature) {
    double cond = 0.0;
    for (int i = 0; i < conductivity.length; i++) {
      cond = cond + conductivity[i] * Math.pow(temperature,i);
    }
    IMatrix ps = new IMatrix(3, 3);
    ps.setElement(0, 0, cond);
    ps.setElement(0, 1, 0);
    ps.setElement(0, 2, 0);
    ps.setElement(1, 0, 0);
    ps.setElement(1, 1, cond);
    ps.setElement(1, 2, 0);
    ps.setElement(2, 0, 0);
    ps.setElement(2, 1, 0);
    ps.setElement(2, 2, cond);
    return ps;
  }
  
  /**
   * Returns the matrix containing the tangent properties of this material.
   * @param temperature The temperature on which the properties will be evaluated.
   * @return A IMatrix object containing the material tangent properties at the informed temperature.
   */
  public IMatrix getPt(double temperature) {
    double condDeriv = 0.0;
    for (int i = 1; i < conductivity.length; i++) {
      condDeriv = condDeriv + i * conductivity[i] * Math.pow(temperature,i - 1);
    }
    IMatrix pt = new IMatrix(3, 3);
    pt.setElement(0, 0, condDeriv);
    pt.setElement(0, 1, 0);
    pt.setElement(0, 2, 0);
    pt.setElement(1, 0, 0);
    pt.setElement(1, 1, condDeriv);
    pt.setElement(1, 2, 0);
    pt.setElement(2, 0, 0);
    pt.setElement(2, 1, 0);
    pt.setElement(2, 2, condDeriv);
    return pt;
  }

  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    ArrayList<ConstitutiveModel> al = new ArrayList<ConstitutiveModel>();
    al.add(new NonLinearHeatTransferCm());
    return al;
  }
  
  /**
   * isCombinable.
   * @param a cm
   * @return true or false
   */
  public boolean isCombinable(ConstitutiveModel a) {
    if (a instanceof NonLinearHeatTransferCm) {
      return true;
    } else {    
      return false;
    }
  }

  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    if (constModel instanceof NonLinearHeatTransferCm) {
      return true;
    } else {
      return false;
    }
  }

  @Override
  public HashMap<String, Double> getMaterialValues(AnalysisModel am) {
    HashMap<String, Double> materialValues = new HashMap<String, Double>();
    if (am instanceof HeatTransfer) {
      materialValues.put(Material.CONDUCTIVITY, this.getMaterialValues(Material.CONDUCTIVITY));
    } else {
      materialValues = this.getMaterialValues();
    }
    return materialValues;
  }
  
  /**
   * 
   * @param values The coefficients of the polynomial representing the relationship
   *     between the thermal conductivity and the temperature.
   */
  public void setConductivity(double[] values) {
    this.conductivity = values;
  }

  /**
   * 
   * @param values The coefficients of the polynomial representing the relationship
   *     between the specific heat and the temperature.
   */
  public void setSpecificHeat(double[] values) {
    this.specificHeat = values;
  }
  
  /**
   * 
   * @param values The coefficients of the polynomial representing the relationship
   *     between the emissivity and the temperature.
   */
  public void setEmissivity(double[] values) {
    this.emissivity = values;
  }

  /**
   * 
   * @param values The coefficients of the polynomial representing the relationship
   *     between the density and the temperature.
   */
  public void setDensity(double[] values) {
    this.density = values;
  }
  
  /**
   * Returns the maximum degree of the polynomial used to describe the thermal conductivity.
   */
  public int getMaxPolinomialDegree() {
    return (this.conductivity.length - 1);
  }
  
  
  
}
