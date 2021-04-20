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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmMazars;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmSiDamageMazarsCrackCsda;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing Damage Material by Mazars, 1989. See article Continuum Damage Theory -- Application to concrete.
 * by J. Mazars and G. Pijaudier-Cabot - ASCE vol. 115, n. 2, 1989<br>
 * In this article the original Mazars (Mazars's phd theses, 1984) model is revisited. This implementation represents
 * the damage evolution and the material propertis applied in SLFICMMazars.
 * @author Samuel Silva Penna
 * @since May 2009
 */
public class MazarsHamonGrangeDamage extends DamageableMaterial implements Damageable, Serializable {

  private static final long serialVersionUID = 1L;

  /* The keys of the Map. */

  /** The initial modulus of elasticity of this Material. */
  public static final String E0 = "E0";

  /** The secante damage value. */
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
  
  private InelasticLaw damageLaw;
  /**
   * Constructs a Concrete bilinear Material.
   */
  public MazarsHamonGrangeDamage() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6, 1));
  }

  /**
   * Constructs a Concrete bilinear Material and sets its keys.
   * @param e0 e0
   * @param ni ni
   * @param aT aT
   * @param aC aC
   * @param bT bT
   * @param bC bC
   * @param ko ko
   */
  public MazarsHamonGrangeDamage(double e0, double ni, double aT, double aC, double bT, double bC, double kt, double kc) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(8));
    this.setMaterialValues(MazarsHamonGrangeDamage.E0, e0);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(MazarsHamonGrangeDamage.ALPHA_T, aT);
    this.setMaterialValues(MazarsHamonGrangeDamage.ALPHA_C, aC);
    this.setMaterialValues(MazarsHamonGrangeDamage.BETHA_T, bT);
    this.setMaterialValues(MazarsHamonGrangeDamage.BETHA_C, bC);
    this.setMaterialValues(MazarsHamonGrangeDamage.KAPPA_0_T, kt);
    this.setMaterialValues(MazarsHamonGrangeDamage.KAPPA_0_C, kc);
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
    double e0 = this.getMaterialValues(MazarsHamonGrangeDamage.E0).doubleValue();
    double e1 = e0;
    double e2 = e0;
    double e3 = e0;
    double v = this.getMaterialValues(MazarsHamonGrangeDamage.POISSON).doubleValue();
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
    double e0 = this.getMaterialValues(MazarsHamonGrangeDamage.E0).doubleValue();
    double e1 = e0;
    double e2 = e0;
    double e3 = e0;
    double v = this.getMaterialValues(MazarsHamonGrangeDamage.POISSON).doubleValue();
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
  public double getDamage(double eps, double r) {
    double at = this.getMaterialValues(MazarsHamonGrangeDamage.ALPHA_T).doubleValue();
    double ac = this.getMaterialValues(MazarsHamonGrangeDamage.ALPHA_C).doubleValue();
    double bt = this.getMaterialValues(MazarsHamonGrangeDamage.BETHA_T).doubleValue();
    double bc = this.getMaterialValues(MazarsHamonGrangeDamage.BETHA_C).doubleValue();
    double kt = this.getMaterialValues(MazarsHamonGrangeDamage.KAPPA_0_T).doubleValue();
    double kc = this.getMaterialValues(MazarsHamonGrangeDamage.KAPPA_0_C).doubleValue();
    double ko = r * kt + (1 - r) * kc;
    double k = 0.5 / at;
    double alpha = at * (2 * Math.pow(r, 2) * (1 - 2 * k) - r * (1 - 4 * k)) + ac * (2 * Math.pow(r, 2) - 3 * r + 1);
    double betha = bt * Math.pow(r, (Math.pow(r, 2) - 2 * r + 2)) + bc * (1 - Math.pow(r, (Math.pow(r, 2) - 2 * r + 2)));
    double w = 0;

    if (eps > 0.0) {
      if (eps <= ko) {
        w = 0.0;
      }
      if (eps > ko) {
        w = 1 - (1.0 - alpha) * (ko / eps) - alpha * (Math.exp(-betha * (eps - ko)));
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
  public double getInelasticModulus(double eps, double r) {
    double at = this.getMaterialValues(MazarsHamonGrangeDamage.ALPHA_T).doubleValue();
    double ac = this.getMaterialValues(MazarsHamonGrangeDamage.ALPHA_C).doubleValue();
    double bt = this.getMaterialValues(MazarsHamonGrangeDamage.BETHA_T).doubleValue();
    double bc = this.getMaterialValues(MazarsHamonGrangeDamage.BETHA_C).doubleValue();
    double kt = this.getMaterialValues(MazarsHamonGrangeDamage.KAPPA_0_T).doubleValue();
    double kc = this.getMaterialValues(MazarsHamonGrangeDamage.KAPPA_0_C).doubleValue();
    double ko = r * kt + (1 - r) * kc;
    double k = 0.5 / at;
    double alpha = at * (2 * Math.pow(r, 2) * (1 - 2 * k) - r * (1 - 4 * k)) + ac * (2 * Math.pow(r, 2) - 3 * r + 1);
    double betha = bt * Math.pow(r, (Math.pow(r, 2) - 2 * r + 2)) + bc * (1 - Math.pow(r, (Math.pow(r, 2) - 2 * r + 2)));
    double w = 0;

    if (eps > 0.0) {
      if (eps <= ko) {
        w = 0.0;
      }
      if (eps > ko) {
        w = (1.0 - alpha) * (ko / (eps * eps)) + (alpha * betha) * (Math.exp(-betha * (eps - ko)));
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
   * Return the DamageLaw.
   * @return the damageLaw the DamageLaw.
   */
  public InelasticLaw getDamageLaw() {
    return damageLaw;
  }

  /**
   * Set the DamageLaw to damageLaw.
   * @param damageLaw the damageLaw to set
   */
  public void setDamageLaw(InelasticLaw damageLaw) {
    this.damageLaw = damageLaw;
  }

  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    return null;
  }

  /**
   * The method return the getZERO.
   * @return the zero
   */
  public static double getZero() {
    return ZERO;
  }

  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    if (constModel instanceof UcmSingleLoadingFunction) {
      if (((UcmSingleLoadingFunction) constModel).getFilter() instanceof SlfiCmMazars) {
        return true;
      }
      if (((UcmSingleLoadingFunction) constModel).getFilter() instanceof SlfiCmSiDamageMazarsCrackCsda) {
        return true;
      }
    }
    return false;
  }

@Override
public double getDamage(double eps) {
	// TODO Auto-generated method stub
	return 0;
}

@Override
public double getInelasticModulus(double eps) {
	// TODO Auto-generated method stub
	return 0;
}

}