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

package br.ufmg.dees.insane.materialmedia.material;

import java.io.Serializable;
import java.util.HashMap;

/**
 * 
 * Class that represents the linear bond law.
 * 
 * @author Saulo Silvestre, Roque Pitangueira, Samuel Penna
 * @since September 2012
 */

public class LinearBondLaw extends BondLaw implements Serializable {

  private static final long serialVersionUID = 1L;
  
  public static final String DESCRIPTION = "Linear Bond Law";

  private double e = 1;
  private String label = "LinearBondLaw";

  /**
   * Constructor without parameters.
   */
  public LinearBondLaw() {
    this.setLabel("LinearBondLaw");
  }

  /**
   * Constructor with parameters.
   * 
   * @param el el
   */
  public LinearBondLaw(double el) {
    this.setLabel("LinearBondLaw");
    this.e = el;
  }
  
  /**
   * Constructor with map.
   * 
   * @param parameters The parameters of the Bond Law
   */
  public LinearBondLaw(HashMap<String, Double> parameters) {
    this.setLabel("LinearBondLaw");
    super.setBondLawValues(parameters);
    
    this.e = parameters.get(BondLaw.e);
  } 
  
  /**
   * Return the list of parameters default.
   * 
   * @return the list of parameters default.
   */
  public static final HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>(1);
    parametersDefault.put(BondLaw.e, 0.0);
    return parametersDefault;   
  }

  /**
   * @return the e
   */
  public double getE() {
    return e;
  }

  /**
   * @param e e
   * 
   */
  public void setE(double e) {
    this.e = e;
  }

  /**
   * @return label
   */
  public String getLabel() {
    return label;
  }

  /**
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns the value of tangent modulus for a given slip.
   * 
   * @param slip slip
   * @return Tangent modulus
   */
  public double getTangentModulus(double slip) {
    return e;
  }

  /**
   * Returns the value of secant modulus for a given slip.
   * 
   * @param slip Slip
   * @return Secant modulus
   */
  public double getSecantModulus(double slip) {
    return e;
  }

  /**
   * Returns the value of stress for a given slip.
   * 
   * @param slip slip
   * @return stress
   */

  public double getStress(double slip) {
    double stress = this.getE() * slip;
    return stress;
  }
}
