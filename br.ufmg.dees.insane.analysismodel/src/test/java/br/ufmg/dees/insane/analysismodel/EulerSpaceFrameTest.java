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

import junit.framework.TestCase;

/**
 * A class representing EulerSpaceFrameTest.
 * @author Marcos Fonseca
 * @since 16/01/2006
 */
public class EulerSpaceFrameTest extends TestCase {

  private EulerSpaceFrame euler;
  private IMatrix dforL2;
  private IMatrix d2forL2;
  private IVector nforL2;
  private IMatrix ep;
  private IVector v6;
  private IVector v4;
  private IMatrix tensor;
  private IMatrix cN;
  private IMatrix cNa;
  private IMatrix cNb;
  private IMatrix cN2;
  private IMatrix cN3;
  private IMatrix cN4;

  @Override
  protected void setUp() throws Exception {
    euler = new EulerSpaceFrame();
    d2forL2 = new IMatrix(1, 6);
    d2forL2.setElement(0, 0, 0);
    d2forL2.setElement(0, 1, -1.5);
    d2forL2.setElement(0, 2, -2);
    d2forL2.setElement(0, 3, 0);
    d2forL2.setElement(0, 4, 1.5);
    d2forL2.setElement(0, 5, -1);

    dforL2 = new IMatrix(1, 6);
    dforL2.setElement(0, 0, -.5);
    dforL2.setElement(0, 1, 0);
    dforL2.setElement(0, 2, 1);
    dforL2.setElement(0, 3, .5);
    dforL2.setElement(0, 4, 0);
    dforL2.setElement(0, 5, 0);

    nforL2 = new IVector(6);
    nforL2.setElement(0, 1);
    nforL2.setElement(1, 1);
    nforL2.setElement(2, 0);
    nforL2.setElement(3, 0);
    nforL2.setElement(4, 0);
    nforL2.setElement(5, 0);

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
    v4 = new IVector(4);
    v4.setElement(0, 100.0);
    v4.setElement(1, 400.0);
    v4.setElement(2, 500.0);
    v4.setElement(3, 600.0);
    v6 = new IVector(6);
    v6.setElement(0, 100.0);
    v6.setElement(1, 200.0);
    v6.setElement(2, 300.0);
    v6.setElement(3, 400.0);
    v6.setElement(4, 500.0);
    v6.setElement(5, 600.0);
    tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, 400.0);
    tensor.setElement(0, 1, 100.0);
    tensor.setElement(0, 2, 200.0);
    tensor.setElement(1, 0, 100.0);
    tensor.setElement(1, 1, 500.0);
    tensor.setElement(1, 2, 300.0);
    tensor.setElement(2, 0, 200.0);
    tensor.setElement(2, 1, 300.0);
    tensor.setElement(2, 2, 600.0);
    cN = new IMatrix(2, 3);
    cN.setZero();
    cN.setElement(1, 0, 2.0);
    cNa = new IMatrix(2, 3);
    cNa.setZero();
    cNa.setElement(1, 0, 1.0);
    cNb = new IMatrix(2, 3);
    cNb.setZero();
    cNb.setElement(1, 0, 4.0);
    cN2 = new IMatrix(2, 3);
    cN2.setZero();
    cN2.setElement(1, 0, 4.0);
    cN2.setElement(1, 1, 3.0);
    cN2.setElement(1, 2, 12.0);
    cN3 = new IMatrix(2, 3);
    cN3.setZero();
    cN3.setElement(1, 2, 2.0);
    cN4 = new IMatrix(2, 3);
    cN4.setZero();
    cN4.setElement(1, 2, -2.0);
  }

  /**
   * Class under test for IMatrix getInternalVariableOperator(IMatrix, IMatrix, IVector, IMatrix).
   */
  public void testGetInternalVariableOperatorIMatrixIMatrixIVectorIMatrix() {
    IMatrix b = new IMatrix(4, 12);
    b.setZero();
    b.setElement(0, 0, -1);
    b.setElement(3, 1, -6);
    b.setElement(2, 2, 6);
    b.setElement(1, 3, -1);
    b.setElement(2, 4, -4);
    b.setElement(3, 5, -4);
    b.setElement(0, 6, 1);
    b.setElement(3, 7, 6);
    b.setElement(2, 8, -6);
    b.setElement(1, 9, 1);
    b.setElement(2, 10, -2);
    b.setElement(3, 11, -2);
    for (int i = 0; i < 4; i++) {
      for (int j = 0; j < 12; j++) {
        assertEquals("error", b.getElement(i, j), euler.getInternalVariablesOperator(dforL2, d2forL2, null, cNa).getElement(i, j), 0.001);
      }
    }

    IMatrix b1 = new IMatrix(4, 12);
    b1.setZero();
    b1.setElement(0, 0, -0.5);
    b1.setElement(3, 1, -1.5);
    b1.setElement(2, 2, 1.5);
    b1.setElement(1, 3, -0.5);
    b1.setElement(2, 4, -2);
    b1.setElement(3, 5, -2);
    b1.setElement(0, 6, 0.5);
    b1.setElement(3, 7, 1.5);
    b1.setElement(2, 8, -1.5);
    b1.setElement(1, 9, 0.5);
    b1.setElement(2, 10, -1);
    b1.setElement(3, 11, -1);
    for (int i = 0; i < 4; i++) {
      for (int j = 0; j < 12; j++) {
        assertEquals("error", b1.getElement(i, j), euler.getInternalVariablesOperator(dforL2, d2forL2, null, cN).getElement(i, j), 0.001);
      }
    }
  }

  /**
   * Class under test for IMatrix getInternalVariableOperator(IMatrix, IMatrix, IVector, IMatrix, IMatrix).
   */
  public void testGetInternalVariableOperatorIMatrixIMatrixIVectorIMatrixIMatrix() {
    IMatrix b = new IMatrix(4, 12);
    b.setZero();
    b.setElement(0, 0, -1);
    b.setElement(3, 1, -6);
    b.setElement(2, 2, 6);
    b.setElement(1, 3, -1);
    b.setElement(2, 4, -4);
    b.setElement(3, 5, -4);
    b.setElement(0, 6, 1);
    b.setElement(3, 7, 6);
    b.setElement(2, 8, -6);
    b.setElement(1, 9, 1);
    b.setElement(2, 10, -2);
    b.setElement(3, 11, -2);
    for (int i = 0; i < 4; i++) {
      for (int j = 0; j < 12; j++) {
        assertEquals("error", b.getElement(i, j), euler.getInternalVariablesOperator(dforL2, d2forL2, null, cNa, null).getElement(i, j), 0.001);
      }
    }

    IMatrix b1 = new IMatrix(4, 12);
    b1.setZero();
    b1.setElement(0, 0, -0.5);
    b1.setElement(3, 1, -1.5);
    b1.setElement(2, 2, 1.5);
    b1.setElement(1, 3, -0.5);
    b1.setElement(2, 4, -2);
    b1.setElement(3, 5, -2);
    b1.setElement(0, 6, 0.5);
    b1.setElement(3, 7, 1.5);
    b1.setElement(2, 8, -1.5);
    b1.setElement(1, 9, 0.5);
    b1.setElement(2, 10, -1);
    b1.setElement(3, 11, -1);
    for (int i = 0; i < 4; i++) {
      for (int j = 0; j < 12; j++) {
        assertEquals("error", b1.getElement(i, j), euler.getInternalVariablesOperator(dforL2, d2forL2, null, cN, null).getElement(i, j), 0.001);
      }
    }
  }

  /**
   * testGetDualInternalVariableOperator.
   */
  public void testGetDualInternalVariableOperator() {
    IMatrix c = new IMatrix(4, 4);
    c.setElement(0, 0, 0.1);
    c.setElement(1, 1, 0.6);
    c.setElement(2, 2, 0.2);
    c.setElement(3, 3, 0.3);
    assertEquals(c, euler.getDualInternalVariablesOperator(ep));
  }

  /**
   * testGetStateVariableOperator.
   */
  public void testGetStateVariableOperator() {
    IMatrix n1 = new IMatrix(6, 12);
    n1.setZero();
    n1.setElement(0, 0, 1);
    n1.setElement(1, 1, 1);
    n1.setElement(2, 2, 1);
    n1.setElement(3, 3, 1);
    n1.setElement(4, 4, 1);
    n1.setElement(5, 5, 1);
    for (int i = 0; i < 6; i++) {
      for (int j = 0; j < 12; j++) {
        assertEquals("error", n1.getElement(i, j), euler.getStateVariablesOperator(dforL2, nforL2, cNa).getElement(i, j), 0.0001);
      }
    }
  }

  /**
   * testGetGeometricOperator.
   */
  public void testGetGeometricOperator() {
    IMatrix n1 = new IMatrix(3, 6);
    n1.setElement(0, 0, 1);
    n1.setElement(1, 1, 1);
    n1.setElement(2, 2, 1);
    n1.setElement(0, 3, 0);
    n1.setElement(1, 4, 0);
    n1.setElement(2, 5, 0);
    assertEquals(n1, euler.getGeometricOperator(nforL2));
  }

  /**
   * testGetNumberOfInternalVariables.
   */
  public void testGetNumberOfInternalVariables() {
    assertEquals("error", 4, euler.getNumberOfInternalVariables(), 0);
  }

  /**
   * testGetNumberOfDualInternalVariables.
   */
  public void testGetNumberOfDualInternalVariables() {
    assertEquals("error", 4, euler.getNumberOfDualInternalVariables(), 0);
  }

  /**
   * testGetInternalVariablesTensor.
   */
  public void testGetInternalVariablesTensor() {
    assertEquals("error", 400.0, euler.getInternalVariablesTensor(v6, null).getElement(0, 0), 0);
    assertEquals("error", 100.0, euler.getInternalVariablesTensor(v6, null).getElement(0, 1), 0);
    assertEquals("error", 100.0, euler.getInternalVariablesTensor(v6, null).getElement(1, 0), 0);
    assertEquals("error", 500.0, euler.getInternalVariablesTensor(v6, null).getElement(1, 1), 0);
    assertEquals("error", 600.0, euler.getInternalVariablesTensor(v6, null).getElement(2, 2), 0);
  }

  /**
   * testGetDualInternalVariablesTensor.
   */
  public void testGetDualInternalVariablesTensor() {
    assertEquals("error", 400.0, euler.getDualInternalVariablesTensor(v4, null).getElement(0, 0), 0);
    assertEquals("error", 100.0, euler.getDualInternalVariablesTensor(v4, null).getElement(0, 1), 0);
    assertEquals("error", 100.0, euler.getDualInternalVariablesTensor(v4, null).getElement(1, 0), 0);
    assertEquals("error", 500.0, euler.getDualInternalVariablesTensor(v4, null).getElement(1, 1), 0);
    assertEquals("error", 600.0, euler.getDualInternalVariablesTensor(v4, null).getElement(2, 2), 0);
  }

  /**
   * testReduceVector.
   */
  public void testReduceVector() {
    assertEquals(v4, euler.reducedVector(v6));
  }

  /**
   * testGetInternalVariablesVector.
   */
  public void testGetInternalVariablesVector() {
    IVector result = new IVector(6);
    result.setElement(0, 100.0);
    result.setElement(1, 0.0);
    result.setElement(2, 0.0);
    result.setElement(3, 400.0);
    result.setElement(4, 500.0);
    result.setElement(5, 600.0);
    assertEquals(result, euler.getInternalVariablesVector(tensor, null));
  }

  /**
   * testGetJacobianTransformation.
   */
  public void testGetJacobianTransformation() {
    assertEquals("error", 1.0, euler.getJacobianTransformation(dforL2, cN), 0);
    assertEquals("error", 0.5, euler.getJacobianTransformation(dforL2, cNa), 0);
    assertEquals("error", 2.0, euler.getJacobianTransformation(dforL2, cNb), 0);
  }

  /**
   * testGetTransformationMatrix.
   */
  public void testGetTransformationMatrix() {
    IMatrix resp = new IMatrix(12, 12);
    resp.setZero();
    resp.setElement(0, 0, 0.307692307692);
    resp.setElement(0, 1, 0.230769230769);
    resp.setElement(0, 2, 0.923076923077);
    resp.setElement(1, 0, -0.6);
    resp.setElement(1, 1, 0.8);
    resp.setElement(1, 2, 0);
    resp.setElement(2, 0, -0.738461538463);
    resp.setElement(2, 1, -0.553846153848);
    resp.setElement(2, 2, 0.384615384614);
    resp.setElement(3, 3, 0.307692307692);
    resp.setElement(3, 4, 0.230769230769);
    resp.setElement(3, 5, 0.923076923077);
    resp.setElement(4, 3, -0.6);
    resp.setElement(4, 4, 0.8);
    resp.setElement(4, 5, 0);
    resp.setElement(5, 3, -0.738461538463);
    resp.setElement(5, 4, -0.553846153848);
    resp.setElement(5, 5, 0.384615384614);
    resp.setElement(6, 6, 0.307692307692);
    resp.setElement(6, 7, 0.230769230769);
    resp.setElement(6, 8, 0.923076923077);
    resp.setElement(7, 6, -0.6);
    resp.setElement(7, 7, 0.8);
    resp.setElement(7, 8, 0);
    resp.setElement(8, 6, -0.738461538463);
    resp.setElement(8, 7, -0.553846153848);
    resp.setElement(8, 8, 0.384615384614);
    resp.setElement(9, 9, 0.307692307692);
    resp.setElement(9, 10, 0.230769230769);
    resp.setElement(9, 11, 0.923076923077);
    resp.setElement(10, 9, -0.6);
    resp.setElement(10, 10, 0.8);
    resp.setElement(10, 11, 0);
    resp.setElement(11, 9, -0.738461538463);
    resp.setElement(11, 10, -0.553846153848);
    resp.setElement(11, 11, 0.384615384614);
    for (int i = 0; i < 12; i++) {
      for (int j = 0; j < 12; j++) {
        assertEquals("error", resp.getElement(i, j), euler.getTransformationMatrix(dforL2, cN2).getElement(i, j), 0.000000001);
      }
    }
  }

  /**
   * testGetTransformationMatrix2.
   */
  public void testGetTransformationMatrix2() {
    IMatrix resp = new IMatrix(12, 12);
    resp.setZero();
    resp.setElement(0, 2, 1);
    resp.setElement(1, 1, 1);
    resp.setElement(2, 0, -1);
    resp.setElement(3, 5, 1);
    resp.setElement(4, 4, 1);
    resp.setElement(5, 3, -1);
    resp.setElement(6, 8, 1);
    resp.setElement(7, 7, 1);
    resp.setElement(8, 6, -1);
    resp.setElement(9, 11, 1);
    resp.setElement(10, 10, 1);
    resp.setElement(11, 9, -1);
    for (int i = 0; i < 12; i++) {
      for (int j = 0; j < 12; j++) {
        assertEquals("error", resp.getElement(i, j), euler.getTransformationMatrix(dforL2, cN3).getElement(i, j), 0.000000001);
      }
    }
  }

  /**
   * testGetTransformationMatrix3.
   */
  public void testGetTransformationMatrix3() {
    IMatrix resp = new IMatrix(12, 12);
    resp.setZero();
    resp.setElement(0, 2, -1);
    resp.setElement(1, 1, 1);
    resp.setElement(2, 0, 1);
    resp.setElement(3, 5, -1);
    resp.setElement(4, 4, 1);
    resp.setElement(5, 3, 1);
    resp.setElement(6, 8, -1);
    resp.setElement(7, 7, 1);
    resp.setElement(8, 6, 1);
    resp.setElement(9, 11, -1);
    resp.setElement(10, 10, 1);
    resp.setElement(11, 9, 1);

    for (int i = 0; i < 12; i++) {
      for (int j = 0; j < 12; j++) {
        assertEquals("error", resp.getElement(i, j), euler.getTransformationMatrix(dforL2, cN4).getElement(i, j), 0.000000001);
      }
    }
  }

}
