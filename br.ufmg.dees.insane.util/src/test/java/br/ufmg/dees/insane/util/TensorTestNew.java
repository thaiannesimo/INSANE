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

package br.ufmg.dees.insane.util;

import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import junit.framework.TestCase;

/**
 * This class represents a new TensorTest.
 * 
 * @author Anderson Renato Vobornik Wolenski
 * @since 20/07/2012
 * @version 17/12/2012, last modified December 2012
 */
public class TensorTestNew extends TestCase {

  private Tensor tensor4Test;

  private Tensor iDev;
  private Tensor t1Test;
  private Tensor t2Test;
  private Tensor t2Test2;
  private Tensor t3Test;
  private Tensor t3Test2;
  private Tensor t4Test;

  /**
   * {@inheritDoc}.
   **/
  protected void setUp() throws Exception {
    tensor4Test = new Tensor(4);

    t1Test = new Tensor(1);
    t1Test.setValue(1, 1);
    t1Test.setValue(2, 1);
    t1Test.setValue(3, 1);

    t2Test = new Tensor(2);
    t2Test.setValue(1, 1, 1);
    t2Test.setValue(1, 2, 1);
    t2Test.setValue(1, 3, 1);
    t2Test.setValue(2, 1, 1);
    t2Test.setValue(2, 2, 1);
    t2Test.setValue(2, 3, 1);
    t2Test.setValue(3, 1, 1);
    t2Test.setValue(3, 2, 1);
    t2Test.setValue(3, 3, 1);

    t2Test2 = new Tensor(2);
    t2Test2.setValue(1, 1, 2);
    t2Test2.setValue(1, 2, 0);
    t2Test2.setValue(1, 3, 0);
    t2Test2.setValue(2, 1, 0);
    t2Test2.setValue(2, 2, 2);
    t2Test2.setValue(2, 3, 0);
    t2Test2.setValue(3, 1, 0);
    t2Test2.setValue(3, 2, 0);
    t2Test2.setValue(3, 3, 2);

    t3Test = new Tensor(3);
    t3Test.setValue(1, 1, 1, 1);
    t3Test.setValue(1, 1, 2, 1);
    t3Test.setValue(1, 1, 3, 1);
    t3Test.setValue(1, 2, 1, 1);
    t3Test.setValue(1, 2, 2, 1);
    t3Test.setValue(1, 2, 3, 1);
    t3Test.setValue(1, 3, 1, 1);
    t3Test.setValue(1, 3, 2, 1);
    t3Test.setValue(1, 3, 3, 1);
    t3Test.setValue(2, 1, 1, 1);
    t3Test.setValue(2, 1, 2, 1);
    t3Test.setValue(2, 1, 3, 1);
    t3Test.setValue(2, 2, 1, 1);
    t3Test.setValue(2, 2, 2, 1);
    t3Test.setValue(2, 2, 3, 1);
    t3Test.setValue(2, 3, 1, 1);
    t3Test.setValue(2, 3, 2, 1);
    t3Test.setValue(2, 3, 3, 1);
    t3Test.setValue(3, 1, 1, 1);
    t3Test.setValue(3, 1, 2, 1);
    t3Test.setValue(3, 1, 3, 1);
    t3Test.setValue(3, 2, 1, 1);
    t3Test.setValue(3, 2, 2, 1);
    t3Test.setValue(3, 2, 3, 1);
    t3Test.setValue(3, 3, 1, 1);
    t3Test.setValue(3, 3, 2, 1);
    t3Test.setValue(3, 3, 3, 1);

    t3Test2 = new Tensor(3);
    t3Test2.setValue(1, 1, 1, 2);
    t3Test2.setValue(1, 1, 2, 0);
    t3Test2.setValue(1, 1, 3, 0);
    t3Test2.setValue(1, 2, 1, 0);
    t3Test2.setValue(1, 2, 2, 2);
    t3Test2.setValue(1, 2, 3, 0);
    t3Test2.setValue(1, 3, 1, 0);
    t3Test2.setValue(1, 3, 2, 0);
    t3Test2.setValue(1, 3, 3, 2);
    t3Test2.setValue(2, 1, 1, 2);
    t3Test2.setValue(2, 1, 2, 0);
    t3Test2.setValue(2, 1, 3, 0);
    t3Test2.setValue(2, 2, 1, 0);
    t3Test2.setValue(2, 2, 2, 2);
    t3Test2.setValue(2, 2, 3, 0);
    t3Test2.setValue(2, 3, 1, 0);
    t3Test2.setValue(2, 3, 2, 0);
    t3Test2.setValue(2, 3, 3, 2);
    t3Test2.setValue(3, 1, 1, 2);
    t3Test2.setValue(3, 1, 2, 0);
    t3Test2.setValue(3, 1, 3, 0);
    t3Test2.setValue(3, 2, 1, 0);
    t3Test2.setValue(3, 2, 2, 2);
    t3Test2.setValue(3, 2, 3, 0);
    t3Test2.setValue(3, 3, 1, 0);
    t3Test2.setValue(3, 3, 2, 0);
    t3Test2.setValue(3, 3, 3, 2);

    t4Test = new Tensor(4);
    t4Test.setValue(1, 1, 1, 1, 1);
    t4Test.setValue(1, 1, 1, 2, 1);
    t4Test.setValue(1, 1, 1, 3, 1);
    t4Test.setValue(1, 1, 2, 1, 1);
    t4Test.setValue(1, 1, 2, 2, 1);
    t4Test.setValue(1, 1, 2, 3, 1);
    t4Test.setValue(1, 1, 3, 1, 1);
    t4Test.setValue(1, 1, 3, 2, 1);
    t4Test.setValue(1, 1, 3, 3, 1);
    t4Test.setValue(1, 2, 1, 1, 1);
    t4Test.setValue(1, 2, 1, 2, 1);
    t4Test.setValue(1, 2, 1, 3, 1);
    t4Test.setValue(1, 2, 2, 1, 1);
    t4Test.setValue(1, 2, 2, 2, 1);
    t4Test.setValue(1, 2, 2, 3, 1);
    t4Test.setValue(1, 2, 3, 1, 1);
    t4Test.setValue(1, 2, 3, 2, 1);
    t4Test.setValue(1, 2, 3, 3, 1);
    t4Test.setValue(1, 3, 1, 1, 1);
    t4Test.setValue(1, 3, 1, 2, 1);
    t4Test.setValue(1, 3, 1, 3, 1);
    t4Test.setValue(1, 3, 2, 1, 1);
    t4Test.setValue(1, 3, 2, 2, 1);
    t4Test.setValue(1, 3, 2, 3, 1);
    t4Test.setValue(1, 3, 3, 1, 1);
    t4Test.setValue(1, 3, 3, 2, 1);
    t4Test.setValue(1, 3, 3, 3, 1);
    t4Test.setValue(2, 1, 1, 1, 1);
    t4Test.setValue(2, 1, 1, 2, 1);
    t4Test.setValue(2, 1, 1, 3, 1);
    t4Test.setValue(2, 1, 2, 1, 1);
    t4Test.setValue(2, 1, 2, 2, 1);
    t4Test.setValue(2, 1, 2, 3, 1);
    t4Test.setValue(2, 1, 3, 1, 1);
    t4Test.setValue(2, 1, 3, 2, 1);
    t4Test.setValue(2, 1, 3, 3, 1);
    t4Test.setValue(2, 2, 1, 1, 1);
    t4Test.setValue(2, 2, 1, 2, 1);
    t4Test.setValue(2, 2, 1, 3, 1);
    t4Test.setValue(2, 2, 2, 1, 1);
    t4Test.setValue(2, 2, 2, 2, 1);
    t4Test.setValue(2, 2, 2, 3, 1);
    t4Test.setValue(2, 2, 3, 1, 1);
    t4Test.setValue(2, 2, 3, 2, 1);
    t4Test.setValue(2, 2, 3, 3, 1);
    t4Test.setValue(2, 3, 1, 1, 1);
    t4Test.setValue(2, 3, 1, 2, 1);
    t4Test.setValue(2, 3, 1, 3, 1);
    t4Test.setValue(2, 3, 2, 1, 1);
    t4Test.setValue(2, 3, 2, 2, 1);
    t4Test.setValue(2, 3, 2, 3, 1);
    t4Test.setValue(2, 3, 3, 1, 1);
    t4Test.setValue(2, 3, 3, 2, 1);
    t4Test.setValue(2, 3, 3, 3, 1);
    t4Test.setValue(3, 1, 1, 1, 1);
    t4Test.setValue(3, 1, 1, 2, 1);
    t4Test.setValue(3, 1, 1, 3, 1);
    t4Test.setValue(3, 1, 2, 1, 1);
    t4Test.setValue(3, 1, 2, 2, 1);
    t4Test.setValue(3, 1, 2, 3, 1);
    t4Test.setValue(3, 1, 3, 1, 1);
    t4Test.setValue(3, 1, 3, 2, 1);
    t4Test.setValue(3, 1, 3, 3, 1);
    t4Test.setValue(3, 2, 1, 1, 1);
    t4Test.setValue(3, 2, 1, 2, 1);
    t4Test.setValue(3, 2, 1, 3, 1);
    t4Test.setValue(3, 2, 2, 1, 1);
    t4Test.setValue(3, 2, 2, 2, 1);
    t4Test.setValue(3, 2, 2, 3, 1);
    t4Test.setValue(3, 2, 3, 1, 1);
    t4Test.setValue(3, 2, 3, 2, 1);
    t4Test.setValue(3, 2, 3, 3, 1);
    t4Test.setValue(3, 3, 1, 1, 1);
    t4Test.setValue(3, 3, 1, 2, 1);
    t4Test.setValue(3, 3, 1, 3, 1);
    t4Test.setValue(3, 3, 2, 1, 1);
    t4Test.setValue(3, 3, 2, 2, 1);
    t4Test.setValue(3, 3, 2, 3, 1);
    t4Test.setValue(3, 3, 3, 1, 1);
    t4Test.setValue(3, 3, 3, 2, 1);
    t4Test.setValue(3, 3, 3, 3, 1);

    iDev = new Tensor(4);
    iDev.setZero();
    iDev.setValue(1, 1, 1, 1, +2.0 / 3.0);
    iDev.setValue(2, 2, 1, 1, -1.0 / 3.0);
    iDev.setValue(3, 3, 1, 1, -1.0 / 3.0);
    iDev.setValue(1, 1, 2, 2, -1.0 / 3.0);
    iDev.setValue(2, 2, 2, 2, +2.0 / 3.0);
    iDev.setValue(3, 3, 2, 2, -1.0 / 3.0);
    iDev.setValue(1, 1, 3, 3, -1.0 / 3.0);
    iDev.setValue(2, 2, 3, 3, -1.0 / 3.0);
    iDev.setValue(3, 3, 3, 3, +2.0 / 3.0);
    iDev.setValue(1, 2, 1, 2, 1.0 / 2.0);
    iDev.setValue(2, 1, 1, 2, 1.0 / 2.0);
    iDev.setValue(3, 1, 1, 3, 1.0 / 2.0);
    iDev.setValue(1, 2, 2, 1, 1.0 / 2.0);
    iDev.setValue(2, 1, 2, 1, 1.0 / 2.0);
    iDev.setValue(3, 1, 3, 1, 1.0 / 2.0);
    iDev.setValue(1, 3, 1, 3, 1.0 / 2.0);
    iDev.setValue(2, 3, 2, 3, 1.0 / 2.0);
    iDev.setValue(3, 2, 2, 3, 1.0 / 2.0);
    iDev.setValue(1, 3, 3, 1, 1.0 / 2.0);
    iDev.setValue(2, 3, 3, 2, 1.0 / 2.0);
    iDev.setValue(3, 2, 3, 2, 1.0 / 2.0);
  }

  /**
   * Unit test symmetricIdentity, resulting in a fourth order tensor.
   */
  public void testSymmetricIdentity() {
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            if (i == j & k == l & j == k) {
              assertEquals("error", 1.0, tensor4Test.symmetricIdentity().getValue(i, j, k, l), 0.0);
            } else if (i == k & j == l | i == l & j == k) {
              assertEquals("error", 1.0 / 2.0, tensor4Test.symmetricIdentity().getValue(i, j, k, l), 0.0);
            } else {
              assertEquals("error", 0.0, tensor4Test.symmetricIdentity().getValue(i, j, k, l), 0.0);
            }
          }
        }
      }
    }
  }

  /**
   * Unit test volumetricIdentity, resulting in a fourth order tensor.
   */
  public void testVolumetricIdentity() {
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            if (i == j & k == l & j == k) {
              assertEquals("error", 1.0 / 3.0, tensor4Test.volumetricIdentity().getValue(i, j, k, l), 0.0);
            } else if (j != k & i == j & k == l) {
              assertEquals("error", 1.0 / 3.0, tensor4Test.volumetricIdentity().getValue(i, j, k, l), 0.0);
            } else {
              assertEquals("error", 0.0, tensor4Test.volumetricIdentity().getValue(i, j, k, l), 0.0);
            }
          }
        }
      }
    }
  }

  /**
   * Unit test deviatoricIdentity, resulting in a fourth order tensor.
   */
  public void testDeviatoricIdentity() {
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            if (i == j && k == l && j == k) {
              assertEquals("error", 2.0 / 3.0, tensor4Test.deviatoricIdentity().getValue(i, j, k, l), 0.001);
            } else if (i == j && k == l && j != k) {
              assertEquals("error", -1.0 / 3.0, tensor4Test.deviatoricIdentity().getValue(i, j, k, l), 0.001);
            } else if (i == k && j == l || i == l && j == k) {
              assertEquals("error", 1.0 / 2.0, tensor4Test.deviatoricIdentity().getValue(i, j, k, l), 0.001);
            } else {
              assertEquals("error", 0.0, tensor4Test.volumetricIdentity().getValue(i, j, k, l), 0.0);
            }
          }
        }
      }
    }
  }

  // Begin of the new methods performed by Wolenski!
  /**
   * Unit test (ijADDij) for tensorial product between...
   */
  public void testTensorijAddIj() {
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        if (i == j) {
          assertEquals("error", 3.0, t2Test.ijADDij(t2Test2).getValue(i, j), 0.0);
        } else if (i != j) {
          assertEquals("error", 1.0, t2Test.ijADDij(t2Test2).getValue(i, j), 0.0);
        }
      }
    }
  }

  /**
   * Unit test (ijklADDijkl) for tensorial product between...
   */
  public void testTensorijklAddIjkl() {
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            assertEquals("error", 2.0, t4Test.ijklADDijkl(t4Test).getValue(i, j, k, l), 0.0);
          }
        }
      }
    }
  }

  /**
   * Unit test (ijklSCALE) for tensorial product between...
   */
  public void testTensorijklScale() {
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            assertEquals("error", 2.0, t4Test.scale2(2.0 * 1.0).getValue(i, j, k, l), 0.0);
          }
        }
      }
    }
  }

  /**
   * Unit test (ijSCALE) for tensorial product between...
   */
  public void testTensorijScale() {
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        if (i == j) {
          assertEquals("error", 8.0, t2Test2.scale2(2.0 * 2.0).getValue(i, j), 0.0);
        } else {
          if (i != j) {
            assertEquals("error", 0.0, t2Test2.scale2(3.0).getValue(i, j), 0.0);
          }
        }
      }
    }
  }

  /**
   * Unit test (pijDOTpkl) for contraction between a third order tensor with
   * another third order tensor, resulting in a fourth order tensor.
   */
  public void testTensorpijDotPkl() {
    Tensor result = t3Test.pijDOTpkl(t3Test2);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            if (i == j & k == l & j == k) {
              assertEquals("error", 6.0, result.getValue(i, j, k, l), 0.0);
            } else if (i == j & k == l & j != k) {
              assertEquals("error", 6.0, result.getValue(i, j, k, l), 0.0);
            } else if (k == l & i != j) {
              assertEquals("error", 6.0, result.getValue(i, j, k, l), 0.0);
            } else {
              assertEquals("error", 0.0, result.getValue(i, j, k, l), 0.0);
            }
          }
        }
      }
    }
  }

  /**
   * Unit test (pijDOTp) for contraction between a third order tensor with
   * another firth order tensor, resulting in a second order tensor.
   */
  public void testTensorpijDotP() {
    Tensor result = t3Test2.pijDOTp(t1Test);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        if (i == j) {
          assertEquals("error", 6.0, result.getValue(i, j), 0.0);
        } else if (i != j) {
          assertEquals("error", 0.0, result.getValue(i, j), 0.0);
        }
      }
    }
  }

  /**
   * Unit test (iDOTijkl) for contraction between a firth order tensor with
   * another fourth order tensor, resulting in a third order tensor.
   */
  public void testTensoriDotIjkl() {
    Tensor result = t1Test.iDOTijkl(t4Test);
    for (int j = 1; j <= 3; j++) {
      for (int k = 1; k <= 3; k++) {
        for (int l = 1; l <= 3; l++) {
          if (j == k & k == l & j == l) {
            assertEquals("error", 3.0, result.getValue(j, k, l), 0.0);
          } else {
            assertEquals("error", 3.0, result.getValue(j, k, l), 0.0);
          }
        }
      }
    }
  }

  /**
   * Unit test (ijklDOTl) for contraction between a fourth order tensor with
   * another first order tensor, resulting in a third order tensor.
   */
  public void testTensorijklDotL() {
    Tensor result = t4Test.ijklDOT2l(t1Test);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          if (i == j & j == k & i == k) {
            assertEquals("error", 3.0, result.getValue(k, i, j), 0.0);
          } else {
            assertEquals("error", 3.0, result.getValue(k, i, j), 0.0);
          }
        }
      }
    }
  }

  /**
   * Unit test (pDOTp) for contraction between a first order tensor with another
   * firth order tensor, resulting in a zero order tensor.
   */
  public void testTensorpDotP() {
    Tensor result = t1Test.iDOTi(t1Test);
    assertEquals("error", 3.0, result.getValue(), 0.0);
  }

  /**
   * Unit test (ijDOTji) for contraction between a second order tensor with
   * another second order tensor, resulting in a zero order tensor.
   */
  public void testTensorijDotJi() {
    Tensor result = t2Test.ijDOTij(t2Test2);
    assertEquals("error", 6.0, result.getValue(), 0.0);
  }

  /**
   * Unit test (ijkDOTji) for contraction between a third order tensor with
   * another second order tensor, resulting in a first order tensor.
   */
  public void testTensorijkDotJi() {
    Tensor result = t3Test2.ijkDOTij(t2Test);
    for (int k = 1; k <= 3; k++) {
      assertEquals("error", 6.0, result.getValue(k), 0.0);
    }
  }

  /**
   * Unit test deviatoricFourOrderTensor, resulting in a fourth order tensor.
   */
  public void testDeviatoricFourOrderTensor() {
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            if (i == j & k == l & j == k) {
              assertEquals("error", 2.0 / 3.0, tensor4Test.deviatoricIdentity().getValue(i, j, k, l), 0.0);
            } else if (i == j & k == l & j != k) {
              assertEquals("error", -1.0 / 3.0, tensor4Test.deviatoricIdentity().getValue(i, j, k, l), 0.0);
            } else if (i == k & j == l | i == l & j == k) {
              assertEquals("error", 1.0 / 2.0, tensor4Test.deviatoricIdentity().getValue(i, j, k, l), 0.0);
            } else {
              assertEquals("error", 0.0, tensor4Test.volumetricIdentity().getValue(i, j, k, l), 0.0);
            }
          }
        }
      }
    }
  }
  // End of the new methods performed by Wolenski

  /**
   * Unit test (ijVECkl) for tensorial product between a second order tensor
   * with another second order tensor, resulting in a fourth order tensor.
   */
  public void testTensorijVecKl() {
    Tensor result1 = t2Test.ijVECkl(t2Test2);
    Tensor result2 = t2Test.ijVECkl(t2Test2);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            if (i == j && k == l) {
              assertEquals("error", result1.getValue(i, j, k, l), result2.getValue(i, j, k, l), 0.0);
            } else if (i != j && k != l) {
              assertEquals("error", result1.getValue(i, j, k, l), result2.getValue(i, j, k, l), 0.0);
            }
          }
        }
      }
    }
  }

  /**
   * Unit test (ijVECkl2) for tensorial product between a second order tensor
   * with another second order tensor, resulting in a fourth order tensor.
   */
  public void testTensorijVecKl2() {
    Tensor result = t2Test.ijVECkl(t2Test2);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            if (i == j && k == l) {
              assertEquals("error", 2.0, result.getValue(i, j, k, l), 0.0);
            } else if (i != j && k != l) {
              assertEquals("error", 0.0, result.getValue(i, j, k, l), 0.0);
            }
          }
        }
      }
    }
  }
}