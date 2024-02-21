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

package br.ufmg.dees.insane.materialmedia.material.fmbmaterials;

import br.ufmg.dees.insane.materialmedia.material.Material;

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class representing Fracture Mechanics Based Material Bilinear in compression and trilinear in tension.
 * @author Samuel Silva Penna, Tatiana Ribeiro.
 * @since 13/04/2009
 */
public class FmbmStandardTrilinear extends FractureMechanicsBasedMaterials implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Concrete bilinear Material.
   */
  public FmbmStandardTrilinear() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6, 1));
  }

  /**
   * Constructs a Concrete bilinear in compression and three-linear in tension Material and sets its keys. The
   * constructor of this class.
   * @param e0 e0
   * @param ni ni
   * @param e2 e2
   * @param fc fc
   * @param ft ft
   * @param alpha alpha
   * @param sp1 sp1
   * @param lc lc
   * @param gf gf
   * @param bth bth
   */
  public FmbmStandardTrilinear(double e0, double ni, double e2, double fc, double ft, double alpha, double sp1, double lc, double gf, double bth) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(10));
    this.setMaterialValues(FractureMechanicsBasedMaterials.E0, e0);
    this.setMaterialValues(FractureMechanicsBasedMaterials.E2, e2);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_C, fc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_T, ft);
    this.setMaterialValues(FractureMechanicsBasedMaterials.ALPHA, alpha);
    this.setMaterialValues(FractureMechanicsBasedMaterials.SP1, sp1);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(FractureMechanicsBasedMaterials.LC, lc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.GF, gf);
    this.setMaterialValues(FractureMechanicsBasedMaterials.BTH, bth);
  }

  @Override
  protected double getPt(double e11) {
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double e2 = this.getMaterialValues(FractureMechanicsBasedMaterials.E2).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.LC).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double ec = fc / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    double alpha = this.getMaterialValues(FractureMechanicsBasedMaterials.ALPHA).doubleValue();
    double sp1 = this.getMaterialValues(FractureMechanicsBasedMaterials.SP1).doubleValue();
    double sp2 = (2 * gf / h) / (alpha * ft * et) - ((sp1 - 1 - alpha) / alpha);

    double ep1 = et;
    double ep2 = sp1 * et;
    double euc = ec + fc / e2;
    double eut = sp2 * et;

    double x = 0.0;

    if (e11 > 0.0) {
      if (Math.abs(e11 - et) <= FractureMechanicsBasedMaterials.getZero()) {
        e11 = et;
      }

      if (e11 <= et) {
        x = e0;
      }
      if (e11 > et && e11 < ep2) {
        x = -((1 - alpha) * ft) / (ep1 * (sp1 - 1));
        // x = -(ft - (1.0 / sp1) * ft) / (ep2 - ep1);
      }

      if (e11 > ep2) {
        x = -(alpha * ft) / (ep1 * (sp2 - sp1));
        // x = -((1.0 / sp1)) / 100 * (ep2 - ep1);
      }

      if (e11 > eut) {
        x = FractureMechanicsBasedMaterials.getZero();
      }
    }

    if (e11 < 0.0) {
      if (Math.abs(-e11 - ec) <= FractureMechanicsBasedMaterials.getZero()) {
        e11 = ec;
      }

      if (Math.abs(e11) < ec) {
        x = e0;
      }
      if (Math.abs(e11) > ec) {
        x = -e2;
      }

      if (Math.abs(e11) > euc) {
        x = FractureMechanicsBasedMaterials.getZero();
      }
    }

    if (e11 == 0.0) {
      x = e0;
    }

    if (Math.abs(x) < FractureMechanicsBasedMaterials.getZero()) {
      x = FractureMechanicsBasedMaterials.getZero();
    }

    return x;
  }

  @Override
  public double getInelasticModulus(double e11) {
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double e2 = this.getMaterialValues(FractureMechanicsBasedMaterials.E2).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.LC).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double ec = fc / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    double alpha = this.getMaterialValues(FractureMechanicsBasedMaterials.ALPHA).doubleValue();
    double sp1 = this.getMaterialValues(FractureMechanicsBasedMaterials.SP1).doubleValue();
    double sp2 = (2 * gf / h) / (alpha * ft * et) - ((sp1 - 1 - alpha) / alpha);

    double ep1 = et;
    double ep2 = sp1 * et;
    double euc = ec + fc / e2;
    double eut = sp2 * et;

    double x = 0.0;

    if (e11 > 0.0) {
      if (Math.abs(e11 - et) <= FractureMechanicsBasedMaterials.getZero()) {
        e11 = et;
      }

      if (e11 <= et) {
        x = 0.0;
      }
      if (e11 > et && e11 < ep2) {
        x = ((-1.0) / e0) * ((-ft) / (e11 * e11) - (ft * (1 - alpha) * e11 - ft * (1 - alpha) * (e11 - ep1)) / (e11 * e11 * ep1 * (sp1 - 1)));
      }

      if (e11 > ep2) {
        x = ((-1.0) / e0) * (((-alpha) * ft * e11 - alpha * ft * (sp2 * ep1 - e11)) / (e11 * e11 * ep1 * (sp2 - sp1)));
      }

      if (e11 > eut) {
        x = 0.0;
      }
    }

    if (e11 < 0.0) {
      if (Math.abs(-e11 - ec) <= FractureMechanicsBasedMaterials.getZero()) {
        e11 = ec;
      }

      if (Math.abs(e11) < ec) {
        x = 0.0;
      }
      if (Math.abs(e11) > ec) {
        x = (e2 / (e0 * (-e11))) - (e2 * ((-e11) + ec * ((e0 / e2) + 1.0))) / (e0 * ((-e11) * (-e11)));
      }

      if (Math.abs(e11) > euc) {
        x = 0.0;
      }
    }

    if (e11 == 0.0) {
      x = 0.0;
    }

    return x;
  }

  @Override
  protected double getPs(double e11) {
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double e2 = this.getMaterialValues(FractureMechanicsBasedMaterials.E2).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.LC).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double ec = fc / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    double alpha = this.getMaterialValues(FractureMechanicsBasedMaterials.ALPHA).doubleValue();
    double sp1 = this.getMaterialValues(FractureMechanicsBasedMaterials.SP1).doubleValue();
    double sp2 = (2 * gf / h) / (alpha * ft * et) - ((sp1 - 1 - alpha) / alpha);

    double ep1 = et;
    double ep2 = sp1 * et;
    double euc = ec + fc / e2;
    double eut = sp2 * et;

    double x = 0.0;

    if (e11 > 0.0) {
      if (Math.abs(e11 - et) <= FractureMechanicsBasedMaterials.getZero()) {
        e11 = et;
      }

      if (e11 <= et) {
        x = e0;
      }
      if (e11 > et && e11 < ep2) {
        x = ft / e11 - ((ft / e11) * (((1 - alpha) * (e11 - ep1)) / (ep1 * (sp1 - 1))));
      }

      if (e11 > ep2) {
        x = (alpha * ft * (sp2 * ep1 - e11)) / (e11 * ep1 * (sp2 - sp1));
      }

      if (e11 > eut) {
        x = FractureMechanicsBasedMaterials.getZero();
      }
    }

    if (e11 < 0.0) {
      if (Math.abs(-e11 - ec) <= FractureMechanicsBasedMaterials.getZero()) {
        e11 = ec;
      }

      if (Math.abs(e11) < ec) {
        x = e0;
      }
      if (Math.abs(e11) > ec) {
        x = ((-e2) * (-e11 - ec * (1.0 - (e0 / (-e2))))) / (-e11);
      }
      if (Math.abs(e11) > euc) {
        x = FractureMechanicsBasedMaterials.getZero();
      }

    }

    if (e11 == 0.0) {
      x = e0;
    }

    if (Math.abs(x) < FractureMechanicsBasedMaterials.getZero()) {
      x = FractureMechanicsBasedMaterials.getZero();
    }

    return x;
  }

  @Override
  public double getDamage(double e11) {
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double e2 = this.getMaterialValues(FractureMechanicsBasedMaterials.E2).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.LC).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double ec = fc / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    double alpha = this.getMaterialValues(FractureMechanicsBasedMaterials.ALPHA).doubleValue();
    double sp1 = this.getMaterialValues(FractureMechanicsBasedMaterials.SP1).doubleValue();
    double sp2 = (2 * gf / h) / (alpha * ft * et) - ((sp1 - 1 - alpha) / alpha);

    double ep1 = et;
    double ep2 = sp1 * et;
    double euc = ec + fc / e2;
    double eut = sp2 * et;

    double x = 0.0;

    if (e11 > 0.0) {
      if (Math.abs(e11 - et) <= FractureMechanicsBasedMaterials.getZero()) {
        e11 = et;
      }

      if (e11 <= et) {
        x = 0.0;
      }
      if (e11 > et && e11 < ep2) {
        x = 1.0 - (1.0 / e0) * (ft / e11 - ((ft / e11) * (((1 - alpha) * (e11 - ep1)) / (ep1 * (sp1 - 1)))));
      }

      if (e11 > ep2) {
        x = 1.0 - (1.0 / e0) * ((alpha * ft * (sp2 * ep1 - e11)) / (e11 * ep1 * (sp2 - sp1)));
      }

      if (e11 > eut) {
        x = 1.0;
      }
    }

    if (e11 < 0.0) {
      if (Math.abs(-e11 - ec) <= FractureMechanicsBasedMaterials.getZero()) {
        e11 = ec;
      }

      if (Math.abs(e11) < ec) {
        x = 0.0;
      }
      if (Math.abs(e11) > ec) {
        x = 1.0 - (1.0 / e0) * (((-e2) * (-e11 - ec * (1.0 - (e0 / (-e2))))) / (-e11));
      }
      if (Math.abs(e11) > euc) {
        x = 1.0;
      }

    }

    if (e11 == 0.0) {
      x = 0.0;
    }

    return x;
  }

}