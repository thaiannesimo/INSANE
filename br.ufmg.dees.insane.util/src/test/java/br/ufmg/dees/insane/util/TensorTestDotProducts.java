<<<<<<< HEAD
/**
 * 
 */

package br.ufmg.dees.insane.util;

import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import junit.framework.TestCase;

/**
 * @author lapo
 *
 */
public class TensorTestDotProducts extends TestCase {

  /*
   * (non-Javadoc)
   * 
   * @see junit.framework.TestCase#setUp()
   */
  protected void setUp() throws Exception {
    super.setUp();
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#iDOTi(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIDOTiTensor() {

    System.out.println("-------------------------------------------------");
    System.out.println("TEST: iDOTi");

    Tensor a = new Tensor(1, 4);
    a.setValue(1, 1.0);
    a.setValue(2, 2.0);
    a.setValue(3, 3.0);
    a.setValue(4, 4.0);
    Tensor b = new Tensor(1, 4);
    b.setValue(1, 5.0);
    b.setValue(2, 6.0);
    b.setValue(3, 7.0);
    b.setValue(4, 8.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + a.iDOTi(b) + " ");
    System.out.println("-------------------------------------------------");

    assertEquals(70.0, a.iDOTi(b).getValue(), 0.0);

  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#iDOTij(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIDOTijTensor() {

    System.out.println("-------------------------------------------------");
    System.out.println("TEST: iDOTij");

    Tensor a = new Tensor(1, 4);
    a.setValue(1, 1.0);
    a.setValue(2, 2.0);
    a.setValue(3, 1.0);
    a.setValue(4, 3.0);
    int[] dim = { 4, 2 };
    Tensor b = new Tensor(2, dim);
    b.setValue(1, 1, 2.0);
    b.setValue(1, 2, 1.0);
    b.setValue(2, 1, 3.0);
    b.setValue(2, 2, 2.0);
    b.setValue(3, 1, 1.0);
    b.setValue(3, 2, 3.0);
    b.setValue(4, 1, 3.0);
    b.setValue(4, 2, 1.0);

    Tensor c = a.iDOTij(b);

    assertEquals(18.0, c.getValue(1), 0.0);
    assertEquals(11, c.getValue(2), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");

  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#iDOTijk(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIDOTijkTensor() {

    System.out.println("-------------------------------------------------");
    System.out.println("TEST: iDOTijk");

    Tensor a = new Tensor(1, 2);
    a.setValue(1, 1.0);
    a.setValue(2, 2.0);
    int[] dim = { 2, 3, 3 };
    Tensor b = new Tensor(3, dim);
    b.setValue(1, 1, 1, 1.0);
    b.setValue(1, 1, 2, 2.0);
    b.setValue(1, 1, 3, 1.0);
    b.setValue(1, 2, 1, 3.0);
    b.setValue(1, 2, 2, 1.0);
    b.setValue(1, 2, 3, 2.0);
    b.setValue(1, 3, 1, 1.0);
    b.setValue(1, 3, 2, 3.0);
    b.setValue(1, 3, 3, 2.0);

    b.setValue(2, 1, 1, 3.0);
    b.setValue(2, 1, 2, 2.0);
    b.setValue(2, 1, 3, 6.0);
    b.setValue(2, 2, 1, 4.0);
    b.setValue(2, 2, 2, 1.0);
    b.setValue(2, 2, 3, 2.0);
    b.setValue(2, 3, 1, 3.0);
    b.setValue(2, 3, 2, 2.0);
    b.setValue(2, 3, 3, 1.0);

    Tensor c = a.iDOTijk(b);
    assertEquals(7.0, c.getValue(1, 1), 0.0);
    assertEquals(6.0, c.getValue(1, 2), 0.0);
    assertEquals(13.0, c.getValue(1, 3), 0.0);
    assertEquals(11.0, c.getValue(2, 1), 0.0);
    assertEquals(3.0, c.getValue(2, 2), 0.0);
    assertEquals(6.0, c.getValue(2, 3), 0.0);
    assertEquals(7.0, c.getValue(3, 1), 0.0);
    assertEquals(7.0, c.getValue(3, 2), 0.0);
    assertEquals(4.0, c.getValue(3, 3), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#iDOTijkl(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIDOTijklTensor() {

    System.out.println("-------------------------------------------------");
    System.out.println("TEST: iDOTijkl");

    Tensor a = new Tensor(1, 2);
    a.setValue(1, 1.0);
    a.setValue(2, 2.0);
    int[] dim = { 2, 3, 2, 2 };
    Tensor b = new Tensor(4, dim);
    b.setValue(1, 1, 1, 1, 1.0);
    b.setValue(1, 1, 1, 2, 2.0);
    b.setValue(1, 1, 2, 1, 3.0);
    b.setValue(1, 1, 2, 2, 1.0);

    b.setValue(1, 2, 1, 1, 1.0);
    b.setValue(1, 2, 1, 2, 3.0);
    b.setValue(1, 2, 2, 1, 3.0);
    b.setValue(1, 2, 2, 2, 2.0);

    b.setValue(1, 3, 1, 1, 3.0);
    b.setValue(1, 3, 1, 2, 4.0);
    b.setValue(1, 3, 2, 1, 1.0);
    b.setValue(1, 3, 2, 2, 2.0);

    b.setValue(2, 1, 1, 1, 5.0);
    b.setValue(2, 1, 1, 2, 1.0);
    b.setValue(2, 1, 2, 1, 2.0);
    b.setValue(2, 1, 2, 2, 1.0);

    b.setValue(2, 2, 1, 1, 6.0);
    b.setValue(2, 2, 1, 2, 5.0);
    b.setValue(2, 2, 2, 1, 4.0);
    b.setValue(2, 2, 2, 2, 1.0);

    b.setValue(2, 3, 1, 1, 1.0);
    b.setValue(2, 3, 1, 2, 2.0);
    b.setValue(2, 3, 2, 1, 3.0);
    b.setValue(2, 3, 2, 2, 1.0);

    Tensor c = a.iDOTijkl(b);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");

    assertEquals(11.0, c.getValue(1, 1, 1), 0.0);
    assertEquals(4.0, c.getValue(1, 1, 2), 0.0);
    assertEquals(7.0, c.getValue(1, 2, 1), 0.0);
    assertEquals(3.0, c.getValue(1, 2, 2), 0.0);

    assertEquals(13.0, c.getValue(2, 1, 1), 0.0);
    assertEquals(13.0, c.getValue(2, 1, 2), 0.0);
    assertEquals(11.0, c.getValue(2, 2, 1), 0.0);
    assertEquals(4.0, c.getValue(2, 2, 2), 0.0);

    assertEquals(5.0, c.getValue(3, 1, 1), 0.0);
    assertEquals(8.0, c.getValue(3, 1, 2), 0.0);
    assertEquals(7.0, c.getValue(3, 2, 1), 0.0);
    assertEquals(4.0, c.getValue(3, 2, 2), 0.0);

  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijDOTj(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjDOTjTensor() {

    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijDOTj");

    Tensor a = new Tensor(1, 2);
    a.setValue(1, 1.0);
    a.setValue(2, 2.0);
    int[] dim = { 4, 2 };
    Tensor b = new Tensor(2, dim);
    b.setValue(1, 1, 2.0);
    b.setValue(1, 2, 1.0);
    b.setValue(2, 1, 3.0);
    b.setValue(2, 2, 2.0);
    b.setValue(3, 1, 1.0);
    b.setValue(3, 2, 3.0);
    b.setValue(4, 1, 3.0);
    b.setValue(4, 2, 1.0);

    Tensor c = b.ijDOTj(a);

    assertEquals(4.0, c.getValue(1), 0.0);
    assertEquals(7.0, c.getValue(2), 0.0);
    assertEquals(7.0, c.getValue(3), 0.0);
    assertEquals(5.0, c.getValue(4), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijDOTij(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjDOTijTensor() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijDOTij");

    Tensor a = new Tensor(2, 2);
    a.setValue(1, 1, 1.0);
    a.setValue(1, 2, 2.0);
    a.setValue(2, 1, 3.0);
    a.setValue(2, 2, 1.0);

    Tensor b = new Tensor(2, 2);
    b.setValue(1, 1, 3.0);
    b.setValue(1, 2, 4.0);
    b.setValue(2, 1, 5.0);
    b.setValue(2, 2, 2.0);

    Tensor c = a.ijDOTij(b);

    assertEquals(28.0, c.getValue(), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijDOTijk(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjDOTijkTensor() {

    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijDOTijk");

    int[] dimA = { 2, 3 };
    Tensor a = new Tensor(2, dimA);
    a.setValue(1, 1, 1.0);
    a.setValue(1, 2, 2.0);
    a.setValue(1, 3, 1.0);
    a.setValue(2, 1, 1.0);
    a.setValue(2, 2, 1.0);
    a.setValue(2, 3, 3.0);

    int[] dimB = { 2, 3, 3 };
    Tensor b = new Tensor(3, dimB);
    b.setValue(1, 1, 1, 1.0);
    b.setValue(1, 1, 2, 2.0);
    b.setValue(1, 1, 3, 1.0);
    b.setValue(1, 2, 1, 3.0);
    b.setValue(1, 2, 2, 1.0);
    b.setValue(1, 2, 3, 2.0);
    b.setValue(1, 3, 1, 1.0);
    b.setValue(1, 3, 2, 3.0);
    b.setValue(1, 3, 3, 2.0);

    b.setValue(2, 1, 1, 3.0);
    b.setValue(2, 1, 2, 2.0);
    b.setValue(2, 1, 3, 6.0);
    b.setValue(2, 2, 1, 4.0);
    b.setValue(2, 2, 2, 1.0);
    b.setValue(2, 2, 3, 2.0);
    b.setValue(2, 3, 1, 3.0);
    b.setValue(2, 3, 2, 2.0);
    b.setValue(2, 3, 3, 1.0);

    Tensor c = a.ijDOTijk(b);
    assertEquals(24.0, c.getValue(1), 0.0);
    assertEquals(16.0, c.getValue(2), 0.0);
    assertEquals(18.0, c.getValue(3), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");

  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijDOTijkl(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjDOTijklTensor() {

    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijDOTijkl");

    Tensor a = new Tensor(2, 2);
    a.setValue(1, 1, 1.0);
    a.setValue(1, 2, 2.0);
    a.setValue(2, 1, 3.0);
    a.setValue(2, 2, 1.0);

    int[] dimB = { 2, 2, 2, 1 };
    Tensor b = new Tensor(4, dimB);
    b.setValue(1, 1, 1, 1, 1.0);
    b.setValue(1, 1, 2, 1, 2.0);
    b.setValue(1, 2, 1, 1, 3.0);
    b.setValue(1, 2, 2, 1, 4.0);
    b.setValue(2, 1, 1, 1, 5.0);
    b.setValue(2, 1, 2, 1, 6.0);
    b.setValue(2, 2, 1, 1, 2.0);
    b.setValue(2, 2, 2, 1, 3.0);

    Tensor c = a.ijDOTijkl(b);
    assertEquals(24.0, c.getValue(1, 1), 0.0);
    assertEquals(31.0, c.getValue(2, 1), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");

  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#nmDOTnmijkl(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testNmDOTnmijklTensor() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: nmDOTnmijkl");

    Tensor a = new Tensor(2, 2);
    a.setValue(1, 1, 1.0);
    a.setValue(1, 2, 2.0);
    a.setValue(2, 1, 1.0);
    a.setValue(2, 2, 3.0);

    int[] dimB = { 2, 2, 2, 3, 2, 2 };
    Tensor b = new Tensor(6, dimB);
    b.setValue(1, 1, 1, 1, 1, 1, 1.0);
    b.setValue(1, 1, 1, 1, 1, 2, 2.0);
    b.setValue(1, 1, 1, 1, 2, 1, 3.0);
    b.setValue(1, 1, 1, 1, 2, 2, 1.0);

    b.setValue(1, 1, 1, 2, 1, 1, 1.0);
    b.setValue(1, 1, 1, 2, 1, 2, 3.0);
    b.setValue(1, 1, 1, 2, 2, 1, 3.0);
    b.setValue(1, 1, 1, 2, 2, 2, 2.0);

    b.setValue(1, 1, 1, 3, 1, 1, 3.0);
    b.setValue(1, 1, 1, 3, 1, 2, 4.0);
    b.setValue(1, 1, 1, 3, 2, 1, 1.0);
    b.setValue(1, 1, 1, 3, 2, 2, 2.0);

    b.setValue(1, 1, 2, 1, 1, 1, 5.0);
    b.setValue(1, 1, 2, 1, 1, 2, 1.0);
    b.setValue(1, 1, 2, 1, 2, 1, 2.0);
    b.setValue(1, 1, 2, 1, 2, 2, 1.0);

    b.setValue(1, 1, 2, 2, 1, 1, 6.0);
    b.setValue(1, 1, 2, 2, 1, 2, 5.0);
    b.setValue(1, 1, 2, 2, 2, 1, 4.0);
    b.setValue(1, 1, 2, 2, 2, 2, 1.0);

    b.setValue(1, 1, 2, 3, 1, 1, 1.0);
    b.setValue(1, 1, 2, 3, 1, 2, 2.0);
    b.setValue(1, 1, 2, 3, 2, 1, 3.0);
    b.setValue(1, 1, 2, 3, 2, 2, 1.0);

    b.setValue(1, 2, 1, 1, 1, 1, 1.0);
    b.setValue(1, 2, 1, 1, 1, 2, 2.0);
    b.setValue(1, 2, 1, 1, 2, 1, 3.0);
    b.setValue(1, 2, 1, 1, 2, 2, 1.0);

    b.setValue(1, 2, 1, 2, 1, 1, 1.0);
    b.setValue(1, 2, 1, 2, 1, 2, 3.0);
    b.setValue(1, 2, 1, 2, 2, 1, 3.0);
    b.setValue(1, 2, 1, 2, 2, 2, 2.0);

    b.setValue(1, 2, 1, 3, 1, 1, 3.0);
    b.setValue(1, 2, 1, 3, 1, 2, 4.0);
    b.setValue(1, 2, 1, 3, 2, 1, 1.0);
    b.setValue(1, 2, 1, 3, 2, 2, 2.0);

    b.setValue(1, 2, 2, 1, 1, 1, 5.0);
    b.setValue(1, 2, 2, 1, 1, 2, 1.0);
    b.setValue(1, 2, 2, 1, 2, 1, 2.0);
    b.setValue(1, 2, 2, 1, 2, 2, 1.0);

    b.setValue(1, 2, 2, 2, 1, 1, 6.0);
    b.setValue(1, 2, 2, 2, 1, 2, 5.0);
    b.setValue(1, 2, 2, 2, 2, 1, 4.0);
    b.setValue(1, 2, 2, 2, 2, 2, 1.0);

    b.setValue(1, 2, 2, 3, 1, 1, 1.0);
    b.setValue(1, 2, 2, 3, 1, 2, 2.0);
    b.setValue(1, 2, 2, 3, 2, 1, 3.0);
    b.setValue(1, 2, 2, 3, 2, 2, 1.0);

    b.setValue(2, 1, 1, 1, 1, 1, 1.0);
    b.setValue(2, 1, 1, 1, 1, 2, 2.0);
    b.setValue(2, 1, 1, 1, 2, 1, 3.0);
    b.setValue(2, 1, 1, 1, 2, 2, 1.0);

    b.setValue(2, 1, 1, 2, 1, 1, 1.0);
    b.setValue(2, 1, 1, 2, 1, 2, 3.0);
    b.setValue(2, 1, 1, 2, 2, 1, 3.0);
    b.setValue(2, 1, 1, 2, 2, 2, 2.0);

    b.setValue(2, 1, 1, 3, 1, 1, 3.0);
    b.setValue(2, 1, 1, 3, 1, 2, 4.0);
    b.setValue(2, 1, 1, 3, 2, 1, 1.0);
    b.setValue(2, 1, 1, 3, 2, 2, 2.0);

    b.setValue(2, 1, 2, 1, 1, 1, 5.0);
    b.setValue(2, 1, 2, 1, 1, 2, 1.0);
    b.setValue(2, 1, 2, 1, 2, 1, 2.0);
    b.setValue(2, 1, 2, 1, 2, 2, 1.0);

    b.setValue(2, 1, 2, 2, 1, 1, 6.0);
    b.setValue(2, 1, 2, 2, 1, 2, 5.0);
    b.setValue(2, 1, 2, 2, 2, 1, 4.0);
    b.setValue(2, 1, 2, 2, 2, 2, 1.0);

    b.setValue(2, 1, 2, 3, 1, 1, 1.0);
    b.setValue(2, 1, 2, 3, 1, 2, 2.0);
    b.setValue(2, 1, 2, 3, 2, 1, 3.0);
    b.setValue(2, 1, 2, 3, 2, 2, 1.0);

    b.setValue(2, 2, 1, 1, 1, 1, 1.0);
    b.setValue(2, 2, 1, 1, 1, 2, 2.0);
    b.setValue(2, 2, 1, 1, 2, 1, 3.0);
    b.setValue(2, 2, 1, 1, 2, 2, 1.0);

    b.setValue(2, 2, 1, 2, 1, 1, 1.0);
    b.setValue(2, 2, 1, 2, 1, 2, 3.0);
    b.setValue(2, 2, 1, 2, 2, 1, 3.0);
    b.setValue(2, 2, 1, 2, 2, 2, 2.0);

    b.setValue(2, 2, 1, 3, 1, 1, 3.0);
    b.setValue(2, 2, 1, 3, 1, 2, 4.0);
    b.setValue(2, 2, 1, 3, 2, 1, 1.0);
    b.setValue(2, 2, 1, 3, 2, 2, 2.0);

    b.setValue(2, 2, 2, 1, 1, 1, 5.0);
    b.setValue(2, 2, 2, 1, 1, 2, 1.0);
    b.setValue(2, 2, 2, 1, 2, 1, 2.0);
    b.setValue(2, 2, 2, 1, 2, 2, 1.0);

    b.setValue(2, 2, 2, 2, 1, 1, 6.0);
    b.setValue(2, 2, 2, 2, 1, 2, 5.0);
    b.setValue(2, 2, 2, 2, 2, 1, 4.0);
    b.setValue(2, 2, 2, 2, 2, 2, 1.0);

    b.setValue(2, 2, 2, 3, 1, 1, 1.0);
    b.setValue(2, 2, 2, 3, 1, 2, 2.0);
    b.setValue(2, 2, 2, 3, 2, 1, 3.0);
    b.setValue(2, 2, 2, 3, 2, 2, 1.0);

    Tensor c = a.nmDOTnmijkl(b);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");

    assertEquals(7.0, c.getValue(1, 1, 1, 1), 0.0);
    assertEquals(14.0, c.getValue(1, 1, 1, 2), 0.0);
    assertEquals(21.0, c.getValue(1, 1, 2, 1), 0.0);
    assertEquals(7.0, c.getValue(1, 1, 2, 2), 0.0);

    assertEquals(7.0, c.getValue(1, 2, 1, 1), 0.0);
    assertEquals(21.0, c.getValue(1, 2, 1, 2), 0.0);
    assertEquals(21.0, c.getValue(1, 2, 2, 1), 0.0);
    assertEquals(14.0, c.getValue(1, 2, 2, 2), 0.0);

    assertEquals(21.0, c.getValue(1, 3, 1, 1), 0.0);
    assertEquals(28.0, c.getValue(1, 3, 1, 2), 0.0);
    assertEquals(7.0, c.getValue(1, 3, 2, 1), 0.0);
    assertEquals(14.0, c.getValue(1, 3, 2, 2), 0.0);

    assertEquals(35.0, c.getValue(2, 1, 1, 1), 0.0);
    assertEquals(7.0, c.getValue(2, 1, 1, 2), 0.0);
    assertEquals(14.0, c.getValue(2, 1, 2, 1), 0.0);
    assertEquals(7.0, c.getValue(2, 1, 2, 2), 0.0);

    assertEquals(42.0, c.getValue(2, 2, 1, 1), 0.0);
    assertEquals(35.0, c.getValue(2, 2, 1, 2), 0.0);
    assertEquals(28.0, c.getValue(2, 2, 2, 1), 0.0);
    assertEquals(7.0, c.getValue(2, 2, 2, 2), 0.0);

    assertEquals(7.0, c.getValue(2, 3, 1, 1), 0.0);
    assertEquals(14.0, c.getValue(2, 3, 1, 2), 0.0);
    assertEquals(21.0, c.getValue(2, 3, 2, 1), 0.0);
    assertEquals(7.0, c.getValue(2, 3, 2, 2), 0.0);

    System.out.println("-------------------------------------------------");
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijkDOTk(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjkDOTkTensor() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijkDOTk");

    Tensor a = new Tensor(1, 3);
    a.setValue(1, 1.0);
    a.setValue(2, 2.0);
    a.setValue(3, 3.0);
    int[] dim = { 2, 3, 3 };
    Tensor b = new Tensor(3, dim);
    b.setValue(1, 1, 1, 1.0);
    b.setValue(1, 1, 2, 2.0);
    b.setValue(1, 1, 3, 1.0);
    b.setValue(1, 2, 1, 3.0);
    b.setValue(1, 2, 2, 1.0);
    b.setValue(1, 2, 3, 2.0);
    b.setValue(1, 3, 1, 1.0);
    b.setValue(1, 3, 2, 3.0);
    b.setValue(1, 3, 3, 2.0);

    b.setValue(2, 1, 1, 3.0);
    b.setValue(2, 1, 2, 2.0);
    b.setValue(2, 1, 3, 6.0);
    b.setValue(2, 2, 1, 4.0);
    b.setValue(2, 2, 2, 1.0);
    b.setValue(2, 2, 3, 2.0);
    b.setValue(2, 3, 1, 3.0);
    b.setValue(2, 3, 2, 2.0);
    b.setValue(2, 3, 3, 1.0);

    Tensor c = b.ijkDOTk(a);
    assertEquals(8.0, c.getValue(1, 1), 0.0);
    assertEquals(11.0, c.getValue(1, 2), 0.0);
    assertEquals(13.0, c.getValue(1, 3), 0.0);
    assertEquals(25.0, c.getValue(2, 1), 0.0);
    assertEquals(12.0, c.getValue(2, 2), 0.0);
    assertEquals(10.0, c.getValue(2, 3), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijkDOTjk(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjkDOTjkTensor() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijkDOTjk");

    Tensor a = new Tensor(2, 3);
    a.setValue(1, 1, 1.0);
    a.setValue(1, 2, 2.0);
    a.setValue(1, 3, 3.0);
    a.setValue(2, 1, 1.0);
    a.setValue(2, 2, 3.0);
    a.setValue(2, 3, 4.0);
    a.setValue(3, 1, 2.0);
    a.setValue(3, 2, 1.0);
    a.setValue(3, 3, 2.0);

    int[] dim = { 2, 3, 3 };
    Tensor b = new Tensor(3, dim);
    b.setValue(1, 1, 1, 1.0);
    b.setValue(1, 1, 2, 2.0);
    b.setValue(1, 1, 3, 1.0);
    b.setValue(1, 2, 1, 3.0);
    b.setValue(1, 2, 2, 1.0);
    b.setValue(1, 2, 3, 2.0);
    b.setValue(1, 3, 1, 1.0);
    b.setValue(1, 3, 2, 3.0);
    b.setValue(1, 3, 3, 2.0);

    b.setValue(2, 1, 1, 3.0);
    b.setValue(2, 1, 2, 2.0);
    b.setValue(2, 1, 3, 6.0);
    b.setValue(2, 2, 1, 4.0);
    b.setValue(2, 2, 2, 1.0);
    b.setValue(2, 2, 3, 2.0);
    b.setValue(2, 3, 1, 3.0);
    b.setValue(2, 3, 2, 2.0);
    b.setValue(2, 3, 3, 1.0);

    Tensor c = b.ijkDOTjk(a);
    assertEquals(31.0, c.getValue(1), 0.0);
    assertEquals(50.0, c.getValue(2), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijkDOTijk(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjkDOTijkTensor() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijkDOTijk");

    int[] dim = { 2, 3, 3 };
    Tensor b = new Tensor(3, dim);
    b.setValue(1, 1, 1, 1.0);
    b.setValue(1, 1, 2, 2.0);
    b.setValue(1, 1, 3, 1.0);
    b.setValue(1, 2, 1, 3.0);
    b.setValue(1, 2, 2, 1.0);
    b.setValue(1, 2, 3, 2.0);
    b.setValue(1, 3, 1, 1.0);
    b.setValue(1, 3, 2, 3.0);
    b.setValue(1, 3, 3, 2.0);

    b.setValue(2, 1, 1, 3.0);
    b.setValue(2, 1, 2, 2.0);
    b.setValue(2, 1, 3, 6.0);
    b.setValue(2, 2, 1, 4.0);
    b.setValue(2, 2, 2, 1.0);
    b.setValue(2, 2, 3, 2.0);
    b.setValue(2, 3, 1, 3.0);
    b.setValue(2, 3, 2, 2.0);
    b.setValue(2, 3, 3, 1.0);

    Tensor a = new Tensor(b);

    Tensor c = b.ijkDOTijk(a);
    assertEquals(118.0, c.getValue(), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijkDOTijkl(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjkDOTijklTensor() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijkDOTijkl");

    int[] dimA = { 2, 2, 2 };
    Tensor a = new Tensor(3, dimA);
    a.setValue(1, 1, 1, 1.0);
    a.setValue(1, 1, 2, 2.0);
    a.setValue(1, 2, 1, 3.0);
    a.setValue(1, 2, 2, 1.0);
    a.setValue(2, 1, 1, 3.0);
    a.setValue(2, 1, 2, 1.0);
    a.setValue(2, 2, 1, 4.0);
    a.setValue(2, 2, 2, 1.0);

    int[] dimB = { 2, 2, 2, 1 };
    Tensor b = new Tensor(4, dimB);
    b.setValue(1, 1, 1, 1, 1.0);
    b.setValue(1, 1, 2, 1, 2.0);
    b.setValue(1, 2, 1, 1, 3.0);
    b.setValue(1, 2, 2, 1, 4.0);
    b.setValue(2, 1, 1, 1, 5.0);
    b.setValue(2, 1, 2, 1, 6.0);
    b.setValue(2, 2, 1, 1, 2.0);
    b.setValue(2, 2, 2, 1, 3.0);

    Tensor c = a.ijkDOTijkl(b);
    assertEquals(50.0, c.getValue(1), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijklDOT2l(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjklDOTlTensor() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijklDOTl");

    int[] dim = { 2, 3, 2, 2 };
    Tensor a = new Tensor(4, dim);
    a.setValue(1, 1, 1, 1, 1.0);
    a.setValue(1, 1, 1, 2, 2.0);
    a.setValue(1, 1, 2, 1, 3.0);
    a.setValue(1, 1, 2, 2, 1.0);

    a.setValue(1, 2, 1, 1, 1.0);
    a.setValue(1, 2, 1, 2, 3.0);
    a.setValue(1, 2, 2, 1, 3.0);
    a.setValue(1, 2, 2, 2, 2.0);

    a.setValue(1, 3, 1, 1, 3.0);
    a.setValue(1, 3, 1, 2, 4.0);
    a.setValue(1, 3, 2, 1, 1.0);
    a.setValue(1, 3, 2, 2, 2.0);

    a.setValue(2, 1, 1, 1, 5.0);
    a.setValue(2, 1, 1, 2, 1.0);
    a.setValue(2, 1, 2, 1, 2.0);
    a.setValue(2, 1, 2, 2, 1.0);

    a.setValue(2, 2, 1, 1, 6.0);
    a.setValue(2, 2, 1, 2, 5.0);
    a.setValue(2, 2, 2, 1, 4.0);
    a.setValue(2, 2, 2, 2, 1.0);

    a.setValue(2, 3, 1, 1, 1.0);
    a.setValue(2, 3, 1, 2, 2.0);
    a.setValue(2, 3, 2, 1, 3.0);
    a.setValue(2, 3, 2, 2, 1.0);

    Tensor b = new Tensor(1, 2);
    b.setValue(1, 1.0);
    b.setValue(2, 2.0);

    Tensor c = a.ijklDOTl(b);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");

    assertEquals(5.0, c.getValue(1, 1, 1), 0.0);
    assertEquals(5.0, c.getValue(1, 1, 2), 0.0);
    assertEquals(7.0, c.getValue(1, 2, 1), 0.0);
    assertEquals(7.0, c.getValue(1, 2, 2), 0.0);
    assertEquals(11.0, c.getValue(1, 3, 1), 0.0);
    assertEquals(5.0, c.getValue(1, 3, 2), 0.0);

    assertEquals(7.0, c.getValue(2, 1, 1), 0.0);
    assertEquals(4.0, c.getValue(2, 1, 2), 0.0);
    assertEquals(16.0, c.getValue(2, 2, 1), 0.0);
    assertEquals(6.0, c.getValue(2, 2, 2), 0.0);
    assertEquals(5.0, c.getValue(2, 3, 1), 0.0);
    assertEquals(5.0, c.getValue(2, 3, 2), 0.0);
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijklDOTkl(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjklDOTklTensor() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijklDOTkl");

    int[] dim = { 2, 3, 2, 2 };
    Tensor a = new Tensor(4, dim);
    a.setValue(1, 1, 1, 1, 1.0);
    a.setValue(1, 1, 1, 2, 2.0);
    a.setValue(1, 1, 2, 1, 3.0);
    a.setValue(1, 1, 2, 2, 1.0);

    a.setValue(1, 2, 1, 1, 1.0);
    a.setValue(1, 2, 1, 2, 3.0);
    a.setValue(1, 2, 2, 1, 3.0);
    a.setValue(1, 2, 2, 2, 2.0);

    a.setValue(1, 3, 1, 1, 3.0);
    a.setValue(1, 3, 1, 2, 4.0);
    a.setValue(1, 3, 2, 1, 1.0);
    a.setValue(1, 3, 2, 2, 2.0);

    a.setValue(2, 1, 1, 1, 5.0);
    a.setValue(2, 1, 1, 2, 1.0);
    a.setValue(2, 1, 2, 1, 2.0);
    a.setValue(2, 1, 2, 2, 1.0);

    a.setValue(2, 2, 1, 1, 6.0);
    a.setValue(2, 2, 1, 2, 5.0);
    a.setValue(2, 2, 2, 1, 4.0);
    a.setValue(2, 2, 2, 2, 1.0);

    a.setValue(2, 3, 1, 1, 1.0);
    a.setValue(2, 3, 1, 2, 2.0);
    a.setValue(2, 3, 2, 1, 3.0);
    a.setValue(2, 3, 2, 2, 1.0);

    Tensor b = new Tensor(2, 2);
    b.setValue(1, 1, 1.0);
    b.setValue(1, 2, 2.0);
    b.setValue(2, 1, 3.0);
    b.setValue(2, 2, 1.0);

    Tensor c = a.ijklDOTkl(b);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");

    assertEquals(15.0, c.getValue(1, 1), 0.0);
    assertEquals(18.0, c.getValue(1, 2), 0.0);
    assertEquals(16.0, c.getValue(1, 3), 0.0);
    assertEquals(14.0, c.getValue(2, 1), 0.0);
    assertEquals(29.0, c.getValue(2, 2), 0.0);
    assertEquals(15.0, c.getValue(2, 3), 0.0);
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijklDOTjkl(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjklDOTjklTensor() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijklDOTjkl");

    int[] dim = { 2, 3, 2, 2 };
    Tensor a = new Tensor(4, dim);
    a.setValue(1, 1, 1, 1, 1.0);
    a.setValue(1, 1, 1, 2, 2.0);
    a.setValue(1, 1, 2, 1, 3.0);
    a.setValue(1, 1, 2, 2, 1.0);

    a.setValue(1, 2, 1, 1, 1.0);
    a.setValue(1, 2, 1, 2, 3.0);
    a.setValue(1, 2, 2, 1, 3.0);
    a.setValue(1, 2, 2, 2, 2.0);

    a.setValue(1, 3, 1, 1, 3.0);
    a.setValue(1, 3, 1, 2, 4.0);
    a.setValue(1, 3, 2, 1, 1.0);
    a.setValue(1, 3, 2, 2, 2.0);

    a.setValue(2, 1, 1, 1, 5.0);
    a.setValue(2, 1, 1, 2, 1.0);
    a.setValue(2, 1, 2, 1, 2.0);
    a.setValue(2, 1, 2, 2, 1.0);

    a.setValue(2, 2, 1, 1, 6.0);
    a.setValue(2, 2, 1, 2, 5.0);
    a.setValue(2, 2, 2, 1, 4.0);
    a.setValue(2, 2, 2, 2, 1.0);

    a.setValue(2, 3, 1, 1, 1.0);
    a.setValue(2, 3, 1, 2, 2.0);
    a.setValue(2, 3, 2, 1, 3.0);
    a.setValue(2, 3, 2, 2, 1.0);

    int[] dimB = { 3, 2, 2 };
    Tensor b = new Tensor(3, dimB);
    b.setValue(1, 1, 1, 1.0);
    b.setValue(1, 1, 2, 2.0);
    b.setValue(1, 2, 1, 2.0);
    b.setValue(1, 2, 2, 2.0);

    b.setValue(2, 1, 1, 3.0);
    b.setValue(2, 1, 2, 1.0);
    b.setValue(2, 2, 1, 3.0);
    b.setValue(2, 2, 2, 2.0);

    b.setValue(3, 1, 1, 1.0);
    b.setValue(3, 1, 2, 3.0);
    b.setValue(3, 2, 1, 1.0);
    b.setValue(3, 2, 2, 2.0);

    Tensor c = a.ijklDOTjkl(b);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");

    assertEquals(52.0, c.getValue(1), 0.0);
    assertEquals(62.0, c.getValue(2), 0.0);
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijklDOTijkl(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjklDOTijklTensor() {

    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijklDOTijkl");

    int[] dim = { 2, 3, 2, 2 };
    Tensor a = new Tensor(4, dim);
    a.setValue(1, 1, 1, 1, 1.0);
    a.setValue(1, 1, 1, 2, 2.0);
    a.setValue(1, 1, 2, 1, 3.0);
    a.setValue(1, 1, 2, 2, 1.0);

    a.setValue(1, 2, 1, 1, 1.0);
    a.setValue(1, 2, 1, 2, 3.0);
    a.setValue(1, 2, 2, 1, 3.0);
    a.setValue(1, 2, 2, 2, 2.0);

    a.setValue(1, 3, 1, 1, 3.0);
    a.setValue(1, 3, 1, 2, 4.0);
    a.setValue(1, 3, 2, 1, 1.0);
    a.setValue(1, 3, 2, 2, 2.0);

    a.setValue(2, 1, 1, 1, 5.0);
    a.setValue(2, 1, 1, 2, 1.0);
    a.setValue(2, 1, 2, 1, 2.0);
    a.setValue(2, 1, 2, 2, 1.0);

    a.setValue(2, 2, 1, 1, 6.0);
    a.setValue(2, 2, 1, 2, 5.0);
    a.setValue(2, 2, 2, 1, 4.0);
    a.setValue(2, 2, 2, 2, 1.0);

    a.setValue(2, 3, 1, 1, 1.0);
    a.setValue(2, 3, 1, 2, 2.0);
    a.setValue(2, 3, 2, 1, 3.0);
    a.setValue(2, 3, 2, 2, 1.0);

    Tensor b = new Tensor(a);

    Tensor c = a.ijklDOTijkl(b);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");

    assertEquals(192.0, c.getValue(), 0.0);
  }

}
=======
/**
 * 
 */

package br.ufmg.dees.insane.util;

import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import junit.framework.TestCase;

/**
 * @author lapo
 *
 */
public class TensorTestDotProducts extends TestCase {

  /*
   * (non-Javadoc)
   * 
   * @see junit.framework.TestCase#setUp()
   */
  protected void setUp() throws Exception {
    super.setUp();
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#iDOTi(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIDOTiTensor() {

    System.out.println("-------------------------------------------------");
    System.out.println("TEST: iDOTi");

    Tensor a = new Tensor(1, 4);
    a.setValue(1, 1.0);
    a.setValue(2, 2.0);
    a.setValue(3, 3.0);
    a.setValue(4, 4.0);
    Tensor b = new Tensor(1, 4);
    b.setValue(1, 5.0);
    b.setValue(2, 6.0);
    b.setValue(3, 7.0);
    b.setValue(4, 8.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + a.iDOTi(b) + " ");
    System.out.println("-------------------------------------------------");

    assertEquals(70.0, a.iDOTi(b).getValue(), 0.0);

  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#iDOTij(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIDOTijTensor() {

    System.out.println("-------------------------------------------------");
    System.out.println("TEST: iDOTij");

    Tensor a = new Tensor(1, 4);
    a.setValue(1, 1.0);
    a.setValue(2, 2.0);
    a.setValue(3, 1.0);
    a.setValue(4, 3.0);
    int[] dim = { 4, 2 };
    Tensor b = new Tensor(2, dim);
    b.setValue(1, 1, 2.0);
    b.setValue(1, 2, 1.0);
    b.setValue(2, 1, 3.0);
    b.setValue(2, 2, 2.0);
    b.setValue(3, 1, 1.0);
    b.setValue(3, 2, 3.0);
    b.setValue(4, 1, 3.0);
    b.setValue(4, 2, 1.0);

    Tensor c = a.iDOTij(b);

    assertEquals(18.0, c.getValue(1), 0.0);
    assertEquals(11, c.getValue(2), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");

  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#iDOTijk(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIDOTijkTensor() {

    System.out.println("-------------------------------------------------");
    System.out.println("TEST: iDOTijk");

    Tensor a = new Tensor(1, 2);
    a.setValue(1, 1.0);
    a.setValue(2, 2.0);
    int[] dim = { 2, 3, 3 };
    Tensor b = new Tensor(3, dim);
    b.setValue(1, 1, 1, 1.0);
    b.setValue(1, 1, 2, 2.0);
    b.setValue(1, 1, 3, 1.0);
    b.setValue(1, 2, 1, 3.0);
    b.setValue(1, 2, 2, 1.0);
    b.setValue(1, 2, 3, 2.0);
    b.setValue(1, 3, 1, 1.0);
    b.setValue(1, 3, 2, 3.0);
    b.setValue(1, 3, 3, 2.0);

    b.setValue(2, 1, 1, 3.0);
    b.setValue(2, 1, 2, 2.0);
    b.setValue(2, 1, 3, 6.0);
    b.setValue(2, 2, 1, 4.0);
    b.setValue(2, 2, 2, 1.0);
    b.setValue(2, 2, 3, 2.0);
    b.setValue(2, 3, 1, 3.0);
    b.setValue(2, 3, 2, 2.0);
    b.setValue(2, 3, 3, 1.0);

    Tensor c = a.iDOTijk(b);
    assertEquals(7.0, c.getValue(1, 1), 0.0);
    assertEquals(6.0, c.getValue(1, 2), 0.0);
    assertEquals(13.0, c.getValue(1, 3), 0.0);
    assertEquals(11.0, c.getValue(2, 1), 0.0);
    assertEquals(3.0, c.getValue(2, 2), 0.0);
    assertEquals(6.0, c.getValue(2, 3), 0.0);
    assertEquals(7.0, c.getValue(3, 1), 0.0);
    assertEquals(7.0, c.getValue(3, 2), 0.0);
    assertEquals(4.0, c.getValue(3, 3), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#iDOTijkl(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIDOTijklTensor() {

    System.out.println("-------------------------------------------------");
    System.out.println("TEST: iDOTijkl");

    Tensor a = new Tensor(1, 2);
    a.setValue(1, 1.0);
    a.setValue(2, 2.0);
    int[] dim = { 2, 3, 2, 2 };
    Tensor b = new Tensor(4, dim);
    b.setValue(1, 1, 1, 1, 1.0);
    b.setValue(1, 1, 1, 2, 2.0);
    b.setValue(1, 1, 2, 1, 3.0);
    b.setValue(1, 1, 2, 2, 1.0);

    b.setValue(1, 2, 1, 1, 1.0);
    b.setValue(1, 2, 1, 2, 3.0);
    b.setValue(1, 2, 2, 1, 3.0);
    b.setValue(1, 2, 2, 2, 2.0);

    b.setValue(1, 3, 1, 1, 3.0);
    b.setValue(1, 3, 1, 2, 4.0);
    b.setValue(1, 3, 2, 1, 1.0);
    b.setValue(1, 3, 2, 2, 2.0);

    b.setValue(2, 1, 1, 1, 5.0);
    b.setValue(2, 1, 1, 2, 1.0);
    b.setValue(2, 1, 2, 1, 2.0);
    b.setValue(2, 1, 2, 2, 1.0);

    b.setValue(2, 2, 1, 1, 6.0);
    b.setValue(2, 2, 1, 2, 5.0);
    b.setValue(2, 2, 2, 1, 4.0);
    b.setValue(2, 2, 2, 2, 1.0);

    b.setValue(2, 3, 1, 1, 1.0);
    b.setValue(2, 3, 1, 2, 2.0);
    b.setValue(2, 3, 2, 1, 3.0);
    b.setValue(2, 3, 2, 2, 1.0);

    Tensor c = a.iDOTijkl(b);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");

    assertEquals(11.0, c.getValue(1, 1, 1), 0.0);
    assertEquals(4.0, c.getValue(1, 1, 2), 0.0);
    assertEquals(7.0, c.getValue(1, 2, 1), 0.0);
    assertEquals(3.0, c.getValue(1, 2, 2), 0.0);

    assertEquals(13.0, c.getValue(2, 1, 1), 0.0);
    assertEquals(13.0, c.getValue(2, 1, 2), 0.0);
    assertEquals(11.0, c.getValue(2, 2, 1), 0.0);
    assertEquals(4.0, c.getValue(2, 2, 2), 0.0);

    assertEquals(5.0, c.getValue(3, 1, 1), 0.0);
    assertEquals(8.0, c.getValue(3, 1, 2), 0.0);
    assertEquals(7.0, c.getValue(3, 2, 1), 0.0);
    assertEquals(4.0, c.getValue(3, 2, 2), 0.0);

  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijDOTj(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjDOTjTensor() {

    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijDOTj");

    Tensor a = new Tensor(1, 2);
    a.setValue(1, 1.0);
    a.setValue(2, 2.0);
    int[] dim = { 4, 2 };
    Tensor b = new Tensor(2, dim);
    b.setValue(1, 1, 2.0);
    b.setValue(1, 2, 1.0);
    b.setValue(2, 1, 3.0);
    b.setValue(2, 2, 2.0);
    b.setValue(3, 1, 1.0);
    b.setValue(3, 2, 3.0);
    b.setValue(4, 1, 3.0);
    b.setValue(4, 2, 1.0);

    Tensor c = b.ijDOTj(a);

    assertEquals(4.0, c.getValue(1), 0.0);
    assertEquals(7.0, c.getValue(2), 0.0);
    assertEquals(7.0, c.getValue(3), 0.0);
    assertEquals(5.0, c.getValue(4), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijDOTij(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjDOTijTensor() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijDOTij");

    Tensor a = new Tensor(2, 2);
    a.setValue(1, 1, 1.0);
    a.setValue(1, 2, 2.0);
    a.setValue(2, 1, 3.0);
    a.setValue(2, 2, 1.0);

    Tensor b = new Tensor(2, 2);
    b.setValue(1, 1, 3.0);
    b.setValue(1, 2, 4.0);
    b.setValue(2, 1, 5.0);
    b.setValue(2, 2, 2.0);

    Tensor c = a.ijDOTij(b);

    assertEquals(28.0, c.getValue(), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijDOTijk(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjDOTijkTensor() {

    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijDOTijk");

    int[] dimA = { 2, 3 };
    Tensor a = new Tensor(2, dimA);
    a.setValue(1, 1, 1.0);
    a.setValue(1, 2, 2.0);
    a.setValue(1, 3, 1.0);
    a.setValue(2, 1, 1.0);
    a.setValue(2, 2, 1.0);
    a.setValue(2, 3, 3.0);

    int[] dimB = { 2, 3, 3 };
    Tensor b = new Tensor(3, dimB);
    b.setValue(1, 1, 1, 1.0);
    b.setValue(1, 1, 2, 2.0);
    b.setValue(1, 1, 3, 1.0);
    b.setValue(1, 2, 1, 3.0);
    b.setValue(1, 2, 2, 1.0);
    b.setValue(1, 2, 3, 2.0);
    b.setValue(1, 3, 1, 1.0);
    b.setValue(1, 3, 2, 3.0);
    b.setValue(1, 3, 3, 2.0);

    b.setValue(2, 1, 1, 3.0);
    b.setValue(2, 1, 2, 2.0);
    b.setValue(2, 1, 3, 6.0);
    b.setValue(2, 2, 1, 4.0);
    b.setValue(2, 2, 2, 1.0);
    b.setValue(2, 2, 3, 2.0);
    b.setValue(2, 3, 1, 3.0);
    b.setValue(2, 3, 2, 2.0);
    b.setValue(2, 3, 3, 1.0);

    Tensor c = a.ijDOTijk(b);
    assertEquals(24.0, c.getValue(1), 0.0);
    assertEquals(16.0, c.getValue(2), 0.0);
    assertEquals(18.0, c.getValue(3), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");

  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijDOTijkl(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjDOTijklTensor() {

    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijDOTijkl");

    Tensor a = new Tensor(2, 2);
    a.setValue(1, 1, 1.0);
    a.setValue(1, 2, 2.0);
    a.setValue(2, 1, 3.0);
    a.setValue(2, 2, 1.0);

    int[] dimB = { 2, 2, 2, 1 };
    Tensor b = new Tensor(4, dimB);
    b.setValue(1, 1, 1, 1, 1.0);
    b.setValue(1, 1, 2, 1, 2.0);
    b.setValue(1, 2, 1, 1, 3.0);
    b.setValue(1, 2, 2, 1, 4.0);
    b.setValue(2, 1, 1, 1, 5.0);
    b.setValue(2, 1, 2, 1, 6.0);
    b.setValue(2, 2, 1, 1, 2.0);
    b.setValue(2, 2, 2, 1, 3.0);

    Tensor c = a.ijDOTijkl(b);
    assertEquals(24.0, c.getValue(1, 1), 0.0);
    assertEquals(31.0, c.getValue(2, 1), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");

  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#nmDOTnmijkl(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testNmDOTnmijklTensor() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: nmDOTnmijkl");

    Tensor a = new Tensor(2, 2);
    a.setValue(1, 1, 1.0);
    a.setValue(1, 2, 2.0);
    a.setValue(2, 1, 1.0);
    a.setValue(2, 2, 3.0);

    int[] dimB = { 2, 2, 2, 3, 2, 2 };
    Tensor b = new Tensor(6, dimB);
    b.setValue(1, 1, 1, 1, 1, 1, 1.0);
    b.setValue(1, 1, 1, 1, 1, 2, 2.0);
    b.setValue(1, 1, 1, 1, 2, 1, 3.0);
    b.setValue(1, 1, 1, 1, 2, 2, 1.0);

    b.setValue(1, 1, 1, 2, 1, 1, 1.0);
    b.setValue(1, 1, 1, 2, 1, 2, 3.0);
    b.setValue(1, 1, 1, 2, 2, 1, 3.0);
    b.setValue(1, 1, 1, 2, 2, 2, 2.0);

    b.setValue(1, 1, 1, 3, 1, 1, 3.0);
    b.setValue(1, 1, 1, 3, 1, 2, 4.0);
    b.setValue(1, 1, 1, 3, 2, 1, 1.0);
    b.setValue(1, 1, 1, 3, 2, 2, 2.0);

    b.setValue(1, 1, 2, 1, 1, 1, 5.0);
    b.setValue(1, 1, 2, 1, 1, 2, 1.0);
    b.setValue(1, 1, 2, 1, 2, 1, 2.0);
    b.setValue(1, 1, 2, 1, 2, 2, 1.0);

    b.setValue(1, 1, 2, 2, 1, 1, 6.0);
    b.setValue(1, 1, 2, 2, 1, 2, 5.0);
    b.setValue(1, 1, 2, 2, 2, 1, 4.0);
    b.setValue(1, 1, 2, 2, 2, 2, 1.0);

    b.setValue(1, 1, 2, 3, 1, 1, 1.0);
    b.setValue(1, 1, 2, 3, 1, 2, 2.0);
    b.setValue(1, 1, 2, 3, 2, 1, 3.0);
    b.setValue(1, 1, 2, 3, 2, 2, 1.0);

    b.setValue(1, 2, 1, 1, 1, 1, 1.0);
    b.setValue(1, 2, 1, 1, 1, 2, 2.0);
    b.setValue(1, 2, 1, 1, 2, 1, 3.0);
    b.setValue(1, 2, 1, 1, 2, 2, 1.0);

    b.setValue(1, 2, 1, 2, 1, 1, 1.0);
    b.setValue(1, 2, 1, 2, 1, 2, 3.0);
    b.setValue(1, 2, 1, 2, 2, 1, 3.0);
    b.setValue(1, 2, 1, 2, 2, 2, 2.0);

    b.setValue(1, 2, 1, 3, 1, 1, 3.0);
    b.setValue(1, 2, 1, 3, 1, 2, 4.0);
    b.setValue(1, 2, 1, 3, 2, 1, 1.0);
    b.setValue(1, 2, 1, 3, 2, 2, 2.0);

    b.setValue(1, 2, 2, 1, 1, 1, 5.0);
    b.setValue(1, 2, 2, 1, 1, 2, 1.0);
    b.setValue(1, 2, 2, 1, 2, 1, 2.0);
    b.setValue(1, 2, 2, 1, 2, 2, 1.0);

    b.setValue(1, 2, 2, 2, 1, 1, 6.0);
    b.setValue(1, 2, 2, 2, 1, 2, 5.0);
    b.setValue(1, 2, 2, 2, 2, 1, 4.0);
    b.setValue(1, 2, 2, 2, 2, 2, 1.0);

    b.setValue(1, 2, 2, 3, 1, 1, 1.0);
    b.setValue(1, 2, 2, 3, 1, 2, 2.0);
    b.setValue(1, 2, 2, 3, 2, 1, 3.0);
    b.setValue(1, 2, 2, 3, 2, 2, 1.0);

    b.setValue(2, 1, 1, 1, 1, 1, 1.0);
    b.setValue(2, 1, 1, 1, 1, 2, 2.0);
    b.setValue(2, 1, 1, 1, 2, 1, 3.0);
    b.setValue(2, 1, 1, 1, 2, 2, 1.0);

    b.setValue(2, 1, 1, 2, 1, 1, 1.0);
    b.setValue(2, 1, 1, 2, 1, 2, 3.0);
    b.setValue(2, 1, 1, 2, 2, 1, 3.0);
    b.setValue(2, 1, 1, 2, 2, 2, 2.0);

    b.setValue(2, 1, 1, 3, 1, 1, 3.0);
    b.setValue(2, 1, 1, 3, 1, 2, 4.0);
    b.setValue(2, 1, 1, 3, 2, 1, 1.0);
    b.setValue(2, 1, 1, 3, 2, 2, 2.0);

    b.setValue(2, 1, 2, 1, 1, 1, 5.0);
    b.setValue(2, 1, 2, 1, 1, 2, 1.0);
    b.setValue(2, 1, 2, 1, 2, 1, 2.0);
    b.setValue(2, 1, 2, 1, 2, 2, 1.0);

    b.setValue(2, 1, 2, 2, 1, 1, 6.0);
    b.setValue(2, 1, 2, 2, 1, 2, 5.0);
    b.setValue(2, 1, 2, 2, 2, 1, 4.0);
    b.setValue(2, 1, 2, 2, 2, 2, 1.0);

    b.setValue(2, 1, 2, 3, 1, 1, 1.0);
    b.setValue(2, 1, 2, 3, 1, 2, 2.0);
    b.setValue(2, 1, 2, 3, 2, 1, 3.0);
    b.setValue(2, 1, 2, 3, 2, 2, 1.0);

    b.setValue(2, 2, 1, 1, 1, 1, 1.0);
    b.setValue(2, 2, 1, 1, 1, 2, 2.0);
    b.setValue(2, 2, 1, 1, 2, 1, 3.0);
    b.setValue(2, 2, 1, 1, 2, 2, 1.0);

    b.setValue(2, 2, 1, 2, 1, 1, 1.0);
    b.setValue(2, 2, 1, 2, 1, 2, 3.0);
    b.setValue(2, 2, 1, 2, 2, 1, 3.0);
    b.setValue(2, 2, 1, 2, 2, 2, 2.0);

    b.setValue(2, 2, 1, 3, 1, 1, 3.0);
    b.setValue(2, 2, 1, 3, 1, 2, 4.0);
    b.setValue(2, 2, 1, 3, 2, 1, 1.0);
    b.setValue(2, 2, 1, 3, 2, 2, 2.0);

    b.setValue(2, 2, 2, 1, 1, 1, 5.0);
    b.setValue(2, 2, 2, 1, 1, 2, 1.0);
    b.setValue(2, 2, 2, 1, 2, 1, 2.0);
    b.setValue(2, 2, 2, 1, 2, 2, 1.0);

    b.setValue(2, 2, 2, 2, 1, 1, 6.0);
    b.setValue(2, 2, 2, 2, 1, 2, 5.0);
    b.setValue(2, 2, 2, 2, 2, 1, 4.0);
    b.setValue(2, 2, 2, 2, 2, 2, 1.0);

    b.setValue(2, 2, 2, 3, 1, 1, 1.0);
    b.setValue(2, 2, 2, 3, 1, 2, 2.0);
    b.setValue(2, 2, 2, 3, 2, 1, 3.0);
    b.setValue(2, 2, 2, 3, 2, 2, 1.0);

    Tensor c = a.nmDOTnmijkl(b);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");

    assertEquals(7.0, c.getValue(1, 1, 1, 1), 0.0);
    assertEquals(14.0, c.getValue(1, 1, 1, 2), 0.0);
    assertEquals(21.0, c.getValue(1, 1, 2, 1), 0.0);
    assertEquals(7.0, c.getValue(1, 1, 2, 2), 0.0);

    assertEquals(7.0, c.getValue(1, 2, 1, 1), 0.0);
    assertEquals(21.0, c.getValue(1, 2, 1, 2), 0.0);
    assertEquals(21.0, c.getValue(1, 2, 2, 1), 0.0);
    assertEquals(14.0, c.getValue(1, 2, 2, 2), 0.0);

    assertEquals(21.0, c.getValue(1, 3, 1, 1), 0.0);
    assertEquals(28.0, c.getValue(1, 3, 1, 2), 0.0);
    assertEquals(7.0, c.getValue(1, 3, 2, 1), 0.0);
    assertEquals(14.0, c.getValue(1, 3, 2, 2), 0.0);

    assertEquals(35.0, c.getValue(2, 1, 1, 1), 0.0);
    assertEquals(7.0, c.getValue(2, 1, 1, 2), 0.0);
    assertEquals(14.0, c.getValue(2, 1, 2, 1), 0.0);
    assertEquals(7.0, c.getValue(2, 1, 2, 2), 0.0);

    assertEquals(42.0, c.getValue(2, 2, 1, 1), 0.0);
    assertEquals(35.0, c.getValue(2, 2, 1, 2), 0.0);
    assertEquals(28.0, c.getValue(2, 2, 2, 1), 0.0);
    assertEquals(7.0, c.getValue(2, 2, 2, 2), 0.0);

    assertEquals(7.0, c.getValue(2, 3, 1, 1), 0.0);
    assertEquals(14.0, c.getValue(2, 3, 1, 2), 0.0);
    assertEquals(21.0, c.getValue(2, 3, 2, 1), 0.0);
    assertEquals(7.0, c.getValue(2, 3, 2, 2), 0.0);

    System.out.println("-------------------------------------------------");
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijkDOTk(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjkDOTkTensor() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijkDOTk");

    Tensor a = new Tensor(1, 3);
    a.setValue(1, 1.0);
    a.setValue(2, 2.0);
    a.setValue(3, 3.0);
    int[] dim = { 2, 3, 3 };
    Tensor b = new Tensor(3, dim);
    b.setValue(1, 1, 1, 1.0);
    b.setValue(1, 1, 2, 2.0);
    b.setValue(1, 1, 3, 1.0);
    b.setValue(1, 2, 1, 3.0);
    b.setValue(1, 2, 2, 1.0);
    b.setValue(1, 2, 3, 2.0);
    b.setValue(1, 3, 1, 1.0);
    b.setValue(1, 3, 2, 3.0);
    b.setValue(1, 3, 3, 2.0);

    b.setValue(2, 1, 1, 3.0);
    b.setValue(2, 1, 2, 2.0);
    b.setValue(2, 1, 3, 6.0);
    b.setValue(2, 2, 1, 4.0);
    b.setValue(2, 2, 2, 1.0);
    b.setValue(2, 2, 3, 2.0);
    b.setValue(2, 3, 1, 3.0);
    b.setValue(2, 3, 2, 2.0);
    b.setValue(2, 3, 3, 1.0);

    Tensor c = b.ijkDOTk(a);
    assertEquals(8.0, c.getValue(1, 1), 0.0);
    assertEquals(11.0, c.getValue(1, 2), 0.0);
    assertEquals(13.0, c.getValue(1, 3), 0.0);
    assertEquals(25.0, c.getValue(2, 1), 0.0);
    assertEquals(12.0, c.getValue(2, 2), 0.0);
    assertEquals(10.0, c.getValue(2, 3), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijkDOTjk(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjkDOTjkTensor() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijkDOTjk");

    Tensor a = new Tensor(2, 3);
    a.setValue(1, 1, 1.0);
    a.setValue(1, 2, 2.0);
    a.setValue(1, 3, 3.0);
    a.setValue(2, 1, 1.0);
    a.setValue(2, 2, 3.0);
    a.setValue(2, 3, 4.0);
    a.setValue(3, 1, 2.0);
    a.setValue(3, 2, 1.0);
    a.setValue(3, 3, 2.0);

    int[] dim = { 2, 3, 3 };
    Tensor b = new Tensor(3, dim);
    b.setValue(1, 1, 1, 1.0);
    b.setValue(1, 1, 2, 2.0);
    b.setValue(1, 1, 3, 1.0);
    b.setValue(1, 2, 1, 3.0);
    b.setValue(1, 2, 2, 1.0);
    b.setValue(1, 2, 3, 2.0);
    b.setValue(1, 3, 1, 1.0);
    b.setValue(1, 3, 2, 3.0);
    b.setValue(1, 3, 3, 2.0);

    b.setValue(2, 1, 1, 3.0);
    b.setValue(2, 1, 2, 2.0);
    b.setValue(2, 1, 3, 6.0);
    b.setValue(2, 2, 1, 4.0);
    b.setValue(2, 2, 2, 1.0);
    b.setValue(2, 2, 3, 2.0);
    b.setValue(2, 3, 1, 3.0);
    b.setValue(2, 3, 2, 2.0);
    b.setValue(2, 3, 3, 1.0);

    Tensor c = b.ijkDOTjk(a);
    assertEquals(31.0, c.getValue(1), 0.0);
    assertEquals(50.0, c.getValue(2), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijkDOTijk(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjkDOTijkTensor() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijkDOTijk");

    int[] dim = { 2, 3, 3 };
    Tensor b = new Tensor(3, dim);
    b.setValue(1, 1, 1, 1.0);
    b.setValue(1, 1, 2, 2.0);
    b.setValue(1, 1, 3, 1.0);
    b.setValue(1, 2, 1, 3.0);
    b.setValue(1, 2, 2, 1.0);
    b.setValue(1, 2, 3, 2.0);
    b.setValue(1, 3, 1, 1.0);
    b.setValue(1, 3, 2, 3.0);
    b.setValue(1, 3, 3, 2.0);

    b.setValue(2, 1, 1, 3.0);
    b.setValue(2, 1, 2, 2.0);
    b.setValue(2, 1, 3, 6.0);
    b.setValue(2, 2, 1, 4.0);
    b.setValue(2, 2, 2, 1.0);
    b.setValue(2, 2, 3, 2.0);
    b.setValue(2, 3, 1, 3.0);
    b.setValue(2, 3, 2, 2.0);
    b.setValue(2, 3, 3, 1.0);

    Tensor a = new Tensor(b);

    Tensor c = b.ijkDOTijk(a);
    assertEquals(118.0, c.getValue(), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijkDOTijkl(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjkDOTijklTensor() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijkDOTijkl");

    int[] dimA = { 2, 2, 2 };
    Tensor a = new Tensor(3, dimA);
    a.setValue(1, 1, 1, 1.0);
    a.setValue(1, 1, 2, 2.0);
    a.setValue(1, 2, 1, 3.0);
    a.setValue(1, 2, 2, 1.0);
    a.setValue(2, 1, 1, 3.0);
    a.setValue(2, 1, 2, 1.0);
    a.setValue(2, 2, 1, 4.0);
    a.setValue(2, 2, 2, 1.0);

    int[] dimB = { 2, 2, 2, 1 };
    Tensor b = new Tensor(4, dimB);
    b.setValue(1, 1, 1, 1, 1.0);
    b.setValue(1, 1, 2, 1, 2.0);
    b.setValue(1, 2, 1, 1, 3.0);
    b.setValue(1, 2, 2, 1, 4.0);
    b.setValue(2, 1, 1, 1, 5.0);
    b.setValue(2, 1, 2, 1, 6.0);
    b.setValue(2, 2, 1, 1, 2.0);
    b.setValue(2, 2, 2, 1, 3.0);

    Tensor c = a.ijkDOTijkl(b);
    assertEquals(50.0, c.getValue(1), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijklDOT2l(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjklDOTlTensor() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijklDOTl");

    int[] dim = { 2, 3, 2, 2 };
    Tensor a = new Tensor(4, dim);
    a.setValue(1, 1, 1, 1, 1.0);
    a.setValue(1, 1, 1, 2, 2.0);
    a.setValue(1, 1, 2, 1, 3.0);
    a.setValue(1, 1, 2, 2, 1.0);

    a.setValue(1, 2, 1, 1, 1.0);
    a.setValue(1, 2, 1, 2, 3.0);
    a.setValue(1, 2, 2, 1, 3.0);
    a.setValue(1, 2, 2, 2, 2.0);

    a.setValue(1, 3, 1, 1, 3.0);
    a.setValue(1, 3, 1, 2, 4.0);
    a.setValue(1, 3, 2, 1, 1.0);
    a.setValue(1, 3, 2, 2, 2.0);

    a.setValue(2, 1, 1, 1, 5.0);
    a.setValue(2, 1, 1, 2, 1.0);
    a.setValue(2, 1, 2, 1, 2.0);
    a.setValue(2, 1, 2, 2, 1.0);

    a.setValue(2, 2, 1, 1, 6.0);
    a.setValue(2, 2, 1, 2, 5.0);
    a.setValue(2, 2, 2, 1, 4.0);
    a.setValue(2, 2, 2, 2, 1.0);

    a.setValue(2, 3, 1, 1, 1.0);
    a.setValue(2, 3, 1, 2, 2.0);
    a.setValue(2, 3, 2, 1, 3.0);
    a.setValue(2, 3, 2, 2, 1.0);

    Tensor b = new Tensor(1, 2);
    b.setValue(1, 1.0);
    b.setValue(2, 2.0);

    Tensor c = a.ijklDOTl(b);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");

    assertEquals(5.0, c.getValue(1, 1, 1), 0.0);
    assertEquals(5.0, c.getValue(1, 1, 2), 0.0);
    assertEquals(7.0, c.getValue(1, 2, 1), 0.0);
    assertEquals(7.0, c.getValue(1, 2, 2), 0.0);
    assertEquals(11.0, c.getValue(1, 3, 1), 0.0);
    assertEquals(5.0, c.getValue(1, 3, 2), 0.0);

    assertEquals(7.0, c.getValue(2, 1, 1), 0.0);
    assertEquals(4.0, c.getValue(2, 1, 2), 0.0);
    assertEquals(16.0, c.getValue(2, 2, 1), 0.0);
    assertEquals(6.0, c.getValue(2, 2, 2), 0.0);
    assertEquals(5.0, c.getValue(2, 3, 1), 0.0);
    assertEquals(5.0, c.getValue(2, 3, 2), 0.0);
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijklDOTkl(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjklDOTklTensor() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijklDOTkl");

    int[] dim = { 2, 3, 2, 2 };
    Tensor a = new Tensor(4, dim);
    a.setValue(1, 1, 1, 1, 1.0);
    a.setValue(1, 1, 1, 2, 2.0);
    a.setValue(1, 1, 2, 1, 3.0);
    a.setValue(1, 1, 2, 2, 1.0);

    a.setValue(1, 2, 1, 1, 1.0);
    a.setValue(1, 2, 1, 2, 3.0);
    a.setValue(1, 2, 2, 1, 3.0);
    a.setValue(1, 2, 2, 2, 2.0);

    a.setValue(1, 3, 1, 1, 3.0);
    a.setValue(1, 3, 1, 2, 4.0);
    a.setValue(1, 3, 2, 1, 1.0);
    a.setValue(1, 3, 2, 2, 2.0);

    a.setValue(2, 1, 1, 1, 5.0);
    a.setValue(2, 1, 1, 2, 1.0);
    a.setValue(2, 1, 2, 1, 2.0);
    a.setValue(2, 1, 2, 2, 1.0);

    a.setValue(2, 2, 1, 1, 6.0);
    a.setValue(2, 2, 1, 2, 5.0);
    a.setValue(2, 2, 2, 1, 4.0);
    a.setValue(2, 2, 2, 2, 1.0);

    a.setValue(2, 3, 1, 1, 1.0);
    a.setValue(2, 3, 1, 2, 2.0);
    a.setValue(2, 3, 2, 1, 3.0);
    a.setValue(2, 3, 2, 2, 1.0);

    Tensor b = new Tensor(2, 2);
    b.setValue(1, 1, 1.0);
    b.setValue(1, 2, 2.0);
    b.setValue(2, 1, 3.0);
    b.setValue(2, 2, 1.0);

    Tensor c = a.ijklDOTkl(b);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");

    assertEquals(15.0, c.getValue(1, 1), 0.0);
    assertEquals(18.0, c.getValue(1, 2), 0.0);
    assertEquals(16.0, c.getValue(1, 3), 0.0);
    assertEquals(14.0, c.getValue(2, 1), 0.0);
    assertEquals(29.0, c.getValue(2, 2), 0.0);
    assertEquals(15.0, c.getValue(2, 3), 0.0);
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijklDOTjkl(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjklDOTjklTensor() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijklDOTjkl");

    int[] dim = { 2, 3, 2, 2 };
    Tensor a = new Tensor(4, dim);
    a.setValue(1, 1, 1, 1, 1.0);
    a.setValue(1, 1, 1, 2, 2.0);
    a.setValue(1, 1, 2, 1, 3.0);
    a.setValue(1, 1, 2, 2, 1.0);

    a.setValue(1, 2, 1, 1, 1.0);
    a.setValue(1, 2, 1, 2, 3.0);
    a.setValue(1, 2, 2, 1, 3.0);
    a.setValue(1, 2, 2, 2, 2.0);

    a.setValue(1, 3, 1, 1, 3.0);
    a.setValue(1, 3, 1, 2, 4.0);
    a.setValue(1, 3, 2, 1, 1.0);
    a.setValue(1, 3, 2, 2, 2.0);

    a.setValue(2, 1, 1, 1, 5.0);
    a.setValue(2, 1, 1, 2, 1.0);
    a.setValue(2, 1, 2, 1, 2.0);
    a.setValue(2, 1, 2, 2, 1.0);

    a.setValue(2, 2, 1, 1, 6.0);
    a.setValue(2, 2, 1, 2, 5.0);
    a.setValue(2, 2, 2, 1, 4.0);
    a.setValue(2, 2, 2, 2, 1.0);

    a.setValue(2, 3, 1, 1, 1.0);
    a.setValue(2, 3, 1, 2, 2.0);
    a.setValue(2, 3, 2, 1, 3.0);
    a.setValue(2, 3, 2, 2, 1.0);

    int[] dimB = { 3, 2, 2 };
    Tensor b = new Tensor(3, dimB);
    b.setValue(1, 1, 1, 1.0);
    b.setValue(1, 1, 2, 2.0);
    b.setValue(1, 2, 1, 2.0);
    b.setValue(1, 2, 2, 2.0);

    b.setValue(2, 1, 1, 3.0);
    b.setValue(2, 1, 2, 1.0);
    b.setValue(2, 2, 1, 3.0);
    b.setValue(2, 2, 2, 2.0);

    b.setValue(3, 1, 1, 1.0);
    b.setValue(3, 1, 2, 3.0);
    b.setValue(3, 2, 1, 1.0);
    b.setValue(3, 2, 2, 2.0);

    Tensor c = a.ijklDOTjkl(b);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");

    assertEquals(52.0, c.getValue(1), 0.0);
    assertEquals(62.0, c.getValue(2), 0.0);
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijklDOTijkl(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjklDOTijklTensor() {

    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijklDOTijkl");

    int[] dim = { 2, 3, 2, 2 };
    Tensor a = new Tensor(4, dim);
    a.setValue(1, 1, 1, 1, 1.0);
    a.setValue(1, 1, 1, 2, 2.0);
    a.setValue(1, 1, 2, 1, 3.0);
    a.setValue(1, 1, 2, 2, 1.0);

    a.setValue(1, 2, 1, 1, 1.0);
    a.setValue(1, 2, 1, 2, 3.0);
    a.setValue(1, 2, 2, 1, 3.0);
    a.setValue(1, 2, 2, 2, 2.0);

    a.setValue(1, 3, 1, 1, 3.0);
    a.setValue(1, 3, 1, 2, 4.0);
    a.setValue(1, 3, 2, 1, 1.0);
    a.setValue(1, 3, 2, 2, 2.0);

    a.setValue(2, 1, 1, 1, 5.0);
    a.setValue(2, 1, 1, 2, 1.0);
    a.setValue(2, 1, 2, 1, 2.0);
    a.setValue(2, 1, 2, 2, 1.0);

    a.setValue(2, 2, 1, 1, 6.0);
    a.setValue(2, 2, 1, 2, 5.0);
    a.setValue(2, 2, 2, 1, 4.0);
    a.setValue(2, 2, 2, 2, 1.0);

    a.setValue(2, 3, 1, 1, 1.0);
    a.setValue(2, 3, 1, 2, 2.0);
    a.setValue(2, 3, 2, 1, 3.0);
    a.setValue(2, 3, 2, 2, 1.0);

    Tensor b = new Tensor(a);

    Tensor c = a.ijklDOTijkl(b);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");

    assertEquals(192.0, c.getValue(), 0.0);
  }

}
>>>>>>> refs/heads/style
