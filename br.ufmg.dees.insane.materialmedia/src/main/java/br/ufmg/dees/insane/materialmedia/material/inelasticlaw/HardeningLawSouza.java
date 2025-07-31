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
 * A class representing the hardening function of the AISI 1010 low carbon steel, derivative of the hardening curve with
 * respect to e. This curve is shown in the paper "An one-dimensional implementation of a coupled elasto-plastic model
 * for ductile damage" (Esmaeili and Öchsner, 2011) and in the book "Computational Methods for Plasticity: Theory and
 * Applications"(de Souza Neto et al., 2008)
 * @author Samuel Silva Penna, Anelize Borges Monteiro, Roque Pitangueira
 * @since 05/03/2013
 */
public class HardeningLawSouza extends InelasticLaw implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String DESCRIPTION = "Hardening Law Souza";

  private double hardeningModulus;
  private double a;
  private double b;
  private double fy;

  /**
   * Constructs a HSESouza.<br>
   * Hardening curve: fy(e) = 620 + 3300*[1-exp(-0.4 * e)]; Hardening function: H(e) = 0.4 * 3300 * exp(-0.4 * e)
   */
  public HardeningLawSouza() {
    this.setLabel("HSESouza");
  }

  /**
   * Constructs a HSESouza.<br>
   * Hardening curve: fy(e) = 620 + 3300*[1-exp(-0.4 * e)]; Hardening function: H(e) = 0.4 * 3300 * exp(-0.4 * e)
   * @param parameters The parameters of the Inelastic Law
   */
  public HardeningLawSouza(HashMap<String, Double> parameters) {
    this.setLabel("HSESouza");
    super.setInelasticLawValues(parameters);

    // this.setHardeningModulus(parameters.get(InelasticLaw.HARDENING_MODULUS));
    this.setA(parameters.get(InelasticLaw.A));
    this.setB(parameters.get(InelasticLaw.B));
    this.setFy(parameters.get(InelasticLaw.FY));
    // super.setKappa0(kappa0);
  }

  /**
   * Return the list of parameters default.
   * @return the list of parameters default.
   */
  public static final HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>(3);
    parametersDefault.put(InelasticLaw.A, 0.0);
    parametersDefault.put(InelasticLaw.B, 0.0);
    parametersDefault.put(InelasticLaw.FY, 0.0);
    return parametersDefault;
  }

  @Override
  public double getInelasticModulus(double e) {
    double hsm = InelasticLaw.ZERO;
    double eps = this.getKappa0() + e;
    if (eps >= this.getKappa0()) {
      hsm = b * a * Math.exp(-b * e);
    }
    return hsm;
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

  @Override
  public double getDamage(double eps) {
    throw new UnsupportedOperationException("Operation not supported");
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
   * @param inelaticModulus the hardening/softening to set.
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