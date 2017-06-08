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
 * A class representing a generalized Reissner Mindlin Plate.
 * 
 * @author Felicio Bruzzi, Roque Pitangueira
 * @since 10/28/2013, last modified October 2013
 */
public class GFemReissnerMindlinPlate extends ReissnerMindlinPlate implements GFemAnalysisModel {
  private static final long serialVersionUID = 1L;

  /**
   * Constructs a GFem Solid Analysis Model.
   */
  public GFemReissnerMindlinPlate() {
    super();
  }

  @Override
  public String getLabel() {
    return "GFemReissnerMindlinPlate";
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IVector n, IMatrix c) {
    int nNos = dG.getNumCol();
    IMatrix b = new IMatrix(5, (3 * nNos));
    int j = 0;
    int k = 0;
    for (int i = 0; i < dG.getNumCol(); i++) {
      j++;
      b.setElement(0, j, dG.getElement(0, i));
      b.setElement(1, (j + 1), dG.getElement(2, i));
      b.setElement(2, j, dG.getElement(2, i));
      b.setElement(2, (j + 1), dG.getElement(0, i));
      b.setElement(3, k, -dG.getElement(0, i));
      b.setElement(3, j, n.getElement(i));
      b.setElement(4, k, -dG.getElement(2, i));
      b.setElement(4, (j + 1), n.getElement(i));
      j = j + 2;
      k = k + 3;
    }
    return b;
  }
  
  //pra não linearidade geométrica
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c, IMatrix u) {
   // int nNos = dG.getNumCol();
   // IMatrix b = new IMatrix(3, (2 * nNos));

   // IMatrix l = new IMatrix(2, 2);
   // l.mul(dG, u);
   // l.transpose();

   // for (int i = 0; i < nNos; i++) {
   //   b.setElement(0, 2 * i, dG.getElement(0, i) * l.getElement(0, 0));
    //  b.setElement(0, 2 * i + 1, dG.getElement(0, i) * l.getElement(1, 0));
    //  b.setElement(1, 2 * i, dG.getElement(1, i) * l.getElement(0, 1));
    //  b.setElement(1, 2 * i + 1, dG.getElement(1, i) * l.getElement(1, 1));
    //  b.setElement(2, 2 * i, dG.getElement(0, i) * l.getElement(0, 1) + dG.getElement(1, i) * l.getElement(0, 0));
    //  b.setElement(2, 2 * i + 1, dG.getElement(0, i) * l.getElement(1, 1) + dG.getElement(1, i) * l.getElement(1, 0));
   // }
    return null;
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
    int nNos = dG.getNumCol();
    IMatrix b = new IMatrix(5, (3 * nNos));
    int j = 0;
    int k = 0;
    for (int i = 0; i < dG.getNumCol(); i++) {
      j++;
      b.setElement(0, j, dG.getElement(0, i));
      b.setElement(1, (j + 1), dG.getElement(2, i));
      b.setElement(2, j, dG.getElement(2, i));
      b.setElement(2, (j + 1), dG.getElement(0, i));
      b.setElement(3, k, -dG.getElement(0, i));
      b.setElement(3, j, n.getElement(i));
      b.setElement(4, k, -dG.getElement(2, i));
      b.setElement(4, (j + 1), n.getElement(i));
      j = j + 2;
      k = k + 3;
    }
    return b;
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c) {
    int nNos = dG.getNumCol();
    IMatrix b = new IMatrix(5, (3 * nNos));
    int j = 0;
    int k = 0;
    for (int i = 0; i < dG.getNumCol(); i++) {
      j++;
      b.setElement(0, j, dG.getElement(0, i));
      b.setElement(1, (j + 1), dG.getElement(2, i));
      b.setElement(2, j, dG.getElement(2, i));
      b.setElement(2, (j + 1), dG.getElement(0, i));
      b.setElement(3, k, -dG.getElement(0, i));
      b.setElement(3, j, n.getElement(0, i));
      b.setElement(4, k, -dG.getElement(2, i));
      b.setElement(4, (j + 1), n.getElement(0, i));
      j = j + 2;
      k = k + 3;
    }
    return b;
  }

  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IMatrix n, IMatrix c) {
    int nDoF = n.getNumCol();
    IMatrix matrixN = new IMatrix(3, (3 * nDoF));
    for (int i = 0; i < nDoF; i++) {
      for (int j = 0; j < 3; j++) {
        matrixN.setElement(j, (3 * i) + j, (n.getElement(0, i)));
      }
    }
    return matrixN;
  }

  // @Override
  // public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
  // int nDoF = n.getSize();
  // IMatrix matrixN = new IMatrix(3, (3 * nDoF));
  // for (int i = 0; i < nDoF; i++) {
  // for (int j = 0; j < 3; j++) {
  // matrixN.setElement(j, (3 * i) + j, (n.getElement(i)));
  // }
  // }
  // return matrixN;
  // }
}
