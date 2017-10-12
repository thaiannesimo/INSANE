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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UCMMultipleLoadingFunction;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MLFICMBiDissipativeDamageModelFilter;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing Damage Material.
 * 
 * @author Samuel Silva Penna
 * @since May 2009
 */
public class BidissipativeMaterial extends Material implements Damageable, Serializable {

  private static final long serialVersionUID = 1L;

  /* The keys for the Map. */

  /** The initial modulus of elasticity of this Material. */
  public static final String A_T = "A_T";
  public static final String B_T = "B_T";
  public static final String KA_T = "Ka_T";

  public static final String A_C = "A_C";
  public static final String B_C = "B_C";
  public static final String KA_C = "Ka_C";

  public static final String ALPHA = "alpha";

  public static final String F_T_0 = "F0t";
  public static final String F_C_0 = "F0c";
  public static final String F_T_E = "Ft_E";
  public static final String F_C_E = "Fc_E";

  public static final String D_T_0 = "Dt_0";
  public static final String D_C_0 = "Dc_0";

  public static final String C_T = "C_T";
  public static final String C_C = "C_C";

  public static final String BTH_T = "Bth_T";
  public static final String BTH_C = "Bth_C";

  /** The zero value of this Material. */
  private static final double ZERO = 0.000000001;

  /**
   * Constructs a Concrete bilinear Material.
   */
  public BidissipativeMaterial() {
    this.setLabel("BidissipativeMaterial");
    this.setMaterialValues(new HashMap<String, Double>(18, 1));
  }

  /**
   * Constructs a Bidissipative Material and sets its keys.
   * 
   * @param e0 e0
   * @param ni ni
   * @param ft0 ft0
   * @param fte fte
   * @param dt0 dt0
   * @param ct ct
   * @param btht btht
   * @param fc0 fc0
   * @param fce fce
   * @param dc0 dc0
   * @param cc cc
   * @param bthc bthc
   * @param a1 a1
   * @param p1 p1
   * @param a a
   * @param p p
   * @param b b
   * @param q q
   * @param a2 a2
   * @param p2 p2
   * @param at at
   * @param bt bt
   * @param ac ac
   * @param bc bc
   * @param kt kt
   * @param kc kc
   * @param alpha alpha
   */
  public BidissipativeMaterial(double e0, double ni, double ft0, double fte, double dt0, double ct, double btht,
      double fc0, double fce, double dc0, double cc, double bthc, double a1, double p1, double a, double p, double b,
      double q, double a2, double p2, double at, double bt, double ac, double bc, double kt, double kc, double alpha) {
    this.setLabel("BidissipativeMaterial");
    this.setMaterialValues(new HashMap<String, Double>(18, 1));
    this.setMaterialValues(Material.ELASTICITY, e0);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(BidissipativeMaterial.F_T_0, ft0);
    this.setMaterialValues(BidissipativeMaterial.F_T_E, fte);
    this.setMaterialValues(BidissipativeMaterial.D_T_0, dt0);
    this.setMaterialValues(BidissipativeMaterial.C_T, ct);
    this.setMaterialValues(BidissipativeMaterial.BTH_T, btht);
    this.setMaterialValues(BidissipativeMaterial.F_C_0, fc0);
    this.setMaterialValues(BidissipativeMaterial.F_C_E, fce);
    this.setMaterialValues(BidissipativeMaterial.D_C_0, dc0);
    this.setMaterialValues(BidissipativeMaterial.C_C, cc);
    this.setMaterialValues(BidissipativeMaterial.BTH_C, bthc);
    this.setMaterialValues(MicroplaneMaterial.A1, a1);
    this.setMaterialValues(MicroplaneMaterial.P1, p1);
    this.setMaterialValues(MicroplaneMaterial.A, a);
    this.setMaterialValues(MicroplaneMaterial.P, p);
    this.setMaterialValues(MicroplaneMaterial.B, b);
    this.setMaterialValues(MicroplaneMaterial.Q, q);
    this.setMaterialValues(MicroplaneMaterial.A2, a2);
    this.setMaterialValues(MicroplaneMaterial.P2, p2);
    this.setMaterialValues(BidissipativeMaterial.A_T, at);
    this.setMaterialValues(BidissipativeMaterial.B_T, bt);
    this.setMaterialValues(BidissipativeMaterial.A_C, ac);
    this.setMaterialValues(BidissipativeMaterial.B_C, bc);
    this.setMaterialValues(BidissipativeMaterial.KA_T, kt);
    this.setMaterialValues(BidissipativeMaterial.KA_C, kc);
    this.setMaterialValues(BidissipativeMaterial.ALPHA, alpha);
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
    double e0 = this.getMaterialValues(Material.ELASTICITY).doubleValue();
    double e1 = e0;
    double e2 = e0;
    double e3 = e0;
    double v = this.getMaterialValues(Material.POISSON).doubleValue();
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
    double v = this.getMaterialValues(Material.POISSON).doubleValue();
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
   * Return the hardening/softening parameter.
   * 
   * @param dt damage in tension.
   * @return the hardening/softening parameter
   */
  public double getRt(double dt) {
    double ft0 = this.getMaterialValues(BidissipativeMaterial.F_T_0);
    double fte = this.getMaterialValues(BidissipativeMaterial.F_T_E);
    double dt0 = this.getMaterialValues(BidissipativeMaterial.D_T_0);
    double ct = this.getMaterialValues(BidissipativeMaterial.C_T);
    double btht = this.getMaterialValues(BidissipativeMaterial.BTH_T);

    double rt = 0.0;
    if (dt < dt0) {
      rt = 1.0 - ((1.0 - (fte / ft0)) / (dt0 * dt0)) * (dt0 - dt) * (dt0 - dt);
    } else {
      rt = Math.pow(1.0 - Math.pow(((dt - dt0) / (1.0 - dt0)), ct), btht);
    }
    return rt;
  }

  /**
   * Return the tangent hardening/softening parameter.
   * 
   * @param dt damage in tension.
   * @return the tangent hardening/softening parameter
   */
  public double getTensionFisrtDerived(double dt) {
    double ft0 = this.getMaterialValues(BidissipativeMaterial.F_T_0);
    double fte = this.getMaterialValues(BidissipativeMaterial.F_T_E);
    double dt0 = this.getMaterialValues(BidissipativeMaterial.D_T_0);
    double ct = this.getMaterialValues(BidissipativeMaterial.C_T);
    double btht = this.getMaterialValues(BidissipativeMaterial.BTH_T);

    double rt = 0.0;
    if (dt < dt0) {
      rt = 2.0 * (dt0 - dt) * ((1.0 - (fte / ft0)) / (dt0 * dt0));
    } else {
      rt = btht * Math.pow(1.0 - Math.pow((dt - dt0) / (1.0 - dt0), ct), btht - 1.0)
          * (ct * Math.pow((dt - dt0) / (1.0 - dt0), ct - 1.0)) * (1.0 / (1 - dt0));
    }
    return rt;
  }

  /**
   * Return the tangent hardening/softening parameter.
   * 
   * @param dt damage in tension.
   * @return the tangent hardening/softening parameter
   */
  public double getTensionSecondDerived(double dt) {
    double ft0 = this.getMaterialValues(BidissipativeMaterial.F_T_0);
    double fte = this.getMaterialValues(BidissipativeMaterial.F_T_E);
    double dt0 = this.getMaterialValues(BidissipativeMaterial.D_T_0);
    double ct = this.getMaterialValues(BidissipativeMaterial.C_T);
    double btht = this.getMaterialValues(BidissipativeMaterial.BTH_T);

    double rt = 0.0;
    if (dt < dt0) {
      rt = -2.0 * ((1.0 - (fte / ft0)) / (dt0 * dt0));
    } else {
      rt = btht * (btht - 1.0) * Math.pow(1.0 - Math.pow((dt - dt0) / (1.0 - dt0), ct), btht - 2.0)
          * Math.pow(ct * Math.pow((dt - dt0) / (1.0 - dt0), ct - 1.0), 2.0) * Math.pow(1.0 / (1 - dt0), 2.0)
          + btht * Math.pow(1.0 - (dt - dt0) / (1.0 - dt0), btht - 1.0)
              * (ct * (ct - 1.0) * Math.pow((dt - dt0) / (1.0 - dt0), ct - 2.0)) * Math.pow(1.0 / (1.0 - dt0), 2.0);
    }
    return rt;
  }

  /**
   * Return the hardening/softening parameter.
   * 
   * @param dc damage in compression.
   * @return the hardening/softening parameter
   */
  public double getRc(double dc) {
    double fc0 = this.getMaterialValues(BidissipativeMaterial.F_C_0);
    double fce = this.getMaterialValues(BidissipativeMaterial.F_C_E);
    double dc0 = this.getMaterialValues(BidissipativeMaterial.D_C_0);
    double cc = this.getMaterialValues(BidissipativeMaterial.C_C);
    double bthc = this.getMaterialValues(BidissipativeMaterial.BTH_C);

    double rc = 0.0;
    if (dc < dc0) {
      rc = 1.0 - ((1.0 - (fce / fc0)) / (dc0 * dc0)) * (dc0 - dc) * (dc0 - dc);
    } else {
      rc = Math.pow(1.0 - Math.pow(((dc - dc0) / (1.0 - dc0)), cc), bthc);

    }
    return rc;
  }

  /**
   * Return the tangent hardening/softening parameter.
   * 
   * @param dc damage in compression.
   * @return the tangent hardening/softening parameter
   */
  public double getCompressionFisrtDerived(double dc) {
    double fc0 = this.getMaterialValues(BidissipativeMaterial.F_C_0);
    double fce = this.getMaterialValues(BidissipativeMaterial.F_C_E);
    double dc0 = this.getMaterialValues(BidissipativeMaterial.D_C_0);
    double cc = this.getMaterialValues(BidissipativeMaterial.C_C);
    double bthc = this.getMaterialValues(BidissipativeMaterial.BTH_C);

    double rc = 0.0;
    if (dc < dc0) {
      rc = 2.0 * (dc0 - dc) * ((1.0 - (fce / fc0)) / (dc0 * dc0));
    } else {
      rc = bthc * Math.pow(1.0 - Math.pow((dc - dc0) / (1.0 - dc0), cc), bthc - 1.0)
          * (cc * Math.pow((dc - dc0) / (1.0 - dc0), cc - 1.0)) * (1.0 / (1 - dc0));
    }
    return rc;
  }

  /**
   * Return the tangent hardening/softening parameter.
   * 
   * @param dc damage in tension.
   * @return the tangent hardening/softening parameter
   */
  public double getCompressionSecondDerived(double dc) {
    double fc0 = this.getMaterialValues(BidissipativeMaterial.F_C_0);
    double fce = this.getMaterialValues(BidissipativeMaterial.F_C_E);
    double dc0 = this.getMaterialValues(BidissipativeMaterial.D_C_0);
    double cc = this.getMaterialValues(BidissipativeMaterial.C_C);
    double bthc = this.getMaterialValues(BidissipativeMaterial.BTH_C);

    double rc = 0.0;
    if (dc < dc0) {
      rc = -2.0 * ((1.0 - (fce / fc0)) / (dc0 * dc0));
    } else {
      rc = bthc * (bthc - 1.0) * Math.pow(1.0 - Math.pow((dc - dc0) / (1.0 - dc0), cc), bthc - 2.0)
          * Math.pow(cc * Math.pow((dc - dc0) / (1.0 - dc0), cc - 1.0), 2.0) * Math.pow(1.0 / (1 - dc0), 2.0)
          + bthc * Math.pow(1.0 - (dc - dc0) / (1.0 - dc0), bthc - 1.0)
              * (cc * (cc - 1.0) * Math.pow((dc - dc0) / (1.0 - dc0), cc - 2.0)) * Math.pow(1.0 / (1.0 - dc0), 2.0);
    }
    return rc;
  }

  /**
   * Returns the volumetric damage.
   * 
   * @param ev The volumtric strain.
   * @return The law volumetric damage.
   */
  public double volDamage(double ev) {
    double law = 0.0;
    double tol = 700;
    // tension
    if (ev > 0.0) {
      double a = Math.pow(Math.abs(ev) / this.getMaterialValues(MicroplaneMaterial.A1),
          this.getMaterialValues(MicroplaneMaterial.P1));
      if (a > tol) {
        a = tol;
      }
      law = Math.exp(-a);
    }
    // compression
    if (ev <= 0.0) {
      double a1 = Math.pow(1.0 + Math.abs(ev) / this.getMaterialValues(MicroplaneMaterial.A),
          -this.getMaterialValues(MicroplaneMaterial.P));
      double b1 = Math.pow(Math.abs(ev) / this.getMaterialValues(MicroplaneMaterial.B),
          this.getMaterialValues(MicroplaneMaterial.Q));
      law = (a1 + b1);
    }
    return law;
  }

  /**
   * Returns the deviatoric damage.
   * 
   * @param ed The deviatoric strain.
   * @return The law deviatoric damage.
   */
  public double devDamage(double ed) {
    double law = 0.0;
    double tol = 700;
    // tension
    if (ed >= 0.0) {
      double a = Math.pow(Math.abs(ed) / this.getMaterialValues(MicroplaneMaterial.A1),
          this.getMaterialValues(MicroplaneMaterial.P1));
      if (a > tol) {
        a = tol;
      }
      law = Math.exp(-a);
    }
    // compression
    if (ed < 0.0) {
      double a = Math.pow(Math.abs(ed) / this.getMaterialValues(MicroplaneMaterial.A2),
          this.getMaterialValues(MicroplaneMaterial.P2));
      if (a > tol) {
        a = tol;
      }
      law = Math.exp(-a);
    }
    return law;
  }

  /**
   * Return an specified secant material properties.
   * 
   * @param eps equivalente strain.
   * @return an secant material properties
   */
  public double getDamage(double eps) {
    return volDamage(eps);
  }

  /**
   * Returns the partial derivative of the volumetric damage loading function
   * w.r.t. their history parameters.
   * 
   * @param ev The volumtric strain.
   * @return The partial derivative of the volumetric damage loading function
   *         w.r.t. their history parameters.
   */
  public double volDamageGrad(double ev) {
    double volGrad = 0.0;
    double tol = 700;
    // tension
    if (ev > 0.0) {
      double a = Math.pow(Math.abs(ev) / this.getMaterialValues(MicroplaneMaterial.A1),
          this.getMaterialValues(MicroplaneMaterial.P1));
      if (a > tol) {
        a = tol;
      }
      volGrad = Math.exp(-a) - Math.exp(-a) * this.getMaterialValues(MicroplaneMaterial.P1) * a;
    }
    // compression
    if (ev <= 0.0) {
      double a2 = 1.0 + Math.abs(ev) / this.getMaterialValues(MicroplaneMaterial.A);
      double b2 = Math.abs(ev) / this.getMaterialValues(MicroplaneMaterial.B);
      volGrad = Math.pow(a2, -this.getMaterialValues(MicroplaneMaterial.P))
          + Math.pow(b2, this.getMaterialValues(MicroplaneMaterial.Q))
          + ev * (this.getMaterialValues(MicroplaneMaterial.P) / this.getMaterialValues(MicroplaneMaterial.A))
              * Math.pow(a2, -this.getMaterialValues(MicroplaneMaterial.P) - 1.0)
          + this.getMaterialValues(MicroplaneMaterial.Q) * Math.pow(b2, this.getMaterialValues(MicroplaneMaterial.Q));
    }
    return volGrad;
  }

  /**
   * Return an specified tangent material properties.
   * 
   * @param eps equivalente strain.
   * @return an tangent material properties
   */
  public double getInelasticModulus(double eps) {
    return volDamageGrad(eps);
  }

  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    return null;
  }

  /**
   * The method return the getZERO.
   * 
   * @return the zERO
   */
  public static double getZERO() {
    return ZERO;
  }

  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    if (constModel instanceof UCMMultipleLoadingFunction) {
      if (((UCMMultipleLoadingFunction) constModel).getFilter() instanceof MLFICMBiDissipativeDamageModelFilter) {
        return true;
      }
    }
    return false;
  }

}
