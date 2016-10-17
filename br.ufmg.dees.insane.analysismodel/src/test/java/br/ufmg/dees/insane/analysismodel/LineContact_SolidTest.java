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
 * Test class for OneDimensionalContact_3DOF.
 * 
 * @author Saulo Silvestre de Castro
 * @since Agosto 2012
 */
public class LineContact_SolidTest extends TestCase {

  private ContactLineSolid contact;
  private IVector nL;
  private IMatrix cN;

  /** {@inheritDoc} */
  @Override
  protected void setUp() throws Exception {
    contact = new ContactLineSolid();

    cN = new IMatrix(4, 3);
    cN.setZero();

    cN.setElement(1, 0, 1);
    cN.setElement(1, 1, 1);
    cN.setElement(1, 2, 1);

    cN.setElement(2, 0, 1);
    cN.setElement(2, 1, 1);
    cN.setElement(2, 2, 1);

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

    double n1 = 0.21132486504;
    double n2 = 0.78867513496;

    IMatrix t = new IMatrix(3, 12);

    t.setZero();
    t.setElement(0, 0, -n1);
    t.setElement(0, 3, -n2);
    t.setElement(0, 6, n2);
    t.setElement(0, 9, n1);

    t.setElement(1, 1, -n1);
    t.setElement(1, 4, -n2);
    t.setElement(1, 7, n2);
    t.setElement(1, 10, n1);

    t.setElement(2, 2, -n1);
    t.setElement(2, 5, -n2);
    t.setElement(2, 8, n2);
    t.setElement(2, 11, n1);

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
    double j = 0.866025403785;
    assertEquals(j, contact.getJacobianTransformation(null, cN), 0.00000000001);

  }

  /**
   * Class under test for double getTransformationMatrix(IMatrix dl, IMatrix
   * cN).
   */
  public void testGetTransformationMatrix() {
    IMatrix t = new IMatrix(cN.getNumRow() * 3, cN.getNumRow() * 3);

    double l = 0.577350269189;
    double m = 0.577350269189;
    double n = 0.577350269189;
    double d = Math.sqrt(Math.pow(l, 2) + Math.pow(m, 2));

    IMatrix tn = new IMatrix(3, 3);

    tn.setElement(0, 0, l);
    tn.setElement(0, 1, m);
    tn.setElement(0, 2, n);

    tn.setElement(1, 0, -m / d);
    tn.setElement(1, 1, l / d);
    tn.setElement(1, 2, 0);

    tn.setElement(2, 0, -l * n / d);
    tn.setElement(2, 1, -m * n / d);
    tn.setElement(2, 2, d);

    t.add(tn, 0, 0);
    t.add(tn, 3, 3);
    t.add(tn, 6, 6);
    t.add(tn, 9, 9);
    IMatrix tc = contact.getTransformationMatrix(null, cN);

    for (int i = 0; i < t.getNumCol(); i++) {
      for (int j = 0; j < t.getNumRow(); j++) {
        assertEquals(t.getElement(i, j), tc.getElement(i, j), 0.0000000001);
      }
    }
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

    IMatrix matrixN = new IMatrix(6, 12);
    matrixN.setZero();

    matrixN.setElement(0, 0, n1);
    matrixN.setElement(0, 3, n2);

    matrixN.setElement(1, 1, n1);
    matrixN.setElement(1, 4, n2);

    matrixN.setElement(2, 2, n1);
    matrixN.setElement(2, 5, n2);

    matrixN.setElement(3, 6, n3);
    matrixN.setElement(3, 9, n4);

    matrixN.setElement(4, 7, n3);
    matrixN.setElement(4, 10, n4);

    matrixN.setElement(5, 8, n3);
    matrixN.setElement(5, 11, n4);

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
