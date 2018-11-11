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
 * @author Hudson C. Reis Pereira, Felicio Bruzzi Barros, Roque L S Pitangueira
 * @since 10/01/2015
 * @version 10/01/2015, last modified 01 de 2015
 */
public class HpCloudPlaneStrain extends PlaneStrainMfree {

  private static final long serialVersionUID = 1L;

  /**
   * Constructor.
   */
  public HpCloudPlaneStrain() {
    super();
  }

  @Override
  public String getLabel() {
    return "HpCloudPlaneStrain";
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IVector n, IMatrix c) {
    int nGl = dG.getNumCol();
    IMatrix b = new IMatrix(4, nGl * 2);
    int problemDimension = c.getNumCol();
    if (problemDimension == 2) {
      for (int i = 0; i < nGl; i++) {
        b.setElement(0, (2 * i), dG.getElement(0, i)); // du/dx
        b.setElement(1, ((2 * i) + 1), dG.getElement(3, i)); // dv/dy
        b.setElement(2, (2 * i), dG.getElement(2, i)); // du/dy
        b.setElement(2, ((2 * i) + 1), dG.getElement(1, i)); // dv/dx
      }
    } else {
      for (int i = 0; i < nGl; i++) {
        b.setElement(0, 2 * i, dG.getElement(0, i));
        b.setElement(1, 2 * i + 1, dG.getElement(1, i));
        b.setElement(2, 2 * i, dG.getElement(1, i));
        b.setElement(2, 2 * i + 1, dG.getElement(0, i));
      }
    }
    return b;
  }

  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IMatrix n, IMatrix c) {
    IMatrix matrixN = new IMatrix(2, 2 * (n.getNumCol()));
    for (int i = 0; i < (n.getNumCol()); i++) {
      matrixN.setElement(0, 2 * i, n.getElement(0, i));
      matrixN.setElement(1, 2 * i + 1, n.getElement(1, i));
    }
    return matrixN;
  }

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