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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UcmSingleLoadingFunction;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmMazars;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmSiDamageMazarsCrackCsda;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.MazarsDamageCyclic;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing Damage Material by Mazars, 1989. See article Continuum Damage Theory -- Application to concrete.
 * by J. Mazars and G. Pijaudier-Cabot - ASCE vol. 115, n. 2, 1989<br>
 * In this article the original Mazars (Mazars's phd theses, 1984) model is revisited. This implementation represents
 * the damage evolution and the material propertis applied in SLFICMMazars.
 * @author Samuel Silva Penna
 * @since May 2009
 */
public class MazarsDamageElastic extends Material implements MazarsDamageCyclic, Damageable, Serializable {

  private static final long serialVersionUID = 1L;

  /* The keys of the Map. */

  /** The initial modulus of elasticity of this Material. */
  public static final String E0 = "E0";

  /** The secante damage value. */
  public static final String W1 = "W1";

  /** The tangent damage value. */
  public static final String DW1 = "DW1";

  /** The damage value. */
  public static final String W2 = "W2";

  /** The Retention Coeficient . */
  public static final String BTH = "Bth";

  /** The tension resistance limit of this Material . */
  public static final String KAPPA_0 = "KAPPA_0";

  /** The tension resistance limit of this Material . */
  public static final String KAPPA_0_T = "KAPPA_0_T";

  /** The tension resistance limit of this Material . */
  public static final String KAPPA_0_C = "KAPPA_0_C";

  /** The tension stretch limit of this Material. */
  public static final String ALPHA = "Aph";
  public static final String ALPHA_T = "Aph_T";
  public static final String ALPHA_C = "Aph_C";

  /** The tension stretch limit of this Material. */
  public static final String BETHA = "BETHA";

  /** The tension stretch limit of this Material. */
  public static final String BETHA_T = "BETHA_T";

  public static final String BETHA_C = "BETHA_C";

  /** The zero value of this Material. */
  private static final double ZERO = 0.000000001;
  
  private double eps0;
  private double sigma0;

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
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(7));
    this.setMaterialValues(MazarsDamageElastic.E0, e0);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(MazarsDamageElastic.ALPHA_T, aT);
    this.setMaterialValues(MazarsDamageElastic.ALPHA_C, aC);
    this.setMaterialValues(MazarsDamageElastic.BETHA_T, bT);
    this.setMaterialValues(MazarsDamageElastic.BETHA_C, bC);
    // this.setMaterialValues(MazarsDamage.ALPHA, alpha);
    // this.setMaterialValues(MazarsDamage.BETHA, betha);
    this.setMaterialValues(MazarsDamageElastic.KAPPA_0, ko);
  }

  /** Method to calculate sigma Monotonic.
   * @param eps current strain
   * @return sigma current stress
   */
  public double getSigmaMonotonic(double eps) {
    double e0 = this.getMaterialValues(MazarsDamageElastic.E0).doubleValue();
    double sigma = 0.0;
    
    sigma = (1 - this.getDamage(eps)) * e0 * eps;
    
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
    
    double e0 = this.getMaterialValues(MazarsDamageElastic.E0).doubleValue();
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
    double e0 = this.getMaterialValues(MazarsDamageElastic.E0).doubleValue();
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
    double e0 = this.getMaterialValues(MazarsDamageElastic.E0).doubleValue();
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
    double e0 = this.getMaterialValues(MazarsDamageElastic.E0).doubleValue();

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
    double e0 = this.getMaterialValues(MazarsDamageElastic.E0).doubleValue();
   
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
  
  @Override
  public IMatrix getPt() {
    return getPs();
  }

  @Override
  public IMatrix getPt(IMatrix mat) {
    return getPs();
  }

  @Override
  public IMatrix getPs() {
    IMatrix ps = new IMatrix(6, 6);
    double e0 = this.getMaterialValues(MazarsDamageElastic.E0).doubleValue();
    double e1 = e0;
    double e2 = e0;
    double e3 = e0;
    double v = this.getMaterialValues(MazarsDamageElastic.POISSON).doubleValue();
    double g12 = (e0 * e1 * e2) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
    double g13 = (e0 * e1 * e3) / (e0 * e1 + e0 * e3 + 2.0 * v * e1 * e3);
    double g23 = (e0 * e2 * e3) / (e0 * e2 + e0 * e3 + 2.0 * v * e2 * e3);

    ps.setElement(0, 0, e1);
    ps.setElement(0, 1, v);
    ps.setElement(0, 2, v);
    ps.setElement(1, 0, v);
    ps.setElement(1, 1, e2);
    ps.setElement(1, 2, v);
    ps.setElement(2, 0, v);
    ps.setElement(2, 1, v);
    ps.setElement(2, 2, e3);
    ps.setElement(3, 3, g12);
    ps.setElement(4, 4, g13);
    ps.setElement(5, 5, g23);

    return ps;
  }

  @Override
  public IMatrix getPs(IMatrix mat) {
    IMatrix ps = new IMatrix(6, 6);
    double e0 = this.getMaterialValues(MazarsDamageElastic.E0).doubleValue();
    double e1 = e0;
    double e2 = e0;
    double e3 = e0;
    double v = this.getMaterialValues(MazarsDamageElastic.POISSON).doubleValue();
    double g12 = (e0 * e1 * e2) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
    double g13 = (e0 * e1 * e3) / (e0 * e1 + e0 * e3 + 2.0 * v * e1 * e3);
    double g23 = (e0 * e2 * e3) / (e0 * e2 + e0 * e3 + 2.0 * v * e2 * e3);

    ps.setElement(0, 0, e1);
    ps.setElement(0, 1, v);
    ps.setElement(0, 2, v);
    ps.setElement(1, 0, v);
    ps.setElement(1, 1, e2);
    ps.setElement(1, 2, v);
    ps.setElement(2, 0, v);
    ps.setElement(2, 1, v);
    ps.setElement(2, 2, e3);
    ps.setElement(3, 3, g12);
    ps.setElement(4, 4, g13);
    ps.setElement(5, 5, g23);

    return ps;
  }

  /**
   * Return an specified secant material properties.
   * @param eps equivalente strain.
   * @return an secant material properties
   */
  public double getDamage(double eps) {
    double alpha = this.getMaterialValues(MazarsDamageElastic.ALPHA).doubleValue();
    double betha = this.getMaterialValues(MazarsDamageElastic.BETHA).doubleValue();
    double ko = this.getMaterialValues(MazarsDamageElastic.KAPPA_0).doubleValue();
    double w = 0;

    if (eps > 0.0) {
      if (eps <= ko) {
        w = 0.0;
      }
      if (eps > ko) {
        w = 1 - (1.0 - alpha) * (ko / eps) - alpha * (Math.exp(-betha * (eps - ko)));
      }
    }

    if (eps < 0.0) {
      w = 0.0;
    }

    if (eps == 0.0) {
      w = 0.0;
    }

    return w;
  }

  /**
   * Return an specified tangent material properties.
   * @param eps equivalente strain.
   * @return an tangent material properties
   */
  public double getInelasticModulus(double eps) {
    double alpha = this.getMaterialValues(MazarsDamageElastic.ALPHA).doubleValue();
    double betha = this.getMaterialValues(MazarsDamageElastic.BETHA).doubleValue();
    double ko = this.getMaterialValues(MazarsDamageElastic.KAPPA_0).doubleValue();
    double w = 0;

    if (eps > 0.0) {
      if (eps <= ko) {
        w = 0.0;
      }
      if (eps > ko) {
        w = (1.0 - alpha) * (ko / (eps * eps)) + (alpha * betha) * (Math.exp(-betha * (eps - ko)));
      }
    }

    if (eps < 0.0) {
      w = 0.0;
    }

    if (eps == 0.0) {
      w = 0.0;
    }

    return w;
  }

  /**
   * getDamageS.
   * @param eps eps
   * @param alpha alpha
   * @param betha betha
   * @param ko ko
   * @return w
   */
  public double getDamageS(double eps, double alpha, double betha, double ko) {
    double w = 0;
    double e0 = this.getMaterialValues(MazarsDamageElastic.E0).doubleValue();

    if (eps > 0.0) {
      if (eps <= ko) {
        w = 0.0;
      }
      if (eps > ko) {
        w = 1.0 - (1.0 - alpha) * (ko / eps) - alpha * (Math.exp(-betha * (eps - ko)));
      }
    }

    if (eps < 0.0) {
      w = 0.0;
    }

    if (eps == 0.0) {
      w = 0.0;
    }
    
    if (Math.abs(w) == 0.0) {
      this.setEps0(eps);
      this.setSigma0(eps * e0);
    } 
    
    return w;
  }

  /**
   * getDamageT.
   * @param eps eps
   * @param alpha alpha
   * @param betha betha
   * @param ko ko
   * @return w
   */
  public double getDamageT(double eps, double alpha, double betha, double ko) {
    double w = 0;

    if (eps > 0.0) {
      if (eps <= ko) {
        w = 0.0;
      }
      if (eps > ko) {
        w = (1.0 - alpha) * (ko / (eps * eps)) + (alpha * betha) * (Math.exp(-betha * (eps - ko)));
      }
    }

    if (eps < 0.0) {
      w = 0.0;
    }

    if (eps == 0.0) {
      w = 0.0;
    }

    return w;
  }

  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    return null;
  }

  /**
   * The method return the getZERO.
   * @return the zero
   */
  public static double getZero() {
    return ZERO;
  }

  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    if (constModel instanceof UcmSingleLoadingFunction) {
      if (((UcmSingleLoadingFunction) constModel).getFilter() instanceof SlfiCmMazars) {
        return true;
      }
      if (((UcmSingleLoadingFunction) constModel).getFilter() instanceof SlfiCmSiDamageMazarsCrackCsda) {
        return true;
      }
    }
    return false;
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

}