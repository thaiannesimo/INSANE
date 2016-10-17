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
 * Test class for ContactPlaneSolid.
 * 
 * @author Saulo Silvestre de Castro
 * @since September 2012
 */
public class ContactPlaneSolidTest extends TestCase {

  private ContactPlaneSolid contact;
  private IVector nL;
  private IMatrix cN;
  private IMatrix dL;

  /** {@inheritDoc} */
  protected void setUp() throws Exception {
    contact = new ContactPlaneSolid();

    cN = new IMatrix(8, 3);
    cN.setZero();

    // Alinhamento i
    cN.setElement(1, 0, 1);
    cN.setElement(2, 0, 1);
    cN.setElement(2, 1, 1);
    cN.setElement(3, 1, 1);

    // Alinhsmento j
    cN.setElement(5, 0, 1);
    cN.setElement(6, 0, 1);
    cN.setElement(6, 1, 1);
    cN.setElement(7, 1, 1);

    nL = new IVector(8);
    nL.zero();

    // Alinhamento i
    nL.setElement(0, 0.04465820);
    nL.setElement(1, 0.16666667);
    nL.setElement(2, 0.62200847);
    nL.setElement(3, 0.16666667);

    // Alinhsmento j
    nL.setElement(4, 0.04465820);
    nL.setElement(5, 0.16666667);
    nL.setElement(6, 0.62200847);
    nL.setElement(7, 0.16666667);

    dL = new IMatrix(2, 8);
    double n1 = -0.3943376;
    double n2 = -0.1056624;
    double n3 = 0.1056624;
    double n4 = 0.3943376;

    dL.setElement(0, 0, n1);
    dL.setElement(0, 1, n4);
    dL.setElement(0, 2, n3);
    dL.setElement(0, 3, n2);
    dL.setElement(0, 4, n1);
    dL.setElement(0, 5, n4);
    dL.setElement(0, 6, n3);
    dL.setElement(0, 7, n2);

    dL.setElement(1, 0, n1);
    dL.setElement(1, 1, n2);
    dL.setElement(1, 2, n3);
    dL.setElement(1, 3, n4);
    dL.setElement(1, 4, n1);
    dL.setElement(1, 5, n2);
    dL.setElement(1, 6, n3);
    dL.setElement(1, 7, n4);

  }

  /**
   * Class under test for IMatrix getInternalVariablesOperator(IMatrix d,
   * IMatrix d2, IVector n, IMatrix c).
   */
  public void testGetInternalVariablesOperator() {

    double n1 = nL.getElement(0);
    double n2 = nL.getElement(1);
    double n3 = nL.getElement(2);
    double n4 = nL.getElement(3);

    IMatrix t = new IMatrix(3, 24);
    t.setZero();
    t.setElement(0, 0, -n1);
    t.setElement(0, 3, -n2);
    t.setElement(0, 6, -n3);
    t.setElement(0, 9, -n4);
    t.setElement(0, 12, n1);
    t.setElement(0, 15, n2);
    t.setElement(0, 18, n3);
    t.setElement(0, 21, n4);

    t.setElement(1, 1, -n1);
    t.setElement(1, 4, -n2);
    t.setElement(1, 7, -n3);
    t.setElement(1, 10, -n4);
    t.setElement(1, 13, n1);
    t.setElement(1, 16, n2);
    t.setElement(1, 19, n3);
    t.setElement(1, 22, n4);

    t.setElement(2, 2, -n1);
    t.setElement(2, 5, -n2);
    t.setElement(2, 8, -n3);
    t.setElement(2, 11, -n4);
    t.setElement(2, 14, n1);
    t.setElement(2, 17, n2);
    t.setElement(2, 20, n3);
    t.setElement(2, 23, n4);
    IMatrix b = contact.getInternalVariablesOperator(null, null, nL, cN);

    for (int i = 0; i < b.getNumRow(); i++) {
      for (int j = 0; j < b.getNumCol(); j++) {
        assertEquals(b.getElement(i, j), t.getElement(i, j), 0.00000000001);
      }
    }

  }

  /**
   * Class under test for double getIntegrationFactor(IVector n, IMatrix
   * cN,GeometricProperties gps).
   */
  public void testGetJacobianTransformation() {
    double j = 1;
    assertEquals(j, contact.getJacobianTransformation(dL, cN));

  }

  /**
   * Class under test for double getTransformationMatrix(IMatrix dl, IMatrix
   * cN).
   */
  public void testGetTransformationMatrix() {
    IMatrix t = new IMatrix(24, 24);
    t.setIdentity();

    assertEquals(t, contact.getTransformationMatrix(null, cN));
  }

  /**
   * Class under test for double IMatrix getStateVariablesOperator(IMatrix d,
   * IVector n, IMatrix c).
   */
  public void testGetStateVariablesOperator() {

    double n1 = nL.getElement(0);
    double n2 = nL.getElement(1);
    double n3 = nL.getElement(2);
    double n4 = nL.getElement(3);

    IMatrix matrixN = new IMatrix(6, 24);
    IMatrix aux = new IMatrix(3, 12);
    matrixN.setZero();

    aux.setElement(0, 0, n1);
    aux.setElement(0, 3, n2);
    aux.setElement(0, 6, n3);
    aux.setElement(0, 9, n4);

    aux.setElement(1, 1, n1);
    aux.setElement(1, 4, n2);
    aux.setElement(1, 7, n3);
    aux.setElement(1, 10, n4);

    aux.setElement(2, 2, n1);
    aux.setElement(2, 5, n2);
    aux.setElement(2, 8, n3);
    aux.setElement(2, 11, n4);

    matrixN.add(aux, 0, 0);
    matrixN.add(aux, 3, 12);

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

    IMatrix matrixN = new IMatrix(3, 24);
    matrixN.setZero();

    matrixN.setElement(0, 0, n1);
    matrixN.setElement(0, 3, n2);
    matrixN.setElement(0, 6, n3);
    matrixN.setElement(0, 9, n4);
    matrixN.setElement(0, 12, n1);
    matrixN.setElement(0, 15, n2);
    matrixN.setElement(0, 18, n3);
    matrixN.setElement(0, 21, n4);

    matrixN.setElement(1, 1, n1);
    matrixN.setElement(1, 4, n2);
    matrixN.setElement(1, 7, n3);
    matrixN.setElement(1, 10, n4);
    matrixN.setElement(1, 13, n1);
    matrixN.setElement(1, 16, n2);
    matrixN.setElement(1, 19, n3);
    matrixN.setElement(1, 22, n4);

    matrixN.setElement(2, 2, n1);
    matrixN.setElement(2, 5, n2);
    matrixN.setElement(2, 8, n3);
    matrixN.setElement(2, 11, n4);
    matrixN.setElement(2, 14, n1);
    matrixN.setElement(2, 17, n2);
    matrixN.setElement(2, 20, n3);
    matrixN.setElement(2, 23, n4);

    matrixN.scale(0.5);

    IMatrix t = contact.getGeometricOperator(nL);

    for (int i = 0; i < t.getNumRow(); i++) {
      for (int j = 0; j < t.getNumCol(); j++) {
        assertEquals(t.getElement(i, j), matrixN.getElement(i, j), 0.0000000001);
      }
    }
  }

}
