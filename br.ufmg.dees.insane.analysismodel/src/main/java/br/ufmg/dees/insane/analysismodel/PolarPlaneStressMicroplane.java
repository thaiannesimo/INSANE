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

import java.io.Serializable;

/**
 * A class representing a PolarPlaneStressMicroplane.
 * 
 * @author Jamile Fuina
 * @since 03/09/2008
 */
public class PolarPlaneStressMicroplane extends PolarPlane implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Polar Plane Stress Analysis Model.
   */
  public PolarPlaneStressMicroplane() {
    super();
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    int nNos = d.getNumCol();
    IMatrix dG = new IMatrix(2, d.getNumCol());
    IMatrix b = new IMatrix(9, (3 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
    dG.mul(j1, d);
    for (int i = 0; i < nNos; i++) {
      b.setElement(0, (3 * i), dG.getElement(0, i));
      b.setElement(1, ((3 * i) + 1), dG.getElement(0, i));
      b.setElement(1, ((3 * i) + 2), -n.getElement(i));
      b.setElement(2, (3 * i), dG.getElement(1, i));
      b.setElement(2, ((3 * i) + 2), n.getElement(i));
      b.setElement(3, ((3 * i) + 1), dG.getElement(1, i));
      b.setElement(4, (3 * i), dG.getElement(0, i));
      b.setElement(4, ((3 * i) + 1), dG.getElement(1, i));
      b.setElement(5, ((3 * i) + 2), dG.getElement(0, i));
      b.setElement(6, ((3 * i) + 2), dG.getElement(1, i));
      b.setElement(7, ((3 * i) + 2), dG.getElement(0, i));
      b.setElement(8, ((3 * i) + 2), dG.getElement(1, i));
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
    double lf = p.getElement(3, 0);
    double ni = p.getElement(0, 1);
    double eta = p.getElement(0, 4);
    double g = p.getElement(3, 3);
    double c2 = (2.0 * eta * eta) / (2.0 * eta - g * lf * lf);
    double c3 = (2.0 * eta) * (g * lf * lf - eta) / (2.0 * eta - g * lf * lf);
    int nNos = (e.getNumCol()) / 3;
    for (int i = 0; i < nNos; i++) {
      e.setElement(4, (3 * i), (ni / (ni - 1.0)) * (e.getElement(4, (3 * i))));
      e.setElement(4, ((3 * i) + 1), (ni / (ni - 1.0)) * (e.getElement(4, ((3 * i) + 1))));
      e.setElement(5, ((3 * i) + 2), lf * (e.getElement(5, ((3 * i) + 2))));
      e.setElement(6, ((3 * i) + 2), lf * (e.getElement(6, ((3 * i) + 2))));
      e.setElement(7, ((3 * i) + 2), (-c3 * lf / c2) * (e.getElement(7, ((3 * i) + 2))));
      e.setElement(8, ((3 * i) + 2), (-c3 * lf / c2) * (e.getElement(8, ((3 * i) + 2))));
    }
    return e;
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "PolarPlaneStressMicroplane";
  }

}
