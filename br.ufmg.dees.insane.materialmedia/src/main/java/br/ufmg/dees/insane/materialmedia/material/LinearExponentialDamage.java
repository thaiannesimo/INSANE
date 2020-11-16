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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UcmSingleLoadingFunction;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfoCmSoDamageDeBorstFilter;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DamageableMaterial;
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
public class LinearExponentialDamage extends DamageableMaterial implements Damageable, Serializable {

  private static final long serialVersionUID = 1L;

  /* The keys for the Map. */

  /** The initial modulus of elasticity of this Material. */
  public static final String E0 = "E0";

  /** The tension resistance limit of this Material . */
  public static final String KAPPA_T = "KAPPA_T";
  
  /** The compression resistance limit of this Material . */
  public static final String KAPPA_C = "KAPPA_C";
  
  /** Final strain of this Material, used on linear constitutive law for compression . */
  public static final String KAPPA_F = "KAPPA_Final";

  /** The tension stretch limit of this Material. */
  public static final String ALPHA = "Aph";

  /** The tension stretch limit of this Material. */
  public static final String BETHA_T = "BETHA_T";
  
  /** The compression stretch limit of this Material. */
  public static final String BETHA_C = "BETHA_C";

  /** The zero value of this Material. */
  private static final double ZERO = 0.000000001;

  private HashMap<String, Object> variables;

  /**
   * Constructs a Concrete bilinear Material.
   */
  public LinearExponentialDamage() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(8, 1));
    variables = new HashMap<String, Object>();
  }

  /**
   * Constructs a Concrete bilinear Material and sets its keys.
   * @param e0 e0
   * @param ni ni
   * @param ko ko
   * @param bth bth
   * @param alpha alpa
   * @param betha_t betha
   */
  public LinearExponentialDamage(double e0, double ni, double kt, double kc, double alpha, double betha_t, double betha_c, double k_final) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(8, 1));
    this.setMaterialValues(LinearExponentialDamage.E0, e0);
    this.setMaterialValues(LinearExponentialDamage.KAPPA_T, kt);
    this.setMaterialValues(LinearExponentialDamage.KAPPA_C, kc);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(LinearExponentialDamage.ALPHA, alpha);
    this.setMaterialValues(LinearExponentialDamage.BETHA_T, betha_t);
    this.setMaterialValues(LinearExponentialDamage.BETHA_C, betha_c);
    this.setMaterialValues(LinearExponentialDamage.KAPPA_F, k_final);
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
    double e0 = this.getMaterialValues(LinearExponentialDamage.E0).doubleValue();
    double e1 = e0;
    double e2 = e0;
    double e3 = e0;
    double v = this.getMaterialValues(LinearExponentialDamage.POISSON).doubleValue();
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
    double e0 = this.getMaterialValues(LinearExponentialDamage.E0).doubleValue();
    double e1 = e0;
    double e2 = e0;
    double e3 = e0;
    double v = this.getMaterialValues(LinearExponentialDamage.POISSON).doubleValue();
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
   * Return an Specified secant material properties.
   * @param eps Equivalent Strain.
   * @return an Secant material properties
   */
  public double getDamage(double eps) {
    double alpha = this.getMaterialValues(LinearExponentialDamage.ALPHA).doubleValue();
    double betha_t = this.getMaterialValues(LinearExponentialDamage.BETHA_T).doubleValue();
    double betha_c = this.getMaterialValues(LinearExponentialDamage.BETHA_C).doubleValue();
    double kt = this.getMaterialValues(LinearExponentialDamage.KAPPA_T).doubleValue();
    double kc = this.getMaterialValues(LinearExponentialDamage.KAPPA_C).doubleValue();
    //double kf = this.getMaterialValues(LinearExponentialDamage.KAPPA_F).doubleValue();
    double w = 0;
    double eo = this.getMaterialValues(LinearExponentialDamage.E0);
    
    double kf = eo * kc / betha_c + kc;

    if (eps > 0.0) {
      if (eps <= kt) {
        w = 0.0;
      }
      if (eps > kt) {
        w = 1 - (kt / eps) * (1.0 - alpha + alpha * (Math.exp(-betha_t * (eps - kt))));
      }
    }

    if (eps < 0.0) {
     if(Math.abs(eps)<= kc) {
    	 w = 0.0;
     }
     else {
    	 w = kf / (kf - kc)*(1 - kc / Math.abs(eps));
     }
    }

    if (eps == 0.0) {
      w = 0.0;
    }

    return w;
  }

  /**
   * Return an Specified tangent material properties.
   * @param eps Equivalent Strain.
   * @return an Tangent material properties
   */
  public double getInelasticModulus(double eps) {
    double alpha = this.getMaterialValues(LinearExponentialDamage.ALPHA).doubleValue();
    double betha_t = this.getMaterialValues(LinearExponentialDamage.BETHA_T).doubleValue();
    double betha_c = this.getMaterialValues(LinearExponentialDamage.BETHA_C).doubleValue();
    double kt = this.getMaterialValues(LinearExponentialDamage.KAPPA_T).doubleValue();
    double kc = this.getMaterialValues(LinearExponentialDamage.KAPPA_C).doubleValue();
    //double kf = this.getMaterialValues(LinearExponentialDamage.KAPPA_F).doubleValue();
    double w = 0;
    double eo = this.getMaterialValues(LinearExponentialDamage.E0);
    
    double kf = eo * kc / betha_c + kc;
    
    if (eps > 0.0) {
      if (eps <= kt) {
        w = 0.0;
      }
      if (eps > kt) {
        w = (kt / Math.pow(eps, 2.0)) * (1.0 - alpha + alpha * Math.exp((-betha_t * (eps - kt)))) + (kt / eps) * (alpha * betha_t * Math.exp((-betha_t * (eps - kt))));
      }
    }

    if (eps < 0.0) {
      if(Math.abs(eps)<= kc) {
       	 w = 0.0;
      }
      else {
    	  w = kf / (kf - kc)*(kc / Math.abs(eps));
      }      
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
    if (constModel instanceof UcmSingleLoadingFunction) {
      if (((UcmSingleLoadingFunction) constModel).getFilter() instanceof SlfoCmSoDamageDeBorstFilter) {
        return true;
      }
    }
    return false;
  }

}