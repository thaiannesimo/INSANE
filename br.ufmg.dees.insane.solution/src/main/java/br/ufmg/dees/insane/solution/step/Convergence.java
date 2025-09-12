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

import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing Convergence.
 * @author Jamile Fuina, Roque Pitangueira
 * @since March 2005
 */
public class Convergence {

  private double tolerance;
  private boolean conv;
  private double error;
  private double norm1;
  private double norm2;

  /**
   * Creates a new Convergence.
   * @param tol the tolerance
   */
  public Convergence(double tol) {
    this.tolerance = tol;
  }

  /**
   * Returns if convergence occurs.
   * @return if convergence occurs
   */
  public boolean getConvergence() {
    return conv;
  }

  /**
   * Sets the tolerance.
   * @param tol the tolerance
   */
  public void setConvergence(double tol) {
    tolerance = tol;
  }

  /**
   * getError.
   * @return Returns the error.
   */
  public double getError() {
    return error;
  }

  /**
   * Checks if the convergence occurs.
   * @param v1 first vector
   * @param v2 second vector
   * @return if the convergence occurs
   */
  public boolean checkConvergence(IVector v1, IVector v2) {
    double aux1 = v1.dot(v1);
    double aux2 = v2.dot(v2);

    this.norm1 = Math.sqrt(aux1);
    this.norm2 = Math.sqrt(aux2);
    
    this.error = this.norm1 / this.norm2;

    return (this.norm1 < (this.norm2 * tolerance));
  }

}