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

import java.io.Serializable;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.BemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.BemPlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.IsotropicConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.BemDegenerationForCsda;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing Damage Material of the type Exponential
 * and compatible with the Strong Discontinuity Approach.
 *
 * @author Rodrigo Peixoto
 * @since 19/09/2015
 */
public class DamageLawExponentialForCsda extends InelasticLaw implements Serializable {

  private static final long serialVersionUID = 1L;
  
  public static final String DESCRIPTION = "Damage Law Exponential (variable bandwidth) for CSDA";

  /** Fracture energy per unit of area. */
  private double gf;
  
  /** Initial elastic limit for equivalent strain. */
  private double ro;
  
  /** The size parameter for continuum regime. */
  private double l;
  
  /** The initial localization bandwidth at the bifurcation time. */
  private double hb;
  
  /** The bandwidth numerical limit: strong discontinuity regime. */
  private double k;
  
  /** The current localization bandwidth. */
  private double h;
  
  /** The stress-like variable at the bifurcation time. */
  private double qb;
  
  /** The strain-like variable at the bifurcation time. */
  private double rb;
  
  /** The stress-like variable at the strong discontinuity initiation time. */
  private double qsd;
  
  /** The strain-like variable at the strong discontinuity initiation time. */
  private double rsd;
  
  /** The parameter that defines the weak discontinuity regime range:
   * qsd = beta * qb (qsd = the stress-like variable for SD regime). */
  private double beta;
  
  /** A key for current regime: bifurcation achieved or not. */
  private boolean bifurcated = false;
  
  /** A key for current regime: strong discontinuity condition achieved or not. */
  private boolean strgReg = false;
  
  /** A key for non-variable bandwidth analysis:
   * direct strong discontinuity regime for inelastic behavior. */
  private boolean directStrgReg = false;
  
  //---------------------------------------------------------------------
  
  /**
   * Set the fracture energy.
   * @param e A double.
   */
  public void setGf(double e) {
    this.gf = e;
  }
  
  /**
   * Get the fracture energy.
   * @return gf A double.
   */
  public double getGf() {
    return gf;
  }
  
  /**
   * Set the initial elastic limit for equivalent strain.
   * @param e A double.
   */
  public void setRo(double e) {
    this.ro = e;
  }
  
  /**
   * Get the initial elastic limit for equivalent strain.
   * @return ro A double.
   */
  public double getRo() {
    return ro;
  }
  
  /**
   * Set the size parameter for continuum regime.
   * @param bandwidth A double.
   */
  public void setL(double bandwidth) {
    this.l = bandwidth;
  }
  
  /**
   * Get the size parameter for continuum regime.
   * @return l A double.
   */
  public double getL() {
    return l;
  }
  
  /**
   * Set the localization bandwidth at the bifurcation time.
   * @param bandwidth A double.
   */
  public void setHb(double bandwidth) {
    this.hb = bandwidth;
  }
  
  /**
   * Get the localization bandwidth at the bifurcation time.
   * @return hb A double.
   */
  public double getHb() {
    return hb;
  }
  
  /**
   * Set the current localization bandwidth.
   * @param bandwidth A double.
   */
  public void setH(double bandwidth) {
    this.h = bandwidth;
  }
  
  /**
   * Get the current localization bandwidth.
   * @return h A double.
   */
  public double getH() {
    return h;
  }
  
  /**
   * Set the stress-like variable at the bifurcation time.
   * @param q A double.
   */
  public void setQb(double q) {
    this.qb = q;
  }
  
  /**
   * Get the stress-like variable at the bifurcation time.
   * @return qb A double.
   */
  public double getQb() {
    return qb;
  }
  
  /**
   * Set the strain-like variable at the bifurcation time.
   * @param r A double.
   */
  public void setRb(double r) {
    this.rb = r;
  }
  
  /**
   * Get the strain-like variable at the bifurcation time.
   * @return rb A double.
   */
  public double getRb() {
    return rb;
  }
  
  /**
   * Set the stress-like variable at the strong discontinuity initiation time.
   * @param q A double.
   */
  public void setQsd(double q) {
    this.qsd = q;
  }
  
  /**
   * Get the stress-like variable at the strong discontinuity initiation time.
   * @return qsd A double.
   */
  public double getQsd() {
    return qsd;
  }
  
  /**
   * Set the strain-like variable at the strong discontinuity initiation time.
   * @param r A double.
   */
  public void setRsd(double r) {
    this.rsd = r;
  }
  
  /**
   * Get the strain-like variable at the strong discontinuity initiation time.
   * @return rsd A double.
   */
  public double getRsd() {
    return rsd;
  }
  
  /**
   * Set the beta parameter.
   * @param b A double.
   */
  public void setBeta(double b) {
    this.beta = b;
  }
  
  /**
   * Get the beta parameter.
   * @return beta A double.
   */
  public double getBeta() {
    return beta;
  }
  
  /**
   * Set the bandwidth numerical limit for strong discontinuity regime.
   * @param sdBandwidth A double.
   */
  public void setK(double sdBandwidth) {
    this.k = sdBandwidth;
  }
  
  /**
   * Get the bandwidth numerical limit for strong discontinuity regime.
   * @return k A double.
   */
  public double getK() {
    return k;
  }
  
  /**
   * Set the bifurcation regime key.
   * @param bif A boolean.
   */
  public void setBifurcationRegime(boolean bif) {
    this.bifurcated = bif;
  }
  
  /**
   * Get the bifurcation regime key.
   * @return bifurcated A boolean.
   */
  public boolean getBifurcationRegime() {
    return bifurcated;
  }
  
  /**
   * Set the strong discontinuity regime key.
   * @param sd A boolean.
   */
  public void setStrongDiscontRegime(boolean sd) {
    this.strgReg = sd;
  }
  
  /**
   * Get the strong discontinuity regime key.
   * @return strgReg A boolean.
   */
  public boolean getStrongDiscontRegime() {
    return strgReg;
  }
  
  /**
   * Set the key for direct strong discontinuity regime.
   * @param dsd A boolean.
   */
  public void setDirectStrongDiscontRegime(boolean dsd) {
    this.directStrgReg = dsd;
  }
  
  /**
   * Get the key for direct strong discontinuity regime.
   * @return directStrgReg A boolean.
   */
  public boolean getDirectStrongDiscontRegime() {
    return directStrgReg;
  }
  
  //---------------------------------------------------------------------

  /**
   * Constructs a DamageLaw Exponential with variable bandwidth
   * for Continuum Strong Discontinuity Analysis.
   */
  public DamageLawExponentialForCsda() {
    this.setLabel("DamageLawExponentialForVarBandwidthCSDA");
  }
  
  /**
   * Constructs a DamageLaw Exponential with variable bandwidth
   * for Continuum Strong Discontinuity Analysis.
   * @param gf the gf to set
   * @param ro the ro to set
   * @param k the k to set
   * @param beta the beta to set
   * @param sd the boolean for direct strong discontinuity when elastic limit is achieved.
   */
  public DamageLawExponentialForCsda(double gf, double ro, double k, double beta, boolean sd) {
    this.setLabel("DamageLawExponentialForVarBandwidthCSDA");
    this.setGf(gf);
    this.setRo(ro);
    this.setK(k);
    this.setBeta(beta);
    this.setDirectStrongDiscontRegime(sd);
  }

  @Override
  public double getDamage(double eps) {
    double w = 0.0;
    if (!this.bifurcated && !this.directStrgReg) {
      w = getDamageForContinuumRegime(eps);
      return w;
    } else if (!this.strgReg && !this.directStrgReg) {
      w = getDamageForWeakDiscontRegime(eps);
      return w;
    } else if (!this.directStrgReg) {
      w = getDamageForStrongDiscontRegime(eps);
      return w;
    } else if (this.directStrgReg) {
      w = getDamageForDirectStrongDiscontRegime(eps);
      return w;
    }
    return w;
  }

  @Override
  public double getInelasticModulus(double eps) {
    double dw = 0.0;
    if (!this.bifurcated && !this.directStrgReg) {
      dw = getInelasticModulusForContinuumRegime(eps);
      return dw;
    } else if (!this.strgReg && !this.directStrgReg) {
      dw = getInelasticModulusForWeakDiscontRegime(eps);
      return dw;
    } else if (!this.directStrgReg) {
      dw = getInelasticModulusForStrongDiscontRegime(eps);
      return dw;
    } else if (this.directStrgReg) {
      dw = getInelasticModulusForDirectStrongDiscontRegime(eps);
      return dw;
    }
    return dw;
  }


  /**
   * Returns the scalar damage variable during continuum dissipation regime.
   * @param eps A double with the current equivalent strain (the strain-like variable r).
   * @return w The damage variable.
   */
  private double getDamageForContinuumRegime(double eps) {
    double w = 0.0;
    
    h = l;
    
    double a = 1.0 / ((gf / (ro * ro * l)) - 0.5);    
    double q = ro * Math.exp(a * (1.0 - (eps / ro)));

    if (eps > 0.0) {
      if (eps <= ro) {
        w = 0.0;
      }
      if (eps > ro) {
        w = 1 - (q / eps);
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
  
  /**
   * Returns the scalar damage variable for weak discontinuity regime.
   * @param eps A double with the current equivalent strain (the strain-like variable r).
   * @return w The damage variable.
   */
  private double getDamageForWeakDiscontRegime(double eps) {
    double w = 0.0;
    
    if (eps >= rsd) {
      setStrongDiscontRegime(true);
      return getDamageForStrongDiscontRegime(eps);
    }
    
    double ratio = (hb - k) / (qb - qsd);
    double a = -1.0 * ro * ratio / gf;
    double b = -1.0 * ro * (k - (ratio * qsd)) / gf;
    double q = b / (-1.0 * a + ((b + a * qb) / qb) * Math.exp(b * (rb - eps)));   
    h = (ratio * (q - qsd)) + k;
    w = 1 - (q / eps);
    
    if (this.getDamageThreshold() < w) {
      this.setRateThreshold(this.getRateThreshold() / w);
      w = this.getDamageThreshold();
    }
    return w;
  }
  
  /**
   * Returns the scalar damage variable for strong discontinuity.
   * @param eps A double with the current equivalent strain (the strain-like variable r).
   * @return w The damage variable.
   */
  private double getDamageForStrongDiscontRegime(double eps) {
    double w = 0.0;
    
    h = k;
    
    double q = qsd * Math.exp((-1.0 * ro * k / gf) * (eps - rsd));    
    w = 1 - (q / eps);
    
    if (this.getDamageThreshold() < w) {
      this.setRateThreshold(this.getRateThreshold() / w);
      w = this.getDamageThreshold();
    }
    return w;
  }
  
  /**
   * Returns the scalar damage for non-variable bandwidth in strong discontinuity approach.
   * @param eps A double with the current equivalent strain (the strain-like variable r).
   * @return w The damage variable.
   */
  private double getDamageForDirectStrongDiscontRegime(double eps) {
    double w = 0.0;
    
    h = k;
    
    double q = ro * Math.exp(ro * ro * k * (1.0 - (eps / ro)) / gf);

    if (eps > 0.0) {
      if (eps <= ro) {
        w = 0.0;
      }
      if (eps > ro) {
        w = 1 - (q / eps);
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
  
  /**
   * Returns the derivative of the scalar damage variable during continuum dissipation regime.
   * @param eps A double with the current equivalent strain (the strain-like variable r).
   * @return dw The derivative dD/dr.
   */
  private double getInelasticModulusForContinuumRegime(double eps) {
    double dw = 0.0;
    
    double a = 1.0 / ((gf / (ro * ro * l)) - 0.5);

    if (eps > 0.0) {
      if (eps <= ro) {
        dw = 0.0;
      }
      if (eps > ro) {
        dw = ((ro / eps) + a) * (1.0 / eps) * Math.exp(a * (1.0 - (eps / ro)));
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
   * Returns the derivative of the scalar damage variable for weak discontinuity regime.
   * @param eps A double with the current equivalent strain (the strain-like variable r).
   * @return dw The derivative dD/dr.
   */
  private double getInelasticModulusForWeakDiscontRegime(double eps) {
    double dw = 0.0;
    
    if (eps >= rsd) {
      setStrongDiscontRegime(true);
      return getInelasticModulusForStrongDiscontRegime(eps);
    }
    
    double ratio = (hb - k) / (qb - qsd);
    double a = -1.0 * ro * ratio / gf;
    double b = -1.0 * ro * (k - (ratio * qsd)) / gf;    
    double q = b / (-1.0 * a + ((b + a * qb) / qb) * Math.exp(b * (rb - eps)));
    dw = (q / (eps * eps)) - (q * q * (b + a * qb) * Math.exp(b * (rb - eps)) / (eps * qb));

    dw = dw * this.getRateThreshold();

    return dw;
  }
  
  /**
   * Returns the derivative of the scalar damage variable for strong discontinuity regime.
   * @param eps A double with the current equivalent strain (the strain-like variable r).
   * @return dw The derivative dD/dr.
   */
  private double getInelasticModulusForStrongDiscontRegime(double eps) {
    double dw = 0.0;
    
    dw = (qsd / eps) * ((1.0 / eps) + (k * ro / gf)) * Math.exp((-1.0 * ro * k / gf) * (eps - rsd));

    dw = dw * this.getRateThreshold();

    return dw;
  }
  
  /**
   * Returns the derivative of the scalar damage variable for non-variable bandwidth
   * in strong discontinuity approach.
   * @param eps A double with the current equivalent strain (the strain-like variable r).
   * @return dw The derivative dD/dr.
   */
  private double getInelasticModulusForDirectStrongDiscontRegime(double eps) {
    double dw = 0.0;

    if (eps > 0.0) {
      if (eps <= ro) {
        dw = 0.0;
      }
      if (eps > ro) {
        dw = (ro / eps) * ((1.0 / eps) + (ro * k / gf)) 
            * Math.exp((1.0 - (eps / ro)) * ro * ro * k / gf);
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
   * Sets bifurcation and store relevant values of bifurcation time.
   * @param hcrit A double with the critical hardening modulus from bifurcation analysis.
   * @param eps A double with the current equivalent strain (the strain-like variable r).
   */
  public void setBifurcation(double hcrit, double eps) {
    double c = 1.0 / ((gf / (ro * ro * l)) - 0.5);    
    double q = ro * Math.exp(c * (1.0 - (eps / ro)));
    this.setRb(eps);
    this.setQb(q);
    this.setBifurcationRegime(true);
    double intrinsicH = -1.0 * ro * q / gf;
    if (Math.abs(hcrit / intrinsicH) > k) {
      //weak discontinuity regime:
      this.setHb(Math.abs(hcrit / intrinsicH));
      this.setQsd(beta * q);
      double ratio = (hb - k) / (qb - qsd);
      double a = -1.0 * ro * ratio / gf;
      double b = -1.0 * ro * (k - (ratio * qsd)) / gf;
      this.setRsd(rb - (1.0 / b) * Math.log((qb / qsd) * ((b + a * qsd) / (b + a * qb))));
    } else {
      //strong discontinuity regime:
      this.setStrongDiscontRegime(true);
      this.setHb(k);
      this.setQsd(q);
      this.setRsd(eps);
    }
    this.setH(hb);
  }
  
  public double getCriticalHardeningModulus(IVector strain, Degeneration dg){
    
    Representation repr = ((BemDegenerationForCsda) dg).getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    
    double dam = (Double) repr.getConstitutiveVariables(IsotropicConstitutiveModelFilter.SDAMAGE);
    double r = (Double) repr.getConstitutiveVariables(IsotropicConstitutiveModelFilter.KAPPA);
    
    IVector prevDiscontNormal = ((BemDegenerationForCsda) dg).getPrevDiscontinuityNormalVector();
    
    // Bifurcation condition achieved.
    IMatrix aux = am.getActiveInternalVariablesTensor(strain);
    IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
    IMatrix eigenvalues = new IMatrix(ievd.getD());

    // e1 > e2: principal strains.
    int maxEingevaluePos = 0;
    double e1 = 0.0;
    double e2 = 0.0;
    if (eigenvalues.getElement(0, 0) > eigenvalues.getElement(1, 1)) {
      e1 = eigenvalues.getElement(0, 0);
      e2 = eigenvalues.getElement(1, 1);
    } else {
      maxEingevaluePos = 1;
      e1 = eigenvalues.getElement(1, 1);
      e2 = eigenvalues.getElement(0, 0);
    }

    // e1p = <e1>, e2p = <e2>.
    double e1p = 0.0;
    if (e1 > 0.0) {
      e1p = e1;
    }
    double e2p = 0.0;
    if (e2 > 0.0) {
      e2p = e2;
    }

    IMatrix eigenvectors = new IMatrix(ievd.getV());

    IVector firstPrincipalDir = new IVector(eigenvectors.getColumn(maxEingevaluePos));
    firstPrincipalDir.setSize(am.getDominion());
    firstPrincipalDir.scale(1.0 / firstPrincipalDir.norm());

    double sin2Theta = -1.0 * ((e2 * (e1p - e2p)) + (e2p * (e1 - e2))) / (2.0 * (e1 - e2) * (e1p - e2p));
    double theta = 0.0;
    if (sin2Theta > 1.0) {
      theta = 1.0;
    } else if (sin2Theta >= 0.0 && sin2Theta <= 1.0) {
      double sinTheta = Math.sqrt(sin2Theta);
      theta = Math.asin(sinTheta);
      if (prevDiscontNormal.norm() > 1e-3) {
        double alpha = Math.atan2(prevDiscontNormal.getElement(1), prevDiscontNormal.getElement(0));
        if (alpha > 0.5 * Math.PI && alpha < Math.PI) {
          theta = Math.PI - theta;
        }
        if (alpha < 0.0 && alpha > -0.5 * Math.PI) {
          theta = -1.0 * theta;
        }
        if (alpha < -0.5 * Math.PI && alpha > -1.0 * Math.PI) {
          theta = theta - Math.PI;
        }
      }
    }

    double ett = (e1 - e2) * Math.sin(theta) * Math.sin(theta) + e2;

    double ettp = (e1p - e2p) * Math.sin(theta) * Math.sin(theta) + e2p;

    double gamma = 0.0;
    if (am instanceof BemPlaneStress) {
      gamma = ((BemDegenerationForCsda) dg).getMaterial().getMaterialValues(Material.ELASTICITY);
    } else if (am instanceof BemPlaneStrain) {
      double nu = ((BemDegenerationForCsda) dg).getMaterial().getMaterialValues(Material.POISSON);
      gamma = ((BemDegenerationForCsda) dg).getMaterial().getMaterialValues(Material.ELASTICITY) / (1.0 - nu * nu);
    }

    double hcrit = (1.0 - dam) * (1.0 - (r * r / (r * r - gamma * ett * ettp)));
    
    return hcrit;
    
  }
  


}

