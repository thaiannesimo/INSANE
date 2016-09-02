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

package br.ufmg.dees.insane.solution.iterativestrategy;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * @author Samuel Penna, Roque Pitangueira
 *
 */
public class PivotSignControl implements SignControl {

  private static final long serialVersionUID = 1L;

  private double sign = 1.0;
  private IMatrix cuu;

  /**
   * The Constructor method for this class.
   * 
   * @param cuu the reduced stiffness matrix.
   */
  public PivotSignControl(IMatrix cuu) {
    this.cuu = cuu;
  }

  /** {@inheritDoc} */

  public double getSign() {
    IMatrix matL = new IMatrix(cuu.getNumRow(), cuu.getNumCol());
    IMatrix matU = new IMatrix(cuu.getNumRow(), cuu.getNumCol());
    cuu.genericL(matL, matU, 1.0);
    this.sign = this.getPivot(matU);
    return sign;
  }

  /**
   * Returns pivot.
   * 
   * @param c the matrix
   * @return the pivot
   */
  private double getPivot(IMatrix c) {
    double min = c.getElement(0, 0);
    for (int i = 1; i < c.getNumRow(); i++) {
      if (c.getElement(i, i) < min) {
        min = c.getElement(i, i);
      }
    }
    if (min < 0.0) {
      min = -1.0;
    } else {
      min = 1.0;
    }

    return min;
  }

}
