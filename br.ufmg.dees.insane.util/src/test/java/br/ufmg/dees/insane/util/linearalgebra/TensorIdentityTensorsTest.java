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

import junit.framework.TestCase;

import org.junit.Before;
import org.junit.Test;

/**
 * Test for the reduced fourth-order identity tensors, obtained from a reduced
 * second-order identity tensor. For example, for a plane stress problem, the
 * second-order identity tensor is given by
 * 
 * <p>id = | 1 0 0 |<br>
 * | 0 1 0 |<br>
 * | 0 0 0 |<br>
 * 
 * <p>Such fourth-order tensors are compatible with the use of active components.
 * 
 * @author Lapo Gori
 * 
 */
public class TensorIdentityTensorsTest extends TestCase {

  
  private Tensor v1;
  private Tensor v2;
  private Tensor dijkpq;
  private Tensor epqlm;
  private Tensor ejkpq;
  private Tensor dilmpq;
  
  
  /**
   * .
   * 
   * @throws Exception exception
   */
  @Before
  public void setUp() throws Exception {
    
    v1 = new Tensor(1);
    v1.setValue(1, 1.0);
    v1.setValue(2, 2.0);
    v1.setValue(3, 3.0);
    v2 = new Tensor(1);
    v2.setValue(1, 4.0);
    v2.setValue(2, 5.0);
    v2.setValue(3, 6.0);
    
    dijkpq = new Tensor(5);
    dijkpq.setValue(1, 1, 1, 1, 1, 1.0);
    dijkpq.setValue(1, 1, 2, 1, 2, 2.0);
    dijkpq.setValue(1, 1, 2, 2, 1, 2.0);
    dijkpq.setValue(1, 2, 1, 1, 2, 2.0);
    dijkpq.setValue(1, 2, 1, 2, 1, 2.0);
    dijkpq.setValue(2, 2, 2, 2, 2, 8.0);
    dijkpq.setValue(2, 1, 2, 1, 2, 6.0);
    dijkpq.setValue(2, 1, 2, 2, 1, 6.0);
    dijkpq.setValue(2, 2, 1, 1, 2, 6.0);
    dijkpq.setValue(2, 2, 1, 2, 1, 6.0);
    
    epqlm = new Tensor(4);
    epqlm.setValue(1, 1, 1, 1, 10.0);
    epqlm.setValue(1, 1, 2, 2, 3.0);
    epqlm.setValue(2, 2, 1, 1, 3.0);
    epqlm.setValue(2, 2, 2, 2, 10.0);
    epqlm.setValue(1, 2, 1, 2, 5.0);
    epqlm.setValue(1, 2, 2, 1, 5.0);
    epqlm.setValue(2, 1, 1, 2, 5.0);
    epqlm.setValue(2, 1, 2, 1, 5.0);
    
    ejkpq = new Tensor(4);
    ejkpq.setValue(1, 1, 1, 1, 10.0);
    ejkpq.setValue(1, 1, 2, 2, 3.0);
    ejkpq.setValue(2, 2, 1, 1, 3.0);
    ejkpq.setValue(2, 2, 2, 2, 10.0);
    ejkpq.setValue(1, 2, 1, 2, 5.0);
    ejkpq.setValue(1, 2, 2, 1, 5.0);
    ejkpq.setValue(2, 1, 1, 2, 5.0);
    ejkpq.setValue(2, 1, 2, 1, 5.0);
    
    dilmpq = new Tensor(5);
    dilmpq.setValue(1, 1, 1, 1, 1, 1.0);
    dilmpq.setValue(1, 1, 2, 1, 2, 2.0);
    dilmpq.setValue(1, 1, 2, 2, 1, 2.0);
    dilmpq.setValue(1, 2, 1, 1, 2, 2.0);
    dilmpq.setValue(1, 2, 1, 2, 1, 2.0);
    dilmpq.setValue(2, 2, 2, 2, 2, 8.0);
    dilmpq.setValue(2, 1, 2, 1, 2, 6.0);
    dilmpq.setValue(2, 1, 2, 2, 1, 6.0);
    dilmpq.setValue(2, 2, 1, 1, 2, 6.0);
    dilmpq.setValue(2, 2, 1, 2, 1, 6.0);
    

  }
  
  /** dijkpq*epqlm.
   */
  public void testIjkpqdotpqlm() {
    
    System.out.println("------------------------------------------------- \n");
    System.out.println("fifth-Order Tensor * fouth-order  Tensor = fifth-order Tensor \n");
    
    double res11111 = dijkpq.ijkpqdotpqlm(epqlm).getValue(1, 1, 1, 1, 1);   
    assertEquals(10.0, res11111, 0.0);
    double res11122 = dijkpq.ijkpqdotpqlm(epqlm).getValue(1, 1, 1, 2, 2);   
    assertEquals(3.0, res11122, 0.0);
    double res11212 = dijkpq.ijkpqdotpqlm(epqlm).getValue(1, 1, 2, 1, 2);   
    assertEquals(20.0, res11212, 0.0);
    double res11221 = dijkpq.ijkpqdotpqlm(epqlm).getValue(1, 1, 2, 2, 1);   
    assertEquals(20.0, res11221, 0.0);
    double res12112 = dijkpq.ijkpqdotpqlm(epqlm).getValue(1, 2, 1, 1, 2);   
    assertEquals(20.0, res12112, 0.0);
    double res12121 = dijkpq.ijkpqdotpqlm(epqlm).getValue(1, 2, 1, 2, 1);   
    assertEquals(20.0, res12121, 0.0);
    
    double res22222 = dijkpq.ijkpqdotpqlm(epqlm).getValue(2, 2, 2, 2, 2);   
    assertEquals(80.0, res22222, 0.0);
    double res22211 = dijkpq.ijkpqdotpqlm(epqlm).getValue(2, 2, 2, 1, 1);   
    assertEquals(24.0, res22211, 0.0);
    double res21212 = dijkpq.ijkpqdotpqlm(epqlm).getValue(2, 1, 2, 1, 2);   
    assertEquals(60.0, res21212, 0.0);
    double res21221 = dijkpq.ijkpqdotpqlm(epqlm).getValue(2, 1, 2, 2, 1);   
    assertEquals(60.0, res21221, 0.0);
    double res22112 = dijkpq.ijkpqdotpqlm(epqlm).getValue(2, 2, 1, 1, 2);   
    assertEquals(60.0, res22112, 0.0);
    double res22121 = dijkpq.ijkpqdotpqlm(epqlm).getValue(2, 2, 1, 2, 1);   
    assertEquals(60.0, res22121, 0.0);
    
    Tensor ans = dijkpq.ijkpqdotpqlm(epqlm);

    System.out.println("ans = " + ans);
        
        
  }
  
  /** ejkpq*dilmpq.
   */
  public void testJkpqdotilmpq() {
    
    System.out.println("------------------------------------------------- \n");
    System.out.println("fourth-Order Tensor * fifth-order  Tensor = fifth-order Tensor \n");
    
    double res11111 = ejkpq.jkpqdotilmpq(dilmpq).getValue(1, 1, 1, 1, 1);   
    assertEquals(10.0, res11111, 0.0);
    double res11122 = ejkpq.jkpqdotilmpq(dilmpq).getValue(1, 1, 1, 2, 2);   
    assertEquals(0.0, res11122, 0.0);
    double res12211 = ejkpq.jkpqdotilmpq(dilmpq).getValue(1, 2, 2, 1, 1);   
    assertEquals(3.0, res12211, 0.0);
    double res11212 = ejkpq.jkpqdotilmpq(dilmpq).getValue(1, 1, 2, 1, 2);   
    assertEquals(20.0, res11212, 0.0);
    double res11221 = ejkpq.jkpqdotilmpq(dilmpq).getValue(1, 1, 2, 2, 1);   
    assertEquals(20.0, res11221, 0.0);
    double res12112 = ejkpq.jkpqdotilmpq(dilmpq).getValue(1, 2, 1, 1, 2);   
    assertEquals(20.0, res12112, 0.0);
    double res12121 = ejkpq.jkpqdotilmpq(dilmpq).getValue(1, 2, 1, 2, 1);   
    assertEquals(20.0, res12121, 0.0);
    
    double res22222 = ejkpq.jkpqdotilmpq(dilmpq).getValue(2, 2, 2, 2, 2);   
    assertEquals(80.0, res22222, 0.0);
    double res21122 = ejkpq.jkpqdotilmpq(dilmpq).getValue(2, 1, 1, 2, 2);   
    assertEquals(24.0, res21122, 0.0);
    double res22211 = ejkpq.jkpqdotilmpq(dilmpq).getValue(2, 2, 2, 1, 1);   
    assertEquals(0.0, res22211, 0.0);
    double res21212 = ejkpq.jkpqdotilmpq(dilmpq).getValue(2, 1, 2, 1, 2);   
    assertEquals(60.0, res21212, 0.0);
    double res21221 = ejkpq.jkpqdotilmpq(dilmpq).getValue(2, 1, 2, 2, 1);   
    assertEquals(60.0, res21221, 0.0);
    double res22112 = ejkpq.jkpqdotilmpq(dilmpq).getValue(2, 2, 1, 1, 2);   
    assertEquals(60.0, res22112, 0.0);
    double res22121 = ejkpq.jkpqdotilmpq(dilmpq).getValue(2, 2, 1, 2, 1);   
    assertEquals(60.0, res22121, 0.0);
    
    Tensor ans = ejkpq.jkpqdotilmpq(dilmpq);

    System.out.println("ans = " + ans);
        
        
  }
  
  public void testIdoti() {
    double res = v1.idoti(v2).getValue();
    assertEquals(32.0,res, 0.0);
  }

  
  
  /**
   * Test for the fourth-order identity tensor
   * 
   * <p>ID_ijkl = id_ik id_jl
   * .
   * 
   */
  @Test
  public void testFourthOrdIdTensor() {

    System.out.println("------------------------------------------------- \n");
    System.out.println("Reduced Fourth-Order Identity Tensor \n");

    Tensor id = new Tensor(2, 3);
    id.setValue(1, 1, 1.0);
    id.setValue(2, 2, 1.0);

    Tensor iD = Tensor.fourthOrdId(id);

    System.out.println("iD = " + iD);

    assertEquals(1.0, iD.getValue(1, 1, 1, 1), 0.0);
    assertEquals(1.0, iD.getValue(1, 2, 1, 2), 0.0);
    assertEquals(1.0, iD.getValue(2, 1, 2, 1), 0.0);
    assertEquals(1.0, iD.getValue(2, 2, 2, 2), 0.0);

  }

  /**
   * Test for the fourth-order transposed identity tensor
   * 
   * <p>ID_ijkl = id_il id_jk
   * .
   * 
   */
  @Test
  public void testFourthOrdIdTTensor() {

    System.out.println("------------------------------------------------- \n");
    System.out.println("Reduced Fourth-Order Transposed Identity Tensor \n");

    Tensor id = new Tensor(2, 3);
    id.setValue(1, 1, 1.0);
    id.setValue(2, 2, 1.0);

    Tensor iD = Tensor.fourthOrdIdT(id);

    System.out.println("iD = " + iD);

    assertEquals(1.0, iD.getValue(1, 1, 1, 1), 0.0);
    assertEquals(1.0, iD.getValue(1, 2, 2, 1), 0.0);
    assertEquals(1.0, iD.getValue(2, 1, 1, 2), 0.0);
    assertEquals(1.0, iD.getValue(2, 2, 2, 2), 0.0);
  }

  /**
   * Test for the fourth-order symmetric identity tensor
   * 
   * <p>ID_ijkl = 1/2 ( id_ik id_jl + id_il id_jk )
   * .
   * 
   */
  @Test
  public void testFourthOrdIdSymTensor() {

    System.out.println("------------------------------------------------- \n");
    System.out.println("Reduced Fourth-Order Symmetric Identity Tensor \n");

    Tensor id = new Tensor(2, 3);
    id.setValue(1, 1, 1.0);
    id.setValue(2, 2, 1.0);

    Tensor iD = Tensor.fourthOrdIdSym(id);

    System.out.println("iD = " + iD);

    assertEquals(1.0, iD.getValue(1, 1, 1, 1), 0.0);
    assertEquals(0.5, iD.getValue(1, 2, 2, 1), 0.0);
    assertEquals(0.5, iD.getValue(2, 1, 1, 2), 0.0);
    assertEquals(0.5, iD.getValue(1, 2, 1, 2), 0.0);
    assertEquals(0.5, iD.getValue(2, 1, 2, 1), 0.0);
    assertEquals(1.0, iD.getValue(2, 2, 2, 2), 0.0);

  }

  /**
   * Test for the fourth-order skew-symmetric identity tensor
   * 
   * <p>ID_ijkl = 1/2 ( id_ik id_jl - id_il id_jk )
   * .
   * 
   */
  @Test
  public void testFourthOrdIdSkewSymTensor() {

    System.out.println("------------------------------------------------- \n");
    System.out.println("Reduced Fourth-Order Skew-Symmetric Identity Tensor \n");

    Tensor id = new Tensor(2, 3);
    id.setValue(1, 1, 1.0);
    id.setValue(2, 2, 1.0);

    Tensor iD = Tensor.fourthOrdIdSkw(id);

    System.out.println("iD = " + iD);

    assertEquals(0.0, iD.getValue(1, 1, 1, 1), 0.0);
    assertEquals(-0.5, iD.getValue(1, 2, 2, 1), 0.0);
    assertEquals(-0.5, iD.getValue(2, 1, 1, 2), 0.0);
    assertEquals(0.5, iD.getValue(1, 2, 1, 2), 0.0);
    assertEquals(0.5, iD.getValue(2, 1, 2, 1), 0.0);
    assertEquals(0.0, iD.getValue(2, 2, 2, 2), 0.0);

  }

}
