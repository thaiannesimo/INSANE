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

import br.ufmg.dees.insane.util.geometricproperties.PrescribedGeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

import junit.framework.TestCase;

/**
 * A test of class KirchhoffPlaneShell.
 * @author Flavio Ajeje
 * @since 06/07/2008
 */
public class ReissnerMindlinPlaneShellTest extends TestCase {
  private ReissnerMindlinPlaneShell rmps;
  private IMatrix e;
  private IMatrix d1;
  private IMatrix d2;
  private IVector n;
  private IMatrix cN;
  private IMatrix dl;

  @Override
  protected void setUp() throws Exception {
    rmps = new ReissnerMindlinPlaneShell();

    e = new IMatrix(6, 6);
    e.setZero();
    e.setElement(0, 0, 0.96);
    e.setElement(0, 1, 0.2);
    e.setElement(0, 2, 0.2);
    e.setElement(1, 2, 0.2);
    e.setElement(2, 1, 0.2);
    e.setElement(2, 0, 0.2);
    e.setElement(1, 0, 0.2);
    e.setElement(1, 1, 0.96);
    e.setElement(2, 2, 0.96);
    e.setElement(3, 3, 0.4);
    e.setElement(4, 4, 0.4);
    e.setElement(5, 5, 0.4);
    e.setElement(4, 3, 1);
    e.setElement(5, 3, 1);
    e.setElement(5, 4, 1);
    e.setElement(3, 4, 1);
    e.setElement(3, 5, 1);
    e.setElement(4, 5, 1);

    d2 = new IMatrix(8, 8);
    d2.setZero();

    d2.setElement(0, 0, 1.0);
    d2.setElement(1, 0, 0.2);
    d2.setElement(2, 0, 0);
    d2.setElement(3, 0, 0);
    d2.setElement(4, 0, 0);
    d2.setElement(5, 0, 0);
    d2.setElement(6, 0, 0);
    d2.setElement(7, 0, 0);

    d2.setElement(0, 1, 0.2);
    d2.setElement(1, 1, 1.0);
    d2.setElement(2, 1, 0);
    d2.setElement(3, 1, 0);
    d2.setElement(4, 1, 0);
    d2.setElement(5, 1, 0);
    d2.setElement(6, 1, 0);
    d2.setElement(7, 1, 0);

    d2.setElement(0, 2, 0);
    d2.setElement(1, 2, 0);
    d2.setElement(2, 2, 0.4);
    d2.setElement(3, 2, 0);
    d2.setElement(4, 2, 0);
    d2.setElement(5, 2, 0);
    d2.setElement(6, 2, 0);
    d2.setElement(7, 2, 0);

    d2.setElement(0, 3, 0);
    d2.setElement(1, 3, 0);
    d2.setElement(2, 3, 0);
    d2.setElement(3, 3, 1);
    d2.setElement(4, 3, 0.2);
    d2.setElement(5, 3, 0);
    d2.setElement(6, 3, 0);
    d2.setElement(7, 3, 0);

    d2.setElement(0, 4, 0);
    d2.setElement(1, 4, 0);
    d2.setElement(2, 4, 0);
    d2.setElement(3, 4, 0.2);
    d2.setElement(4, 4, 1);
    d2.setElement(5, 4, 0);
    d2.setElement(6, 4, 0);
    d2.setElement(7, 4, 0);

    d2.setElement(0, 5, 0);
    d2.setElement(1, 5, 0);
    d2.setElement(2, 5, 0);
    d2.setElement(3, 5, 0);
    d2.setElement(4, 5, 0);
    d2.setElement(5, 5, 0.4);
    d2.setElement(6, 5, 0);
    d2.setElement(7, 5, 0);

    d2.setElement(0, 6, 0);
    d2.setElement(1, 6, 0);
    d2.setElement(2, 6, 0);
    d2.setElement(3, 6, 0);
    d2.setElement(4, 6, 0);
    d2.setElement(5, 6, 0);
    d2.setElement(6, 6, 0.3333333333);
    d2.setElement(7, 6, 0);

    d2.setElement(0, 7, 0);
    d2.setElement(1, 7, 0);
    d2.setElement(2, 7, 0);
    d2.setElement(3, 7, 0);
    d2.setElement(4, 7, 0);
    d2.setElement(5, 7, 0);
    d2.setElement(6, 7, 0);
    d2.setElement(7, 7, 0.3333333333);

    d1 = new IMatrix(8, 8);
    d1.setZero();

    d1.setElement(0, 0, 1.0);
    d1.setElement(1, 0, 0.2);
    d1.setElement(2, 0, 0);
    d1.setElement(3, 0, 0);
    d1.setElement(4, 0, 0);
    d1.setElement(5, 0, 0);
    d1.setElement(6, 0, 0);
    d1.setElement(7, 0, 0);

    d1.setElement(0, 1, 0.2);
    d1.setElement(1, 1, 1.0);
    d1.setElement(2, 1, 0);
    d1.setElement(3, 1, 0);
    d1.setElement(4, 1, 0);
    d1.setElement(5, 1, 0);
    d1.setElement(6, 1, 0);
    d1.setElement(7, 1, 0);

    d1.setElement(0, 2, 0);
    d1.setElement(1, 2, 0);
    d1.setElement(2, 2, 0.4);
    d1.setElement(3, 2, 0);
    d1.setElement(4, 2, 0);
    d1.setElement(5, 2, 0);
    d1.setElement(6, 2, 0);
    d1.setElement(7, 2, 0);

    d1.setElement(0, 3, 0);
    d1.setElement(1, 3, 0);
    d1.setElement(2, 3, 0);
    d1.setElement(3, 3, 0.12);
    d1.setElement(4, 3, 0.024);
    d1.setElement(5, 3, 0);
    d1.setElement(6, 3, 0);
    d1.setElement(7, 3, 0);

    d1.setElement(0, 4, 0);
    d1.setElement(1, 4, 0);
    d1.setElement(2, 4, 0);
    d1.setElement(3, 4, 0.024);
    d1.setElement(4, 4, 0.12);
    d1.setElement(5, 4, 0);
    d1.setElement(6, 4, 0);
    d1.setElement(7, 4, 0);

    d1.setElement(0, 5, 0);
    d1.setElement(1, 5, 0);
    d1.setElement(2, 5, 0);
    d1.setElement(3, 5, 0);
    d1.setElement(4, 5, 0);
    d1.setElement(5, 5, 0.048);
    d1.setElement(6, 5, 0);
    d1.setElement(7, 5, 0);

    d1.setElement(0, 6, 0);
    d1.setElement(1, 6, 0);
    d1.setElement(2, 6, 0);
    d1.setElement(3, 6, 0);
    d1.setElement(4, 6, 0);
    d1.setElement(5, 6, 0);
    d1.setElement(6, 6, 0.3333333333);
    d1.setElement(7, 6, 0);

    d1.setElement(0, 7, 0);
    d1.setElement(1, 7, 0);
    d1.setElement(2, 7, 0);
    d1.setElement(3, 7, 0);
    d1.setElement(4, 7, 0);
    d1.setElement(5, 7, 0);
    d1.setElement(6, 7, 0);
    d1.setElement(7, 7, 0.3333333333);

    n = new IVector(4);

    n.setElement(0, 0.25);
    n.setElement(1, 0.25);
    n.setElement(2, 0.25);
    n.setElement(3, 0.25);

    cN = new IMatrix(4, 3);
    cN.setZero();
    cN.setElement(0, 0, 0);
    cN.setElement(0, 1, 0);
    cN.setElement(0, 2, 0);
    cN.setElement(1, 0, 2.0);
    cN.setElement(1, 1, 0);
    cN.setElement(1, 2, 0);
    cN.setElement(2, 0, 2.0);
    cN.setElement(2, 1, 2.0);
    cN.setElement(2, 2, 0);
    cN.setElement(3, 0, 0);
    cN.setElement(3, 1, 2.0);
    cN.setElement(3, 2, 0);

    dl = new IMatrix(2, 4);
    dl.setZero();
    dl.setElement(0, 0, -0.25);
    dl.setElement(0, 1, 0.25);
    dl.setElement(0, 2, 0.25);
    dl.setElement(0, 3, -0.25);
    dl.setElement(1, 0, -0.25);
    dl.setElement(1, 1, -0.25);
    dl.setElement(1, 2, 0.25);
    dl.setElement(1, 3, 0.25);

  }

  /**
   * Class under test for IMatrix getDualInternalVariablesOperator(IMatrix e).
   */
  public void testGetDualInternalVariablesOperator() {

    for (int i = 0; i < 8; i++) {
      for (int j = 0; j < 8; j++) {
        assertEquals(d2.getElement(i, j), rmps.getDualInternalVariablesOperator(e).getElement(i, j), 0.00000001);
      }
    }

  }

  /**
   * Class under test for IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps).
   */
  public void testModifyDualInternalVariablesOperator() {

    ArrayList<Double> a2 = new ArrayList<Double>(5);
    a2.add(0, 0.0);
    a2.add(1, 0.0);
    a2.add(2, 0.0);
    a2.add(3, 0.0);
    a2.add(4, 1.2);
    PrescribedGeometricProperties gps = new PrescribedGeometricProperties(a2);

    for (int i = 0; i < 8; i++) {
      for (int j = 0; j < 8; j++) {
        assertEquals(d1.getElement(i, j), rmps.modifyDualInternalVariablesOperator(rmps.getDualInternalVariablesOperator(e), gps).getElement(i, j), 0.00000001);
      }
    }

  }

}