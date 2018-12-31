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

package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

public abstract class ThermalDirectIntegration extends TimeDependentHeatTransfer {
  
  private static final long serialVersionUID = 1L;

  /** The time step length of this solution. */
  private double timeStepLength;

//  /** The current time step length of this solution. */
//  private double actualDeltaTime;

  /** The time vector of this solution. */
  private double[] timeVector = new double[2];

  /** The end time of this solution. */
  private double endTime;
  
  /* The matrices and vectors used */
  private IMatrix buu;
  private IMatrix bup;
  private IMatrix bpu;
  private IMatrix bpp;
  private IMatrix cuu;
  private IMatrix cup;
  private IMatrix cpu;
  private IMatrix cpp;
  //private IVector xu;
  //private IVector derivedXu;
  private IMatrix externalActions;
  
//  /**
//   * Returns the actualDeltaTime.
//   * @return the actualDeltaTime
//   */
//  public double getActualDeltaTime() {
//    return actualDeltaTime;
//  }

//  /**
//   * Sets the actualDeltaTime.
//   * @param actualDeltaTime the actualDeltaTime to set
//   */
//  public void setActualDeltaTime(double actualDeltaTime) {
//    this.actualDeltaTime = actualDeltaTime;
//  }

  /**
   * Returns the timeVector.
   * @return the timeVector
   */
  public double[] getTimeVector() {
    return timeVector;
  }

  /**
   * Sets the timeVector.
   * @param timeVector the timeVector to set
   */
  public void setTimeVector(double[] timeVector) {
    this.timeVector = timeVector;
  }
  
  /**
   * Returns the timeStepLength.
   * @return the timeStepLength
   */
  public double getTimeStepLength() {
    return timeStepLength;
  }

  /**
   * Sets the timeStepLength.
   * @param timeStepLength the timeStepLength to set
   */
  public void setTimeStepLength(double timeStepLength) {
    this.timeStepLength = timeStepLength;
  }

  /**
   * Returns the endTime.
   * @return the endTime
   */
  public double getEndTime() {
    return endTime;
  }

  /**
   * Sets the endTime.
   * @param endTime the endTime to set
   */
  public void setEndTime(double endTime) {
    this.endTime = endTime;
  }
  
  /**
   * Returns Buu matrix.
   * @return the buu
   */
  public IMatrix getBuu() {
    return buu;
  }

  /**
   * Sets Buu matrix.
   * @param buu the buu to set
   */
  public void setBuu(IMatrix buu) {
    this.buu = buu;
  }
  
  /**
   * Returns Bup matrix.
   * @return the buu
   */
  public IMatrix getBup() {
    return bup;
  }

  /**
   * Sets Bup matrix.
   * @param bup the bup to set
   */
  public void setBup(IMatrix bup) {
    this.bup = bup;
  }
  
  /**
   * Returns Bpu matrix.
   * @return the bpu
   */
  public IMatrix getBpu() {
    return bpu;
  }

  /**
   * Sets Bpu matrix.
   * @param bpu the bpu to set
   */
  public void setBpu(IMatrix bpu) {
    this.bpu = bpu;
  }

  /**
   * Returns Bpp matrix.
   * @return the bpp
   */
  public IMatrix getBpp() {
    return bpp;
  }

  /**
   * Sets Bpp matrix.
   * @param bpp the bpp to set
   */
  public void setBpp(IMatrix bpp) {
    this.bpp = bpp;
  }
  

  /**
   * Returns Cuu matrix.
   * @return the cuu
   */
  public IMatrix getCuu() {
    return cuu;
  }

  /**
   * Sets Cuu matrix.
   * @param cuu the cuu to set
   */
  public void setCuu(IMatrix cuu) {
    this.cuu = cuu;
  }

  /**
   * Returns Cup matrix.
   * @return the cpu
   */
  public IMatrix getCup() {
    return cup;
  }

  /**
   * Sets Cup matrix.
   * @param cup the cup to set
   */
  public void setCup(IMatrix cup) {
    this.cup = cup;
  }

  /**
   * Returns Cpu matrix.
   * @return the cpu
   */
  public IMatrix getCpu() {
    return cpu;
  }

  /**
   * Sets Cpu matrix.
   * @param cpu the cpu to set
   */
  public void setCpu(IMatrix cpu) {
    this.cpu = cpu;
  }
  
  /**
   * Returns Cpp matrix.
   * @return the cpp
   */
  public IMatrix getCpp() {
    return cpp;
  }

  /**
   * Sets Cpp matrix.
   * @param cpp the cpp to set
   */
  public void setCpp(IMatrix cpp) {
    this.cpp = cpp;
  }
  
  /**
   * Return X vector.
   * @return the x
   */
//  public IVector getXu() {
//    return xu;
//  }

  /**
   * Sets X vector.
   * @param x the x to set
   */
//  public void setXu(IVector xu) {
//    this.xu = xu;
//  }

  /**
   * Return X' vector.
   * @return the derivedX
   */
//  public IVector getDerivedXu() {
//    return derivedXu;
//  }

  /**
   * Set X' vector.
   * @param derivedX the derivedX to set
   */
//  public void setDerivedXu(IVector derivedXu) {
//    this.derivedXu = derivedXu;
//  }

  /**
   * Returns forces matrix.
   * @return the forces
   */
  public IMatrix getExternalActions() {
    return externalActions;
  }

  /**
   * Sets forces matrix.
   * @param forces the forces to set
   */
  public void setExternalActions(IMatrix externalActions) {
    this.externalActions = externalActions;
  }

}