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

package br.ufmg.dees.insane.materialmedia.material.bondlaw;

import java.io.Serializable;
import java.util.HashMap;

/**
 * Class that represents the linear bond law.
 * @author Saulo Silvestre,
 * @since December 2012
 */

public class CohesiveLawHillerborgLs extends BondLaw implements Serializable {

  private static final long serialVersionUID = 1L;
  
  public static final String DESCRIPTION = "Cohesive Law Hillerborg LS";

  private double ft = 1;
  private double we = 1;
  private double wc = 1;
  private String label = "CohesiveLawHillerborgLS";

  /**
   * Constructor without parameters.
   */
  public CohesiveLawHillerborgLs() {
    this.setLabel("CohesiveLawHillerborgLS");
  }

  /**
   * Constructor with parameters.
   * @param ft ft
   * @param we we
   * @param wc wc
   * @param gf gf
   */
  public CohesiveLawHillerborgLs(double ft, double we, double wc) {
    this.setLabel("CohesiveLawHillerborgLS");
    this.ft = ft;
    this.we = we;
    this.wc = wc;
  }

  /**
   * Constructor with map.
   * 
   * @param parameters The parameters of the Bond Law
   */
  public CohesiveLawHillerborgLs(HashMap<String, Double> parameters) {
    this.setLabel("CohesiveLawHillerborgLS");
    super.setBondLawValues(parameters);
    
    this.ft = parameters.get(BondLaw.ft);
    this.we = parameters.get(BondLaw.we);
    this.wc = parameters.get(BondLaw.wc);
  } 
  
  /**
   * Return the list of parameters default.
   * 
   * @return the list of parameters default.
   */
  public static final HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>(3);
    parametersDefault.put(BondLaw.ft, 0.0);
    parametersDefault.put(BondLaw.we, 0.0);
    parametersDefault.put(BondLaw.wc, 0.0);
    return parametersDefault;   
  } 
  
  /**
   * @return label
   */
  public String getLabel() {
    return label;
  }

  @Override
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns the ft.
   * @return the ft
   */
  public double getFt() {
    return ft;
  }

  /**
   * Sets the ft.
   * @param ft the ft to set
   */
  public void setFt(double ft) {
    this.ft = ft;
  }

  /**
   * Returns the we.
   * @return the we
   */
  public double getWe() {
    return we;
  }

  /**
   * Sets the we.
   * @param we the we to set
   */
  public void setWe(double we) {
    this.we = we;
  }

  /**
   * Returns the wc.
   * @return the wc
   */
  public double getWc() {
    return wc;
  }

  /**
   * Sets the wc.
   * @param wc the wc to set
   */
  public void setWc(double wc) {
    this.wc = wc;
  }

  /**
   * Returns the value of tangent modulus for a given w.
   * @param w w
   * @return Tangent modulus
   */
  public double getTangentModulus(double w) {

    double kt = 0;
    if (w > we) {
      kt = -(ft / wc);
    }
    if (w < we && w > 0) {
      kt = ft / we;
    }
    if (w < 0) {
      kt = 1e100;
    }
    return kt;
  }

  /**
   * Returns the value of secant modulus for a given w.
   * @param w w
   * @return Secant modulus
   */
  public double getSecantModulus(double w) {

    double ks = this.getStress(w) / w;
    return ks;
  }

  /**
   * Returns the value of stress for a given w.
   * @param w w
   * @return stress
   */

  public double getStress(double w) {

    double stress = 0;
    if (w > we) {
      if (w < wc) {
        stress = ft * (1 - w / wc);
      } else {
        stress = 0;
      }
    }
    if ((w < we) && (w > 0)) {
      stress = w * (ft / we);
    }
    return stress;
  }

}