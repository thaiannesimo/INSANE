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

package br.ufmg.dees.insane.model.femmodel.shape;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import junit.framework.TestCase;

/**
 * A class representing HermiteL2Test.
 * 
 * @author Marcos Fonseca
 * @since 16/01/2006
 */
public class HermiteL2Test extends TestCase {

  private HermiteL2 hl2;
  private double[] a;

  /** {@inheritDoc} */
  @Override
  protected void setUp() throws Exception {
    hl2 = new HermiteL2();
    a = new double[1];
    a[0] = -1;
  }

  /**
   * testGetShapeFunction.
   */
  public void testGetShapeFunction() {
    IVector resp = new IVector(6);
    resp.setElement(0, 1);
    resp.setElement(1, 1);
    resp.setElement(2, 0);
    resp.setElement(3, 0);
    resp.setElement(4, 0);
    resp.setElement(5, 0);
    for (int i = 0; i < 6; i++) {
      assertEquals("error", resp.getElement(i), hl2.getShapeFunction(a, null).getElement(i), 0.0001);
    }
  }

  /**
   * testGetDerivedShapeFunction.
   */
  public void testGetDerivedShapeFunction() {
    IMatrix resp = new IMatrix(1, 6);
    resp.setElement(0, 0, -.5);
    resp.setElement(0, 1, 0);
    resp.setElement(0, 2, 1);
    resp.setElement(0, 3, .5);
    resp.setElement(0, 4, 0);
    resp.setElement(0, 5, 0);
    for (int i = 0; i < 6; i++) {
      assertEquals("error", resp.getElement(0, i), hl2.getDerivedShapeFunction(a, null).getElement(0, i), 0.0001);
    }
  }

  /**
   * testGetSecondDerivedShapeFunction.
   */
  public void testGetSecondDerivedShapeFunction() {
    IMatrix resp = new IMatrix(1, 6);
    resp.setElement(0, 0, 0);
    resp.setElement(0, 1, -1.5);
    resp.setElement(0, 2, -2);
    resp.setElement(0, 3, 0);
    resp.setElement(0, 4, 1.5);
    resp.setElement(0, 5, -1);
    for (int i = 0; i < 6; i++) {
      assertEquals("error", resp.getElement(0, i), hl2.getSecondDerivedShapeFunction(a, null).getElement(0, i), 0.0001);
    }
  }
}
