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

package br.ufmg.dees.insane.util.numericalintegration;

import junit.framework.TestCase;

/**
 * A unit test of the class LogarithmicGaussPoint.
 * 
 * @author Filipe Emanuel 
 * @since June/2011
 */

public class LogarithmicGaussPointTest extends TestCase {

  private LogarithmicGaussPoint gp;
  private double analyticalvalue;
  private double testvalue;

  @Override
  protected void setUp() throws Exception {

    analyticalvalue = 0.18304321793086714; // integration from 0 to 1 of
                                           // ((3*(x*x)*Math.cos(x))/(1+x))
                                           // multiplied by ln(1/x)dx
    gp = new LogarithmicGaussPoint();

  }

  /** 	 */
  public void testWith1Points() {
    testvalue = 0;
    for (int i = 0; i < 1; i++) {
      double zi = gp.getGaussCoords()[0][i];
      double wi = gp.getGaussWeights()[0][i];
      testvalue = testvalue + ((3 * (zi * zi) * Math.cos(zi)) / (1 + zi)) * wi;
    }
    assertEquals("error", analyticalvalue, testvalue, 1e-1);
  }

  /** 	 */
  public void testWith2Points() {
    testvalue = 0;
    for (int i = 0; i < 2; i++) {
      double zi = gp.getGaussCoords()[1][i];
      double wi = gp.getGaussWeights()[1][i];
      testvalue = testvalue + ((3 * (zi * zi) * Math.cos(zi)) / (1 + zi)) * wi;
    }
    assertEquals("error", analyticalvalue, testvalue, 1e-2);
  }

  /** 	 */

  public void testWith3Points() {
    testvalue = 0;
    for (int i = 0; i < 3; i++) {
      double zi = gp.getGaussCoords()[2][i];
      double wi = gp.getGaussWeights()[2][i];
      testvalue = testvalue + ((3 * (zi * zi) * Math.cos(zi)) / (1 + zi)) * wi;
    }
    assertEquals("error", analyticalvalue, testvalue, 1e-4);
  }

  /** 	 */
  public void testWith4Points() {
    testvalue = 0;
    for (int i = 0; i < 4; i++) {
      double zi = gp.getGaussCoords()[3][i];
      double wi = gp.getGaussWeights()[3][i];
      testvalue = testvalue + ((3 * (zi * zi) * Math.cos(zi)) / (1 + zi)) * wi;
    }
    assertEquals("error", analyticalvalue, testvalue, 1e-5);
  }

  /** 	 */
  public void testWith5Points() {
    testvalue = 0;
    for (int i = 0; i < 5; i++) {
      double zi = gp.getGaussCoords()[4][i];
      double wi = gp.getGaussWeights()[4][i];
      testvalue = testvalue + ((3 * (zi * zi) * Math.cos(zi)) / (1 + zi)) * wi;
    }
    assertEquals("error", analyticalvalue, testvalue, 1e-6);
  }

  /** 	 */
  public void testWith6Points() {
    testvalue = 0;
    for (int i = 0; i < 6; i++) {
      double zi = gp.getGaussCoords()[5][i];
      double wi = gp.getGaussWeights()[5][i];
      testvalue = testvalue + ((3 * (zi * zi) * Math.cos(zi)) / (1 + zi)) * wi;
    }
    assertEquals("error", analyticalvalue, testvalue, 1e-9);
  }

  /** 	 */
  public void testWith7Points() {
    testvalue = 0;
    for (int i = 0; i < 7; i++) {
      double zi = gp.getGaussCoords()[6][i];
      double wi = gp.getGaussWeights()[6][i];
      testvalue = testvalue + ((3 * (zi * zi) * Math.cos(zi)) / (1 + zi)) * wi;
    }
    assertEquals("error", analyticalvalue, testvalue, 1e-10);
  }

  /** 	 */
  public void testWith8Points() {
    testvalue = 0;
    for (int i = 0; i < 8; i++) {
      double zi = gp.getGaussCoords()[7][i];
      double wi = gp.getGaussWeights()[7][i];
      testvalue = testvalue + ((3 * (zi * zi) * Math.cos(zi)) / (1 + zi)) * wi;
    }
    assertEquals("error", analyticalvalue, testvalue, 1e-10);
  }

  /** 	 */
  public void testWith9Points() {
    testvalue = 0;
    for (int i = 0; i < 9; i++) {
      double zi = gp.getGaussCoords()[8][i];
      double wi = gp.getGaussWeights()[8][i];
      testvalue = testvalue + ((3 * (zi * zi) * Math.cos(zi)) / (1 + zi)) * wi;
    }
    assertEquals("error", analyticalvalue, testvalue, 1e-10);
  }

  /** 	 */
  public void testWith10Points() {
    testvalue = 0;
    for (int i = 0; i < 10; i++) {
      double zi = gp.getGaussCoords()[9][i];
      double wi = gp.getGaussWeights()[9][i];
      testvalue = testvalue + ((3 * (zi * zi) * Math.cos(zi)) / (1 + zi)) * wi;
    }
    assertEquals("error", analyticalvalue, testvalue, 1e-10);
  }

  /** 	 */
  public void testWith11Points() {
    testvalue = 0;
    for (int i = 0; i < 11; i++) {
      double zi = gp.getGaussCoords()[10][i];
      double wi = gp.getGaussWeights()[10][i];
      testvalue = testvalue + ((3 * (zi * zi) * Math.cos(zi)) / (1 + zi)) * wi;
    }
    assertEquals("error", analyticalvalue, testvalue, 1e-10);
  }

  /** 	 */
  public void testWith12Points() {
    testvalue = 0;
    for (int i = 0; i < 12; i++) {
      double zi = gp.getGaussCoords()[11][i];
      double wi = gp.getGaussWeights()[11][i];
      testvalue = testvalue + ((3 * (zi * zi) * Math.cos(zi)) / (1 + zi)) * wi;
    }
    assertEquals("error", analyticalvalue, testvalue, 1e-10);
  }
}
