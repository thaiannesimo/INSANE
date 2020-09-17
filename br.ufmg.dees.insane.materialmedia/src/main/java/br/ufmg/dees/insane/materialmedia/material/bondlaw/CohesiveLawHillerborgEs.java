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
 * Class that represents the exponential cohesive law.
 * @author Saulo Silvestre de Castro
 * @since December 2012
 */

public class CohesiveLawHillerborgEs extends BondLaw implements Serializable {

  private static final long serialVersionUID = 1L;
  
  public static final String DESCRIPTION = "Cohesive Law Hillerborg ES";
  
  private double ft = 1;
  private double gf = 1;
  private double we = 1;
  private double wc = 1;
  private String label = "CohesiveLawHillerborgES";

  /**
   * Constructor without parameters.
   */
  public CohesiveLawHillerborgEs() {
    this.setLabel("CohesiveLawHillerborgES");
  }

  /**
   * Constructor with parameters.
   * @param ft ft
   * @param gf gf
   * @param we we
   * @param wc wc
   */
  public CohesiveLawHillerborgEs(double ft, double gf, double we, double wc) {
    this.setLabel("CohesiveLawHillerborgES");
    this.ft = ft;
    this.gf = gf;
    this.we = we;
    this.wc = wc;
  }

  /**
   * Constructor with map.
   * 
   * @param parameters The parameters of the Bond Law
   */
  public CohesiveLawHillerborgEs(HashMap<String, Double> parameters) {
    this.setLabel("CohesiveLawHillerborgES");
    super.setBondLawValues(parameters);
    
    this.ft = parameters.get(BondLaw.ft);
    this.gf = parameters.get(BondLaw.gf);
    this.we = parameters.get(BondLaw.we);
    this.wc = parameters.get(BondLaw.wc);
  }   
  
  /**
   * Return the list of parameters default.
   * 
   * @return the list of parameters default.
   */
  public static final HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>(4);
    parametersDefault.put(BondLaw.ft, 0.0);
    parametersDefault.put(BondLaw.gf, 0.0);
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
   * Return the gf.
   * @return the gf
   */
  public double getGf() {
    return gf;
  }

  /**
   * Sets the gf.
   * @param gf the gf to set
   */
  public void setGf(double gf) {
    this.gf = gf;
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

    double kt = 1000000000;

    if (w > we && w < wc) {
      kt = -(Math.pow(ft, 2) / gf) * Math.exp(-ft * (w - we) / gf);
    }
    if ((w < we && w >= 0)) {
      kt = ft / we;
    }
    if (w > wc) {
      kt = -0.0000001;
    }
    return kt;
  }

  /**
   * Returns the value of secant modulus for a given w.
   * @param w w
   * @return Secant modulus
   */
  public double getSecantModulus(double w) {

    double ks = 1000000000;

    if (w > we && w < wc) {
      ks = this.getStress(w) / w;
    }
    if ((w < we && w >= 0)) {
      ks = ft / we;
    }
    if (w > wc) {
      ks = -0.0000001;
    }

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
        stress = ft * Math.exp(-ft * (w - we) / gf);
      } else {
        stress = 0;
      }
    }
    if ((w < we && w >= 0)) {
      stress = w * (ft / we);
    }
    if (w < 0) {
      stress = 0;
    }
    return stress;
  }

}