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
 * A class representing Popovics e Saenz
 * A class representing FMBMCarreira.
 * @author Livia Ramos
 * @since 11/06/2019
 */
public class PopovicsSaenz extends FractureMechanicsBasedMaterials implements Serializable {

  private static final long serialVersionUID = 1L;
  
  private double ffi;
  
  private double efi;

  /**
   * Constructs a FMBM Carreira Material. and its shear factor to 1.
   */
  public PopovicsSaenz() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(4, 1));
  }

  /**
   * The Constructor method for this class.
   * @param e0 e0
   * @param ni ni
   * @param fc fc
   * @param ec ec
   * @param ft ft
   * @param et et
   * @param bth bth
   */
  public PopovicsSaenz(double e0, double ni, double fc, double ec) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(4));
    this.setMaterialValues(FractureMechanicsBasedMaterials.E0, e0);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_C, fc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    //this.setMaterialValues(FractureMechanicsBasedMaterials.F_T, ft);
    //this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    this.setMaterialValues(FractureMechanicsBasedMaterials.POISSON, ni);
    this.setFfi(this.getMaterialValues(FractureMechanicsBasedMaterials.F_C) * 0.85);
    this.setEfi(ec); //obter deformanao para 0.85 fc
    //this.setMaterialValues(FractureMechanicsBasedMaterials.BTH, bth);
    
  }

  @Override
  protected double getPt(double e11) {
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double et = this.getMaterialValues(FractureMechanicsBasedMaterials.E_T).doubleValue();

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }

    double kt;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT) == null) {
      kt = 1.0 / (1.0 - (ft / (e0 * et)));
    } else {
      kt = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT).doubleValue();
    }

    double x = 0.0;
    if (e11 > 0.0) {
      x = (ft * kt / et) * (((-kt * Math.pow((e11 / et), kt)) / Math.pow((kt - 1.0 + Math.pow((e11 / et), kt)), 2.0)) + 1.0 / (kt - 1.0 + Math.pow((e11 / et), kt)));
    }
    if (e11 <= 0.0) {
      x = (fc * kc / ec) * (((-kc * Math.pow((-e11 / ec), kc)) / Math.pow((kc - 1.0 + Math.pow((-e11 / ec), kc)), 2.0)) + 1.0 / (kc - 1.0 + Math.pow((-e11 / ec), kc)));
    }

    if (Math.abs(x) < FractureMechanicsBasedMaterials.getZero()) {
      x = FractureMechanicsBasedMaterials.getZero();
    }

    return x;
  }

  @Override
  public double getInelasticModulus(double e11) {
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double et = this.getMaterialValues(FractureMechanicsBasedMaterials.E_T).doubleValue();

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }

    double kt;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT) == null) {
      kt = 1.0 / (1.0 - (ft / (e0 * et)));
    } else {
      kt = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT).doubleValue();
    }

    double x = 0.0;
    // Tracao
    if (e11 > 0.0) {
      x = (ft * (kt * kt) * Math.pow(e11 / et, kt - 1.0)) / (e0 * (et * et) * Math.pow(kt - 1.0 + Math.pow((e11) / et, kt), 2));
    }
    // Compressao
    if (e11 < 0) {
      x = (fc * (kc * kc) * Math.pow(((-e11) / ec), kc - 1.0)) / (e0 * (ec * ec) * Math.pow(kc - 1.0 + Math.pow((-e11) / ec, kc), 2));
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
  protected double getPs(double e11) {
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double et = this.getMaterialValues(FractureMechanicsBasedMaterials.E_T).doubleValue();

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }

    double kt;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT) == null) {
      kt = 1.0 / (1.0 - (ft / (e0 * et)));
    } else {
      kt = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT).doubleValue();
    }

    double x = 0;
    if (e11 > 0) {
      x = ((ft * kt * (e11 / et)) / (kt - 1.0 + Math.pow((e11 / et), kt))) / e11;
    }

    if (e11 == 0) {
      x = e0;
    }

    if (e11 < 0) {
      x = ((fc * kc * (-e11 / ec)) / (kc - 1.0 + Math.pow((-e11 / ec), kc))) / -e11;
    }

    if (Math.abs(x) < FractureMechanicsBasedMaterials.getZero()) {
      x = FractureMechanicsBasedMaterials.getZero();
    }

    return x;
  }

  @Override
  public double getDamage(double e11) {
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double et = this.getMaterialValues(FractureMechanicsBasedMaterials.E_T).doubleValue();

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }

    double kt;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT) == null) {
      kt = 1.0 / (1.0 - (ft / (e0 * et)));
    } else {
      kt = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KT).doubleValue();
    }

    double x = 0;

    // Tension
    if (e11 > 0) {
      x = 1.0 - (1.0 / (e0 * (e11))) * ((ft * kt * (e11 / et)) / (kt - 1.0 + Math.pow(e11 / et, kt)));
    }

    if (e11 == 0) {
      x = 0.0;
    }

    // Compression
    if (e11 < 0.0) {
      x = 1.0 - (1.0 / (e0 * (-e11))) * ((fc * kc * ((-e11) / ec)) / (kc - 1.0 + Math.pow((-e11) / ec, kc)));
    }

    if (Math.abs(e11) < FractureMechanicsBasedMaterials.getZero()) {
      x = 0.0;
    }

    return x;
  }

  public double getFfi() {
    return ffi;
  }

  public void setFfi(double ffi) {
    this.ffi = ffi;
  }

  public double getEfi() {
    return efi;
  }

  public void setEfi(double efi) {
    this.efi = efi;
  }

  
}