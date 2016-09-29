<<<<<<< HEAD
<<<<<<< HEAD
/**
 * 
 */

package br.ufmg.dees.insane.util.linearalgebra;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;

/**
 * @author lapo
 *
 */
public class TensorTestSubTensors {

  /**
   * @throws java.lang.Exception
   */
  @Before
  public void setUp() throws Exception {
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#getSubTensor(br.ufmg.dees.insane.util.linearalgebra.Tensor, int[], int[])}.
   */
  @Test
  public void testGetSubTensor() {

    System.out.println("------------------------------------------------- \n");
    System.out.println("Second-Order Sub-Tensors \n");
    System.out.println("TEST 1: Second-Order with Dimension Six (micro-polar) \n");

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

    int[] initialInd = { 1, 1 };
    int[] finalInd = { 3, 3 };

    Tensor sub1 = tn.getSubTensor(initialInd, finalInd);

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

    int[] initialInd2 = { 4, 4 };
    int[] finalInd2 = { 6, 6 };

    Tensor sub2 = tn.getSubTensor(initialInd2, finalInd2);

    System.out.println("sub1 = " + sub2);

    assertEquals(10.0, sub2.getValue(1, 1), 0.0);
    assertEquals(11.0, sub2.getValue(1, 2), 0.0);
    assertEquals(12.0, sub2.getValue(1, 3), 0.0);
    assertEquals(13.0, sub2.getValue(2, 1), 0.0);
    assertEquals(14.0, sub2.getValue(2, 2), 0.0);
    assertEquals(15.0, sub2.getValue(2, 3), 0.0);
    assertEquals(16.0, sub2.getValue(3, 1), 0.0);
    assertEquals(17.0, sub2.getValue(3, 2), 0.0);
    assertEquals(18.0, sub2.getValue(3, 3), 0.0);

    System.out.println("TEST 2: Second-Order with Dimension 4  \n");

    tn = new Tensor(2, 4);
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

    System.out.println("tn = " + tn);

    int[] initialInd3 = { 1, 1 };
    int[] finalInd3 = { 3, 3 };

    Tensor sub3 = tn.getSubTensor(initialInd3, finalInd3);

    System.out.println("sub3 = " + sub3);

    assertEquals(1.0, sub3.getValue(1, 1), 0.0);
    assertEquals(2.0, sub3.getValue(1, 2), 0.0);
    assertEquals(3.0, sub3.getValue(1, 3), 0.0);
    assertEquals(4.0, sub3.getValue(2, 1), 0.0);
    assertEquals(5.0, sub3.getValue(2, 2), 0.0);
    assertEquals(6.0, sub3.getValue(2, 3), 0.0);
    assertEquals(7.0, sub3.getValue(3, 1), 0.0);
    assertEquals(8.0, sub3.getValue(3, 2), 0.0);
    assertEquals(9.0, sub3.getValue(3, 3), 0.0);

    int[] initialInd4 = { 4, 4 };
    int[] finalInd4 = { 4, 4 };

    Tensor sub4 = tn.getSubTensor(initialInd4, finalInd4);

    System.out.println("sub4 = " + sub4);
    assertEquals(10.0, sub4.getValue(1, 1), 0.0);

  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#getSubTensor(br.ufmg.dees.insane.util.linearalgebra.Tensor, int[], int[])}.
   */
  @Test
  public void testGetSubTensor2() {

    System.out.println("------------------------------------------------- \n");
    System.out.println("Fourth-Order Sub-Tensors \n");
    System.out.println("TEST 1: Fourth-Order with Dimensions 4 4 4 4 \n");

    int[] tnDimension = { 4, 4, 4, 4 };
    Tensor tn = new Tensor(4, tnDimension);

    tn.setValue(1, 1, 1, 1, 1.0);
    tn.setValue(1, 1, 1, 2, 2.0);
    tn.setValue(1, 1, 1, 3, 3.0);
    tn.setValue(1, 1, 2, 1, 4.0);
    tn.setValue(1, 1, 2, 2, 5.0);
    tn.setValue(1, 1, 2, 3, 6.0);
    tn.setValue(1, 1, 3, 1, 7.0);
    tn.setValue(1, 1, 3, 2, 8.0);
    tn.setValue(1, 1, 3, 3, 9.0);
    tn.setValue(1, 1, 4, 4, 101.0);

    tn.setValue(1, 2, 1, 1, 10.0);
    tn.setValue(1, 2, 1, 2, 11.0);
    tn.setValue(1, 2, 1, 3, 12.0);
    tn.setValue(1, 2, 2, 1, 13.0);
    tn.setValue(1, 2, 2, 2, 14.0);
    tn.setValue(1, 2, 2, 3, 15.0);
    tn.setValue(1, 2, 3, 1, 16.0);
    tn.setValue(1, 2, 3, 2, 17.0);
    tn.setValue(1, 2, 3, 3, 18.0);
    tn.setValue(1, 2, 4, 4, 102.0);

    tn.setValue(2, 1, 1, 1, 19.0);
    tn.setValue(2, 1, 1, 2, 20.0);
    tn.setValue(2, 1, 1, 3, 21.0);
    tn.setValue(2, 1, 2, 1, 22.0);
    tn.setValue(2, 1, 2, 2, 23.0);
    tn.setValue(2, 1, 2, 3, 24.0);
    tn.setValue(2, 1, 3, 1, 25.0);
    tn.setValue(2, 1, 3, 2, 26.0);
    tn.setValue(2, 1, 3, 3, 27.0);
    tn.setValue(2, 1, 4, 4, 103.0);

    tn.setValue(2, 2, 1, 1, 28.0);
    tn.setValue(2, 2, 1, 2, 29.0);
    tn.setValue(2, 2, 1, 3, 30.0);
    tn.setValue(2, 2, 2, 1, 31.0);
    tn.setValue(2, 2, 2, 2, 32.0);
    tn.setValue(2, 2, 2, 3, 33.0);
    tn.setValue(2, 2, 3, 1, 34.0);
    tn.setValue(2, 2, 3, 2, 35.0);
    tn.setValue(2, 2, 3, 3, 36.0);
    tn.setValue(2, 2, 4, 4, 104.0);

    tn.setValue(4, 4, 4, 4, 105);

    System.out.println("tn = " + tn);

    int[] initialInd = { 1, 1, 1, 1 };
    int[] finalInd = { 3, 3, 3, 3 };

    Tensor sub1 = tn.getSubTensor(initialInd, finalInd);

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

    assertEquals(19.0, sub1.getValue(2, 1, 1, 1), 0.0);
    assertEquals(20.0, sub1.getValue(2, 1, 1, 2), 0.0);
    assertEquals(21.0, sub1.getValue(2, 1, 1, 3), 0.0);
    assertEquals(22.0, sub1.getValue(2, 1, 2, 1), 0.0);
    assertEquals(23.0, sub1.getValue(2, 1, 2, 2), 0.0);
    assertEquals(24.0, sub1.getValue(2, 1, 2, 3), 0.0);
    assertEquals(25.0, sub1.getValue(2, 1, 3, 1), 0.0);
    assertEquals(26.0, sub1.getValue(2, 1, 3, 2), 0.0);
    assertEquals(27.0, sub1.getValue(2, 1, 3, 3), 0.0);

    assertEquals(28.0, sub1.getValue(2, 2, 1, 1), 0.0);
    assertEquals(29.0, sub1.getValue(2, 2, 1, 2), 0.0);
    assertEquals(30.0, sub1.getValue(2, 2, 1, 3), 0.0);
    assertEquals(31.0, sub1.getValue(2, 2, 2, 1), 0.0);
    assertEquals(32.0, sub1.getValue(2, 2, 2, 2), 0.0);
    assertEquals(33.0, sub1.getValue(2, 2, 2, 3), 0.0);
    assertEquals(34.0, sub1.getValue(2, 2, 3, 1), 0.0);
    assertEquals(35.0, sub1.getValue(2, 2, 3, 2), 0.0);
    assertEquals(36.0, sub1.getValue(2, 2, 3, 3), 0.0);

    int[] initialInd2 = { 4, 4, 4, 4 };
    int[] finalInd2 = { 4, 4, 4, 4 };

    Tensor sub2 = tn.getSubTensor(initialInd2, finalInd2);

    System.out.println("sub2 = " + sub2);

    assertEquals(105.0, sub2.getValue(1, 1, 1, 1), 0.0);
  }

  @Test
  public void testSetSubTensor() {

    System.out.println("------------------------------------------------- \n");
    System.out.println("Second-Order Sub-Tensors \n");
    System.out.println("TEST 1: Second-Order tensor with dimension 3 to second-order tensor with dimension 6 \n");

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

    int[] initialInd = { 1, 1 };
    int[] finalInd = { 3, 3 };

    Tensor global1 = new Tensor(2, 6);
    global1.setSubTensor(tn, initialInd, finalInd);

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

    int[] initialInd2 = { 4, 4 };
    int[] finalInd2 = { 6, 6 };

    Tensor global2 = new Tensor(2, 6);
    global2.setSubTensor(tn, initialInd2, finalInd2);

    System.out.println("global2 = " + global2);

    assertEquals(1.0, global2.getValue(4, 4), 0.0);
    assertEquals(2.0, global2.getValue(4, 5), 0.0);
    assertEquals(3.0, global2.getValue(4, 6), 0.0);
    assertEquals(4.0, global2.getValue(5, 4), 0.0);
    assertEquals(5.0, global2.getValue(5, 5), 0.0);
    assertEquals(6.0, global2.getValue(5, 6), 0.0);
    assertEquals(7.0, global2.getValue(6, 4), 0.0);
    assertEquals(8.0, global2.getValue(6, 5), 0.0);
    assertEquals(9.0, global2.getValue(6, 6), 0.0);

  }

  @Test
  public void testSetSubTensor2() {

    System.out.println("------------------------------------------------- \n");
    System.out.println("Fourth-Order Sub-Tensors \n");
    System.out.println("TEST 1: Fourth-Order tensor with dimension 3 to Fourth-order tensor with dimension 6 \n");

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

    int[] initialInd = { 1, 1, 1, 1 };
    int[] finalInd = { 3, 3, 3, 3 };

    Tensor global1 = new Tensor(4, 6);
    global1.setSubTensor(tn, initialInd, finalInd);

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

    int[] initialInd2 = { 4, 4, 4, 4 };
    int[] finalInd2 = { 6, 6, 6, 6 };

    Tensor global2 = new Tensor(4, 6);
    global2.setSubTensor(tn, initialInd2, finalInd2);

    System.out.println("global2 = " + global2);

    assertEquals(1.0, global2.getValue(4, 4, 4, 4), 0.0);
    assertEquals(2.0, global2.getValue(4, 4, 4, 5), 0.0);
    assertEquals(3.0, global2.getValue(4, 4, 4, 6), 0.0);
    assertEquals(4.0, global2.getValue(4, 4, 5, 4), 0.0);
    assertEquals(5.0, global2.getValue(4, 4, 5, 5), 0.0);
    assertEquals(6.0, global2.getValue(4, 4, 5, 6), 0.0);
    assertEquals(7.0, global2.getValue(4, 4, 6, 4), 0.0);
    assertEquals(8.0, global2.getValue(4, 4, 6, 5), 0.0);
    assertEquals(9.0, global2.getValue(4, 4, 6, 6), 0.0);

    assertEquals(10.0, global2.getValue(4, 6, 4, 4), 0.0);
    assertEquals(11.0, global2.getValue(4, 6, 4, 5), 0.0);
    assertEquals(12.0, global2.getValue(4, 6, 4, 6), 0.0);
    assertEquals(13.0, global2.getValue(4, 6, 5, 4), 0.0);
    assertEquals(14.0, global2.getValue(4, 6, 5, 5), 0.0);
    assertEquals(15.0, global2.getValue(4, 6, 5, 6), 0.0);
    assertEquals(16.0, global2.getValue(4, 6, 6, 4), 0.0);
    assertEquals(17.0, global2.getValue(4, 6, 6, 5), 0.0);
    assertEquals(18.0, global2.getValue(4, 6, 6, 6), 0.0);

  }

}
=======
=======
>>>>>>> refs/heads/style
package br.ufmg.dees.insane.util.linearalgebra;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;

/**
 * @author lapo
 *
 */
public class TensorTestSubTensors {

  /**
   * @throws java.lang.Exception
   */
  @Before
  public void setUp() throws Exception {
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#getSubTensor(br.ufmg.dees.insane.util.linearalgebra.Tensor, int[], int[])}.
   */
  @Test
  public void testGetSubTensor() {

    System.out.println("------------------------------------------------- \n");
    System.out.println("Second-Order Sub-Tensors \n");
    System.out.println("TEST 1: Second-Order with Dimension Six (micro-polar) \n");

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

    int[] initialInd = { 1, 1 };
    int[] finalInd = { 3, 3 };

    Tensor sub1 = tn.getSubTensor(initialInd, finalInd);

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

    int[] initialInd2 = { 4, 4 };
    int[] finalInd2 = { 6, 6 };

    Tensor sub2 = tn.getSubTensor(initialInd2, finalInd2);

    System.out.println("sub1 = " + sub2);

    assertEquals(10.0, sub2.getValue(1, 1), 0.0);
    assertEquals(11.0, sub2.getValue(1, 2), 0.0);
    assertEquals(12.0, sub2.getValue(1, 3), 0.0);
    assertEquals(13.0, sub2.getValue(2, 1), 0.0);
    assertEquals(14.0, sub2.getValue(2, 2), 0.0);
    assertEquals(15.0, sub2.getValue(2, 3), 0.0);
    assertEquals(16.0, sub2.getValue(3, 1), 0.0);
    assertEquals(17.0, sub2.getValue(3, 2), 0.0);
    assertEquals(18.0, sub2.getValue(3, 3), 0.0);

    System.out.println("TEST 2: Second-Order with Dimension 4  \n");

    tn = new Tensor(2, 4);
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

    System.out.println("tn = " + tn);

    int[] initialInd3 = { 1, 1 };
    int[] finalInd3 = { 3, 3 };

    Tensor sub3 = tn.getSubTensor(initialInd3, finalInd3);

    System.out.println("sub3 = " + sub3);

    assertEquals(1.0, sub3.getValue(1, 1), 0.0);
    assertEquals(2.0, sub3.getValue(1, 2), 0.0);
    assertEquals(3.0, sub3.getValue(1, 3), 0.0);
    assertEquals(4.0, sub3.getValue(2, 1), 0.0);
    assertEquals(5.0, sub3.getValue(2, 2), 0.0);
    assertEquals(6.0, sub3.getValue(2, 3), 0.0);
    assertEquals(7.0, sub3.getValue(3, 1), 0.0);
    assertEquals(8.0, sub3.getValue(3, 2), 0.0);
    assertEquals(9.0, sub3.getValue(3, 3), 0.0);

    int[] initialInd4 = { 4, 4 };
    int[] finalInd4 = { 4, 4 };

    Tensor sub4 = tn.getSubTensor(initialInd4, finalInd4);

    System.out.println("sub4 = " + sub4);
    assertEquals(10.0, sub4.getValue(1, 1), 0.0);

  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#getSubTensor(br.ufmg.dees.insane.util.linearalgebra.Tensor, int[], int[])}.
   */
  @Test
  public void testGetSubTensor2() {

    System.out.println("------------------------------------------------- \n");
    System.out.println("Fourth-Order Sub-Tensors \n");
    System.out.println("TEST 1: Fourth-Order with Dimensions 4 4 4 4 \n");

    int[] tnDimension = { 4, 4, 4, 4 };
    Tensor tn = new Tensor(4, tnDimension);

    tn.setValue(1, 1, 1, 1, 1.0);
    tn.setValue(1, 1, 1, 2, 2.0);
    tn.setValue(1, 1, 1, 3, 3.0);
    tn.setValue(1, 1, 2, 1, 4.0);
    tn.setValue(1, 1, 2, 2, 5.0);
    tn.setValue(1, 1, 2, 3, 6.0);
    tn.setValue(1, 1, 3, 1, 7.0);
    tn.setValue(1, 1, 3, 2, 8.0);
    tn.setValue(1, 1, 3, 3, 9.0);
    tn.setValue(1, 1, 4, 4, 101.0);

    tn.setValue(1, 2, 1, 1, 10.0);
    tn.setValue(1, 2, 1, 2, 11.0);
    tn.setValue(1, 2, 1, 3, 12.0);
    tn.setValue(1, 2, 2, 1, 13.0);
    tn.setValue(1, 2, 2, 2, 14.0);
    tn.setValue(1, 2, 2, 3, 15.0);
    tn.setValue(1, 2, 3, 1, 16.0);
    tn.setValue(1, 2, 3, 2, 17.0);
    tn.setValue(1, 2, 3, 3, 18.0);
    tn.setValue(1, 2, 4, 4, 102.0);

    tn.setValue(2, 1, 1, 1, 19.0);
    tn.setValue(2, 1, 1, 2, 20.0);
    tn.setValue(2, 1, 1, 3, 21.0);
    tn.setValue(2, 1, 2, 1, 22.0);
    tn.setValue(2, 1, 2, 2, 23.0);
    tn.setValue(2, 1, 2, 3, 24.0);
    tn.setValue(2, 1, 3, 1, 25.0);
    tn.setValue(2, 1, 3, 2, 26.0);
    tn.setValue(2, 1, 3, 3, 27.0);
    tn.setValue(2, 1, 4, 4, 103.0);

    tn.setValue(2, 2, 1, 1, 28.0);
    tn.setValue(2, 2, 1, 2, 29.0);
    tn.setValue(2, 2, 1, 3, 30.0);
    tn.setValue(2, 2, 2, 1, 31.0);
    tn.setValue(2, 2, 2, 2, 32.0);
    tn.setValue(2, 2, 2, 3, 33.0);
    tn.setValue(2, 2, 3, 1, 34.0);
    tn.setValue(2, 2, 3, 2, 35.0);
    tn.setValue(2, 2, 3, 3, 36.0);
    tn.setValue(2, 2, 4, 4, 104.0);

    tn.setValue(4, 4, 4, 4, 105);

    System.out.println("tn = " + tn);

    int[] initialInd = { 1, 1, 1, 1 };
    int[] finalInd = { 3, 3, 3, 3 };

    Tensor sub1 = tn.getSubTensor(initialInd, finalInd);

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

    assertEquals(19.0, sub1.getValue(2, 1, 1, 1), 0.0);
    assertEquals(20.0, sub1.getValue(2, 1, 1, 2), 0.0);
    assertEquals(21.0, sub1.getValue(2, 1, 1, 3), 0.0);
    assertEquals(22.0, sub1.getValue(2, 1, 2, 1), 0.0);
    assertEquals(23.0, sub1.getValue(2, 1, 2, 2), 0.0);
    assertEquals(24.0, sub1.getValue(2, 1, 2, 3), 0.0);
    assertEquals(25.0, sub1.getValue(2, 1, 3, 1), 0.0);
    assertEquals(26.0, sub1.getValue(2, 1, 3, 2), 0.0);
    assertEquals(27.0, sub1.getValue(2, 1, 3, 3), 0.0);

    assertEquals(28.0, sub1.getValue(2, 2, 1, 1), 0.0);
    assertEquals(29.0, sub1.getValue(2, 2, 1, 2), 0.0);
    assertEquals(30.0, sub1.getValue(2, 2, 1, 3), 0.0);
    assertEquals(31.0, sub1.getValue(2, 2, 2, 1), 0.0);
    assertEquals(32.0, sub1.getValue(2, 2, 2, 2), 0.0);
    assertEquals(33.0, sub1.getValue(2, 2, 2, 3), 0.0);
    assertEquals(34.0, sub1.getValue(2, 2, 3, 1), 0.0);
    assertEquals(35.0, sub1.getValue(2, 2, 3, 2), 0.0);
    assertEquals(36.0, sub1.getValue(2, 2, 3, 3), 0.0);

    int[] initialInd2 = { 4, 4, 4, 4 };
    int[] finalInd2 = { 4, 4, 4, 4 };

    Tensor sub2 = tn.getSubTensor(initialInd2, finalInd2);

    System.out.println("sub2 = " + sub2);

    assertEquals(105.0, sub2.getValue(1, 1, 1, 1), 0.0);
  }

  @Test
  public void testSetSubTensor() {

    System.out.println("------------------------------------------------- \n");
    System.out.println("Second-Order Sub-Tensors \n");
    System.out.println("TEST 1: Second-Order tensor with dimension 3 to second-order tensor with dimension 6 \n");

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

    int[] initialInd = { 1, 1 };
    int[] finalInd = { 3, 3 };

    Tensor global1 = new Tensor(2, 6);
    global1.setSubTensor(tn, initialInd, finalInd);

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

    int[] initialInd2 = { 4, 4 };
    int[] finalInd2 = { 6, 6 };

    Tensor global2 = new Tensor(2, 6);
    global2.setSubTensor(tn, initialInd2, finalInd2);

    System.out.println("global2 = " + global2);

    assertEquals(1.0, global2.getValue(4, 4), 0.0);
    assertEquals(2.0, global2.getValue(4, 5), 0.0);
    assertEquals(3.0, global2.getValue(4, 6), 0.0);
    assertEquals(4.0, global2.getValue(5, 4), 0.0);
    assertEquals(5.0, global2.getValue(5, 5), 0.0);
    assertEquals(6.0, global2.getValue(5, 6), 0.0);
    assertEquals(7.0, global2.getValue(6, 4), 0.0);
    assertEquals(8.0, global2.getValue(6, 5), 0.0);
    assertEquals(9.0, global2.getValue(6, 6), 0.0);

  }

  @Test
  public void testSetSubTensor2() {

    System.out.println("------------------------------------------------- \n");
    System.out.println("Fourth-Order Sub-Tensors \n");
    System.out.println("TEST 1: Fourth-Order tensor with dimension 3 to Fourth-order tensor with dimension 6 \n");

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

    int[] initialInd = { 1, 1, 1, 1 };
    int[] finalInd = { 3, 3, 3, 3 };

    Tensor global1 = new Tensor(4, 6);
    global1.setSubTensor(tn, initialInd, finalInd);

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

    int[] initialInd2 = { 4, 4, 4, 4 };
    int[] finalInd2 = { 6, 6, 6, 6 };

    Tensor global2 = new Tensor(4, 6);
    global2.setSubTensor(tn, initialInd2, finalInd2);

    System.out.println("global2 = " + global2);

    assertEquals(1.0, global2.getValue(4, 4, 4, 4), 0.0);
    assertEquals(2.0, global2.getValue(4, 4, 4, 5), 0.0);
    assertEquals(3.0, global2.getValue(4, 4, 4, 6), 0.0);
    assertEquals(4.0, global2.getValue(4, 4, 5, 4), 0.0);
    assertEquals(5.0, global2.getValue(4, 4, 5, 5), 0.0);
    assertEquals(6.0, global2.getValue(4, 4, 5, 6), 0.0);
    assertEquals(7.0, global2.getValue(4, 4, 6, 4), 0.0);
    assertEquals(8.0, global2.getValue(4, 4, 6, 5), 0.0);
    assertEquals(9.0, global2.getValue(4, 4, 6, 6), 0.0);

    assertEquals(10.0, global2.getValue(4, 6, 4, 4), 0.0);
    assertEquals(11.0, global2.getValue(4, 6, 4, 5), 0.0);
    assertEquals(12.0, global2.getValue(4, 6, 4, 6), 0.0);
    assertEquals(13.0, global2.getValue(4, 6, 5, 4), 0.0);
    assertEquals(14.0, global2.getValue(4, 6, 5, 5), 0.0);
    assertEquals(15.0, global2.getValue(4, 6, 5, 6), 0.0);
    assertEquals(16.0, global2.getValue(4, 6, 6, 4), 0.0);
    assertEquals(17.0, global2.getValue(4, 6, 6, 5), 0.0);
    assertEquals(18.0, global2.getValue(4, 6, 6, 6), 0.0);

  }

}
>>>>>>> refs/heads/style
