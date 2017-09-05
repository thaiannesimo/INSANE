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

package br.ufmg.dees.insane.analysismodel.meshfree;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * A JUnit test case for the class PlaneStressMeshfree.
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class PlaneStressMeshfreeTest {
  
  private PlaneStressMeshfree planeStressAm;
  private IMatrix shape;
  private double[] normal;

  /**
   * @throws java.lang.Exception
   */
  @Before
  public void setUp() throws Exception {
    
    //The plane stress analysis model
    this.planeStressAm = new PlaneStressMeshfree();
    
    //The shape functions matrix
    this.shape = new IMatrix(3, 3);
    
    this.shape.setElement(0, 0, 5.0);
    this.shape.setElement(0, 1, 2.0);
    this.shape.setElement(0, 2, 3.0);
    
    this.shape.setElement(1, 0, 7.0);
    this.shape.setElement(1, 1, 8.0);
    this.shape.setElement(1, 2, 9.0);
    
    this.shape.setElement(2, 0, 10.0);
    this.shape.setElement(2, 1, 11.0);
    this.shape.setElement(2, 2, 12.0);
    
    //The outward normal
    this.normal = new double[2];
    this.normal[0] = 0.6;
    this.normal[1] = 0.8;
    
  }

  /**
   * Test method for {@link br.ufmg.dees.insane.analysismodel.meshfree.PlaneStressMeshfree#getMeshfreeInternalVariablesOperator(br.ufmg.dees.insane.util.linearalgebra.IMatrix, br.ufmg.dees.insane.util.linearalgebra.IMatrix)}.
   */
  @Test
  public void testGetMeshfreeInternalVariablesOperator() {
    
    IMatrix b = this.planeStressAm.getMeshfreeInternalVariablesOperator(shape, null);
    
    System.out.println("----------------------------------------");
    System.out.println("Testing the method getMeshfreeInternalVariablesOperator of the class PlaneStressMeshfree");
    System.out.println(b.toString());
    System.out.println("----------------------------------------");
    
    assertEquals(7.0, b.getElement(0, 0), 0.0);
    assertEquals(0.0, b.getElement(0, 1), 0.0);
    assertEquals(0.0, b.getElement(1, 0), 0.0);
    assertEquals(10.0, b.getElement(1, 1), 0.0);
    assertEquals(10.0, b.getElement(2, 0), 0.0);
    assertEquals(7.0, b.getElement(2, 1), 0.0);
    
    assertEquals(8.0, b.getElement(0, 2), 0.0);
    assertEquals(0.0, b.getElement(0, 3), 0.0);
    assertEquals(0.0, b.getElement(1, 2), 0.0);
    assertEquals(11.0, b.getElement(1, 3), 0.0);
    assertEquals(11.0, b.getElement(2, 2), 0.0);
    assertEquals(8.0, b.getElement(2, 3), 0.0);
    
    assertEquals(9.0, b.getElement(0, 4), 0.0);
    assertEquals(0.0, b.getElement(0, 5), 0.0);
    assertEquals(0.0, b.getElement(1, 4), 0.0);
    assertEquals(12.0, b.getElement(1, 5), 0.0);
    assertEquals(12.0, b.getElement(2, 4), 0.0);
    assertEquals(9.0, b.getElement(2, 5), 0.0);
  }

  /**
   * Test method for {@link br.ufmg.dees.insane.analysismodel.meshfree.PlaneStressMeshfree#getSmoothedInternalVariablesOperator(br.ufmg.dees.insane.util.linearalgebra.IMatrix, br.ufmg.dees.insane.util.linearalgebra.IMatrix, double[])}.
   */
  @Test
  public void testGetSmoothedInternalVariablesOperator() {
    
    IMatrix b = this.planeStressAm.getSmoothedInternalVariablesOperator(shape, null, normal, 1.0);
    
    System.out.println("----------------------------------------");
    System.out.println("Testing the method getSmoothedInternalVariablesOperator of the class PlaneStressMeshfree");
    System.out.println(b.toString());
    System.out.println("----------------------------------------");
    
    assertEquals(3.0, b.getElement(0, 0), 0.0001);
    assertEquals(0.0, b.getElement(0, 1), 0.0001);
    assertEquals(0.0, b.getElement(1, 0), 0.0001);
    assertEquals(4.0, b.getElement(1, 1), 0.0001);
    assertEquals(4.0, b.getElement(2, 0), 0.0001);
    assertEquals(3.0, b.getElement(2, 1), 0.0001);
    
    assertEquals(1.2, b.getElement(0, 2), 0.0001);
    assertEquals(0.0, b.getElement(0, 3), 0.0001);
    assertEquals(0.0, b.getElement(1, 2), 0.0001);
    assertEquals(1.6, b.getElement(1, 3), 0.0001);
    assertEquals(1.6, b.getElement(2, 2), 0.0001);
    assertEquals(1.2, b.getElement(2, 3), 0.0001);
    
    assertEquals(1.8, b.getElement(0, 4), 0.0001);
    assertEquals(0.0, b.getElement(0, 5), 0.0001);
    assertEquals(0.0, b.getElement(1, 4), 0.0001);
    assertEquals(2.4, b.getElement(1, 5), 0.0001);
    assertEquals(2.4, b.getElement(2, 4), 0.0001);
    assertEquals(1.8, b.getElement(2, 5), 0.0001);
    
  }

}
