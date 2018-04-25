/**
 * 
 */

package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import junit.framework.TestCase;

import org.junit.Before;
import org.junit.Test;

/**
 * MicroPolarSubTensorsTest.
 * @author Lapo Gori
 */
public class MicroPolarSubTensorsTest extends TestCase {

  /**
   * setUp.
   * @throws java.lang.Exception exception
   */
  @Before
  public void setUp() throws Exception {
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.analysisModel.MicroPolar#getSubTensor(br.ufmg.dees.insane.util.linearAlgebra.Tensor, int)}.
   */
  @Test
  public void testGetSubTensor() {

    System.out.println("------------------------------------------------- \n");
    System.out.println("Fourth-Order Sub-Tensors \n");
    System.out.println("TEST 1: Fourth-Order with Dimensions 6 6 6 6 \n");

    Tensor tn = new Tensor(4, 6);

    tn.setValue(1, 1, 1, 1, 1.0);
    tn.setValue(1, 1, 1, 2, 2.0);
    tn.setValue(1, 1, 1, 3, 3.0);
    tn.setValue(1, 1, 2, 1, 4.0);
    tn.setValue(1, 1, 2, 2, 5.0);
    tn.setValue(1, 1, 2, 3, 6.0);
    tn.setValue(1, 1, 3, 1, 7.0);
    tn.setValue(1, 1, 3, 2, 8.0);
    tn.setValue(1, 1, 3, 3, 9.0);

    tn.setValue(1, 2, 1, 1, 10.0);
    tn.setValue(1, 2, 1, 2, 11.0);
    tn.setValue(1, 2, 1, 3, 12.0);
    tn.setValue(1, 2, 2, 1, 13.0);
    tn.setValue(1, 2, 2, 2, 14.0);
    tn.setValue(1, 2, 2, 3, 15.0);
    tn.setValue(1, 2, 3, 1, 16.0);
    tn.setValue(1, 2, 3, 2, 17.0);
    tn.setValue(1, 2, 3, 3, 18.0);

    tn.setValue(4, 4, 4, 4, 101.0);
    tn.setValue(4, 4, 4, 5, 102.0);
    tn.setValue(4, 4, 4, 6, 103.0);
    tn.setValue(4, 4, 5, 4, 104.0);
    tn.setValue(4, 4, 5, 5, 105.0);
    tn.setValue(4, 4, 5, 6, 106.0);
    tn.setValue(4, 4, 6, 4, 107.0);
    tn.setValue(4, 4, 6, 5, 108.0);
    tn.setValue(4, 4, 6, 6, 109.0);

    tn.setValue(6, 6, 4, 4, 101.0);
    tn.setValue(6, 6, 4, 5, 102.0);
    tn.setValue(6, 6, 4, 6, 103.0);
    tn.setValue(6, 6, 5, 4, 104.0);
    tn.setValue(6, 6, 5, 5, 105.0);
    tn.setValue(6, 6, 5, 6, 106.0);
    tn.setValue(6, 6, 6, 4, 107.0);
    tn.setValue(6, 6, 6, 5, 108.0);
    tn.setValue(6, 6, 6, 6, 109.0);

    System.out.println("tn = " + tn);

    MicroPolarPlaneStress am = new MicroPolarPlaneStress();

    Tensor sub1 = am.getSubTensor(tn, 1);

    System.out.println("sub1 = " + sub1);

    assertEquals(1.0, sub1.getValue(1, 1, 1, 1), 0.0);
    assertEquals(2.0, sub1.getValue(1, 1, 1, 2), 0.0);
    assertEquals(3.0, sub1.getValue(1, 1, 1, 3), 0.0);
    assertEquals(4.0, sub1.getValue(1, 1, 2, 1), 0.0);
    assertEquals(5.0, sub1.getValue(1, 1, 2, 2), 0.0);
    assertEquals(6.0, sub1.getValue(1, 1, 2, 3), 0.0);
    assertEquals(7.0, sub1.getValue(1, 1, 3, 1), 0.0);
    assertEquals(8.0, sub1.getValue(1, 1, 3, 2), 0.0);
    assertEquals(9.0, sub1.getValue(1, 1, 3, 3), 0.0);

    assertEquals(10.0, sub1.getValue(1, 2, 1, 1), 0.0);
    assertEquals(11.0, sub1.getValue(1, 2, 1, 2), 0.0);
    assertEquals(12.0, sub1.getValue(1, 2, 1, 3), 0.0);
    assertEquals(13.0, sub1.getValue(1, 2, 2, 1), 0.0);
    assertEquals(14.0, sub1.getValue(1, 2, 2, 2), 0.0);
    assertEquals(15.0, sub1.getValue(1, 2, 2, 3), 0.0);
    assertEquals(16.0, sub1.getValue(1, 2, 3, 1), 0.0);
    assertEquals(17.0, sub1.getValue(1, 2, 3, 2), 0.0);
    assertEquals(18.0, sub1.getValue(1, 2, 3, 3), 0.0);

    Tensor sub2 = am.getSubTensor(tn, 2);

    System.out.println("sub2 = " + sub2);

    assertEquals(101.0, sub2.getValue(1, 1, 1, 1), 0.0);
    assertEquals(102.0, sub2.getValue(1, 1, 1, 2), 0.0);
    assertEquals(103.0, sub2.getValue(1, 1, 1, 3), 0.0);
    assertEquals(104.0, sub2.getValue(1, 1, 2, 1), 0.0);
    assertEquals(105.0, sub2.getValue(1, 1, 2, 2), 0.0);
    assertEquals(106.0, sub2.getValue(1, 1, 2, 3), 0.0);
    assertEquals(107.0, sub2.getValue(1, 1, 3, 1), 0.0);
    assertEquals(108.0, sub2.getValue(1, 1, 3, 2), 0.0);
    assertEquals(109.0, sub2.getValue(1, 1, 3, 3), 0.0);

    assertEquals(101.0, sub2.getValue(3, 3, 1, 1), 0.0);
    assertEquals(102.0, sub2.getValue(3, 3, 1, 2), 0.0);
    assertEquals(103.0, sub2.getValue(3, 3, 1, 3), 0.0);
    assertEquals(104.0, sub2.getValue(3, 3, 2, 1), 0.0);
    assertEquals(105.0, sub2.getValue(3, 3, 2, 2), 0.0);
    assertEquals(106.0, sub2.getValue(3, 3, 2, 3), 0.0);
    assertEquals(107.0, sub2.getValue(3, 3, 3, 1), 0.0);
    assertEquals(108.0, sub2.getValue(3, 3, 3, 2), 0.0);
    assertEquals(109.0, sub2.getValue(3, 3, 3, 3), 0.0);
  }

  @Test
  public void testGetSubTensor2() {

    System.out.println("------------------------------------------------- \n");
    System.out.println("Second-Order Sub-Tensors \n");
    System.out.println("TEST 1: Second-Order with Dimensions 6 6 \n");

    Tensor tn = new Tensor(2, 6);

    tn.setValue(1, 1, 1);
    tn.setValue(1, 2, 2);
    tn.setValue(1, 3, 3);
    tn.setValue(2, 1, 4);
    tn.setValue(2, 2, 5);
    tn.setValue(2, 3, 6);
    tn.setValue(3, 1, 7);
    tn.setValue(3, 2, 8);
    tn.setValue(3, 3, 9);

    tn.setValue(4, 4, 10);
    tn.setValue(4, 5, 11);
    tn.setValue(4, 6, 12);
    tn.setValue(5, 4, 13);
    tn.setValue(5, 5, 14);
    tn.setValue(5, 6, 15);
    tn.setValue(6, 4, 16);
    tn.setValue(6, 5, 17);
    tn.setValue(6, 6, 18);

    System.out.println("tn = " + tn);

    MicroPolarPlaneStress am = new MicroPolarPlaneStress();

    Tensor sub1 = am.getSubTensor(tn, 1);

    System.out.println("sub1 = " + sub1);

    assertEquals(1.0, sub1.getValue(1, 1), 0.0);
    assertEquals(2.0, sub1.getValue(1, 2), 0.0);
    assertEquals(3.0, sub1.getValue(1, 3), 0.0);
    assertEquals(4.0, sub1.getValue(2, 1), 0.0);
    assertEquals(5.0, sub1.getValue(2, 2), 0.0);
    assertEquals(6.0, sub1.getValue(2, 3), 0.0);
    assertEquals(7.0, sub1.getValue(3, 1), 0.0);
    assertEquals(8.0, sub1.getValue(3, 2), 0.0);
    assertEquals(9.0, sub1.getValue(3, 3), 0.0);

    Tensor sub2 = am.getSubTensor(tn, 2);

    System.out.println("sub2 = " + sub2);

    assertEquals(10.0, sub2.getValue(1, 1), 0.0);
    assertEquals(11.0, sub2.getValue(1, 2), 0.0);
    assertEquals(12.0, sub2.getValue(1, 3), 0.0);
    assertEquals(13.0, sub2.getValue(2, 1), 0.0);
    assertEquals(14.0, sub2.getValue(2, 2), 0.0);
    assertEquals(15.0, sub2.getValue(2, 3), 0.0);
    assertEquals(16.0, sub2.getValue(3, 1), 0.0);
    assertEquals(17.0, sub2.getValue(3, 2), 0.0);
    assertEquals(18.0, sub2.getValue(3, 3), 0.0);
  }

  @Test
  public void testSetSubTensor() {

    System.out.println("------------------------------------------------- \n");
    System.out.println("Second-Order Sub-Tensors \n");
    System.out.println("TEST 1: Second-Order with Dimensions 3 to second-order of dimension 6 \n");

    Tensor tn = new Tensor(2, 3);

    tn.setValue(1, 1, 1.0);
    tn.setValue(1, 2, 2.0);
    tn.setValue(1, 3, 3.0);
    tn.setValue(2, 1, 4.0);
    tn.setValue(2, 2, 5.0);
    tn.setValue(2, 3, 6.0);
    tn.setValue(3, 1, 7.0);
    tn.setValue(3, 2, 8.0);
    tn.setValue(3, 3, 9.0);

    System.out.println("tn = " + tn);

    MicroPolarPlaneStress am = new MicroPolarPlaneStress();
    Tensor global1 = new Tensor(2, 6);
    am.setSubTensor(global1, tn, 1);
    System.out.println("global1 = " + global1);

    assertEquals(1.0, global1.getValue(1, 1), 0.0);
    assertEquals(2.0, global1.getValue(1, 2), 0.0);
    assertEquals(3.0, global1.getValue(1, 3), 0.0);
    assertEquals(4.0, global1.getValue(2, 1), 0.0);
    assertEquals(5.0, global1.getValue(2, 2), 0.0);
    assertEquals(6.0, global1.getValue(2, 3), 0.0);
    assertEquals(7.0, global1.getValue(3, 1), 0.0);
    assertEquals(8.0, global1.getValue(3, 2), 0.0);
    assertEquals(9.0, global1.getValue(3, 3), 0.0);

    am.setSubTensor(global1, tn, 2);
    System.out.println("global1 = " + global1);

    assertEquals(1.0, global1.getValue(4, 4), 0.0);
    assertEquals(2.0, global1.getValue(4, 5), 0.0);
    assertEquals(3.0, global1.getValue(4, 6), 0.0);
    assertEquals(4.0, global1.getValue(5, 4), 0.0);
    assertEquals(5.0, global1.getValue(5, 5), 0.0);
    assertEquals(6.0, global1.getValue(5, 6), 0.0);
    assertEquals(7.0, global1.getValue(6, 4), 0.0);
    assertEquals(8.0, global1.getValue(6, 5), 0.0);
    assertEquals(9.0, global1.getValue(6, 6), 0.0);

  }

  @Test
  public void testSetSubTensor2() {

    System.out.println("------------------------------------------------- \n");
    System.out.println("Fourth-Order Sub-Tensors \n");
    System.out.println("TEST 1: Fourth-Order with Dimensions 3 to Fourth-order of dimension 6 \n");

    Tensor tn = new Tensor(4, 3);

    tn.setValue(1, 1, 1, 1, 1.0);
    tn.setValue(1, 1, 1, 2, 2.0);
    tn.setValue(1, 1, 1, 3, 3.0);
    tn.setValue(1, 1, 2, 1, 4.0);
    tn.setValue(1, 1, 2, 2, 5.0);
    tn.setValue(1, 1, 2, 3, 6.0);
    tn.setValue(1, 1, 3, 1, 7.0);
    tn.setValue(1, 1, 3, 2, 8.0);
    tn.setValue(1, 1, 3, 3, 9.0);

    tn.setValue(1, 3, 1, 1, 10.0);
    tn.setValue(1, 3, 1, 2, 11.0);
    tn.setValue(1, 3, 1, 3, 12.0);
    tn.setValue(1, 3, 2, 1, 13.0);
    tn.setValue(1, 3, 2, 2, 14.0);
    tn.setValue(1, 3, 2, 3, 15.0);
    tn.setValue(1, 3, 3, 1, 16.0);
    tn.setValue(1, 3, 3, 2, 17.0);
    tn.setValue(1, 3, 3, 3, 18.0);

    System.out.println("tn = " + tn);

    MicroPolarPlaneStress am = new MicroPolarPlaneStress();
    Tensor global1 = new Tensor(4, 6);
    am.setSubTensor(global1, tn, 1);
    System.out.println("global1 = " + global1);

    assertEquals(1.0, global1.getValue(1, 1, 1, 1), 0.0);
    assertEquals(2.0, global1.getValue(1, 1, 1, 2), 0.0);
    assertEquals(3.0, global1.getValue(1, 1, 1, 3), 0.0);
    assertEquals(4.0, global1.getValue(1, 1, 2, 1), 0.0);
    assertEquals(5.0, global1.getValue(1, 1, 2, 2), 0.0);
    assertEquals(6.0, global1.getValue(1, 1, 2, 3), 0.0);
    assertEquals(7.0, global1.getValue(1, 1, 3, 1), 0.0);
    assertEquals(8.0, global1.getValue(1, 1, 3, 2), 0.0);
    assertEquals(9.0, global1.getValue(1, 1, 3, 3), 0.0);

    assertEquals(10.0, global1.getValue(1, 3, 1, 1), 0.0);
    assertEquals(11.0, global1.getValue(1, 3, 1, 2), 0.0);
    assertEquals(12.0, global1.getValue(1, 3, 1, 3), 0.0);
    assertEquals(13.0, global1.getValue(1, 3, 2, 1), 0.0);
    assertEquals(14.0, global1.getValue(1, 3, 2, 2), 0.0);
    assertEquals(15.0, global1.getValue(1, 3, 2, 3), 0.0);
    assertEquals(16.0, global1.getValue(1, 3, 3, 1), 0.0);
    assertEquals(17.0, global1.getValue(1, 3, 3, 2), 0.0);
    assertEquals(18.0, global1.getValue(1, 3, 3, 3), 0.0);

    am.setSubTensor(global1, tn, 2);
    System.out.println("global1 = " + global1);

    assertEquals(1.0, global1.getValue(4, 4, 4, 4), 0.0);
    assertEquals(2.0, global1.getValue(4, 4, 4, 5), 0.0);
    assertEquals(3.0, global1.getValue(4, 4, 4, 6), 0.0);
    assertEquals(4.0, global1.getValue(4, 4, 5, 4), 0.0);
    assertEquals(5.0, global1.getValue(4, 4, 5, 5), 0.0);
    assertEquals(6.0, global1.getValue(4, 4, 5, 6), 0.0);
    assertEquals(7.0, global1.getValue(4, 4, 6, 4), 0.0);
    assertEquals(8.0, global1.getValue(4, 4, 6, 5), 0.0);
    assertEquals(9.0, global1.getValue(4, 4, 6, 6), 0.0);

    assertEquals(10.0, global1.getValue(4, 6, 4, 4), 0.0);
    assertEquals(11.0, global1.getValue(4, 6, 4, 5), 0.0);
    assertEquals(12.0, global1.getValue(4, 6, 4, 6), 0.0);
    assertEquals(13.0, global1.getValue(4, 6, 5, 4), 0.0);
    assertEquals(14.0, global1.getValue(4, 6, 5, 5), 0.0);
    assertEquals(15.0, global1.getValue(4, 6, 5, 6), 0.0);
    assertEquals(16.0, global1.getValue(4, 6, 6, 4), 0.0);
    assertEquals(17.0, global1.getValue(4, 6, 6, 5), 0.0);
    assertEquals(18.0, global1.getValue(4, 6, 6, 6), 0.0);

  }

}