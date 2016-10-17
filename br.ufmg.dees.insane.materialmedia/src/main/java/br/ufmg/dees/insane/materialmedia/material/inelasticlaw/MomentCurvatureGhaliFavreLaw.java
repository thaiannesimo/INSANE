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
public class MomentCurvatureGhaliFavreLaw implements MomentCurvatureLaw {

  private String label;
  private double kappa0;
  private double mr;
  private double my;
  private double mu;
  private double cr;
  private double cy;
  private double cu;
  private double i2r;
  private double bb;

  /**
   * Returns the value of tangent modulus for a given slip.
   * 
   * @param c curvature
   * @return Tangent modulus
   */
  public double getTangentModulus(double c) {
    double tangentModulus = 0.0;
    if (c <= cr) {
      tangentModulus = (mr / cr);
    } else if (c <= cy) {
      tangentModulus = ((c * c + 4 * (1 / 29200 * i2r) * (bb * mr * (mr / (29200 * i2r) - cr))))
          - (c + (c * c + 4 * (1 / 29200 * i2r) * (bb * mr * (mr / (29200 * i2r) - cr))))
              / (2 * (29200 * i2r) * (2 * (29200 * i2r)));
    } else {
      tangentModulus = ((mu - my) / (cu - cy));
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
    if (c <= cr) {
      secantModulus = (mr / cr);
    } else if (c <= cy) {
      secantModulus = (c + Math.sqrt(c * c + 4 * (1 / 29200 * i2r) * (bb * mr * (mr / (29200 * i2r) - cr))))
          / (2 * (29200 * i2r) * c);
    } else {
      secantModulus = (((mu - my) * c + my * cu - mu * cy) / (cu - cy)) / c;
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
   * @return mr
   */
  public double getMr() {
    return mr;
  }

  /**
   * @param mr mr
   */
  public void setMr(double mr) {
    this.mr = mr;
  }

  /**
   * @return my
   */
  public double getMy() {
    return my;
  }

  /**
   * @param my my
   */
  public void setMy(double my) {
    this.my = my;
  }

  /**
   * @return mu
   */
  public double getMu() {
    return mu;
  }

  /**
   * @param mu mu
   */
  public void setMu(double mu) {
    this.mu = mu;
  }

  /**
   * @return cr
   */
  public double getCr() {
    return cr;
  }

  /**
   * @param cr cr
   */
  public void setCr(double cr) {
    this.cr = cr;
  }

  /**
   * @return cy
   */
  public double getCy() {
    return cy;
  }

  /**
   * @param cy cy
   */
  public void setCy(double cy) {
    this.cy = cy;
  }

  /**
   * @return cu
   */
  public double getCu() {
    return cu;
  }

  /**
   * @param cu cu
   */
  public void setCu(double cu) {
    this.cu = cu;
  }

  /**
   * @return i2r
   */
  public double getI2r() {
    return i2r;
  }

  /**
   * @param i2r i2r
   */
  public void setI2r(double i2r) {
    this.i2r = i2r;
  }

  /**
   * @return bb
   */
  public double getBb() {
    return bb;
  }

  /**
   * @param bb bb
   */
  public void setBb(double bb) {
    this.bb = bb;
  }

}
