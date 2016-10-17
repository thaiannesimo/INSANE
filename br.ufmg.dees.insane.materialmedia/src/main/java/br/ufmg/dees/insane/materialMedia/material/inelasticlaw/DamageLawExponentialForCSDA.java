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

package br.ufmg.dees.insane.materialMedia.material.inelasticlaw;

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class representing Damage Material of the type Exponential and compatible
 * with the strong discontinuity regime. Reference: "Strong discontinuity
 * analysis in solid mechanics using boundary element method" Manzoli, O.,
 * Pedrini, R., Venturini, W. Advances in Boundary Element techniques X - Proc.
 * of BETEQ X Athens, 2009.
 * 
 * @author Rodrigo Peixoto
 * @since 07/04/2015
 */
public class DamageLawExponentialForCSDA extends InelasticLaw implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String DESCRIPTION = "Damage Law Exponential for CSDA";

  /** Here, alpha represents the localization bandwidth "k". */
  private double alpha;

  /** Here, betha represents the fracture energy per surface area "Gf". */
  private double betha;

  /** The current elastic limit for the equivalent strain. */
  private double kappa;

  /**
   * Constructs a DamageLaw Exponential for Continuum Strong Discontinuity
   * Analysis.
   */
  public DamageLawExponentialForCSDA() {
    this.setLabel("DamageLawExponentialForCSDA");
  }

  /**
   * Constructs a DamageLaw Exponential for Continuum Strong Discontinuity
   * Analysis.
   * 
   * @param parameters The parameters of the Inelastic Law
   */
  public DamageLawExponentialForCSDA(HashMap<String, Double> parameters) {
    this.setLabel("DamageLawExponentialForCSDA");
    super.setInelasticLawValues(parameters);

    this.setAlpha(parameters.get(InelasticLaw.ALPHA));
    this.setBetha(parameters.get(InelasticLaw.BETHA));
    this.setKappa(parameters.get(InelasticLaw.KAPPA));
    super.setKappa0(parameters.get(InelasticLaw.KAPPA));
  }

  /**
   * Return the list of parameters default.
   * 
   * @return the list of parameters default.
   */
  public static final HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>(3);
    parametersDefault.put(InelasticLaw.ALPHA, 1.0); // k = 1mm.
    parametersDefault.put(InelasticLaw.BETHA, 0.069); // Gf = 0.069N/mm.
    parametersDefault.put(InelasticLaw.KAPPA, 0.015596); // Ko = ft / sqrt(E);
                                                         // ft = 3MPa, E =
                                                         // 37GPa.
    return parametersDefault;
  }

  /**
   * Constructs a DamageLaw Exponential for Continuum Strong Discontinuity
   * Analysis.
   * 
   * @param kappa the kappa to set
   * @param alpha the alpha to set
   * @param betha the betha to set
   */
  public DamageLawExponentialForCSDA(double kappa, double alpha, double betha) {
    this.setLabel("DamageLawExponentialForCSDA");
    this.setKappa(kappa);
    this.setAlpha(alpha);
    this.setBetha(betha);
  }

  /** {@inheritDoc} */
  public double getDamage(double eps) {
    double w = 0.0;

    if (eps > 0.0) {
      if (eps <= kappa) {
        w = 0.0;
      }
      if (eps > kappa) {
        w = 1 - (kappa / eps) * Math.exp((1.0 - (eps / kappa)) * kappa * kappa * alpha / betha);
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

  /** {@inheritDoc} */
  public double getInelasticModulus(double eps) {
    double dw = 0.0;

    if (eps > 0.0) {
      if (eps <= kappa) {
        dw = 0.0;
      }
      if (eps > kappa) {
        dw = (kappa / eps) * ((1.0 / eps) + (kappa * alpha / betha))
            * Math.exp((1.0 - (eps / kappa)) * kappa * kappa * alpha / betha);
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
   * 
   * @return the alpha the double.
   */
  public double getAlpha() {
    return alpha;
  }

  /**
   * Set the double to alpha.
   * 
   * @param alpha the alpha to set
   */
  public void setAlpha(double alpha) {
    this.alpha = alpha;
  }

  /**
   * Return the double.
   * 
   * @return the betha the double.
   */
  public double getBetha() {
    return betha;
  }

  /**
   * Set the double to betha.
   * 
   * @param betha the betha to set
   */
  public void setBetha(double betha) {
    this.betha = betha;
  }

  /**
   * Return the double.
   * 
   * @return the kappa the double.
   */
  public double getKappa() {
    return kappa;
  }

  /**
   * Set the double to kappa.
   * 
   * @param kappa the kappa to set
   */
  public void setKappa(double kappa) {
    this.kappa = kappa;
  }
}
