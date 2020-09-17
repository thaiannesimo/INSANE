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

package br.ufmg.dees.insane.materialmedia.material.bondlaw;

import java.io.Serializable;
import java.util.HashMap;

/**
 * Class that represents the bond law proposed by Eligehausen for monotonic loading.
 * @author Saulo Silvestre, Roque Pitangueira, Samuel Penna
 * @since August 2012,last modified July 2012
 */

public class DoerrBondLaw extends BondLaw implements Serializable {

  private static final long serialVersionUID = 1L;
  
  public static final String DESCRIPTION = "Doerr Bond Law";

  private double alpha1 = 0.001;

  private double alpha2 = 0.003;

  private double alpha3 = 0.011;

  private double alpha4 = 0.4;

  private double alpha;

  private double fct = 13500;

  private double sf = 5000;

  private String label = "DoerrBondLaw";

  /**
   * Constructor without parameters.
   */
  public DoerrBondLaw() {
    this.setLabel("DoerrBondLaw");
    alpha = alpha1 * alpha2 * alpha3 * alpha4;
  }

  /**
   * Constructor with parameters.
   * @param alpha1 alpha1
   * @param alpha2 alpha2
   * @param alpha3 alpha3
   * @param alpha4 alpha4
   * @param sf sf
   * @param fct fct
   */
  public DoerrBondLaw(double alpha1, double alpha2, double alpha3, double alpha4, double sf, double fct) {
    this.setLabel("DoerrBondLaw");
    this.alpha1 = alpha1;
    this.alpha2 = alpha2;
    this.alpha3 = alpha3;
    this.alpha4 = alpha4;
    this.sf = sf;
    this.fct = fct;
    alpha = alpha1 * alpha2 * alpha3 * alpha4;

  }
  
  /**
   * Constructor with map.
   * 
   * @param parameters The parameters of the Bond Law
   */
  public DoerrBondLaw(HashMap<String, Double> parameters) {
    this.setLabel("DoerrBondLaw");
    super.setBondLawValues(parameters);
    
    this.alpha1 = parameters.get(BondLaw.alfa1);
    this.alpha2 = parameters.get(BondLaw.alfa2);
    this.alpha3 = parameters.get(BondLaw.alfa3);
    this.alpha4 = parameters.get(BondLaw.alfa4);
    this.sf = parameters.get(BondLaw.sf);
    this.fct = parameters.get(BondLaw.fct);
    alpha = alpha1 * alpha2 * alpha3 * alpha4;
  }   
  
  /**
   * Return the list of parameters default.
   * 
   * @return the list of parameters default.
   */
  public static final HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>(6);
    parametersDefault.put(BondLaw.alfa1, 0.0);
    parametersDefault.put(BondLaw.alfa2, 0.0);
    parametersDefault.put(BondLaw.alfa3, 0.0);
    parametersDefault.put(BondLaw.alfa4, 0.0);
    parametersDefault.put(BondLaw.sf, 0.0);
    parametersDefault.put(BondLaw.fct, 0.0);
    return parametersDefault;   
  }  

  /**
   * Returns the alpha1.
   * @return the alpha1
   */
  public double getAlpha1() {
    return alpha1;
  }

  /**
   * Sets the alpha1.
   * @param alpha1 the alpha1 to set
   */
  public void setAlpha1(double alpha1) {
    this.alpha1 = alpha1;
  }

  /**
   * Returns the alpha2.
   * @return the alpha2
   */
  public double getAlpha2() {
    return alpha2;
  }

  /**
   * Sets the alpha2.
   * @param alpha2 the alpha2 to set
   */
  public void setAlpha2(double alpha2) {
    this.alpha2 = alpha2;
  }

  /**
   * Returns the alpha3.
   * @return the alpha3
   */
  public double getAlpha3() {
    return alpha3;
  }

  /**
   * Sets the alpha3.
   * @param alpha3 the alpha3 to set
   */
  public void setAlpha3(double alpha3) {
    this.alpha3 = alpha3;
  }

  /**
   * Returns the alpha4.
   * @return the alpha4
   */
  public double getAlpha4() {
    return alpha4;
  }

  /**
   * Sets the alpha4.
   * @param alpha4 the alpha4 to set
   */
  public void setAlpha4(double alpha4) {
    this.alpha4 = alpha4;
  }

  /**
   * Returns the alpha.
   * @return the alpha
   */
  public double getAlpha() {
    return alpha;
  }

  /**
   * Returns the fct.
   * @return the fct
   */
  public double getFct() {
    return fct;
  }

  /**
   * Sets the fct.
   * @param fct the tmax to set
   */
  public void setFct(double fct) {
    this.fct = fct;
  }

  /**
   * Returns the sf.
   * @return the sf
   */
  public double getSf() {
    return sf;
  }

  /**
   * Sets the sf.
   * @param sf the sf to set
   */
  public void setSf(double sf) {
    this.sf = sf;
  }

  @Override
  public String getLabel() {
    return label;
  }

  @Override
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns the value of tangent modulus for a given slip.
   * @param slip slip
   * @return Tangent modulus
   */
  public double getTangentModulus(double slip) {

    double tm = 0;
    double s = Math.abs(slip);

    if (s < sf) {
      tm = alpha * fct * (4.2 * Math.pow(s, 2) - 9 * s * sf + 5 * Math.pow(sf, 2)) / Math.pow(sf, 3);

    } else {
      tm = 0.000000000000000000000000001;
    }
    return tm;
  }

  /**
   * Returns the value of secant modulus for a given slip.
   * @param slip Slip
   * @return Secant modulus
   */
  public double getSecantModulus(double slip) {

    double s = Math.abs(slip);
    if (s == 0.0) {
      s = 0.000000000001;
    }

    return (this.getStress(s) / s);
  }

  /**
   * Returns the value of stress for a given slip.
   * @param slip slip
   * @return stress
   */

  public double getStress(double slip) {
    double s = Math.abs(slip);
    double stress = 0;
    if (s < sf) {
      stress = fct * (alpha * (5 * (s / sf) - 4.5 * Math.pow((s / sf), 2) + 1.4 * Math.pow(s / sf, 3)));
    } else {

      stress = 0.9 * alpha;
    }

    return stress;
  }

}