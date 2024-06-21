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
 * A class representing Damage Material of the type Continuum Polynomial based
 * on Carreira and Chu(1985/1986) stress-strain law.
 * @author Samuel Silva Penna
 * @since March 2011
 */
public class DamageLawContinuumPolynomial extends InelasticLaw implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String DESCRIPTION = "Damage Law Continuum Polynomial";

  private double tLim;
  private double dLim;
  private double eEq;

  /**
   * Constructs a DamageLaw Continuum Polynomial.
   */
  public DamageLawContinuumPolynomial() {
    this.setLabel("DamageLawContinuumPolynomial");
    super.setKappa0(0.0);
  }

  /**
   * Constructs a DamageLaw Continuum Polynomial.
   * @param parameters The parameters of the Inelastic Law
   */
  public DamageLawContinuumPolynomial(HashMap<String, Double> parameters) {
    this.setLabel("DamageLawContinuumPolynomial");
    super.setInelasticLawValues(parameters);

    this.setTLim(parameters.get(InelasticLaw.TLIM));
    this.setDLim(parameters.get(InelasticLaw.DLIM));
    super.setKappa0(parameters.get(InelasticLaw.DLIM));
    this.setEeq(parameters.get(InelasticLaw.EEQ));
  }

  /**
   * Return the list of parameters default.
   * @return the list of parameters default.
   */
  public static final HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>(3);
    parametersDefault.put(InelasticLaw.TLIM, 1.95);
    parametersDefault.put(InelasticLaw.DLIM, 0.00024);
    parametersDefault.put(InelasticLaw.EEQ, 16666.67);
    return parametersDefault;
  }

  @Override
  public double getDamage(double e11) {
    double k = 1.0 / (1.0 - (tLim / (eEq * dLim)));
    double w = 0.0;

    if (e11 > 0.0) {
      w = 1.0 - (1.0 / (eEq * (e11))) * ((tLim * k * (e11 / dLim)) / (k - 1.0 + Math.pow(e11 / dLim, k)));
    }
    if (e11 == 0.0) {
      w = 0.0;
    }

    if (this.getDamageThreshold() < w) {
      this.setRateThreshold(this.getRateThreshold() / w);
      w = this.getDamageThreshold();
    }

    return w;
  }

  @Override
  public double getInelasticModulus(double e11) {
    double k = 1.0 / (1.0 - (tLim / (eEq * dLim)));
    double dw = 0.0;

    if (e11 > 0.0) {
      dw = (tLim * (k * k) * Math.pow(e11 / dLim, k - 1.0)) / (eEq * (dLim * dLim) * Math.pow(k - 1.0 + Math.pow((e11) / dLim, k), 2));
    }
    if (Math.abs(e11) < InelasticLaw.ZERO) {
      dw = 0.0;
    }
    if (Math.abs(dw) < InelasticLaw.ZERO) {
      dw = InelasticLaw.ZERO;
    }

    dw = dw * this.getRateThreshold();

    return dw;
  }

  /**
   * Return the double.
   * @return the fLim the double.
   */
  public double getTLim() {
    return tLim;
  }

  /**
   * Set the double to fLim.
   * @param fLim the fLim to set
   */
  public void setTLim(double fLim) {
    this.tLim = fLim;
  }

  /**
   * Return the double.
   * @return the dLim the double.
   */
  public double getDLim() {
    return dLim;
  }

  /**
   * Set the double to dLim.
   * @param dLim the dLim to set
   */
  public void setDLim(double dLim) {
    this.dLim = dLim;
  }

  /**
   * Return the double.
   * @return the eEq the double.
   */
  public double getEeq() {
    return eEq;
  }

  /**
   * Set the double to eEq.
   * @param eEq the eEq to set
   */
  public void setEeq(double eEq) {
    this.eEq = eEq;
  }

  @Override
  public double getDamageLawDissipatedEnergy(double e0, double length, double epsCr, double ft, double dcr) {
    // Energy dissipated for damage law curve from dLim to the critical
    // equivalent
    // strain. The integral could not be solved analytically, so we are using
    // numerical integration
    double damageLawEnergy = this.integrateDamageEnergyByMidpointRule(0.0, epsCr, 500);
    damageLawEnergy = damageLawEnergy * e0 * length;

    // Comparing to trapezoidal solution
    double damageLawEnergy2 = this.integrateDamageEnergyByTrapezoidalRule(0.0, epsCr, 500);
    damageLawEnergy2 = damageLawEnergy2 * e0 * length;

    // Energy related to the transformation of material to a linear elastic
    // isotropic constitutive model

    double secantEnergy = (1 - dcr) * e0 * length * epsCr * epsCr / 2;

    double totalEnergy = damageLawEnergy - secantEnergy;

    return totalEnergy;
  }
  
  public double getDamageLawDTotalDissipatedEnergy(double e0, double length, double ft) {
    // Energy dissipated for damage law curve from dLim to the critical
    // equivalent
    // strain. The integral could not be solved analytically, so we are using
    // numerical integration
    
    double epsRup = 0.0009;
    
    double damageLawEnergy = this.integrateDamageEnergyByMidpointRule(0.0, epsRup, 500);
    damageLawEnergy = damageLawEnergy * e0 * length;

    double totalEnergy = damageLawEnergy;

    return totalEnergy;
  }

  @Override
  public double getFunctionForEpsCrBisection(double value, double criticalDamage) {
    double k = 1.0 / (1.0 - (tLim / (eEq * dLim)));
    double function = criticalDamage - 1.0 - (1.0 / (eEq * (value))) * ((tLim * k * (value / dLim)) / (k - 1.0 + Math.pow(value / dLim, k)));
    return function;
  }

  /**
   * This method provides the function value for applying the numerical
   * integration methods to get the damage dissipated energy
   * @param value point where the function is computed
   * @return fuction at value point
   */

  private double getFunctionForIntegration(double value) {
    double k = 1.0 / (1.0 - (tLim / (eEq * dLim)));
    double function = (1.0 / eEq) * ((tLim * k * (value / dLim)) / (k - 1.0 + Math.pow(value / dLim, k)));
    return function;
  }

  /**
   * This method numerically solves a integration by the Midpoint Rule
   * @param a lower limit of integration
   * @param b upper limit of integration
   * @param n number of subintervals
   * @return integral estimated value
   * 
   * Adapted from ChatGPT
   */

  private double integrateDamageEnergyByMidpointRule(double a, double b, int n) {
    double h = (b - a) / n; // width of each subinterval
    double sum = 0.0;
    for (int i = 0; i < n; i++) {
      double x = a + (i + 0.5) * h; // midpoint of subinterval
      sum += this.getFunctionForIntegration(x);
    }
    return h * sum;
  }

  /**
   * This method numerically solves a integration by the Trapezoidal Rule
   * @param a lower limit of integration
   * @param b upper limit of integration
   * @param n number of subintervals
   * @return integral estimated value
   * 
   * Adapted from ChatGPT
   */

  private double integrateDamageEnergyByTrapezoidalRule(double a, double b, int n) {
    double h = (b - a) / n; // width of each subinterval
    double sum = (this.getFunctionForIntegration(a) + this.getFunctionForIntegration(b)) / 2.0; // sum
                                                                                                // of
                                                                                                // first
                                                                                                // and
                                                                                                // last
                                                                                                // terms
    for (int i = 1; i < n; i++) {
      double x = a + i * h; // value of x at the current subinterval
      sum += this.getFunctionForIntegration(x);
    }
    return h * sum;
  }

  @Override
  public double getEpsCrBisection(double criticalDamage) {
    return this.dLim;
  }
}