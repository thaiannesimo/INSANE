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
 * A class representing Damage Material of the type Continuum Polynomial based on Carreira and Chu(1985/1986)
 * stress-strain law with an elastic unload/reload.
 * @author Bruna Caroline, Livia Ramos
 * @since 04/05/2020
 */
public class DamageLawContinuumPolynomialLinearFocus extends InelasticLaw implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String DESCRIPTION = "Damage Law Continuum Polynomial Using Linear Focus in Unload and Reload Regime";

  private double tLim;
  private double dLim;
  private double eEq;
  private double e0;
  private double epsFocus;
  private double sigmaFocus;

  /**
   * Constructs a DamageLaw Continuum Polynomial.
   */
  public DamageLawContinuumPolynomialLinearFocus() {
    this.setLabel("DamageLawContinuumPolynomialLinearFocus");
    super.setKappa0(0.0);
  }

  /**
   * Constructs a DamageLaw Continuum Polynomial.
   * @param parameters The parameters of the Inelastic Law
   */
  public DamageLawContinuumPolynomialLinearFocus(HashMap<String, Double> parameters) {
    this.setLabel("DamageLawContinuumPolynomialLinearFocus");
    super.setInelasticLawValues(parameters);

    this.setTLim(parameters.get(InelasticLaw.TLIM));
    this.setDLim(parameters.get(InelasticLaw.DLIM));
    super.setKappa0(parameters.get(InelasticLaw.DLIM));
    this.setEeq(parameters.get(InelasticLaw.EEQ));
  }

  /**
   * Return the list of parameters default.
   * @return the list of parameters default.
   */
  public static final HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> parametersDefault = new HashMap<String, Double>(3);
    parametersDefault.put(InelasticLaw.TLIM, 1.95);
    parametersDefault.put(InelasticLaw.DLIM, 0.00024);
    parametersDefault.put(InelasticLaw.EEQ, 16666.67);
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
	    
	    double sFocal = this.getSigmaFocus();
	    double epsFocal = this.getEpsFocus();

	    double sigmaUnload = this.getSigmaMonotonic(kappa);
	    
	    sigma = sigmaUnload - (((sigmaUnload - sFocal) * (kappa - eps)) / (kappa - epsFocal));
	    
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

	  if(Math.abs(eps) <= tol) {
	    auxIm = 0.0;
	  } else { 
	    double e0 = this.getE0();
	   
	    double sFocal = this.getSigmaFocus();
	    double epsFocal = this.getEpsFocus();
	        
	    double sigmaUnload = this.getSigmaMonotonic(kappa);
	       
	    auxIm = sigmaUnload - (((kappa - eps) * (sigmaUnload - sFocal)) / (kappa - epsFocal));
	    auxIm = (auxIm / (eps * eps)) - ((sigmaUnload - sFocal) / (eps * (kappa - epsFocal)));
	    auxIm = auxIm / e0;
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

	  if(Math.abs(eps) <= tol) {
	    auxIm = 0.0;
	  } else { 
	    double e0 = this.getE0();
	   
	    double sFocal = this.getSigmaFocus();
	    double epsFocal = this.getEpsFocus();
	        
	    double sigmaUnload = this.getSigmaMonotonic(kappa);
	       
	    auxIm = sigmaUnload - (((kappa - eps) * (sigmaUnload - sFocal)) / (kappa - epsFocal));
	    auxIm = (auxIm / (eps * eps)) - ((sigmaUnload - sFocal) / (eps * (kappa - epsFocal)));
	    auxIm = auxIm / e0;
	  }
	    
	    return auxIm;
  } 
  
  @Override
  public double getDamage(double e11) {
    double k = 1.0 / (1.0 - (tLim / (eEq * dLim)));
    double w = 0.0;

    if (e11 > 0.0) {
      w = 1.0 - (1.0 / (eEq * (e11))) * ((tLim * k * (e11 / dLim)) / (k - 1.0 + Math.pow(e11 / dLim, k)));
    }
    if (e11 == 0.0) {
      w = 0.0;
    }

    if (this.getDamageThreshold() < w) {
      this.setRateThreshold(this.getRateThreshold() / w);
      w = this.getDamageThreshold();
    }
    
    return w;
  }

  @Override
  public double getInelasticModulus(double e11) {
    double k = 1.0 / (1.0 - (tLim / (eEq * dLim)));
    double dw = 0.0;

    if (e11 > 0.0) {
      dw = (tLim * (k * k) * Math.pow(e11 / dLim, k - 1.0)) / (eEq * (dLim * dLim) * Math.pow(k - 1.0 + Math.pow((e11) / dLim, k), 2));
    }
    if (Math.abs(e11) < InelasticLaw.ZERO) {
      dw = 0.0;
    }
    if (Math.abs(dw) < InelasticLaw.ZERO) {
      dw = InelasticLaw.ZERO;
    }

    dw = dw * this.getRateThreshold();

    return dw;
  }

  /**
   * Return the double.
   * @return the fLim the double.
   */
  public double getTLim() {
    return tLim;
  }

  /**
   * Set the double to fLim.
   * @param fLim the fLim to set
   */
  public void setTLim(double fLim) {
    this.tLim = fLim;
  }

  /**
   * Return the double.
   * @return the dLim the double.
   */
  public double getDLim() {
    return dLim;
  }

  /**
   * Set the double to dLim.
   * @param dLim the dLim to set
   */
  public void setDLim(double dLim) {
    this.dLim = dLim;
  }

  /**
   * Return the double.
   * @return the eEq the double.
   */
  public double getEeq() {
    return eEq;
  }

  /**
   * Set the double to eEq.
   * @param eEq the eEq to set
   */
  public void setEeq(double eEq) {
    this.eEq = eEq;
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

public double getEpsFocus() {
	return epsFocus;
}

public void setEpsFocus(double epsFocus) {
	this.epsFocus = epsFocus;
}

public double getSigmaFocus() {
	return sigmaFocus;
}

public void setSigmaFocus(double sigmaFocus) {
	this.sigmaFocus = sigmaFocus;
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