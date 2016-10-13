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

package br.ufmg.dees.insane.fundamentalsolution;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

/** A class containing the OrthotropicElasticity2D set of fundamental solutions.
 * @author Rodrigo Peixoto.
 * @since October 2016. */
public class OrthotropicElasticity2D extends FundamentalSolution {

  @Override
  public IMatrix getKernelSize(int key) {
    IMatrix kernel = new IMatrix(0, 0);
    switch (key) {    
      case FundamentalSolution.U:         
        kernel.setSize(2, 2);          
        break;          
      case FundamentalSolution.T:
        kernel.setSize(2, 2);
        break;
      default: throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }
    return kernel;
  }
  
  /**
   * A method to get the (complex) roots of the characteristic equation:
   *  
   * <p>(termA) * x**4 + (termB) * x**2 + (termC) = 0
   *  
   * <p>Return:
   *  
   * <p>Root 1 = mroots(0, 0) + i mroots(0, 1),
   *  
   * <p>Root 2 = mroots(1, 0) + i mroots(1, 1).
   * 
   * @param termA a double.
   * @param termB a double.
   * @param termC a double.
   * @return mroots a IMatrix.
   */
  public IMatrix getCharacteristicEquationRoots(double termA, double termB, double termC) {
    IMatrix mroots = new IMatrix(2, 2);
    double sd = termB * termB - 4.0 * termA * termC;
    if (sd >= 0) {
      double delta = Math.sqrt(sd);
      mroots.setElement(0, 0, 0.0);
      mroots.setElement(0, 1, Math.sqrt(Math.abs(0.5 * (-1.0 * termB + delta) / termA)));
      mroots.setElement(1, 0, 0.0);
      mroots.setElement(1, 1, Math.sqrt(Math.abs(-0.5 * (termB + delta) / termA)));      
    } else {
      double delta = Math.sqrt(Math.abs(sd));
      double aux1 = 0.5 * termB / termA;
      double aux2 = 0.5 * delta / termA;
      double radius = Math.sqrt(aux1 * aux1 + aux2 * aux2);
      double theta = Math.atan2(aux2, aux1);
      mroots.setElement(0, 0, -1.0 * Math.sqrt(radius) * Math.cos(0.5 * theta));
      mroots.setElement(0, 1, -1.0 * Math.sqrt(radius) * Math.sin(0.5 * theta));
      mroots.setElement(1, 0, +1.0 * Math.sqrt(radius) * Math.cos(0.5 * theta));
      mroots.setElement(1, 1, +1.0 * Math.sqrt(radius) * Math.sin(0.5 * theta));
    }
    return mroots;
  }

  @Override
  public IMatrix getKernel(int key, IPoint3d nodeP, IPoint3d nodeQ, IVector vnormal,
      HashMap<String, Double> matValues) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public int getKernelSingularityOrder(int key) {
    // TODO Auto-generated method stub
    return 0;
  }

}
