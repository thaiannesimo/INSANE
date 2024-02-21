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
 * A class representing a material in tension according with Boone and Ingraffea tension law. 
 * @author Samuel Silva Penna
 * @since 19/06/2019
 */
public class FmbmIngraffea extends FractureMechanicsBasedMaterials implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Ingraffea material in tension.
   */
  public FmbmIngraffea() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6, 1));
  }

  /**
   * The Constructor method for this class.
   * @param e0 e0
   * @param ni ni
   * @param ft ft
   * @param h h
   * @param gf gf
   * @param bth bth
   */
  public FmbmIngraffea(double e0, double ni, double ft, double h, double gf, double bth) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6));
    this.setMaterialValues(FractureMechanicsBasedMaterials.E0, e0);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_T, ft);
    this.setMaterialValues(FractureMechanicsBasedMaterials.LC, h);
    this.setMaterialValues(FractureMechanicsBasedMaterials.GF, gf);
    this.setMaterialValues(FractureMechanicsBasedMaterials.BTH, bth);
  }

  @Override
  protected double getPt(double eps) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.LC).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double k = (h * ft) / gf;
    double x = 0.0;

    if (eps > 0.0) {
      if (Math.abs(eps - et) <= FractureMechanicsBasedMaterials.getZero()) {
        eps = et;
      }
      if (eps < ft / e0) {
        x = e0;
      }
      if (eps >= ft / e0) {
        x = -k * ft * Math.exp(-k * (eps - et));
      }
    }

    if (Math.abs(x) < FractureMechanicsBasedMaterials.getZero()) {
      x = FractureMechanicsBasedMaterials.getZero();
    }

    return x;
  }

  @Override
  public double getInelasticModulus(double eps) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.LC).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double k = (h * ft) / gf;
    double x = 0.0;

    if (eps > 0.0) {
      if (Math.abs(eps - et) <= FractureMechanicsBasedMaterials.getZero()) {
        eps = et;
      }
      if (eps < ft / e0) {
        x = 0.0;
      }
      if (eps >= ft / e0) {
        x = (ft * Math.exp(-k * (eps - et))) / (e0 * (eps * eps)) + ((k * ft * Math.exp(-k * (eps - et))) / (e0 * eps));
      }
    }

    if (eps == 0.0) {
      x = 0.0;
    }

    return x;
  }

  @Override
  protected double getPs(double eps) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.LC).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double k = (h * ft) / gf;
    double x = 0;

    if (eps > 0.0) {
      if (eps < ft / e0) {
        x = e0;
      }
      if (eps >= ft / e0) {
        x = (ft * Math.exp(-k * (eps - et))) / eps;
      }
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
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.LC).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double k = (h * ft) / gf;
    double x = 0.0;

    if (eps > 0.0) {
      if (eps < ft / e0) {
        x = 0.0;
      }
      if (eps >= ft / e0) {
        x = 1.0 - ((1.0 / (e0 * eps)) * (ft * Math.exp(-k * (eps - et))));
      }
    }

    if (eps == 0.0) {
      x = 0.0;
    }

    return x;
  }

}