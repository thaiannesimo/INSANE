<<<<<<< HEAD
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
 * Test for the reduced fourth-order identity tensors, obtained from a reduced
 * second-order identity tensor. For example, for a plane stress problem, the
 * second-order identity tensor is given by 
 * id = | 1 0 0 | 
 *      | 0 1 0 | 
 *      | 0 0 0 | 
 * Such fourth-order tensors are compatible with the use of active components.
 * 
 * @author Lapo Gori
 * 
 */
public class TensorIdentityTensorsTest {

  /**
   * .
   * 
   * @throws Exception
   *           exception
   */
  @Before
  public void setUp() throws Exception {
  }

  /**
   * Test for the fourth-order identity tensor
   * 
   * ID_ijkl = id_ik id_jl
   * 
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
   * ID_ijkl = id_il id_jk
   * 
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
   * ID_ijkl = 1/2 ( id_ik id_jl + id_il id_jk )
   * 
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
   * ID_ijkl = 1/2 ( id_ik id_jl - id_il id_jk )
   * 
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
=======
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
 * Test for the reduced fourth-order identity tensors, obtained from a reduced
 * second-order identity tensor. For example, for a plane stress problem, the
 * second-order identity tensor is given by
 * 
 * id = | 1 0 0 |
 *      | 0 1 0 |
 *      | 0 0 0 |
 * 
 * Such fourth-order tensors are compatible with the use of active components.
 * 
 * @author Lapo Gori
 * 
 */
public class TensorIdentityTensorsTest {

  /**
   * .
   * 
   * @throws Exception
   *           exception
   */
  @Before
  public void setUp() throws Exception {
  }

  /**
   * Test for the fourth-order identity tensor
   * 
   * ID_ijkl = id_ik id_jl
   * 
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
   * ID_ijkl = id_il id_jk
   * 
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
   * ID_ijkl = 1/2 ( id_ik id_jl + id_il id_jk )
   * 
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
   * ID_ijkl = 1/2 ( id_ik id_jl - id_il id_jk )
   * 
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
>>>>>>> refs/heads/style
