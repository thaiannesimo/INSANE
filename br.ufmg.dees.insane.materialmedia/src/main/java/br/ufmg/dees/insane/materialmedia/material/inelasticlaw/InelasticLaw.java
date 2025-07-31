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
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing the Inelastic Law of the Material.
 * @author Samuel Silva Penna
 * @since March 2011
 */
public abstract class InelasticLaw implements Serializable {

  private static final long serialVersionUID = 1L;

  /* The values of this InelasticLaw. */
  private HashMap<String, Double> inelasticLawValues;

  /* The keys for the Map. */
  public static final String EXPONENTIAL = "EXPONENTIAL";
  public static final String POLYNOMIAL = "POLYNOMIAL";
  public static final String LINEAR = "LINEAR";
  public static final String BILINEAR = "BILINEAR";

  public static final String DESCRIPTION = "DESCRIPTION";

  /* DamageLawBiLinear */
  public static final String K0 = "k0";
  public static final String KCR = "kcr";
  public static final String KU = "ku";
  public static final String F0 = "f0";
  public static final String FCR = "fcr";
  public static final String FU = "fu";
  /* DamageLawContinuumPolynomial */
  public static final String TLIM = "tLim";
  public static final String DLIM = "dLim";
  public static final String EEQ = "eEq";
  /* DamageLawExponential && DamageLawPolynomial && HardeningLawExponential */
  public static final String ALPHA = "alpha";
  public static final String BETHA = "betha";
  public static final String KAPPA = "kappa";
  /* DamageLawExponentialJirasek */
  public static final String KAPPA_F = "kappa_f";
  /* DamageLawExponentialGeers */
  public static final String N = "n";
  public static final String N1 = "n1";
  public static final String N2 = "n2";
  public static final String CG = "cg";
  /* DamageLawLinear */
  public static final String KF = "kf";
  /* DamageLawLinearGeneral */
  public static final String FL = "fl";
  public static final String ELASTIC_MODULUS = "elasticModulus";
  public static final String INELASTIC_MODULUS = "inelasticModulus";
  /* DamageLawPotential */
  public static final String A = "a";
  public static final String B = "b";
  /* DamageLawPotentialSimplified */
  /* HardeningLawExponentialGeneral */
  public static final String HARDENING_MODULUS = "hardeningModulus";
  public static final String FY = "fy";
  /* HardeningLawLinear */
  /* HardeningLawSouza */
  private String label;
  private double kappa0;
  private double damageThreshold = 1.0;
  private double rateThreshold = 1.0;
  protected static final double ZERO = 0.000000001;
  /* DamageLawExponentialElastic */
  /** Last elastic strain for reference in elastic unload and reload */
  public static final String EPS_0 = "EPS_0";
  /** Last elastic stress for reference in elastic unload and reload */
  public static final String SIGMA_0 = "SIGMA_0";
  /** Strain on the reload point */
  public static final String EPS_RELOAD = "EPS_RELOAD";

  /**
   * Constructs a InelasticLaw.
   */
  public InelasticLaw() {
  }

  /**
   * Returns the secant damage.
   * @param eps Equivalent Strai.
   * @return The secant damage
   */
  public abstract double getDamage(double eps);

  /**
   * Returns the tangent damage.
   * @param eps Equivalent Strain
   * @return The tangent damage
   */
  public abstract double getInelasticModulus(double eps);

  /**
   * Return the String.
   * @return the label the String
   */
  public String getLabel() {
    return label;
  }

  /**
   * Set the String to label.
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Return the double.
   * @return the kappa0 the double.
   */
  public double getKappa0() {
    return kappa0;
  }

  /**
   * Set the double to kappa0.
   * @param kappa0 the kappa0 to set
   */
  public void setKappa0(double kappa0) {
    this.kappa0 = kappa0;
  }

  /**
   * Return the double.
   * @return the damageThreshold the double.
   */
  public double getDamageThreshold() {
    return damageThreshold;
  }

  /**
   * Set the double to damageThreshold.
   * @param damageThreshold the damageThreshold to set
   */
  public void setDamageThreshold(double damageThreshold) {
    this.damageThreshold = damageThreshold;
  }

  /**
   * Return the double.
   * @return the rateThreshold the double.
   */
  public double getRateThreshold() {
    return rateThreshold;
  }

  /**
   * Set the double to rateThreshold.
   * @param rateThreshold the rateThreshold to set
   */
  public void setRateThreshold(double rateThreshold) {
    this.rateThreshold = rateThreshold;
  }

  /**
   * Return the description of the instance of Inelastic Law.
   * @param instance The instance of the Inelastic Law whose the descripton is
   * required
   * @return The description of the instance of Inelastic Law
   */
  public static String getDescription(InelasticLaw instance) {
    String description = null;
    if (instance instanceof DamageLawBiLinear) {
      description = DamageLawBiLinear.DESCRIPTION;
    }
    if (instance instanceof DamageLawContinuumPolynomial) {
      description = DamageLawContinuumPolynomial.DESCRIPTION;
    }
    if (instance instanceof DamageLawExponential) {
      description = DamageLawExponential.DESCRIPTION;
    }
    if (instance instanceof DamageLawExponentialGeers) {
      description = DamageLawExponentialGeers.DESCRIPTION;
    }
    if (instance instanceof DamageLawLinear) {
      description = DamageLawLinear.DESCRIPTION;
    }
    if (instance instanceof DamageLawLinearGeneral) {
      description = DamageLawLinearGeneral.DESCRIPTION;
    }
    if (instance instanceof DamageLawPolynomial) {
      description = DamageLawPolynomial.DESCRIPTION;
    }
    if (instance instanceof DamageLawPotential) {
      description = DamageLawPotential.DESCRIPTION;
    }
    if (instance instanceof DamageLawPotentialSimplified) {
      description = DamageLawPotentialSimplified.DESCRIPTION;
    }
    if (instance instanceof HardeningLawExponential) {
      description = HardeningLawExponential.DESCRIPTION;
    }
    if (instance instanceof HardeningLawPotential) {
      description = HardeningLawPotential.DESCRIPTION;
    }
    if (instance instanceof HardeningLawLinear) {
      description = HardeningLawLinear.DESCRIPTION;
    }
    if (instance instanceof HardeningLawSouza) {
      description = HardeningLawSouza.DESCRIPTION;
    }
    return description;
  }

  /**
   * Returns a list with description of all instanciable Inelastic Law.
   * @return A list with description of all instanciable Inelastic Law.
   */
  public static ArrayList<String> getInstanciables() {
    ArrayList<String> instanciables = new ArrayList<String>();
    instanciables.add(DamageLawBiLinear.DESCRIPTION);
    instanciables.add(DamageLawContinuumPolynomial.DESCRIPTION);
    instanciables.add(DamageLawExponential.DESCRIPTION);
    instanciables.add(DamageLawExponentialGeers.DESCRIPTION);
    instanciables.add(DamageLawLinear.DESCRIPTION);
    instanciables.add(DamageLawLinearGeneral.DESCRIPTION);
    instanciables.add(DamageLawPolynomial.DESCRIPTION);
    instanciables.add(DamageLawPotential.DESCRIPTION);
    instanciables.add(DamageLawPotentialSimplified.DESCRIPTION);
    instanciables.add(HardeningLawExponential.DESCRIPTION);
    instanciables.add(HardeningLawPotential.DESCRIPTION);
    instanciables.add(HardeningLawLinear.DESCRIPTION);
    instanciables.add(HardeningLawSouza.DESCRIPTION);
    return instanciables;
  }

  /**
   * Return the parameters of the instance of InelasticLaw according with its
   * description.
   * @param description The string description of the inelasticLaw whose the
   * parameters are required
   * @return A HashMap with the parameters of the instance of Inelastic Law
   * according with its description
   */
  public static HashMap<String, Double> getParameters(String description) {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>();
    HashMap<String, Double> parameters = new HashMap<String, Double>();

    if (DamageLawBiLinear.DESCRIPTION.equals(description)) {
      parametersDefault = DamageLawBiLinear.getParametersDefault();
    }
    if (DamageLawContinuumPolynomial.DESCRIPTION.equals(description)) {
      parametersDefault = DamageLawContinuumPolynomial.getParametersDefault();
    }
    if (DamageLawExponential.DESCRIPTION.equals(description)) {
      parametersDefault = DamageLawExponential.getParametersDefault();
    }
    if (DamageLawExponentialGeers.DESCRIPTION.equals(description)) {
      parametersDefault = DamageLawExponentialGeers.getParametersDefault();
    }
    if (DamageLawLinear.DESCRIPTION.equals(description)) {
      parametersDefault = DamageLawLinear.getParametersDefault();
    }
    if (DamageLawLinearGeneral.DESCRIPTION.equals(description)) {
      parametersDefault = DamageLawLinearGeneral.getParametersDefault();
    }
    if (DamageLawPolynomial.DESCRIPTION.equals(description)) {
      parametersDefault = DamageLawPolynomial.getParametersDefault();
    }
    if (DamageLawPotential.DESCRIPTION.equals(description)) {
      parametersDefault = DamageLawPotential.getParametersDefault();
    }
    if (DamageLawPotentialSimplified.DESCRIPTION.equals(description)) {
      parametersDefault = DamageLawPotentialSimplified.getParametersDefault();
    }
    if (HardeningLawExponential.DESCRIPTION.equals(description)) {
      parametersDefault = HardeningLawExponential.getParametersDefault();
    }
    if (HardeningLawPotential.DESCRIPTION.equals(description)) {
      parametersDefault = HardeningLawPotential.getParametersDefault();
    }
    if (HardeningLawLinear.DESCRIPTION.equals(description)) {
      parametersDefault = HardeningLawLinear.getParametersDefault();
    }
    if (HardeningLawSouza.DESCRIPTION.equals(description)) {
      parametersDefault = HardeningLawSouza.getParametersDefault();
    }

    ArrayList<String> keys = new ArrayList<String>();
    keys.addAll(parametersDefault.keySet());

    for (int i = 0; i < keys.size(); i++) {
      parameters.put(keys.get(i), parametersDefault.get(keys.get(i)));
    }

    return parameters;
  }

  /**
   * Creates a instance of Inelastic Law according with its description.
   * @param description The string description of the Inelastic Law to be
   * created
   * @param parameters The parameters of the Inelastic Law to be created
   * @return A instance of Inelastic Law according with its description
   */
  public static InelasticLaw createInstance(String description, HashMap<String, Double> parameters) {
    InelasticLaw inelasticLaw = null;
    if (DamageLawBiLinear.DESCRIPTION.equals(description)) {
      inelasticLaw = new DamageLawBiLinear(parameters);
    }
    if (DamageLawContinuumPolynomial.DESCRIPTION.equals(description)) {
      inelasticLaw = new DamageLawContinuumPolynomial(parameters);
    }
    if (DamageLawExponential.DESCRIPTION.equals(description)) {
      inelasticLaw = new DamageLawExponential(parameters);
    }
    if (DamageLawExponentialGeers.DESCRIPTION.equals(description)) {
      inelasticLaw = new DamageLawExponentialGeers(parameters);
    }
    if (DamageLawLinear.DESCRIPTION.equals(description)) {
      inelasticLaw = new DamageLawLinear(parameters);
    }
    if (DamageLawLinearGeneral.DESCRIPTION.equals(description)) {
      inelasticLaw = new DamageLawLinearGeneral(parameters);
    }
    if (DamageLawPolynomial.DESCRIPTION.equals(description)) {
      inelasticLaw = new DamageLawPolynomial(parameters);
    }
    if (DamageLawPotential.DESCRIPTION.equals(description)) {
      inelasticLaw = new DamageLawPotential(parameters);
    }
    if (DamageLawPotentialSimplified.DESCRIPTION.equals(description)) {
      inelasticLaw = new DamageLawPotentialSimplified(parameters);
    }
    if (HardeningLawExponential.DESCRIPTION.equals(description)) {
      inelasticLaw = new HardeningLawExponential(parameters);
    }
    if (HardeningLawPotential.DESCRIPTION.equals(description)) {
      inelasticLaw = new HardeningLawPotential(parameters);
    }
    if (HardeningLawLinear.DESCRIPTION.equals(description)) {
      inelasticLaw = new HardeningLawLinear(parameters);
    }
    if (HardeningLawSouza.DESCRIPTION.equals(description)) {
      inelasticLaw = new HardeningLawSouza(parameters);
    }
    return inelasticLaw;
  }

  /**
   * Sets Inelastic Law Values.
   * @param inelasticLawValues the materialValues to set
   */
  public void setInelasticLawValues(HashMap<String, Double> inelasticLawValues) {
    this.inelasticLawValues = inelasticLawValues;
  }

  /**
   * Returns the inelastic law values.
   * @return The inelastic law values.
   */
  public HashMap<String, Double> getInelasticLawValues() {
    return inelasticLawValues;
  }

  public double getAuxDamageUnload(double eps, double kappa) {
    double auxD = 0.0;
    return auxD;
  }

  public double getAuxDamageReload(double eps, double kappa) {
    double auxD = 0.0;
    return auxD;
  }

  public double getAuxInelasticModulusUnload(double eps, double kappa) {
    double auxI = 0.0;
    return auxI;
  }

  public double getAuxInelasticModulusReload(double eps, double kappa) {
    double auxI = 0.0;
    return auxI;
  }

  // Testing

  /**
   * This method computes the total energy dissipated over a damage law for a
   * energetic consistent transition from a continuous to a
   * continuous-discontinuous model
   * @param e0 The modulus of elasticity11
   * @param length characteristic length
   * @param epsCr critical equivalent strain
   * @param ft material tensile strength
   * @param dcr critical damage value that establishes the transition from
   * continuous to discontinuous
   * @return totalEnergy the total energy dissipated until epsCr
   * 
   * @see COMI, C., MARIANI, S., and PEREGO, U. An extended FE strategy for
   * transition from continuum damage to mode I cohesive crack propagation. Int.
   * J. Numer. Anal. Meth. Geomech., 2007; 31:213–238
   */

  public abstract double getDamageLawDissipatedEnergy(double e0, double length, double epsCr, double ft, double dcr);

  /**
   * This method computes the function that constitutes the non-linear equation
   * to be solved in order to get the equivalent strain correspondent to a
   * damage value
   * @param value equivalent strain value
   * @param criticalDamage correspondent damage to that equivalent strain value
   * @return equation value
   */
  public abstract double getFunctionForEpsCrBisection(double value, double criticalDamage);

  /**
   * This method founds the value of a equivalent strain that corresponds to a
   * given damage value using the bisection method
   * @param criticalDamage given damage value
   * @return correspondent equivalent strain
   * 
   * Built with a edition of code provided by chat GPT
   */
  public double getEpsCrBisection(double criticalDamage) {
    double tol = 1.0e-12;
    double a = this.kappa0;
    double b = this.kappa0 * 10;
    double fa = this.getFunctionForEpsCrBisection(a, criticalDamage);
    double fb = this.getFunctionForEpsCrBisection(b, criticalDamage);
    if (fa * fb > 0) {
      throw new RuntimeException("No root found in the given interval.");
    }
    while (b - a > tol) {
      double c = (a + b) / 2;
      double fc = this.getFunctionForEpsCrBisection(c, criticalDamage);
      if (fc == 0) {
        return c;
      } else if (fa * fc < 0) {
        b = c;
        fb = fc;
      } else {
        a = c;
        fa = fc;
      }
    }
    return (a + b) / 2;
  }
}