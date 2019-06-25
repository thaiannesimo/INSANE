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
 * A class representing a material Carreira in compression.
 * @author Samuel silva Penna
 * @since 19/06/2019
 */
public class FmbmCarreiraCompression extends FractureMechanicsBasedMaterials implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a FMBM Carreira Material.
   */
  public FmbmCarreiraCompression() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(4));
  }

  /**
   * The Constructor method for this class.
   * @param e0 e0
   * @param ni ni
   * @param fc fc
   * @param ec ec
   * @param bth bth
   */
  public FmbmCarreiraCompression(double e0, double ni, double fc, double ec) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(4));
    this.setMaterialValues(FractureMechanicsBasedMaterials.E0, e0);
    this.setMaterialValues(FractureMechanicsBasedMaterials.POISSON, ni);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_C, fc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
  }

  @Override
  protected double getPt(double eps) {
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }

    double x = 0.0;
    if (eps <= 0.0) {
      x = (fc * kc / ec) * (((-kc * Math.pow((-eps / ec), kc)) / Math.pow((kc - 1.0 + Math.pow((-eps / ec), kc)), 2.0)) + 1.0 / (kc - 1.0 + Math.pow((-eps / ec), kc)));
    }

    if (Math.abs(x) < FractureMechanicsBasedMaterials.getZero()) {
      x = FractureMechanicsBasedMaterials.getZero();
    }

    return x;
  }

  @Override
  public double getInelasticModulus(double eps) {
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }

    double x = 0.0;
    if (eps < 0) {
      x = (fc * (kc * kc) * Math.pow(((-eps) / ec), kc - 1.0)) / (e0 * (ec * ec) * Math.pow(kc - 1.0 + Math.pow((-eps) / ec, kc), 2));
    }

    if (Math.abs(eps) < FractureMechanicsBasedMaterials.getZero()) {
      x = 0.0;
    }

    if (Math.abs(x) < FractureMechanicsBasedMaterials.getZero()) {
      x = FractureMechanicsBasedMaterials.getZero();
    }

    return x;
  }

  @Override
  protected double getPs(double eps) {
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }

    double x = 0;

    if (eps == 0) {
      x = e0;
    }

    if (eps < 0) {
      x = ((fc * kc * (-eps / ec)) / (kc - 1.0 + Math.pow((-eps / ec), kc))) / -eps;
    }

    if (Math.abs(x) < FractureMechanicsBasedMaterials.getZero()) {
      x = FractureMechanicsBasedMaterials.getZero();
    }

    return x;
  }

  @Override
  public double getDamage(double eps) {
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }

    double x = 0;
    if (eps == 0) {
      x = 0.0;
    }
    if (eps < 0.0) {
      x = 1.0 - (1.0 / (e0 * (-eps))) * ((fc * kc * ((-eps) / ec)) / (kc - 1.0 + Math.pow((-eps) / ec, kc)));
    }

    if (Math.abs(eps) < FractureMechanicsBasedMaterials.getZero()) {
      x = 0.0;
    }

    return x;
  }

}