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
 * A class defining the analysis model for a value on an area.
 * @author Lapo Gori
 * @since may 2017
 *
 */
public class AreaValueAm extends ValueAnalysisModel {

  private static final long serialVersionUID = 1L;

  @Override
  public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(2, 2);
    jacobian.mul(dl, cN);
    double detJ = jacobian.determinantLu();
    return detJ;
  }

  @Override
  public IMatrix getJacobian(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(2, 2);
    jacobian.mul(dl, cN);
    return jacobian;
  }

  @Override
  public IMatrix invertJacobian(IMatrix a) {
    IMatrix b = new IMatrix(2, 2);
    b.setElement(0, 0, a.getElement(1, 1));
    b.setElement(0, 1, -1.0 * a.getElement(1, 0));
    b.setElement(1, 0, -1.0 * a.getElement(0, 1));
    b.setElement(1, 1, a.getElement(0, 0));
    b.transpose();
    b.setScale(1.0 / a.determinantLu());
    return b;
  }

}
