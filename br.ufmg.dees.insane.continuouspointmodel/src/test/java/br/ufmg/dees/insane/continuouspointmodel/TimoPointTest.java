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

import junit.framework.TestCase;

/**
 * A class representing TimoPointTest.
 * 
 * @author Marcos Fonseca
 * @since 16/01/2006
 */
public class TimoPointTest extends TestCase {

  private TimoPoint tp;
  private IVector coord;
  private IMatrix ep;
  private IVector v3;
  private IMatrix tensor;
  private IVector v6;

  /** {@inheritDoc} */
  @Override
  protected void setUp() throws Exception {
    tp = new TimoPoint();
    coord = new IVector(3);
    coord.setElement(0, 1.0);
    coord.setElement(1, 2.0);
    coord.setElement(2, 3.0);
    ep = new IMatrix(6, 6);
    ep.setElement(0, 0, 0.1);
    ep.setElement(0, 1, 0.1);
    ep.setElement(0, 2, 0.1);
    ep.setElement(1, 0, 0.1);
    ep.setElement(1, 1, 0.2);
    ep.setElement(1, 2, 0.1);
    ep.setElement(2, 0, 0.1);
    ep.setElement(2, 1, 0.1);
    ep.setElement(2, 2, 0.3);
    ep.setElement(3, 3, 0.4);
    ep.setElement(4, 4, 0.5);
    ep.setElement(5, 5, 0.6);
    v3 = new IVector(3);
    v3.setElement(0, 100.0);
    v3.setElement(1, 200.0);
    v3.setElement(2, 300.0);
    tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, 100.0);
    tensor.setElement(0, 1, 200.0);
    tensor.setElement(0, 2, 300.0);
    tensor.setElement(1, 0, 200.0);
    tensor.setElement(2, 0, 300.0);
    v6 = new IVector(6);
    v6.setElement(0, 100.0);
    v6.setElement(1, 0.0);
    v6.setElement(2, 0.0);
    v6.setElement(3, 200.0);
    v6.setElement(4, 300.0);
    v6.setElement(5, 0.0);

  }

  /**
   * Test method for
   * 'br.ufmg.dees.insane.continuousPointModel.TimoPoint.getInternalVariableOperator(IMatrix,
   * IVector, IMatrix)'.
   */
  public void testGetInternalVariableOperatorIMatrixIVectorIMatrix() {
    IMatrix resp = new IMatrix(3, 6);
    resp.setElement(0, 0, 1.0);
    resp.setElement(1, 1, 1.0);
    resp.setElement(2, 2, 1.0);
    resp.setElement(0, 4, 3.0);
    resp.setElement(0, 5, -2.0);
    resp.setElement(1, 3, -3.0);
    resp.setElement(2, 3, 2.0);
    assertEquals(resp, tp.getInternalVariableOperator(null, null, null, coord.toMatrix()));
  }

  /**
   * Test method for
   * 'br.ufmg.dees.insane.continuousPointModel.TimoPoint.getDualInternalVariableOperator(IMatrix)'.
   */
  public void testGetDualInternalVariableOperator() {
    IMatrix c = new IMatrix(3, 3);
    c.setElement(0, 0, 0.1);
    c.setElement(1, 1, 0.4);
    c.setElement(2, 2, 0.5);
    assertEquals(c, tp.getDualInternalVariableOperator(ep));
  }

  /**
   * Test method for
   * 'br.ufmg.dees.insane.continuousPointModel.TimoPoint.getNumberOfInternalVariables()'.
   */
  public void testGetNumberOfInternalVariables() {
    assertEquals("error", 3, tp.getNumberOfInternalVariables(), 0);
  }

  /**
   * Test method for
   * 'br.ufmg.dees.insane.continuousPointModel.TimoPoint.getNumberOfDualInternalVariables()'.
   */
  public void testGetNumberOfDualInternalVariables() {
    assertEquals("error", 3, tp.getNumberOfDualInternalVariables(), 0);
  }

  /**
   * Test method for
   * 'br.ufmg.dees.insane.continuousPointModel.TimoPoint.getInternalVariablesTensor(IVector,
   * IMatrix)'.
   */
  public void testGetInternalVariablesTensor() {
    assertEquals("error", 100.0, tp.getInternalVariablesTensor(v3, null).getElement(0, 0), 0);
    assertEquals("error", 200.0, tp.getInternalVariablesTensor(v3, null).getElement(0, 1), 0);
    assertEquals("error", 300.0, tp.getInternalVariablesTensor(v3, null).getElement(0, 2), 0);
    assertEquals("error", 200.0, tp.getInternalVariablesTensor(v3, null).getElement(1, 0), 0);
    assertEquals("error", 300.0, tp.getInternalVariablesTensor(v3, null).getElement(2, 0), 0);
  }

  /**
   * Test method for
   * 'br.ufmg.dees.insane.continuousPointModel.TimoPoint.expandVector(IVector)'.
   */
  public void testExpandVector() {
    assertEquals(v6, tp.expandVector(v3));
  }

  /**
   * Test method for
   * 'br.ufmg.dees.insane.continuousPointModel.TimoPoint.expandTensor(IVector)'.
   */
  public void testExpandTensor() {
    assertEquals("error", 100.0, tp.toTensor(v3).getElement(0, 0), 0);
    assertEquals("error", 200.0, tp.toTensor(v3).getElement(0, 1), 0);
    assertEquals("error", 300.0, tp.toTensor(v3).getElement(0, 2), 0);
    assertEquals("error", 200.0, tp.toTensor(v3).getElement(1, 0), 0);
    assertEquals("error", 300.0, tp.toTensor(v3).getElement(2, 0), 0);

  }

  /**
   * Test method for
   * 'br.ufmg.dees.insane.continuousPointModel.TimoPoint.reduceVector(IVector)'.
   */
  public void testReduceVector() {
    assertEquals(v3, tp.reducedVector(v6));
  }

  /**
   * Test method for
   * 'br.ufmg.dees.insane.continuousPointModel.TimoPoint.reduceTensor(IMatrix)'.
   */
  public void testReduceTensor() {
    assertEquals(v3, tp.toVector(tensor));
  }

}
