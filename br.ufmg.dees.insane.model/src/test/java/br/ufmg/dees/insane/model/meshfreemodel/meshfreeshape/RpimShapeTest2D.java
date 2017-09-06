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

package br.ufmg.dees.insane.model.meshfreemodel.meshfreeshape;

import static org.junit.Assert.*;

import br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.BasisFunctions;
import br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.RadialBasisFunctions2D;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.shape.MeshfreeShape;
import br.ufmg.dees.insane.model.meshfreemodel.shape.PimShape;
import br.ufmg.dees.insane.model.meshfreemodel.shape.RPimShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.radialfunction.MultiquadricRf;
import br.ufmg.dees.insane.util.radialfunction.RadialFunction;

import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;



/**
 * A JUnit test case for the class PimShape, considering a two-dimensional domain 
 * and radial basis functions.
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class RpimShapeTest2D {

  private MeshfreeNode n1;
  private MeshfreeNode n2;
  private MeshfreeNode n3;
  private IPoint3d point;
  private RadialFunction radialFunction;
  private BasisFunctions bf;
  private MeshfreeShape shape;
  ArrayList<MeshfreeNode> supportNodes = new ArrayList<>();

  /**
   * Set up.
   * @throws java.lang.Exception exception
   */
  @Before
  public void setUp() throws Exception {

    this.n1 = new MeshfreeNode(new IPoint3d(0.0, 0.0));
    this.n2 = new MeshfreeNode(new IPoint3d(2.0, 0.0));
    this.n3 = new MeshfreeNode(new IPoint3d(1.0, 2.0));
    this.supportNodes.add(n1);
    this.supportNodes.add(n2);
    this.supportNodes.add(n3);
    this.point = new IPoint3d(1.0, 0.5);
    this.radialFunction = new MultiquadricRf(2.0, 2.0);
    this.bf = new RadialBasisFunctions2D(radialFunction, supportNodes);
    bf.setnBasisFunctions(3);
    this.shape = new RPimShape();
    shape.setBasisFunction(bf);
  }

  /**
   * Test method for {@link br.ufmg.dees.insane.model.meshfreemodel.shape.PimShape#getShapeFunction(br.ufmg.dees.insane.util.geometry.IPoint3d, java.util.ArrayList)}.
   */
  @Test
  public void testGetShapeFunction() {

    IMatrix functions = this.shape.getShapeFunction(this.point, this.supportNodes);

    System.out.println("----------------------------------------");
    System.out.println("Testing the method getShapeFunction of the class PimShape");

    System.out.println("Shape functions: \n" + functions.toString());

    System.out.println("----------------------------------------");

    assertEquals(0.22994954, functions.getElement(0, 0), 0.000001);
    assertEquals(0.22994954, functions.getElement(0, 1), 0.000001);
    assertEquals(0.11316711, functions.getElement(0, 2), 0.000001);

  }

  /**
   * Test method for {@link br.ufmg.dees.insane.model.meshfreemodel.shape.PimShape#getShapeFunctionAndDerivative(br.ufmg.dees.insane.util.geometry.IPoint3d, java.util.ArrayList)}.
   */
  @Test
  public void testGetShapeFunctionAndDerivative() {

    IMatrix df = this.shape.getShapeFunctionAndDerivative(this.point, this.supportNodes);

    System.out.println("----------------------------------------");
    System.out.println("Testing the method getShapeFunctionAndDerivative of the class PimShape");

    System.out.println("Shape functions: \n" + df.toString());

    System.out.println("----------------------------------------");

    assertEquals(0.22994954, df.getElement(0, 0), 0.000001);
    assertEquals(0.22994954, df.getElement(0, 1), 0.000001);
    assertEquals(0.11316711, df.getElement(0, 2), 0.000001);

    assertEquals(-0.875, df.getElement(1, 0), 0.000001);
    assertEquals(0.875, df.getElement(1, 1), 0.000001);
    assertEquals(0.0, df.getElement(1, 2), 0.000001);

    assertEquals(-0.54137815, df.getElement(2, 0), 0.000001);
    assertEquals(-0.54137815, df.getElement(2, 1), 0.000001);
    assertEquals(0.79395372, df.getElement(2, 2), 0.000001);
  }

}
