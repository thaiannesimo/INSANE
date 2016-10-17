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

import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A plane stress mesh free analysis model used along with the BarCell (line 2D)
 * element.
 * 
 * @author Ramon P Silva and Marcella P Andrade.
 */
public class Line_2D_PlaneStressMfree extends PlaneStressMfree {

  private static final long serialVersionUID = 1L;

  /**
   * Constructor.
   */
  public Line_2D_PlaneStressMfree() {
    super();
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "Line2DPlaneStressMfree";
  }

  /** {@inheritDoc} */
  @Override
  public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(dl.getNumRow(), cN.getNumCol());
    jacobian.mul(dl, cN);
    double j = 0;
    for (int i = 0; i < jacobian.getNumCol(); i++) {
      j += jacobian.getElement(0, i) * jacobian.getElement(0, i);
    }
    return Math.sqrt(j);
  }

  /**
   * Returns the jacobian matrix.
   * 
   * @param dl The matrix of local derivates.
   * @param cN The matrix of nodal coordinates.
   * @return dl * cN The jacobian matrix.
   */
  @Override
  public IMatrix getJacobian(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(dl.getNumRow(), cN.getNumCol());
    jacobian.mul(dl, cN);
    return jacobian;
  }

  /**
   * Returns the inverse of jacobian matrix.
   * 
   * @param a The jacobian matrix.
   * @return the inverse of jacobian matrix.
   */
  @Override
  public IMatrix invertJacobian(IMatrix a) {
    double inv = 1 / a.getElement(0, 0);
    IMatrix b = new IMatrix(1, 1);
    b.setElement(0, 0, inv);
    return (b);
  }

  /** {@inheritDoc} */
  @Override
  public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
    // used in Plane Stress, but here it is a line 2D being used.
    // this affected the force vector of mesh free problems resulting in force *
    // thickness after
    // integration on the boundary.
    // return (gps.getThickness());
    return 1.0;
  }

}
