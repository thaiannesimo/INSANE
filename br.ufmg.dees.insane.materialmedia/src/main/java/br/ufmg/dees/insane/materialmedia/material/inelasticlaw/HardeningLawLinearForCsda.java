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
 * A class representing Damage Material of the type BiLinear.
 * @author Samuel Silva Penna
 * @since March 2013
 */
public class HardeningLawLinearForCsda extends InelasticLaw implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String DESCRIPTION = "Hardening Law Linear for Csda";

  private double hardeningModulus;
  
  // ---------------------------------------------------------------------
  
  /** Fracture energy per unit of area. */
  private double gf;

  /** The initial localization bandwidth at the bifurcation time. */
  private double hb;

  /** The bandwidth numerical limit: strong discontinuity regime. */
  private double k;

  /** The current localization bandwidth. */
  private double h;

  /** The stress-like variable at the bifurcation time. */
  private double qb;

  /** The strain-like variable at the bifurcation time. */
  private double ab;

  /** The stress-like variable at the strong discontinuity initiation time. */
  private double qsd;

  /** The strain-like variable at the strong discontinuity initiation time. */
  private double asd;
  
  /** The unidimensional yield stress. */
  private double sy;
  
  /** The intrinsic hardening modulus. */
  private double intrinsicH;

  /**
   * The parameter that defines the weak discontinuity regime range: qsd = qb + beta * (sy - qb) (qsd = the stress-like variable for
   * SD regime).
   */
  private double beta;

  /** A key for current regime: bifurcation achieved or not. */
  private boolean bifurcated = false;

  /** A key for current regime: strong discontinuity condition achieved or not. */
  private boolean strgReg = false;

  /**
   * A key for non-variable bandwidth analysis: direct strong discontinuity regime for inelastic behavior.
   */
  private boolean directStrgReg = false;

  // ---------------------------------------------------------------------

  /**
   * Set the fracture energy.
   * @param e A double.
   */
  public void setGf(double e) {
    this.gf = e;
  }

  /**
   * Get the fracture energy.
   * @return gf A double.
   */
  public double getGf() {
    return gf;
  }

  /**
   * Set the localization bandwidth at the bifurcation time.
   * @param bandwidth A double.
   */
  public void setHb(double bandwidth) {
    this.hb = bandwidth;
  }

  /**
   * Get the localization bandwidth at the bifurcation time.
   * @return hb A double.
   */
  public double getHb() {
    return hb;
  }

  /**
   * Set the current localization bandwidth.
   * @param bandwidth A double.
   */
  public void setH(double bandwidth) {
    this.h = bandwidth;
  }

  /**
   * Get the current localization bandwidth.
   * @return h A double.
   */
  public double getH() {
    return h;
  }

  /**
   * Set the stress-like variable at the bifurcation time.
   * @param q A double.
   */
  public void setQb(double q) {
    this.qb = q;
  }

  /**
   * Get the stress-like variable at the bifurcation time.
   * @return qb A double.
   */
  public double getQb() {
    return qb;
  }

  /**
   * Set the strain-like variable at the bifurcation time.
   * @param a A double.
   */
  public void setAb(double a) {
    this.ab = a;
  }

  /**
   * Get the strain-like variable at the bifurcation time.
   * @return ab A double.
   */
  public double getAb() {
    return ab;
  }

  /**
   * Set the stress-like variable at the strong discontinuity initiation time.
   * @param q A double.
   */
  public void setQsd(double q) {
    this.qsd = q;
  }

  /**
   * Get the stress-like variable at the strong discontinuity initiation time.
   * @return qsd A double.
   */
  public double getQsd() {
    return qsd;
  }

  /**
   * Set the strain-like variable at the strong discontinuity initiation time.
   * @param asd A double.
   */
  public void setAsd(double asd) {
    this.asd = asd;
  }

  /**
   * Get the strain-like variable at the strong discontinuity initiation time.
   * @return asd A double.
   */
  public double getAsd() {
    return asd;
  }
  
  /**
   * Set the unidimensional yield stress.
   * @param sy A double.
   */
  public void setSy(double sy) {
    this.sy = sy;
  }

  /**
   * Get the the unidimensional yield stress.
   * @return sy A double.
   */
  public double getSy() {
    return sy;
  }
  
  /**
   * Set the intrinsic hardening modulus.
   * @param intrinsicH A double.
   */
  public void setIntrinsicH(double intrinsicH) {
    this.intrinsicH = intrinsicH;
  }

  /**
   * Get the intrinsic hardening modulus.
   * @return intrinsicH A double.
   */
  public double getIntrinsicH() {
    return intrinsicH;
  }

  /**
   * Set the beta parameter.
   * @param b A double.
   */
  public void setBeta(double b) {
    this.beta = b;
  }

  /**
   * Get the beta parameter.
   * @return beta A double.
   */
  public double getBeta() {
    return beta;
  }

  /**
   * Set the bandwidth numerical limit for strong discontinuity regime.
   * @param sdBandwidth A double.
   */
  public void setK(double sdBandwidth) {
    this.k = sdBandwidth;
  }

  /**
   * Get the bandwidth numerical limit for strong discontinuity regime.
   * @return k A double.
   */
  public double getK() {
    return k;
  }

  /**
   * Set the bifurcation regime key.
   * @param bif A boolean.
   */
  public void setBifurcationRegime(boolean bif) {
    this.bifurcated = bif;
  }

  /**
   * Get the bifurcation regime key.
   * @return bifurcated A boolean.
   */
  public boolean getBifurcationRegime() {
    return bifurcated;
  }

  /**
   * Set the strong discontinuity regime key.
   * @param sd A boolean.
   */
  public void setStrongDiscontRegime(boolean sd) {
    this.strgReg = sd;
  }

  /**
   * Get the strong discontinuity regime key.
   * @return strgReg A boolean.
   */
  public boolean getStrongDiscontRegime() {
    return strgReg;
  }

  /**
   * Set the key for direct strong discontinuity regime.
   * @param dsd A boolean.
   */
  public void setDirectStrongDiscontRegime(boolean dsd) {
    this.directStrgReg = dsd;
  }

  /**
   * Get the key for direct strong discontinuity regime.
   * @return directStrgReg A boolean.
   */
  public boolean getDirectStrongDiscontRegime() {
    return directStrgReg;
  }

  // ---------------------------------------------------------------------
  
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
   * @param inelaticModulus the hardening/softening to set
   */
  public void setInelaticModulus(double inelaticModulus) {
    this.hardeningModulus = inelaticModulus;
  }

  /**
   * Constructs a HSELinear.
   */
  public HardeningLawLinearForCsda() {
    this.setLabel("HSELinearForCsda");
  }

  /**
   * Constructs a HSELinear.
   * @param parameters The parameters of the Inelastic Law
   */
  public HardeningLawLinearForCsda(HashMap<String, Double> parameters) {
    this.setLabel("HSELinearForCsda");
    super.setInelasticLawValues(parameters);

    this.setInelaticModulus(parameters.get(InelasticLaw.HARDENING_MODULUS));
    super.setKappa0((parameters.get(InelasticLaw.FY)) / (parameters.get(InelasticLaw.ELASTIC_MODULUS)));
  }

  /**
   * Return the list of parameters default.
   * @return the list of parameters default.
   */
  public static final HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>(3);
    parametersDefault.put(InelasticLaw.HARDENING_MODULUS, -2000.0);
    parametersDefault.put(InelasticLaw.FY, 2.0);
    parametersDefault.put(InelasticLaw.ELASTIC_MODULUS, 20000.0);
    return parametersDefault;
  }

  /**
   * Constructs a HSELinear.
   * @param inelaticModulus the hardening/softening to set.
   */
  public HardeningLawLinearForCsda(double inelaticModulus) {
    this.setLabel("HSELinearForCsda");
    this.setInelaticModulus(inelaticModulus);
  }
  
  /**
   * Constructs a HSELinear.
   * @param inelaticModulus the hardening/softening to set.
   */
  public HardeningLawLinearForCsda(double sy, double hardeningModulus, double gf, double k, double beta, boolean sd) {
    this.setLabel("HSELinearForCsda");
    this.sy = sy;
    this.hardeningModulus = hardeningModulus;
    this.gf = gf;
    this.k = k;
    this.beta = beta;
    this.directStrgReg = sd;
    this.intrinsicH = -0.5 * ((sy * sy) / gf);
  }
  
  @Override
  public double getInelasticModulus(double eps) {
    double dw = 0.0;
    if (!this.bifurcated && !this.directStrgReg) {
      dw = getInelasticModulusForContinuumRegime(eps);
      return dw;
    } else if (!this.strgReg && !this.directStrgReg) {
      dw = getInelasticModulusForWeakDiscontRegime(eps);
      return dw;
    } else if (!this.directStrgReg) {
      dw = getInelasticModulusForStrongDiscontRegime(eps);
      return dw;
    } else if (this.directStrgReg) {
      dw = getInelasticModulusForDirectStrongDiscontRegime(eps);
      return dw;
    }
    return dw;
  }
  
  /**
   * Returns the derivative of the scalar damage variable during continuum dissipation regime.
   * @param eps A double with the current equivalent strain (the strain-like variable r).
   * @return dw The derivative dD/dr.
   */
  public double getInelasticModulusForContinuumRegime(double e) {
    double hsm = InelasticLaw.ZERO;
    double eps = this.getKappa0() + e;
    if (eps >= this.getKappa0()) {
      hsm = hardeningModulus;
    }
    return hsm;
  }
  
  /**
   * Returns the derivative of the scalar damage variable for weak discontinuity regime.
   * @param eps A double with the current equivalent strain (the strain-like variable r).
   * @return dw The derivative dD/dr.
   */
  private double getInelasticModulusForWeakDiscontRegime(double eps) {
    double dw = 0.0;
    
    if (eps >= asd) {
      setStrongDiscontRegime(true);
      return getInelasticModulusForStrongDiscontRegime(eps);
    }
    
    double ratio = (k - hb) / (qsd - qb);
    double aux = -ratio * intrinsicH * (eps - ab);
    h = hb * Math.exp(aux);
    dw = intrinsicH * h;

    dw = dw * this.getRateThreshold();

    return dw;
  }
  
  /**
   * Returns the derivative of the scalar damage variable for strong discontinuity regime.
   * @param eps A double with the current equivalent strain (the strain-like variable r).
   * @return dw The derivative dD/dr.
   */
  private double getInelasticModulusForStrongDiscontRegime(double eps) {
    double dw = 0.0;
    
    h = k;
    
    dw = intrinsicH * k;

    dw = dw * this.getRateThreshold();

    return dw;
  }
  
  /**
   * Returns the derivative of the scalar damage variable for non-variable bandwidth
   * in strong discontinuity approach.
   * @param eps A double with the current equivalent strain (the strain-like variable r).
   * @return dw The derivative dD/dr.
   */
  private double getInelasticModulusForDirectStrongDiscontRegime(double e) {

    double dw = 0.0;
    
    h = k;
    
    double eps = this.getKappa0() + e;
    if (eps >= this.getKappa0()) {
      dw = intrinsicH * k;
    }

    dw = dw * this.getRateThreshold();

    return dw;
  }
  
  /**
   * Sets bifurcation and store relevant values of bifurcation time.
   * @param hcrit A double with the critical hardening modulus from bifurcation analysis.
   * @param eps A double with the current equivalent strain (the strain-like variable r).
   */
  public void setBifurcation(double hcrit, double eps) {
    this.setAb(eps);
    double q = -this.hardeningModulus*eps;
    this.setQb(q);
    this.setBifurcationRegime(true);
    this.setIntrinsicH(intrinsicH);
    if (Math.abs(hcrit / intrinsicH) > k) {
      // weak discontinuity regime:
      this.setHb(Math.abs(hcrit / intrinsicH));
      double qsd = qb + (beta*(sy - qb));
      this.setQsd(qsd);
      double ratio = (k - hb) / (qsd - qb);
      double asd = ab - ((1/(ratio * intrinsicH))*Math.log(k/hb));
      this.setAsd(asd);
    } else {
      // strong discontinuity regime:
      this.setStrongDiscontRegime(true);
      this.setHb(k);
      this.setQsd(q);
      this.setAsd(eps);
    }
    this.setH(hb);
  }

}