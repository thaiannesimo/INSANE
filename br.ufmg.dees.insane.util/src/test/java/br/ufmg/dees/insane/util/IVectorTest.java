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

package br.ufmg.dees.insane.util;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import junit.framework.TestCase;

/**
 * 
 * @author Roque Pitangueira
 *
 */
public class IVectorTest extends TestCase {

<<<<<<< HEAD
=======
  /** {@inheritDoc} */
>>>>>>> refs/heads/style
  @Override
  protected void setUp() throws Exception {
    super.setUp();
  }

  /**
   * Test method for 'br.ufmg.dees.insane.util.IVector.mul(IMatrix, IVector)'.
   */
  public void testMul() {
    IMatrix a = new IMatrix(3, 3);
    a.setZero();
    a.setElement(0, 0, .6);
    a.setElement(0, 1, .8);
    a.setElement(1, 1, .6);
    a.setElement(1, 0, -.8);
    a.setElement(2, 2, 1.0);
    IVector b = new IVector(3);
    b.zero();
    b.setElement(0, 7);
    b.setElement(1, -5);
    IVector resp = new IVector(3);
    resp.zero();
    resp.mul(a, b);
    assertEquals("error", 0.2, resp.getElement(0), 0.00000000000001);
    assertEquals("error", -8.6, resp.getElement(1), 0.00000000000001);
    assertEquals("error", 0.0, resp.getElement(2), 0.0);
  }

}
