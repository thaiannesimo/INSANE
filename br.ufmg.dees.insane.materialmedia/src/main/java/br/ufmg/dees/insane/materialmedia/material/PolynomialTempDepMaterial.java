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

import java.util.HashMap;
import java.util.Iterator;

/**
 * A class representing Material where the temperature dependency is described by a polynomial.
 * @author Guilherme Botelho, Rodrigo Peixoto, Roque Pitangueira
 * @since 21/09/2018
 */
public class PolynomialTempDepMaterial extends TempDependableMaterial {
  
  private static final long serialVersionUID = 1L;

  /** The values of this Material when they are described by polynomials.
   * The array of doubles represents the coefficients of the polynomial:
   * f(T) = a0 + a1*T + a2*T^2 + ... + an*T^n ,
   * where T is the temperature and f(t) is the polynomial that describes
   * the property in function of the temperature.
   */  
  protected HashMap<String, double[]> materialValuesPolyCoef;
  
  public PolynomialTempDepMaterial() {
    super();
    this.materialValuesPolyCoef = new HashMap<String, double[]>();
  }
   
  /**
   * Set the temperature and update the physical properties to the informed temperature.
   */
  public void setTemperature(double temperature) {
    super.setTemperature(temperature);
    this.setPropertiesAtTemperature();
  }
  
  /**
   * Iterates the map of coefficients and updates the property value
   * in the inner material's map at the informed temperature
   * @param temperature The informed temperature
   */
  protected void setPropertiesAtTemperature() {
    Iterator<String> keysIterator = materialValuesPolyCoef.keySet().iterator();
    while (keysIterator.hasNext()) {
      String key = keysIterator.next();
      double value = getValueAtTemperature(key, temperature);
      material.setMaterialValues(key, value);
    }
  }
  
  /**
   * Iterates the map of coefficients and updates the property value
   * in the inner material's map at the informed temperature
   * @param temperature The informed temperature
   */
  protected void setDerivedPropertiesAtTemperature() {
    Iterator<String> keysIterator = materialValuesPolyCoef.keySet().iterator();
    while (keysIterator.hasNext()) {
      String key = keysIterator.next();
      double value = getDerivedValueAtTemperature(key, temperature);
      material.setMaterialValues(key, value);
    }
  }

  /**
   * Sets a material value polynomial coefficients at a key of material Values coefficients.
   * @param key The key to set the material values.
   * @param coef The coefficients of the value to set.
   */
  public void setMaterialValuesCoeff(String key, double[] coef) {
    double[] coefValues = coef.clone();
    materialValuesPolyCoef.put(key, coefValues);
  }
  
  /**
   * Sets MaterialValues coefficients.
   * @param materialValuesCoeff the materialValues polynomial coefficients to set
   */
  public void setMaterialValuesCoeff(HashMap<String, double[]> materialValuesCoeff) {
    materialValuesPolyCoef = materialValuesCoeff;    
  }

  /**
   * Calculate the derivative of the property function at the informed temperature.
   * @param coeficients The coeficients of the poynimial that represents the relationship between the property and the temperature.
   * @param temperature The temperature at which the derivative should be evaluated.
   * @return
   */
  protected double getValueAtTemperature(String key, double temperature) {
    double[] coeficients = materialValuesPolyCoef.get(key);
    double result = 0.0;
    for (int i = 0; i < coeficients.length; i++) {
      result = result + coeficients[i] * Math.pow(temperature, i);
    }
    return result;
  }
  
  /**
   * Calculate the property at the informed temperature.
   * @param coeficients The coeficients of the poynimial that represents the relationship between the property and the temperature.
   * @param temperature The temperature at which the derivative should be evaluated.
   * @return
   */
  protected double getDerivedValueAtTemperature(String key, double temperature) {
    double[] coeficients = materialValuesPolyCoef.get(key);
    double result = 0.0;
    for (int i = 1; i < coeficients.length; i++) {
      result = result + i * coeficients[i] * Math.pow(temperature, i - 1);
    }
    return result;
  }
  
  /**
   * Returns the maximum degree of the polynomial used to describe the temperature dependence
   */
  public int getMaxPolinomialDegree() {
    int maxPolyDegree = 0;
    Iterator<String> keysIterator = materialValuesPolyCoef.keySet().iterator();
    while (keysIterator.hasNext()) {
      String key = keysIterator.next();
      int degree = materialValuesPolyCoef.get(key).length - 1;
      if (degree > maxPolyDegree) {
        maxPolyDegree = degree;
      } 
    }        
    return maxPolyDegree;
  }

  @Override
  public int getTemperatureDependenceIntegrationOrder() {
    return this.getMaxPolinomialDegree();
  }
  
  @Override
  public double[] getMaterialValueAsVector(String key) {    
    return materialValuesPolyCoef.get(key); 
 }

}
