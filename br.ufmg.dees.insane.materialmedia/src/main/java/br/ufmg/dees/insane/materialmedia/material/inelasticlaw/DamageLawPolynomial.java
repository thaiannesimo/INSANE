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
 * A class representing Polynomial Damage law.
 * @author Samuel Silva Penna
 * @since March 2011
 */
public class DamageLawPolynomial extends InelasticLaw implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String DESCRIPTION = "Damage Law Polynomial";

  private double alpha;
  private double betha;
  private double kappa;

  /**
   * Constructs a Damage Law Polynomial.
   */
  public DamageLawPolynomial() {
    this.setLabel("DamageLawPolynomial");
  }

  /**
   * Constructs a DamageLaw Polynomial.
   * @param parameters The parameters of the Inelastic Law
   */
  public DamageLawPolynomial(HashMap<String, Double> parameters) {
    this.setLabel("DamageLawPolynomial");
    super.setInelasticLawValues(parameters);

    this.setAlpha(parameters.get(InelasticLaw.ALPHA));
    this.setBetha(parameters.get(InelasticLaw.BETHA));
    this.setKappa(parameters.get(InelasticLaw.KAPPA));
    super.setKappa0(parameters.get(InelasticLaw.KAPPA));
  }

  /**
   * Return the list of parameters default.
   * @return the list of parameters default.
   */
  public static final HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>(3);
    parametersDefault.put(InelasticLaw.ALPHA, 0.0);
    parametersDefault.put(InelasticLaw.BETHA, 0.0);
    parametersDefault.put(InelasticLaw.KAPPA, 0.0);
    return parametersDefault;
  }

  /**
   * Return an specified secant material properties.
   * @param eps equivalente strain.
   * @return an secant material properties
   */
  public double getDamage(double eps) {
    double w = 0.0;

    if (eps > 0.0) {
      if (eps <= kappa) {
        w = 0.0;
      }
      if (eps > kappa) {
        w = 1 - 1.0 / (1.0 + (betha * (eps - kappa)) + Math.pow((alpha * (eps - kappa)), 2));
      }
    }
    if (eps < 0.0) {
      w = 0.0;
    }
    if (eps == 0.0) {
      w = 0.0;
    }

    if (this.getDamageThreshold() < w) {
      this.setRateThreshold(this.getRateThreshold() / w);
      w = this.getDamageThreshold();
    }

    return w;
  }

  /**
   * Return an specified tangent material properties.
   * @param eps equivalente strain.
   * @return an tangent material properties
   */
  public double getInelasticModulus(double eps) {
    double dw = 0.0;

    if (eps > 0.0) {
      if (eps <= kappa) {
        dw = 0.0;
      }
      if (eps > kappa) {
        dw = 1.0 / (Math.pow(betha * (eps - kappa), 2.0)) + 2.0 / (Math.pow((alpha * (eps - kappa)), 3));
      }
    }
    if (eps < 0.0) {
      dw = 0.0;
    }
    if (eps == 0.0) {
      dw = 0.0;
    }

    dw = dw * this.getRateThreshold();

    return dw;
  }

  /**
   * Return the double.
   * @return the alpha the double.
   */
  public double getAlpha() {
    return alpha;
  }

  /**
   * Set the double to alpha.
   * @param alpha the alpha to set
   */
  public void setAlpha(double alpha) {
    this.alpha = alpha;
  }

  /**
   * Return the double.
   * @return the betha the double.
   */
  public double getBetha() {
    return betha;
  }

  /**
   * Set the double to betha.
   * @param betha the betha to set
   */
  public void setBetha(double betha) {
    this.betha = betha;
  }

  /**
   * Return the double.
   * @return the kappa the double.
   */
  public double getKappa() {
    return kappa;
  }

  /**
   * Set the double to kappa.
   * @param kappa the kappa to set
   */
  public void setKappa(double kappa) {
    this.kappa = kappa;
  }

  @Override
  public double getDamageLawDissipatedEnergy(double e0, double length, double epsCr, double ft, double dcr) {
    // Energy dissipated for damage law curve from k0 to the critical equivalent
    // strain
    double firstIntegral = (1 / this.betha) * (epsCr - this.kappa + (this.kappa - 1 / this.betha) * Math.log(1 + this.betha * (epsCr - this.kappa)));
    double secondIntegral = Math.pow(this.alpha, 2)
        * ((1 / 4) * Math.pow(epsCr, 4) - (2 / 3) * Math.pow(epsCr, 3) * this.kappa + (1 / 2) * Math.pow(epsCr, 2) * Math.pow(this.kappa, 2) - (1 / 12) * Math.pow(this.kappa, 4));
    double damageLawEnergy = firstIntegral + secondIntegral;
    damageLawEnergy = damageLawEnergy * e0 * length;

    // Energy dissipated at the elastic phase
    double elasticEnergy = ft * this.kappa * length / 2;

    // Energy related to the transformation of material to a linear elastic
    // isotropic constitutive model

    double secantEnergy = (1 - dcr) * e0 * length * epsCr * epsCr / 2;

    double totalEnergy = elasticEnergy + damageLawEnergy - secantEnergy;

    return totalEnergy;
  }

  @Override
  public double getFunctionForEpsCrBisection(double value, double criticalDamage) {
    double function = criticalDamage - 1 + 1.0 / (1.0 + (betha * (value - kappa)) - Math.pow((alpha * (value - kappa)), 2));
    return function;
  }

}