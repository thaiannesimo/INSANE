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

package br.ufmg.dees.insane.materialmedia.material.damageablematerial;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UcmSingleLoadingFunction;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfoCmPseudoRankine;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FractureMechanicsBasedMaterials;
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
public class PseudoRankineDamage extends DamageableMaterial implements Damageable, Serializable {

  private static final long serialVersionUID = 1L;

  /* The keys for the Map. */

  /** The secante damage value. */
  public static final String FI = "FI";

  /** The tangent damage value. */
  public static final String DFI = "DFI";

  /** The Retention Coeficient . */
  public static final String BTH = "Bth";

  /** The tension resistance limit of this Material . */
  public static final String R_0 = "R_0";

  /** The tension stretch limit of this Material. */
  public static final String SURFACE_SHAPE = "SURFACE_SHAPE";

  /** The zero value of this Material. */
  private static final double ZERO = 0.000000001;

  private HashMap<String, Object> variables;

  /**
   * Constructs a Concrete bilinear Material.
   */
  public PseudoRankineDamage() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6, 1));
    variables = new HashMap<String, Object>();
  }

  /**
   * Constructs a Concrete bilinear Material and sets its keys.
   * @param e0 e0
   * @param ni ni
   * @param ft ft
   * @param bth bth
   * @param b b
   * @param gf gf
   */
  public PseudoRankineDamage(double e0, double ni, double ft, double bth, double b, double gf) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(8, 1));
    this.setMaterialValues(Material.ELASTICITY, e0);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_T, ft);
    this.setMaterialValues(PseudoRankineDamage.POISSON, ni);
    this.setMaterialValues(FractureMechanicsBasedMaterials.BTH, bth);
    this.setMaterialValues(PseudoRankineDamage.SURFACE_SHAPE, b);
    this.setMaterialValues(FractureMechanicsBasedMaterials.GF, gf);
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
    double st = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double e0 = this.getMaterialValues(Material.ELASTICITY).doubleValue();
    double r0 = (st * st) / (2.0 * e0);
    this.setMaterialValues(PseudoRankineDamage.R_0, r0);
    IMatrix ps = new IMatrix(6, 6);
    double e1 = e0;
    double e2 = e0;
    double e3 = e0;
    double v = this.getMaterialValues(PseudoRankineDamage.POISSON).doubleValue();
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
    double e0 = this.getMaterialValues(Material.ELASTICITY).doubleValue();
    double e1 = e0;
    double e2 = e0;
    double e3 = e0;
    double v = this.getMaterialValues(PseudoRankineDamage.POISSON).doubleValue();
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
    double st = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double e0 = this.getMaterialValues(Material.ELASTICITY).doubleValue();
    double r0 = this.getMaterialValues(PseudoRankineDamage.R_0);
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double gft = r0 + gf;
    double et = st / e0;
    double w = 0.0;

    if (eps > 0.0) {
      if (eps <= et) {
        w = 0.0;
      }
      if (eps > et) {
        w = 1.0 - Math.pow((eps / et), -(gft) / (gft - r0));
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
    double st = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double e0 = this.getMaterialValues(Material.ELASTICITY).doubleValue();
    double r0 = this.getMaterialValues(PseudoRankineDamage.R_0);
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double gft = r0 + gf;
    double et = st / e0;
    double dw = 0;

    if (eps > 0.0) {
      if (eps <= et) {
        dw = 0.0;
      }
      if (eps > et) {
        dw = gft / ((et * (gft - r0)) * Math.pow((eps / et), ((gft) / (gft - r0)) + 1.0));
      }
    }

    if (eps < 0.0) {
      dw = 0.0;
    }

    if (eps == 0.0) {
      dw = 0.0;
    }

    return dw;
  }

  public double getDamageS(double eps, double alpha, double betha, double ko) {
    return 0;
  }

  public double getDamageT(double eps, double alpha, double betha, double ko) {
    return 0;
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
    if (constModel instanceof UcmSingleLoadingFunction) {
      if (((UcmSingleLoadingFunction) constModel).getFilter() instanceof SlfoCmPseudoRankine) {
        return true;
      }
    }
    return false;
  }

}