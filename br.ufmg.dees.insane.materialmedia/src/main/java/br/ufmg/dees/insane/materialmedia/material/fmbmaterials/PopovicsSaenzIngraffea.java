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
public class PopovicsSaenzIngraffea extends FractureMechanicsBasedMaterials implements Serializable {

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
   * Stress constant R.
   */
  public static final String R = "R";
  
  /**
   * Constructs a Popovics & Saenz Bilinear Material
   * bilinear in tension and Popovics e Saenz in compression.
   */
  public PopovicsSaenzIngraffea() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6, 1));//atualizar
  }

  /**
   * Constructs a Popovics Saenz bilinear Material and sets its keys.
   * @param e0 elastic modulus
   * @param e2 elastic modulus of the second branch (tension)
   * @param fc fc
   * @param ec ec
   * @param ft ft
   * @param ni ni
   * @param lc lc
   * @param gf gf
   * @param bth bth
   * @param kRef stress factor of the reference point on the following branch (compression) //new
   * @param bethaRef strain factor of the reference point on the following branch (compression) //new
   */
  public PopovicsSaenzIngraffea(double e0, double e2, double fc, double ec, double ft, double ni, double lc, double gf, double bth, double kRef, double bethaRef) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(9));
    this.setMaterialValues(FractureMechanicsBasedMaterials.E0, e0);
    this.setMaterialValues(FractureMechanicsBasedMaterials.E2, e2);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_C, fc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_T, ft);
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, ft / e0);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(FractureMechanicsBasedMaterials.H, lc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.GF, gf);
    this.setMaterialValues(FractureMechanicsBasedMaterials.BTH, bth);
    this.setMaterialValues(PopovicsSaenzIngraffea.K_REF, kRef); //new
    this.setMaterialValues(PopovicsSaenzIngraffea.BETHA_REF, bethaRef); //new
        
  }
  
  /** Method to obtain the stress on a monotonic curve.
   * @param eps the uniaxial strain
   * @return sigma the uniaxial stress
   */
  public double getSigmaMonotonic(double eps) { //new 
    double sigma = 0.0;
    
    if (eps <= 0.0) {
    
      double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
      double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
      double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
      double kRef = this.getMaterialValues(PopovicsSaenzIngraffea.K_REF).doubleValue();
      double bethaRef = this.getMaterialValues(PopovicsSaenzIngraffea.BETHA_REF).doubleValue();
      double kSigma = 1 / kRef;
      double kEps = bethaRef;
      double k = e0 * ec / fc;
      double a = 0.0;
      double b = 0.0;
      double c = 0.0;
      double d = 0.0;
          
      double auxEps = Math.abs(eps / ec);
    
      if (auxEps <= 1.0) {
        d = k - 1.0;
      } else {
        c = k * ((kSigma - 1.0) / (Math.pow(kEps - 1.0, 2.0))) - (1.0 / kEps);
        b = 1.0 - 2.0 * c;
        a = c + k - 2.0;
      }    
           
      double r;
      if (this.getMaterialValues().get(PopovicsSaenzIngraffea.R) == null) {
        r = k / (k - 1.0);
      } else {
        r = this.getMaterialValues().get(PopovicsSaenzIngraffea.R).doubleValue();
      }
    
      sigma = k * auxEps * fc;
      sigma = sigma / (1 + a * auxEps + b * Math.pow(auxEps, 2.0) + c * Math.pow(auxEps, 3.0) + d * Math.pow(auxEps, r));
      sigma = -1.0 * sigma;
      
    } else {
      double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
      double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
      double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
      double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
      double et = ft / e0;
      double eut = et + (2.0 * gf) / (ft * h);
      if (et <= eps) {
        sigma = e0 * eps;
      } else {
        sigma = (ft * (eut - eps)) / (eut - et); 
      }
    }
    
    return sigma;
  }
  
  @Override
  protected double getPt(double eps) { //new
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double kRef = this.getMaterialValues(PopovicsSaenzIngraffea.K_REF).doubleValue();
    double bethaRef = this.getMaterialValues(PopovicsSaenzIngraffea.BETHA_REF).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
    double kSigma = 1 / kRef;
    double kEps = bethaRef;
    double k = e0 * ec / fc;
    double a = 0.0;
    double b = 0.0;
    double c = 0.0;
    double d = 0.0;    
    double eut = et + (2.0 * gf) / (ft * h);
    double pt = 0.0;
     
    double r;
    if (this.getMaterialValues().get(PopovicsSaenzIngraffea.R) == null) {
      r = k / (k - 1.0);
    } else {
      r = this.getMaterialValues().get(PopovicsSaenzIngraffea.R).doubleValue();
    }

    //tension
    if (eps > 0.0) {
      if (Math.abs(eps - et) <= FractureMechanicsBasedMaterials.getZero()) {
        eps = et;
      }
      if (eps <= et) {
        pt = e0;
      }
      if (eps > et) {
        pt = -ft / (eut - et);
      }

      if (Math.abs(eps) > eut) {
        pt = FractureMechanicsBasedMaterials.getZero();
      }
    }

    //compression
    if (eps <= 0.0) {
      double auxEps = Math.abs(eps / ec);
      
      if (auxEps <= 1.0) {
        d = k - 1.0;
      } else {
        c = k * ((kSigma - 1.0) / (Math.pow(kEps - 1.0, 2.0))) - (1.0 / kEps);
        b = 1.0 - 2.0 * c;
        a = c + k - 2.0;
      }
      
      double auxDenominator = d * Math.pow(auxEps, r) + b * Math.pow(auxEps, 2.0) + c * Math.pow(auxEps, 3.0) + a * auxEps + 1.0;
      double auxNumerator = a * auxEps + 3.0 * c * Math.pow(auxEps, 3.0) + 2.0 * b * Math.pow(auxEps, 2) + d * r * Math.pow(auxEps, r);
      auxNumerator = fc * k * auxNumerator;
      pt = ((k * fc) / (ec * auxDenominator)) - (auxNumerator / (ec * Math.pow(auxDenominator, 2.0)));
      
      if (pt == 0.0) {
        pt = FractureMechanicsBasedMaterials.getZero();
      }
    }
    return pt;
  }

  /*@Override
  protected double getPt(double e11) {// original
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
        e11 = et; // nao entendi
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
  }*/
  
  @Override
  public double getInelasticModulus(double eps) { //new derivada do dano

    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
   // double kRef = this.getMaterialValues(PopovicsSaenz.K_REF).doubleValue();
    //double bethaRef = this.getMaterialValues(PopovicsSaenz.BETHA_REF).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
    //double kSigma = 1 / kRef;
    //double kEps = bethaRef;
    double k = e0 * ec / fc;
    double a = 0.0;
    double b = 0.0;
    double c = 0.0;
    double d = 0.0;    
    double eut = et + (2.0 * gf) / (ft * h);
    double iM = 0.0;
    double auxEps = Math.abs(eps / ec);
    
    double r;
    if (this.getMaterialValues().get(PopovicsSaenzIngraffea.R) == null) {
      r = k / (k - 1.0);
    } else {
      r = this.getMaterialValues().get(PopovicsSaenzIngraffea.R).doubleValue();
    }
    
 // Tension
    if (eps > 0.0) {
      if (Math.abs(eps - et) <= FractureMechanicsBasedMaterials.getZero()) {
        eps = et;
      }
      if (eps <= et) {
        iM = 0.0;
      }
      if (eps > et) {
        iM = (ft * (eps - eut)) / (e0 * (eps * eps) * (et - eut)) - ((ft) / (e0 * eps * (et - eut)));
      }

      if (Math.abs(eps) > eut) {
        iM = 0.0;
      }
    }

    // Compression
    if (eps < 0.0) {
      double auxNumerator = fc * k * ((a / ec) + ((3.0 * c * Math.pow(eps, 2.0)) / (Math.pow(ec, 3.0))) + ((2.0 * b * eps) / (Math.pow(ec, 2.0))) + ((d * r * Math.pow(auxEps, r - 1.0)) / ec));
      double auxDenominator = e0 * ec * Math.pow((d * Math.pow(auxEps, r) + b * Math.pow(auxEps, 2.0) + c * Math.pow(auxEps, 3.0) + a * auxEps + 1.0), 2.0);
      iM = auxNumerator / auxDenominator;
    }

    if (eps == 0.0) {
      iM = 0.0;
    }
    
   /* if (eps > 0.0) {
      double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
      double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
      double et = ft / e0;
      this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
      double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
      double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
      double eut = et + (2.0 * gf) / (ft * h);
      
      if (Math.abs(eps - et) <= FractureMechanicsBasedMaterials.getZero()) {
        eps = et;
      }
      if (eps <= et) {
        iM = 0.0;
      }
      if (eps > et) {
        iM = (ft * (eps - eut)) / (e0 * (eps * eps) * (et - eut)) - ((ft) / (e0 * eps * (et - eut)));
      }

      if (Math.abs(eps) > eut) {
        iM = 0.0;
      }
    } else {*/
    //iM = this.getPt(eps);
    //}
    
    return iM;
    /*double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double et = this.getMaterialValues(FractureMechanicsBasedMaterials.E_T).doubleValue();
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
    double k = e0 * ec / fc;
    this.setK(k);
    double a = this.getA(); 
    double b = this.getB(); 
    double c = this.getC();
    double d = this.getD();
    double r = k / (k - 1.0);
    this.setR(r);
    double eut = et + (2.0 * gf) / (ft * h);
    double iM = 0.0;
    double auxEps = eps / ec;

    /*  double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }*/

    // Tension
    /*if (eps > 0.0) {
      if (Math.abs(eps - et) <= FractureMechanicsBasedMaterials.getZero()) {
        eps = et;
      }
      if (eps <= et) {
        iM = 0.0;
      }
      if (eps > et) {
        iM = (ft * (eps - eut)) / (e0 * (eps * eps) * (et - eut)) - ((ft) / (e0 * eps * (et - eut)));
      }

      if (Math.abs(eps) > eut) {
        iM = 0.0;
      }
    }

    // Compression
    if (eps < 0.0) {
      double auxNumerator = fc * k * ((a / ec) + ((3.0 * c * Math.pow(eps, 2.0)) / (Math.pow(ec, 3.0))) + ((2.0 * b * eps) / (Math.pow(ec, 2.0))) + ((d * r * Math.pow(auxEps, r - 1.0)) / ec));
      double auxDenominator = e0 * ec * Math.pow((d * Math.pow(auxEps, r) + b * Math.pow(auxEps, 2.0) + c * Math.pow(auxEps, 3.0) + a * auxEps + 1.0), 2.0);
      iM = auxNumerator / auxDenominator;
    }

    if (eps == 0.0) {
      iM = 0.0;
    }

    return iM;*/
  }

  /*@Override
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
  }*/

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
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    //double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    //double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
    double et = ft / e0;
    double eut = et + (2.0 * gf) / (ft * h);
    double es = 0.0;
    
    //Tension
    if (eps > 0.0) {
      if (Math.abs(eps - et) <= FractureMechanicsBasedMaterials.getZero()) {
        eps = et;
      }
      if (eps <= et) {
        es = e0;
      }
      if (eps > et) {
        es = (ft * (eut - eps)) / (eps * (eut - et));
      }
      if (Math.abs(eps) > eut) {
        es = FractureMechanicsBasedMaterials.getZero();
      }
    }
    
    //compression
    if (eps <= 0.0) {
      es = this.getSigmaMonotonic(eps) / eps;
    }
    
    if (Math.abs(es) < FractureMechanicsBasedMaterials.getZero()) { // O QUE É ISSO
      es = FractureMechanicsBasedMaterials.getZero();
    }
    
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
  
  @Override // new
  public double getDamage(double eps) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    // double ft =
    // this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    // double gf =
    // this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    // double h =
    // this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
    // double et = ft / e0;
    // this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    // double eut = et + (2.0 * gf) / (ft * h);
    double d = 0.0;
    //
    // if (e11 > 0.0) {
    // if (Math.abs(e11 - et) <= FractureMechanicsBasedMaterials.getZero()) {
    // e11 = et;
    // }
    // if (e11 <= et) {
    // x = 0.0;
    // }
    // if (e11 > et) {
    // x = 1.0 - (1.0 / e0) * (ft * (eut - e11)) / (e11 * (eut - et));
    // }
    // if (Math.abs(e11) > eut) {
    // x = 1.0;
    // }
    // }
    //
    // if (e11 < 0.0) {
    d = 1 - this.getPs(eps) / e0;
    // }
    //
    // if (e11 == 0.0) {
    // x = 0.0;
    // }

    return d;
  }
  
}