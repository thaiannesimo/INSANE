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
 * @author Leandro Mota Peres, Roque Pitangueira, Samuel Penna
 * @since September 2013
 */
public class MomentCurvatureBransonLaw implements MomentCurvatureLaw {

  private String label;
  private double kappa0;
  private double mr;
  private double my;
  private double mu;
  private double cr;
  private double cy;
  private double cu;
  private double mrn;
  private double myn;
  private double mun;
  private double crn;
  private double cyn;
  private double cun;

  /**
   * Returns the value of tangent modulus for a given slip.
   * @param c curvature
   * @return Tangent modulus
   */
  public double getTangentModulus(double c) {

    double tangentModulus = 0.0;

    if (c >= crn) {
      tangentModulus = (mrn / crn);
    } else if (c >= cyn) {
      tangentModulus = ((myn - mrn) / (cyn - crn));
    } else if (c >= cun) {
      tangentModulus = ((mun - myn) / (cun - cyn));
    } else if (c <= cr) {
      tangentModulus = (mr / cr);
    } else if (c <= cy) {
      tangentModulus = ((my - mr) / (cy - cr));
    } else {
      tangentModulus = ((mu - my) / (cu - cy));
    }
    return tangentModulus;
  }

  /**
   * Returns the value of secant modulus for a given slip.
   * @param c curvature
   * @return Secant modulus
   */
  public double getSecantModulus(double c) {
    double secantModulus = 0.0;
    if (c <= crn) {
      secantModulus = (mrn / crn);
    } else if (c <= cyn) {
      secantModulus = (((myn - mrn) * c + mrn * cyn - myn * crn) / (cyn - crn)) / c;
    } else if (c <= cun) {
      secantModulus = (((mun - myn) * c + myn * cun - mun * cyn) / (cun - cyn)) / c;
    } else if (c <= cr) {
      secantModulus = (mr / cr);
    } else if (c <= cy) {
      secantModulus = (((my - mr) * c + mr * cy - my * cr) / (cy - cr)) / c;
    } else {
      secantModulus = (((mu - my) * c + my * cu - mu * cy) / (cu - cy)) / c;
    }
    return secantModulus;
  }

  /**
   * Returns label.
   * @return label
   */
  public String getLabel() {
    return label;
  }

  /**
   * Sets label.
   * @param label label
   */
  public void setLabel(String label) {
    this.label = label;
  }

  @Override
  public double getKappa0() {
    return this.kappa0;
  }

  @Override
  public void setKappa0(double kappa0) {
    this.kappa0 = kappa0;
  }

  /**
   * Returns mr.
   * @return mr
   */
  public double getMr() {
    return mr;
  }

  /**
   * Sets mr.
   * @param mr mr
   */
  public void setMr(double mr) {
    this.mr = mr;
  }

  /**
   * Returns my.
   * @return my
   */
  public double getMy() {
    return my;
  }

  /**
   * Sets my.
   * @param my my
   */
  public void setMy(double my) {
    this.my = my;
  }

  /**
   * Returns mu.
   * @return mu
   */
  public double getMu() {
    return mu;
  }

  /**
   * Sets mu.
   * @param mu mu
   */
  public void setMu(double mu) {
    this.mu = mu;
  }

  /**
   * Returns cr.
   * @return cr
   */
  public double getCr() {
    return cr;
  }

  /**
   * Sets cr.
   * @param cr cr
   */
  public void setCr(double cr) {
    this.cr = cr;
  }

  /**
   * Returns cy.
   * @return cy
   */
  public double getCy() {
    return cy;
  }

  /**
   * Sets cy.
   * @param cy cy
   */
  public void setCy(double cy) {
    this.cy = cy;
  }

  /**
   * Returns cu.
   * @return cu
   */
  public double getCu() {
    return cu;
  }

  /**
   * Sets cu.
   * @param cu cu
   */
  public void setCu(double cu) {
    this.cu = cu;
  }

  /**
   * Returns mrn.
   * @return mrn
   */
  public double getMrn() {
    return mrn;
  }

  /**
   * Sets mrn.
   * @param mrn mrn
   */
  public void setMrn(double mrn) {
    this.mrn = mrn;
  }

  /**
   * Returns myn.
   * @return myn
   */
  public double getMyn() {
    return myn;
  }

  /**
   * Sets myn.
   * @param myn myn
   */
  public void setMyn(double myn) {
    this.myn = myn;
  }

  /**
   * Returns mun.
   * @return mun
   */
  public double getMun() {
    return mun;
  }

  /**
   * Sets mun.
   * @param mun mun
   */
  public void setMun(double mun) {
    this.mun = mun;
  }

  /**
   * Returns crn.
   * @return crn
   */
  public double getCrn() {
    return crn;
  }

  /**
   * Sets crn.
   * @param crn crn
   */
  public void setCrn(double crn) {
    this.crn = crn;
  }

  /**
   * Returns cyn.
   * @return cyn
   */
  public double getCyn() {
    return cyn;
  }

  /**
   * Sets cyn.
   * @param cyn cyn
   */
  public void setCyn(double cyn) {
    this.cyn = cyn;
  }

  /**
   * Returns cun.
   * @return cun
   */
  public double getCun() {
    return cun;
  }

  /**
   * Sets cun.
   * @param cun cun
   */
  public void setCun(double cun) {
    this.cun = cun;
  }

}