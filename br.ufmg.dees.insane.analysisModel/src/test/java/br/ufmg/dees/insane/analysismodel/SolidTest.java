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

import br.ufmg.dees.insane.util.linearalgebra.IVector;

import junit.framework.TestCase;

/**
 * Test class for PlaneStress.
 * 
 * @author Jamile Fuina
 * @since 02/05/08
 */
public class SolidTest extends TestCase {

  private Solid solid;

  /**
   * Class under test for IVector getPrincipalDualInternalVariables(IVector s).
   */
  public void testGetPrincipalDualInternalVariables() {
    solid = new Solid();
    IVector s = new IVector(6);
    s.setElement(0, 7.0);
    s.setElement(1, 4.2);
    s.setElement(2, 3.0);
    s.setElement(3, 1.4);
    s.setElement(4, 2.3);
    s.setElement(5, -2.8);
    IVector result = solid.getPrincipalDualInternalVariables(s);

    assertEquals("error", 8.0536, result.getElement(0), 0.0001);
    assertEquals("error", 6.3951, result.getElement(1), 0.0001);
    assertEquals("error", -0.2487, result.getElement(2), 0.0001);
  }

}
