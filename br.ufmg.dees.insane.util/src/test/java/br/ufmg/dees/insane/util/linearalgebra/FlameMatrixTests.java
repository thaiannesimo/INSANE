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

import org.junit.Before;
import org.junit.Test;

/**
 * FlameMatrix tests.
 * @author Ramon
 *
 */
public class FlameMatrixTests {

  private IMatrix m1;
  private IMatrix m2;
  private FlameMatrix f1;
  private FlameMatrix f2;
  private double tol = 0.000000000001;

  /**
   * setUp.
   * @throws java.lang.Exception e
   */
  @Before
  public void setUp() throws Exception {

    this.m1 = new IMatrix(2, 2);
    this.m1.setElement(0, 0, 11);
    this.m1.setElement(0, 1, 12);
    this.m1.setElement(1, 0, 21);
    this.m1.setElement(1, 1, 22);

    this.m2 = new IMatrix(3, 3);
    this.m2.setElement(0, 0, 11);
    this.m2.setElement(0, 1, 12);
    this.m2.setElement(0, 2, 13);

    this.m2.setElement(1, 0, 21);
    this.m2.setElement(1, 1, 22);
    this.m2.setElement(1, 2, 23);

    this.m2.setElement(2, 0, 31);
    this.m2.setElement(2, 1, 32);
    this.m2.setElement(2, 2, 33);
    
  }

  /**
   * Test method for {@link br.ufmg.dees.insane.util.linearalgebra.FlameMatrix#trim()}.
   */
  @Test
  public void testTrim() {

    System.out.println("-------------------------------------------------");
    System.out.println("m2: Testing the trim() method: ");
    System.out.println(this.m2);
    System.out.println("trimmed");
    IMatrix t1 = new IMatrix(m2);
    t1.trim(2,2);
    System.out.println(t1);
    
    assertEquals(11, t1.getElement(0, 0), tol);
    assertEquals(12, t1.getElement(0, 1), tol);
    assertEquals(21, t1.getElement(1, 0), tol);
    assertEquals(22, t1.getElement(1, 1), tol);
    
    System.out.println("-------------------------------------------------");
    System.out.println("f1: Testing the FlameMatrix:trim() method (3,3) -> (2,2): ");
    System.out.println(this.m2);
    System.out.println("trimmed");
    f1 = new FlameMatrix(m2);
    f1.trim(2,2);
    System.out.println(f1);
    
    assertEquals(11, f1.getElement(0, 0), tol);
    assertEquals(12, f1.getElement(0, 1), tol);
    assertEquals(21, f1.getElement(1, 0), tol);
    assertEquals(22, f1.getElement(1, 1), tol);
    
    System.out.println("-------------------------------------------------");
    System.out.println("f1: Testing the FlameMatrix:trim() method (3,3) -> (3,3): ");
    System.out.println(this.m2);
    System.out.println("trimmed");
    f1 = new FlameMatrix(m2);
    f1.trim(3,3);
    System.out.println(f1);
    
    assertEquals(f1.getElement(0, 0), 11, tol);
    assertEquals(f1.getElement(0, 1), 12, tol);
    assertEquals(f1.getElement(0, 2), 13, tol);
    
    assertEquals(f1.getElement(1, 0), 21, tol);
    assertEquals(f1.getElement(1, 1), 22, tol);
    assertEquals(f1.getElement(1, 2), 23, tol);
    
    assertEquals(f1.getElement(2, 0), 31, tol); 
    assertEquals(f1.getElement(2, 1), 32, tol);
    assertEquals(f1.getElement(2, 2), 33, tol);
  }

  /**
   * Test method for {@link br.ufmg.dees.insane.util.linearalgebra.FlameMatrix#FlameMatrix()}.
   */
  @Test
  public void testConstructors() {

    System.out.println("-------------------------------------------------");
    System.out.println("s1: Testing the constructor FlameMatrix(IMatrix): ");
    System.out.println(this.m1);
    System.out.println("new");
    f1 = new FlameMatrix(m1);
    System.out.println(this.f1);
    
    assertEquals(m1.getElement(0, 0), f1.getElement(0, 0), tol);
    assertEquals(m1.getElement(0, 1), f1.getElement(0, 1), tol);
    assertEquals(m1.getElement(1, 0), f1.getElement(1, 0), tol);
    assertEquals(m1.getElement(1, 1), f1.getElement(1, 1), tol);
    
    System.out.println("-------------------------------------------------");
    System.out.println("s1: Testing the constructor FlameMatrix(FlameMatrix): ");
    System.out.println(f1);
    System.out.println("new");
    f2 = new FlameMatrix(f1);
    System.out.println(f2);
    
    assertEquals(f2.getElement(0, 0), f1.getElement(0, 0), tol);
    assertEquals(f2.getElement(0, 1), f1.getElement(0, 1), tol);
    assertEquals(f2.getElement(1, 0), f1.getElement(1, 0), tol);
    assertEquals(f2.getElement(1, 1), f1.getElement(1, 1), tol);
  }
  
  /**
   * Test method for {@link br.ufmg.dees.insane.util.linearalgebra.FlameMatrix#SetSize()}.
   */
  @Test
  public void testSetSize() {

    System.out.println("-------------------------------------------------");
    System.out.println("Testing SetSize() (2,2) -> (3,3): ");
    f1 = new FlameMatrix(m1);
    System.out.println("f1 before");
    System.out.println(f1);
    
    f1.setSize(3,3);
    System.out.println("f1 after");
    System.out.println(f1);
    
    assertEquals(f1.getElement(0, 0), 11, tol);
    assertEquals(f1.getElement(0, 1), 12, tol);
    assertEquals(f1.getElement(0, 2), 0, tol);
    
    assertEquals(f1.getElement(1, 0), 21, tol);
    assertEquals(f1.getElement(1, 1), 22, tol);
    assertEquals(f1.getElement(1, 2), 0, tol);
    
    assertEquals(f1.getElement(2, 0), 0, tol); 
    assertEquals(f1.getElement(2, 1), 0, tol);
    assertEquals(f1.getElement(2, 2), 0, tol);
    
    System.out.println("-------------------------------------------------");
    System.out.println("Testing SetSize() (3,3) -> (2,2): ");
    
    f2 = new FlameMatrix(m2);
    System.out.println("f2 before");
    System.out.println(f2);
    
    f2.setSize(2, 2);
    System.out.println("f2 after");
    System.out.println(f2);
    
    assertEquals(f2.getElement(0, 0), 11, tol);
    assertEquals(f2.getElement(0, 1), 12, tol);
    assertEquals(f2.getElement(1, 0), 21, tol);
    assertEquals(f2.getElement(1, 1), 22, tol);
    
    System.out.println("-------------------------------------------------");
    System.out.println("Testing SetSize() (3,3) -> (2,3): ");
    f2 = new FlameMatrix(m2);
    System.out.println("f2 before");
    System.out.println(f2);
    
    f2.setSize(2, 3);
    System.out.println("f2 after");
    System.out.println(f2);

    assertEquals(f2.getElement(0, 0), 11, tol);
    assertEquals(f2.getElement(0, 1), 12, tol);
    assertEquals(f2.getElement(0, 2), 13, tol);
    
    assertEquals(f2.getElement(1, 0), 21, tol);
    assertEquals(f2.getElement(1, 1), 22, tol);
    assertEquals(f2.getElement(1, 2), 23, tol);

    System.out.println("-------------------------------------------------");
    System.out.println("Testing SetSize() (3,3) -> (3,2): ");
    f2 = new FlameMatrix(m2);
    System.out.println("f2 before");
    System.out.println(f2);
    
    f2.setSize(3, 2);
    System.out.println("f2 after");
    System.out.println(f2);

    assertEquals(f2.getElement(0, 0), 11, tol);
    assertEquals(f2.getElement(0, 1), 12, tol);

    assertEquals(f2.getElement(1, 0), 21, tol);
    assertEquals(f2.getElement(1, 1), 22, tol);
    
    assertEquals(f2.getElement(2, 0), 31, tol);
    assertEquals(f2.getElement(2, 1), 32, tol);
  }
  
  /**
   * Test method for {@link br.ufmg.dees.insane.util.linearalgebra.FlameMatrix#followedByAtRight()}.
   */
  @Test
  public void testFollowedByAtRight() {

    System.out.println("-------------------------------------------------");
    System.out.println("Testing followedByAtRight (2,2) -> (2,4): ");
    f1 = new FlameMatrix(m1);
    f2 = new FlameMatrix(f1);
    f2.scale(3);
    System.out.println("f1 before");
    System.out.println(f1);
    
    f1.followedByAtRight(f2);
    System.out.println("f1 after");
    System.out.println(f1);
    
    assertEquals(f1.getElement(0, 0), 11, tol);
    assertEquals(f1.getElement(0, 1), 12, tol);
    assertEquals(f1.getElement(0, 2), 33, tol);
    assertEquals(f1.getElement(0, 3), 36, tol);
    
    assertEquals(f1.getElement(1, 0), 21, tol);
    assertEquals(f1.getElement(1, 1), 22, tol);
    assertEquals(f1.getElement(1, 2), 63, tol);
    assertEquals(f1.getElement(1, 3), 66, tol);
   
  }
  
  /**
   * Test method for {@link br.ufmg.dees.insane.util.linearalgebra.FlameMatrix#followedByBottom()}.
   */
  @Test
  public void testFollowedByBottom() {

    System.out.println("-------------------------------------------------");
    System.out.println("Testing followedByBottom (2,2) -> (4,2): ");
    f1 = new FlameMatrix(m1);
    f2 = new FlameMatrix(f1);
    f2.scale(3);
    System.out.println("f1 before");
    System.out.println(f1);
    
    f1.followedByBottom(f2);
    System.out.println("f1 after");
    System.out.println(f1);
    
    assertEquals(f1.getElement(0, 0), 11, tol);
    assertEquals(f1.getElement(1, 0), 21, tol);
    assertEquals(f1.getElement(2, 0), 33, tol);
    assertEquals(f1.getElement(3, 0), 63, tol);
    
    assertEquals(f1.getElement(0, 1), 12, tol);
    assertEquals(f1.getElement(1, 1), 22, tol);
    assertEquals(f1.getElement(2, 1), 36, tol);
    assertEquals(f1.getElement(3, 1), 66, tol);
   
  }
}