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
   * Constructs a Popovics & Saenz Bilinear Material. 
   * Ingraffea in tension and
   * Popovics e Saenz in compression.
   */
  public PopovicsSaenzIngraffea() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6, 1));//atualizar (Não entendi)
  }

  /**
   * The Constructor method for this class.
   * 
   * @param e0 e0
   * @param ni ni
   * @param lc lc
   * @param gf gf
   * @param fc fc
   * @param ft ft
   * @param ec ec
   * @param bth bth
   * @param kRef stress factor of the reference point on the following branch
   *          (compression) //new
   * @param bethaRef strain factor of the reference point on the following
   *          branch (compression) //new
   */
  public PopovicsSaenzIngraffea(double e0, double ni, double lc, double gf, double fc, double ft, double ec, double bth, double kRef, double bethaRef) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(10));
    this.setMaterialValues(FractureMechanicsBasedMaterials.E0, e0);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(FractureMechanicsBasedMaterials.H, lc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.GF, gf);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_C, fc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_T, ft);
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    this.setMaterialValues(FractureMechanicsBasedMaterials.BTH, bth);
    this.setMaterialValues(FractureMechanicsBasedMaterials.K_REF, kRef); // new
    this.setMaterialValues(FractureMechanicsBasedMaterials.BETHA_REF, bethaRef); // new
  }
  
  /** Method to obtain the stress on a monotonic curve.
   * @param eps the uniaxial strain
   * @return sigma the uniaxial stress
   */
  public double getSigmaMonotonic(double eps) { //new 
    double sigma = 0.0;
    
    if (eps < 0.0) {
    
      double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
      double ec = -this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
      double fc = -this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
      double kRef = this.getMaterialValues(FractureMechanicsBasedMaterials.K_REF).doubleValue();
      double bethaRef = this.getMaterialValues(FractureMechanicsBasedMaterials.BETHA_REF).doubleValue();
      double kSigma = 1 / kRef;
      double kEps = bethaRef;
      double k = e0 * ec / fc;
      double a = 0.0;
      double b = 0.0;
      double c = 0.0;
      double d = 0.0;
          
      double auxEps = (eps / ec);
    
      if (auxEps <= 1.0) {
        d = k - 1.0;
      } else {
        c = k * ((kSigma - 1.0) / (Math.pow(kEps - 1.0, 2.0))) - (1.0 / kEps);
        b = 1.0 - 2.0 * c;
        a = c + k - 2.0;
      }    
           
      double r;
      if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.R) == null) {
        r = k / (k - 1.0);
      } else {
        r = this.getMaterialValues().get(FractureMechanicsBasedMaterials.R).doubleValue();
      }
    
      sigma = k * auxEps * fc;
      sigma = sigma / (1 + a * auxEps + b * Math.pow(auxEps, 2.0) + c * Math.pow(auxEps, 3.0) + d * Math.pow(auxEps, r));
      //sigma = -1.0 * sigma;
      
    } else if (eps > 0.0) {
      double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
      double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
      double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
      double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
      double et = ft / e0;
      double kIngraffea = (h * ft) / gf;
      if (eps <= et) {
        sigma = e0 * eps;
      } else {
        sigma = ft * Math.exp(-kIngraffea * (eps - et));
      }
    } else if (eps == 0.0) {
      sigma = 0.0;
    }
    
    return sigma;
  }
  
  /** Method to obtain the stress on a unload curve.
   * @param eps the uniaxial strain
   * @param kappa historic variable
   * @return sigma the uniaxial stress
   */
  public double getSigmaUnload(double eps, double kappa) {
    
    double sigmaUnloadStarts = this.getSigmaMonotonic(kappa);
    double fc = -this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = -this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    int direction = this.getMaterialValues(FractureMechanicsBasedMaterials.DIRECTION).intValue();
    double et = ft / e0;
    
    double sFocal = 0.0;
    double epsFocal = 0.0;
    
    if (direction == 1) {
      //focal point default - compression or tension resistence
      if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_1) == null && this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_1) == null) {
        if (eps > 0.0) {  
          sFocal = fc;
          epsFocal = ec;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, epsFocal);
          //INSERIR SET PARA AS COORD DO PONTO
          //sFocal = -ft;
          //epsFocal = -ft / e0;
        } else {
          sFocal = ft;
          epsFocal = et;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, epsFocal);
          //INSERIR SET PARA AS COORD DO PONTO
        }
      //focal point as an input
      } else {
        sFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_1).doubleValue();
        epsFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_1).doubleValue();
      }
    } else if (direction == 2) {
      //focal point default - compression or tension resistence
      if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_2) == null && this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_2) == null) {
        if (eps > 0.0) {  
          sFocal = fc;
          epsFocal = ec;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_2, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_2, epsFocal);
          //INSERIR SET PARA AS COORD DO PONTO
          //sFocal = -ft;
          //epsFocal = -ft / e0;
        } else {
          sFocal = ft;
          epsFocal = et;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_2, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_2, epsFocal);
          //INSERIR SET PARA AS COORD DO PONTO
        }
      //focal point as an input
      } else {
        sFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_2).doubleValue();
        epsFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_2).doubleValue();
      }
    }

    
    double eD;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.ED) == null) {
      eD = e0 * Math.pow(Math.E, (-kappa / (10.0 * ec)));
    } else {
      eD = this.getMaterialValues().get(FractureMechanicsBasedMaterials.ED).doubleValue();
    }
    
    double k = eD * (kappa - epsFocal) / (sigmaUnloadStarts - sFocal);
    //double auxEps = Math.abs((kappa - eps) / (kappa - epsFocal));
    double auxEps = ((kappa - eps) / (kappa - epsFocal));
    double d = k - 1.0;
    
    double r;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.R) == null) {
      r = k / (k - 1.0);
    } else {
      r = this.getMaterialValues().get(FractureMechanicsBasedMaterials.R).doubleValue();
    }
    
    double sigmaUnload = 0.0;
    // if (eps == 0.0) {
    //sigmaUnload = 0.0;
    // } else {
    if (auxEps <= 1.0) { // have to use modulus in auxEps?
      double auxNumerator = (sigmaUnloadStarts - sFocal) * k * auxEps;
      double auxDenominator = 1 + d * Math.pow(auxEps, r);
      sigmaUnload = sigmaUnloadStarts - (auxNumerator / auxDenominator);
    } else {
      sigmaUnload = this.getSigmaMonotonic(eps);
    }
    // }    
        
    return sigmaUnload;
  }
  
  //TRYING TO CHANGE THE FOCUS USING THE TENSION AND COMPRESSION, NOT THE DIRECTIONS
  /** Method to obtain the stress on a unload curve.
   * @param eps the uniaxial strain
   * @param kappa historic variable
   * @return sigma the uniaxial stress
   */
  public double getSigmaUnload1(double eps, double kappa) {
    
    double fc = -this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = -this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    //int direction = this.getMaterialValues(FractureMechanicsBasedMaterials.DIRECTION).intValue();
    double et = ft / e0;
    
    double sFocal = 0.0;
    double epsFocal = 0.0;
    
    if ((eps > 0.0 && eps <= kappa) || (eps < 0.0 && eps * kappa < 0.0)) {
      //focal point default - compression or tension resistence
      if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_C) == null && this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_C) == null) {
        sFocal = fc;
        epsFocal = ec;
        this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_C, sFocal);
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_C, epsFocal);
      } else {
        //focal point as an input
        sFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_C).doubleValue();
        epsFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_C).doubleValue();
      }
    }
    
    if ((eps < 0.0 && eps >= kappa) || (eps > 0.0 && eps * kappa < 0.0)) {
      //focal point default - tension 
      if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_T) == null && this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_T) == null) {
        sFocal = ft;
        epsFocal = et;
        this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_T, sFocal);
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_T, epsFocal);
      } else {
        //focal point as an input
        sFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_T).doubleValue();
        epsFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_T).doubleValue();
      }
    }
    
    double eD;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.ED) == null) {
      eD = e0 * Math.pow(Math.E, (-kappa / (10.0 * ec)));
    } else {
      eD = this.getMaterialValues().get(FractureMechanicsBasedMaterials.ED).doubleValue();
    }
    
    double sigmaUnloadStarts = this.getSigmaMonotonic(kappa);
    double k = eD * (kappa - epsFocal) / (sigmaUnloadStarts - sFocal);
    //double auxEps = Math.abs((kappa - eps) / (kappa - epsFocal));
    double auxEps = ((kappa - eps) / (kappa - epsFocal));
    double d = k - 1.0;
    
    double r;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.R) == null) {
      r = k / (k - 1.0);
    } else {
      r = this.getMaterialValues().get(FractureMechanicsBasedMaterials.R).doubleValue();
    }
    
    double sigmaUnload = 0.0;
    // if (eps == 0.0) {
    //sigmaUnload = 0.0;
    // } else {
    if (auxEps <= 1.0) { // have to use modulus in auxEps?
      double auxNumerator = (sigmaUnloadStarts - sFocal) * k * auxEps;
      double auxDenominator = 1 + d * Math.pow(auxEps, r);
      sigmaUnload = sigmaUnloadStarts - (auxNumerator / auxDenominator);
    } else {
      sigmaUnload = this.getSigmaMonotonic(eps);
    }
    // }    
        
    return sigmaUnload;
  }
  
  /** Method to obtain the stress on a reload curve.
   * @param eps the current uniaxial strain
   * @param kappa historic variable
   * @return sigma the uniaxial stress
   */
  public double getSigmaReload(double eps, double kappa) {
    
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double ec = -this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    int direction = this.getMaterialValues(FractureMechanicsBasedMaterials.DIRECTION).intValue();
    //this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_RELOAD, previousEps);//vai vir como parametro de entrada
      
    double eD;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.ED) == null) {
      eD = e0 * Math.pow(Math.E, (-kappa / (10.0 * ec)));
    } else {
      eD = this.getMaterialValues().get(FractureMechanicsBasedMaterials.ED).doubleValue();
    }
    
    double sigmaUnloadStarts = this.getSigmaMonotonic(kappa);
    
    double epsReloadStarts = eps;
    if (direction == 1 && this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_RELOAD_1) != null) {
      epsReloadStarts = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_RELOAD_1).doubleValue();
    } else if (direction == 2 && this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_RELOAD_2) != null) {
      epsReloadStarts = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_RELOAD_2).doubleValue();
    }

    //double sReloadStarts = 0.0;
    
    //if (epsReloadStarts != 0.0) {
    double sReloadStarts = this.getSigmaUnload(epsReloadStarts, kappa);
    //}
    
  
    double k = eD * (epsReloadStarts - kappa) / (sReloadStarts - sigmaUnloadStarts);
    //double auxEps = Math.abs((epsReloadStarts - eps) / (epsReloadStarts - kappa));
    double auxEps = ((epsReloadStarts - eps) / (epsReloadStarts - kappa));
    double d = k - 1.0;
    
    double r;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.R) == null) {
      r = k / (k - 1.0);
    } else {
      r = this.getMaterialValues().get(FractureMechanicsBasedMaterials.R).doubleValue();
    }
    
    double sigmaReload = 0.0;
    /*if (eps == 0.0) {
    sigmaReload = 0.0;
    } else {*/
    if (auxEps <= 1.0) { // have to use modulus in auxEps?
      double auxNumerator = (sReloadStarts - sigmaUnloadStarts) * k * auxEps;
      double auxDenominator = 1 + d * Math.pow(auxEps, r);
      sigmaReload = sReloadStarts - (auxNumerator / auxDenominator);
    } else {
      sigmaReload = this.getSigmaMonotonic(eps);
    }
    //}
        
    return sigmaReload;
  }
  
  @Override
  protected double getPt(double eps) { //new
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double fc = -this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = -this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double kRef = this.getMaterialValues(FractureMechanicsBasedMaterials.K_REF).doubleValue();
    double bethaRef = this.getMaterialValues(FractureMechanicsBasedMaterials.BETHA_REF).doubleValue();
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
    double kIngraffea = (h * ft) / gf;
    double pt = 0.0;
     
    double r;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.R) == null) {
      r = k / (k - 1.0);
    } else {
      r = this.getMaterialValues().get(FractureMechanicsBasedMaterials.R).doubleValue();
    }

    //tension

    // Ingrafea
    if (eps > 0.0) {

      if (Math.abs(eps - et) <= FractureMechanicsBasedMaterials.getZero()) {
        eps = et;
      }

      if (eps < ft / e0) {
        pt = e0;
      }
      if (eps >= ft / e0) {
        pt = -kIngraffea * ft * Math.exp(-kIngraffea * (eps - et));
      }
    }

    //compression
    if (eps < 0.0) {
      double auxEps = (eps / ec);
      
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
    }
    
    if (pt == 0.0) {
      pt = FractureMechanicsBasedMaterials.getZero();
    }
    
    //eps == 0.0
    if (eps == 0.0) {
      pt = e0;
    }
    
    return pt;
  }
  
  /** Method to obtain the tangent modulus on an unload curve.
   * @param eps uniaxial strain.
   * @param kappa historic variable
   * @return pt tangent modulus
   */
  public double getAuxPtUnload(double eps, double kappa) { //precisa??
   
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double fc = -this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = -this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    int direction = this.getMaterialValues(FractureMechanicsBasedMaterials.DIRECTION).intValue();
    //double epsR = this.getMaterialValues(FractureMechanicsBasedMaterials.EPS_RELOAD).doubleValue();
    //double sigmaR = this.getMaterialValues(FractureMechanicsBasedMaterials.S_RELOAD).doubleValue();
    double et = ft / e0;
    double epsD = kappa;
    double sigmaD = this.getSigmaMonotonic(epsD);
    
    double sFocal = 0.0;
    double epsFocal = 0.0;
    
    if (direction == 1) {
      //focal point default - compression or tension resistence
      if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_1) == null && this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_1) == null) {
        if (eps > 0.0) {  
          sFocal = fc;
          epsFocal = ec;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, epsFocal);
          //INSERIR SET PARA AS COORD DO PONTO
          //sFocal = -ft;
          //epsFocal = -ft / e0;
        } else {
          sFocal = ft;
          epsFocal = et;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, epsFocal);
          //INSERIR SET PARA AS COORD DO PONTO
        }
        //focal point as an input
      } else {
        sFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_1).doubleValue();
        epsFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_1).doubleValue();
      }
    } else if (direction == 2) {
      //focal point default - compression or tension resistence
      if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_2) == null && this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_2) == null) {
        if (eps > 0.0) {  
          sFocal = fc;
          epsFocal = ec;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_2, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_2, epsFocal);
          //INSERIR SET PARA AS COORD DO PONTO
          //sFocal = -ft;
          //epsFocal = -ft / e0;
        } else {
          sFocal = ft;
          epsFocal = et;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_2, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_2, epsFocal);
          //INSERIR SET PARA AS COORD DO PONTO
        }
      //focal point as an input
      } else {
        sFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_2).doubleValue();
        epsFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_2).doubleValue();
      }
    }
    
    double eD;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.ED) == null) {
      eD = e0 * Math.pow(Math.E, (-kappa / (10.0 * ec)));
    } else {
      eD = this.getMaterialValues().get(FractureMechanicsBasedMaterials.ED).doubleValue();
    }
    
    double k = eD * (epsD - epsFocal) / (sigmaD - sFocal);
    double r;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.R) == null) {
      r = k / (k - 1.0);
    } else {
      r = this.getMaterialValues().get(FractureMechanicsBasedMaterials.R).doubleValue();
    }
      
    double pt = 0.0;
      
    /*if (eps == 0.0) {
    pt = e0;
    } else {*/
    double auxEps = ((epsD - eps) / (epsD - epsFocal));
    double d = k - 1.0;
    pt = (k * (sigmaD - sFocal)) / ((epsD - epsFocal) * (d * Math.pow(auxEps, r) + 1.0));
    pt = pt - (d * k * r * (epsD - eps) * (sigmaD - sFocal) * Math.pow(auxEps, r - 1.0)) / ((epsD - epsFocal) * (epsD - epsFocal) * (Math.pow((d * Math.pow(auxEps, r) + 1.0), 2.0)));
    //}
      
    if (Math.abs(d) < FractureMechanicsBasedMaterials.getZero()) {
      pt = e0;
    }
    if (pt == 0.0) {
      pt = FractureMechanicsBasedMaterials.getZero();
    }
    
    return pt;
  }
  
  /** Method to obtain the tangent modulus on an unload curve.
   * @param eps uniaxial strain.
   * @param kappa historic variable
   * @return pt tangent modulus
   */
  public double getAuxPtUnload1(double eps, double kappa) { //precisa??
   
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double fc = -this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = -this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    //int direction = this.getMaterialValues(FractureMechanicsBasedMaterials.DIRECTION).intValue();
    //double epsR = this.getMaterialValues(FractureMechanicsBasedMaterials.EPS_RELOAD).doubleValue();
    //double sigmaR = this.getMaterialValues(FractureMechanicsBasedMaterials.S_RELOAD).doubleValue();
    double et = ft / e0;
        
    double sFocal = 0.0;
    double epsFocal = 0.0;
    
    if ((eps > 0.0 && eps <= kappa) || (eps < 0.0 && eps * kappa < 0.0)) {
      //focal point default - compression or tension resistence
      if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_C) == null && this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_C) == null) {
        sFocal = fc;
        epsFocal = ec;
        this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_C, sFocal);
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_C, epsFocal);
      } else {
        //focal point as an input
        sFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_C).doubleValue();
        epsFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_C).doubleValue();
      }
    }
    
    if ((eps < 0.0 && eps >= kappa) || (eps > 0.0 && eps * kappa < 0.0)) {
      //focal point default - tension 
      if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_T) == null && this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_T) == null) {
        sFocal = ft;
        epsFocal = et;
        this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_T, sFocal);
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_T, epsFocal);
      } else {
        //focal point as an input
        sFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_T).doubleValue();
        epsFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_T).doubleValue();
      }
    }
    
    double eD;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.ED) == null) {
      eD = e0 * Math.pow(Math.E, (-kappa / (10.0 * ec)));
    } else {
      eD = this.getMaterialValues().get(FractureMechanicsBasedMaterials.ED).doubleValue();
    }
    
    double epsD = kappa;
    double sigmaD = this.getSigmaMonotonic(epsD);
    
    double k = eD * (epsD - epsFocal) / (sigmaD - sFocal);
    double r;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.R) == null) {
      r = k / (k - 1.0);
    } else {
      r = this.getMaterialValues().get(FractureMechanicsBasedMaterials.R).doubleValue();
    }
      
    double pt = 0.0;
      
    /*if (eps == 0.0) {
    pt = e0;
    } else {*/
    double auxEps = ((epsD - eps) / (epsD - epsFocal));
    double d = k - 1.0;
    pt = (k * (sigmaD - sFocal)) / ((epsD - epsFocal) * (d * Math.pow(auxEps, r) + 1.0));
    pt = pt - (d * k * r * (epsD - eps) * (sigmaD - sFocal) * Math.pow(auxEps, r - 1.0)) / ((epsD - epsFocal) * (epsD - epsFocal) * (Math.pow((d * Math.pow(auxEps, r) + 1.0), 2.0)));
    //}
      
    if (Math.abs(d) < FractureMechanicsBasedMaterials.getZero()) {
      //pt = FractureMechanicsBasedMaterials.getZero();
      pt = e0;
    }
    
    if (pt == 0.0) {
      pt = FractureMechanicsBasedMaterials.getZero();
    }
    
    return pt;
  }
  
  /** Method to obtain the tangent modulus on a reload curve.
   * @param kappa historic variable
   * @return pt tangent modulus
   */
  public double getAuxPtReload(double eps, double kappa) { //precisa??
   
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double ec = -this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    int direction = this.getMaterialValues(FractureMechanicsBasedMaterials.DIRECTION).intValue();
    
    double epsR = eps;
    if (direction == 1 && this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_RELOAD_1) != null) {
      epsR = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_RELOAD_1).doubleValue();
    } else if (direction == 2 && this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_RELOAD_2) != null) {
      epsR = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_RELOAD_2).doubleValue();
    }
    
    //double sigmaR = 0.0;
    
    //if (epsR != 0.0) {
    double sigmaR = this.getSigmaUnload(epsR, kappa);
    //}
    
    this.setMaterialValues(FractureMechanicsBasedMaterials.S_RELOAD, sigmaR);
    double epsD = kappa;
    double sigmaD = this.getSigmaMonotonic(epsD);
    
    double eD;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.ED) == null) {
      eD = e0 * Math.pow(Math.E, (-kappa / (10.0 * ec)));
    } else {
      eD = this.getMaterialValues().get(FractureMechanicsBasedMaterials.ED).doubleValue();
    }

    double k = eD * (epsR - epsD) / (sigmaR - sigmaD);
    double r;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.R) == null) {
      r = k / (k - 1.0);
    } else {
      r = this.getMaterialValues().get(FractureMechanicsBasedMaterials.R).doubleValue();
    }
    
    //double auxEps = Math.abs((epsR - eps) / (epsR - epsD));
    double auxEps = ((epsR - eps) / (epsR - epsD));
    double d = k - 1.0;
    double pt = 0.0;
    
    /*if (eps == 0.0) {
    pt = e0;
    } else {*/
    pt = (k * (sigmaD - sigmaR)) / ((epsD - epsR) * (d * Math.pow(auxEps, r) + 1.0));
    pt = pt + (d * k * r * (epsR - eps) * (sigmaD - sigmaR) * Math.pow(auxEps, r - 1.0)) / ((epsD - epsR) * (epsD - epsR) * (Math.pow((d * Math.pow(auxEps, r) + 1.0), 2.0)));
    //}
    
    if (Math.abs(d) < FractureMechanicsBasedMaterials.getZero()) {
      pt = e0;
    }
    
    if (pt == 0.0) {
      pt = FractureMechanicsBasedMaterials.getZero();
    }
    
    return pt;
  }

  @Override
  public double getInelasticModulus(double eps) { //new derivada do dano

    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double fc = -this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = -this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
    double kRef = this.getMaterialValues(FractureMechanicsBasedMaterials.K_REF).doubleValue();
    double bethaRef = this.getMaterialValues(FractureMechanicsBasedMaterials.BETHA_REF).doubleValue();
    double kSigma = 1 / kRef;
    double kEps = bethaRef;
    double k = e0 * ec / fc;
    double a = 0.0;
    double b = 0.0;
    double c = 0.0;
    double d = 0.0;    
    double kIngraffea = (h * ft) / gf;
    double iM = 0.0;
    double auxEps = (eps / ec);
    
    double r;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.R) == null) {
      r = k / (k - 1.0);
    } else {
      r = this.getMaterialValues().get(FractureMechanicsBasedMaterials.R).doubleValue();
    }
    
    // Tension
    // Ingraffea
    if (eps > 0.0) {

      if (Math.abs(eps - et) <= FractureMechanicsBasedMaterials.getZero()) {
        eps = et;
      }

      if (eps < ft / e0) {
        iM = 0.0;
      }
      if (eps >= ft / e0) {
        iM = (ft * Math.exp(-kIngraffea * (eps - et))) / (e0 * (eps * eps)) + ((kIngraffea * ft * Math.exp(-kIngraffea * (eps - et))) / (e0 * eps));
      }
    }

    // Compression
    if (eps < 0.0) {
      
      if (auxEps <= 1.0) { //TESTE
        d = k - 1.0;
      } else {
        c = k * ((kSigma - 1.0) / (Math.pow(kEps - 1.0, 2.0))) - (1.0 / kEps);
        b = 1.0 - 2.0 * c;
        a = c + k - 2.0;
      }    //TESTE
      
      double auxNumerator = fc * k * ((a / ec) + ((3.0 * c * Math.pow(eps, 2.0)) / (Math.pow(ec, 3.0))) + ((2.0 * b * eps) / (Math.pow(ec, 2.0))) + ((d * r * Math.pow(auxEps, r - 1.0)) / ec));
      double auxDenominator = e0 * ec * Math.pow((d * Math.pow(auxEps, r) + b * Math.pow(auxEps, 2.0) + c * Math.pow(auxEps, 3.0) + a * auxEps + 1.0), 2.0);
      iM = auxNumerator / auxDenominator;
    }

    if (eps == 0.0) {
      iM = 0.0;
    }
    
    return iM;
    
  }

  /** Method that returns the inelastic modulus on an unload curve.
   * @param eps uniaxial strain.
   * @param kappa historic variable.
   * @return iM inelastic modulus.
   */
  public double getAuxInelasticModulusUnload(double eps, double kappa) { //new derivada do dano

    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double iM = 0.0;
   
    iM = this.getAuxPsUnload(eps, kappa) / (eps);
    iM = iM - (this.getAuxPtUnload(eps, kappa) / eps);
    iM = iM / e0;
    
    /*if (eps == 0.0) {
      iM = 0.0;
    }*/
    
    return iM;
  }
  
  /** Method that returns the inelastic modulus on a reload curve.
   * @param eps previous uniaxial strain.
   * @param kappa historic variable.
   * @return iM inelastic modulus.
   */
  public double getAuxInelasticModulusReload(double eps, double kappa) { //new derivada do dano

    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double iM = 0.0;
   
    iM = this.getAuxPsReload(eps, kappa) / (eps);
    iM = iM - (this.getAuxPtReload(eps, kappa) / eps);
    iM = iM / e0;
    
    /*if (eps == 0.0) {
      iM = 0.0;
    }*/
    
    return iM;
  }
  
  @Override
  protected double getPs(double eps) { // new
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    //double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
    double et = ft / e0;
    double kIngraffea = (h * ft) / gf;
    double es = 0.0; // setar como e0 e eliminar o unload elastic 0;0

    // Tension
    // tension law Ingrafea
    if (eps > 0.0) {
      if (eps < ft / e0) {
        es = e0;
      }
      if (eps >= ft / e0) {
        es = (ft * Math.exp(-kIngraffea * (eps - et))) / eps;
      }
    }

    // compression
    if (eps < 0.0) {
      es = this.getSigmaMonotonic(eps) / eps;
    }

    /*if (eps == 0.0) {
      es = e0;
    }*/

    if (Math.abs(es) < FractureMechanicsBasedMaterials.getZero()) { // lets es close but different to zero
      es = FractureMechanicsBasedMaterials.getZero();
    }

    return es;
  }
  
  /** Method that returns the secant modulus on an unload curve.
   * @param eps current uniaxial strain.
   * @param kappa historic variable.
   * @return ps secant modulus.
   */
  public double getAuxPsUnload(double eps, double kappa) {
    
    /* double fc = -this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = -this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();*/
   // double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    /*double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double et = ft / e0;*/
    
    /*double sFocal;
    double epsFocal;
    
    //focal point default - compression or tension resistence
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL) == null && this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL) == null) {
      if (eps > 0.0) {
        sFocal = fc;
        epsFocal = ec;
        //this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL, sFocal);
        //this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL, epsFocal);
        //sFocal = -ft;
        //epsFocal = -ft / e0;
      } else {
        sFocal = ft;
        epsFocal = et;
        //this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL, sFocal);
        //this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL, epsFocal);
      }
    //focal point as an input
    } else {
      sFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL).doubleValue();
      epsFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL).doubleValue();
    }
    */
    // double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    
    double es = 0.0;
    es = this.getSigmaUnload(eps, kappa) / eps;
    //es = (this.getSigmaMonotonic(kappa) - this.getSigmaUnload(eps, kappa)) / (kappa - eps);
    //es = (this.getSigmaUnload(eps, kappa) - sFocal) / (eps - epsFocal);
       
    /*if (Math.abs(es) > e0) { //commenting this to permit the unload to go through the 4th quadrant
    es = e0;
  }*/
    
    if (Math.abs(es) < FractureMechanicsBasedMaterials.getZero()) { // lets es close but different to zero
      es = FractureMechanicsBasedMaterials.getZero();
    }
    
    /*if (eps == 0.0) {
      es = e0;
    }*/
    return es;
  }
  
  /** Method that returns the secant modulus on a reload curve.
   * @param eps current uniaxial strain.
   * @param kappa historic variable.
   * @return es secant modulus.
   */
  public double getAuxPsReload(double eps, double kappa) {
    
    /*double fc = -this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = -this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();*/
    //double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    /*double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double et = ft / e0;*/
    
    /*double epsReloadStarts = 0.0;
    if (direction == 1) {
      epsReloadStarts = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_RELOAD_1).doubleValue();
    } else if (direction == 2) {
      epsReloadStarts = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_RELOAD_2).doubleValue();
    }*/
    
    //double sFocal;
    //double epsFocal;
    
    //focal point default - compression or tension resistence
    //if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL) == null && this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL) == null) {
    //if (eps > 0.0) {
    //sFocal = fc;
    //epsFocal = ec;
    //this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL, sFocal);
    //this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL, epsFocal);
    //sFocal = -ft;
    //epsFocal = -ft / e0;
    //} else {
    // sFocal = ft;
    //epsFocal = et;
    //this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL, sFocal);
    //this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL, epsFocal);
    //}
    //focal point as an input
    /*} else {
     sFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL).doubleValue();
     epsFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL).doubleValue();
    }*/
    
    //double sReloadStarts = this.getSigmaUnload(epsReloadStarts, kappa);
    
    //double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    
    double es = 0.0;
    es = this.getSigmaReload(eps, kappa) / eps;
    //es = (this.getSigmaReload(eps, kappa, direction) - sReloadStarts) / (eps - epsReloadStarts);
    //es = (this.getSigmaReload(eps, kappa, direction) - sFocal) / (eps - epsFocal);
    
    /*if (Math.abs(es) > e0) { //commenting this to permit the unload to go through the 4th quadrant
    es = e0;
  }*/
    
    /*if (eps == 0.0) {
      es = e0;
    }*/
    
    return es;
  }
 
  @Override // new
  public double getDamage(double eps) {
    
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    
    double d = 0.0;
    d = 1.0 - (this.getPs(eps) / e0);
    
    return d;
  }
  
  /** Method that return the auxiliar damage on an unload curve.
   * @param eps current uniaxial strain.
   * @param kappa historic variable.
   * @return auxD auxiliar damage.
   */
  public double getAuxDamageUnload(double eps, double kappa) {
    double auxD = 0.0;
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    auxD = 1.0 - (this.getAuxPsUnload(eps, kappa) / e0);
    
    if(auxD<0.01) {
      auxD = 0.01;
    }
    
    return auxD;
  }  
  
  /** Method that return the auxiliar damage on a reload curve.
   * @param eps current uniaxial strain.
   * @param kappa historic variable.
   * @return auxD auxiliar damage.
   */
  public double getAuxDamageReload(double eps, double kappa) {
    double auxD = 0.0;
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    auxD = 1.0 - (this.getAuxPsReload(eps, kappa) / e0);
    
    if(auxD<0.01) {
      auxD = 0.01;
    }
    
    return auxD;
  }  
  
}