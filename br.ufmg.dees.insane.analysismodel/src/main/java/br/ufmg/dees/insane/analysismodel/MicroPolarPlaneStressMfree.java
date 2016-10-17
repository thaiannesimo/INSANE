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
 * A class representing an analysis model for a micro-polar continuum in a state
 * of plane-stress, adapted for meshfree methods.
 * 
 * @author Lapo Gori
 * @since June 2016
 */
public class MicroPolarPlaneStressMfree extends MicroPolarPlaneStress {

  private static final long serialVersionUID = 1L;

  /**
   * 
   */
  public MicroPolarPlaneStressMfree() {
    super();
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "MicroPolarPlaneStressMfree";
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

    // int nNos = dG.getNumCol();
    // IMatrix dG = new IMatrix(2, dG.getNumCol());
    int nNos = nG.getSize();
    IMatrix b = new IMatrix(6, (3 * nNos));
    // IMatrix j1 = this.invertJacobian(this.getJacobian(dG, c));
    // dG.mul(j1, dG);
    for (int i = 0; i < nNos; i++) {
      b.setElement(0, (3 * i), dG.getElement(0, i));
      b.setElement(1, ((3 * i) + 1), dG.getElement(0, i));
      b.setElement(1, ((3 * i) + 2), -nG.getElement(i));
      b.setElement(2, (3 * i), dG.getElement(1, i));
      b.setElement(2, ((3 * i) + 2), nG.getElement(i));
      b.setElement(3, ((3 * i) + 1), dG.getElement(1, i));
      b.setElement(4, ((3 * i) + 2), dG.getElement(0, i));
      b.setElement(5, ((3 * i) + 2), dG.getElement(1, i));
    }
    return b;
  }

}
