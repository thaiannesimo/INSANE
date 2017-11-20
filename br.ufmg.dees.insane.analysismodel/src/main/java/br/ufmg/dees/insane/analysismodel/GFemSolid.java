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
 * A class representing GfemSolid.
 * 
 * @author Felicio Bruzzi, Phillipe Alves, Roque Pitangueira
 * @since 2/2011
 */
public class GFemSolid extends Solid implements GFemAnalysisModel {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a GFem Solid Analysis Model.
   */
  public GFemSolid() {
    super();
  }

  @Override
  public String getLabel() {
    return "GFemSolid";
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IVector n, IMatrix c) {
    int nGL = dG.getNumCol();
    IMatrix b = new IMatrix(6, (3 * nGL));
    for (int i = 0; i < nGL; i++) {
      b.setElement(0, (3 * i), dG.getElement(0, i)); // du/dx
      b.setElement(1, ((3 * i) + 1), dG.getElement(4, i)); // dv/dy
      b.setElement(2, ((3 * i) + 2), dG.getElement(8, i)); // dw/dz
      b.setElement(3, (3 * i), dG.getElement(3, i)); // du/dy
      b.setElement(3, ((3 * i) + 1), dG.getElement(1, i)); // dv/dx
      b.setElement(4, (3 * i), dG.getElement(6, i)); // du/dz
      b.setElement(4, ((3 * i) + 2), dG.getElement(2, i)); // dw/dx
      b.setElement(5, ((3 * i) + 1), dG.getElement(7, i)); // dv/dz
      b.setElement(5, ((3 * i) + 2), dG.getElement(5, i)); // dw/dy
    }
    return b;
  }

  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IMatrix n, IMatrix c) {
    IMatrix matrixN = new IMatrix(3, 3 * (n.getNumCol()));
    for (int i = 0; i < (n.getNumCol()); i++) {
      matrixN.setElement(0, 3 * i, n.getElement(0, i));
      matrixN.setElement(1, 3 * i + 1, n.getElement(1, i));
      matrixN.setElement(2, 3 * i + 2, n.getElement(2, i));
    }
    return matrixN;
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c) {
    int nGL = dG.getNumCol();
    IMatrix b = new IMatrix(6, (3 * nGL));
    for (int i = 0; i < nGL; i++) {
      b.setElement(0, (3 * i), dG.getElement(0, i)); // du/dx
      b.setElement(1, ((3 * i) + 1), dG.getElement(4, i)); // dv/dy
      b.setElement(2, ((3 * i) + 2), dG.getElement(8, i)); // dw/dz
      b.setElement(3, (3 * i), dG.getElement(3, i)); // du/dy
      b.setElement(3, ((3 * i) + 1), dG.getElement(1, i)); // dv/dx
      b.setElement(4, (3 * i), dG.getElement(6, i)); // du/dz
      b.setElement(4, ((3 * i) + 2), dG.getElement(2, i)); // dw/dx
      b.setElement(5, ((3 * i) + 1), dG.getElement(7, i)); // dv/dz
      b.setElement(5, ((3 * i) + 2), dG.getElement(5, i)); // dw/dy
    }
    return b;
  }
  
  //pra não linearidade geométrica BL1
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c, IMatrix u) {
   
    int nNos = dG.getNumCol();
    IMatrix b = new IMatrix(6, (3 * nNos));

    IMatrix l = new IMatrix(dG.getNumRow(), u.getNumCol());
    l.mul(dG, u);
    
    for (int i = 0; i < nNos; i++) {
      b.setElement(0, 2 * i, dG.getElement(0, i) * l.getElement(0, 0));
      b.setElement(1, 2 * i, dG.getElement(3, i) * l.getElement(3, 0));
      b.setElement(2, 2 * i, dG.getElement(6, i) * l.getElement(6, 0));
      b.setElement(3, 2 * i, dG.getElement(3, i) * l.getElement(0, 0) + dG.getElement(0, i) * l.getElement(3, 0));
      b.setElement(4, 2 * i, dG.getElement(6, i) * l.getElement(0, 0) + dG.getElement(0, i) * l.getElement(6, 0));
      b.setElement(5, 2 * i, dG.getElement(6, i) * l.getElement(3, 0) + dG.getElement(3, i) * l.getElement(6, 0));
      b.setElement(0, (2 * i) + 1, dG.getElement(1, i) * l.getElement(1, 1));
      b.setElement(1, (2 * i) + 1, dG.getElement(4, i) * l.getElement(4, 1));
      b.setElement(2, (2 * i) + 1, dG.getElement(7, i) * l.getElement(7, 1));
      b.setElement(3, (2 * i) + 1, dG.getElement(4, i) * l.getElement(1, 1) + dG.getElement(1, i) * l.getElement(4, 1));
      b.setElement(4, (2 * i) + 1, dG.getElement(7, i) * l.getElement(1, 1) + dG.getElement(1, i) * l.getElement(7, 1));
      b.setElement(5, (2 * i) + 1, dG.getElement(7, i) * l.getElement(4, 1) + dG.getElement(4, i) * l.getElement(7, 1));
      b.setElement(0, (2 * i) + 2, dG.getElement(2, i) * l.getElement(2, 2));
      b.setElement(1, (2 * i) + 2, dG.getElement(5, i) * l.getElement(5, 2));
      b.setElement(2, (2 * i) + 2, dG.getElement(8, i) * l.getElement(8, 2));
      b.setElement(3, (2 * i) + 2, dG.getElement(5, i) * l.getElement(2, 2) + dG.getElement(2, i) * l.getElement(5, 2));
      b.setElement(4, (2 * i) + 2, dG.getElement(8, i) * l.getElement(2, 2) + dG.getElement(2, i) * l.getElement(8, 2));
      b.setElement(5, (2 * i) + 2, dG.getElement(8, i) * l.getElement(5, 2) + dG.getElement(5, i) * l.getElement(8, 2));
    }

    return b;

  }
  
  //pra não linearidade geométrica matriz nao linear BNL
  @Override
  public IMatrix getNonLinearInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c) {
    
    return null;
  }
  
//pra não linearidade geométrica matriz nao linear
  @Override
  public IVector getGreenInternalVariables(IMatrix d, IMatrix d2, IMatrix n, IMatrix c, IMatrix u) {
    
    return null;
  }
  
  //pra não linearidade geométrica matriz nao linear
  @Override
  public IVector getAlmansiInternalVariables(IMatrix d, IMatrix d2, IMatrix n, IMatrix c, IMatrix u) {
    
    return null;
  }
}
