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
 * Analysis model for an Euler-Bernoulli unidimensional element using linear approximations
 * for both the axial and bending generalized strains, as proposed by Yshii (2002).  
 * 
 * @author Joao Felipe Melo, Roque Pitangueira
 * @since May 2017
 */
public class CoRotEulerLinearAxialStrainPlaneFrameModel extends CoRotEulerPlaneFrameModel {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc}
  */
  @Override
  public String getLabel() {
    return "CoRotEulerLinearAxialStrainPlaneFrameModel";
  }
  
  /**
  *  Constructs a CoRotationalLinearEulerPlaneFrame analysis model.
  */
  public CoRotEulerLinearAxialStrainPlaneFrameModel() {
  }
  
  /**
   * 
   * @param u displacements.
   * @param cn nodal coordinates.
   * @param nc natural coordinate.
   * @param coRotRot co-rotated rotations.
   * @return matrix B the strain-displacement matrix.
   */
  public IMatrix getInternalVariablesOperator(IMatrix u, IMatrix cn, double nc, IVector coRotRot) {
    
    double lo = this.getL0(cn);
    
    IMatrix b = new IMatrix(2, 3);
    b.setElement(0, 0, 1 / lo);
    b.setElement(1, 1, 4 / lo - 3 * (nc + 1) / lo);
    b.setElement(1, 2, 2 / lo - 3 * (nc + 1) / lo);

    return b;
  }
  
  @Override
  public IVector getInternalVariablesVector(IMatrix u, IMatrix cn, double nc, IVector coRotRot) {
    
    double u2 = this.getCoRotatedAxialDeformation(u, cn);
    
    IMatrix b;
    b = this.getInternalVariablesOperator(u, cn, nc, coRotRot);
    
    IVector dc = new IVector(3);
    dc.setElement(0, u2);
    dc.setElement(1, coRotRot.getElement(0));
    dc.setElement(2, coRotRot.getElement(1));
  
    return b.mul(dc);
  }
  
  @Override
  public IVector getStressStrainApproximationOrder() {
    
    IVector order = new IVector(2);
    order.setElement(0, 1);
    order.setElement(1, 1);
    
    return order;
  }
  
  @Override
  public IMatrix getSecondDerivativeOfStrains(int i) {
    IMatrix m = new IMatrix(3, 3);
    return m;
  }
  
  
}