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
 * A class representing Popovics e Saenz
 * A class representing FMBMPopovicsSaenzBilinear.
 * @author Livia Ramos
 * @since 11/06/2019
 */
public class PopovicsSaenz extends FractureMechanicsBasedMaterials implements Serializable {

  private static final long serialVersionUID = 1L;
  
  /**
   * Stress factor to the reference point on the following branch.
   */
  public static final String K_REF = "K_REF";
  
  /**
   * Strain factor to the reference point on the following branch.
   */
  public static final String BETHA_REF = "BETHA_REF";
  
  /**
   * Stress constant A.
   */
  public static final String A = "A";
  
  /**
   * Stress constant B.
   */
  public static final String B = "B";
  
  /**
   * Stress constant C.
   */
  public static final String C = "C";
  
  /**
   * Stress constant D.
   */
  public static final String D = "D";
  
  /**
   * Stress constant Ksigma.
   */
  public static final String K_SIGMA = "K_SIGMA";
  
  /**
   * Stress constant Keps.
   */
  public static final String K_EPS = "K_EPS";
  
  /**
   * Stress constant K.
   */
  public static final String K = "K";

  /**
   * Constructs a Popovics & Saenz Bilinear Material
   * bilinear in tension and Popovics e Saenz in compression.
   */
  public PopovicsSaenz() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6, 1));//atualizar
  }

  /**
   * Constructs a Popovics Saenz bilinear Material and sets its keys.
   * @param e0 elastic modulus
   * @param e2 elastic modulus of the second branch (tension)
   * @param fc
   * @param ec
   * @param ft
   * @param ni
   * @param lc
   * @param gf
   * @param bth
   * @param k stress factor of the reference point on the following branch (compression) //new
   * @param betha strain factor of the reference point on the following branch (compression) //new
   */
  public PopovicsSaenz(double e0, double e2, double fc, double ec, double ft, double ni, double lc, double gf, double bth, double kRef, double bethaRef) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(9));
    this.setMaterialValues(FractureMechanicsBasedMaterials.E0, e0);
    this.setMaterialValues(FractureMechanicsBasedMaterials.E2, e2);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_C, fc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_T, ft);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(FractureMechanicsBasedMaterials.H, lc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.GF, gf);
    this.setMaterialValues(FractureMechanicsBasedMaterials.BTH, bth);
    this.setMaterialValues(PopovicsSaenz.K_REF, kRef); //new
    this.setMaterialValues(PopovicsSaenz.BETHA_REF, bethaRef); //new
    //precisa iniciar a,b,c,d?
    this.setMaterialValues(PopovicsSaenz.A, 0.0); //new
    this.setMaterialValues(PopovicsSaenz.B, 0.0); //new
    this.setMaterialValues(PopovicsSaenz.C, 0.0); //new
    this.setMaterialValues(PopovicsSaenz.D, 0.0); //new
    this.setMaterialValues(PopovicsSaenz.K_SIGMA, 1.0 / kRef); //new
    this.setMaterialValues(PopovicsSaenz.K, e0 * ec / fc); //new
    
  }
  
  /*mudei para hashmap ??
  public double getKMonotonic() { 
    double kMonotonic = 0.0;
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    kMonotonic = e0 * ec / fc;
    return kMonotonic;
  }*/
  
  public double getSigmaMonotonic(double eps){ //new 
    double sigma = 0.0;
    
    if (eps <= 0.0){
    
      double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
      double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    
      double auxEps = Math.abs(eps / ec);
    
      double k = this.getMaterialValues(PopovicsSaenz.K).doubleValue();
      double ksigma = this.getMaterialValues(PopovicsSaenz.K_SIGMA).doubleValue();
      double keps = this.getMaterialValues(PopovicsSaenz.K_EPS).doubleValue();
    
      if (auxEps <= 1.0){
        this.setMaterialValues(PopovicsSaenz.A, 0.0);
        this.setMaterialValues(PopovicsSaenz.B, 0.0); 
        this.setMaterialValues(PopovicsSaenz.C, 0.0);
        double auxD = k - 1.0;
        this.setMaterialValues(PopovicsSaenz.D, auxD); 
      } else {
        this.setMaterialValues(PopovicsSaenz.D, 0.0);
        double auxC = k * ((ksigma - 1.0) / (Math.pow(keps - 1.0, 2.0))) - (1.0 / keps);
        this.setMaterialValues(PopovicsSaenz.C, auxC);
        this.setMaterialValues(PopovicsSaenz.A, auxC + k - 2.0);
        this.setMaterialValues(PopovicsSaenz.B, 1.0 - 2.0 * auxC); 
      }
    
      double a = this.getMaterialValues(PopovicsSaenz.A).doubleValue(); 
      double b = this.getMaterialValues(PopovicsSaenz.B).doubleValue(); 
      double c = this.getMaterialValues(PopovicsSaenz.C).doubleValue();
      double d = this.getMaterialValues(PopovicsSaenz.D).doubleValue();
      double r = k / (k - 1.0);
    
      sigma = k * auxEps * fc;
      sigma = sigma / (1 + a * auxEps + b * Math.pow(auxEps, 2.0) + c * Math.pow(auxEps, 3.0) + d * Math.pow(auxEps, r));
      
    } else {
      double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
      double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
      double e2 = this.getMaterialValues(FractureMechanicsBasedMaterials.E2).doubleValue();
      double et = ft / e0;
      if (et <= eps) {
        sigma = e0 * eps;
      } else {
        sigma = ft - e2 * (eps - et); //caso e2 venha acompanhado de sinal, mudar para +  e2 * (eps - et)
      }
    }
    
    return sigma;
  }

  @Override
  protected double getPt(double e11) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
    double eut = et + (2.0 * gf) / (ft * h);
    double x = 0.0;

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }

    if (e11 > 0.0) {

      if (Math.abs(e11 - et) <= FractureMechanicsBasedMaterials.getZero()) {
        e11 = et;
      }

      if (e11 <= ft / e0) {
        x = e0;
      }
      if (e11 > ft / e0) {
        x = -ft / (eut - et);
      }

      if (Math.abs(e11) > eut) {
        x = FractureMechanicsBasedMaterials.getZero();
      }
    }

    if (e11 <= 0.0) {
      x = (fc * kc / ec) * (((-kc * Math.pow((-e11 / ec), kc)) / Math.pow((kc - 1.0 + Math.pow((-e11 / ec), kc)), 2.0)) + 1.0 / (kc - 1.0 + Math.pow((-e11 / ec), kc)));
      if (x == 0.0) {
        x = FractureMechanicsBasedMaterials.getZero();
      }
    }
    return x;
  }

  @Override
  public double getInelasticModulus(double e11) { //derivada do dano
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
    double eut = et + (2.0 * gf) / (ft * h);
    double x = 0.0;

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }

    // Tracao
    if (e11 > 0.0) {
      if (Math.abs(e11 - et) <= FractureMechanicsBasedMaterials.getZero()) {
        e11 = et;
      }
      if (e11 <= et) {
        x = 0.0;
      }
      if (e11 > et) {
        x = (ft * (e11 - eut)) / (e0 * (e11 * e11) * (et - eut)) - ((ft) / (e0 * e11 * (et - eut)));
      }

      if (Math.abs(e11) > eut) {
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

  /*@Override
  protected double getPs(double e11) { //original
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
    double eut = et + (2.0 * gf) / (ft * h);
    double x = 0;

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }

    if (e11 > 0.0) {
      if (e11 < ft / e0) {
        x = e0;
      }
      if (e11 >= ft / e0) {
        x = (ft * (eut - e11)) / (e11 * (eut - et));
      }
      if (Math.abs(e11) > eut) {
        x = FractureMechanicsBasedMaterials.getZero();
      }
    }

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
  }*/
  
  @Override
  protected double getPs(double eps) { //new
    double sigma = this.getSigmaMonotonic(eps);
    double es = sigma / eps;
    return es;
  }

  /*@Override
  public double getDamage(double e11) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
    double eut = et + (2.0 * gf) / (ft * h);
    double x = 0.0;

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }

    // Tracao
    if (e11 > 0.0) {
      if (Math.abs(e11 - et) <= FractureMechanicsBasedMaterials.getZero()) {
        e11 = et;
      }
      if (e11 <= et) {
        x = 0.0;
      }
      if (e11 > et) {
        x = 1.0 - (1.0 / e0) * (ft * (eut - e11)) / (e11 * (eut - et));
      }
      if (Math.abs(e11) > eut) {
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
  }*/
  
  @Override //new
  public double getDamage(double eps) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double es = this.getPs(eps);
    double damage = 1.0 - (es / e0);

    return damage;
  }

}