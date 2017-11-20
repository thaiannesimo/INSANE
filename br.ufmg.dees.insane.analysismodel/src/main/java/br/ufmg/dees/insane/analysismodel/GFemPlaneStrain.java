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
 * A class representing GfemPlaneStress.
 * 
 * @author Felicio Bruzzi, Phillipe Alves, Roque Pitangueira
 * @since 3/2012
 */
public class GFemPlaneStrain extends PlaneStrain implements GFemAnalysisModel {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Plane Strain Analysis Model.
   */
  public GFemPlaneStrain() {
    super();
  }

  @Override
  public String getLabel() {
    return "GFemPlaneStrain";
  }

  /** MODIFICADO PARA GL */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c) {
    int nGL = dG.getNumCol();
    IMatrix b = new IMatrix(3, nGL * 2);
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
  
 //pra não linearidade geométrica BL1
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c, IMatrix u) {
    int nNos = dG.getNumCol();
    IMatrix b = new IMatrix(3, (2 * nNos));

    IMatrix l = new IMatrix(dG.getNumRow(), u.getNumCol());
    l.mul(dG, u);

    for (int i = 0; i < nNos; i++) {
      b.setElement(0, 2 * i, dG.getElement(0, i) * l.getElement(0, 0));
      b.setElement(0, 2 * i + 1, dG.getElement(1, i) * l.getElement(1, 1));
      b.setElement(1, 2 * i, dG.getElement(2, i) * l.getElement(2, 0));
      b.setElement(1, 2 * i + 1, dG.getElement(3, i) * l.getElement(3, 1));
      b.setElement(2, 2 * i, dG.getElement(0, i) * l.getElement(2, 0) + dG.getElement(2, i) * l.getElement(0, 0));
      b.setElement(2, 2 * i + 1, dG.getElement(1, i) * l.getElement(3, 1) + dG.getElement(3, i) * l.getElement(1, 1));
    }
    return b;
  }
  
  //pra não linearidade geométrica matriz nao linear BNL
  @Override
  public IMatrix getNonLinearInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c) {
    int nNos = dG.getNumCol();
    IMatrix b = new IMatrix(4, 2 * nNos);
    
    for (int i = 0; i < nNos; i++) {
      b.setElement(0, 2 * i, dG.getElement(0, i));
      b.setElement(1, 2 * i, dG.getElement(2, i));
      b.setElement(2, 2 * i + 1, dG.getElement(1, i));
      b.setElement(3, 2 * i + 1, dG.getElement(3, i));
    }
    return b;
  }
  
  //pra não linearidade geométrica tensores S e fi
  @Override
  public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {
    IMatrix mat = new IMatrix(4, 4);
    mat.setElement(0, 0, a.getElement(0));
    mat.setElement(0, 1, a.getElement(2));
    mat.setElement(1, 1, a.getElement(1));
    mat.setElement(1, 0, a.getElement(2));
    mat.setElement(2, 2, a.getElement(0));
    mat.setElement(2, 3, a.getElement(2));
    mat.setElement(3, 3, a.getElement(1));
    mat.setElement(3, 2, a.getElement(2));
    return mat;
  }
  
  
  //pra não linearidade geométrica matriz nao linear
  @Override
  public IVector getGreenInternalVariables(IMatrix d, IMatrix d2, IMatrix n, IMatrix c, IMatrix u) {
    IVector displ = new IVector(u.getNumRow() * u.getNumCol());
    int k = 0;
    for (int i = 0; i < u.getNumRow(); i++) {
      for (int j = 0; j < u.getNumCol(); j++) {
        displ.setElement(k, u.getElement(i, j));
        k++;
      }
    }
    IMatrix t = this.getTransformationMatrix(d, c);
    IMatrix matrixB = this.getInternalVariablesOperator(d, d2, n, c);
    this.modifyInternalVariablesOperator(matrixB, null);
    IMatrix matrixB1 = this.getInternalVariablesOperator(d, d2, n, c, u);
    this.modifyInternalVariablesOperator(matrixB1, null);

    IVector displ2 = t.mul(displ);
    IVector linearIntVar = new IVector(matrixB.getNumRow());
    linearIntVar = matrixB.mul(displ2);
    IVector nonLinearIntVar = new IVector(matrixB.getNumRow());
    nonLinearIntVar = matrixB1.mul(displ2);
    nonLinearIntVar.scale(0.5);
    linearIntVar.add(nonLinearIntVar);

    return linearIntVar;

  }
  
  //pra não linearidade geométrica matriz nao linear
  @Override
  public IVector getAlmansiInternalVariables(IMatrix d, IMatrix d2, IMatrix n, IMatrix c, IMatrix u) {
    IMatrix ucn = new IMatrix(c.getNumRow(), c.getNumCol());
    ucn.add(c, u);
    IVector displ = new IVector(u.getNumRow() * u.getNumCol());
    int k = 0;
    for (int i = 0; i < u.getNumRow(); i++) {
      for (int j = 0; j < u.getNumCol(); j++) {
        displ.setElement(k, u.getElement(i, j));
        k++;
      }
    }
    IMatrix t = this.getTransformationMatrix(d, ucn);
    IMatrix matrixB = this.getInternalVariablesOperator(d, d2, n, ucn);
    this.modifyInternalVariablesOperator(matrixB, null);
    IMatrix matrixB1 = this.getInternalVariablesOperator(d, d2, n, ucn, u);
    this.modifyInternalVariablesOperator(matrixB1, null);

    IVector displ2 = t.mul(displ);
    IVector linearIntVar = new IVector(matrixB.getNumRow());
    linearIntVar = matrixB.mul(displ2);
    IVector nonLinearIntVar = new IVector(matrixB.getNumRow());
    nonLinearIntVar = matrixB1.mul(displ2);
    nonLinearIntVar.scale(-0.5);
    linearIntVar.add(nonLinearIntVar);

    return linearIntVar;
  }

  // @Override
  // public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IVector
  // n, IMatrix c) {
  // int nNos = d.getNumCol();
  // //IMatrix dG = new IMatrix(2, d.getNumCol());
  // IMatrix b = new IMatrix(4, 2 * nNos);
  // dG.setZero();
  // b.setZero();
  // IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
  // //dG.mul(j1, d);
  // for (int i = 0; i < nNos; i++) {
  // b.setElement(0, 2 * i, dG.getElement(0, i));
  // b.setElement(1, 2 * i + 1, dG.getElement(1, i));
  // b.setElement(2, 2 * i, dG.getElement(1, i));
  // b.setElement(2, 2 * i + 1, dG.getElement(0, i));
  // }
  // return b;
  // }

  // @Override
  // public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IVector
  // n, IMatrix c) {
  // int nGL = dG.getNumCol();
  // IMatrix b = new IMatrix(3, (2 * nGL));
  // b.setZero();
  // for (int i = 0; i < nGL; i++) {
  // b.setElement(0, (2 * i), dG.getElement(0, i));
  // b.setElement(1, ((2 * i) + 1), dG.getElement(1, i));
  // b.setElement(2, (2 * i), dG.getElement(1, i));
  // b.setElement(2, ((2 * i) + 1), dG.getElement(0, i));
  // }
  // return b;
  // }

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
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix matrixT = new IMatrix(dl.getNumCol() * 2, dl.getNumCol() * 2);
    matrixT.setIdentity();
    return matrixT;
  }

}
