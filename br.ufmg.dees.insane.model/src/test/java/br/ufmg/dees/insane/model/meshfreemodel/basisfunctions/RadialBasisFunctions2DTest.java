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

import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;

import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.radialfunction.MultiquadricRf;
import br.ufmg.dees.insane.util.radialfunction.RadialFunction;

/**
 * A JUnit test case for the class {@link RadialBasisFunctions2D#}
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class RadialBasisFunctions2DTest {

  private IPoint3d point;
  private IPoint3d center1;
  private IPoint3d center2;
  private RadialFunction mqrf;
  private RadialBasisFunctions2D rbf;
  private MeshfreeNode n1;
  private MeshfreeNode n2;
  
  /**
   * @throws java.lang.Exception
   */
  @Before
  public void setUp() throws Exception {
    
    this.point = new IPoint3d(5.0, 2.0);
    this.center1 = new IPoint3d(1.0, 1.0);
    this.center2 = new IPoint3d(0.0, 0.0);
    this.n1 = new MeshfreeNode(center1);
    this.n2 = new MeshfreeNode(center2);
    this.mqrf = new MultiquadricRf(2.0, 2.0);
    ArrayList<MeshfreeNode> centers = new ArrayList<>();
    centers.add(n1);
    centers.add(n2);
    this.rbf = new RadialBasisFunctions2D(mqrf);
    this.rbf.setCenters(centers);
    
  }

  /**
   * Test method for {@link br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.RadialBasisFunctions2D#getDerivedBasisFunctions(br.ufmg.dees.insane.util.geometry.IPoint3d)}.
   */
  @Test
  public void testGetDerivedBasisFunctions() {
    
    IMatrix df = this.rbf.getDerivedBasisFunctions(this.point);
    
    System.out.println("----------------------------------------");
    System.out.println("Testing the method getDerivedBasisFunctions of the class RadialBasisFunctions2D");
    
    System.out.println("Derived basis functions: \n" + df.toString());
    System.out.println("Number of basis functions: " + rbf.getnBasisFunctions());
    
    System.out.println("----------------------------------------");
    
    assertEquals(336.0, df.getElement(0, 0), 0.00001);
    assertEquals(660.0, df.getElement(1, 0), 0.00001);
    assertEquals(84.0, df.getElement(0, 1), 0.00001);
    assertEquals(264.0, df.getElement(1, 1), 0.00001);
    
  }

  /**
   * Test method for {@link br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.RadialBasisFunctions#getBasisFunctions(br.ufmg.dees.insane.util.geometry.IPoint3d)}.
   */
  @Test
  public void testGetBasisFunctions() {
    
    IVector functions = this.rbf.getBasisFunctions(this.point);
    
    System.out.println("----------------------------------------");
    System.out.println("Testing the method getBasisFunctions of the class RadialBasisFunctions2D");
    
    System.out.println("Basis functions: \n" + functions.toString());
    System.out.println("Number of basis functions: " + rbf.getnBasisFunctions());
    
    System.out.println("----------------------------------------");
    
    assertEquals(441.0, functions.getElement(0), 0.00001);
    assertEquals(1089.0, functions.getElement(1), 0.00001);
    
  }

}
