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

package br.ufmg.dees.insane.materialmedia.material.inelasticlaw;

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class representing a general hardening function derivative of a general hardening curve with respect to e. These
 * curves are shown in some papers.
 * @author Anelize Borges Monteiro, Samuel Silva Penna, Roque Pitangueira
 * @since 06/03/2013
 */
public class HardeningLawExponentialGeneral extends InelasticLaw implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String DESCRIPTION = "Hardening Law Exponential General";

  private double hardeningModulus;
  private double a;
  private double b;
  private double n;
  private double k0;
  private double fy;

  /**
   * Constructs a HSEExponentialGeneral. Hardening curve: fy(e) = a * [kappa + (n * e)]^b Hardening function: H(e) = b *
   * a / [kappa + (n * e)]^1 - b
   */
  public HardeningLawExponentialGeneral() {
    this.setLabel("HSEExponentialGeneral");
  }

  /**
   * Constructs a HSEExponentialGeneral. Hardening curve: fy(e) = a * [kappa + (n * e)]^b Hardening function: H(e) = b *
   * a / [kappa + (n * e)]^1 - b
   * @param parameters The parameters of the Inelastic Law
   */
  public HardeningLawExponentialGeneral(HashMap<String, Double> parameters) {
    this.setLabel("HSEExponentialGeneral");
    super.setInelasticLawValues(parameters);

    // this.setHardeningModulus(parameters.get(InelasticLaw.HARDENING_MODULUS));
    this.setA(parameters.get(InelasticLaw.A));
    this.setB(parameters.get(InelasticLaw.B));
    this.setN(parameters.get(InelasticLaw.N));
    this.setK0(parameters.get(InelasticLaw.K0));
    // super.setKappa0(parameters.get(InelasticLaw.K0));
    this.setFy(parameters.get(InelasticLaw.FY));
  }

  /**
   * Return the list of parameters default.
   * @return the list of parameters default.
   */
  public static final HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>(6);
    parametersDefault.put(InelasticLaw.HARDENING_MODULUS, 0.0);
    parametersDefault.put(InelasticLaw.A, 0.0);
    parametersDefault.put(InelasticLaw.B, 0.0);
    parametersDefault.put(InelasticLaw.N, 0.0);
    parametersDefault.put(InelasticLaw.K0, 0.0);
    parametersDefault.put(InelasticLaw.FY, 0.0);
    return parametersDefault;
  }

  @Override
  public double getInelasticModulus(double e) {
    double dw = InelasticLaw.ZERO;
    double eps = k0 + e;
    if (eps >= 0.0) {
      if (eps < k0) {
        dw = 0.0;
      }
      if (eps >= k0) {
        dw = (b * a) / Math.pow((n * e) + k0, 1.0 - b);
      }
    }
    return dw;
  }

  @Override
  public double getDamage(double eps) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the parameter a.
   * @return the parameter a
   */
  public double getA() {
    return a;
  }

  /**
   * Sets the parameter a.
   * @param a to set the parameter a
   */
  public void setA(double a) {
    this.a = a;
  }

  /**
   * Returns the parameter b.
   * @return the parameter b
   */
  public double getB() {
    return b;
  }

  /**
   * Sets the parameter b.
   * @param b to set the parameter b
   */
  public void setB(double b) {
    this.b = b;
  }

  /**
   * Returns the parameter n.
   * @return the parameter n
   */
  public double getN() {
    return n;
  }

  /**
   * Sets the parameter n.
   * @param n to set the parameter n.
   */
  public void setN(double n) {
    this.n = n;
  }

  /**
   * Returns the parameter k0.
   * @return the parameter k0
   */
  public double getK0() {
    return k0;
  }

  /**
   * Sets the parameter k0.
   * @param k0 to set the parameter k0.
   */
  public void setK0(double k0) {
    this.k0 = k0;
  }

  /**
   * Returns the initial yield stress.
   * @return the initial yield stress
   */
  public double getFy() {
    return fy;
  }

  /**
   * Sets the initial yield stress.
   * @param fy to set the initial yield stress
   */
  public void setFy(double fy) {
    this.fy = fy;
  }

  /**
   * Returns the hardening/softening modulus.
   * @return the hardening/softening modulus
   */
  public double getHardeningModulus() {
    return hardeningModulus;
  }

  /**
   * Sets the hardening/softening modulus.
   * @param hardeningModulus hardening/softening to set.
   */
  public void setHardeningModulus(double hardeningModulus) {
    this.hardeningModulus = hardeningModulus;
  }

  /**
   * Returns the hardening/softening modulus.
   * @return the hardening/softening modulus
   */
  public double getInelaticModulus() {
    return hardeningModulus;
  }

  /**
   * Sets the hardening/softening modulus.
   * @param inelaticModulus the hardening/softening to set
   */
  public void setInelaticModulus(double inelaticModulus) {
    this.hardeningModulus = inelaticModulus;
  }

  @Override
  public double getDamageLawDissipatedEnergy(double e0, double length, double epsCr, double ft, double dcr) {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public double getFunctionForEpsCrBisection(double value, double criticalDamage) {
    // TODO Auto-generated method stub
    return 0;
  }

}