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
 * A class representing Fracture Mechanics Based Material Bilinear.
 * @author Samuel Silva Penna
 * @since 12/06/2008
 */
public class FmbmBilinear extends FractureMechanicsBasedMaterials implements Serializable {

  private static final long serialVersionUID = 1L;
  
  private FmbmBilinearTension tensionLaw;
  private FmbmBilinearCompression compressionLaw;

  /**
   * Constructs a Concrete bilinear Material.
   */
  public FmbmBilinear() {
    String label = FmbmBilinear.class.getSimpleName();
    this.setLabel(label);
    tensionLaw = new FmbmBilinearTension();
    compressionLaw = new FmbmBilinearCompression();
    this.setMaterialValues(new HashMap<String, Double>(8));
  }

  /**
   * Constructs a Concrete bilinear Material and sets its keys.
   * @param e0 e0
   * @param e2 e2
   * @param fc fc
   * @param ft ft
   * @param ni ni
   * @param lc lc
   * @param gf gf
   * @param bth bth
   */
  public FmbmBilinear(double e0, double ni, double e2, double fc, double ft, double lc, double gf, double bth) {
    String label = FmbmBilinear.class.getSimpleName();
    this.setLabel(label);
    tensionLaw = new FmbmBilinearTension(e0, ni, ft, lc, gf, bth);
    compressionLaw = new FmbmBilinearCompression(e0, ni, e2, fc);
    this.setMaterialValues(new HashMap<String, Double>(8));
    this.setMaterialValues(FractureMechanicsBasedMaterials.E0, e0);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(FractureMechanicsBasedMaterials.LC, lc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.GF, gf);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_C, fc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_T, ft);
    this.setMaterialValues(FractureMechanicsBasedMaterials.E2, e2);
    this.setMaterialValues(FractureMechanicsBasedMaterials.BTH, bth);
  }

  /**
   * Sets MaterialValues.
   * 
   * @param materialValues the materialValues to set
   */
  public void setMaterialValues(HashMap<String, Double> materialValues) {
    super.setMaterialValues(materialValues);
    tensionLaw.setMaterialValues(materialValues);
    compressionLaw.setMaterialValues(materialValues);
  }

  @Override
  protected double getPt(double eps) {
    double x = 0.0;
    if (eps > 0.0) {
      x = tensionLaw.getPt(eps);
    }
    if (eps < 0.0) {
      x = compressionLaw.getPt(eps);
    }
    return x;
  }

  @Override
  public double getInelasticModulus(double eps) {
    double x = 0.0;
    if (eps > 0.0) {
      x = tensionLaw.getInelasticModulus(eps);
    }
    if (eps < 0.0) {
      x = compressionLaw.getInelasticModulus(eps);
    }
    return x;
  }

  @Override
  protected double getPs(double eps) {
    double x = 0.0;
    if (eps > 0.0) {
      x = tensionLaw.getPs(eps);
    }
    if (eps < 0.0) {
      x = compressionLaw.getPs(eps);
    }
    return x;
  }

  @Override
  public double getDamage(double eps) {
    double x = 0.0;
    if (eps > 0.0) {
      x = tensionLaw.getDamage(eps);
    }
    if (eps < 0.0) {
      x = compressionLaw.getDamage(eps);
    }
    return x;
  }

}