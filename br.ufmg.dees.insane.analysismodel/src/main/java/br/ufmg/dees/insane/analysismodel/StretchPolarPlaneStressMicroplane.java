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
 * A class representing a StretchPolarPlaneStressMicroplane.
 * 
 * @author Jamile Fuina
 * @since 04/09/2008
 */
public class StretchPolarPlaneStressMicroplane extends StretchPolarPlane implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Stretch Plane Stress Analysis Model.
   */
  public StretchPolarPlaneStressMicroplane() {
    super();
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    int nNos = d.getNumCol();
    IMatrix dG = new IMatrix(2, d.getNumCol());
    IMatrix b = new IMatrix(12, (4 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
    dG.mul(j1, d);
    for (int i = 0; i < nNos; i++) {
      b.setElement(0, (4 * i), dG.getElement(0, i));
      b.setElement(1, ((4 * i) + 1), dG.getElement(0, i));
      b.setElement(1, ((4 * i) + 2), -n.getElement(i));
      b.setElement(2, (4 * i), dG.getElement(1, i));
      b.setElement(2, ((4 * i) + 2), n.getElement(i));
      b.setElement(3, ((4 * i) + 1), dG.getElement(1, i));
      b.setElement(4, (4 * i), dG.getElement(0, i));
      b.setElement(4, ((4 * i) + 1), dG.getElement(1, i));
      b.setElement(4, ((4 * i) + 3), n.getElement(i));
      b.setElement(5, ((4 * i) + 3), n.getElement(i));
      b.setElement(6, ((4 * i) + 3), dG.getElement(0, i));
      b.setElement(7, ((4 * i) + 3), dG.getElement(1, i));
      b.setElement(8, ((4 * i) + 2), dG.getElement(0, i));
      b.setElement(9, ((4 * i) + 2), dG.getElement(1, i));
      b.setElement(10, ((4 * i) + 2), dG.getElement(0, i));
      b.setElement(11, ((4 * i) + 2), dG.getElement(1, i));
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
    double lf = p.getElement(3, 0);
    double la = p.getElement(4, 5);
    double h = p.getElement(3, 4);
    double c = p.getElement(3, 5);
    double elast = p.getElement(0, 0);
    double ni = p.getElement(0, 1);
    double lambda = (elast * ni) / ((1.0 - 2.0 * ni) * (1.0 + ni));
    double g = p.getElement(3, 3);
    double aux1 = lambda + (c * c / h);
    double aux2 = -(aux1 + 2.0 * g);
    double eta = p.getElement(0, 4);
    double c2 = (2.0 * eta * eta) / (2.0 * eta - g * lf * lf);
    double c3 = (2.0 * eta) * (g * lf * lf - eta) / (2.0 * eta - g * lf * lf);
    int nNos = (e.getNumCol()) / 4;
    for (int i = 0; i < nNos; i++) {
      e.setElement(4, (4 * i), (aux1 / aux2) * (e.getElement(4, (4 * i))));
      e.setElement(4, ((4 * i) + 1), (aux1 / aux2) * (e.getElement(4, ((4 * i) + 1))));
      e.setElement(4, ((4 * i) + 3), (c / aux2) * (e.getElement(4, ((4 * i) + 3))));
      e.setElement(6, ((4 * i) + 3), la * (e.getElement(6, ((4 * i) + 3))));
      e.setElement(7, ((4 * i) + 3), la * (e.getElement(7, ((4 * i) + 3))));
      e.setElement(8, ((4 * i) + 2), lf * (e.getElement(8, ((4 * i) + 2))));
      e.setElement(9, ((4 * i) + 2), lf * (e.getElement(9, ((4 * i) + 2))));
      e.setElement(10, ((4 * i) + 2), (-c3 * lf / c2) * (e.getElement(10, ((4 * i) + 2))));
      e.setElement(11, ((4 * i) + 2), (-c3 * lf / c2) * (e.getElement(11, ((4 * i) + 2))));
    }
    return e;
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "StretchPolarPlaneStressMicroplane";
  }

}
