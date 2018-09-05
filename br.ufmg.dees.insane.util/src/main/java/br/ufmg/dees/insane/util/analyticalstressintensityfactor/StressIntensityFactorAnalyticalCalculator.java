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

package br.ufmg.dees.insane.util.analyticalstressintensityfactor;

/**
 * A class for stress intensity factor analytical computations.
 * The methods here evaluates analytical formulae from handbooks.  
 * @author Kelson Wolff & Roque Pitangueira
 * @since November 2017
 *
 */
public abstract class StressIntensityFactorAnalyticalCalculator {
  
  /**
   * The mode I stress intensity factor KI.
   */
  private double k1;
  
  /**
   * The mode II stress intensity factor KII.
   */
  private double k2;
  
  /**
   * The mode III stress intensity factor KIII.
   */
  private double k3;

  /**
   * Returns the stress intensity factor KI.
   * @return the kI
   */
  public double getK1() {
    return k1;
  }
  
  public abstract double getK1(double a, double w, double sigma);

  /**
   * Sets the stress intensity factor KI.
   * @param k1 the k1 to set
   */
  public void setK1(double k1) {
    this.k1 = k1;
  }

  /**
   * Returns the stress intensity factor KII.
   * @return the k2
   */
  public double getK2() {
    return k2;
  }

  /**
   * Sets the stress intensity factor KII.
   * @param k2 the k2 to set
   */
  public void setK2(double k2) {
    this.k2 = k2;
  }

  /**
   * Returns the stress intensity factor KIII.
   * @return the k3
   */
  public double getK3() {
    return k3;
  }

  /**
   * Sets the stress intensity factor KIII.
   * @param k3 the k3 to set
   */
  public void setK3(double k3) {
    this.k3 = k3;
  }
  
}
