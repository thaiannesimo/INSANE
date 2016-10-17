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
 * A test of class MZC.
 * 
 * @author Samir
 * @since 16/10/2006
 */
public class MZCTest extends TestCase {

  private MZC shp;
  private IMatrix d;
  private IMatrix d2;
  private IVector n;
  private IMatrix c;
  private double[] g;

  /** {@inheritDoc} */
  @Override
  protected void setUp() throws Exception {
    shp = new MZC();

    d = new IMatrix(2, 4);
    d.setZero();
    d.setElement(0, 0, -0.25);
    d.setElement(0, 1, 0.25);
    d.setElement(0, 2, 0.25);
    d.setElement(0, 3, -0.25);
    d.setElement(1, 0, -0.25);
    d.setElement(1, 1, -0.25);
    d.setElement(1, 2, 0.25);
    d.setElement(1, 3, 0.25);

    d2 = new IMatrix(3, 12);
    d2.setZero();
    d2.setElement(0, 1, 0.1);
    d2.setElement(0, 4, -0.1);
    d2.setElement(0, 7, -0.1);
    d2.setElement(0, 10, 0.1);
    d2.setElement(1, 2, 0.1);
    d2.setElement(1, 5, 0.1);
    d2.setElement(1, 8, -0.1);
    d2.setElement(1, 11, -0.1);
    d2.setElement(2, 0, -0.08);
    d2.setElement(2, 1, -0.05);
    d2.setElement(2, 2, -0.05);
    d2.setElement(2, 3, 0.08);
    d2.setElement(2, 4, -0.05);
    d2.setElement(2, 5, 0.05);
    d2.setElement(2, 6, -0.08);
    d2.setElement(2, 7, 0.05);
    d2.setElement(2, 8, 0.05);
    d2.setElement(2, 9, 0.08);
    d2.setElement(2, 10, 0.05);
    d2.setElement(2, 11, -0.05);

    n = new IVector(12);
    n.setElement(0, 0.25);
    n.setElement(1, 0.3125);
    n.setElement(2, 0.3125);
    n.setElement(3, 0.25);
    n.setElement(4, -0.3125);
    n.setElement(5, 0.3125);
    n.setElement(6, 0.25);
    n.setElement(7, -0.3125);
    n.setElement(8, -0.3125);
    n.setElement(9, 0.25);
    n.setElement(10, 0.3125);
    n.setElement(11, -0.3125);

    c = new IMatrix(4, 2);
    c.setZero();
    c.setElement(0, 0, 0);
    c.setElement(1, 0, 5);
    c.setElement(2, 0, 5);
    c.setElement(3, 0, 0);
    c.setElement(0, 1, 0);
    c.setElement(1, 1, 0);
    c.setElement(2, 1, 5);
    c.setElement(3, 1, 5);

    g = new double[2];
    g[0] = 0;
    g[1] = 0;

  }

  /**
   * testGetShapeFunction.
   */
  public void testGetShapeFunction() {
    for (int i = 0; i < 12; i++) {
      assertEquals("error", n.getElement(i), shp.getShapeFunction(g, c).getElement(i), 0.001);
    }
  }

  /**
   * testGetDerivedShapeFunction.
   */
  public void testGetDerivedShapeFunction() {
    for (int i = 0; i < 2; i++) {
      for (int j = 0; j < 4; j++) {
        assertEquals("error", d.getElement(i, j), shp.getDerivedShapeFunction(g, c).getElement(i, j), 0.001);
      }
    }
  }

  /**
   * testGetSecondDerivedShapeFunction.
   */
  public void testGetSecondDerivedShapeFunction() {
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 12; j++) {
        assertEquals("error", d2.getElement(i, j), shp.getSecondDerivedShapeFunction(g, c).getElement(i, j), 0.001);
      }
    }
  }

  /**
   * testGetNaturalNodalCoords.
   */
  public void testGetNaturalNodalCoords() {
    IMatrix natCoords = new IMatrix(2, 4);

    natCoords.setElement(0, 0, -1);
    natCoords.setElement(1, 0, -1);
    natCoords.setElement(0, 1, 1);
    natCoords.setElement(1, 1, -1);
    natCoords.setElement(0, 2, 1);
    natCoords.setElement(1, 2, 1);
    natCoords.setElement(0, 3, -1);
    natCoords.setElement(1, 3, 1);

    assertEquals(natCoords, shp.getNaturalNodalCoords());
  }
}
