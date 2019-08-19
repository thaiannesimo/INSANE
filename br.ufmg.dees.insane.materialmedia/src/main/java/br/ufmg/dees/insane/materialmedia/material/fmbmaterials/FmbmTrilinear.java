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

import br.ufmg.dees.insane.materialmedia.material.Concrete;
import br.ufmg.dees.insane.materialmedia.material.Material;

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class representing Fracture Mechanics Based Material Bilinear in compression and trilinear in tension.
 * @author Samuel Silva Penna, Tatiana Ribeiro.
 * @since 13/04/2009
 */
public class FmbmTrilinear extends FractureMechanicsBasedMaterials implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Concrete bilinear Material.
   */
  public FmbmTrilinear() {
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
   * @param ftr1 ftr1
   * @param ftr3 ftr3
   * @param lcs lcs
   * @param bth bth
   */
  public FmbmTrilinear(double e0, double ni, double e2, double fc, double ft, double ftr1, double ftr3, double lcs, double bth) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(9));
    this.setMaterialValues(FractureMechanicsBasedMaterials.E0, e0);
    this.setMaterialValues(FractureMechanicsBasedMaterials.E2, e2);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_C, fc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_T, ft);
    this.setMaterialValues(Concrete.F_T_R1, ftr1);
    this.setMaterialValues(Concrete.F_T_R3, ftr3);
    this.setMaterialValues(Concrete.L_C_S, lcs);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(FractureMechanicsBasedMaterials.BTH, bth);
  }

  @Override
  protected double getPt(double e11) {
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double e2 = this.getMaterialValues(FractureMechanicsBasedMaterials.E2).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double ftr1 = this.getMaterialValues(Concrete.F_T_R1).doubleValue();
    double ftr3 = this.getMaterialValues(Concrete.F_T_R3).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double ec = fc / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    double lcs = this.getMaterialValues(Concrete.L_C_S).doubleValue();

    double ep1 = (0.1 + 1000.0 * (ft / e0)) / 1000.0;
    double ep2 = (2.5 / lcs) / 1000.0;
    double euc = ec + fc / e2;
    double eut = ep2;

    double x = 0.0;

    if (e11 > 0.0) {
      if (Math.abs(e11 - et) <= FractureMechanicsBasedMaterials.getZero()) {
        e11 = et;
      }

      if (e11 <= et) {
        x = e0;
      }
      if (e11 > et && e11 < ep1) {
        x = -(ft - ftr1) / (ep1 - et);
      }

      if (e11 > ep1) {
        x = -(ftr1 - ftr3) / (ep2 - ep1);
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
    double ftr1 = this.getMaterialValues(Concrete.F_T_R1).doubleValue();
    double ftr3 = this.getMaterialValues(Concrete.F_T_R3).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double ec = fc / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    double lcs = this.getMaterialValues(Concrete.L_C_S).doubleValue();

    double ep1 = (0.1 + 1000.0 * (ft / e0)) / 1000.0;
    double ep2 = (2.5 / lcs) / 1000.0;
    double euc = ec + fc / e2;
    double eut = ep2;

    double x = 0.0;

    double a = (ftr1 - ft) / (ep1 - et);
    double b = (ftr3 - ftr1) / (ep2 - ep1);

    if (e11 > 0.0) {
      if (Math.abs(e11 - et) <= FractureMechanicsBasedMaterials.getZero()) {
        e11 = et;
      }

      if (e11 <= et) {
        x = 0.0;
      }
      if (e11 > et && e11 < ep1) {
        x = (1.0 / e0) * ((ft - et * a) / (e11 * e11));
      }

      if (e11 > ep1) {
        x = (1.0 / e0) * ((ftr1 - ep1 * b) / (e11 * e11));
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
    double ftr1 = this.getMaterialValues(Concrete.F_T_R1).doubleValue();
    double ftr3 = this.getMaterialValues(Concrete.F_T_R3).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double ec = fc / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    double lcs = this.getMaterialValues(Concrete.L_C_S).doubleValue();

    double ep1 = (0.1 + 1000.0 * (ft / e0)) / 1000.0;
    double ep2 = (2.5 / lcs) / 1000.0;
    double euc = ec + fc / e2;
    double eut = ep2;

    double x = 0.0;

    double a = (ftr1 - ft) / (ep1 - et);
    double b = (ftr3 - ftr1) / (ep2 - ep1);

    if (e11 > 0.0) {
      if (Math.abs(e11 - et) <= FractureMechanicsBasedMaterials.getZero()) {
        e11 = et;
      }

      if (e11 <= et) {
        x = e0;
      }
      if (e11 > et && e11 < ep1) {
        x = a + (ft - et * a) / e11;
      }

      if (e11 > ep1) {
        x = b + (ftr1 - ep1 * b) / e11;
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
    double ftr1 = this.getMaterialValues(Concrete.F_T_R1).doubleValue();
    double ftr3 = this.getMaterialValues(Concrete.F_T_R3).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double ec = fc / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    double lcs = this.getMaterialValues(Concrete.L_C_S).doubleValue();

    double ep1 = (0.1 + 1000.0 * (ft / e0)) / 1000.0;
    double ep2 = (2.5 / lcs) / 1000.0;
    double euc = ec + fc / e2;
    double eut = ep2;

    double x = 0.0;

    double a = (ftr1 - ft) / (ep1 - et);
    double b = (ftr3 - ftr1) / (ep2 - ep1);

    if (e11 > 0.0) {
      if (Math.abs(e11 - et) <= FractureMechanicsBasedMaterials.getZero()) {
        e11 = et;
      }

      if (e11 <= et) {
        x = 0.0;
      }
      if (e11 > et && e11 < ep1) {
        x = 1.0 - (1.0 / e0) * (a + (ft - et * a) / e11);
      }

      if (e11 > ep1) {
        x = 1.0 - (1.0 / e0) * (b + (ftr1 - ep1 * b) / e11);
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
      x = e0;
    }

    return x;
  }

}