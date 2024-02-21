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
 * A class representing FMBMCarreira.
 * @author Samuel silva Penna
 * @since 21/11/2012
 */
public class FmbmShearMaterial extends FractureMechanicsBasedMaterials implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a FMBM Carreira Material. and its shear factor to 1.
   */
  public FmbmShearMaterial() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6, 1));
  }

  /**
   * The Constructor method for this class.
   * @param e0 e0
   * @param ni ni
   * @param d02 d0II
   * @param tu tu
   * @param gfs gfs
   * @param lc lc
   * @param bth bth
   * @param fc fc
   * @param ft ft
   */
  public FmbmShearMaterial(double e0, double ni, double d02, double tu, double gfs, double lc, double bth, double fc, double ft) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(9));
    this.setMaterialValues(FractureMechanicsBasedMaterials.E0, e0);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(FractureMechanicsBasedMaterials.D_0_II, d02);
    this.setMaterialValues(FractureMechanicsBasedMaterials.T_U, tu);
    this.setMaterialValues(FractureMechanicsBasedMaterials.GF_S, gfs);
    this.setMaterialValues(FractureMechanicsBasedMaterials.LC, lc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.BTH, bth);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_C, fc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_T, ft);
  }

  @Override
  protected double getPt(double e11) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double tauMax = this.getMaterialValues(FractureMechanicsBasedMaterials.T_U).doubleValue();
    double gsf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF_S).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.LC).doubleValue();
    double gammaL = tauMax / e0;
    double gammaUt = gammaL + (2.0 * gsf) / (tauMax * h);
    double x = 0.0;

    e11 = Math.abs(e11);

    if (Math.abs(e11 - gammaL) <= FractureMechanicsBasedMaterials.getZero()) {
      e11 = gammaL;
    }
    if (e11 <= gammaL) {
      x = e0;
    }
    if (e11 > gammaL) {
      x = -tauMax / (gammaUt - gammaL);
    }

    if (Math.abs(e11) > gammaUt) {
      x = FractureMechanicsBasedMaterials.getZero();
    }

    if (e11 == 0.0) {
      x = e0;
    }

    return x;
  }

  @Override
  public double getInelasticModulus(double e11) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double tauMax = this.getMaterialValues(FractureMechanicsBasedMaterials.T_U).doubleValue();
    double gsf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF_S).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.LC).doubleValue();
    double gammaL = tauMax / e0;
    double gammaUt = gammaL + (2.0 * gsf) / (tauMax * h);
    double x = 0.0;

    e11 = Math.abs(e11);

    if (Math.abs(e11 - gammaL) <= FractureMechanicsBasedMaterials.getZero()) {
      e11 = gammaL;
    }
    if (e11 <= gammaL) {
      x = 0.0;
    }
    if (e11 > gammaL) {
      x = (tauMax * (e11 - gammaUt)) / (e0 * (e11 * e11) * (gammaL - gammaUt)) - ((tauMax) / (e0 * e11 * (gammaL - gammaUt)));
    }

    if (Math.abs(e11) > gammaUt) {
      x = 0.0;
    }

    if (e11 == 0.0) {
      x = 0.0;
    }

    return x;
  }

  @Override
  protected double getPs(double e11) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double tauMax = this.getMaterialValues(FractureMechanicsBasedMaterials.T_U).doubleValue();
    double gsf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF_S).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.LC).doubleValue();
    double gammaL = tauMax / e0;
    double gammaUt = gammaL + (2.0 * gsf) / (tauMax * h);
    double x = 0.0;

    e11 = Math.abs(e11);

    if (Math.abs(e11 - gammaL) <= FractureMechanicsBasedMaterials.getZero()) {
      e11 = gammaL;
    }
    if (e11 <= gammaL) {
      x = e0;
    }
    if (e11 > gammaL) {
      x = (tauMax * (gammaUt - e11)) / (e11 * (gammaUt - gammaL));
    }
    if (Math.abs(e11) > gammaUt) {
      x = FractureMechanicsBasedMaterials.getZero();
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
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double tauMax = this.getMaterialValues(FractureMechanicsBasedMaterials.T_U).doubleValue();
    double gsf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF_S).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.LC).doubleValue();
    double gammaL = tauMax / e0;
    double gammaUt = gammaL + (2.0 * gsf) / (tauMax * h);
    double x = 0.0;

    e11 = Math.abs(e11);

    if (Math.abs(e11 - gammaL) <= FractureMechanicsBasedMaterials.getZero()) {
      e11 = gammaL;
    }
    if (e11 <= gammaL) {
      x = 0.0;
    }
    if (e11 > gammaL) {
      x = 1.0 - (1.0 / e0) * (tauMax * (gammaUt - e11)) / (e11 * (gammaUt - gammaL));
    }
    if (Math.abs(e11) > gammaUt) {
      x = 1.0;
    }

    if (e11 == 0.0) {
      x = 0.0;
    }

    return x;
  }

}