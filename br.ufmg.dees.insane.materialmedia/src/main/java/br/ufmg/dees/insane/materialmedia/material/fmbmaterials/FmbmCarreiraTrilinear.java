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
 * A class representing Concrete with Trilinear tension law and Carreira compression law.
 * @author Samuel Silva Penna
 * @since 10/09/2019
 */
public class FmbmCarreiraTrilinear extends FractureMechanicsBasedMaterials implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Concrete Trilinear Material in tension and Carreira in compression.
   */
  public FmbmCarreiraTrilinear() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(10));
  }

  /**
   * The Constructor method for this class.
   * @param e0 e0
   * @param ni ni
   * @param fc fc
   * @param ec ec
   * @param ft ft
   * @param ftr1 ftr1
   * @param ftr3 ftr3
   * @param etr1 etr1
   * @param etr3 etr3
   * @param bth bth
   */
  public FmbmCarreiraTrilinear(double e0, double ni, double fc, double ec, double ft, double ftr1, double ftr3, double etr1, double etr3, double bth) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(10));
    this.setMaterialValues(FractureMechanicsBasedMaterials.E0, e0);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_C, fc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);        
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_T, ft);
    this.setMaterialValues(Concrete.F_T_R1, ftr1);
    this.setMaterialValues(Concrete.F_T_R3, ftr3);
    this.setMaterialValues(Concrete.E_T_R1, etr1);
    this.setMaterialValues(Concrete.E_T_R3, etr3);
    this.setMaterialValues(FractureMechanicsBasedMaterials.BTH, bth);
  }

  @Override
  protected double getPt(double e11) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double ftr1 = this.getMaterialValues(Concrete.F_T_R1).doubleValue();
    double ftr3 = this.getMaterialValues(Concrete.F_T_R3).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);  
    double ep1 = this.getMaterialValues(Concrete.E_T_R1).doubleValue();
    double ep2 = this.getMaterialValues(Concrete.E_T_R3).doubleValue();
    
    double eut = ep2;    
    
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();    
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();    
    
    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }
    
    double x = 0.0;

    // Tracao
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

    // Compressao
    if (e11 <= 0.0) {
      x = (fc * kc / ec) * (((-kc * Math.pow((-e11 / ec), kc)) / Math.pow((kc - 1.0 + Math.pow((-e11 / ec), kc)), 2.0)) + 1.0 / (kc - 1.0 + Math.pow((-e11 / ec), kc)));
      if (x == 0.0) {
        x = FractureMechanicsBasedMaterials.getZero();
      }
    }
    return x;
  }

  @Override
  public double getInelasticModulus(double e11) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double ftr1 = this.getMaterialValues(Concrete.F_T_R1).doubleValue();
    double ftr3 = this.getMaterialValues(Concrete.F_T_R3).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);       
    double ep1 = this.getMaterialValues(Concrete.E_T_R1).doubleValue();
    double ep2 = this.getMaterialValues(Concrete.E_T_R3).doubleValue();
    
    double eut = ep2;
      
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }

    double x = 0.0;
    
    double a = (ftr1 - ft) / (ep1 - et);
    double b = (ftr3 - ftr1) / (ep2 - ep1);
    
    // Tracao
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

    // Compressao
    if (e11 < 0.0) {
      x = (fc * (kc * kc) * Math.pow(((-e11) / ec), kc - 1.0)) / (e0 * (ec * ec) * Math.pow(kc - 1.0 + Math.pow((-e11) / ec, kc), 2));
    }

    if (e11 == 0.0) {
      x = 0.0;
    }

    return x;
  }

  @Override
  protected double getPs(double e11) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double ftr1 = this.getMaterialValues(Concrete.F_T_R1).doubleValue();
    double ftr3 = this.getMaterialValues(Concrete.F_T_R3).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double ep1 = this.getMaterialValues(Concrete.E_T_R1).doubleValue();
    double ep2 = this.getMaterialValues(Concrete.E_T_R3).doubleValue();
    
    double eut = ep2;    
        
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }
    
    double x = 0.0;

    double a = (ftr1 - ft) / (ep1 - et);
    double b = (ftr3 - ftr1) / (ep2 - ep1);

    // Tracao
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

    // Compressao
    if (e11 <= 0.0) {
      x = (fc * kc / ec) * (((-kc * Math.pow((-e11 / ec), kc)) / Math.pow((kc - 1.0 + Math.pow((-e11 / ec), kc)), 2.0)) + 1.0 / (kc - 1.0 + Math.pow((-e11 / ec), kc)));
      if (x == 0.0) {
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
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double ftr1 = this.getMaterialValues(Concrete.F_T_R1).doubleValue();
    double ftr3 = this.getMaterialValues(Concrete.F_T_R3).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);  
    double ep1 = this.getMaterialValues(Concrete.E_T_R1).doubleValue();
    double ep2 = this.getMaterialValues(Concrete.E_T_R3).doubleValue();
    
    double eut = ep2;    
       
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }
    
    double x = 0.0;
    
    double a = (ftr1 - ft) / (ep1 - et);
    double b = (ftr3 - ftr1) / (ep2 - ep1);    

    // Tracao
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

    // Compressao
    if (e11 < 0.0) {
      x = 1.0 - (1.0 / (e0 * (-e11))) * ((fc * kc * ((-e11) / ec)) / (kc - 1.0 + Math.pow((-e11) / ec, kc)));
    }

    if (e11 == 0.0) {
      x = 0.0;
    }

    return x;
  }

}