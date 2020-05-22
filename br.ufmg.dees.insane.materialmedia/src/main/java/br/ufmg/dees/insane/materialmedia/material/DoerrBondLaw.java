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

import java.io.Serializable;
import java.util.HashMap;

/**
 * 
 * Class that represents the bond law proposed by Eligehausen for monotonic
 * loading.
 * 
 * @author Saulo Silvestre, Roque Pitangueira, Samuel Penna
 * @since August 2012,last modified July 2012
 */

public class DoerrBondLaw extends BondLaw implements Serializable {

  private static final long serialVersionUID = 1L;
  
  public static final String DESCRIPTION = "Doerr Bond Law";

  private double alfa1 = 0.001;

  private double alfa2 = 0.003;

  private double alfa3 = 0.011;

  private double alfa4 = 0.4;

  private double alfa;

  private double fct = 13500;

  private double sf = 5000;

  private String label = "DoerrBondLaw";

  /**
   * Constructor without parameters.
   */
  public DoerrBondLaw() {
    this.setLabel("DoerrBondLaw");
    alfa = alfa1 * alfa2 * alfa3 * alfa4;
  }

  /**
   * Constructor with parameters.
   * 
   * @param alfa1 alfa1
   * @param alfa2 alfa2
   * @param alfa3 alfa3
   * @param alfa4 alfa4
   * @param sf sf
   * @param fct fct
   */
  public DoerrBondLaw(double alfa1, double alfa2, double alfa3, double alfa4, double sf, double fct) {
    this.setLabel("DoerrBondLaw");
    this.alfa1 = alfa1;
    this.alfa2 = alfa2;
    this.alfa3 = alfa3;
    this.alfa4 = alfa4;
    this.sf = sf;
    this.fct = fct;
    alfa = alfa1 * alfa2 * alfa3 * alfa4;

  }
  
  /**
   * Constructor with map.
   * 
   * @param parameters The parameters of the Bond Law
   */
  public DoerrBondLaw(HashMap<String, Double> parameters) {
    this.setLabel("DoerrBondLaw");
    super.setBondLawValues(parameters);
    
    this.alfa1 = parameters.get(BondLaw.alfa1);
    this.alfa2 = parameters.get(BondLaw.alfa2);
    this.alfa3 = parameters.get(BondLaw.alfa3);
    this.alfa4 = parameters.get(BondLaw.alfa4);
    this.sf = parameters.get(BondLaw.sf);
    this.fct = parameters.get(BondLaw.fct);
    alfa = alfa1 * alfa2 * alfa3 * alfa4;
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
   * @return the alfa1
   */
  public double getAlfa1() {
    return alfa1;
  }

  /**
   * @param alfa1 the alfa1 to set
   */
  public void setAlfa1(double alfa1) {
    this.alfa1 = alfa1;
  }

  /**
   * @return the alfa2
   */
  public double getAlfa2() {
    return alfa2;
  }

  /**
   * @param alfa2 the alfa2 to set
   */
  public void setAlfa2(double alfa2) {
    this.alfa2 = alfa2;
  }

  /**
   * @return the alfa3
   */
  public double getAlfa3() {
    return alfa3;
  }

  /**
   * @param alfa3 the alfa3 to set
   */
  public void setAlfa3(double alfa3) {
    this.alfa3 = alfa3;
  }

  /**
   * @return the alfa4
   */
  public double getAlfa4() {
    return alfa4;
  }

  /**
   * @param alfa4 the alfa4 to set
   */
  public void setAlfa4(double alfa4) {
    this.alfa4 = alfa4;
  }

  /**
   * @return the alfa
   */
  public double getAlfa() {
    return alfa;
  }

  /**
   * @return the fct
   */
  public double getFct() {
    return fct;
  }

  /**
   * @param fct the tmax to set
   */
  public void setFct(double fct) {
    this.fct = fct;
  }

  /**
   * @return the sf
   */
  public double getSf() {
    return sf;
  }

  /**
   * @param sf the sf to set
   */
  public void setSf(double sf) {
    this.sf = sf;
  }

  /**
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns the value of tangent modulus for a given slip.
   * 
   * @param slip slip
   * @return Tangent modulus
   */
  public double getTangentModulus(double slip) {

    double tm = 0;
    double s = Math.abs(slip);

    if (s < sf) {
      tm = alfa * fct * (4.2 * Math.pow(s, 2) - 9 * s * sf + 5 * Math.pow(sf, 2)) / Math.pow(sf, 3);

    } else {
      tm = 0.000000000000000000000000001;
    }
    return tm;
  }

  /**
   * Returns the value of secant modulus for a given slip.
   * 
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
   * 
   * @param slip slip
   * @return stress
   */

  public double getStress(double slip) {
    double s = Math.abs(slip);
    double stress = 0;
    if (s < sf) {
      stress = fct * (alfa * (5 * (s / sf) - 4.5 * Math.pow((s / sf), 2) + 1.4 * Math.pow(s / sf, 3)));
    } else {

      stress = 0.9 * alfa;
    }

    return stress;
  }
}
