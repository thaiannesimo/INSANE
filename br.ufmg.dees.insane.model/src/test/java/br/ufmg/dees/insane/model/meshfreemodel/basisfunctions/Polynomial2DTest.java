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
 * A JUnit test for the metods of the class Polynomial2D.
 * 
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class Polynomial2DTest {
  
  //Setting the point
  private IPoint3d point;
  
  //The order
  private int order;
  
  private final double toll = 1.0E-14;

  @Before
  public void setUp() throws Exception {
    this.point = new IPoint3d(2.0, 3.0);
    this.order = 3;
  }

  @Test
  public void testGetBasisFunctions() {
    
    Polynomial2D basisFunctions = new Polynomial2D();
    basisFunctions.setOrder(this.order);
    IVector functions = basisFunctions.getBasisFunctions(this.point);

    assertEquals(1.0, functions.getElement(0), toll);
    assertEquals(2.0, functions.getElement(1), toll);
    assertEquals(4.0, functions.getElement(2), toll);
    assertEquals(8.0, functions.getElement(3), toll);
    assertEquals(3.0, functions.getElement(4), toll);
    assertEquals(6.0, functions.getElement(5), toll);
    assertEquals(12.0, functions.getElement(6), toll);
    assertEquals(9.0, functions.getElement(7), toll);
    assertEquals(18.0, functions.getElement(8), toll);
    assertEquals(27.0, functions.getElement(9), toll);
    
    assertEquals(10, basisFunctions.getnBasisFunctions());   
  }

  @Test
  public void testGetDerivedBasisFunctions() {
    
    
    
    Polynomial2D basisFunctions = new Polynomial2D();
    basisFunctions.setOrder(this.order);
    IMatrix functionsDer = basisFunctions.getDerivedBasisFunctions(this.point);
    
    
    //First column - df/dx
    assertEquals(0.0, functionsDer.getElement(0, 0), toll);
    assertEquals(1.0, functionsDer.getElement(1, 0), toll);
    assertEquals(4.0, functionsDer.getElement(2, 0), toll);
    assertEquals(12.0, functionsDer.getElement(3, 0), toll);
    assertEquals(0.0, functionsDer.getElement(4, 0), toll);
    assertEquals(3.0, functionsDer.getElement(5, 0), toll);
    assertEquals(12.0, functionsDer.getElement(6, 0), toll);
    assertEquals(0.0, functionsDer.getElement(7, 0), toll);
    assertEquals(9.0, functionsDer.getElement(8, 0), toll);
    assertEquals(0.0, functionsDer.getElement(9, 0), toll);
    
    //Second column - df/dy
    assertEquals(0.0, functionsDer.getElement(0, 1), toll);
    assertEquals(0.0, functionsDer.getElement(1, 1), toll);
    assertEquals(0.0, functionsDer.getElement(2, 1), toll);
    assertEquals(0.0, functionsDer.getElement(3, 1), toll);
    assertEquals(1.0, functionsDer.getElement(4, 1), toll);
    assertEquals(2.0, functionsDer.getElement(5, 1), toll);
    assertEquals(4.0, functionsDer.getElement(6, 1), toll);
    assertEquals(6.0, functionsDer.getElement(7, 1), toll);
    assertEquals(12.0, functionsDer.getElement(8, 1), toll);
    assertEquals(27.0, functionsDer.getElement(9, 1), toll); 
    
    basisFunctions.setnBasisFunctions(6);
    functionsDer = basisFunctions.getDerivedBasisFunctions(this.point);
    
    assertEquals(0.0, functionsDer.getElement(0, 0), toll);
    assertEquals(1.0, functionsDer.getElement(1, 0), toll);
    assertEquals(4.0, functionsDer.getElement(2, 0), toll);
    assertEquals(0.0, functionsDer.getElement(3, 0), toll);
    assertEquals(3.0, functionsDer.getElement(4, 0), toll);
    assertEquals(0.0, functionsDer.getElement(5, 0), toll);
    
    assertEquals(0.0, functionsDer.getElement(0, 1), toll);
    assertEquals(0.0, functionsDer.getElement(1, 1), toll);
    assertEquals(0.0, functionsDer.getElement(2, 1), toll);
    assertEquals(1.0, functionsDer.getElement(3, 1), toll);
    assertEquals(2.0, functionsDer.getElement(4, 1), toll);
    assertEquals(6.0, functionsDer.getElement(5, 1), toll);
    
  }

  @Test
  public void testComputeNumberOfBasisFunctions() {
    
    Polynomial2D basisFunctions = new Polynomial2D();
    basisFunctions.setOrder(this.order);
    
    assertEquals(10, basisFunctions.getnBasisFunctions());  
  }

  @Test
  public void testComputePolynomialOrder() {
    
    Polynomial2D basisFunctions = new Polynomial2D();
    
    //Testing bf = 1
    basisFunctions.setnBasisFunctions(1);
    assertEquals(0, basisFunctions.getOrder());
    
    //Testing bf = 3
    basisFunctions.setnBasisFunctions(3);
    assertEquals(1, basisFunctions.getOrder());
    
    //Testing bf = 6
    basisFunctions.setnBasisFunctions(6);
    assertEquals(2, basisFunctions.getOrder());
  }

}
