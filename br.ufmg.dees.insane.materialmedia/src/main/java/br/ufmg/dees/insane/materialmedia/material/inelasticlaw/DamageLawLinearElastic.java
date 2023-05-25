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

package br.ufmg.dees.insane.materialmedia.material.inelasticlaw;

import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FractureMechanicsBasedMaterials;

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class representing Damage Material of the type Linear with an elastic unload/reload.
 * @author Bruna Caroline, Lívia Ramos
 * @since 09/04/2020
 */
public class DamageLawLinearElastic extends InelasticLaw implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String DESCRIPTION = "Damage Law Linear";

  private double kf;
  private double k0;
  private double e0;
  private double eps0;
  private double sigma0;

  /**
   * Constructs a DamageLaw Linear.
   */
  public DamageLawLinearElastic() {
    this.setLabel("DamageLawLinear");
    super.setKappa0(0.0);
  }

  /**
   * Constructs a DamageLaw Linear.
   * @param parameters The parameters of the Inelastic Law
   */
  public DamageLawLinearElastic(HashMap<String, Double> parameters) {
    this.setLabel("DamageLawLinear");
    super.setInelasticLawValues(parameters);

    this.setKf(parameters.get(InelasticLaw.KF));
    this.setK0(parameters.get(InelasticLaw.K0));
    super.setKappa0(parameters.get(InelasticLaw.K0));
  }

  /**
   * Return the list of parameters default.
   * @return the list of parameters default.
   */
  public static final HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>(2);
    parametersDefault.put(InelasticLaw.KF, 0.00325);
    parametersDefault.put(InelasticLaw.K0, 0.0001);
    return parametersDefault;
  }
  
  /** Method to calculate sigma Monotonic.
   * @param eps current strain
   * @return sigma current stress
   */
  public double getSigmaMonotonic(double eps) {
    double e0 = this.getE0();
    double sigma = 0.0;
    
    sigma = (1 - this.getDamage(eps)) * e0 * eps;
    
    HashMap<String, Double> inelasticLawValues = new HashMap<String, Double>();
    this.setInelasticLawValues(inelasticLawValues);
    
    return sigma;
   
  }

  /** Method to calculate sigma unload and sigma reload.
   * @param eps current strain
   * @param kappa historic variable
   * @return sigma current stress
   */
  public double getSigmaUnloadReload(double eps, double kappa) {
    double sigma = 0.0;
  
    double sigmaUnload = this.getSigmaMonotonic(kappa);

//    double eps0 = this.getEps0();
//    double sigma0 = this.getSigma0();
//    
//    double epsElastic = sigmaUnload * eps0 / sigma0;
//    
//    double epsPlastic = kappa - epsElastic;
//    
//    sigma = (sigmaUnload * (eps - epsPlastic)) / epsElastic;
    
    sigma = sigmaUnload - (kappa - eps) * e0;
    
    return sigma;
  }
  
  /** Method that returns the secant modulus on an unload curve.
   * @param eps current uniaxial strain.
   * @param kappa historic variable.
   * @return ps secant modulus.
   */
  public double getAuxPsUnloadReload(double eps, double kappa) {
    
    //double e0 = this.getE0();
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
    double e0 = this.getE0();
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
    double e0 = this.getE0();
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
    double auxIm = 0.0;
    double tol = 0.000000001;

    double sigmaUnload = this.getSigmaMonotonic(kappa);
//    double eps0 = this.getEps0();
//    double sigma0 = this.getSigma0();
//    
//    double epsElastic = sigmaUnload * eps0 / sigma0;
//    double epsPlastic = kappa - epsElastic;
//    
//    auxIm = sigmaUnload / (epsElastic * eps);
//    auxIm = auxIm + (sigmaUnload * (epsPlastic - eps)) / (epsElastic * eps * eps);
//    auxIm = -auxIm / e0;
    
    if(Math.abs(eps) <= tol) {
      auxIm = 0.0;
    } else { 
        auxIm = sigmaUnload / (eps * eps * e0);
        auxIm = auxIm - (kappa / (eps * eps));
    }
    
    return auxIm;
  }  
  
  /** Method that return the auxiliar damage on a reload curve.
   * @param eps current uniaxial strain.
   * @param kappa historic variable.
   * @return auxD auxiliar damage.
   */
  public double getAuxInelasticModulusReload(double eps, double kappa) {
    double auxIm = 0.0;
    double tol = 0.000000001;
   
    double sigmaUnload = this.getSigmaMonotonic(kappa);
//    double eps0 = this.getEps0();
//    double sigma0 = this.getSigma0();
//    
//    double epsElastic = sigmaUnload * eps0 / sigma0;
//    double epsPlastic = kappa - epsElastic;
//    
//    auxIm = sigmaUnload / (epsElastic * eps);
//    auxIm = auxIm + (sigmaUnload * (epsPlastic - eps)) / (epsElastic * eps * eps);
//    auxIm = -auxIm / e0;
    
    if(Math.abs(eps) <= tol) {
      auxIm = 0.0;
    } else { 
        auxIm = sigmaUnload / (eps * eps * e0);
        auxIm = auxIm - (kappa / (eps * eps));
    }
    
    return auxIm;
  } 

  @Override
  public double getDamage(double e11) {
    double w = 0.0;

    if (e11 > k0) {
      if (e11 > 0.0) {
        w = (kf / (kf - k0)) * (1.0 - (k0 / e11));
      }
      if (e11 == 0.0) {
        w = 0.0;
      }
    }
    if (e11 > kf) {
      w = 1.0 - InelasticLaw.ZERO;
    }

    if (this.getDamageThreshold() < w) {
      this.setRateThreshold(this.getRateThreshold() / w);
      w = this.getDamageThreshold();
    }

    if (Math.abs(w) == 0.0) {
      this.setEps0(e11);
      this.setSigma0(e11 * e0);
    } 

    return w;
  }

  @Override
  public double getInelasticModulus(double e11) {
    double dw = 0.0;

    if (e11 > k0) {
      if (e11 > 0.0) {
        dw = (kf / (kf - k0)) * ((k0 / (e11 * e11)));
      }
      if (Math.abs(e11) < InelasticLaw.ZERO) {
        dw = 0.0;
      }
      if (Math.abs(dw) < InelasticLaw.ZERO) {
        dw = InelasticLaw.ZERO;
      }
    }
    if (e11 > kf) {
      dw = 0.0;
    }

    dw = dw * this.getRateThreshold();

    return dw;
  }

  /**
   * Return the double.
   * @return the kf the double.
   */
  public double getKf() {
    return kf;
  }

  /**
   * Set the double to kf.
   * @param kf the kf to set
   */
  public void setKf(double kf) {
    this.kf = kf;
  }

  /**
   * Return the double.
   * @return the k0 the double.
   */
  public double getK0() {
    return k0;
  }

  /**
   * Set the double to k0.
   * @param k0 the k0 to set
   */
  public void setK0(double k0) {
    this.k0 = k0;
  }
  
  /**
   * Return the double.
   * @return the e0 the double.
   */
  public double getE0() {
    return e0;
  }

  /**
   * Set the double to E0.
   * @param e0 to set
   */
  public void setE0(double e0) {
    this.e0 = e0;
  }

  /** Return the eps linear eps0.
   * @return eps0
   */
  public double getEps0() {
    return eps0;
  }

  /** Set the double eps linear eps0.
   * @param eps0 eps linear
   */
  public void setEps0(double eps0) {
    this.eps0 = eps0;
  }

  /** Return the sigma linear sigma0.
   * @return sigma0
   */
  public double getSigma0() {
    return sigma0;
  }

  /** Set the double sigma linear sigma0.
   * @param sigma0 sigma linear
   */
  public void setSigma0(double sigma0) {
    this.sigma0 = sigma0;
  }

  @Override
  public double getDamageLawDissipatedEnergy(double e0, double length, double epsCr, double ft, double dcr) {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public double getFunctionForEpsCrBisection(double value, double criticalDamage) {
    // TODO Auto-generated method stub
    return 0;
  } 

}