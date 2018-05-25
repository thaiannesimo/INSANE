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
  private double KI;
  
  /**
   * The mode II stress intensity factor KII.
   */
  private double KII;
  
  /**
   * The mode III stress intensity factor KIII.
   */
  private double KIII;

  /**
   * Returns the stress intensity factor KI.
   * @return the kI
   */
  public double getKI() {
    return KI;
  }

  /**
   * Sets the stress intensity factor KI.
   * @param kI the kI to set
   */
  public void setKI(double kI) {
    KI = kI;
  }

  /**
   * Returns the stress intensity factor KII.
   * @return the kII
   */
  public double getKII() {
    return KII;
  }

  /**
   * Sets the stress intensity factor KII.
   * @param kII the kII to set
   */
  public void setKII(double kII) {
    KII = kII;
  }

  /**
   * Returns the stress intensity factor KIII.
   * @return the kIII
   */
  public double getKIII() {
    return KIII;
  }

  /**
   * Sets the stress intensity factor KIII.
   * @param kIII the kIII to set
   */
  public void setKIII(double kIII) {
    KIII = kIII;
  }
  
  public abstract double getKI(double a, double W, double sigma);

}
