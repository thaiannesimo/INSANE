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
 * A class representing Damage Material of the type Linear.
 * @author Samuel Silva Penna
 * @since March 2011
 */
public class DamageLawLinear extends InelasticLaw implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String DESCRIPTION = "Damage Law Linear";

  private double kf;
  private double k0;

  /**
   * Constructs a DamageLaw Linear.
   */
  public DamageLawLinear() {
    this.setLabel("DamageLawLinear");
    super.setKappa0(0.0);
  }

  /**
   * Constructs a DamageLaw Linear.
   * @param parameters The parameters of the Inelastic Law
   */
  public DamageLawLinear(HashMap<String, Double> parameters) {
    this.setLabel("DamageLawLinear");
    super.setInelasticLawValues(parameters);

    this.setKf(parameters.get(InelasticLaw.KF));
    this.setK0(parameters.get(InelasticLaw.K0));
    super.setKappa0(parameters.get(InelasticLaw.K0));
  }

  /**
   * Return the list of parameters default.
   * @return the list of parameters default.
   */
  public static final HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>(2);
    parametersDefault.put(InelasticLaw.KF, 0.00325);
    parametersDefault.put(InelasticLaw.K0, 0.0001);
    return parametersDefault;
  }

  @Override
  public double getDamage(double e11) {
    double w = 0.0;

    if (e11 > k0) {
      if (e11 > 0.0) {
        w = (kf / (kf - k0)) * (1.0 - (k0 / e11));
      }
      if (e11 == 0.0) {
        w = 0.0;
      }
    }
    if (e11 > kf) {
      w = 1.0 - InelasticLaw.ZERO;
    }

    if (this.getDamageThreshold() < w) {
      this.setRateThreshold(this.getRateThreshold() / w);
      w = this.getDamageThreshold();
    }

    return w;
  }

  @Override
  public double getInelasticModulus(double e11) {
    double dw = 0.0;

    if (e11 > k0) {
      if (e11 > 0.0) {
        dw = (kf / (kf - k0)) * ((k0 / (e11 * e11)));
      }
      if (Math.abs(e11) < InelasticLaw.ZERO) {
        dw = 0.0;
      }
      if (Math.abs(dw) < InelasticLaw.ZERO) {
        dw = InelasticLaw.ZERO;
      }
    }
    if (e11 > kf) {
      dw = 0.0;
    }

    dw = dw * this.getRateThreshold();

    return dw;
  }

  /**
   * Return the double.
   * @return the kf the double.
   */
  public double getKf() {
    return kf;
  }

  /**
   * Set the double to kf.
   * @param kf the kf to set
   */
  public void setKf(double kf) {
    this.kf = kf;
  }

  /**
   * Return the double.
   * @return the k0 the double.
   */
  public double getK0() {
    return k0;
  }

  /**
   * Set the double to k0.
   * @param k0 the k0 to set
   */
  public void setK0(double k0) {
    this.k0 = k0;
  }

  @Override
  public double getDamageLawDissipatedEnergy(double e0, double length, double epsCr, double ft, double dcr) {
    // Energy dissipated for damage law curve from k0 to the critical equivalent
    // strain
    double damageLawEnergy = -this.k0 * epsCr * epsCr / (2 * (this.kf - this.k0)) + (this.kf * this.k0 * epsCr) / (this.kf - this.k0) + this.k0 * this.k0 * this.k0 / (2 * (this.kf - this.k0))
        - (this.kf * this.k0 * this.k0) / (this.kf - this.k0);
    damageLawEnergy = damageLawEnergy * e0 * length;

    // Energy dissipated at the elastic phase
    double elasticEnergy = ft * this.k0 * length / 2;

    // Energy related to the transformation of material to a linear elastic
    // isotropic constitutive model

    double secantEnergy = (1 - dcr) * e0 * length * epsCr * epsCr / 2;

    double totalEnergy = elasticEnergy + damageLawEnergy - secantEnergy;

    return totalEnergy;
  }

  @Override
  public double getFunctionForEpsCrBisection(double value, double criticalDamage) {
    double function = criticalDamage - (kf / (kf - k0)) * (1.0 - (k0 / value));
    return function;
  }
  
  public double getTotalDamageLawDissipatedEnergy(double ft, double length) {
    double totalEnergy = ft * this.kf * length/ 2;
    return totalEnergy;
  }

}