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
 * A class representing Damage law obtained from a material with bilinear softening of stress-strains law.
 * @author Samuel Silva Penna
 * @since March 2011
 */
public class DamageLawBiLinear extends InelasticLaw implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String DESCRIPTION = "Damage Law BiLinear";

  private double k0;
  private double kcr;
  private double ku;
  private double f0;
  private double fcr;
  private double fu;

  /**
   * Constructs a DamageLaw BiLinear.
   */
  public DamageLawBiLinear() {
    this.setLabel("DamageLawBiLinear");
    super.setKappa0(0.0);
  }

  /**
   * Constructs a DamageLaw BiLinear.
   * @param parameters The parameters of the Inelastic Law
   */
  public DamageLawBiLinear(HashMap<String, Double> parameters) {
    this.setLabel("DamageLawBiLinear");
    super.setInelasticLawValues(parameters);

    this.setK0(parameters.get(InelasticLaw.K0));
    super.setKappa0(parameters.get(InelasticLaw.K0));
    this.setKcr(parameters.get(InelasticLaw.KCR));
    this.setKu(parameters.get(InelasticLaw.KU));
    this.setF0(parameters.get(InelasticLaw.F0));
    this.setFcr(parameters.get(InelasticLaw.FCR));
    this.setFu(parameters.get(InelasticLaw.FU));
  }

  /**
   * Return the list of parameters default.
   * @return the list of parameters default.
   */
  public static final HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>(6);
    parametersDefault.put(InelasticLaw.K0, 0.0);
    parametersDefault.put(InelasticLaw.KCR, 0.0);
    parametersDefault.put(InelasticLaw.KU, 0.0);
    parametersDefault.put(InelasticLaw.F0, 0.0);
    parametersDefault.put(InelasticLaw.FCR, 0.0);
    parametersDefault.put(InelasticLaw.FU, 0.0);
    return parametersDefault;
  }

  @Override
  public double getDamage(double e) {
    double eeq = f0 / k0;
    double w = 0.0;

    if (e > k0 && e < kcr) {
      if (e > 0.0) {
        // w = 1.0 - (f0 / (eeq * e)) * ((kcr - e) / (kcr - k0));
        w = 1.0 - ((fcr - f0) / (kcr - k0)) * (1.0 / eeq) - (f0 / (eeq * e)) + ((fcr - f0) / (kcr - k0)) * (k0 / (eeq * e));
      }
      if (e == 0.0) {
        w = 0.0;
      }
    }

    if (e >= kcr) {
      if (e > 0.0) {
        // w = 1.0 - (fcr / (eeq * e)) * ((ku - e) / (ku - kcr));
        w = 1.0 - ((fu - fcr) / (ku - kcr)) * (1.0 / eeq) - (fcr / (eeq * e)) + ((fu - fcr) / (ku - kcr)) * (kcr / (eeq * e));
      }
      if (e == 0.0) {
        w = 0.0;
      }
    }

    if (e > ku) {
      w = 1.0 - InelasticLaw.ZERO;
    }

    if (this.getDamageThreshold() < w) {
      this.setRateThreshold(this.getRateThreshold() / w);
      w = this.getDamageThreshold();
    }

    return w;
  }

  @Override
  public double getInelasticModulus(double e) {
    // double eeq = f0 / k0;
    double dw = 0.0;

    if (e > k0 && e < kcr) {
      if (e > 0.0) {
        // dw = (f0 / (eeq * e * e)) - ((fcr - f0) / (kcr - k0)) * (k0 / (eeq * e * e));
        dw = ((fcr - f0) / (kcr - k0));

      }
      if (Math.abs(e) < InelasticLaw.ZERO) {
        dw = 0.0;
      }
      if (Math.abs(dw) < InelasticLaw.ZERO) {
        dw = InelasticLaw.ZERO;
      }
    }

    if (e >= kcr) {
      if (e > 0.0) {
        // dw = (fcr / (eeq * e * e)) - ((fu - fcr) / (ku - kcr)) * (kcr / (eeq * e * e));
        dw = ((fu - fcr) / (ku - kcr));

      }
      if (Math.abs(e) < InelasticLaw.ZERO) {
        dw = 0.0;
      }
      if (Math.abs(dw) < InelasticLaw.ZERO) {
        dw = InelasticLaw.ZERO;
      }
    }

    if (e > ku) {
      dw = 0.0;
    }

    dw = dw * this.getRateThreshold();

    return dw;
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

  /**
   * Return the double.
   * @return the kcr the double.
   */
  public double getKcr() {
    return kcr;
  }

  /**
   * Set the double to kcr.
   * @param kcr the kcr to set
   */
  public void setKcr(double kcr) {
    this.kcr = kcr;
  }

  /**
   * Return the double.
   * @return the ku the double.
   */
  public double getKu() {
    return ku;
  }

  /**
   * Set the double to ku.
   * @param ku the ku to set
   */
  public void setKu(double ku) {
    this.ku = ku;
  }

  /**
   * Return the double.
   * @return the f0 the double.
   */
  public double getF0() {
    return f0;
  }

  /**
   * Set the double to f0.
   * @param f0 the f0 to set
   */
  public void setF0(double f0) {
    this.f0 = f0;
  }

  /**
   * Return the double.
   * @return the fcr the double.
   */
  public double getFcr() {
    return fcr;
  }

  /**
   * Set the double to fcr.
   * @param fcr the fcr to set
   */
  public void setFcr(double fcr) {
    this.fcr = fcr;
  }

  /**
   * Return the double.
   * @return the fu the double.
   */
  public double getFu() {
    return fu;
  }

  /**
   * Set the double to fu.
   * @param fu the fu to set
   */
  public void setFu(double fu) {
    this.fu = fu;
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