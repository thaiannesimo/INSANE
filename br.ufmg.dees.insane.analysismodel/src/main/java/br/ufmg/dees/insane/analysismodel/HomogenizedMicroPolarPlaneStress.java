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
 * A class representing an analysis model for a homogenized micro-polar continuum in a state of plane-stress.
 * @author Raphael Medeiros
 * @since September 2020
 */
public class HomogenizedMicroPolarPlaneStress extends MicroPolarPlane {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs an analysis model for a homogenized micro-polar continuum in a state of plane-stress.
   */
  public HomogenizedMicroPolarPlaneStress() {
    super();
  }

  @Override
  public String getLabel() {
    return "HomogenizedMicroPolarPlaneStress";
  }

  @Override
  public int getNumberOfInternalVariables() {
    return 6;
  }

  @Override
  public int getNumberOfDualInternalVariables() {
    return 6;
  }

  @Override
  public String[] getInternalVariablesLabels() {
    String[] dLabels = { "Strain_e11", "Strain_e22", "Strain_e12_symm", "Strain_k13", "Strain_k23", "Strain_e12_antisymm" };
    return dLabels;
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    // String[] dLabels = {"\u03c3xx", "\u03c3xy", "\u03c3yx", "\u03c3yy", "\u03bcxz/Lf", "\u03bcyz/Lf"};
    String[] dLabels = { "Stress_S11", "Stress_S22", "Stress_S12_symm", "Stress_M13", "Stress_M23", "Stress_S12_antisymm" };
    return dLabels;
  }

  //*****************************************************************************************  
  // Matriz B

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    int nNos = d.getNumCol();
    IMatrix dG = new IMatrix(2, d.getNumCol());
    IMatrix b = new IMatrix(6, (3 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
    dG.mul(j1, d);
    for (int i = 0; i < nNos; i++) {

      b.setElement(0, (3 * i), dG.getElement(0, i));

      b.setElement(1, ((3 * i) + 1), dG.getElement(1, i));

      b.setElement(2, (3 * i), ((1.0 / 2.0) * dG.getElement(1, i)));      
      b.setElement(2, ((3 * i) + 1), ((1.0 / 2.0) * dG.getElement(0, i)));

      b.setElement(3, ((3 * i) + 2), dG.getElement(0, i));

      b.setElement(4, ((3 * i) + 2), dG.getElement(1, i));

      b.setElement(5, (3 * i), ((-1.0 / 2.0) * dG.getElement(1, i))); 
      b.setElement(5, ((3 * i) + 1), ((-1.0 / 2.0) * dG.getElement(0, i)));
      b.setElement(5, ((3 * i) + 2), n.getElement(i));

    }
    return b;
  }  
  
  @Override
  public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
    return e;
  }
  //*****************************************************************************************

  @Override
  public IMatrix getGeneralizedStressTransformationMatrix(IMatrix rotationVectors) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getGeneralizedStressTransformationMatrix(IMatrix rotationVectors, int n) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getGeneralizedStrainTransformationMatrix(IMatrix rotationVectors) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getGeneralizedStrainTransformationMatrix(IMatrix rotationVectors, int n) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    // TODO Auto-generated method stub
    return null;
  }





}
