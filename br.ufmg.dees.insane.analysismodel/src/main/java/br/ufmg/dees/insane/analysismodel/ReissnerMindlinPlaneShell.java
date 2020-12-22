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
 * A class representing analysis model referring to the elements of Reissner-Mindlin Plane Shell.
 * @author Flavio Ajeje, Roque Pitangueira
 * @since 03/07/2008, last modified July 2008
 */
public class ReissnerMindlinPlaneShell extends PlaneShell implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a new ReissnerMindlinPlaneShell.
   */
  public ReissnerMindlinPlaneShell() {
    super.setPlateAnalysisModel(new ReissnerMindlinPlate());
  }

  @Override
  public String getLabel() {
    return "ReissnerMindlinPlaneShell";
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = {"GeneralizedStress_Nxx", "GeneralizedStress_Nyy", "GeneralizedStress_Nxy", "GeneralizedStress_Mxx", "GeneralizedStress_Myy", "GeneralizedStress_Mxy", "GeneralizedStress_Qxz",
        "GeneralizedStress_Qyz" };
    return dLabels;
  }
  
  @Override
  public IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    int nNos = d.getNumCol();
    IMatrix cl = this.getLocalCoords(this.getRotationMatrix(d, c), c);
    IMatrix dG = new IMatrix(2, d.getNumCol());
    IMatrix b = new IMatrix(12, (5 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, cl));
    dG.mul(j1, d);
   
    for (int i = 0; i < nNos; i++) {
      b.setElement(0, (5 * i), dG.getElement(0, i));
      b.setElement(1, ((5 * i)), dG.getElement(1, i));
      b.setElement(2, (5 * i) + 1, dG.getElement(0, i));
      b.setElement(3, ((5 * i) + 1), dG.getElement(1, i));
      b.setElement(4, ((5 * i) + 3), - dG.getElement(0, i));
      b.setElement(5, ((5 * i) + 3), - dG.getElement(1, i));
      b.setElement(6, ((5 * i) + 4), - dG.getElement(0, i));
      b.setElement(7, ((5 * i) + 4), - dG.getElement(1, i));
      b.setElement(8, ((5 * i) + 2), dG.getElement(0, i));
      b.setElement(9, ((5 * i) + 2), dG.getElement(1, i));
      b.setElement(10, ((5 * i) + 3), - n.getElement(i));
      b.setElement(11, ((5 * i) + 4), - n.getElement(i));
    }
    return b;
  }
  
  /**
   * Returns the jacobian matrix.
   * @param dl The matrix of local derivates
   * @param cN The matrix of nodal coordinates.
   * @return dl * cN The jacobian matrix.
   */
  public IMatrix getJacobian(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(2, 2);
    jacobian.mul(dl, cN);
    return jacobian;
  }
  
  /**
   * Returns the inverse of jacobian matrix.
   * @param a The jacobian matrix.
   * @return the inverse of jacobian matrix.
   */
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