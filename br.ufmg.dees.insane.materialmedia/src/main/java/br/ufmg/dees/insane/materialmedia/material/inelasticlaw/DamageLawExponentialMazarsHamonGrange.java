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

import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class representing an Exponential Damage law. (Peerlings et. al., 1996).
 * @author Samuel Silva Penna
 * @since 30/08/2012
 * @version 14/02/2013
 */
public class DamageLawExponentialMazarsHamonGrange extends InelasticLaw implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String DESCRIPTION = "Damage Law Exponential";

  private double E0;
  private double At;
  private double Ac;
  private double Bt;
  private double Bc;
  private double kappa_t;
  private double kappa_c;
  private double kappa;
  private double r;

  public static final String AT = "ALPHA_T";
  public static final String AC = "ALPHA_C";
  public static final String BT = "BETHA_T";
  public static final String BC = "BETHA_C";
  public static final String KAPPA_0_T = "KAPPA_0_T";
  public static final String KAPPA_0_C = "KAPPA_0_C";
  public static final String KAPPA = "KAPPA";
  public static final String TRIAXIAL_FACTOR = "TRIAXIAL_FACTOR";
  
  /**
   * Constructs a DamageLaw Exponential.
   */
  public DamageLawExponentialMazarsHamonGrange() {
    this.setLabel("DamageLawExponential");
  }

  /**
   * Constructs a DamageLaw Exponential.
   * @param parameters The parameters of the Inelastic Law
   */
  public DamageLawExponentialMazarsHamonGrange(HashMap<String, Double> parameters) {
    this.setLabel("DamageLawExponential");
    super.setInelasticLawValues(parameters);

    this.setAt(parameters.get(DamageLawExponentialMazarsHamonGrange.AT));
    this.setAc(parameters.get(DamageLawExponentialMazarsHamonGrange.AC));
    this.setBt(parameters.get(DamageLawExponentialMazarsHamonGrange.BT));
    this.setBc(parameters.get(DamageLawExponentialMazarsHamonGrange.BC));
    this.setR(parameters.get(DamageLawExponentialMazarsHamonGrange.TRIAXIAL_FACTOR));
    this.setKappa_t(parameters.get(DamageLawExponentialMazarsHamonGrange.KAPPA_0_T));
    this.setKappa_c(parameters.get(DamageLawExponentialMazarsHamonGrange.KAPPA_0_C));
  }
  
  public double getA(double r) {
	  double k = 0.5 / At;
	  double A = At * (2 * Math.pow(r, 2) * (1 - 2 * k) - r * (1 - 4 * k)) + Ac * (2 * Math.pow(r, 2) - 3 * r + 1);
	  return A;
  }
  
  public double getB(double r) {
	  double B = Bt * Math.pow(r, (Math.pow(r, 2) - 2 * r + 2)) + Bc * (1 - Math.pow(r, (Math.pow(r, 2) - 2 * r + 2)));
	  return B;
  }
  
  @Override
  public double getDamage(double eps) {
    double w = 0.0;
    double A = this.getA(r);
    double B = this.getB(r);
    double kappa = this.getKappa(r);
    if (eps > 0.0) {
      if (eps <= kappa) {
        w = 0.0;
      }
      if (eps > kappa) {
        w = 1 - (1 - A) * kappa / eps - A * Math.exp(-B * (eps - kappa));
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
    double A = this.getA(r);
    double B = this.getB(r);
    double kappa = this.getKappa(r);
    
    if (eps > 0.0) {
      if (eps <= kappa) {
        dw = 0.0;
      }
      if (eps > kappa) {
       dw = (1 - A) * kappa / Math.pow(eps, 2) + A * B * Math.exp(-B * (eps - kappa));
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

	public double getAt() {
		return At;
	}
	
	public void setAt(double at) {
		At = at;
	}
	
	public double getAc() {
		return Ac;
	}
	
	public void setAc(double ac) {
		Ac = ac;
	}
	
	public double getBt() {
		return Bt;
	}
	
	public void setBt(double bt) {
		Bt = bt;
	}
	
	public double getBc() {
		return Bc;
	}
	
	public void setBc(double bc) {
		Bc = bc;
	}
	
	public double getKappa_t() {
		return kappa_t;
	}
	
	public void setKappa_t(double kappa_t) {
		this.kappa_t = kappa_t;
	}
	
	public double getKappa_c() {
		return kappa_c;
	}
	
	public void setKappa_c(double kappa_c) {
		this.kappa_c = kappa_c;
	}
	
	public double getKappa(double r) {
		double kappa = r * kappa_t + (1 - r) * kappa_c;
		return kappa;
	}
	
	public void setKappa(double kappa) {
		this.kappa = kappa;
	}
	
   public double getR() {
		return r;
	}

	public void setR(double r) {
		this.r = r;
	}
	
	public double getE0() {
		return E0;
	}

	public void setE0(double e0) {
		E0 = e0;
	}
}