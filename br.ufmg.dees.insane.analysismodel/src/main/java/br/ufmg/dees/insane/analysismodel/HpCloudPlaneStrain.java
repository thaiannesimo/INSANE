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
 * A class representing Plane Strain for hp Cloud method.
 * 
 * @author Hudson C. Reis Pereira, Felicio Bruzzi Barros, Roque L S Pitangueira
 * @since 10/01/2015
 * @version 10/01/2015, last modified 01 de 2015
 */
public class HpCloudPlaneStrain extends PlaneStrainMfree {

  private static final long serialVersionUID = 1L;

  /**
   * 
   */
  public HpCloudPlaneStrain() {
    super();
    // TODO Auto-generated constructor stub
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "HpCloudPlaneStrain";
  }

  /** MODIFICADO PARA O HP CLOUD */
  /** {@inheritDoc} */
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IVector n, IMatrix c) {
    int nGL = dG.getNumCol();
    IMatrix b = new IMatrix(4, nGL * 2);
    // IMatrix b = new IMatrix(3, nGL * 2); //alterado em 21/03/3015
    int problemDimension = c.getNumCol();
    if (problemDimension == 2) {
      for (int i = 0; i < nGL; i++) {
        b.setElement(0, (2 * i), dG.getElement(0, i)); // du/dx
        b.setElement(1, ((2 * i) + 1), dG.getElement(3, i)); // dv/dy
        b.setElement(2, (2 * i), dG.getElement(2, i)); // du/dy
        b.setElement(2, ((2 * i) + 1), dG.getElement(1, i)); // dv/dx
      }
    } else {
      for (int i = 0; i < nGL; i++) {
        b.setElement(0, 2 * i, dG.getElement(0, i));
        b.setElement(1, 2 * i + 1, dG.getElement(1, i));
        b.setElement(2, 2 * i, dG.getElement(1, i));
        b.setElement(2, 2 * i + 1, dG.getElement(0, i));
      }
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IMatrix n, IMatrix c) {
    IMatrix matrixN = new IMatrix(2, 2 * (n.getNumCol()));
    for (int i = 0; i < (n.getNumCol()); i++) {
      matrixN.setElement(0, 2 * i, n.getElement(0, i));
      matrixN.setElement(1, 2 * i + 1, n.getElement(1, i));
    }
    return matrixN;
  }

  // /** {@inheritDoc} */
  // @Override
  // public IMatrix getDualInternalVariablesOperator(IMatrix e) {
  // IMatrix d = new IMatrix(3, 3); //adaptado em 21/03/2015
  //
  // double ex = e.getElement(0, 0);
  // double vxy = e.getElement(0, 1);
  // double vxz = e.getElement(0, 2);
  //
  // double vyx = e.getElement(1, 0);
  // double ey = e.getElement(1, 1);
  // double vyz = e.getElement(1, 2);
  //
  // double vzx = e.getElement(2, 0);
  // double vzy = e.getElement(2, 1);
  // double ez = e.getElement(2, 2);
  //
  // double gxy = e.getElement(3, 3);
  //
  // double ax = 1.0 - vyz * vzy;
  // double ay = vxy + vxz * vzy;
  // double az = vxz + vyz * vxy;
  //
  // double bx = vyx + vyz * vzx;
  // double by = 1.0 - vxz * vzx;
  // double bz = vyz + vxz * vyx;
  //
  // double cx = vzx + vyx * vzy;
  // double cy = vzy + vxy * vzx;
  // double cz = 1.0 - vxy * vyx;
  //
  // double k = 1.0 / (ax * by - ay * bx);
  //
  // d.setElement(0, 0, ax * ex);
  // d.setElement(0, 1, ay * ex);
  // d.setElement(0, 2, 0.0);
  // //d.setElement(0, 3, az * ex);
  //
  // d.setElement(1, 0, bx * ey);
  // d.setElement(1, 1, by * ey);
  // d.setElement(1, 2, 0.0);
  // //d.setElement(1, 3, bz * ey);
  //
  // d.setElement(2, 0, 0.0);
  // d.setElement(2, 1, 0.0);
  // d.setElement(2, 2, gxy / k);
  // //d.setElement(2, 3, 0.0);
  //
  // //d.setElement(3, 0, cx * ez);
  // //d.setElement(3, 1, cy * ez);
  // //d.setElement(3, 2, 0.0);
  // //d.setElement(3, 3, cz * ez);
  //
  // d.setScale(k);
  //
  // return (d);
  // }
  /** {@inheritDoc} */
  @Override
  public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
    IMatrix a = new IMatrix(4, e.getNumCol());
    for (int i = 0; i < e.getNumRow(); i++) {
      for (int j = 0; j < e.getNumCol(); j++) {
        a.setElement(i, j, e.getElement(i, j));
      }

    }
    return a;
  }
}
