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

public class EligehausenBondLaw extends BondLaw implements Serializable {

  private static final long serialVersionUID = 1L;
  
  public static final String DESCRIPTION = "Eligehausen Bond Law";

  private double s1 = 0.001;

  private double s2 = 0.003;

  private double s3 = 0.011;

  private double alpha = 0.4;

  private double tmax = 13500;

  private double tf = 5000;
  private String label = "Eligehausen Bond Law";

  /**
   * Constructor without parameters.
   */
  public EligehausenBondLaw() {
    this.setLabel("Eligehausen Bond Law");
  }

  /**
   * Constructor with parameters.
   * @param s1 s1
   * @param s2 s2
   * @param s3 s3
   * @param alfa alfa
   * @param tmax tmax
   * @param tf tf
   */
  public EligehausenBondLaw(double s1, double s2, double s3, double alfa, double tmax, double tf) {
    this.setLabel("Eligehausen Bond Law");
    this.s1 = s1;
    this.s2 = s2;
    this.s3 = s3;
    this.alpha = alfa;
    this.tf = tf;
    this.tmax = tmax;
  }

  /**
   * Constructor with map.
   * 
   * @param parameters The parameters of the Bond Law
   */
  public EligehausenBondLaw(HashMap<String, Double> parameters) {
    this.setLabel("Eligehausen Bond Law");
    super.setBondLawValues(parameters);
    
    this.s1 = parameters.get(BondLaw.s1);
    this.s2 = parameters.get(BondLaw.s2);
    this.s3 = parameters.get(BondLaw.s3);
    this.alpha = parameters.get(BondLaw.alfa);
    this.tf = parameters.get(BondLaw.tf);
    this.tmax = parameters.get(BondLaw.tmax);
  } 
  
  /**
   * Return the list of parameters default.
   * 
   * @return the list of parameters default.
   */
  public static final HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>(6);
    parametersDefault.put(BondLaw.s1, 0.0);
    parametersDefault.put(BondLaw.s2, 0.0);
    parametersDefault.put(BondLaw.s3, 0.0);
    parametersDefault.put(BondLaw.alfa, 0.0);
    parametersDefault.put(BondLaw.tf, 0.0);
    parametersDefault.put(BondLaw.tmax, 0.0);
    return parametersDefault;   
  }
  
  /**
   * @return the s1
   */
  public double getS1() {
    return s1;
  }

  /**
   * setS1.
   * @param s1 the s1 to set
   */
  public void setS1(double s1) {
    this.s1 = s1;
  }

  /**
   * getS2.
   * @return the s2
   */
  public double getS2() {
    return s2;
  }

  /**
   * setS2.
   * @param s2 the s2 to set
   */
  public void setS2(double s2) {
    this.s2 = s2;
  }

  /**
   * getS3.
   * @return the s3
   */
  public double getS3() {
    return s3;
  }

  /**
   * setS3.
   * @param s3 the s3 to set
   */
  public void setS3(double s3) {
    this.s3 = s3;
  }

  /**
   * Returns the alpha.
   * @return the alpha
   */
  public double getAlpha() {
    return alpha;
  }

  /**
   * Sets the alpha.
   * @param alpha the alpha to set
   */
  public void setAlpha(double alpha) {
    this.alpha = alpha;
  }

  /**
   * Returns the tmax.
   * @return the tmax
   */
  public double getTmax() {
    return tmax;
  }

  /**
   * Sets the tmax.
   * @param tmax the tmax to set
   */
  public void setTmax(double tmax) {
    this.tmax = tmax;
  }

  /**
   * Returns the tf.
   * @return the tf
   */
  public double getTf() {
    return tf;
  }

  /**
   * Sets the tf.
   * @param tf the tf to set
   */
  public void setTf(double tf) {
    this.tf = tf;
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
    double ct = 0.0;
    double s = Math.abs(slip);

    if (s == 0.0) {
      s = 0.0000001;
    }

    if (s < s1 || s == s1) {
      ct = this.alpha * this.tmax * Math.pow(s / this.s1, (this.alpha - 1)) * (1 / this.s1);
    }
    if ((s > this.s1 && s < this.s2) || (s > this.s3)) {
      ct = 0.00000001;

    }
    if ((s > this.s2 && s < this.s3)) {

      ct = (this.tf - this.tmax) / (this.s3 - this.s2);
    }

    return ct;
  }

  /**
   * Returns the value of secant modulus for a given slip.
   * @param slip Slip
   * @return Secant modulus
   */
  public double getSecantModulus(double slip) {

    double s = Math.abs(slip);
    if (s == 0.0) {
      s = 0.0000001;
    }

    return (this.getStress(s) / s);
  }

  /**
   * Returns the value of stress for a given slip.
   * @param slip slip
   * @return stress
   */

  public double getStress(double slip) {
    double aux = Math.abs(slip);
    double stress = 0;
    if (aux < this.s1 || aux == this.s1) {
      stress = this.tmax * Math.pow((aux / this.s1), this.alpha);
    }
    if (aux > this.s1 && aux < this.s2 || aux == this.s2) {
      stress = this.tmax;
    }
    if (aux > this.s2 && aux < this.s3 || aux == this.s3) {
      stress = this.tmax - (this.tmax - this.tf) * ((aux - this.s2) / (this.s3 - this.s2));
    }

    if (aux > s3) {
      stress = this.tf;
    }

    return stress;
  }

}