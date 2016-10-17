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
 * A class representing constitutiveModel for moment cuvature models.
 * 
 * @author Leandro Mota Peres, Roque Pitangueira, Samuel Penna
 * @since September 2013
 */
public class MomentCurvatureAxialLaw implements MomentCurvatureLaw {

  private String label;
  private double kappa0t;
  private double kappa0c;
  private double ei;

  /**
   * Returns the value of tangent modulus for a given slip.
   * 
   * @param c curvature
   * @return Tangent modulus
   */
  public double getTangentModulus(double c) {

    return ei;
  }

  /**
   * Returns the value of secant modulus for a given slip.
   * 
   * @param c curvature
   * @return Secant modulus
   */
  public double getSecantModulus(double c) {

    return ei;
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

  /**
   * @return ei parameter
   */
  public double getEi() {
    return ei;
  }

  /**
   * @param ei parameter.
   */
  public void setEi(double ei) {
    this.ei = ei;
  }

  /** {@inheritDoc} */
  public double getKappa0() {
    return 0.0;
  }

  /** {@inheritDoc} */
  public void setKappa0(double kappa0) {

  }

  /**
   * @return kappa0t
   */
  public double getKappa0t() {
    return kappa0t;
  }

  /**
   * @param kappa0t kappa0t
   */
  public void setKappa0t(double kappa0t) {
    this.kappa0t = kappa0t;
  }

  /**
   * @return kappa0c
   */
  public double getKappa0c() {
    return kappa0c;
  }

  /**
   * @param kappa0c kappa0c
   */
  public void setKappa0c(double kappa0c) {
    this.kappa0c = kappa0c;
  }

}
