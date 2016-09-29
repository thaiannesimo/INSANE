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

package br.ufmg.dees.insane.util.xfem;

import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import junit.framework.TestCase;

/**
 * Test.
 *
 */
public class IEigenvalueDecompositionTest extends TestCase {

<<<<<<< HEAD
  private IMatrix matA, eigenvaluesA, eigenvaluesAa, eigenvectorsA, eigenvectorsAa;
  private IMatrix matB, eigenvaluesB, eigenvaluesBb, eigenvectorsB, eigenvectorsBb;
  private IMatrix matC, eigenvaluesC, eigenvaluesCc, eigenvectorsC, eigenvectorsCc;
=======
  private IMatrix matA;
  private IMatrix eigenvaluesA;
  private IMatrix eigenvaluesAa;
  private IMatrix eigenvectorsA;
  private IMatrix eigenvectorsAa;
  private IMatrix matB;
  private IMatrix eigenvaluesB;
  private IMatrix eigenvaluesBb;
  private IMatrix eigenvectorsB;
  private IMatrix eigenvectorsBb;
  private IMatrix matC;
  private IMatrix eigenvaluesC;
  private IMatrix eigenvaluesCc;
  private IMatrix eigenvectorsC;
  private IMatrix eigenvectorsCc;
>>>>>>> refs/heads/style

  /**
   * (non-Javadoc).
   * 
   * @see junit.framework.TestCase#setUp()
   * @throws Exception
   *           exception
   */
  protected void setUp() throws Exception {
    IMatrix mA = new IMatrix(3, 3);
    IMatrix evaluesA = new IMatrix(3, 3);
    IMatrix evectorsA = new IMatrix(3, 3);
    mA.setElement(0, 0, 3.0);
    mA.setElement(0, 1, 0.0);
    mA.setElement(0, 2, -4.0);
    mA.setElement(1, 0, 0.0);
    mA.setElement(1, 1, 3.0);
    mA.setElement(1, 2, 5.0);
    mA.setElement(2, 0, 0.0);
    mA.setElement(2, 1, 0.0);
    mA.setElement(2, 2, -1.0);
    matA = new IMatrix(3, 3);
    matA.set(mA);

    evaluesA.setElement(0, 0, 3.0);
    evaluesA.setElement(0, 1, 0.0);
    evaluesA.setElement(0, 2, 0.0);
    evaluesA.setElement(1, 0, 0.0);
    evaluesA.setElement(1, 1, 3.0);
    evaluesA.setElement(1, 2, 0.0);
    evaluesA.setElement(2, 0, 0.0);
    evaluesA.setElement(2, 1, 0.0);
    evaluesA.setElement(2, 2, -1.0);
    eigenvaluesA = new IMatrix(3, 3);
    eigenvaluesA.set(evaluesA);

    evectorsA.setElement(0, 0, 1.0);
    evectorsA.setElement(0, 1, 0.0);
    evectorsA.setElement(0, 2, 1.0);
    evectorsA.setElement(1, 0, 0.0);
    evectorsA.setElement(1, 1, 1.0);
    evectorsA.setElement(1, 2, -1.25);
    evectorsA.setElement(2, 0, 0.0);
    evectorsA.setElement(2, 1, 0.0);
    evectorsA.setElement(2, 2, 1.0);
    eigenvectorsA = new IMatrix(3, 3);
    eigenvectorsA.set(evectorsA);

    IMatrix mB = new IMatrix(3, 3);
    IMatrix evaluesB = new IMatrix(3, 3);
    IMatrix evectorsB = new IMatrix(3, 3);
    mB.setElement(0, 0, 3.0);
    mB.setElement(0, 1, 1.0);
    mB.setElement(0, 2, 1.0);
    mB.setElement(1, 0, 1.0);
    mB.setElement(1, 1, 0.0);
    mB.setElement(1, 2, 2.0);
    mB.setElement(2, 0, 1.0);
    mB.setElement(2, 1, 2.0);
    mB.setElement(2, 2, 0.0);
    matB = new IMatrix(3, 3);
    matB.set(mB);

    evaluesB.setElement(0, 0, -2.0);
    evaluesB.setElement(0, 1, 0.0);
    evaluesB.setElement(0, 2, 0.0);
    evaluesB.setElement(1, 0, 0.0);
    evaluesB.setElement(1, 1, 1.0);
    evaluesB.setElement(1, 2, 0.0);
    evaluesB.setElement(2, 0, 0.0);
    evaluesB.setElement(2, 1, 0.0);
    evaluesB.setElement(2, 2, 4.0);
    eigenvaluesB = new IMatrix(3, 3);
    eigenvaluesB.set(evaluesB);

    evectorsB.setElement(0, 0, -1.14E-16);
    evectorsB.setElement(0, 1, -1 / Math.sqrt(3));
    evectorsB.setElement(0, 2, -2 / Math.sqrt(6));
    evectorsB.setElement(1, 0, 1 / Math.sqrt(2));
    evectorsB.setElement(1, 1, 1 / Math.sqrt(3));
    evectorsB.setElement(1, 2, -1 / Math.sqrt(6));
    evectorsB.setElement(2, 0, -1 / Math.sqrt(2));
    evectorsB.setElement(2, 1, 1 / Math.sqrt(3));
    evectorsB.setElement(2, 2, -1 / Math.sqrt(6));
    eigenvectorsB = new IMatrix(3, 3);
    eigenvectorsB.set(evectorsB);

    IMatrix mC = new IMatrix(3, 3);
    IMatrix evaluesC = new IMatrix(3, 3);
    IMatrix evectorsC = new IMatrix(3, 3);
    mC.setElement(0, 0, 1.0);
    mC.setElement(0, 1, 2.0);
    mC.setElement(0, 2, 0.0);
    mC.setElement(1, 0, 2.0);
    mC.setElement(1, 1, 1.0);
    mC.setElement(1, 2, 0.0);
    mC.setElement(2, 0, 0.0);
    mC.setElement(2, 1, 0.0);
    mC.setElement(2, 2, 0.0);
    matC = new IMatrix(3, 3);
    matC.set(mC);

    evaluesC.setElement(0, 0, -1.0);
    evaluesC.setElement(0, 1, 0.0);
    evaluesC.setElement(0, 2, 0.0);
    evaluesC.setElement(1, 0, 0.0);
    evaluesC.setElement(1, 1, 0.0);
    evaluesC.setElement(1, 2, 0.0);
    evaluesC.setElement(2, 0, 0.0);
    evaluesC.setElement(2, 1, 0.0);
    evaluesC.setElement(2, 2, 3.0);
    eigenvaluesC = new IMatrix(3, 3);
    eigenvaluesC.set(evaluesC);

    evectorsC.setElement(0, 0, Math.sqrt(2) / 2);
    evectorsC.setElement(0, 1, 0.0);
    evectorsC.setElement(0, 2, Math.sqrt(2) / 2);
    evectorsC.setElement(1, 0, -Math.sqrt(2) / 2);
    evectorsC.setElement(1, 1, 0.0);
    evectorsC.setElement(1, 2, Math.sqrt(2) / 2);
    evectorsC.setElement(2, 0, -0.0);
    evectorsC.setElement(2, 1, 1.0);
    evectorsC.setElement(2, 2, 0.0);
    eigenvectorsC = new IMatrix(3, 3);
    eigenvectorsC.set(evectorsC);
  }

  /**
   * test.
   */
  public void testIEigenvalueDecomposition() {
    IEigenvalueDecomposition testA = new IEigenvalueDecomposition(matA);
    assertEquals("MATRIX A - THE RESULTS DON'T MATCH FOR EIGENVALUES", testA.getD(), eigenvaluesA);
    eigenvaluesAa = new IMatrix(3, 3);
    eigenvaluesAa.set(testA.getD());
    assertEquals("MATRIX A - THE RESULTS DON'T MATCH FOR EIGENVECTORS", testA.getV(), eigenvectorsA);
    eigenvectorsAa = new IMatrix(3, 3);
    eigenvectorsAa.set(testA.getV());

    IEigenvalueDecomposition testB = new IEigenvalueDecomposition(matB);
    testB.sort();
    assertEquals("MATRIX B - THE RESULTS DON'T MATCH FOR EIGENVALUES", (testB.getD()).toString(),
        (eigenvaluesB).toString());
    eigenvaluesBb = new IMatrix(3, 3);
    eigenvaluesBb.set(testB.getD());
    assertEquals("MATRIX B - THE RESULTS DON'T MATCH FOR EIGENVECTORS", (testB.getV()).toString(),
        (eigenvectorsB).toString());
    eigenvectorsBb = new IMatrix(3, 3);
    eigenvectorsBb.set(testB.getV());

    IEigenvalueDecomposition testC = new IEigenvalueDecomposition(matC);
    testC.sort();
    assertEquals("MATRIX C - THE RESULTS DON'T MATCH FOR EIGENVALUES", (testC.getD()).toString(),
        (eigenvaluesC).toString());
    eigenvaluesCc = new IMatrix(3, 3);
    eigenvaluesCc.set(testC.getD());
    assertEquals("MATRIX C - THE RESULTS DON'T MATCH FOR EIGENVECTORS", (testC.getV()).toString(),
        (eigenvectorsC).toString());
    eigenvectorsCc = new IMatrix(3, 3);
    eigenvectorsCc.set(testC.getV());

  }

  /**
   * (non-Javadoc).
   * 
   * @see junit.framework.TestCase#tearDown()
   * @throws Exception
   *           exception
   */
  protected void tearDown() throws Exception {
    System.out.println("Matriz A = " + matA);
    System.out.println("Autovalores de A = " + eigenvaluesAa);
    System.out.println("Autovetores de A = " + eigenvectorsAa);
    System.out.println("=================================");
    System.out.println("Matriz B = " + matB);
    System.out.println("Autovalores de B = " + eigenvaluesBb);
    System.out.println("Autovetores de B = " + eigenvectorsBb);
    System.out.println("=================================");
    System.out.println("Matriz C = " + matC);
    System.out.println("Autovalores de C = " + eigenvaluesCc);
    System.out.println("Autovetores de C = " + eigenvectorsCc);
    System.out.println("=================================");
    System.out.println("======TESTE BEM SUCEDIDO!!!======");
    System.out.println("=================================");
  }

}
