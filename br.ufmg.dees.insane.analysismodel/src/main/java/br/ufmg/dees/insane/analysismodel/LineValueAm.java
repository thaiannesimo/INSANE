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
 * A class defining the analysis model for a value on a line.
 * @author Lapo Gori
 * @since may 2017
 *
 */
public class LineValueAm extends ValueAnalysisModel {

  private static final long serialVersionUID = 1L;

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

  @Override
  public IMatrix getJacobian(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(dl.getNumRow(), cN.getNumCol());
    jacobian.mul(dl, cN);
    return jacobian;
  }

  @Override
  public IMatrix invertJacobian(IMatrix a) {
    double inv = 1 / a.getElement(0, 0);
    IMatrix b = new IMatrix(1, 1);
    b.setElement(0, 0, inv);
    return (b);
  }

}
