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

package br.ufmg.dees.insane.util.linearalgebra;

import static org.junit.Assert.assertEquals;

import br.ufmg.dees.insane.util.linearalgebra.solver.Solver;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;

import org.junit.Before;
import org.junit.Test;

/**
 * Unitary test for the LinearEquationSystems class.
 * 
 * @author Lapo Gori
 * @since october 2017
 */
public class LinearEquationsSystemsTest {

  private IMatrix coefficientsMatrix;
  private IVector b;
  private LinearEquationSystems les;
  private IVector x;
  private IVector numericalB;

  /** setup.
   * @throws Exception e
   */
  @Before
  public void setUp() throws Exception {

    coefficientsMatrix = new IMatrix(4, 4);

    coefficientsMatrix.setElement(0, 0, 1.1562890235);
    coefficientsMatrix.setElement(0, 1, 2.3755964896);
    coefficientsMatrix.setElement(0, 2, 23.8769210324);
    coefficientsMatrix.setElement(0, 3, 14.2457860023);

    coefficientsMatrix.setElement(1, 0, 2.3755964896);
    coefficientsMatrix.setElement(1, 1, 0.5478638965);
    coefficientsMatrix.setElement(1, 2, 64.5236874056);
    coefficientsMatrix.setElement(1, 3, 41.2387462056);

    coefficientsMatrix.setElement(2, 0, 23.8769210324);
    coefficientsMatrix.setElement(2, 1, 64.5236874056);
    coefficientsMatrix.setElement(2, 2, 0.000562223);
    coefficientsMatrix.setElement(2, 3, 54.2569714896);

    coefficientsMatrix.setElement(3, 0, 14.2457860023);
    coefficientsMatrix.setElement(3, 1, 41.2387462056);
    coefficientsMatrix.setElement(3, 2, 54.2569714896);
    coefficientsMatrix.setElement(3, 3, 120.35691303);

    b = new IVector(4);
    b.setElement(0, 1043.5055445385);
    b.setElement(1, 2679.66909632333);
    b.setElement(2, 1580.70272345054);
    b.setElement(3, 3245.23357066938);

    les = new LinearEquationSystems();

  }

  @Test
  public void testCroutSolverIMatrixIVector() {

    SolverType solverType = Solver.getSolverType(1);
    les.setSolverType(solverType);
    les.setAMatrix(coefficientsMatrix);
    les.setBVector(b);
    les.solveEquations();
    x = les.getXVector();

    double toll = 0.000000001;

    assertEquals(2.5169878264, x.getElement(0), toll);
    assertEquals(23.564181350800, x.getElement(1), toll);
    assertEquals(41.2356800126, x.getElement(2), toll);
    assertEquals(0.0024650986, x.getElement(3), toll);

    numericalB = coefficientsMatrix.mul(x);

    assertEquals(b.getElement(0), numericalB.getElement(0), toll);
    assertEquals(b.getElement(1), numericalB.getElement(1), toll);
    assertEquals(b.getElement(2), numericalB.getElement(2), toll);
    assertEquals(b.getElement(3), numericalB.getElement(3), toll);

  }

}
