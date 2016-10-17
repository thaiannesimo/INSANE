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
 * Test class for Contact_1D.
 * 
 * @author Saulo Silvestre de Castro
 * @since Agosto 2012
 */
public class LineContact_PlaneTest extends TestCase {

  private ContactLinePlane contact;
  private IVector nL;
  private IMatrix cN;

  /** {@inheritDoc} */
  @Override
  protected void setUp() throws Exception {
    contact = new ContactLinePlane();

    cN = new IMatrix(4, 2);
    cN.setZero();
    cN.setElement(1, 0, 1);
    cN.setElement(2, 0, 1);

    nL = new IVector(4);
    nL.zero();
    nL.setElement(0, 0.21132486504);
    nL.setElement(1, 0.78867513496);
    nL.setElement(2, 0.78867513496);
    nL.setElement(3, 0.21132486504);

  }

  /**
   * Class under test for IMatrix getInternalVariablesOperator(IMatrix d,
   * IMatrix d2, IVector n, IMatrix c).
   */
  public void testGetInternalVariablesOperator() {

    IMatrix t = new IMatrix(2, 8);
    t.setZero();
    t.setElement(0, 0, -0.21132486504);
    t.setElement(0, 2, -0.78867513496);
    t.setElement(0, 4, 0.78867513496);
    t.setElement(0, 6, 0.21132486504);
    t.setElement(1, 1, -0.21132486504);
    t.setElement(1, 3, -0.78867513496);
    t.setElement(1, 5, 0.78867513496);
    t.setElement(1, 7, 0.21132486504);

    IMatrix b = contact.getInternalVariablesOperator(null, null, nL, cN);

    for (int i = 0; i < b.getNumRow(); i++) {
      for (int j = 0; j < b.getNumCol(); j++) {
        assertEquals(b.getElement(i, j), t.getElement(i, j), 0.00000000001);
      }
    }

  }

  // /**
  // * Class under test for double getIntegrationFactor(IVector n, IMatrix
  // * cN,GeometricProperties gps).
  // */
  // public void testGetJacobianTransformation() {
  // double j = 0.5;
  // assertEquals(j, contact.getJacobianTransformation(null, cN));
  //
  // }

  /**
   * Class under test for double getTransformationMatrix(IMatrix dl, IMatrix
   * cN).
   */
  // public void testGetTransformationMatrix() {
  // IMatrix t = new IMatrix(cN.getNumRow() * 2, cN.getNumRow() * 2);
  //
  // double cos = 1;
  // double sen = 0;
  // IMatrix tn = new IMatrix(2, 2);
  //
  // tn.setElement(0, 0, cos);
  // tn.setElement(0, 1, sen);
  // tn.setElement(1, 0, -sen);
  // tn.setElement(1, 1, cos);
  //
  // int index = 0;
  // for (int i = 0; i < cN.getNumRow(); i++) {
  // t.add(tn, index, index);
  // index = index + 2;
  // }
  //
  // assertEquals(t, contact.getTransformationMatrix(null, cN));
  // }

  /**
   * Class under test for double IMatrix getStateVariablesOperator(IMatrix d,
   * IVector n, IMatrix c).
   */
  public void testGetStateVariablesOperator() {

    double n1 = nL.getElement(0);
    double n2 = nL.getElement(1);
    double n3 = nL.getElement(2);
    double n4 = nL.getElement(3);

    IMatrix matrixN = new IMatrix(4, 8);
    matrixN.setZero();

    matrixN.setElement(0, 0, n1);
    matrixN.setElement(0, 2, n2);

    matrixN.setElement(1, 1, n1);
    matrixN.setElement(1, 3, n2);

    matrixN.setElement(2, 4, n3);
    matrixN.setElement(2, 6, n4);

    matrixN.setElement(3, 5, n3);
    matrixN.setElement(3, 7, n4);

    IMatrix t = contact.getStateVariablesOperator(null, nL, null);

    for (int i = 0; i < matrixN.getNumRow(); i++) {
      for (int j = 0; j < matrixN.getNumCol(); j++) {
        assertEquals(t.getElement(i, j), matrixN.getElement(i, j), 0.0000000001);
      }
    }
  }

  /**
   * Class under test for IMatrix getGeometricOperator(IVector n1).
   */
  public void testGetGeometricOperator() {

    double n1 = nL.getElement(0);
    double n2 = nL.getElement(1);
    double n3 = nL.getElement(2);
    double n4 = nL.getElement(3);

    IMatrix matrixN = new IMatrix(3, 12);
    matrixN.setZero();

    matrixN.setElement(0, 0, n1);
    matrixN.setElement(0, 3, n2);
    matrixN.setElement(0, 6, n3);
    matrixN.setElement(0, 9, n4);

    matrixN.setElement(1, 1, n1);
    matrixN.setElement(1, 4, n2);
    matrixN.setElement(1, 7, n3);
    matrixN.setElement(1, 10, n4);

    matrixN.setElement(2, 2, n1);
    matrixN.setElement(2, 5, n2);
    matrixN.setElement(2, 8, n3);
    matrixN.setElement(2, 11, n4);

    matrixN.scale(0.5);

    IMatrix t = contact.getGeometricOperator(nL);

    for (int i = 0; i < t.getNumRow(); i++) {
      for (int j = 0; j < t.getNumCol(); j++) {
        assertEquals(t.getElement(i, j), matrixN.getElement(i, j), 0.0000000001);
      }
    }
  }

}
