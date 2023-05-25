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
 * A class representing Damage Material.
 * @author Samuel Silva Penna September 2012
 */
public class DamageLawExponentialGeers extends InelasticLaw implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String DESCRIPTION = "Damage Law Exponential Geers";

  private double n;
  private double n1;
  private double n2;
  private double cg;
  private double k0;

  /**
   * Constructs a DamageLaw Exponential Geers.
   */
  public DamageLawExponentialGeers() {
    this.setLabel("DamageLawExponential");
  }

  /**
   * Constructs a DamageLaw Exponential Geers.
   * @param parameters The parameters of the Inelastic Law
   */
  public DamageLawExponentialGeers(HashMap<String, Double> parameters) {
    this.setLabel("DamageLawExponential");
    super.setInelasticLawValues(parameters);

    this.setN(parameters.get(InelasticLaw.N));
    this.setN1(parameters.get(InelasticLaw.N1));
    this.setN2(parameters.get(InelasticLaw.N2));
    this.setCg(parameters.get(InelasticLaw.CG));
    this.setK0(parameters.get(InelasticLaw.K0));
    super.setKappa0(parameters.get(InelasticLaw.K0));
  }

  /**
   * Return the list of parameters default.
   * @return the list of parameters default.
   */
  public static final HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>(5);
    parametersDefault.put(InelasticLaw.N, 0.0);
    parametersDefault.put(InelasticLaw.N1, 0.0);
    parametersDefault.put(InelasticLaw.N2, 0.0);
    parametersDefault.put(InelasticLaw.CG, 0.0);
    parametersDefault.put(InelasticLaw.K0, 0.0);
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
        w = 1.0 - (1.0 - (k0 / eps)) * Math.pow(cg * (k0 / eps), n1) - Math.pow(k0 / eps, n2) * Math.exp(-n * (eps - k0));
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
        dw = -(k0 / Math.pow(eps, 2.0)) * Math.pow(cg * k0 / eps, n1) + (-1.0 + k0 / eps) * n1 * Math.pow(cg * k0 / eps, n1 - 1.0) * (-cg * k0 / Math.pow(eps, 2.0))
            + (-n2 * Math.pow(k0 / eps, n2 - 1.0) * (-k0 / Math.pow(eps, 2.0)) * Math.exp(-n * (eps - k0))) - Math.pow(k0 / eps, n2) * (-n) * Math.exp(-n * (eps - k0));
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
   * Returns n parameter.
   * @return n parameter
   */
  public double getN() {
    return n;
  }

  /**
   * Sets n parameter.
   * @param n sets n parameter
   */
  public void setN(double n) {
    this.n = n;
  }

  /**
   * Returns n1 parameter.
   * @return n1 parameter
   */
  public double getN1() {
    return n1;
  }

  /**
   * Sets n1 parameter.
   * @param n1 sets n1 parameter
   */
  public void setN1(double n1) {
    this.n1 = n1;
  }

  /**
   * Returns n2 parameter.
   * @return n2 parameter
   */
  public double getN2() {
    return n2;
  }

  /**
   * Sets N2.
   * @param n2 sets n2 parameter
   */
  public void setN2(double n2) {
    this.n2 = n2;
  }

  /**
   * Returns k0.
   * @return k0
   */
  public double getK0() {
    return k0;
  }

  /**
   * Sets K0.
   * @param k0 sets k0 parameter
   */
  public void setK0(double k0) {
    this.k0 = k0;
  }

  /**
   * Returns cg.
   * @return cg
   */
  public double getCg() {
    return cg;
  }

  /**
   * Sets Cg.
   * @param cg sets cg parameter
   */
  public void setCg(double cg) {
    this.cg = cg;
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