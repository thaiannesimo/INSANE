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

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A JUnit test for the metods of the class Polynomial2D.
 * 
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class Polynomial2DTest {
  
  //Setting the point
  private IPoint3d point = new IPoint3d(2.0, 3.0);
  
  //The order
  private int order = 3;

  /**
   * @throws java.lang.Exception
   */
  @Before
  public void setUp() throws Exception {
   
  }

  /**
   * Test method for {@link br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.Polynomial2D#getBasisFunctions(br.ufmg.dees.insane.util.geometry.IPoint3d)}.
   */
  @Test
  public void testGetBasisFunctions() {
    
    Polynomial2D basisFunctions = new Polynomial2D();
    basisFunctions.setOrder(this.order);
    
    IVector functions = basisFunctions.getBasisFunctions(this.point);
    
    System.out.println("----------------------------------------");
    System.out.println("Testing the method getBasisFunctions of the class Polynomial2D");
    
    System.out.println("Basis functions: \n" + functions.toString());
    System.out.println("Number of basis functions: " + basisFunctions.getnBasisFunctions());
    
    System.out.println("----------------------------------------");
    
    assertEquals(1.0, functions.getElement(0), 0.0);
    assertEquals(2.0, functions.getElement(1), 0.0);
    assertEquals(4.0, functions.getElement(2), 0.0);
    assertEquals(8.0, functions.getElement(3), 0.0);
    assertEquals(3.0, functions.getElement(4), 0.0);
    assertEquals(6.0, functions.getElement(5), 0.0);
    assertEquals(12.0, functions.getElement(6), 0.0);
    assertEquals(9.0, functions.getElement(7), 0.0);
    assertEquals(18.0, functions.getElement(8), 0.0);
    assertEquals(27.0, functions.getElement(9), 0.0);
    
    assertEquals(10, basisFunctions.getnBasisFunctions());
    
    
  }

  /**
   * Test method for {@link br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.Polynomial2D#getDerivedBasisFunctions(br.ufmg.dees.insane.util.geometry.IPoint3d)}.
   */
  @Test
  public void testGetDerivedBasisFunctions() {
    
    Polynomial2D basisFunctions = new Polynomial2D();
    basisFunctions.setOrder(this.order);
    
    IMatrix functionsDer = basisFunctions.getDerivedBasisFunctions(this.point);
    
    System.out.println("----------------------------------------");
    System.out.println("Testing the method getDerivedBasisFunctions of the class Polynomial2D");
    
    System.out.println("Derived Basis functions: \n" + functionsDer.toString());
    System.out.println("Number of basis functions: " + basisFunctions.getnBasisFunctions());
    
    System.out.println("----------------------------------------");
    
    //First column - df/dx
    assertEquals(0.0, functionsDer.getElement(0, 0), 0.0);
    assertEquals(1.0, functionsDer.getElement(1, 0), 0.0);
    assertEquals(4.0, functionsDer.getElement(2, 0), 0.0);
    assertEquals(12.0, functionsDer.getElement(3, 0), 0.0);
    assertEquals(0.0, functionsDer.getElement(4, 0), 0.0);
    assertEquals(3.0, functionsDer.getElement(5, 0), 0.0);
    assertEquals(12.0, functionsDer.getElement(6, 0), 0.0);
    assertEquals(0.0, functionsDer.getElement(7, 0), 0.0);
    assertEquals(9.0, functionsDer.getElement(8, 0), 0.0);
    assertEquals(0.0, functionsDer.getElement(9, 0), 0.0);
    
    //Second column - df/dy
    assertEquals(0.0, functionsDer.getElement(0, 1), 0.0);
    assertEquals(0.0, functionsDer.getElement(1, 1), 0.0);
    assertEquals(0.0, functionsDer.getElement(2, 1), 0.0);
    assertEquals(0.0, functionsDer.getElement(3, 1), 0.0);
    assertEquals(1.0, functionsDer.getElement(4, 1), 0.0);
    assertEquals(2.0, functionsDer.getElement(5, 1), 0.0);
    assertEquals(4.0, functionsDer.getElement(6, 1), 0.0);
    assertEquals(6.0, functionsDer.getElement(7, 1), 0.0);
    assertEquals(12.0, functionsDer.getElement(8, 1), 0.0);
    assertEquals(27.0, functionsDer.getElement(9, 1), 0.0);
    
  }

  /**
   * Test method for {@link br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.Polynomial2D#computeNumberOfBasisFunctions(int)}.
   */
  @Test
  public void testComputeNumberOfBasisFunctions() {
    
    Polynomial2D basisFunctions = new Polynomial2D();
    basisFunctions.setOrder(this.order);
    
    System.out.println("----------------------------------------");
    System.out.println("Testing the method computeNumberOfBasisFunctions of the class Polynomial2D");
    
    System.out.println("Order: " + basisFunctions.getOrder());
    System.out.println("Number of basis functions: " + basisFunctions.getnBasisFunctions());
    
    System.out.println("----------------------------------------");
    
    assertEquals(10, basisFunctions.getnBasisFunctions());
    
  }

  /**
   * Test method for {@link br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.Polynomial2D#computePolynomialOrder(int)}.
   */
  @Test
  public void testComputePolynomialOrder() {
    
    Polynomial2D basisFunctions = new Polynomial2D();
    
    System.out.println("----------------------------------------");
    System.out.println("Testing the method computeNumberOfBasisFunctions of the class Polynomial2D");
    
    //Testing bf = 1
    basisFunctions.setnBasisFunctions(1);
    assertEquals(0, basisFunctions.getOrder());
    
    System.out.println("Order: " + basisFunctions.getOrder());
    System.out.println("Number of basis functions: " + basisFunctions.getnBasisFunctions());
    
    //Testing bf = 3
    basisFunctions.setnBasisFunctions(3);
    assertEquals(1, basisFunctions.getOrder());
    
    System.out.println("Order: " + basisFunctions.getOrder());
    System.out.println("Number of basis functions: " + basisFunctions.getnBasisFunctions());
    
    //Testing bf = 6
    basisFunctions.setnBasisFunctions(6);
    assertEquals(2, basisFunctions.getOrder());
    
    System.out.println("Order: " + basisFunctions.getOrder());
    System.out.println("Number of basis functions: " + basisFunctions.getnBasisFunctions());
      
    System.out.println("----------------------------------------");
    
  }

}
