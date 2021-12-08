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

package br.ufmg.dees.insane.analysismodel.nonlinear;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a generalized Marguerre Plane Shell.
 * @author Danilo Bento Oliveira, Samuel Silva Penna
 * @since 13/05/2020
 */

public class GFemMarguerrePlaneShell extends MarguerrePlaneShell implements GFemNonLinearAnalysisModel {
  private static final long serialVersionUID = 1L;

  /**
   * Constructs a GFem Solid Analysis Model.
   */
  public GFemMarguerrePlaneShell() {
    super();
  }

  @Override
  public String getLabel() {
    return "GFemMarguerrePlaneShell";
  }
  
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d, IMatrix n, IMatrix c) {
    int nNos = dG.getNumCol();
    IMatrix b = new IMatrix(8, (5 * nNos));
      
    IMatrix z = new IMatrix(d.getNumCol(), 1);
    for (int i = 0; i < d.getNumCol(); i++) {
      z.setElement(i, 0, c.getElement(i, 2));  
    }
    IMatrix dz = new IMatrix(2, 1);

    IMatrix originaldG = new IMatrix(2, d.getNumCol());
    
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
    originaldG.mul(j1, d);
    dz.mul(originaldG, z);

    for (int i = 0; i < nNos; i++) {
      b.setElement(0, (5 * i),     dG.getElement(0, i));
      b.setElement(0, (5 * i) + 2, dG.getElement(0, i) * dz.getElement(0, 0));
      b.setElement(1, (5 * i) + 1, dG.getElement(2, i));
      b.setElement(1, (5 * i) + 2, dG.getElement(2, i) * dz.getElement(1, 0));
      b.setElement(2, (5 * i),     dG.getElement(2, i));
      b.setElement(2, (5 * i) + 1, dG.getElement(0, i));
      b.setElement(2, (5 * i) + 2, dG.getElement(0, i) * dz.getElement(1, 0) + dG.getElement(2, i)  * dz.getElement(0, 0));
      b.setElement(3, (5 * i) + 4, dG.getElement(0, i));
      b.setElement(4, (5 * i) + 3, -dG.getElement(2, i));
      b.setElement(5, (5 * i) + 3, -dG.getElement(0, i));
      b.setElement(5, (5 * i) + 4, dG.getElement(2, i));
      b.setElement(6, (5 * i) + 2, dG.getElement(0, i));
      b.setElement(6, (5 * i) + 4, n.getElement(0, i));
      b.setElement(7, (5 * i) + 2, dG.getElement(2, i));
      b.setElement(7, (5 * i) + 3, -n.getElement(0, i));
    }
    return b;
  }
  
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c, IMatrix u) {
    int nNos = dG.getNumCol();
    IMatrix b = new IMatrix(8, (5 * nNos));
    
    IMatrix aux = new IMatrix(nNos, 1);
    
    if (u.getElement(3, 2) != 0) {
      aux = new IMatrix(nNos, 1); 
    }
    
    for (int i = 0; i < aux.getNumRow(); i++) {
      aux.setElement(i, 0, u.getElement(i, 2));
    }
    
    IMatrix l = new IMatrix(dG.getNumRow(), u.getNumCol());
    l.mul(dG, u);
            
    for (int i = 0; i < nNos; i++) {
    //  b.setElement(0, (5 * i), dG.getElement(0, i) * l.getElement(0, 0));
    //  b.setElement(0, (5 * i) + 1, dG.getElement(1, i) * l.getElement(1, 1));
    //  b.setElement(1, (5 * i), dG.getElement(2, i) * l.getElement(2, 0));
    //  b.setElement(1, (5 * i) + 1, dG.getElement(3, i) * l.getElement(3, 1));
    //  b.setElement(2, (5 * i), dG.getElement(0, i) * l.getElement(2, 0) + dG.getElement(2, i) * l.getElement(0, 0));
    //  b.setElement(2, (5 * i) + 1, dG.getElement(1, i) * l.getElement(3, 1) + dG.getElement(3, i) * l.getElement(1, 1));
      b.setElement(0, (5 * i) + 2, dG.getElement(0, i) * l.getElement(0, 2));
      b.setElement(1, (5 * i) + 2, dG.getElement(2, i) * l.getElement(2, 2));
      b.setElement(2, (5 * i) + 2, dG.getElement(1, i) * l.getElement(3, 2) + dG.getElement(3, i) * l.getElement(1, 2));
    }
       
    return b;
  }
  
  @Override
  public IMatrix getNonLinearInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c) {
    int nNos = dG.getNumCol();
    IMatrix b = new IMatrix(2, 5 * nNos);
    
    for (int i = 0; i < nNos; i++) {
      //b.setElement(0, 5 * i, dG.getElement(0, i));
      //b.setElement(1, 5 * i, dG.getElement(2, i));
      //b.setElement(0, 5 * i + 1, dG.getElement(0, i));
      //b.setElement(1, 5 * i + 1, dG.getElement(2, i));
      b.setElement(0, 5 * i + 2, dG.getElement(0, i));
      b.setElement(1, 5 * i + 2, dG.getElement(2, i));
    }
    return b;
  }
  
  
  

  public IMatrix getStateVariablesOperator(IMatrix d, IMatrix n, IMatrix c) {
    int nDoF = n.getNumCol();
    IMatrix matrixN = new IMatrix(5, (5 * nDoF));
    for (int i = 0; i < nDoF; i++) {
      for (int j = 0; j < 5; j++) {
        matrixN.setElement(j, (5 * i) + j, (n.getElement(0, i)));
      }
    }
    return matrixN;
  }
  
 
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
    
    IMatrix matrixB = this.getInternalVariablesOperator(d, d2, n, c);
    this.modifyInternalVariablesOperator(matrixB, null);
    IMatrix matrixB1 = this.getInternalVariablesOperator(d, d2, n, c, u);
    this.modifyInternalVariablesOperator(matrixB1, null);
    
    
    IVector linearIntVar = new IVector(matrixB.getNumRow());
    linearIntVar = matrixB.mul(displ);
    IVector nonLinearIntVar = new IVector(matrixB1.getNumRow());
    nonLinearIntVar = matrixB1.mul(displ);
    nonLinearIntVar.scale(0.5);
    linearIntVar.add(nonLinearIntVar);

    return linearIntVar;
  }
  
  
  @Override
  public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {
    IMatrix mat = new IMatrix(2, 2);
    mat.setElement(0, 0, a.getElement(0));
    mat.setElement(0, 1, a.getElement(2));
    mat.setElement(1, 1, a.getElement(1));
    mat.setElement(1, 0, a.getElement(2));
    return mat;
  }

  
  @Override
  public IVector getAlmansiInternalVariables(IMatrix d, IMatrix d2, IMatrix n, IMatrix c, IMatrix u) {
    IVector displ = new IVector(u.getNumRow() * u.getNumCol());
    int k = 0;
    for (int i = 0; i < u.getNumRow(); i++) {
      for (int j = 0; j < u.getNumCol(); j++) {
        displ.setElement(k, u.getElement(i, j));
        k++;
      }
    }
    
    //IMatrix ucn = new IMatrix(c.getNumRow(), c.getNumCol());
    //ucn.add(c, u1);
    
    IMatrix ucn = c;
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
      
}