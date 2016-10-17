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

package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * @author ramon
 *
 */
public class SolidMfree extends Solid {

  private static final long serialVersionUID = 1L;

  /**
   * 
   */
  public SolidMfree() {
    super();
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "SolidMfree";
  }

  /**
   * Returns the Internal Variable Operator matrix related to analysis model
   * type (Ex: matrix B).
   * 
   * @param dG The matrix containing global derivatives of shape functions.
   * @param dG2 The matrix containing global second derivatives of shape
   *          functions.
   * @param nG The vector containing shape functions in global coordinates.
   * @param c The matrix containing nodal coordinates in Cartesian system.
   * @return The matrix representing the transformation between internal
   *         variable and state variable (B).
   */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix dG2, IVector nG, IMatrix c) {
    // int nNos = d.getNumCol();
    // IMatrix invertJacobian;
    // IMatrix dG = new IMatrix(3, d.getNumCol());
    int nNos = nG.getSize();
    IMatrix b = new IMatrix(6, (3 * nNos));
    // dG.setZero();

    // invertJacobian = this.invertJacobian(this.getJacobian(d, c));
    // dG.mul(invertJacobian, d);

    for (int i = 0; i < nNos; i++) {
      b.setElement(0, (3 * i), dG.getElement(0, i)); // du/dx
      b.setElement(1, ((3 * i) + 1), dG.getElement(1, i)); // dv/dy
      b.setElement(2, ((3 * i) + 2), dG.getElement(2, i)); // dw/dz
      b.setElement(3, (3 * i), dG.getElement(1, i)); // du/dy
      b.setElement(3, ((3 * i) + 1), dG.getElement(0, i)); // dv/dx
      b.setElement(4, (3 * i), dG.getElement(2, i)); // du/dz
      b.setElement(4, ((3 * i) + 2), dG.getElement(0, i)); // dw/dx
      b.setElement(5, ((3 * i) + 1), dG.getElement(2, i)); // dv/dz
      b.setElement(5, ((3 * i) + 2), dG.getElement(1, i)); // dw/dy
    }
    return b;
  }
}
