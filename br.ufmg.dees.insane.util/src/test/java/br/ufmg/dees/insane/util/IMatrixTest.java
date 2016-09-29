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

package br.ufmg.dees.insane.util;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import junit.framework.TestCase;
import no.uib.cipr.matrix.DenseMatrix;

/**
 * A class representing IMatrixTest.
<<<<<<< HEAD
 *
=======
 * 
>>>>>>> refs/heads/style
 * @author Marcos Fonseca
 * @since 30/09/2005
 */
public class IMatrixTest extends TestCase {

<<<<<<< HEAD
=======
  /** {@inheritDoc} */
>>>>>>> refs/heads/style
  @Override
  protected void setUp() throws Exception {
    super.setUp();
  }

  /**
   * Class under test for void IMatrix(IMatrix).
   */
  public void testIMatrixIMatrix() {
    // TODO Implement IMatrix().
  }

  /**
   * Class under test for void IMatrix(int, int).
   */
  public void testIMatrixintint() {
    // TODO Implement IMatrix().
  }

  /**
   * Class under test for void IMatrix(int, int, double[]).
   */
  public void testIMatrixintintdoubleArray() {
    // TODO Implement IMatrix().
  }

  /**
   * Class under test for void add(IMatrix).
   */
  public void testAddIMatrix() {
    // TODO Implement add().
  }

  /**
   * Class under test for void add(IMatrix, IMatrix).
   */
  public void testAddIMatrixIMatrix() {
    // TODO Implement add().
  }

  /**
   * Class under test for Object clone().
   */
  public void testClone() {
    // TODO Implement clone().
  }

  /**
   * Class under test for boolean equals(IMatrix).
   */
  public void testEqualsIMatrix() {
    // TODO Implement equals().
  }

  /**
   * Class under test for boolean equals(Object).
   */
  public void testEqualsObject() {
    // TODO Implement equals().
  }

  /**
   * Class under test for void getColumn(int, double[]).
   */
  public void testGetColumnintdoubleArray() {
    // TODO Implement getColumn().
  }

  /**
   * Class under test for void getColumn(int, IVector).
   */
  public void testGetColumnintIVector() {
    // TODO Implement getColumn().
  }

  /**
   * Class under test for void getRow(int, double[]).
   */
  public void testGetRowintdoubleArray() {
    // TODO Implement getRow().
  }

  /**
   * Class under test for void getRow(int, IVector).
   */
  public void testGetRowintIVector() {
    // TODO Implement getRow().
  }

  /**
   * Test method.
   */
  public void testGetElement() {
    // TODO Implement getElement().
  }

  /**
   * Test method.
   */
  public void testGetNumCol() {
    // TODO Implement getNumCol().
  }

  /**
   * Test method.
   */
  public void testGetNumRow() {
    // TODO Implement getNumRow().
  }

  /**
   * Test method.
   */
  public void testIdentityMinus() {
    // TODO Implement identityMinus().
  }

  /**
   * Test method.
   */
  public void testDeterminantLU() {
    // TODO Implement determinantLU().
  }

  /**
   * Test method.
   */
  public void testLUD() {
    // TODO Implement LUD().
  }

  /**
   * Test method.
   */
  public void testCholeskyD() {
    // TODO Implement choleskyD().
  }

  /**
   * Test method.
   */
  public void testDeterminantCho() {
    // TODO Implement determinantCho().
  }

  /**
   * Class under test for IVector mul(IVector).
   */
  public void testMulIVector() {
    IMatrix m = new IMatrix(12, 12);
    m.setIdentity();
    IVector v = new IVector(12);
    v.setElement(0, 0);
    v.setElement(1, 15);
    v.setElement(2, -15);
    v.setElement(3, -600);
    v.setElement(4, 15);
    v.setElement(5, 15);
    v.setElement(6, 0);
    v.setElement(7, -15);
    v.setElement(8, 15);
    v.setElement(9, 600);
    v.setElement(10, 15);
    v.setElement(11, 15);
    for (int i = 0; i < 12; i++) {
      assertEquals("error", v.getElement(i), m.mul(v).getElement(i), 0.0);
    }

  }

  /**
   * Class under test for void mul(IMatrix).
   */
  public void testMulIMatrix() {
    IMatrix m = new IMatrix(1, 2);
    m.setElement(0, 0, -0.5);
    m.setElement(0, 1, 0.5);
    IMatrix m1 = new IMatrix(2, 3);
    m1.setElement(0, 0, -2);
    m1.setElement(0, 1, -2);
    m1.setElement(0, 2, -2);
    m1.setElement(1, 0, 4);
    m1.setElement(1, 1, 6);
    m1.setElement(1, 2, 8);
    m.mul(m1);
    IMatrix resp = new IMatrix(1, 3);
    resp.setElement(0, 0, 3);
    resp.setElement(0, 1, 4);
    resp.setElement(0, 2, 5);
    for (int i = 0; i < 3; i++) {
      assertEquals("error", resp.getElement(0, i), m.getElement(0, i), 0.0);
    }
  }

  /**
   * Class under test for void mul(IMatrix, IMatrix).
   */
  public void testMulIMatrixIMatrix() {
    IMatrix m = new IMatrix(1, 2);
    m.setElement(0, 0, -0.5);
    m.setElement(0, 1, 0.5);
    IMatrix m1 = new IMatrix(2, 3);
    m1.setElement(0, 0, -2);
    m1.setElement(0, 1, -2);
    m1.setElement(0, 2, -2);
    m1.setElement(1, 0, 4);
    m1.setElement(1, 1, 6);
    m1.setElement(1, 2, 8);
    IMatrix m2 = new IMatrix(1, 3);
    m2.mul(m, m1);
    IMatrix resp = new IMatrix(1, 3);
    resp.setElement(0, 0, 3);
    resp.setElement(0, 1, 4);
    resp.setElement(0, 2, 5);
    for (int i = 0; i < 3; i++) {
      assertEquals("error", resp.getElement(0, i), m2.getElement(0, i), 0.0);
    }
  }

  /**
   * Class under test for void mul(IVector, IVector).
   */
  public void testMulIVectorIVector() {
    // TODO Implement mul().
  }

  /**
   * Test method.
   */
  public void testMulTransposeBoth() {
    // TODO Implement mulTransposeBoth().
  }

  /**
   * Test method.
   */
  public void testMulTransposeLeft() {
    IMatrix m = new IMatrix(2, 1);
    m.setElement(0, 0, -0.5);
    m.setElement(1, 0, 0.5);
    IMatrix m1 = new IMatrix(2, 3);
    m1.setElement(0, 0, -2);
    m1.setElement(0, 1, -2);
    m1.setElement(0, 2, -2);
    m1.setElement(1, 0, 4);
    m1.setElement(1, 1, 6);
    m1.setElement(1, 2, 8);
    IMatrix m2 = new IMatrix(1, 3);
    m2.mulTransposeLeft(m, m1);
    IMatrix resp = new IMatrix(1, 3);
    resp.setElement(0, 0, 3);
    resp.setElement(0, 1, 4);
    resp.setElement(0, 2, 5);
    for (int i = 0; i < 3; i++) {
      assertEquals("error", resp.getElement(0, i), m2.getElement(0, i), 0.0);
    }
  }

  /**
   * Test method.
   */
  public void testMulTransposeRight() {
    // TODO Implement mulTransposeRight().
  }

  /**
   * Class under test for void negate().
   */
  public void testNegate() {
    // TODO Implement negate().
  }

  /**
   * Class under test for void negate(IMatrix).
   */
  public void testNegateIMatrix() {
    // TODO Implement negate().
  }

  /**
   * Class under test for void set(double[]).
   */
  public void testSetdoubleArray() {
    // TODO Implement set().
  }

  /**
   * Class under test for void set(IMatrix).
   */
  public void testSetIMatrix() {
    // TODO Implement set().
  }

  /**
   * Class under test for void setColumn(int, double[]).
   */
  public void testSetColumnintdoubleArray() {
    // TODO Implement setColumn().
  }

  /**
   * Class under test for void setColumn(int, IVector).
   */
  public void testSetColumnintIVector() {
    // TODO Implement setColumn().
  }

  /**
   * Test method.
   */
  public void testSetElement() {
    // TODO Implement setElement().
  }

  /**
   * Test method.
   */
  public void testSetIdentity() {
    // TODO Implement setIdentity().
  }

  /**
   * Class under test for void setRow(int, double[]).
   */
  public void testSetRowintdoubleArray() {
    // TODO Implement setRow().
  }

  /**
   * Class under test for void setRow(int, IVector).
   */
  public void testSetRowintIVector() {
    // TODO Implement setRow().
  }

  /**
   * Test method.
   */
  public void testSetScale() {
    // TODO Implement setScale().
  }

  /**
   * Test method.
   */
  public void testSetSize1() {
    IMatrix m = new IMatrix(3, 3);
    m.setElement(0, 0, 1);
    m.setElement(0, 1, 2);
    m.setElement(0, 2, 3);
    m.setElement(1, 0, 4);
    m.setElement(1, 1, 5);
    m.setElement(1, 2, 6);
    m.setElement(2, 0, 7);
    m.setElement(2, 1, 8);
    m.setElement(2, 2, 9);
    m.setSize(2, 2);
    assertEquals("error", 1.0, m.getElement(0, 0), 0.1);
    assertEquals("error", 2.0, m.getElement(0, 1), 0.1);
    assertEquals("error", 4.0, m.getElement(1, 0), 0.1);
    assertEquals("error", 5.0, m.getElement(1, 1), 0.1);
  }

  /**
   * Test method.
   */
  public void testSetSize2() {
    IMatrix m = new IMatrix(3, 3);
    m.setElement(0, 0, 1);
    m.setElement(0, 1, 2);
    m.setElement(0, 2, 3);
    m.setElement(1, 0, 4);
    m.setElement(1, 1, 5);
    m.setElement(1, 2, 6);
    m.setElement(2, 0, 7);
    m.setElement(2, 1, 8);
    m.setElement(2, 2, 9);
    m.setSize(4, 2);
    assertEquals("error", 1.0, m.getElement(0, 0), 0.1);
    assertEquals("error", 2.0, m.getElement(0, 1), 0.1);
    assertEquals("error", 4.0, m.getElement(1, 0), 0.1);
    assertEquals("error", 5.0, m.getElement(1, 1), 0.1);
    assertEquals("error", 7.0, m.getElement(2, 0), 0.1);
    assertEquals("error", 8.0, m.getElement(2, 1), 0.1);
    assertEquals("error", 0.0, m.getElement(3, 0), 0.1);
    assertEquals("error", 0.0, m.getElement(3, 1), 0.1);
  }

  /**
   * Test method.
   */
  public void testSetSize3() {
    IMatrix m = new IMatrix(3, 3);
    m.setElement(0, 0, 1);
    m.setElement(0, 1, 2);
    m.setElement(0, 2, 3);
    m.setElement(1, 0, 4);
    m.setElement(1, 1, 5);
    m.setElement(1, 2, 6);
    m.setElement(2, 0, 7);
    m.setElement(2, 1, 8);
    m.setElement(2, 2, 9);
    m.setSize(3, 1);
    assertEquals("error", 1.0, m.getElement(0, 0), 0.1);
    assertEquals("error", 4.0, m.getElement(1, 0), 0.1);
    assertEquals("error", 7.0, m.getElement(2, 0), 0.1);
  }

  /**
   * Test method.
   */
  public void testSetSize4() {
    IMatrix m = new IMatrix(3, 3);
    m.setElement(0, 0, 1);
    m.setElement(0, 1, 2);
    m.setElement(0, 2, 3);
    m.setElement(1, 0, 4);
    m.setElement(1, 1, 5);
    m.setElement(1, 2, 6);
    m.setElement(2, 0, 7);
    m.setElement(2, 1, 8);
    m.setElement(2, 2, 9);
    m.setSize(2, 4);
    assertEquals("error", 1.0, m.getElement(0, 0), 0.1);
    assertEquals("error", 2.0, m.getElement(0, 1), 0.1);
    assertEquals("error", 3.0, m.getElement(0, 2), 0.1);
    assertEquals("error", 0.0, m.getElement(0, 3), 0.1);
    assertEquals("error", 4.0, m.getElement(1, 0), 0.1);
    assertEquals("error", 5.0, m.getElement(1, 1), 0.1);
    assertEquals("error", 6.0, m.getElement(1, 2), 0.1);
    assertEquals("error", 0.0, m.getElement(1, 3), 0.1);
  }

  /**
   * Test method.
   */
  public void testSetSize5() {
    IMatrix m = new IMatrix(3, 3);
    m.setElement(0, 0, 1);
    m.setElement(0, 1, 2);
    m.setElement(0, 2, 3);
    m.setElement(1, 0, 4);
    m.setElement(1, 1, 5);
    m.setElement(1, 2, 6);
    m.setElement(2, 0, 7);
    m.setElement(2, 1, 8);
    m.setElement(2, 2, 9);
    m.setSize(4, 4);
    assertEquals("error", 1.0, m.getElement(0, 0), 0.1);
    assertEquals("error", 2.0, m.getElement(0, 1), 0.1);
    assertEquals("error", 3.0, m.getElement(0, 2), 0.1);
    assertEquals("error", 0.0, m.getElement(0, 3), 0.1);
    assertEquals("error", 4.0, m.getElement(1, 0), 0.1);
    assertEquals("error", 5.0, m.getElement(1, 1), 0.1);
    assertEquals("error", 6.0, m.getElement(1, 2), 0.1);
    assertEquals("error", 0.0, m.getElement(1, 3), 0.1);
    assertEquals("error", 7.0, m.getElement(2, 0), 0.1);
    assertEquals("error", 8.0, m.getElement(2, 1), 0.1);
    assertEquals("error", 9.0, m.getElement(2, 2), 0.1);
    assertEquals("error", 0.0, m.getElement(2, 3), 0.1);
    assertEquals("error", 0.0, m.getElement(3, 0), 0.1);
    assertEquals("error", 0.0, m.getElement(3, 1), 0.1);
    assertEquals("error", 0.0, m.getElement(3, 2), 0.1);
    assertEquals("error", 0.0, m.getElement(3, 3), 0.1);
  }

  /**
   * Test method.
   */
  public void testSetSize6() {
    IMatrix m = new IMatrix(3, 3);
    m.setElement(0, 0, 1);
    m.setElement(0, 1, 2);
    m.setElement(0, 2, 3);
    m.setElement(1, 0, 4);
    m.setElement(1, 1, 5);
    m.setElement(1, 2, 6);
    m.setElement(2, 0, 7);
    m.setElement(2, 1, 8);
    m.setElement(2, 2, 9);
    m.setSize(3, 4);
    assertEquals("error", 1.0, m.getElement(0, 0), 0.1);
    assertEquals("error", 2.0, m.getElement(0, 1), 0.1);
    assertEquals("error", 3.0, m.getElement(0, 2), 0.1);
    assertEquals("error", 0.0, m.getElement(0, 3), 0.1);
    assertEquals("error", 4.0, m.getElement(1, 0), 0.1);
    assertEquals("error", 5.0, m.getElement(1, 1), 0.1);
    assertEquals("error", 6.0, m.getElement(1, 2), 0.1);
    assertEquals("error", 0.0, m.getElement(1, 3), 0.1);
    assertEquals("error", 7.0, m.getElement(2, 0), 0.1);
    assertEquals("error", 8.0, m.getElement(2, 1), 0.1);
    assertEquals("error", 9.0, m.getElement(2, 2), 0.1);
    assertEquals("error", 0.0, m.getElement(2, 3), 0.1);
  }

  /**
   * Test method.
   */
  public void testSetSize7() {
    IMatrix m = new IMatrix(3, 3);
    m.setElement(0, 0, 1);
    m.setElement(0, 1, 2);
    m.setElement(0, 2, 3);
    m.setElement(1, 0, 4);
    m.setElement(1, 1, 5);
    m.setElement(1, 2, 6);
    m.setElement(2, 0, 7);
    m.setElement(2, 1, 8);
    m.setElement(2, 2, 9);
    m.setSize(4, 3);
    assertEquals("error", 1.0, m.getElement(0, 0), 0.1);
    assertEquals("error", 2.0, m.getElement(0, 1), 0.1);
    assertEquals("error", 3.0, m.getElement(0, 2), 0.1);
    assertEquals("error", 4.0, m.getElement(1, 0), 0.1);
    assertEquals("error", 5.0, m.getElement(1, 1), 0.1);
    assertEquals("error", 6.0, m.getElement(1, 2), 0.1);
    assertEquals("error", 7.0, m.getElement(2, 0), 0.1);
    assertEquals("error", 8.0, m.getElement(2, 1), 0.1);
    assertEquals("error", 9.0, m.getElement(2, 2), 0.1);
    assertEquals("error", 0.0, m.getElement(3, 0), 0.1);
    assertEquals("error", 0.0, m.getElement(3, 1), 0.1);
    assertEquals("error", 0.0, m.getElement(3, 2), 0.1);
  }

  /**
   * Test method.
   */
  public void testSetSize8() {
    IMatrix m = new IMatrix(3, 3);
    m.setElement(0, 0, 1);
    m.setElement(0, 1, 2);
    m.setElement(0, 2, 3);
    m.setElement(1, 0, 4);
    m.setElement(1, 1, 5);
    m.setElement(1, 2, 6);
    m.setElement(2, 0, 7);
    m.setElement(2, 1, 8);
    m.setElement(2, 2, 9);
    m.setSize(1, 3);
    assertEquals("error", 1.0, m.getElement(0, 0), 0.1);
    assertEquals("error", 2.0, m.getElement(0, 1), 0.1);
    assertEquals("error", 3.0, m.getElement(0, 2), 0.1);
  }

  /**
   * Test method.
   */
  public void testSetZero() {
    // TODO Implement setZero().
  }

  /**
   * Class under test for void sub(IMatrix).
   */
  public void testSubIMatrix() {
    // TODO Implement sub().
  }

  /**
   * Class under test for void sub(IMatrix, IMatrix).
   */
  public void testSubIMatrixIMatrix() {
    // TODO Implement sub().
  }

  /**
   * Class under test for void transpose().
   */
  public void testTranspose() {
    IMatrix m = new IMatrix(2, 3);
    m.setElement(0, 0, 1);
    m.setElement(0, 1, 2);
    m.setElement(0, 2, 3);
    m.setElement(1, 0, 4);
    m.setElement(1, 1, 5);
    m.setElement(1, 2, 6);
    IMatrix resp = new IMatrix(3, 2);
    resp.setElement(0, 0, 1);
    resp.setElement(1, 0, 2);
    resp.setElement(2, 0, 3);
    resp.setElement(0, 1, 4);
    resp.setElement(1, 1, 5);
    resp.setElement(2, 1, 6);
    m.transpose();
    assertEquals("error", 1.0, m.getElement(0, 0), 0.1);
    assertEquals("error", 2.0, m.getElement(1, 0), 0.1);
    assertEquals("error", 3.0, m.getElement(2, 0), 0.1);
    assertEquals("error", 4.0, m.getElement(0, 1), 0.1);
    assertEquals("error", 5.0, m.getElement(1, 1), 0.1);
    assertEquals("error", 6.0, m.getElement(2, 1), 0.1);
  }

  /**
   * Class under test for void transpose(IMatrix).
   */
  public void testTransposeIMatrix() {
    IMatrix m = new IMatrix(2, 3);
    m.setElement(0, 0, 1);
    m.setElement(0, 1, 2);
    m.setElement(0, 2, 3);
    m.setElement(1, 0, 4);
    m.setElement(1, 1, 5);
    m.setElement(1, 2, 6);
    IMatrix m1 = new IMatrix(4, 4);
    IMatrix resp = new IMatrix(3, 2);
    resp.setElement(0, 0, 1);
    resp.setElement(1, 0, 2);
    resp.setElement(2, 0, 3);
    resp.setElement(0, 1, 4);
    resp.setElement(1, 1, 5);
    resp.setElement(2, 1, 6);
    m1.transpose(m);
    assertEquals("error", 1.0, m1.getElement(0, 0), 0.1);
    assertEquals("error", 2.0, m1.getElement(1, 0), 0.1);
    assertEquals("error", 3.0, m1.getElement(2, 0), 0.1);
    assertEquals("error", 4.0, m1.getElement(0, 1), 0.1);
    assertEquals("error", 5.0, m1.getElement(1, 1), 0.1);
    assertEquals("error", 6.0, m1.getElement(2, 1), 0.1);
  }

  /**
   * Test method.
   */
  public void testCopySubMatrix() {
    // TODO Implement copySubMatrix().
  }

  /**
   * Test method.
   */
  public void testToVector() {
    // TODO Implement toVector().
  }

  /**
   * Test method.
   */
  public void testToDoubleArray() {
    // TODO Implement toDoubleArray().
  }

  /**
   * Test method.
   */
  public void testKroneckerProduct() {
    IMatrix a0 = new IMatrix(2, 2);
    a0.setElement(0, 0, 1);
    a0.setElement(0, 1, 2);
    a0.setElement(1, 0, 0);
    a0.setElement(1, 1, -1);

    IMatrix b0 = new IMatrix(2, 3);
    b0.setElement(0, 0, 1);
    b0.setElement(0, 1, 2);
    b0.setElement(0, 2, 3);
    b0.setElement(1, 0, 4);
    b0.setElement(1, 1, 5);
    b0.setElement(1, 2, 6);

    IMatrix a1 = new IMatrix(4, 1);
    a1.setElement(0, 0, 1);
    a1.setElement(1, 0, 0);
    a1.setElement(2, 0, 0);
    a1.setElement(3, 0, 0);

    IMatrix b1 = new IMatrix(2, 1);
    b1.setElement(0, 0, 1);
    b1.setElement(1, 0, 0);

    IMatrix a2 = new IMatrix(2, 2);
    a2.setElement(0, 0, -4);
    a2.setElement(0, 1, 1);
    a2.setElement(1, 0, 5);
    a2.setElement(1, 1, 0);

    IMatrix b2 = new IMatrix(2, 2);
    b2.setElement(0, 0, 3);
    b2.setElement(0, 1, 0);
    b2.setElement(1, 0, 10);
    b2.setElement(1, 1, 2);

    IMatrix aux = a0.kroneckerProduct(b0);

    assertEquals("error", 1.0, aux.getElement(0, 0), 0.0001);
    assertEquals("error", 4.0, aux.getElement(1, 0), 0.0001);
    assertEquals("error", 0.0, aux.getElement(2, 0), 0.0001);
    assertEquals("error", 0.0, aux.getElement(3, 0), 0.0001);

    assertEquals("error", 2.0, aux.getElement(0, 1), 0.0001);
    assertEquals("error", 5.0, aux.getElement(1, 1), 0.0001);
    assertEquals("error", 0.0, aux.getElement(2, 1), 0.0001);
    assertEquals("error", 0.0, aux.getElement(3, 1), 0.0001);

    assertEquals("error", 3.0, aux.getElement(0, 2), 0.0001);
    assertEquals("error", 6.0, aux.getElement(1, 2), 0.0001);
    assertEquals("error", 0.0, aux.getElement(2, 2), 0.0001);
    assertEquals("error", 0.0, aux.getElement(3, 2), 0.0001);

    assertEquals("error", 2.0, aux.getElement(0, 3), 0.0001);
    assertEquals("error", 8.0, aux.getElement(1, 3), 0.0001);
    assertEquals("error", -1.0, aux.getElement(2, 3), 0.0001);
    assertEquals("error", -4.0, aux.getElement(3, 3), 0.0001);

    assertEquals("error", 4.0, aux.getElement(0, 4), 0.0001);
    assertEquals("error", 10.0, aux.getElement(1, 4), 0.0001);
    assertEquals("error", -2.0, aux.getElement(2, 4), 0.0001);
    assertEquals("error", -5.0, aux.getElement(3, 4), 0.0001);

    assertEquals("error", 6.0, aux.getElement(0, 5), 0.0001);
    assertEquals("error", 12.0, aux.getElement(1, 5), 0.0001);
    assertEquals("error", -3.0, aux.getElement(2, 5), 0.0001);
    assertEquals("error", -6.0, aux.getElement(3, 5), 0.0001);

    IMatrix aux1 = a1.kroneckerProduct(b1);

    assertEquals("error", 1.0, aux1.getElement(0, 0), 0.0001);
    assertEquals("error", 0.0, aux1.getElement(1, 0), 0.0001);
    assertEquals("error", 0.0, aux1.getElement(2, 0), 0.0001);
    assertEquals("error", 0.0, aux1.getElement(3, 0), 0.0001);
    assertEquals("error", 0.0, aux1.getElement(4, 0), 0.0001);
    assertEquals("error", 0.0, aux1.getElement(5, 0), 0.0001);
    assertEquals("error", 0.0, aux1.getElement(6, 0), 0.0001);
    assertEquals("error", 0.0, aux1.getElement(7, 0), 0.0001);

    IMatrix aux2 = a2.kroneckerProduct(b2);
    assertEquals("error", -12.0, aux2.getElement(0, 0), 0.0001);
    assertEquals("error", -40.0, aux2.getElement(1, 0), 0.0001);
    assertEquals("error", 15.0, aux2.getElement(2, 0), 0.0001);
    assertEquals("error", 50.0, aux2.getElement(3, 0), 0.0001);

    assertEquals("error", 0.0, aux2.getElement(0, 1), 0.0001);
    assertEquals("error", -8.0, aux2.getElement(1, 1), 0.0001);
    assertEquals("error", 0.0, aux2.getElement(2, 1), 0.0001);
    assertEquals("error", 10.0, aux2.getElement(3, 1), 0.0001);

    assertEquals("error", 3.0, aux2.getElement(0, 2), 0.0001);
    assertEquals("error", 10.0, aux2.getElement(1, 2), 0.0001);
    assertEquals("error", 0.0, aux2.getElement(2, 2), 0.0001);
    assertEquals("error", 0.0, aux2.getElement(3, 2), 0.0001);

    assertEquals("error", 0.0, aux2.getElement(0, 3), 0.0001);
    assertEquals("error", 2.0, aux2.getElement(1, 3), 0.0001);
    assertEquals("error", 0.0, aux2.getElement(2, 3), 0.0001);
    assertEquals("error", 0.0, aux2.getElement(3, 3), 0.0001);

  }

  /**
   * Test method.
   */
  public void testMTJ() {
    IMatrix m = new IMatrix(3, 3);
    m.setElement(0, 0, 1);
    m.setElement(0, 1, 2);
    m.setElement(0, 2, 3);
    m.setElement(1, 0, 4);
    m.setElement(1, 1, 5);
    m.setElement(1, 2, 6);
    m.setElement(2, 0, 7);
    m.setElement(2, 1, 8);
    m.setElement(2, 2, 9);

    DenseMatrix A = new DenseMatrix(m.getNumRow(), m.getNumCol());
    for (int j = 0; j < m.getNumCol(); j++) {
      for (int i = 0; i < m.getNumRow(); i++) {
        A.set(i, j, m.getElement(i, j));
      }
    }

    m.setSize(2, 2);
    assertEquals("error", 1.0, m.getElement(0, 0), 0.1);
    assertEquals("error", 2.0, m.getElement(0, 1), 0.1);
    assertEquals("error", 4.0, m.getElement(1, 0), 0.1);
    assertEquals("error", 5.0, m.getElement(1, 1), 0.1);

  }

  /**
   * Test LUDowr.
   */
  public void testLUDowr() {
    int n = 5;
    IMatrix m = new IMatrix(n, n);
    IVector b = new IVector(n);

    m.setElement(0, 0, 2);
    m.setElement(1, 0, 3);

    m.setElement(0, 1, 3);
    m.setElement(2, 1, -1);
    m.setElement(4, 1, 4);

    m.setElement(1, 2, 4);
    m.setElement(2, 2, -3);
    m.setElement(3, 2, 1);
    m.setElement(4, 2, 2);

    m.setElement(2, 3, 2);

    m.setElement(1, 4, 6);
    m.setElement(4, 4, 1);

    b.setElement(0, 8);
    b.setElement(1, 45);
    b.setElement(2, -3);
    b.setElement(3, 3);
    b.setElement(4, 19);

    IVector p = new IVector(n);
    IVector x = new IVector(n);

    // IMatrix lu = new IMatrix(n, n);
    // kr.lud(lu, p);
    // x.ludBackSolve(lu, b, p);

    m.ludOwr(p);
    x.ludBackSolve(m, b, p);

    // for (int i = 0; i < n; i++) {
    // System.out.println(x.getElement(i));
    // }

    for (int i = 1; i <= n; i++) {
      assertEquals("error TestLUDowr ", i, x.getElement(i - 1), 0.000001);
    }
  }

  /**
   * Test LUDowr2.
   */
  public void testLUDowr2() {
    int n = 10;

    IVector b = new IVector(n);
    b.setElement(0, 36);
    b.setElement(1, 109);
    b.setElement(2, -76);
    b.setElement(3, 188);
    b.setElement(4, 141);
    b.setElement(5, 113);
    b.setElement(6, 68);
    b.setElement(7, 281);
    b.setElement(8, 51);
    b.setElement(9, 272);

    IMatrix kr = new IMatrix(n, n);
    kr.setElement(0, 0, 16);
    kr.setElement(1, 1, 5);
    kr.setElement(0, 1, 4);
    kr.setElement(1, 0, 4);

    kr.setElement(2, 2, 6);
    kr.setElement(1, 2, -3);
    kr.setElement(0, 2, 4);
    kr.setElement(2, 1, -3);
    kr.setElement(2, 0, 4);

    kr.setElement(3, 3, 17);
    kr.setElement(2, 3, -8);
    kr.setElement(1, 3, 6);
    kr.setElement(3, 2, -8);
    kr.setElement(3, 1, 6);

    kr.setElement(4, 4, 17);
    kr.setElement(3, 4, 8);
    kr.setElement(4, 3, 8);

    kr.setElement(5, 5, 15);
    kr.setElement(4, 5, 3);
    kr.setElement(3, 5, -2);
    kr.setElement(2, 5, 2);
    kr.setElement(5, 4, 3);
    kr.setElement(5, 3, -2);
    kr.setElement(5, 2, 2);

    kr.setElement(6, 6, 21);
    kr.setElement(5, 6, 1);
    kr.setElement(4, 6, 2);
    kr.setElement(6, 5, 1);
    kr.setElement(6, 4, 2);

    kr.setElement(7, 7, 32);
    kr.setElement(6, 7, -4);
    kr.setElement(5, 7, -3);
    kr.setElement(4, 7, -1);
    kr.setElement(7, 6, -4);
    kr.setElement(7, 5, -3);
    kr.setElement(7, 4, -1);

    kr.setElement(3, 7, 13);
    kr.setElement(2, 7, -9);
    kr.setElement(1, 7, 10);
    kr.setElement(7, 3, 13);
    kr.setElement(7, 2, -9);
    kr.setElement(7, 1, 10);

    kr.setElement(8, 8, 10);
    kr.setElement(7, 8, -1);
    kr.setElement(6, 8, -7);
    kr.setElement(5, 8, 3);
    kr.setElement(8, 7, -1);
    kr.setElement(8, 6, -7);
    kr.setElement(8, 5, 3);

    kr.setElement(9, 9, 24);
    kr.setElement(8, 9, 0);
    kr.setElement(7, 9, 4);
    kr.setElement(9, 8, 0);
    kr.setElement(9, 7, 4);

    IVector p = new IVector(n);
    IVector x = new IVector(n);

    // IMatrix lu = new IMatrix(n, n);
    // kr.lud(lu, p);
    // x.ludBackSolve(lu, b, p);

    kr.ludOwr(p);
    x.ludBackSolve(kr, b, p);

    // for (int i = 0; i < n; i++) {
    // System.out.println(x.getElement(i));
    // }

    for (int i = 1; i <= n; i++) {
      assertEquals("error TestLUDowr2 ", i, x.getElement(i - 1), 0.000001);
    }
  }
}
