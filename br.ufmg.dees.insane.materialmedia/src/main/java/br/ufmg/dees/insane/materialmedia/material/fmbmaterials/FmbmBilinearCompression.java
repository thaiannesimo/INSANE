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
 * A class representing a Bilinear materials behavior in compression.
 * @author Samuel Silva Penna
 * @since 19/06/2019
 */
public class FmbmBilinearCompression extends FractureMechanicsBasedMaterials implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Bilinear materials behavior in compression.
   */
  public FmbmBilinearCompression() {
    String label = FmbmBilinearCompression.class.getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6, 1));
  }

  /**
   * Constructs a Bilinear materials behavior in compression.
   * @param e0 e0
   * @param ni ni
   * @param e2 e2
   * @param fc fc
   */
  public FmbmBilinearCompression(double e0, double ni, double e2, double fc) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(4));
    this.setMaterialValues(FractureMechanicsBasedMaterials.E0, e0);
    this.setMaterialValues(FractureMechanicsBasedMaterials.E2, e2);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_C, fc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.POISSON, ni);
  }

  @Override
  protected double getPt(double eps) {
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double e2 = this.getMaterialValues(FractureMechanicsBasedMaterials.E2).doubleValue();
    double ec = fc / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    double euc = ec + fc / e2;
    double x = 0.0;

    if (eps < 0.0) {
      if (Math.abs(-eps - ec) <= FractureMechanicsBasedMaterials.getZero()) {
        eps = ec;
      }
      if (Math.abs(eps) < ec) {
        x = e0;
      }
      if (Math.abs(eps) > ec) {
        x = -e2;
      }
      if (Math.abs(eps) > euc) {
        x = FractureMechanicsBasedMaterials.getZero();
      }
    }

    if (eps == 0.0) {
      x = e0;
    }

    return x;
  }

  @Override
  public double getInelasticModulus(double eps) {
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double e2 = this.getMaterialValues(FractureMechanicsBasedMaterials.E2).doubleValue();
    double ec = fc / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    double euc = ec + fc / e2;
    double x = 0.0;

    if (eps < 0.0) {
      if (Math.abs(-eps - ec) <= FractureMechanicsBasedMaterials.getZero()) {
        eps = ec;
      }
      if (Math.abs(eps) < ec) {
        x = 0.0;
      }
      if (Math.abs(eps) > ec) {
        x = (e2 / (e0 * (-eps))) - (e2 * ((-eps) + ec * ((e0 / e2) + 1.0))) / (e0 * ((-eps) * (-eps)));
      }
      if (Math.abs(eps) > euc) {
        x = 0.0;
      }
    }

    if (eps == 0.0) {
      x = 0.0;
    }

    return x;
  }

  @Override
  protected double getPs(double eps) {
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double e2 = this.getMaterialValues(FractureMechanicsBasedMaterials.E2).doubleValue();
    double ec = fc / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    double euc = ec + fc / e2;
    double x = 0;

    if (eps < 0.0) {
      if (Math.abs(-eps - ec) <= FractureMechanicsBasedMaterials.getZero()) {
        eps = ec;
      }
      if (Math.abs(eps) < ec) {
        x = e0;
      }
      if (Math.abs(eps) > ec) {
        x = ((-e2) * (-eps - ec * (1.0 - (e0 / (-e2))))) / (-eps);
      }
      if (Math.abs(eps) > euc) {
        x = FractureMechanicsBasedMaterials.getZero();
      }
    }

    if (eps == 0.0) {
      x = e0;
    }

    if (Math.abs(x) < FractureMechanicsBasedMaterials.getZero()) {
      x = FractureMechanicsBasedMaterials.getZero();
    }

    return x;
  }

  @Override
  public double getDamage(double eps) {
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double e2 = this.getMaterialValues(FractureMechanicsBasedMaterials.E2).doubleValue();
    double ec = fc / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    double euc = ec + fc / e2;
    double x = 0;

    if (eps < 0.0) {
      if (Math.abs(-eps - ec) <= FractureMechanicsBasedMaterials.getZero()) {
        eps = ec;
      }
      if (Math.abs(eps) < ec) {
        x = 0.0;
      }
      if (Math.abs(eps) > ec) {
        x = 1.0 - (1.0 / e0) * ((-e2) * (-eps - ec * (1.0 - (e0 / (-e2))))) / (-eps);
      }
      if (Math.abs(eps) > euc) {
        x = 1.0;
      }
    }

    if (eps == 0.0) {
      x = 0.0;
    }

    return x;
  }

}