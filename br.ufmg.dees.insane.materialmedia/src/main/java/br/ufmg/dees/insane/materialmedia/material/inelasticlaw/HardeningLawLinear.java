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
public class HardeningLawLinear extends InelasticLaw implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String DESCRIPTION = "Hardening Law Linear";

  private double hardeningModulus;

  /**
   * Constructs a HSELinear.
   */
  public HardeningLawLinear() {
    super.setInelasticLawValues(getParametersDefault());
    this.setLabel("HSELinear");
  }

  /**
   * Constructs a HSELinear.
   * @param parameters The parameters of the Inelastic Law
   */
  public HardeningLawLinear(HashMap<String, Double> parameters) {
    this.setLabel("HSELinear");
    super.setInelasticLawValues(parameters);
    this.setInelaticModulus(parameters.get(InelasticLaw.HARDENING_MODULUS));
    super.setKappa0((parameters.get(InelasticLaw.FY)) / (parameters.get(InelasticLaw.ELASTIC_MODULUS)));
  }

  /**
   * Constructs a HSELinear.
   * @param inelaticModulus the hardening/softening to set.
   */
  public HardeningLawLinear(double inelaticModulus) {
    super.setInelasticLawValues(getParametersDefault());
    this.setLabel("HSELinear");
    this.setInelaticModulus(inelaticModulus);
  }
  
  /**
   * Return the list of parameters default.
   * @return the list of parameters default.
   */
  public static final HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>(3);
    parametersDefault.put(InelasticLaw.HARDENING_MODULUS, -2000.0);
    parametersDefault.put(InelasticLaw.FY, 2.0);
    parametersDefault.put(InelasticLaw.ELASTIC_MODULUS, 20000.0);
    return parametersDefault;
  }

  @Override
  public double getInelasticModulus(double e) {
    double hsm = InelasticLaw.ZERO;
    double eps = this.getKappa0() + e;
    if (eps >= this.getKappa0()) {
      hsm = hardeningModulus;
    }
    return hsm;
  }

  @Override
  public double getDamage(double eps) {
    double d = 0.0;
    double k0 = this.getKappa0();
    double e0 = this.getInelasticLawValues().get(InelasticLaw.ELASTIC_MODULUS);
    if (eps > k0) {
      d = 1.0 - (1.0 / (eps * e0)) * (k0 * e0 + (hardeningModulus * (eps - k0)));
    }
    return d;
  }

  /**
   * Returns the hardening/softening modulus.
   * @return the hardening/softening modulus
   */
  public double getInelaticModulus() {
    return hardeningModulus;
  }

  /**
   * Sets the hardening/softening modulus.
   * @param inelaticModulus the hardening/softening to set
   */
  public void setInelaticModulus(double inelaticModulus) {
    this.hardeningModulus = inelaticModulus;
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