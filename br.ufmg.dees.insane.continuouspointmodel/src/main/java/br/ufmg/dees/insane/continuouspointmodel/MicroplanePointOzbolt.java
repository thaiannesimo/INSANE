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

/**
 * A class representing MicroplanePointModel.
 * 
 * @author Jamile Fuina
 * @since 26/09/2007, last modified October 2007
 */
public class MicroplanePointOzbolt extends MicroplanePoint {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Microplane Point Analysis Model.
   */
  public MicroplanePointOzbolt() {
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfInternalVariables() {
    return 4;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDualInternalVariables() {
    return 4;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getInternalVariablesLabels() {
    // EPSILONvol, EPSILONdev, EPSILONtan1, EPSILONtan2, EPSILONtan3
    String[] dlabels = { "\u03b5vol", "\u03b5dev", "\u03b5tanM", "\u03b5tanL" };
    return dlabels;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getDualInternalVariablesLabels() {
    // SIGMAvol, SIGMAdev, SIGMAtan1, SIGMAtan2, SIGMAtan3
    String[] tlabels = { "\u03c3vol", "\u03c3dev", "\u03c3tanM", "\u03c3tanL" };
    return tlabels;
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "MicroplanePointModelOzbolt";
  }

  /**
   * Returns the deviatoric projection vector.
   * 
   * @param normal A vector representing the normal to microplane.
   * @return The deviatoric projection vector.
   */
  public IVector getDevInternalVariableOperator(IVector normal) {
    IVector d = new IVector(6);
    d.setElement(0, normal.getElement(0) * normal.getElement(0) - 1.0 / 3.0); // s11
    d.setElement(1, normal.getElement(1) * normal.getElement(1) - 1.0 / 3.0); // s22
    d.setElement(2, normal.getElement(2) * normal.getElement(2) - 1.0 / 3.0); // s33
    d.setElement(3, normal.getElement(0) * normal.getElement(1)); // s12
    d.setElement(4, normal.getElement(0) * normal.getElement(2)); // s13
    d.setElement(5, normal.getElement(1) * normal.getElement(2)); // s23
    return d;
  }

  /**
   * Returns the volumetric projection vector.
   * 
   * @return The volumetric projection vector.
   */
  public IVector getVolInternalVariableOperator() {
    IVector v = new IVector(6);
    v.setElement(0, 1.0 / 3.0); // s11
    v.setElement(1, 1.0 / 3.0); // s22
    v.setElement(2, 1.0 / 3.0); // s33
    return v;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix reduceToMatrix(Tensor tensor) {
    return null;
  }

}
