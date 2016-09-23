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
 * This class represents a membrane Analysis Model (a spacial plane stress).
 * 
 * @author Pitangueira, R. L. and Penna, S. S.
 * @since 23/03/2009
 *
 */
public class Membrane extends PlaneStress {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public int getDominion() {
    return 2;
  }

  /** {@inheritDoc} */
  @Override
  public int getGeometricDominion() {
    return 3;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getLocalCartesianNodalCoordsMatrix(IMatrix cn) {
    int nNos = cn.getNumRow();
    IMatrix r = this.getRotationMatrix(cn);
    IMatrix localCoords = new IMatrix(nNos, 2);
    for (int i = 0; i < nNos; i++) {
      IVector gc = new IVector(3);
      cn.getRow(i, gc);
      IVector lc = new IVector(3);
      lc.mul(r, gc);
      localCoords.setElement(i, 0, lc.getElement(0));
      localCoords.setElement(i, 1, lc.getElement(1));
    }
    return localCoords;
  }

  /**
   * Returns the rotation matrix for a frame in the space.
   * 
   * @param cN The matrix containing nodal coordinates in cartesian system.
   * @return The local stiffness matrix for the type of FrameAnalysisModel.
   */
  private IMatrix getRotationMatrix(IMatrix cN) {
    int i = 0;
    int j = 1;
    int m = cN.getNumRow() - 1;
    double xi = cN.getElement(i, 0);
    double yi = cN.getElement(i, 1);
    double zi = cN.getElement(i, 2);
    double xj = cN.getElement(j, 0);
    double yj = cN.getElement(j, 1);
    double zj = cN.getElement(j, 2);
    double xm = cN.getElement(m, 0);
    double ym = cN.getElement(m, 1);
    double zm = cN.getElement(m, 2);

    // Calculates the direction cosines of the z local axis
    double xim = xm - xi;
    double yim = ym - yi;
    double zim = zm - zi;
    double xij = xj - xi;
    double yij = yj - yi;
    double zij = zj - zi;
    double lzx = yij * zim - zij * yim;
    double lzy = xim * zij - zim * xij;
    double lzz = xij * yim - yij * xim;
    double dz = Math.sqrt(lzx * lzx + lzy * lzy + lzz * lzz);
    lzx = lzx / dz;
    lzy = lzy / dz;
    lzz = lzz / dz;

    double lxx = 0.0;
    double lxy = 0.0;
    double lxz = 0.0;
    double lyx = 0.0;
    double lyy = 0.0;
    double lyz = 0.0;

    // Calculates the direction cosines of the x local axis
    if (lzx == 0.0 && lzy == 0) {
      lxx = 1.0;
      lxy = 0.0;
      lxz = 0.0;
    } else {
      lxx = -1.0 / Math.sqrt(1.0 + (lzx / lzy) * (lzx / lzy));
      lxy = 1.0 / Math.sqrt(1.0 + (lzy / lzx) * (lzy / lzx));
      lxz = 0.0;
    }

    // Calculates the direction cosines of the y local axis
    if (lzx == 0.0 && lzy == 0) {
      lyx = 0.0;
      lyy = 1.0;
      lyz = 0.0;
    } else {
      lyx = -lxy * lzz;
      lyy = lzz * lxx;
      lyz = lzx * lxy - lzy * lxx;
      double dy = Math.sqrt(lyx * lyx + lyy * lyy + lyz * lyz);
      lyx = lyx / dy;
      lyy = lyy / dy;
      lyz = lyz / dy;
    }

    IMatrix l = new IMatrix(3, 3);
    l.setElement(0, 0, lxx);
    l.setElement(0, 1, lxy);
    l.setElement(0, 2, lxz);
    l.setElement(1, 0, lyx);
    l.setElement(1, 1, lyy);
    l.setElement(1, 2, lyz);
    l.setElement(2, 0, lzx);
    l.setElement(2, 1, lzy);
    l.setElement(2, 2, lzz);

    return l;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getInternalVariablesLabels() {
    // EPSILONxx, EPSILONyy, GAMMAxy, EPSILONzz
    String[] dLabels = { "Generalized_Strain_Dxx", "Generalized_Strain_Dyy",
        "Generalized_Strain_Dxy" };
    // String[] dLabels = { "\u03b5xx", "\u03b5yy", "\u03b3xy", "\u03b5zz" };
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getDualInternalVariablesLabels() {
    // SIGMAxx, SIGMAyy, TAUxy, SIGMAzz
    String[] dLabels = { "Generalized_Stress_Sxx", "Generalized_Stress_Syy",
        "Generalized_Stress_Sxy" };
    // String[] dLabels = { "\u03c3xx", "\u03c3yy", "\u03c4xy", "\u03c3zz" };
    return dLabels;
  }

}
