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
 * A class representing an Exponential Damage law (Peerlings et. al., 1996) with an elastic unload/reload.
 * @author Bruna Caroline Campos
 * @since 24/03/2020
 * @version 24/03/2020
 */
public class DamageLawExponentialElastic extends InelasticLaw implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String DESCRIPTION = "Damage Law Exponential";

  private double alpha;
  private double betha;
  private double kappa;
  private double e0;

  /**
   * Constructs a DamageLaw Exponential.
   */
  public DamageLawExponentialElastic() {
    this.setLabel("DamageLawExponential");
  }

  /**
   * Constructs a DamageLaw Exponential.
   * @param parameters The parameters of the Inelastic Law
   */
  public DamageLawExponentialElastic(HashMap<String, Double> parameters) {
    this.setLabel("DamageLawExponential");
    super.setInelasticLawValues(parameters);

    this.setAlpha(parameters.get(InelasticLaw.ALPHA));
    this.setBetha(parameters.get(InelasticLaw.BETHA));
    this.setKappa(parameters.get(InelasticLaw.KAPPA));
    super.setKappa0(parameters.get(InelasticLaw.KAPPA));
  }

  /**
   * Return the list of parameters default.
   * @return the list of parameters default.
   */
  public static final HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>(3);
    parametersDefault.put(InelasticLaw.ALPHA, 0.999);
    parametersDefault.put(InelasticLaw.BETHA, 1000.0);
    parametersDefault.put(InelasticLaw.KAPPA, 0.000125);
    return parametersDefault;
  }

  /**
   * Constructs a DamageLaw Exponential.
   * @param kappa the kappa to set
   * @param alpha the alpha to set
   * @param betha the betha to set
   */
  public DamageLawExponentialElastic(double kappa, double alpha, double betha) {
    this.setLabel("DamageLawExponential");
    this.setKappa(kappa);
    this.setAlpha(alpha);
    this.setBetha(betha);
    super.setKappa0(kappa);
  }

  public double getSigmaMonotonic(double eps) {
    double e0 = this.getE0();
    double sigma = 0.0;
    
    sigma = (1 - this.getDamage(eps)) * e0 * eps;
    
    HashMap<String, Double> inelasticLawValues = new HashMap<String, Double>();
    /*inelasticLawValues.put(EPS_01, eps);
    inelasticLawValues.put(SIGMA_01, sigma);*/
    this.setInelasticLawValues(inelasticLawValues);
    
   /* if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_01) != null) {
    System.out.println("EPS_01 = " + this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_01).doubleValue());
    }
    
    if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_02) != null) {
    System.out.println("EPS_02 = " + this.getMaterialValues().get(FractureMechanicsBasedMaterials.EPS_02).doubleValue());
    }*/
    
    return sigma;
   
  }

  public double getSigmaUnloadReload(double eps, double kappa) {
    double sigma = 0.0;
  
    double sigmaUnload = this.getSigmaMonotonic(kappa);
    /*double eps0 = this.getInelasticLawValues().get(EPS_01);
    double sigma0 = this.getInelasticLawValues().get(SIGMA_01);*/
    
    double angle = Math.atan(this.getE0());
    double epsElastic = (sigmaUnload * Math.sin(Math.PI/2 - angle))/Math.sin(angle);
    
    //double epsElastic = sigmaUnload * eps0 / sigma0;
    double epsPlastic = kappa - epsElastic;
    
    sigma = (sigmaUnload * (eps - epsPlastic)) / epsElastic;
    
    return sigma;
  }
  
  /** Method that returns the secant modulus on an unload curve.
   * @param eps current uniaxial strain.
   * @param kappa historic variable.
   * @return ps secant modulus.
   */
  public double getAuxPsUnloadReload(double eps, double kappa) {
    
    double e0 = this.getE0();
    double es = 0.0;
    es = this.getSigmaUnloadReload(eps, kappa) / eps;
   
    if (Math.abs(es) > e0) {
      es = e0;
    }
    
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
    double e0 = this.getE0();

    double sigmaUnload = this.getSigmaMonotonic(kappa);
    //double eps0 = this.getInelasticLawValues().get(EPS_01);
    //double sigma0 = this.getInelasticLawValues().get(SIGMA_01);

    //double epsElastic = sigmaUnload * eps0 / sigma0;
    double angle = Math.atan(this.getE0());
    double epsElastic = (sigmaUnload * Math.sin(Math.PI/2 - angle))/Math.sin(angle);
    double epsPlastic = kappa - epsElastic;
    
    auxIm = sigmaUnload / (epsElastic * eps);
    auxIm = auxIm + (sigmaUnload * (epsPlastic - eps)) / (epsElastic * eps * eps);
    auxIm = -auxIm / e0;
    
    return auxIm;
  }  
  
  /** Method that return the auxiliar damage on a reload curve.
   * @param eps current uniaxial strain.
   * @param kappa historic variable.
   * @return auxD auxiliar damage.
   */
  public double getAuxInelasticModulusReload(double eps, double kappa) {
    double auxIm = 0.0;
    double e0 = this.getE0();
   
    double sigmaUnload = this.getSigmaMonotonic(kappa);
    //double eps0 = this.getInelasticLawValues().get(EPS_01);
    //double sigma0 = this.getInelasticLawValues().get(SIGMA_01);

    //double epsElastic = sigmaUnload * eps0 / sigma0;
    double angle = Math.atan(this.getE0());
    double epsElastic = (sigmaUnload * Math.sin(Math.PI/2 - angle))/Math.sin(angle);
    double epsPlastic = kappa - epsElastic;
    
    auxIm = sigmaUnload / (epsElastic * eps);
    auxIm = auxIm + (sigmaUnload * (epsPlastic - eps)) / (epsElastic * eps * eps);
    auxIm = -auxIm / e0;
    
    return auxIm;
  } 

  
  
  
  
  @Override
  public double getDamage(double eps) {
    double w = 0.0;

    if (eps > 0.0) {
      if (eps <= kappa) {
        w = 0.0;
      }
      if (eps > kappa) {
        w = 1 - (kappa / eps) * (1.0 - alpha + alpha * (Math.exp(-betha * (eps - kappa))));
      }
    }
    if (eps < 0.0) {
      w = 0.0;
    }
    if (eps == 0.0) {
      w = 0.0;
    }

    if (this.getDamageThreshold() < w) {
      this.setRateThreshold(this.getRateThreshold() / w);
      w = this.getDamageThreshold();
    }
    return w;
  }

  @Override
  public double getInelasticModulus(double eps) {
    double dw = 0.0;

    if (eps > 0.0) {
      if (eps <= kappa) {
        dw = 0.0;
      }
      if (eps > kappa) {
        // dw = (kappa / Math.pow(eps, 2.0)) * (1.0 - alpha + alpha *
        // Math.exp((-betha * (eps - kappa)))) + (kappa / eps) * (alpha * betha
        // * Math.exp((-betha * (eps - kappa))));
        dw = (kappa / Math.pow(eps, 2.0)) * (1.0 + alpha * ((1 + eps * betha) * Math.exp((-betha * (eps - kappa))) - 1));
      }
    }
    if (eps < 0.0) {
      dw = 0.0;
    }
    if (eps == 0.0) {
      dw = 0.0;
    }

    dw = dw * this.getRateThreshold();

    return dw;
  }

  /**
   * Return the double.
   * @return the alpha the double.
   */
  public double getAlpha() {
    return alpha;
  }

  /**
   * Set the double to alpha.
   * @param alpha the alpha to set
   */
  public void setAlpha(double alpha) {
    this.alpha = alpha;
  }

  /**
   * Return the double.
   * @return the betha the double.
   */
  public double getBetha() {
    return betha;
  }

  /**
   * Set the double to betha.
   * @param betha the betha to set
   */
  public void setBetha(double betha) {
    this.betha = betha;
  }

  /**
   * Return the double.
   * @return the kappa the double.
   */
  public double getKappa() {
    return kappa;
  }

  /**
   * Set the double to kappa.
   * @param kappa the kappa to set
   */
  public void setKappa(double kappa) {
    this.kappa = kappa;
  }

  /**
   * Return the double.
   * @return the e0 the double.
   */
  public double getE0() {
    return e0;
  }

  /**
   * Set the double to kappa.
   * @param kappa the kappa to set
   */
  public void setE0(double e0) {
    this.e0 = e0;
  } 
  
}