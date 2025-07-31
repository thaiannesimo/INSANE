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
 * A class representing an Exponential Damage law. See article: "Non-local damage mechanics with application to
 * concrete" by Milan Jirasek (2004) in RFGC 8/2004. Failure, Degradation and Instabilities, pages 683 to 707
 * @author Samuel Silva Penna
 * @since 11/11/2015
 */
public class DamageLawExponentialJirasek extends InelasticLaw implements Serializable {

  private static final long serialVersionUID = 1L;

  private double kappa;
  private double kappaF;

  /**
   * Constructs a DamageLaw Exponential.
   */
  public DamageLawExponentialJirasek() {
    this.setLabel("DamageLawExponentialJirasek");
  }

  /**
   * Constructs a DamageLaw Exponential.
   * @param parameters The parameters of the Inelastic Law
   */
  public DamageLawExponentialJirasek(HashMap<String, Double> parameters) {
    this.setLabel("DamageLawExponentialJirasek");
    super.setInelasticLawValues(parameters);
    this.setKappa(parameters.get(InelasticLaw.KAPPA));
    this.setKappaF(parameters.get(InelasticLaw.KAPPA_F));
    super.setKappa0(parameters.get(InelasticLaw.KAPPA));
  }

  /**
   * Return the list of parameters default.
   * @return the list of parameters default.
   */
  public static final HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>(3);
    parametersDefault.put(InelasticLaw.KAPPA, 0.999);
    parametersDefault.put(InelasticLaw.KAPPA_F, 0.00125);
    parametersDefault.put(InelasticLaw.KAPPA, 0.000125);
    return parametersDefault;
  }

  /**
   * Constructs a DamageLaw Exponential.
   * @param kappa the kappa to set
   * @param kappaF the kappaF to set
   */
  public DamageLawExponentialJirasek(double kappa, double kappaF) {
    this.setLabel("DamageLawExponentialJirasek");
    this.setKappa(kappa);
    this.setKappaF(kappaF);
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
        w = 1 - (kappa / eps) * (Math.exp(-(eps - kappa) / (kappaF - kappa)));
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
        dw = (-kappa / (eps * eps)) * Math.exp(-(eps - kappa) / (kappaF - kappa)) + (kappa / (kappaF - kappa)) * -(kappa / (kappaF - kappa)) * Math.exp(-(eps - kappa) / (kappaF - kappa));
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

  /**
   * Returns kappaF.
   * @return kappaF
   */
  public double getKappaF() {
    return kappaF;
  }

  /**
   * Sets kappaF.
   * @param kappaF kappaF
   */
  public void setKappaF(double kappaF) {
    this.kappaF = kappaF;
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