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
 * A class representing an Exponential Damage law. (Peerlings et. al., 1996).
 * @author Samuel Silva Penna
 * @since 30/08/2012
 * @version 14/02/2013
 */
public class DamageLawExponential extends InelasticLaw implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String DESCRIPTION = "Damage Law Exponential";

  private double alpha;
  private double betha;
  private double kappa;

  /**
   * Constructs a DamageLaw Exponential.
   */
  public DamageLawExponential() {
    this.setLabel("DamageLawExponential");
  }

  /**
   * Constructs a DamageLaw Exponential.
   * @param parameters The parameters of the Inelastic Law
   */
  public DamageLawExponential(HashMap<String, Double> parameters) {
    this.setLabel("DamageLawExponential");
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
    parametersDefault.put(InelasticLaw.ALPHA, 0.999);
    parametersDefault.put(InelasticLaw.BETHA, 1000.0);
    parametersDefault.put(InelasticLaw.KAPPA, 0.000125);
    return parametersDefault;
  }

  /**
   * Constructs a DamageLaw Exponential.
   * @param kappa the kappa to set
   * @param alpha the alpha to set
   * @param betha the betha to set
   */
  public DamageLawExponential(double kappa, double alpha, double betha) {
    this.setLabel("DamageLawExponential");
    this.setKappa(kappa);
    this.setAlpha(alpha);
    this.setBetha(betha);
    super.setKappa0(kappa);
  }

  @Override
  public double getDamage(double eps) {
    double w = 0.0;

    if (eps > 0.0) {
      if (eps <= kappa) {
        w = 0.0;
      }
      if (eps > kappa) {
        w = 1 - (kappa / eps) * (1.0 - alpha + alpha * (Math.exp(-betha * (eps - kappa))));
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

  @Override
  public double getInelasticModulus(double eps) {
    double dw = 0.0;

    if (eps > 0.0) {
      if (eps <= kappa) {
        dw = 0.0;
      }
      if (eps > kappa) {
        // dw = (kappa / Math.pow(eps, 2.0)) * (1.0 - alpha + alpha *
        // Math.exp((-betha * (eps - kappa)))) + (kappa / eps) * (alpha * betha
        // * Math.exp((-betha * (eps - kappa))));
        dw = (kappa / Math.pow(eps, 2.0)) * (1.0 + alpha * ((1 + eps * betha) * Math.exp((-betha * (eps - kappa))) - 1));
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

  @Override  
  public double getDamageLawDissipatedEnergy(double e0, double length, double epsCr, double ft, double dcr) {
    // Energy dissipated for damage law curve from k0 to the critical equivalent
    // strain
    double damageLawEnergy = (1 - this.alpha) * (epsCr - this.kappa) + (this.alpha / this.betha) * (1 - Math.exp(-this.betha * (epsCr - this.kappa)));
    damageLawEnergy = damageLawEnergy * e0 * length * this.kappa;

    // Energy dissipated at the elastic phase
    double elasticEnergy = ft * this.kappa * length / 2;
//    double elasticEnergy = 0.0;

    // Energy related to the transformation of material to a linear elastic
    // isotropic constitutive model

    double secantEnergy = (1 - dcr) * e0 * length * epsCr * epsCr / 2;

    double totalEnergy = elasticEnergy + damageLawEnergy - secantEnergy;
    
//    double totalEnergy = damageLawEnergy - secantEnergy;

    return totalEnergy;
  }
  
  public double getDamageLawDTotalDissipatedEnergy(double e0, double length, double ft) {
    
    double epsRup = 0.0035;
    
    // Energy dissipated for damage law curve from k0 to the critical equivalent
    // strain
    double damageLawEnergy = (1 - this.alpha) * (epsRup - this.kappa) + (this.alpha / this.betha) * (1 - Math.exp(-this.betha * (epsRup - this.kappa)));
    damageLawEnergy = damageLawEnergy * e0 * length * this.kappa;

    // Energy dissipated at the elastic phase
    double elasticEnergy = ft * this.kappa * length / 2;
//    double elasticEnergy = 0.0;

  
    double totalEnergy = elasticEnergy + damageLawEnergy;

    return totalEnergy;
  }
  
  @Override
  public double getFunctionForEpsCrBisection(double value, double criticalDamage) {
    double function = criticalDamage - 1 + (kappa / value) * (1.0 - alpha + alpha * (Math.exp(-betha * (value - kappa))));
    return function;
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

}