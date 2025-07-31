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
 * A class representing Potential Damage Law.
 * @author Samuel Silva Penna September 2012
 */
public class DamageLawPotentialSimplified extends InelasticLaw implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String DESCRIPTION = "Damage Law Potential Simplified";

  private double a;
  private double k0;
  private double kf;

  /**
   * Constructs a DamageLaw Potential Simplified.
   */
  public DamageLawPotentialSimplified() {
    this.setLabel("DamageLawPotentialSimplified");
  }

  /**
   * Constructs a DamageLaw Potential Simplified.
   * @param parameters The parameters of the Inelastic Law
   */
  public DamageLawPotentialSimplified(HashMap<String, Double> parameters) {
    this.setLabel("DamageLawPotentialSimplified");
    super.setInelasticLawValues(parameters);

    this.setA(parameters.get(InelasticLaw.A));
    this.setK0(parameters.get(InelasticLaw.K0));
    super.setKappa0(parameters.get(InelasticLaw.K0));
    this.setKf(parameters.get(InelasticLaw.KF));
  }

  /**
   * Return the list of parameters default.
   * @return the list of parameters default.
   */
  public static final HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>(3);
    parametersDefault.put(InelasticLaw.A, 0.0);
    parametersDefault.put(InelasticLaw.K0, 0.0);
    parametersDefault.put(InelasticLaw.KF, 0.0);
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
      if (eps <= k0) {
        w = 0.0;
      }
      if (eps > k0) {
        w = 1.0 - (k0 / eps) * Math.pow((kf - eps) / (kf - k0), a);
      }
      if (eps >= kf) {
        w = 1.0 - InelasticLaw.ZERO;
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
      if (eps <= k0) {
        dw = 0.0;
      }
      if (eps > k0) {
        dw = (k0 / Math.pow(eps, 2.0)) * Math.pow((kf - eps) / (kf - k0), a) - (k0 / eps) * a * Math.pow((kf - eps) / (kf - k0), a - 1.0) * (-1.0 / (kf - k0));
      }
      if (eps >= kf) {
        dw = InelasticLaw.ZERO;
      }
    }
    if (eps < 0.0) {
      dw = 0.0;
    }
    if (eps == 0.0) {
      dw = 0.0;
    }

    dw = dw * this.getDamageThreshold();

    return dw;
  }

  /**
   * Return the double.
   * @return the alpha the double.
   */
  public double getA() {
    return a;
  }

  /**
   * Set the double to alpha.
   * @param alpha the alpha to set
   */
  public void setA(double alpha) {
    this.a = alpha;
  }

  /**
   * Return the double.
   * @return the kappa the double.
   */
  public double getK0() {
    return k0;
  }

  /**
   * Set the double to kappa.
   * @param kappa the kappa to set
   */
  public void setK0(double kappa) {
    this.k0 = kappa;
  }

  /**
   * Return the double.
   * @return the kappa the double.
   */
  public double getKf() {
    return kf;
  }

  /**
   * Set the double to kappa.
   * @param kappa the kappa to set
   */
  public void setKf(double kappa) {
    this.kf = kappa;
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