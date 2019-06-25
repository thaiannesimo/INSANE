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

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class representing a material Carreira in tension.
 * @author Samuel silva Penna
 * @since 19/06/2019
 */
public class FmbmCarreiraTension extends FractureMechanicsBasedMaterials implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a FMBM Carreira Material.
   */
  public FmbmCarreiraTension() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(5));
  }

  /**
   * The Constructor method for this class.
   * @param e0 e0
   * @param ni ni
   * @param ft ft
   * @param et et
   * @param bth bth
   */
  public FmbmCarreiraTension(double e0, double ni, double ft, double et, double bth) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(5));
    this.setMaterialValues(FractureMechanicsBasedMaterials.E0, e0);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_T, ft);
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    this.setMaterialValues(FractureMechanicsBasedMaterials.POISSON, ni);
    this.setMaterialValues(FractureMechanicsBasedMaterials.BTH, bth);
  }

  @Override
  protected double getPt(double eps) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double et = this.getMaterialValues(FractureMechanicsBasedMaterials.E_T).doubleValue();

    double kt;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT) == null) {
      kt = 1.0 / (1.0 - (ft / (e0 * et)));
    } else {
      kt = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT).doubleValue();
    }

    double x = 0.0;
    if (eps > 0.0) {
      x = (ft * kt / et) * (((-kt * Math.pow((eps / et), kt)) / Math.pow((kt - 1.0 + Math.pow((eps / et), kt)), 2.0)) + 1.0 / (kt - 1.0 + Math.pow((eps / et), kt)));
    }

    if (Math.abs(x) < FractureMechanicsBasedMaterials.getZero()) {
      x = FractureMechanicsBasedMaterials.getZero();
    }

    return x;
  }

  @Override
  public double getInelasticModulus(double e11) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double et = this.getMaterialValues(FractureMechanicsBasedMaterials.E_T).doubleValue();

    double kt;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT) == null) {
      kt = 1.0 / (1.0 - (ft / (e0 * et)));
    } else {
      kt = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT).doubleValue();
    }

    double x = 0.0;
    if (e11 > 0.0) {
      x = (ft * (kt * kt) * Math.pow(e11 / et, kt - 1.0)) / (e0 * (et * et) * Math.pow(kt - 1.0 + Math.pow((e11) / et, kt), 2));
    }

    if (Math.abs(e11) < FractureMechanicsBasedMaterials.getZero()) {
      x = 0.0;
    }

    if (Math.abs(x) < FractureMechanicsBasedMaterials.getZero()) {
      x = FractureMechanicsBasedMaterials.getZero();
    }

    return x;
  }

  @Override
  protected double getPs(double eps) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double et = this.getMaterialValues(FractureMechanicsBasedMaterials.E_T).doubleValue();

    double kt;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT) == null) {
      kt = 1.0 / (1.0 - (ft / (e0 * et)));
    } else {
      kt = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT).doubleValue();
    }

    double x = 0;
    if (eps > 0) {
      x = ((ft * kt * (eps / et)) / (kt - 1.0 + Math.pow((eps / et), kt))) / eps;
    }

    if (eps == 0) {
      x = e0;
    }

    if (Math.abs(x) < FractureMechanicsBasedMaterials.getZero()) {
      x = FractureMechanicsBasedMaterials.getZero();
    }

    return x;
  }

  @Override
  public double getDamage(double eps) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double et = this.getMaterialValues(FractureMechanicsBasedMaterials.E_T).doubleValue();

    double kt;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT) == null) {
      kt = 1.0 / (1.0 - (ft / (e0 * et)));
    } else {
      kt = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT).doubleValue();
    }

    double x = 0;
    if (eps > 0) {
      x = 1.0 - (1.0 / (e0 * (eps))) * ((ft * kt * (eps / et)) / (kt - 1.0 + Math.pow(eps / et, kt)));
    }

    if (eps == 0) {
      x = 0.0;
    }

    if (Math.abs(eps) < FractureMechanicsBasedMaterials.getZero()) {
      x = 0.0;
    }

    return x;
  }

}