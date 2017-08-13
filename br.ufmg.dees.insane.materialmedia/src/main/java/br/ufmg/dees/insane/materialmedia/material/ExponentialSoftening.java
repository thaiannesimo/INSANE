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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing Damage Material.
 * @author Samuel Silva Penna
 * @since May 2009
 */
public class ExponentialSoftening extends Material implements Damageable, Serializable {

  private static final long serialVersionUID = 1L;

  /* The keys for the Map. */

  /** The initial modulus of elasticity of this Material. */
  public static final String E0 = "E0";

  /** The secant damage value. */
  public static final String W1 = "W1";

  /** The tangent damage value. */
  public static final String DW1 = "DW1";

  /** The damage value. */
  public static final String W2 = "W2";

  /** The Retention Coeficient . */
  public static final String BTH = "Bth";

  /** The tension resistance limit of this Material . */
  public static final String KAPPA_0 = "KAPPA_0";

  /** The tension resistance limit of this Material . */
  public static final String KAPPA_F = "KAPPA_F";

  /** The tension resistance limit of this Material . */
  public static final String KAPPA_0_T = "KAPPA_0_T";

  /** The tension resistance limit of this Material . */
  public static final String KAPPA_0_C = "KAPPA_0_C";

  /** The tension stretch limit of this Material. */
  public static final String ALPHA = "Aph";
  public static final String ALPHA_T = "Aph_T";
  public static final String ALPHA_C = "Aph_C";

  /** The tension stretch limit of this Material. */
  public static final String BETHA = "BETHA";

  /** The tension stretch limit of this Material. */
  public static final String BETHA_T = "BETHA_T";

  public static final String BETHA_C = "BETHA_C";

  /** The zero value of this Material. */
  private static final double ZERO = 0.000000001;

  private HashMap<String, Object> variables;

  /**
   * Constructs a Concrete bilinear Material.
   */
  public ExponentialSoftening() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6, 1));
    variables = new HashMap<String, Object>();
  }

  /**
   * Constructs a Concrete bilinear Material and sets its keys.
   * @param e0 e0
   * @param ni ni
   * @param ko ko
   */
  public ExponentialSoftening(double e0, double ni, double ko) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(8, 1));
    this.setMaterialValues(ExponentialSoftening.E0, e0);
    this.setMaterialValues(ExponentialSoftening.KAPPA_0, ko);
    this.setMaterialValues(Material.POISSON, ni);
  }

  @Override
  public IMatrix getPt() {
    return getPs();
  }

  @Override
  public IMatrix getPt(IMatrix mat) {
    return getPs();
  }

  @Override
  public IMatrix getPs() {
    IMatrix ps = new IMatrix(6, 6);
    double e0 = this.getMaterialValues(ExponentialSoftening.E0).doubleValue();
    double e1 = e0;
    double e2 = e0;
    double e3 = e0;
    double v = this.getMaterialValues(ExponentialSoftening.POISSON).doubleValue();
    double g12 = (e0 * e1 * e2) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
    double g13 = (e0 * e1 * e3) / (e0 * e1 + e0 * e3 + 2.0 * v * e1 * e3);
    double g23 = (e0 * e2 * e3) / (e0 * e2 + e0 * e3 + 2.0 * v * e2 * e3);

    ps.setElement(0, 0, e1);
    ps.setElement(0, 1, v);
    ps.setElement(0, 2, v);
    ps.setElement(1, 0, v);
    ps.setElement(1, 1, e2);
    ps.setElement(1, 2, v);
    ps.setElement(2, 0, v);
    ps.setElement(2, 1, v);
    ps.setElement(2, 2, e3);
    ps.setElement(3, 3, g12);
    ps.setElement(4, 4, g13);
    ps.setElement(5, 5, g23);

    return ps;
  }

  @Override
  public IMatrix getPs(IMatrix mat) {
    IMatrix ps = new IMatrix(6, 6);
    double e0 = this.getMaterialValues(ExponentialSoftening.E0).doubleValue();
    double e1 = e0;
    double e2 = e0;
    double e3 = e0;
    double v = this.getMaterialValues(ExponentialSoftening.POISSON).doubleValue();
    double g12 = (e0 * e1 * e2) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
    double g13 = (e0 * e1 * e3) / (e0 * e1 + e0 * e3 + 2.0 * v * e1 * e3);
    double g23 = (e0 * e2 * e3) / (e0 * e2 + e0 * e3 + 2.0 * v * e2 * e3);

    ps.setElement(0, 0, e1);
    ps.setElement(0, 1, v);
    ps.setElement(0, 2, v);
    ps.setElement(1, 0, v);
    ps.setElement(1, 1, e2);
    ps.setElement(1, 2, v);
    ps.setElement(2, 0, v);
    ps.setElement(2, 1, v);
    ps.setElement(2, 2, e3);
    ps.setElement(3, 3, g12);
    ps.setElement(4, 4, g13);
    ps.setElement(5, 5, g23);

    return ps;
  }

  /**
   * Return an specified secant material properties.
   * @param eps equivalente strain.
   * @return an secant material properties
   */
  public double getDamage(double eps) {
    double ko = this.getMaterialValues(ExponentialSoftening.KAPPA_0).doubleValue();
    double kf = this.getMaterialValues(ExponentialSoftening.KAPPA_F).doubleValue();
    double w = 0;

    if (eps > 0.0) {
      if (eps <= ko) {
        w = 0.0;
      }
      if (eps > ko) {
        w = 1 - (ko / eps) * (Math.exp(-((eps - ko) / (kf - ko))));
      }
    }

    if (eps < 0.0) {
      w = 0.0;
    }

    if (eps == 0.0) {
      w = 0.0;
    }

    return w;
  }

  /**
   * Return an specified tangent material properties.
   * @param eps equivalente strain.
   * @return an tangent material properties
   */
  public double getInelasticModulus(double eps) {
    double ko = this.getMaterialValues(ExponentialSoftening.KAPPA_0).doubleValue();
    double kf = this.getMaterialValues(ExponentialSoftening.KAPPA_F).doubleValue();
    double w = 0;

    if (eps > 0.0) {
      if (eps <= ko) {
        w = 0.0;
      }
      if (eps > ko) {
        w = (ko / Math.pow(eps, 2.0)) * (Math.exp(-((eps - ko) / (kf - ko)))) + ko * (1.0 / (kf - ko)) * (Math.exp(-((eps - ko) / (kf - ko))));
      }
    }

    if (eps < 0.0) {
      w = 0.0;
    }

    if (eps == 0.0) {
      w = 0.0;
    }

    return w;
  }

  /**
   * getDamageS.
   * @param eps eps
   * @param aux aux
   * @param kf kf
   * @param ko ko
   * @return w
   */
  public double getDamageS(double eps, double aux, double kf, double ko) {
    double w = 0;

    if (eps > 0.0) {
      if (eps <= ko) {
        w = 0.0;
      }
      if (eps > ko) {
        w = 1 - (ko / eps) * (Math.exp(-((eps - ko) / (kf - ko))));
      }
    }

    if (eps < 0.0) {
      w = 0.0;
    }

    if (eps == 0.0) {
      w = 0.0;
    }

    return w;
  }

  /**
   * getDamageT.
   * @param eps eps
   * @param aux aux
   * @param kf kf
   * @param ko ko
   * @return w
   */
  public double getDamageT(double eps, double aux, double kf, double ko) {
    double w = 0;

    if (eps > 0.0) {
      if (eps <= ko) {
        w = 0.0;
      }
      if (eps > ko) {
        w = (ko / Math.pow(eps, 2.0)) * (Math.exp(-((eps - ko) / (kf - ko)))) + ko * (1.0 / (kf - ko)) * (Math.exp(-((eps - ko) / (kf - ko))));
      }
    }

    if (eps < 0.0) {
      w = 0.0;
    }

    if (eps == 0.0) {
      w = 0.0;
    }

    return w;
  }

  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    return null;
  }

  /**
   * The method return the getZERO.
   * @return the zERO
   */
  public static double getZero() {
    return ZERO;
  }

  public HashMap<String, Object> getVariables() {
    return variables;
  }

  public void setVariables(HashMap<String, Object> variables) {
    this.variables = variables;
  }

  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    // TODO Auto-generated method stub
    return false;
  }

}