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
 * Analysis model for an Euler-Bernoulli unidimensional element using a non-linear approximation
 * for the axial generalized strain and a linear approximation for the bending generalized strain,
 * as proposed by Yshii (2002).  
 * 
 * @author Joao Felipe Melo, Roque Pitangueira
 * @since May 2017
 */
public class CoRotationaleulernlstrainplaneframemodel 
    extends CoRotationaleulerplaneframemodel implements Serializable {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "CoRotationaleulernlstrainplaneframemodel";
  }
  
  /**
   *  Constructs a CoRotationalNonLinearEulerPlaneFrame analysis model.
   */
  public CoRotationaleulernlstrainplaneframemodel() {
  }

  /**
   * @param u displacements.
   * @param cn nodal coordinates.
   * @param nc natural coordinate.
   * @param coRotRot co-rotated rotations.
   * @return matrix B the strain-displacement matrix.
   */
  public IMatrix getInternalVariablesOperator(IMatrix u, IMatrix cn, double nc, IVector coRotRot) {
    
    double lo = this.getL0(cn);
    double thetaZ1 = coRotRot.getElement(0);
    double thetaZ2 = coRotRot.getElement(1);
    
    IMatrix b = new IMatrix(2, 3);
    b.setElement(0, 0, 1 / lo);
    b.setElement(0, 1, (4 * thetaZ1 - thetaZ2) / 30);
    b.setElement(0, 2, (4 * thetaZ2 - thetaZ1) / 30);
    b.setElement(1, 1, 4 / lo - 3 * (nc + 1) / lo);
    b.setElement(1, 2, 2 / lo - 3 * (nc + 1) / lo);

    return b;
  }
  
  @Override
  public IVector getInternalVariablesVector(IMatrix u, IMatrix cn, double nc, IVector coRotRot) {
    
    double u2 = this.getCoRotatedAxialDeformation(u, cn);
    
    IMatrix b = this.getInternalVariablesOperator(u, cn, nc, coRotRot);
    
    IMatrix bnonlinear = b;
    bnonlinear.setElement(0, 1, b.getElement(0, 1) * 0.5);
    bnonlinear.setElement(0, 2, b.getElement(0, 2) * 0.5);
    
    IVector dc = new IVector(3);
    dc.setElement(0, u2);
    dc.setElement(1, coRotRot.getElement(0));
    dc.setElement(2, coRotRot.getElement(1)); 
  
    return bnonlinear.mul(dc);
  }
  
  @Override
  public IVector getStressStrainApproximationOrder() {
    
    IVector order = new IVector(2);
    order.setElement(0, 2);
    order.setElement(1, 1);
    
    return order;
  }
  
  @Override
  public IMatrix getSecondDerivativeOfStrains(int i) {
    
    if (i == 0) {
      
      IMatrix m = new IMatrix(3, 3);

      m.setElement(1, 1,  4);
      m.setElement(1, 2, -1);
      m.setElement(2, 1, -1);
      m.setElement(2, 2,  4);

      m.scale(0.03333333333);
      
      return m;
      
    } else {
      
      IMatrix m = new IMatrix(3, 3);
      return m;
    
    } 
  }
  
}