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

package br.ufmg.dees.insane.continuouspointmodel;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import java.io.Serializable;


/**
 * A continuous point for 2D Euler-Bernoulli beams.
 * @author Joao Felipe Melo, Roque Pitangueira
 * @since May, 2017
 *
 */
public class EulerPoint2D extends EulerPoint implements Serializable {
  
  private static final long serialVersionUID = 1L;

  /**
   * Constructs an Euler Point Analysis Model.
   */
  public EulerPoint2D() {
  }
  
  @Override
  public String getLabel() {
    return "EulerPoint2D";
  }
  
  @Override
  public int getNumberOfInternalVariables() {
    return 1;
  }

  @Override
  public int getNumberOfDualInternalVariables() {
    return 1;
  }
  
  @Override
  public String[] getInternalVariablesLabels() {
    //EPSILONxx
    String[] dlabels = {"Epsilon_x"};
    return dlabels;
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    //SIGMAxx
    String[] tlabels = {"Nx"};
    return tlabels;
  }
  
  @Override
  public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix m) {
    return e;
  }
  
  @Override
  public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    IMatrix le = new IMatrix(2, 2);
    le.setElement(0, 0, 1.0);
    le.setElement(0, 1, -c.getElement(1, 0));
    return le;
  }
    
  @Override
  public IMatrix reduceToMatrix(Tensor tensor) {
    IMatrix r = new IMatrix(2, 2);
    r.setElement(0, 0, tensor.getElement(0, 0));
    r.setElement(1, 1, tensor.getElement(0, 0));
    return r;
  }
  
  @Override
  public IMatrix toTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    return tensor;
  }
  
}