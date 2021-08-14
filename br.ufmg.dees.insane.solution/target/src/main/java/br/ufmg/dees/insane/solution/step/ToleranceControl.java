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

package br.ufmg.dees.insane.solution.step;

import java.io.Serializable;

/**
 * A class representing Convergence.
 * @author Samuel Penna
 * @since November 2008
 */
public class ToleranceControl implements Serializable {

  private static final long serialVersionUID = 1L;

  private double currentTolerance = 0.0001;
  private double toleranceLimit = 0.001;
  private boolean isControled = false;
  private double incFactor = 2.0;
  private int iterationControl = 20;

  /**
   * Creates a new Convergence.
   */
  public ToleranceControl() {

  }
  
  /**
   * Creates a new Convergence.
   */
  public ToleranceControl(boolean isControled) {
    this.isControled = isControled;
  }

  /**
   * Returns the tolerance.
   * @param tolerance the tolerance value
   * @param iteration the iteration value
   * @return the tolerance
   */
  public double getTolerance(double tolerance, int iteration) {
    if (iteration > iterationControl) {
      tolerance = tolerance * incFactor;
    } else if (iteration < iterationControl) {
      tolerance = currentTolerance;
    }
    if (tolerance > toleranceLimit) {
      tolerance = toleranceLimit;
    }
    return tolerance;
  }

  /**
   * The method return the getCurrentTolerance.
   * @return the currentTolerance
   */
  public double getCurrentTolerance() {
    return currentTolerance;
  }

  /**
   * The method sets the double.
   * @param currentTolerance the currentTolerance to set
   */
  public void setCurrentTolerance(double currentTolerance) {
    this.currentTolerance = currentTolerance;
  }

  /**
   * The method return the getToleranceLimit.
   * @return the toleranceLimit
   */
  public double getToleranceLimit() {
    return toleranceLimit;
  }

  /**
   * The method sets the double.
   * @param toleranceLimit the toleranceLimit to set
   */
  public void setToleranceLimit(double toleranceLimit) {
    this.toleranceLimit = toleranceLimit;
  }

  /**
   * The method return the isControled.
   * @return the isControled
   */
  public boolean isControled() {
    return isControled;
  }

  /**
   * The method sets the boolean.
   * @param isControled the isControled to set
   */
  public void setControled(boolean isControled) {
    this.isControled = isControled;
  }

  /**
   * The method return the getIncFactor.
   * @return the incFactor
   */
  public double getIncFactor() {
    return incFactor;
  }

  /**
   * The method sets the double.
   * @param incFactor the incFactor to set
   */
  public void setIncFactor(double incFactor) {
    this.incFactor = incFactor;
  }

  /**
   * The method return the getIterationControl.
   * @return the iterationControl
   */
  public int getIterationControl() {
    return iterationControl;
  }

  /**
   * The method sets the int.
   * @param iterationControl the iterationControl to set
   */
  public void setIterationControl(int iterationControl) {
    this.iterationControl = iterationControl;
  }

}