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

package br.ufmg.dees.insane.materialMedia.material.inelasticlaw;

/**
 * A class representing moment curvature law.
 * 
 * @author Leandro Mota Peres, Roque Pitangueira, Samuel Penna
 * @since September 2013
 */
public interface MomentCurvatureLaw {

  /**
   * Returns the label of the law.
   * 
   * @return label
   */
  public abstract String getLabel();

  /**
   * Set the String to label.
   * 
   * @param label the label to set
   */
  public abstract void setLabel(String label);

  /**
   * Returns the value of tangent modulus for a given curvature.
   * 
   * @param c curvature
   * @return Tangent modulus
   */
  public abstract double getTangentModulus(double c);

  /**
   * Returns the value of secant modulus for a given curvature.
   * 
   * @param c curvature
   * @return Secant modulus
   */
  public abstract double getSecantModulus(double c);

  /**
   * Return the double.
   * 
   * @return the kappa0 the double.
   */
  public abstract double getKappa0();

  /**
   * Set the double to kappa0.
   * 
   * @param kappa0 the kappa0 to set
   */
  public abstract void setKappa0(double kappa0);

}
