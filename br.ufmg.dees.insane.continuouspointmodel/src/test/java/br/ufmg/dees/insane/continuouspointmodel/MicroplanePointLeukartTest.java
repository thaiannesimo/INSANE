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

import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import junit.framework.TestCase;

/**
 * A test of class MicroplanePointLeukartTest.
 * 
 * @author Anderson Renato Vobornik Wolenski
 * @since 31/08/2012
 * @version 26/11/2012, last modified November 2012
 */
public class MicroplanePointLeukartTest extends TestCase {

  private MicroplanePointLeukart micPointLeukart;
  private IVector v2;
  private IVector v3;
  private Tensor t4;

  /** {@inheritDoc} */
  @Override
  protected void setUp() throws Exception {

    micPointLeukart = new MicroplanePointLeukart();

    t4 = new Tensor(4);
    t4.setZero();
    t4.setValue(1, 1, 1, 1, (1.0 / 9.0));
    t4.setValue(2, 2, 1, 1, (1.0 / 9.0));
    t4.setValue(3, 3, 1, 1, (1.0 / 9.0));
    t4.setValue(1, 1, 2, 2, (1.0 / 9.0));
    t4.setValue(2, 2, 2, 2, (1.0 / 9.0));
    t4.setValue(3, 3, 2, 2, (1.0 / 9.0));
    t4.setValue(1, 1, 3, 3, (1.0 / 9.0));
    t4.setValue(2, 2, 3, 3, (1.0 / 9.0));
    t4.setValue(3, 3, 3, 3, (1.0 / 9.0));

    v2 = new IVector(3);
    v2.setElement(0, 0.187592474085);
    v2.setElement(1, 0.000000000000);
    v2.setElement(2, 0.982246946377);

    v3 = new IVector(3);
    v3.setElement(0, 1);
    v3.setElement(1, 1);
    v3.setElement(2, 1);
  }

  /**
   * Test getNumberOfInternalVariables.
   */
  public void testGetNumberOfInternalVariables() {
    assertEquals("error", 4, micPointLeukart.getNumberOfInternalVariables(), 0);
  }

  /**
   * Test getNumberOfDualInternalVariables.
   */
  public void testGetNumberOfDualInternalVariables() {
    assertEquals("error", 4, micPointLeukart.getNumberOfDualInternalVariables(), 0);
  }

  /**
   * Test getDevInternalVariableOperator.
   */
  public void testGetDevInternalVariableOperator() {
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          if (i == 1 & j == 1 & k == 1) {
            assertEquals("error", 0.125061649389, micPointLeukart.getDevInternalVariableOperator(v2).getValue(i, j, k),
                0.000000000001);
          } else if (i == 3 & j == 3 & k == 3) {
            assertEquals("error", 0.654831297584, micPointLeukart.getDevInternalVariableOperator(v2).getValue(i, j, k),
                0.000000000001);
          } else if (i == 2 & j == 2 & k == 3) {
            assertEquals("error", 0.4911234731885, micPointLeukart.getDevInternalVariableOperator(v2).getValue(i, j, k),
                0.000000000001);
          }
          if (i == j & j == k & i == k) {
            assertEquals("error", 2.0 / 3.0, micPointLeukart.getDevInternalVariableOperator(v3).getValue(i, j, k), 0.0);
          } else if (i != j && j == k) {
            assertEquals("error", -1.0 / 3.0, micPointLeukart.getDevInternalVariableOperator(v3).getValue(i, j, k),
                0.0);
          } else if (i == j & i != k | i == k & i != j) {
            assertEquals("error", 0.5, micPointLeukart.getDevInternalVariableOperator(v3).getValue(i, j, k), 0.0);
          } else {
            assertEquals("error", 0.0, micPointLeukart.getDevInternalVariableOperator(v3).getValue(i, j, k), 0.0);
          }
        }
      }
    }
  }

  /**
   * Test getDevTransposeInternalVariableOperator.
   */
  public void testGetDevTransposeInternalVariableOperator() {
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          if (i == 1 & j == 1 & k == 1) {
            assertEquals("error", 0.125061649389,
                micPointLeukart.getDevTransposeInternalVariableOperator(v2).getValue(i, j, k), 0.000000000001);
          } else if (i == 3 & j == 3 & k == 3) {
            assertEquals("error", 0.654831297584,
                micPointLeukart.getDevTransposeInternalVariableOperator(v2).getValue(i, j, k), 0.000000000001);
          } else if (i == 2 & j == 2 & k == 3) {
            assertEquals("error", 0.4911234731885,
                micPointLeukart.getDevTransposeInternalVariableOperator(v2).getValue(i, j, k), 0.000000000001);
          }
          if (i == j & j == k & i == k) {
            assertEquals("error", 2.0 / 3.0,
                micPointLeukart.getDevTransposeInternalVariableOperator(v3).getValue(i, j, k), 0.0);
          } else if (i != j && j == k) {
            assertEquals("error", -1.0 / 3.0,
                micPointLeukart.getDevTransposeInternalVariableOperator(v3).getValue(i, j, k), 0.0);
          } else if (i == j & i != k | i == k & i != j) {
            assertEquals("error", 0.5, micPointLeukart.getDevTransposeInternalVariableOperator(v3).getValue(i, j, k),
                0.0);
          } else {
            assertEquals("error", 0.0, micPointLeukart.getDevTransposeInternalVariableOperator(v3).getValue(i, j, k),
                0.0);
          }
        }
      }
    }
  }

  /**
   * Test getVolInternalVariableOperator.
   */
  public void testGetVolInternalVariableOperator() {
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        if (i == j) {
          assertEquals("error", 1.0 / 3.0, micPointLeukart.getVolInternalVariableOperator().getValue(i, j), 0.0);
        } else {
          assertEquals("error", 0.0, micPointLeukart.getVolInternalVariableOperator().getValue(i, j), 0.0);
        }
      }
    }
  }

  /**
   * Test getVolFourthOrderInternalVariableOperator.
   */
  public void testGetVolFourthOrderInternalVariableOperator() {
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            if (i == j && k == l) {
              assertEquals("error", 1.0 / 9.0,
                  micPointLeukart.getVolFourthOrderInternalVariableOperator().getValue(i, j, k, l), 0.0);
            } else {
              assertEquals("error", 0.0,
                  micPointLeukart.getVolFourthOrderInternalVariableOperator().getValue(i, j, k, l), 0.0);
            }
          }
        }
      }
    }
  }

}