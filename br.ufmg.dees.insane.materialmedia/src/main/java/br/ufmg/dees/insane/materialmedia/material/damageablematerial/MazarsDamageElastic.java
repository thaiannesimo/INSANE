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

package br.ufmg.dees.insane.materialmedia.material.damageablematerial;

import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FractureMechanicsBasedMaterials;

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class representing Damage Material by Mazars, 1989. See article Continuum Damage Theory -- Application to concrete.
 * by J. Mazars and G. Pijaudier-Cabot - ASCE vol. 115, n. 2, 1989<br>
 * In this article the original Mazars (Mazars's phd theses, 1984) model is revisited. This implementation represents
 * the damage evolution and the material propertis applied in SLFICMMazars.
 * @author Samuel Silva Penna
 * @since May 2009
 */
public class MazarsDamageElastic extends MazarsDamageCyclic implements Serializable {

  private static final long serialVersionUID = 1L;
  
  /** The tension resistance limit of this Material . */
  public static final String KAPPA_0 = "KAPPA_0";

  /**
   * Constructs a Concrete bilinear Material.
   */
  public MazarsDamageElastic() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6, 1));
  }

  /**
   * Constructs a Concrete bilinear Material and sets its keys.
   * @param e0 e0
   * @param ni ni
   * @param aT aT
   * @param aC aC
   * @param bT bT
   * @param bC bC
   * @param ko ko
   */
  public MazarsDamageElastic(double e0, double ni, double aT, double aC, double bT, double bC, double ko) {
    super(e0, ni, aT, aC, bT, bC, ko);
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(7));
  }

  /** Method to calculate sigma Monotonic.
   * @param eps current strain
   * @return sigma current stress
   */
  public double getSigmaMonotonic(double eps) {
    double e0 = this.getMaterialValues(MazarsDamageCyclic.E0).doubleValue();
    double sigma = 0.0;
    double k0 = this.getMaterialValues(MazarsDamageCyclic.KAPPA_0).doubleValue();
    double aT = this.getMaterialValues(MazarsDamageCyclic.ALPHA_T).doubleValue();
    double bT = this.getMaterialValues(MazarsDamageCyclic.BETHA_T).doubleValue();
    double aC = this.getMaterialValues(MazarsDamageCyclic.ALPHA_C).doubleValue();
    double bC = this.getMaterialValues(MazarsDamageCyclic.BETHA_C).doubleValue();
    double alphaTs = this.getMaterialValues(MazarsDamageCyclic.ALPHA_TS).doubleValue();
    double alphaCs = this.getMaterialValues(MazarsDamageCyclic.ALPHA_CS).doubleValue();
    double dSt = this.getDamageS(eps, aT, bT, k0);
    double dSc = this.getDamageS(eps, aC, bC, k0);
    double damage = alphaTs * dSt + alphaCs * dSc;

    sigma = (1.0 - damage) * e0 * eps;
    
    //HashMap<String, Double> inelasticLawValues = new HashMap<String, Double>();
    //this.setInelasticLawValues(inelasticLawValues);
    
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

    double eps0 = this.getEps0();
    double sigma0 = this.getSigma0();
    
    double epsElastic = sigmaUnload * eps0 / sigma0;
    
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
    
    double e0 = this.getMaterialValues(MazarsDamageCyclic.E0).doubleValue();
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
    double e0 = this.getMaterialValues(MazarsDamageCyclic.E0).doubleValue();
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
    double e0 = this.getMaterialValues(MazarsDamageCyclic.E0).doubleValue();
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
    double e0 = this.getMaterialValues(MazarsDamageCyclic.E0).doubleValue();

    double sigmaUnload = this.getSigmaMonotonic(kappa);
    double eps0 = this.getEps0();
    double sigma0 = this.getSigma0();
    
    double epsElastic = sigmaUnload * eps0 / sigma0;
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
    double e0 = this.getMaterialValues(MazarsDamageCyclic.E0).doubleValue();
   
    double sigmaUnload = this.getSigmaMonotonic(kappa);
    double eps0 = this.getEps0();
    double sigma0 = this.getSigma0();
    
    double epsElastic = sigmaUnload * eps0 / sigma0;
    double epsPlastic = kappa - epsElastic;
    
    auxIm = sigmaUnload / (epsElastic * eps);
    auxIm = auxIm + (sigmaUnload * (epsPlastic - eps)) / (epsElastic * eps * eps);
    auxIm = -auxIm / e0;
    
    return auxIm;
  } 
  

}