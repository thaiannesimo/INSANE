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

/**
 * A class representing constitutiveModel for moment curvature models.
 * 
 * @author Leandro Mota Peres, Roque Pitangueira, Samuel Penna
 * @since September 2013
 */
public class MomentCurvatureTorcionalLaw implements MomentCurvatureLaw {

  private String label;
  private double kappa0;
  private double mtr;
  private double mtcr;
  private double rtr;
  private double rtcr;

  /**
   * Returns the value of tangent modulus for a given slip.
   * 
   * @param c curvature
   * @return Tangent modulus
   */
  public double getTangentModulus(double c) {
    double tangentModulus = 0.0;
    if (c <= rtr) {
      tangentModulus = (mtr / rtr);
    } else {
      tangentModulus = ((mtcr - mtr) / (rtcr - rtr));
    }
    return tangentModulus;
  }

  /**
   * Returns the value of secant modulus for a given slip.
   * 
   * @param c curvature
   * @return Secant modulus
   */
  public double getSecantModulus(double c) {
    double secantModulus = 0.0;

    if (c <= rtr) {
      secantModulus = (mtr / rtr);
    } else {
      secantModulus = (((mtcr - mtr) * c + mtr * rtcr - mtcr * rtr) / (rtcr - rtr)) / c;
    }
    return secantModulus;
  };

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.material.inelasticlaw.MomentCurvatureLaw#getLabel()
   * @return label
   */
  public String getLabel() {
    return label;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.material.inelasticlaw.MomentCurvatureLaw#setLabel(java.lang.String)
   * @param label label
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /** {@inheritDoc} */
  public double getKappa0() {
    return this.kappa0;
  }

  /** {@inheritDoc} */
  public void setKappa0(double kappa0) {
    this.kappa0 = kappa0;
  }

  /**
   * @return mtr.
   */
  public double getMtr() {
    return mtr;
  }

  /**
   * @param mtr mtr
   */
  public void setMtr(double mtr) {
    this.mtr = mtr;
  }

  /**
   * @return mtcr
   */
  public double getMtcr() {
    return mtcr;
  }

  /**
   * @param mtcr mtcr
   */
  public void setMtcr(double mtcr) {
    this.mtcr = mtcr;
  }

  /**
   * @return rtr
   */
  public double getRtr() {
    return rtr;
  }

  /**
   * @param rtr rtr
   */
  public void setRtr(double rtr) {
    this.rtr = rtr;
  }

  /**
   * @return rtcr
   */
  public double getRtcr() {
    return rtcr;
  }

  /**
   * @param rtcr rtcr
   */
  public void setRtcr(double rtcr) {
    this.rtcr = rtcr;
  }

}
