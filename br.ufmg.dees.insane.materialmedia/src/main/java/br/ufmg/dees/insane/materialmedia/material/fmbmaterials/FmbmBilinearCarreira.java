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
 * A class representing Concrete with Carreira tension law and Bilinear compression law.
 * @author Samuel Silva Penna
 * @since 12/06/2008
 */
public class FmbmBilinearCarreira extends FractureMechanicsBasedMaterials implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Concrete bilinear Material in compression and Carreira material in tension.
   */
  public FmbmBilinearCarreira() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(8, 1));
  }

  /**
   * The Constructor method for this class.
   * @param e0 e0
   * @param ni ni
   * @param e2 e2
   * @param fc fc
   * @param ft ft
   * @param et et
   * @param bth bth
   */
  public FmbmBilinearCarreira(double e0, double ni, double e2, double fc, double ft, double et, double bth) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(7));
    this.setMaterialValues(FractureMechanicsBasedMaterials.E0, e0);
    this.setMaterialValues(FractureMechanicsBasedMaterials.E2, e2);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_C, fc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_T, ft);
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    this.setMaterialValues(FractureMechanicsBasedMaterials.BTH, bth);
    this.setMaterialValues(Material.POISSON, ni);
  }

  @Override
  protected double getPt(double e11) {
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double e2 = this.getMaterialValues(FractureMechanicsBasedMaterials.E2).doubleValue();
    double et = this.getMaterialValues(FractureMechanicsBasedMaterials.E_T).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double ec = fc / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    double euc = ec + fc / e2;
    double x = 0.0;

    double kt;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT) == null) {
      kt = 1.0 / (1.0 - (ft / (e0 * et)));
    } else {
      kt = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT).doubleValue();
    }

    if (e11 > 0.0) {
      x = (ft * kt / et) * (((-kt * Math.pow((e11 / et), kt)) / Math.pow((kt - 1.0 + Math.pow((e11 / et), kt)), 2.0)) + 1.0 / (kt - 1.0 + Math.pow((e11 / et), kt)));
    }

    if (e11 <= 0) {

      if (Math.abs(-e11 - ec) <= FractureMechanicsBasedMaterials.getZero()) {
        e11 = ec;
      }

      if (Math.abs(e11) <= ec) {
        x = e0;
      }
      if (Math.abs(e11) > ec) {
        x = -e2;
      }
      if (Math.abs(e11) > euc) {
        x = FractureMechanicsBasedMaterials.getZero();
      }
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
    double et = this.getMaterialValues(FractureMechanicsBasedMaterials.E_T).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double ec = fc / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    double euc = ec + fc / e2;
    double x = 0.0;

    double kt;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT) == null) {
      kt = 1.0 / (1.0 - (ft / (e0 * et)));
    } else {
      kt = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT).doubleValue();
    }

    if (e11 > 0.0) {
      x = (ft * (kt * kt) * Math.pow(e11 / et, kt - 1.0)) / (e0 * (et * et) * Math.pow(kt - 1.0 + Math.pow((e11) / et, kt), 2));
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
    double et = this.getMaterialValues(FractureMechanicsBasedMaterials.E_T).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double ec = fc / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    double euc = ec + fc / e2;
    double x = 0.0;

    double kt;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT) == null) {
      kt = 1.0 / (1.0 - (ft / (e0 * et)));
    } else {
      kt = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT).doubleValue();
    }

    if (e11 > 0) {
      x = ((ft * kt * (e11 / et)) / (kt - 1.0 + Math.pow((e11 / et), kt))) / e11;
    }

    if (e11 <= 0) {
      if (Math.abs(e11) <= ec) {
        x = e0;
      }
      if (Math.abs(e11) > ec) {
        x = -e2;
      }

      if (Math.abs(e11) > euc) {
        x = FractureMechanicsBasedMaterials.getZero();
      }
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
    double et = this.getMaterialValues(FractureMechanicsBasedMaterials.E_T).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double ec = fc / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    double euc = ec + fc / e2;
    double x = 0.0;

    double kt;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT) == null) {
      kt = 1.0 / (1.0 - (ft / (e0 * et)));
    } else {
      kt = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT).doubleValue();
    }

    // Tension
    if (e11 > 0) {
      x = 1.0 - (1.0 / (e0 * (e11))) * ((ft * kt * (e11 / et)) / (kt - 1.0 + Math.pow(e11 / et, kt)));
    }

    if (e11 == 0) {
      x = 0.0;
    }

    // Compression
    if (e11 < 0.0) {
      if (Math.abs(-e11 - ec) <= FractureMechanicsBasedMaterials.getZero()) {
        e11 = ec;
      }
      if (Math.abs(e11) < ec) {
        x = 0.0;
      }
      if (Math.abs(e11) > ec) {
        x = 1.0 - (1.0 / e0) * ((-e2) * (-e11 - ec * (1.0 - (e0 / (-e2))))) / (-e11);
      }
      if (Math.abs(e11) > euc) {
        x = 1.0;
      }
    }

    return x;
  }

}