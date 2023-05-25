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
 * A class representing a damage obtained from a linear softening of a stress-strain law.
 * @author Samuel Silva Penna
 * @since May 2013 - 24/05/2013
 */
public class DamageLawLinearGeneral extends InelasticLaw implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String DESCRIPTION = "Damage Law Linear General";

  private double fl;
  private double k0;
  private double kf;
  private double elasticModulus;
  private double inelasticModulus;

  /**
   * Constructs a DamageLaw Linear General.
   */
  public DamageLawLinearGeneral() {
    this.setLabel("DamageLawLinearGeneral");
    super.setKappa0(0.0);
  }

  /**
   * Constructs a DamageLaw Linear General.
   * @param parameters The parameters of the Inelastic Law
   */
  public DamageLawLinearGeneral(HashMap<String, Double> parameters) {
    this.setLabel("DamageLawLinearGeneral");
    super.setInelasticLawValues(parameters);

    // this.setFl(parameters.get(InelasticLaw.FL));
    this.setK0(parameters.get(InelasticLaw.K0));
    super.setKappa0(parameters.get(InelasticLaw.K0));
    // this.setKf(parameters.get(InelasticLaw.KF));
    this.setElasticModulus(parameters.get(InelasticLaw.ELASTIC_MODULUS));
    this.setInelasticModulus(parameters.get(InelasticLaw.INELASTIC_MODULUS));
  }

  /**
   * Return the list of parameters default.
   * @return the list of parameters default.
   */
  public static final HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>(5);
    parametersDefault.put(InelasticLaw.FL, 0.0);
    parametersDefault.put(InelasticLaw.K0, 0.0);
    parametersDefault.put(InelasticLaw.KF, 0.0);
    parametersDefault.put(InelasticLaw.ELASTIC_MODULUS, 0.0);
    parametersDefault.put(InelasticLaw.INELASTIC_MODULUS, 0.0);
    return parametersDefault;
  }

  @Override
  public double getDamage(double e11) {
    double eps = Math.abs(e11);
    double w = 0.0;
    if (eps > k0) {
      if (eps > 0.0) {
        w = 1.0 - (1.0 / (elasticModulus * eps)) * (inelasticModulus * (eps - k0 * (1.0 - (elasticModulus / inelasticModulus))));
      }
      if (eps == 0.0) {
        w = 0.0;
      }
    }
    return w;
  }

  @Override
  public double getInelasticModulus(double e11) {
    double eps = Math.abs(e11);
    double dw = 0.0;

    if (eps > k0) {
      dw = inelasticModulus;
    }
    if (eps > kf) {
      dw = 0.0;
    }

    dw = dw * this.getRateThreshold();

    return dw;
  }

  /**
   * Returns the inelastic modulus.
   * @return the inelastic modulus
   */
  public double getInelasticModulus() {
    return inelasticModulus;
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

  /**
   * Sets the inelastic modulus.
   * @param inelasticModulus inelastic modulus
   */
  public void setInelasticModulus(double inelasticModulus) {
    this.inelasticModulus = inelasticModulus;
  }

  /**
   * Returns fl.
   * @return fl
   */
  public double getFl() {
    return fl;
  }

  /**
   * Sets fl.
   * @param fl fl
   */
  public void setFl(double fl) {
    this.fl = fl;
  }

  /**
   * Returns elastic modulus.
   * @return elastic modulus
   */
  public double getElasticModulus() {
    return elasticModulus;
  }

  /**
   * Sets elastic modulus.
   * @param elasticModulus elasticModulus
   */
  public void setElasticModulus(double elasticModulus) {
    this.elasticModulus = elasticModulus;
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