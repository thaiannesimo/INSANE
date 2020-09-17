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
 * Class that represents the bond law proposed by Hawkins for monotonic loading.
 * @author Saulo Silvestre de Castro
 * @since September 2012
 */

public class HawkinsBondLaw extends BondLaw implements Serializable {

  private static final long serialVersionUID = 1L;
  
  public static final String DESCRIPTION = "Hawkins Bond Law";

  private double s1 = 0.001;
  private double s2 = 0.003;
  private double s3 = 0.011;
  private double t1 = 9000;
  private double tmax = 13500;
  private double tf = 5000;
  private String label = "";

  /**
   * Constructor without parameters.
   */
  public HawkinsBondLaw() {
    this.setLabel("HawkinsBondLaw");
  }

  /**
   * Constructor with parameters.
   * @param s1 s1
   * @param s2 s2
   * @param s3 s3
   * @param t1 t1
   * @param tmax tmax
   * @param tf tf
   */
  public HawkinsBondLaw(double s1, double s2, double s3, double t1, double tmax, double tf) {
    this.setLabel("HawkinsBondLaw");
    this.s1 = s1;
    this.s2 = s2;
    this.s3 = s3;
    this.t1 = t1;
    this.tf = tf;
    this.tmax = tmax;
  }
  
  /**
   * Constructor with map.
   * 
   * @param parameters The parameters of the Bond Law
   */
  public HawkinsBondLaw(HashMap<String, Double> parameters) {
    this.setLabel("HawkinsBondLaw");
    super.setBondLawValues(parameters);
    
    this.s1 = parameters.get(BondLaw.s1);
    this.s2 = parameters.get(BondLaw.s2);
    this.s3 = parameters.get(BondLaw.s3);
    this.t1 = parameters.get(BondLaw.t1);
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
    parametersDefault.put(BondLaw.t1, 0.0);
    parametersDefault.put(BondLaw.tf, 0.0);
    parametersDefault.put(BondLaw.tmax, 0.0);
    return parametersDefault;   
  }
  
  /**
   * getS1.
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
   * getT1.
   * @return the t1
   */
  public double getT1() {
    return t1;
  }

  /**
   * setT1.
   * @param t1 the t1 to set
   */
  public void setT1(double t1) {
    this.t1 = t1;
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

    if (s < s1 || s == s1) {
      ct = t1 / s1;
    }
    if ((s > s1 && s < s2) || (s == s2)) {
      ct = (tmax - t1) / (s2 - s1);

    }
    if ((s > s2 && s < s3) || s == s3) {

      ct = (tf - tmax) / (s3 - s2);
    }
    if ((s > s3)) {

      ct = 0.000000000000001;
    }

    return ct;
  }

  /**
   * Returns the value of secant modulus for a given slip.
   * @param slip Slip
   * @return secantmodulus secantmodulus
   */
  public double getSecantModulus(double slip) {

    double secantModulus;
    double s = Math.abs(slip);
    if (s == 0.0) {
      s = 0.0000000001;
    }

    secantModulus = this.getStress(s) / s;
    return secantModulus;
  }

  /**
   * Returns the value of stress for a given slip.
   * @param slip slip
   * @return stress
   */

  public double getStress(double slip) {
    double s = Math.abs(slip);
    double stress = 0;

    if (s < this.s1 || s == this.s1) {
      stress = t1 * (s / s1);
    }
    if (s > this.s1 && s < this.s2 || s == this.s2) {
      stress = t1 + this.getTangentModulus(s) * (s - s1);
    }
    if (s > this.s2 && s < this.s3 || s == this.s3) {
      stress = this.tmax + this.getTangentModulus(s) * (s - s2);
    }

    if (s > s3) {
      stress = this.tf;
    }

    return stress;
  }

}