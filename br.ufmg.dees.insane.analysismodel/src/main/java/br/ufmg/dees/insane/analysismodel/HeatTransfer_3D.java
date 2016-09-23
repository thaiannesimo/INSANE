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

/**
 * A class representing an three-dimentional Heat Transfer analysis model of.
 * 
 * @author Guilherme Botelho, Roque Pitangueira
 * @since December 2010, last modified march 2011
 */
public class HeatTransfer_3D extends HeatTransferAM {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "HeatTransfer_3D";
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfInternalVariables() {
    return 3;
  }

  /** {@inheritDoc} */
  @Override
  public int getDominion() {
    return 3;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getInternalVariablesLabels() {
    String[] dLabels = { "dT/dx", "dT/dy", "dT/dz" };
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = { "qx", "qy", "qz" };
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    int n = this.getDominion();
    IMatrix d = new IMatrix(n, n);
    double ex = e.getElement(0, 0);
    double ey = e.getElement(1, 1);
    double ez = e.getElement(2, 2);
    d.setElement(0, 0, ex);
    d.setElement(1, 1, ey);
    d.setElement(2, 2, ez);
    return d;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDualInternalVariables() {
    return 3;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix invertJacobian(IMatrix jac) {
    IMatrix cof = new IMatrix(jac.getNumRow(), jac.getNumCol());
    double m00 = jac.getElement(1, 1) * jac.getElement(2, 2)
        - jac.getElement(1, 2) * jac.getElement(2, 1);
    double m01 = -1 * (jac.getElement(1, 0) * jac.getElement(2, 2)
        - jac.getElement(1, 2) * jac.getElement(2, 0));
    double m02 = jac.getElement(1, 0) * jac.getElement(2, 1)
        - jac.getElement(1, 1) * jac.getElement(2, 0);
    double m10 = -1 * jac.getElement(0, 1) * jac.getElement(2, 2)
        - jac.getElement(0, 2) * jac.getElement(2, 1);
    double m11 = jac.getElement(0, 0) * jac.getElement(2, 2)
        - jac.getElement(0, 2) * jac.getElement(2, 0);
    double m12 = -1 * jac.getElement(0, 0) * jac.getElement(2, 1)
        - jac.getElement(0, 1) * jac.getElement(2, 0);
    double m20 = jac.getElement(0, 1) * jac.getElement(1, 2)
        - jac.getElement(0, 2) * jac.getElement(1, 1);
    double m21 = -1 * jac.getElement(0, 0) * jac.getElement(1, 2)
        - jac.getElement(0, 2) * jac.getElement(1, 0);
    double m22 = jac.getElement(0, 0) * jac.getElement(1, 1)
        - jac.getElement(0, 1) * jac.getElement(1, 0);
    cof.setElement(0, 0, m00);
    cof.setElement(0, 1, m01);
    cof.setElement(0, 2, m02);
    cof.setElement(1, 0, m10);
    cof.setElement(1, 1, m11);
    cof.setElement(1, 2, m12);
    cof.setElement(2, 0, m20);
    cof.setElement(2, 1, m21);
    cof.setElement(2, 2, m22);
    cof.transpose();
    double det = jac.determinantLU();
    cof.scale(1 / det);
    return cof;
  }

}
