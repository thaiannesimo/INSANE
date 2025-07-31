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
public class HardeningLawExponential extends InelasticLaw implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String DESCRIPTION = "Hardening Law Exponential";

  private double alpha;
  private double betha;
  private double kappa;

  /**
   * Constructs a DamageLaw Exponential.
   */
  public HardeningLawExponential() {
    this.setLabel("HSEExponential");
  }

  /**
   * Constructs a DamageLaw Exponential.
   * @param parameters The parameters of the Inelastic Law
   */
  public HardeningLawExponential(HashMap<String, Double> parameters) {
    this.setLabel("HSEExponential");
    super.setInelasticLawValues(parameters);

    this.setAlpha(parameters.get(InelasticLaw.ALPHA));
    this.setBetha(parameters.get(InelasticLaw.BETHA));
    this.setKappa(parameters.get(InelasticLaw.KAPPA));
    // super.setKappa0(parameters.get(InelasticLaw.KAPPA));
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

  @Override
  public double getInelasticModulus(double e) {
    double dw = InelasticLaw.ZERO;
    double eps = kappa + e;
    if (eps >= 0.0) {
      if (eps < kappa) {
        dw = 0.0;
      }
      if (eps >= kappa) {
        dw = (kappa / Math.pow(eps, 2.0)) * (1.0 - alpha + alpha * Math.exp((-betha * (eps - kappa)))) + (kappa / eps) * (alpha * betha * Math.exp((-betha * (eps - kappa))));
      }
    }
    return dw;
  }

  @Override
  public double getDamage(double eps) {
    throw new UnsupportedOperationException("Operation not supported");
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
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public double getFunctionForEpsCrBisection(double value, double criticalDamage) {
    // TODO Auto-generated method stub
    return 0;
  }

}