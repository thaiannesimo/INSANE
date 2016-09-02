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
public class AxisymmetricMfree extends Axisymmetric {

  private static final long serialVersionUID = 1L;
  private static final double ZERO = 1.0e-10;

  /**
   * 
   */
  public AxisymmetricMfree() {
    super();
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "AxisymmetricMfree";
  }

  /**
   * Returns the Internal Variable Operator matrix related to analysis model type (Ex: matrix B).
   * 
   * @param dG The matrix containing global derivatives of shape functions.
   * @param dG2 The matrix containing global second derivatives of shape functions.
   * @param nG The vector containing shape functions in global coordinates.
   * @param c The matrix containing nodal coordinates in Cartesian system.
   * @param u The matrix.
   * @return The matrix representing the transformation between internal variable and state variable
   *         (B).
   */

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix dG2, IVector nG, IMatrix c,
      IMatrix u) {
    // int nNos = d.getNumCol();
    // IMatrix dG = new IMatrix(2, d.getNumCol());
    int nNos = nG.getSize();
    IMatrix b = new IMatrix(4, (2 * nNos));
    // IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
    // dG.mul(j1, d);

    IMatrix l = new IMatrix(2, 2);
    l.mul(dG, u);
    l.transpose();

    IVector x = new IVector(nNos);
    IVector deltaX = new IVector(nNos);
    x.zero();
    deltaX.zero();
    c.getColumn(0, x); // nodal x-coordinates
    u.getColumn(0, deltaX); // nodal x-displacements
    double r = x.dot(nG); // radius at the integration point
    double l33Up = deltaX.dot(nG);
    double l33 = l33Up / r;

    for (int i = 0; i < nNos; i++) {
      b.setElement(0, 2 * i, dG.getElement(0, i) * l.getElement(0, 0));
      b.setElement(0, 2 * i + 1, dG.getElement(0, i) * l.getElement(1, 0));
      b.setElement(1, 2 * i, dG.getElement(1, i) * l.getElement(0, 1));
      b.setElement(1, 2 * i + 1, dG.getElement(1, i) * l.getElement(1, 1));

      // u/r -> hoop strain
      if (r < ZERO) {
        b.setElement(2, 2 * i, l33 * b.getElement(0, (2 * i)));
      } else {
        b.setElement(2, 2 * i, l33 * (nG.getElement(i)) / r);
      }

      b.setElement(3, 2 * i,
          dG.getElement(0, i) * l.getElement(0, 1) + dG.getElement(1, i) * l.getElement(0, 0));
      b.setElement(3, 2 * i + 1,
          dG.getElement(0, i) * l.getElement(1, 1) + dG.getElement(1, i) * l.getElement(1, 0));
    }
    return b;
  }
}
