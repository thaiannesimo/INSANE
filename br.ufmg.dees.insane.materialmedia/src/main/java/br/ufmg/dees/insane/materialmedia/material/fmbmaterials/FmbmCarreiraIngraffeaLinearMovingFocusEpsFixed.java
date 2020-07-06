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
 * A class representing Concrete with Ingrafea tension law and Carreira compression law with a linear unload/reload using moving focus.
 * @author Livia Ramos
 * @since 05/04/2020
 */
public class FmbmCarreiraIngraffeaLinearMovingFocusEpsFixed extends FractureMechanicsBasedMaterials implements Serializable, Documentable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Concrete Carreira Material in compression and Ingraffea Material in tension.
   */
  public FmbmCarreiraIngraffeaLinearMovingFocusEpsFixed() {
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
  public FmbmCarreiraIngraffeaLinearMovingFocusEpsFixed(double e0, double ni, double lc, double gf, double fc, double ft, double ec, double bth) {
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
  }
  
  /** Method that returns sigma monotonic.
   * @param e11 strain.
   * @return sigma monotonic stress.
   */
  public double getSigmaMonotonic(double e11) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    int direction = this.getMaterialValues(FractureMechanicsBasedMaterials.DIRECTION).intValue();
    double k = (h * ft) / gf;
    double sigma = 0.0;
    double et = ft / e0;

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }

    // tension law Ingrafea
    if (e11 > 0.0) {
      if (e11 < ft / e0) {
        sigma = e0 * e11;
      }
      if (e11 >= ft / e0) {
        sigma = (ft * Math.exp(-k * (e11 - et)));
      }
    }

    // Carreira
    if (e11 < 0.0) {
      sigma = - ((fc * kc * (-e11 / ec)) / (kc - 1.0 + Math.pow((-e11 / ec), kc)));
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

  /**  Method that returns sigma unload/reload.
   * @param eps current strain.
   * @param kappa historical variable.
   * @return sigma stress on unload or reload.
   */
  public double getSigmaUnloadReload(double eps, double kappa) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();   
    int direction = this.getMaterialValues(FractureMechanicsBasedMaterials.DIRECTION).intValue();
    
    double sFocal = 0.0;
    double epsFocal = 0.0;
    double sigma0 = 0.0;
    double eps0 = 0.0;
    double epsMax = 0.0;
    double sigmaUnloadStarts = this.getSigmaMonotonic(kappa);
    
    if (direction == 1) {
      eps0 = this.getMaterialValues(FractureMechanicsBasedMaterials.EPS_01).doubleValue();
      sigma0 = this.getMaterialValues(FractureMechanicsBasedMaterials.SIGMA_01).doubleValue();
      epsMax = this.getMaterialValues(FractureMechanicsBasedMaterials.EPS_MAX1).doubleValue();
      if (Math.abs(eps) > Math.abs(epsMax)) {
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_MAX1, eps);
        epsMax = eps;
      }
      //focal point default - compression or tension resistence
      if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_1) == null && this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_1) == null) {
        epsFocal = kappa - (sigmaUnloadStarts * eps0 / sigma0);
        this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, sFocal);
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, epsFocal);
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_PREV1, epsFocal);
      //focal point as an input
      } else {
        sFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_1).doubleValue();
        epsFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_1).doubleValue();
      }
    } else if (direction == 2) {
      eps0 = this.getMaterialValues(FractureMechanicsBasedMaterials.EPS_02).doubleValue();
      sigma0 = this.getMaterialValues(FractureMechanicsBasedMaterials.SIGMA_02).doubleValue();
      epsMax = this.getMaterialValues(FractureMechanicsBasedMaterials.EPS_MAX2).doubleValue();
      if (Math.abs(eps) > Math.abs(epsMax)) {
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_MAX2, eps);
        epsMax = eps;
      }
      //focal point default - compression or tension resistence
      if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_2) == null && this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_2) == null) {
        epsFocal = kappa - (sigmaUnloadStarts * eps0 / sigma0);
        this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_2, sFocal);
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_2, epsFocal);
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_PREV2, epsFocal);
      //focal point as an input
      } else {
        sFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_2).doubleValue();
        epsFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_2).doubleValue();
      }
    }
    
    double deltaKappaEps = kappa - eps;
    
    double degradation = (epsMax - kappa) / (epsMax - epsFocal);
    double degradedModulus = degradation * e0;
    
    double deltaSigma = degradedModulus * (deltaKappaEps);
    
    double epsFocalCurrent = kappa - ((sigmaUnloadStarts * (deltaKappaEps)) / deltaSigma);
    double epsFocalPrevious = 0.0;
    
    if (direction == 1) {
      epsFocalPrevious = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_PREV1).doubleValue();
    } else if (direction == 2) {
      epsFocalPrevious = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_PREV2).doubleValue();
    }
    
    if (Math.abs(epsFocalCurrent) < Math.abs(epsFocalPrevious) || Math.abs(degradedModulus) < this.getPs(kappa)) {
      epsFocalCurrent = epsFocalPrevious;
      degradedModulus = sigmaUnloadStarts / (kappa - epsFocalCurrent);
      deltaSigma = degradedModulus * (deltaKappaEps);
    } else {
      if (direction == 1) {
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_PREV1, epsFocalCurrent);
      } else if (direction == 2) {
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_PREV2, epsFocalCurrent);
      }
    }
    
    double sigma = sigmaUnloadStarts - deltaSigma;
    
    return sigma;
  }
  
  /** Method that returns the secant modulus on an unload curve.
   * @param eps current uniaxial strain.
   * @param kappa historic variable.
   * @return ps secant modulus.
   */
  public double getAuxPsUnloadReload(double eps, double kappa) {
    
    //double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double es = 0.0;
    es = this.getSigmaUnloadReload(eps, kappa) / eps;
   
    /*if (Math.abs(es) > e0) { //commenting this to permit the unload to go through the 4th quadrant
    es = e0;
  }*/
    
    if (Math.abs(es) < FractureMechanicsBasedMaterials.getZero()) { // lets es close but different to zero
      es = FractureMechanicsBasedMaterials.getZero();
    }

    return es;
  }
  
  /** Method that return the auxiliar damage on an unload curve.
   * @param eps current uniaxial strain.
   * @param kappa historic variable.
   * @return auxD auxiliar damage.
   */
  public double getAuxDamageUnload(double eps, double kappa) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double auxD = 0.0;
    
    auxD = 1 - (this.getAuxPsUnloadReload(eps, kappa) / e0);
    return auxD;
  }  
  
  /** Method that return the auxiliar damage on a reload curve.
   * @param eps current uniaxial strain.
   * @param kappa historic variable.
   * @return auxD auxiliar damage.
   */
  public double getAuxDamageReload(double eps, double kappa) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double auxD = 0.0;
    
    auxD = 1 - (this.getAuxPsUnloadReload(eps, kappa) / e0);
    return auxD;
  } 

  /** Method that return the auxiliar damage on an unload curve.
   * @param eps current uniaxial strain.
   * @param kappa historic variable.
   * @return auxD auxiliar damage.
   */
  public double getAuxInelasticModulusUnload(double eps, double kappa) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();   
    int direction = this.getMaterialValues(FractureMechanicsBasedMaterials.DIRECTION).intValue();
    
    double sFocal = 0.0;
    double epsFocal = 0.0;
    double sigma0 = 0.0;
    double eps0 = 0.0;
    double epsMax = 0.0;
    double sigmaUnloadStarts = this.getSigmaMonotonic(kappa);
       
    if (direction == 1) {
      eps0 = this.getMaterialValues(FractureMechanicsBasedMaterials.EPS_01).doubleValue();
      sigma0 = this.getMaterialValues(FractureMechanicsBasedMaterials.SIGMA_01).doubleValue();
      epsMax = this.getMaterialValues(FractureMechanicsBasedMaterials.EPS_MAX1).doubleValue();
      if (Math.abs(eps) > Math.abs(epsMax)) {
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_MAX1, eps);
        epsMax = eps;
      }
      //focal point default - compression or tension resistence
      if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_1) == null && this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_1) == null) {
        epsFocal = kappa - (sigmaUnloadStarts * eps0 / sigma0);
        this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, sFocal);
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, epsFocal);
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_PREV1, epsFocal);
      //focal point as an input
      } else {
        sFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_1).doubleValue();
        epsFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_1).doubleValue();
      }
    } else if (direction == 2) {
      eps0 = this.getMaterialValues(FractureMechanicsBasedMaterials.EPS_02).doubleValue();
      sigma0 = this.getMaterialValues(FractureMechanicsBasedMaterials.SIGMA_02).doubleValue();
      epsMax = this.getMaterialValues(FractureMechanicsBasedMaterials.EPS_MAX2).doubleValue();
      if (Math.abs(eps) > Math.abs(epsMax)) {
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_MAX2, eps);
        epsMax = eps;
      }
      //focal point default - compression or tension resistence
      if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_2) == null && this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_2) == null) {
        epsFocal = kappa - (sigmaUnloadStarts * eps0 / sigma0);
        this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_2, sFocal);
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_2, epsFocal);
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_PREV2, epsFocal);
      //focal point as an input
      } else {
        sFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_2).doubleValue();
        epsFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_2).doubleValue();
      }
    }
    
    double deltaKappaEps = kappa - eps;
    
    double degradation = (epsMax - kappa) / (epsMax - epsFocal);
    double degradedModulus = degradation * e0;
    
    double deltaSigma = degradedModulus * (deltaKappaEps);
    
    double epsFocalCurrent = kappa - ((sigmaUnloadStarts * (deltaKappaEps)) / deltaSigma);
    double epsFocalPrevious = 0.0;
    
    if (direction == 1) {
      epsFocalPrevious = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_PREV1).doubleValue();
    } else if (direction == 2) {
      epsFocalPrevious = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_PREV2).doubleValue();
    }
    
    if (Math.abs(epsFocalCurrent) < Math.abs(epsFocalPrevious) || Math.abs(degradedModulus) < this.getPs(kappa)) {
      epsFocalCurrent = epsFocalPrevious;
      degradedModulus = sigmaUnloadStarts / (kappa - epsFocalCurrent);
      deltaSigma = degradedModulus * (deltaKappaEps);
    } else {
      if (direction == 1) {
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_PREV1, epsFocalCurrent);
      } else if (direction == 2) {
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_PREV2, epsFocalCurrent);
      }
    }
            
    double auxIm = - sigmaUnloadStarts / (eps * eps);
    auxIm = auxIm + ((degradedModulus * kappa) / (eps * eps));
    auxIm = -auxIm / e0;
       
    return auxIm;
  }  
  
  /** Method that return the auxiliar damage on a reload curve.
   * @param eps current uniaxial strain.
   * @param kappa historic variable.
   * @return auxD auxiliar damage.
   */
  public double getAuxInelasticModulusReload(double eps, double kappa) {
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();   
    int direction = this.getMaterialValues(FractureMechanicsBasedMaterials.DIRECTION).intValue();
    
    double sFocal = 0.0;
    double epsFocal = 0.0;
    double sigma0 = 0.0;
    double eps0 = 0.0;
    double epsMax = 0.0;
    double sigmaUnloadStarts = this.getSigmaMonotonic(kappa);
       
    if (direction == 1) {
      eps0 = this.getMaterialValues(FractureMechanicsBasedMaterials.EPS_01).doubleValue();
      sigma0 = this.getMaterialValues(FractureMechanicsBasedMaterials.SIGMA_01).doubleValue();
      epsMax = this.getMaterialValues(FractureMechanicsBasedMaterials.EPS_MAX1).doubleValue();
      if (Math.abs(eps) > Math.abs(epsMax)) {
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_MAX1, eps);
        epsMax = eps;
      }
      //focal point default - compression or tension resistence
      if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_1) == null && this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_1) == null) {
        epsFocal = kappa - (sigmaUnloadStarts * eps0 / sigma0);
        this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, sFocal);
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, epsFocal);
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_PREV1, epsFocal);
      //focal point as an input
      } else {
        sFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_1).doubleValue();
        epsFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_1).doubleValue();
      }
    } else if (direction == 2) {
      eps0 = this.getMaterialValues(FractureMechanicsBasedMaterials.EPS_02).doubleValue();
      sigma0 = this.getMaterialValues(FractureMechanicsBasedMaterials.SIGMA_02).doubleValue();
      epsMax = this.getMaterialValues(FractureMechanicsBasedMaterials.EPS_MAX2).doubleValue();
      if (Math.abs(eps) > Math.abs(epsMax)) {
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_MAX2, eps);
        epsMax = eps;
      }
      //focal point default - compression or tension resistence
      if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_2) == null && this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_2) == null) {
        epsFocal = kappa - (sigmaUnloadStarts * eps0 / sigma0);
        this.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_2, sFocal);
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_2, epsFocal);
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_PREV2, epsFocal);
      //focal point as an input
      } else {
        sFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.S_FOCAL_2).doubleValue();
        epsFocal = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_2).doubleValue();
      }
    }
    
    double deltaKappaEps = kappa - eps;
    
    double degradation = (epsMax - kappa) / (epsMax - epsFocal);
    double degradedModulus = degradation * e0;
    
    double deltaSigma = degradedModulus * (deltaKappaEps);
    
    double epsFocalCurrent = kappa - ((sigmaUnloadStarts * (deltaKappaEps)) / deltaSigma);
    double epsFocalPrevious = 0.0;
    
    if (direction == 1) {
      epsFocalPrevious = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_PREV1).doubleValue();
    } else if (direction == 2) {
      epsFocalPrevious = this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_FOCAL_PREV2).doubleValue();
    }
    
    if (Math.abs(epsFocalCurrent) < Math.abs(epsFocalPrevious) || Math.abs(degradedModulus) < this.getPs(kappa) ) {
      epsFocalCurrent = epsFocalPrevious;
      degradedModulus = sigmaUnloadStarts / (kappa - epsFocalCurrent);
      deltaSigma = degradedModulus * (deltaKappaEps);
    } else {
      if (direction == 1) {
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_PREV1, epsFocalCurrent);
      } else if (direction == 2) {
        this.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_PREV2, epsFocalCurrent);
      }
    }
            
    double auxIm = - sigmaUnloadStarts / (eps * eps);
    auxIm = auxIm + ((degradedModulus * kappa) / (eps * eps));
    auxIm = -auxIm / e0;
       
    return auxIm;
  } 
  
 
  @Override
  protected double getPt(double e11) {
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double k = (h * ft) / gf;
    double x = 0.0;

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }

    // Ingrafea
    if (e11 > 0.0) {

      if (Math.abs(e11 - et) <= FractureMechanicsBasedMaterials.getZero()) {
        e11 = et;
      }

      if (e11 < ft / e0) {
        x = e0;
      }
      if (e11 >= ft / e0) {
        x = -k * ft * Math.exp(-k * (e11 - et));
      }
    }

    // Carreira
    if (e11 < 0) {
      x = (fc * kc / ec) * (((-kc * Math.pow((-e11 / ec), kc)) / Math.pow((kc - 1.0 + Math.pow((-e11 / ec), kc)), 2.0)) + 1.0 / (kc - 1.0 + Math.pow((-e11 / ec), kc)));
    }

    if (Math.abs(e11) < FractureMechanicsBasedMaterials.getZero()) {
      x = e0;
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
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    double k = (h * ft) / gf;
    double x = 0.0;

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }

    // Ingrafea
    if (e11 > 0.0) {

      if (Math.abs(e11 - et) <= FractureMechanicsBasedMaterials.getZero()) {
        e11 = et;
      }

      if (e11 < ft / e0) {
        x = 0.0;
      }
      if (e11 >= ft / e0) {
        x = (ft * Math.exp(-k * (e11 - et))) / (e0 * (e11 * e11)) + ((k * ft * Math.exp(-k * (e11 - et))) / (e0 * e11));
      }
    }

    // Carreira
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
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    /*double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double k = (h * ft) / gf;*/
    double x = 0.0;
    /*double et = ft / e0;

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }

    // tension law Ingrafea
    if (e11 > 0.0) {
      if (e11 < ft / e0) {
        x = e0;
      }
      if (e11 >= ft / e0) {
        x = (ft * Math.exp(-k * (e11 - et))) / e11;
      }
    }

    // Carreira
    if (e11 < 0.0) {
      x = ((fc * kc * (-e11 / ec)) / (kc - 1.0 + Math.pow((-e11 / ec), kc))) / -e11;
    }*/
    
    x = this.getSigmaMonotonic(e11) / e11;
  
    if (Math.abs(e11) < FractureMechanicsBasedMaterials.getZero()) { //?????????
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
    /*double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
    double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
    double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
    double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
    double k = (h * ft) / gf;*/
    double x = 0.0;
    /*double et = ft / e0;
    this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);

    double kc;
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
      kc = 1.0 / (1.0 - (fc / (e0 * ec)));
    } else {
      kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
    }

    // tension law Ingrafea
    if (e11 > 0.0) {
      if (e11 < ft / e0) {
        x = 0.0;
      }
      if (e11 >= ft / e0) {
        x = 1.0 - ((1.0 / (e0 * e11)) * (ft * Math.exp(-k * (e11 - et))));
      }
    }

    // Carreira
    if (e11 < 0.0) {
      x = 1.0 - (1.0 / (e0 * (-e11))) * ((fc * kc * ((-e11) / (ec))) / (kc - 1.0 + Math.pow((-e11) / ec, kc)));
    }*/
    
    x = 1.0 - (this.getPs(e11) / e0);

    if (Math.abs(e11) < FractureMechanicsBasedMaterials.getZero()) {
      x = 0.0;
    }

    if (Math.abs(x) < FractureMechanicsBasedMaterials.getZero()) {
      x = FractureMechanicsBasedMaterials.getZero();
    }

    return x;
  }
  
}