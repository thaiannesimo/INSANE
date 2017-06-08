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
 * A class representing GfemLine_1D.
 * 
 * @author Felicio Bruzzi, Phillipe Alves, Roque Pitangueira
 * @since 2/2011
 */
public class GFemLine1D extends Line1D implements GFemAnalysisModel {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a GFemLine1_D Analysis Model.
   */
  public GFemLine1D() {
    super();
  }

  @Override
  public String getLabel() {
    return "GFemLine_1D";
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    IMatrix b = new IMatrix(1, d.getNumCol());
    for (int i = 0; i < b.getNumCol(); i++) {
      b.setElement(0, i, d.getElement(0, i));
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
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cn) {
    IMatrix t = new IMatrix(dl.getNumCol(), dl.getNumCol());
    t.setIdentity();
    return t;
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c) {
    IMatrix b = new IMatrix(1, dG.getNumCol());
    for (int i = 0; i < b.getNumCol(); i++) {
      b.setElement(0, i, dG.getElement(0, i));
    }

    return b;
  }

  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IMatrix n, IMatrix c) {
    return n;
  }

}
