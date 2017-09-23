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

package br.ufmg.dees.insane.model.meshfreemodel.basisfunctions;

import static org.junit.Assert.assertEquals;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import org.junit.Before;
import org.junit.Test;

/**
 * A JUnit test for the metods of the class Polynomial3D.
 * 
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class Polynomial3DTest {

  private IPoint3d point;
  
  private int order;

  @Before
  public void setUp() throws Exception {
    this.point = new IPoint3d(5.0, 2.0, 3.0);
    this.order = 2;
  }

  @Test
  public void testGetBasisFunctions() {
    Polynomial3D basisFunctions = new Polynomial3D();
    basisFunctions.setOrder(this.order);
    IVector functions = basisFunctions.getBasisFunctions(this.point);
    
    assertEquals(1.0, functions.getElement(0), 0.0);
    assertEquals(5.0, functions.getElement(1), 0.0);
    assertEquals(25.0, functions.getElement(2), 0.0);
    assertEquals(2.0, functions.getElement(3), 0.0);
    assertEquals(10.0, functions.getElement(4), 0.0);
    assertEquals(4.0, functions.getElement(5), 0.0);
    assertEquals(3.0, functions.getElement(6), 0.0);
    assertEquals(15.0, functions.getElement(7), 0.0);
    assertEquals(6.0, functions.getElement(8), 0.0);
    assertEquals(9.0, functions.getElement(9), 0.0);
  }

  @Test
  public void testGetDerivedBasisFunctions() {
    Polynomial3D basisFunctions = new Polynomial3D();
    basisFunctions.setOrder(this.order);
    IMatrix functions = basisFunctions.getDerivedBasisFunctions(this.point);

    //First column
    assertEquals(0.0, functions.getElement(0, 0), 0.0);
    assertEquals(1.0, functions.getElement(1, 0), 0.0);
    assertEquals(10.0, functions.getElement(2, 0), 0.0);
    assertEquals(0.0, functions.getElement(3, 0), 0.0);
    assertEquals(2.0, functions.getElement(4, 0), 0.0);
    assertEquals(0.0, functions.getElement(5, 0), 0.0);
    assertEquals(0.0, functions.getElement(6, 0), 0.0);
    assertEquals(3.0, functions.getElement(7, 0), 0.0);
    assertEquals(0.0, functions.getElement(8, 0), 0.0);
    assertEquals(0.0, functions.getElement(9, 0), 0.0);
    
    //Second column
    assertEquals(0.0, functions.getElement(0, 1), 0.0);
    assertEquals(0.0, functions.getElement(1, 1), 0.0);
    assertEquals(0.0, functions.getElement(2, 1), 0.0);
    assertEquals(1.0, functions.getElement(3, 1), 0.0);
    assertEquals(5.0, functions.getElement(4, 1), 0.0);
    assertEquals(4.0, functions.getElement(5, 1), 0.0);
    assertEquals(0.0, functions.getElement(6, 1), 0.0);
    assertEquals(0.0, functions.getElement(7, 1), 0.0);
    assertEquals(3.0, functions.getElement(8, 1), 0.0);
    assertEquals(0.0, functions.getElement(9, 1), 0.0);
    
    //Third column
    assertEquals(0.0, functions.getElement(0, 2), 0.0);
    assertEquals(0.0, functions.getElement(1, 2), 0.0);
    assertEquals(0.0, functions.getElement(2, 2), 0.0);
    assertEquals(0.0, functions.getElement(3, 2), 0.0);
    assertEquals(0.0, functions.getElement(4, 2), 0.0);
    assertEquals(0.0, functions.getElement(5, 2), 0.0);
    assertEquals(1.0, functions.getElement(6, 2), 0.0);
    assertEquals(5.0, functions.getElement(7, 2), 0.0);
    assertEquals(2.0, functions.getElement(8, 2), 0.0);
    assertEquals(6.0, functions.getElement(9, 2), 0.0);   
  }

  @Test
  public void testComputeNumberOfBasisFunctions() {
    Polynomial3D basisFunctions = new Polynomial3D();
    basisFunctions.setOrder(this.order);
    
    assertEquals(10, basisFunctions.getnBasisFunctions());
  }

  @Test
  public void testComputePolynomialOrder() {
    Polynomial3D basisFunctions = new Polynomial3D();
    basisFunctions.setnBasisFunctions(4);
    
    assertEquals(1, basisFunctions.getOrder());  
  }

}
