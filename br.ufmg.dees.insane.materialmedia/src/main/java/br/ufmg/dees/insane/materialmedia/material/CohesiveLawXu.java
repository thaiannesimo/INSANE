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
 * @author Saulo Silvestre,
 * @since December 2012
 */

public class CohesiveLawXu extends BondLaw implements Serializable {

  private static final long serialVersionUID = 1L;
  
  public static final String DESCRIPTION = "Cohesive Law Xu";

  private double ft = 1;
  private double gf = 1;
  private double fck = 1;
  private double we = 1;
  private double wc = 1;
  private double lambda = 1;
  private double ni = 0;
  private double d = 1;
  private double alfa = 1;
  private String label = "XuCohesiveLaw";

  /**
   * Constructor without parameters.
   */
  public CohesiveLawXu() {
    this.setLabel("XuCohesiveLaw");
  }

  /**
   * Constructor with parameters.
   * 
   * @param ft ft
   * @param gf gf
   * @param we we
   * @param d d
   * @param fck fck
   */
  public CohesiveLawXu(double ft, double fck, double gf, double we, double d) {

    this.setLabel("XuCohesiveLaw");
    this.ft = ft;
    this.gf = gf;
    this.we = we;
    this.fck = fck;
    this.d = d;
    this.upDate();

  }
 
  /**
   * Constructor with map.
   * 
   * @param parameters The parameters of the Bond Law
   */
  public CohesiveLawXu(HashMap<String, Double> parameters) {
    this.setLabel("XuCohesiveLaw");
    super.setBondLawValues(parameters);
    
    this.ft = parameters.get(BondLaw.ft);
    this.gf = parameters.get(BondLaw.gf);
    this.we = parameters.get(BondLaw.we);
    this.fck = parameters.get(BondLaw.fck);
    this.d = parameters.get(BondLaw.d);
    this.upDate();
  } 
  
  /**
   * Return the list of parameters default.
   * 
   * @return the list of parameters default.
   */
  public static final HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>(5);
    parametersDefault.put(BondLaw.ft, 0.0);
    parametersDefault.put(BondLaw.gf, 0.0);
    parametersDefault.put(BondLaw.we, 0.0);
    parametersDefault.put(BondLaw.fck, 0.0);
    parametersDefault.put(BondLaw.d, 0.0);
    return parametersDefault;   
  }  
  
  /**
   * gfddfgdf.
   */
  public void upDate() {

    lambda = 10 - Math.pow(fck / 20, 0.7);
    alfa = lambda - (Math.pow(d, 0.9) / 8);
    ni = alfa * (1 - Math.exp(-alfa));
    wc = alfa * gf / ft;

  };

  /**
   * @return the fck
   */
  public double getFck() {
    return fck;
  }

  /**
   * @param fck the fck to set
   */
  public void setFck(double fck) {
    this.fck = fck;
    this.upDate();
  }

  /**
   * @return the lambda
   */
  public double getLambda() {
    return lambda;
  }

  /**
   * @param lambda the lambda to set
   */
  public void setLambda(double lambda) {
    this.lambda = lambda;
  }

  /**
   * @return the ni
   */
  public double getNi() {
    return ni;
  }

  /**
   * @param ni the ni to set
   */
  public void setNi(double ni) {
    this.ni = ni;
  }

  /**
   * @return the d
   */
  public double getD() {
    return d;
  }

  /**
   * @param d the d to set
   */
  public void setD(double d) {
    this.d = d;
    this.upDate();
  }

  /**
   * @return the alfa
   */
  public double getAlfa() {
    return alfa;
  }

  /**
   * @param alfa the alfa to set
   */
  public void setAlfa(double alfa) {
    this.alfa = alfa;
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
   * @return the ft
   */
  public double getFt() {
    return ft;
  }

  /**
   * @param ft the ft to set
   */
  public void setFt(double ft) {
    this.ft = ft;
    this.upDate();
  }

  /**
   * @return the gf
   */
  public double getGf() {
    return gf;
  }

  /**
   * @param gf the gf to set
   */
  public void setGf(double gf) {
    this.gf = gf;
    this.upDate();
  }

  /**
   * @return the we
   */
  public double getWe() {
    return we;
  }

  /**
   * @param we the we to set
   */
  public void setWe(double we) {
    this.we = we;
  }

  /**
   * @return the wc
   */
  public double getWc() {
    return wc;
  }

  /**
   * @param wc the wc to set
   */
  public void setWc(double wc) {
    this.wc = wc;
  }

  /**
   * Returns the value of tangent modulus for a given w.
   * 
   * @param w w
   * @return Tangent modulus
   */
  public double getTangentModulus(double w) {

    double kt = 0;
    if (w > we) {
      double aux = -ni * ((w - we) / wc);
      kt = ft * Math.exp(aux) * (ni / wc);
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
   * 
   * @param w w
   * @return Secant modulus
   */
  public double getSecantModulus(double w) {

    double ks = this.getStress(w) / w;
    return ks;
  }

  /**
   * Returns the value of stress for a given w.
   * 
   * @param w w
   * @return stress
   */

  public double getStress(double w) {

    double stress = 0;
    if (w > we) {
      if (w < wc) {
        double aux = -ni * ((w - we) / wc);
        stress = ft * Math.exp(aux);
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
