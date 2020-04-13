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
import br.ufmg.dees.insane.util.documentation.Documentable;

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class representing Concrete with damage tension law and Popovics-Saenz compression law.
 * @author Lívia Ramos
 * @since 28/03/2020
 */
public class FmbmPopovicsIngraffeaModifiedMovingFocalPoint extends FractureMechanicsBasedMaterials implements PopovicsLaw, Serializable, Documentable {

  private static final long serialVersionUID = 1L;
  
  /**
   * Constructs a Concrete Popovics-Saenz Material in compression and Damage Material in tension.
   */
  public FmbmPopovicsIngraffeaModifiedMovingFocalPoint() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6, 1));
  }

  /**
   * The Constructor method for this class.
   * @param e0 e0
   * @param ni ni
   * @param lc lc
   * @param gf gf
   * @param fc fc
   * @param ft ft
   * @param ec ec
   * @param bth bth
   */
  public FmbmPopovicsIngraffeaModifiedMovingFocalPoint(double e0, double ni, double lc, double gf, double fc, double ft, double ec, 
      double bth, double alpha, double kref, double bethaRef, double s1, double eps1, double s2, double eps2) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(8));
    this.setMaterialValues(FractureMechanicsBasedMaterials.E0, e0);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(FractureMechanicsBasedMaterials.H, lc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.GF, gf);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_C, fc);
    this.setMaterialValues(FractureMechanicsBasedMaterials.F_T, ft);
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    this.setMaterialValues(FractureMechanicsBasedMaterials.BTH, bth);
    this.setMaterialValues(FractureMechanicsBasedMaterials.ALPHA_DAMAGE, alpha);
    this.setMaterialValues(FractureMechanicsBasedMaterials.K_REF, kref);
    this.setMaterialValues(FractureMechanicsBasedMaterials.BETHA_REF, bethaRef);
    this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, s1);
    this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, eps1);
    this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_2, s2);
    this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_2, eps2);
  }
  
  /** Method to calculate sigma monotonic. 
   * @param e11 current strain
   * @return sigma current stress
   */
  public double getSigmaMonotonic(double e11) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double ec = -this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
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
    double alpha = this.getMaterialValues(FractureMechanicsBasedMaterials.ALPHA_DAMAGE).doubleValue();
    double kIngraffea = (h * ft) / gf;
    double sigma = 0.0;
    double et = ft / e0;
    int direction = this.getMaterialValues(FractureMechanicsBasedMaterials.DIRECTION).intValue();

    // tension law damage
    if (e11 > 0.0) {
      if (e11 < ft / e0) {
        sigma = e0 * e11;
      }
      if (e11 >= ft / e0) {
        sigma = (ft * (1.0 - alpha + alpha * Math.exp(-kIngraffea * (e11 - et))));
      }
    }

    // Popovics-Saenz
    if (e11 < 0.0) {
      double auxEps = (e11 / ec);
      
      if (auxEps <= 1.0) {
        d = k - 1.0;
      } else {
        c = k * ((kSigma - 1.0) / (Math.pow(kEps - 1.0, 2.0))) - (1.0 / kEps);
        b = 1.0 - 2.0 * c;
        a = c + k - 2.0;
      }    
           
      double r;
      //if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.R) == null) {
        r = k / (k - 1.0);
      //} else {
      //  r = this.getMaterialValues().get(FractureMechanicsBasedMaterials.R).doubleValue();
      //}
    
      sigma = k * auxEps * fc;
      sigma = sigma / (1 + a * auxEps + b * Math.pow(auxEps, 2.0) + c * Math.pow(auxEps, 3.0) + d * Math.pow(auxEps, r));
      //sigma = -1.0 * sigma;
      
    } 

    if (Math.abs(e11) < FractureMechanicsBasedMaterials.getZero()) { //????????????
      sigma = e0 * e11;
    }

    if (Math.abs(sigma) < FractureMechanicsBasedMaterials.getZero()) {
      sigma = FractureMechanicsBasedMaterials.getZero();
    }
    
    if (e11 > 0.0) {
      if (Math.abs(sigma - e0 * e11) < Math.abs(ft / 100.0)) {
        if (direction == 1) {
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_01, e11);
          this.setMaterialValues(FractureMechanicsBasedMaterials.SIGMA_01, sigma);
        } else if (direction == 2) {
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_02, e11);
          this.setMaterialValues(FractureMechanicsBasedMaterials.SIGMA_02, sigma);
        }
      }
    }
    
    if (e11 < 0.0) {
      if (Math.abs(sigma - e0 * e11) < Math.abs(fc / 100.0)) {
        if (direction == 1) {
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_01, e11);
          this.setMaterialValues(FractureMechanicsBasedMaterials.SIGMA_01, sigma);
        } else if (direction == 2) {
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_02, e11);
          this.setMaterialValues(FractureMechanicsBasedMaterials.SIGMA_02, sigma);
        }
      }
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
    
    //TEST 27/03 STARTS
    
    double sFocal = 0.0;
    double epsFocal = 0.0;
    double s0 = 0.0;
    double eps0 = 0.0;
        
    if (direction == 1) {
      eps0 = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_01).doubleValue();
      s0 = this.getMaterialValues().get(FractureMechanicsBasedMaterials.SIGMA_01).doubleValue();
      //focal point default - compression or tension resistence
      if (eps > 0.0) { 
        if (sigmaUnloadStarts > 0.75 * ft) {
          sFocal = -ft;
          epsFocal = -ft * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, epsFocal);
        } else if (sigmaUnloadStarts > 0.375 * ft) {
          sFocal = -0.5 * ft;
          epsFocal = - 0.5 * ft * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, epsFocal);
        } else {
          sFocal = -0.125 * ft;
          epsFocal = - 0.125 * ft * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, epsFocal);
        }

      } else {
        if (Math.abs(sigmaUnloadStarts) > Math.abs(0.75 * fc)) {
          sFocal = -fc;
          epsFocal = -fc * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, epsFocal);
        } else if (Math.abs(sigmaUnloadStarts) > Math.abs(0.375 * fc)) {
          sFocal = -0.47 * fc;
          epsFocal = -0.47 * fc * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, epsFocal);
        } else {
          sFocal = -0.2 * fc;
          epsFocal = -0.2 * fc * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, epsFocal);
        }
      }
    } else if (direction == 2) {
      eps0 = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_02).doubleValue();
      s0 = this.getMaterialValues().get(FractureMechanicsBasedMaterials.SIGMA_02).doubleValue();
      if (eps > 0.0) {  
        if (sigmaUnloadStarts > 0.75 * ft) {
          sFocal = -ft;
          epsFocal = -ft * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_2, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_2, epsFocal);
        } else if (sigmaUnloadStarts > 0.375 * ft) {
          sFocal = -0.5 * ft;
          epsFocal = - 0.5 * ft * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, epsFocal);
        } else {
          sFocal = -0.125 * ft;
          epsFocal = - 0.125 * ft * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, epsFocal);
        }

      } else {
        if (Math.abs(sigmaUnloadStarts) > Math.abs(0.75 * fc)) {
          sFocal = -fc;
          epsFocal = -fc * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_2, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_2, epsFocal);
        } else if (Math.abs(sigmaUnloadStarts) > Math.abs(0.375 * fc)) {
          sFocal = -0.47 * fc;
          epsFocal = -0.47 * fc * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_2, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_2, epsFocal);
        } else {
          sFocal = -0.2 * fc;
          epsFocal = -0.2 * fc * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_2, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_2, epsFocal);
        }
      }
    }
    //New focal point B - intersection between the line define with the unloading point and the focal point
    //and the strain axis
    epsFocal = Math.abs(Math.abs(sFocal * kappa) - Math.abs(sigmaUnloadStarts * epsFocal)) / (Math.abs(sigmaUnloadStarts) + Math.abs(sFocal));
    
    if (kappa < 0.0) {
      epsFocal = epsFocal * -1.0;
    }
    
    //start 01/04
    if (direction == 1) {
      this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_B1, epsFocal);
    }
    if (direction == 1) {
      this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_B2, epsFocal);
    }
    //end 01/04
    
    sFocal = 0.0;
    
    //TEST 27/03 END
    
    double eD;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.ED) == null) {
      eD = e0 * Math.pow(Math.E, (-kappa / (10.0 * ec)));
    } else {
      eD = this.getMaterialValues().get(FractureMechanicsBasedMaterials.ED).doubleValue();
    }
    
    double k = eD * (kappa - epsFocal) / (sigmaUnloadStarts - sFocal);
    double auxEps = ((kappa - eps) / (kappa - epsFocal));
    double d = k - 1.0;
    
    double r = k / (k - 1.0);
   // if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.R) == null) {
     // r = 0.2 * r; 
      //ATENÇAO, VER SE ESSE 0.2 PODE SER UM NUMERO VARIAVEL AO LONGO DOS CICLOS E TAMBÉM QUAL SERIA O MELHOR VALOR (DADO DE ENTRADA, PARAMETRIZAR?)
    //} else {
     // double auxR = this.getMaterialValues().get(FractureMechanicsBasedMaterials.R).doubleValue();
     // r = r * auxR;
   // }
    
    double sigmaUnload = 0.0;

    if (auxEps <= 1.0) { 
      double auxNumerator = (sigmaUnloadStarts - sFocal) * k * auxEps;
      double auxDenominator = 1 + d * Math.pow(auxEps, r);
      sigmaUnload = sigmaUnloadStarts - (auxNumerator / auxDenominator);
    } else {
      sigmaUnload = this.getSigmaMonotonic(eps);
    }
    // }    
        
    return sigmaUnload;
  }
  
  /** Method to calculate stress on the point K.
   * @param epsK strain on K
   * @param kappa historic variable
   * @return sigmaK stress on K (01/04)
   */
  public double getSigmaK(double epsK, double kappa) {
    //atenção, vale para a compressão apenas
    int direction = this.getMaterialValues(FractureMechanicsBasedMaterials.DIRECTION).intValue();
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double epsB = 0.0;
    double sigmaFocal = 0.0;
    double epsFocal = 0.0;
    double sigma0 = 0.0;
    double eps0 = 0.0;
    double sigmaC = 0.0;
    double deltaEps = 0.0;
    double deltaSigma = 0.0;
    double sigmaK = 0.0;
    
    if (epsK < 0.0) {
      if (direction == 1) {
        eps0 = Math.abs(this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_01).doubleValue());
        sigma0 = Math.abs(this.getMaterialValues().get(FractureMechanicsBasedMaterials.SIGMA_01).doubleValue());
        epsB = Math.abs(this.getMaterialValues(FractureMechanicsBasedMaterials.EPS_B1).doubleValue());
        sigmaFocal = fc;
        epsFocal = fc * eps0 / sigma0 ;
      }

      if (direction == 2) {
        eps0 = Math.abs(this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_02).doubleValue());
        sigma0 = Math.abs(this.getMaterialValues().get(FractureMechanicsBasedMaterials.SIGMA_02).doubleValue());
        epsB = Math.abs(this.getMaterialValues(FractureMechanicsBasedMaterials.EPS_B2).doubleValue());
        sigmaFocal = fc;
        epsFocal = fc * eps0 / sigma0 ;
      }
      
      sigmaC = (0.75 * sigmaFocal * (Math.abs(kappa) - epsB)) / (0.75 * epsFocal + epsB);
      deltaEps = Math.abs(epsK) - Math.abs(kappa);
      deltaSigma = Math.abs(sigmaC * deltaEps / (eps0 + Math.abs(kappa)));
      sigmaK = sigmaC + deltaSigma;  
      sigmaK = sigmaK * -1.0;
    } else {
      sigmaK = this.getSigmaMonotonic(kappa);
    }
    
    return sigmaK;
   
  }
  
  /** Method to obtain the stress on a reload curve.
   * @param eps the current uniaxial strain
   * @param kappa historic variable
   * @return sigma the uniaxial stress
   */
  public double getSigmaReload(double eps, double kappa) {
    
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double ec = -this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    //double sigmaRef = 0.0;
          
    double eD;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.ED) == null) {
      eD = e0 * Math.pow(Math.E, (-kappa / (10.0 * ec)));
    } else {
      eD = this.getMaterialValues().get(FractureMechanicsBasedMaterials.ED).doubleValue();
    }
    
    double sigmaUnloadStarts = this.getSigmaMonotonic(kappa);
 
    //livia 01/04 start
    /*double epsK = kappa * 1.05;
    double sigmaK = this.getSigmaK(epsK, kappa);
    
    if (kappa < 0.0) {
      do {
        epsK = epsK + kappa * 0.01;
        sigmaK = this.getSigmaK(epsK, kappa);
        sigmaRef = this.getSigmaMonotonic(epsK);
      } while (Math.abs(sigmaK - sigmaRef) > Math.abs(this.getSigmaMonotonic(epsK) / 100.0));
              
      kappa = epsK;
      sigmaUnloadStarts = sigmaK;
    }*/
    
    //livia 01/04 end
    
    int direction = this.getMaterialValues(FractureMechanicsBasedMaterials.DIRECTION).intValue();
    
    double epsReloadStarts = eps;
    if (direction == 1 && this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_RELOAD_1) != null) {
      epsReloadStarts = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_RELOAD_1).doubleValue();
    } else if (direction == 2 && this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_RELOAD_2) != null) {
      epsReloadStarts = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_RELOAD_2).doubleValue();
    }

    double sReloadStarts = this.getSigmaUnload(epsReloadStarts, kappa);
    
    if (kappa < 0.0) {
      sReloadStarts = this.getSigmaUnload(epsReloadStarts, kappa / 1.05);
    }
  
    double k = eD * (epsReloadStarts - kappa) / (sReloadStarts - sigmaUnloadStarts);
    double auxEps = ((epsReloadStarts - eps) / (epsReloadStarts - kappa));
    double d = k - 1.0;
    
    double r = k / (k - 1.0);
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.R) == null) {
      r = 0.2 * r; 
      //ATENÇAO, VER SE ESSE 0.2 PODE SER UM NUMERO VARIAVEL AO LONGO DOS CICLOS E TAMBÉM QUAL SERIA O MELHOR VALOR (DADO DE ENTRADA, PARAMETRIZAR?)
    } else {
      double auxR = this.getMaterialValues().get(FractureMechanicsBasedMaterials.R).doubleValue();
      r = r * auxR;
    }
    
    double sigmaReload = 0.0;

    if (auxEps <= 1.0) { 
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
  protected double getPt(double e11) {
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double kRef = this.getMaterialValues(FractureMechanicsBasedMaterials.K_REF).doubleValue();
    double bethaRef = this.getMaterialValues(FractureMechanicsBasedMaterials.BETHA_REF).doubleValue();
    double alpha = this.getMaterialValues(FractureMechanicsBasedMaterials.ALPHA_DAMAGE).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double kSigma = 1 / kRef;
    double kEps = bethaRef;
    double k = e0 * ec / fc;
    double a = 0.0;
    double b = 0.0;
    double c = 0.0;
    double d = 0.0;    
    double kIngraffea = (h * ft) / gf;
    double x = 0.0;
    
    double r;
    //if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.R) == null) {
      r = k / (k - 1.0);
    //} else {
    //  r = this.getMaterialValues().get(FractureMechanicsBasedMaterials.R).doubleValue();
    //}

    // damage
    if (e11 > 0.0) {

      if (Math.abs(e11 - et) <= FractureMechanicsBasedMaterials.getZero()) {
        e11 = et;
      }

      if (e11 < ft / e0) {
        x = e0;
      }
      if (e11 >= ft / e0) {
        x = -alpha * kIngraffea * ft * Math.exp(-kIngraffea * (e11 - et));
      }
    }

    //compression
    if (e11 < 0.0) {
      double auxEps = (e11 / ec);
      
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
      x = ((k * fc) / (ec * auxDenominator)) - (auxNumerator / (ec * Math.pow(auxDenominator, 2.0)));
    }

    if (Math.abs(e11) < FractureMechanicsBasedMaterials.getZero()) {
      x = e0;
    }

    if (Math.abs(x) < FractureMechanicsBasedMaterials.getZero()) {
      x = FractureMechanicsBasedMaterials.getZero();
    }

    return x;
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
    double epsD = kappa;
    double sigmaD = this.getSigmaMonotonic(epsD);
    
    //TEST 27/03 STARTS
    
    double eps0 = 0.0;
    double s0 = 0.0;
    double sFocal = 0.0;
    double epsFocal = 0.0;
    
    if (direction == 1) {
      eps0 = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_01).doubleValue();
      s0 = this.getMaterialValues().get(FractureMechanicsBasedMaterials.SIGMA_01).doubleValue();
      //focal point default - compression or tension resistence
      if (eps > 0.0) { 
        if (sigmaD > 0.75 * ft) {
          sFocal = -ft;
          epsFocal = -ft * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, epsFocal);
        } else if (sigmaD > 0.375 * ft) {
          sFocal = -0.5 * ft;
          epsFocal = - 0.5 * ft * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, epsFocal);
        } else {
          sFocal = -0.125 * ft;
          epsFocal = - 0.125 * ft * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, epsFocal);
        }
      } else {
        if (Math.abs(sigmaD) > Math.abs(0.75 * fc)) {
          sFocal = -fc;
          epsFocal = -fc * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, epsFocal);
        } else if (Math.abs(sigmaD) > Math.abs(0.375 * fc)) {
          sFocal = -0.47 * fc;
          epsFocal = -0.47 * fc * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, epsFocal);
        } else {
          sFocal = -0.2 * fc;
          epsFocal = -0.2 * fc * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, epsFocal);
        }
      }
    } else if (direction == 2) {
      eps0 = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_02).doubleValue();
      s0 = this.getMaterialValues().get(FractureMechanicsBasedMaterials.SIGMA_02).doubleValue();
      if (eps > 0.0) {  
        if (sigmaD > 0.75 * ft) {
          sFocal = -ft;
          epsFocal = -ft * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_2, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_2, epsFocal);
        } else if (sigmaD > 0.375 * ft) {
          sFocal = -0.5 * ft;
          epsFocal = - 0.5 * ft * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, epsFocal);
        } else {
          sFocal = -0.125 * ft;
          epsFocal = - 0.125 * ft * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, epsFocal);
        }
      } else {
        if (Math.abs(sigmaD) > Math.abs(0.75 * fc)) {
          sFocal = -fc;
          epsFocal = -fc * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_2, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_2, epsFocal);
        } else if (Math.abs(sigmaD) > Math.abs(0.375 * fc)) {
          sFocal = -0.47 * fc;
          epsFocal = -0.47 * fc * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_2, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_2, epsFocal);
        } else {
          sFocal = -0.2 * fc;
          epsFocal = -0.2 * fc * eps0 / s0 ;
          this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_2, sFocal);
          this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_2, epsFocal);
        }
      }
    }

    //New focal point B - intersection between the line define with the unloading point and the focal point
    //and the strain axis
    epsFocal = Math.abs(Math.abs(sFocal * kappa) - Math.abs(sigmaD * epsFocal)) / (Math.abs(sigmaD) + Math.abs(sFocal));
    if (kappa < 0.0) {
      epsFocal = epsFocal * -1.0;
    }
    
    sFocal = 0.0;
    
    //TEST 27/03 END
    
    double eD;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.ED) == null) {
      eD = e0 * Math.pow(Math.E, (-kappa / (10.0 * ec)));
    } else {
      eD = this.getMaterialValues().get(FractureMechanicsBasedMaterials.ED).doubleValue();
    }
    
    double k = eD * (epsD - epsFocal) / (sigmaD - sFocal);
    double r = k / (k - 1.0);
    //if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.R) == null) {
      //r = 0.2 * r; 
      //ATENÇAO, VER SE ESSE 0.2 PODE SER UM NUMERO VARIAVEL AO LONGO DOS CICLOS E TAMBÉM QUAL SERIA O MELHOR VALOR (DADO DE ENTRADA, PARAMETRIZAR?)
    //} else {
     // double auxR = this.getMaterialValues().get(FractureMechanicsBasedMaterials.R).doubleValue();
      //r = r * auxR;
    //}
      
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
    double r = k / (k - 1.0);
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.R) == null) {
      r = 0.2 * r; 
      //ATENÇAO, VER SE ESSE 0.2 PODE SER UM NUMERO VARIAVEL AO LONGO DOS CICLOS E TAMBÉM QUAL SERIA O MELHOR VALOR (DADO DE ENTRADA, PARAMETRIZAR?)
    } else {
      double auxR = this.getMaterialValues().get(FractureMechanicsBasedMaterials.R).doubleValue();
      r = r * auxR;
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
  public double getInelasticModulus(double eps) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double fc = -this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = -this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double kRef = this.getMaterialValues(FractureMechanicsBasedMaterials.K_REF).doubleValue();
    double bethaRef = this.getMaterialValues(FractureMechanicsBasedMaterials.BETHA_REF).doubleValue();
    double kSigma = 1 / kRef;
    double kEps = bethaRef;
    double k = e0 * ec / fc;
    double a = 0.0;
    double b = 0.0;
    double c = 0.0;
    double d = 0.0;    
    double iM = 0.0;
    double auxEps = (eps / ec);
    
    double r;
    //if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.R) == null) {
      r = k / (k - 1.0);
    //} else {
    //  r = this.getMaterialValues().get(FractureMechanicsBasedMaterials.R).doubleValue();
    //}

    // Damage
    if (eps > 0.0) {

      if (Math.abs(eps - et) <= FractureMechanicsBasedMaterials.getZero()) {
        eps = et;
      }

      if (eps < ft / e0) {
        iM = 0.0;
      }
      if (eps >= ft / e0) {
        iM = (-this.getPt(eps) / (eps)) + (this.getPs(eps) / (eps));
        iM = iM / e0;
      }
    }

    // Popovics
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

    if (Math.abs(eps) < FractureMechanicsBasedMaterials.getZero()) {
      iM = 0.0;
    }

    if (Math.abs(iM) < FractureMechanicsBasedMaterials.getZero()) {
      iM = FractureMechanicsBasedMaterials.getZero();
    }

    return iM;
  }
  
  /** Method that returns the inelastic modulus on a reload curve.
   * @param eps previous uniaxial strain.
   * @param kappa historic variable.
   * @return iM inelastic modulus.
   */
  public double getAuxInelasticModulusUnload(double eps, double kappa) { //new derivada do dano

    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double iM = 0.0;
  
    iM = this.getAuxPsUnload(eps, kappa) / (eps);
    iM = iM - (this.getAuxPtUnload(eps, kappa) / eps);
    iM = iM / e0;
   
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
    return iM;
  }

  @Override
  protected double getPs(double eps) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double es = 0.0;
    
    es = this.getSigmaMonotonic(eps) / eps;
  
    if (Math.abs(eps) < FractureMechanicsBasedMaterials.getZero()) { 
      es = e0;
    }

    if (Math.abs(es) < FractureMechanicsBasedMaterials.getZero()) {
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
    
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
      
    double es = 0.0;
    es = this.getSigmaUnload(eps, kappa) / eps;
           
    if (Math.abs(es) > e0) {
      es = e0;
    }
    
    if (Math.abs(es) < FractureMechanicsBasedMaterials.getZero()) { // lets es close but different to zero
      es = FractureMechanicsBasedMaterials.getZero();
    }

    return es;
  }
  
  /** Method that returns the secant modulus on a reload curve.
   * @param eps current uniaxial strain.
   * @param kappa historic variable.
   * @return es secant modulus.
   */
  public double getAuxPsReload(double eps, double kappa) {
    
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
  
    double es = 0.0;
    es = this.getSigmaReload(eps, kappa) / eps;
    
    if (Math.abs(es) > e0) {
      es = e0;
    }

    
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
    return auxD;
  }  

}