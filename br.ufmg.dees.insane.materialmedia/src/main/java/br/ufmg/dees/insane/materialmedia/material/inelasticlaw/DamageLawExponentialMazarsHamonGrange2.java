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
import java.util.HashMap;

/**
 * A class representing an Modified Mazars, Hamon and Grange Exponential Damage law.
 * @author Guilherme Ribeiro Caetano, Samuel Silva Penna
 * @since 21/04/2021
 * @version 21/04/2021
 */
public class DamageLawExponentialMazarsHamonGrange2 extends InelasticLaw implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String DESCRIPTION = "Damage Law Exponential";

  private double alpha;
  private double betha;
  private double kappa;
  
  /**
   * Constructs a DamageLaw Exponential.
   */
  public DamageLawExponentialMazarsHamonGrange2() {
    this.setLabel("DamageLawExponentialMazarsHamonGrange2");
  }

  /**
   * Constructs a DamageLaw Exponential.
   * @param parameters The parameters of the Inelastic Law
   */
  public DamageLawExponentialMazarsHamonGrange2(HashMap<String, Double> parameters) {
	this.setLabel("DamageLawExponentialMazarsHamonGrange2");
    super.setInelasticLawValues(parameters);

    this.setAlpha(parameters.get(InelasticLaw.ALPHA));
    this.setBetha(parameters.get(InelasticLaw.BETHA));
    this.setKappa(parameters.get(InelasticLaw.KAPPA));
    super.setKappa0(parameters.get(InelasticLaw.KAPPA));
  }
  
  @Override
  public double getDamage(double eps) {
    double w = 0.0;
    
    if (eps > 0.0) {
      if (eps <= kappa) {
        w = 0.0;
      }
      if (eps > kappa) {
        w = 1 - (1 - alpha) * kappa / eps - alpha * Math.exp(-betha * (eps - kappa));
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
       dw = (1 - alpha) * kappa / Math.pow(eps, 2) + alpha * betha * Math.exp(-betha * (eps - kappa));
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

}