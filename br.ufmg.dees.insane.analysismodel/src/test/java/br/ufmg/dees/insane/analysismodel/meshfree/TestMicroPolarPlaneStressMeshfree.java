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

import static org.junit.Assert.assertEquals;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import org.junit.Before;
import org.junit.Test;

/**
 * The class {@link TestMicroPolarPlaneStressMeshfree} represents a unit test 
 * for the class {@link MicroPolarPlaneStressMeshfree}.
 * @author Lapo Gori
 * @since january 2018
 *
 */
public class TestMicroPolarPlaneStressMeshfree {

  private IMatrix shape;
  private IMatrix shapeAndDerived;
  private IMatrix smoothShape;
  private MicroPolarPlaneStressMeshfree am;
  private final double delta = 1E-14;
  
  /**Setup.
   * @throws Exception e
   */
  @Before
  public void setUp() throws Exception {
    this.am = new MicroPolarPlaneStressMeshfree();
    
    this.shape = new IMatrix(1, 2);
    this.shape.setElement(0, 0, 1.0);
    this.shape.setElement(0, 1, 2.0);
    
    this.shapeAndDerived = new IMatrix(3, 2);
    this.shapeAndDerived.setElement(0, 0, 1.0);
    this.shapeAndDerived.setElement(0, 1, 2.0);
    this.shapeAndDerived.setElement(1, 0, 7.0);
    this.shapeAndDerived.setElement(1, 1, 8.0);
    this.shapeAndDerived.setElement(2, 0, 9.0);
    this.shapeAndDerived.setElement(2, 1, 10.0);
    
    this.smoothShape = new IMatrix(2, 2);
    this.smoothShape.setElement(0, 0, 3.0);
    this.smoothShape.setElement(1, 0, 4.0);
    this.smoothShape.setElement(0, 1, 5.0);
    this.smoothShape.setElement(1, 1, 6.0);
  }

  @Test
  public void testGetInternalVariablesOperatorIMatrixIMatrixIVectorIMatrix() {
    IMatrix b = this.am.getMeshfreeInternalVariablesOperator(shapeAndDerived, null);
    
    assertEquals(7.0, b.getElement(0, 0), delta);
    assertEquals(7.0, b.getElement(1, 1), delta);
    assertEquals(-1.0, b.getElement(1, 2), delta);
    assertEquals(9.0, b.getElement(2, 0), delta);
    assertEquals(1.0, b.getElement(2, 2), delta);
    assertEquals(9.0, b.getElement(3, 1), delta);
    assertEquals(7.0, b.getElement(4, 2), delta);
    assertEquals(9.0, b.getElement(5, 2), delta);
    
    assertEquals(8.0, b.getElement(0, 3), delta);
    assertEquals(8.0, b.getElement(1, 4), delta);
    assertEquals(-2.0, b.getElement(1, 5), delta);
    assertEquals(10.0, b.getElement(2, 3), delta);
    assertEquals(2.0, b.getElement(2, 5), delta);
    assertEquals(10.0, b.getElement(3, 4), delta);
    assertEquals(8.0, b.getElement(4, 5), delta);
    assertEquals(10.0, b.getElement(5, 5), delta);
  }

  @Test
  public void testGetSmoothedInternalVariablesOperatorIMatrixIMatrixIMatrix() {
    IMatrix b = this.am.getSmoothedInternalVariablesOperator(shape, smoothShape, null);
    
    assertEquals(3.0, b.getElement(0, 0), delta);
    assertEquals(3.0, b.getElement(1, 1), delta);
    assertEquals(-1.0, b.getElement(1, 2), delta);
    assertEquals(4.0, b.getElement(2, 0), delta);
    assertEquals(1.0, b.getElement(2, 2), delta);
    assertEquals(4.0, b.getElement(3, 1), delta);
    assertEquals(3.0, b.getElement(4, 2), delta);
    assertEquals(4.0, b.getElement(5, 2), delta);
    
    assertEquals(5.0, b.getElement(0, 3), delta);
    assertEquals(5.0, b.getElement(1, 4), delta);
    assertEquals(-2.0, b.getElement(1, 5), delta);
    assertEquals(6.0, b.getElement(2, 3), delta);
    assertEquals(2.0, b.getElement(2, 5), delta);
    assertEquals(6.0, b.getElement(3, 4), delta);
    assertEquals(5.0, b.getElement(4, 5), delta);
    assertEquals(6.0, b.getElement(5, 5), delta);
    
  }

}
