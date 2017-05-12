/**
 * 
 */

package br.ufmg.dees.insane.util;

import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import junit.framework.TestCase;

/**
 * .
 * @author lapo
 *
 */
public class TensorTestDotProducts extends TestCase {

  /**
   * (non-Javadoc)
   * 
   * @see junit.framework.TestCase#setUp()
   */
  protected void setUp() throws Exception {
    super.setUp();
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#idoti(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIdoTiTensor() {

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
    System.out.println("c = " + a.idoti(b) + " ");
    System.out.println("-------------------------------------------------");

    assertEquals(70.0, a.idoti(b).getValue(), 0.0);

  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#idotij(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIdoTijTensor() {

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

    Tensor c = a.idotij(b);

    assertEquals(18.0, c.getValue(1), 0.0);
    assertEquals(11, c.getValue(2), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");

  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#idotijk(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIdoTijkTensor() {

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

    Tensor c = a.idotijk(b);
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
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#idotijkl(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIdoTijklTensor() {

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

    Tensor c = a.idotijkl(b);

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
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijdotj(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjDoTjTensor() {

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

    Tensor c = b.ijdotj(a);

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
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijdotij(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjDoTijTensor() {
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

    Tensor c = a.ijdotij(b);

    assertEquals(28.0, c.getValue(), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijdotijk(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjDoTijkTensor() {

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

    Tensor c = a.ijdotijk(b);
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
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijdotijkl(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjDoTijklTensor() {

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

    Tensor c = a.ijdotijkl(b);
    assertEquals(24.0, c.getValue(1, 1), 0.0);
    assertEquals(31.0, c.getValue(2, 1), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");

  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#nmdotnmijkl(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testNmDoTnmijklTensor() {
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

    Tensor c = a.nmdotnmijkl(b);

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
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijkdotk(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjkDoTkTensor() {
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

    Tensor c = b.ijkdotk(a);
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
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijkdotjk(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjkDoTjkTensor() {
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

    Tensor c = b.ijkdotjk(a);
    assertEquals(31.0, c.getValue(1), 0.0);
    assertEquals(50.0, c.getValue(2), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijkdotijk(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjkDoTijkTensor() {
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

    Tensor c = b.ijkdotijk(a);
    assertEquals(118.0, c.getValue(), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijkdotijkl(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjkDoTijklTensor() {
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

    Tensor c = a.ijkdotijkl(b);
    assertEquals(50.0, c.getValue(1), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijkldot2l(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjklDoTlTensor() {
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

    Tensor c = a.ijkldotl(b);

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
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijkldotkl(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjklDoTklTensor() {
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

    Tensor c = a.ijkldotkl(b);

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
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijkldotjkl(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjklDoTjklTensor() {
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

    Tensor c = a.ijkldotjkl(b);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");

    assertEquals(52.0, c.getValue(1), 0.0);
    assertEquals(62.0, c.getValue(2), 0.0);
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#ijkldotijkl(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testIjklDoTijklTensor() {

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

    Tensor c = a.ijkldotijkl(b);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");

    assertEquals(192.0, c.getValue(), 0.0);
  }
  
  /**
   * Test testIjmnDoTmnklTensor.
   */
  public void testIjmnDoTmnklTensor() {
    
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijmnDOTmnkl");
    
    int[] dimA = { 2, 2, 2, 2 };
    int[] dimB = { 2, 2, 1, 1 };
    
    Tensor a = new Tensor(4, dimA);
    a.setValue(1, 1, 1, 1, 1.0);
    a.setValue(1, 1, 1, 2, 2.0);
    a.setValue(1, 1, 2, 1, 3.0);
    a.setValue(1, 1, 2, 2, 4.0);
    
    a.setValue(1, 2, 1, 1, 5.0);
    a.setValue(1, 2, 1, 2, 6.0);
    a.setValue(1, 2, 2, 1, 7.0);
    a.setValue(1, 2, 2, 2, 8.0);
    
    a.setValue(2, 1, 1, 1, 9.0);
    a.setValue(2, 1, 1, 2, 10.0);
    a.setValue(2, 1, 2, 1, 11.0);
    a.setValue(2, 1, 2, 2, 12.0);
    
    a.setValue(2, 2, 1, 1, 13.0);
    a.setValue(2, 2, 1, 2, 14.0);
    a.setValue(2, 2, 2, 1, 15.0);
    a.setValue(2, 2, 2, 2, 16.0);
    
    Tensor b = new Tensor(4, dimB);
    b.setValue(1, 1, 1, 1, 1.0);
    b.setValue(1, 2, 1, 1, 2.0);
    b.setValue(2, 1, 1, 1, 3.0);
    b.setValue(2, 2, 1, 1, 4.0);
    
    Tensor c = a.ijmndotmnkl(b);
    
    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");

    assertEquals(30.0, c.getValue(1, 1, 1, 1), 0.0);
    assertEquals(70.0, c.getValue(1, 2, 1, 1), 0.0);
    assertEquals(110.0, c.getValue(2, 1, 1, 1), 0.0);
    assertEquals(150.0, c.getValue(2, 2, 1, 1), 0.0);
    
    
  }
  
  /**
   * Test testIjmnDoTklmnTensor.
   */
  public void testIjmnDoTklmnTensor() {
    
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: ijmnDOTklmn");
    
    int[] dimA = { 2, 2, 2, 2 };
    int[] dimB = { 1, 1, 2, 2 };
    
    Tensor a = new Tensor(4, dimA);
    a.setValue(1, 1, 1, 1, 1.0);
    a.setValue(1, 1, 1, 2, 2.0);
    a.setValue(1, 1, 2, 1, 3.0);
    a.setValue(1, 1, 2, 2, 4.0);
    
    a.setValue(1, 2, 1, 1, 5.0);
    a.setValue(1, 2, 1, 2, 6.0);
    a.setValue(1, 2, 2, 1, 7.0);
    a.setValue(1, 2, 2, 2, 8.0);
    
    a.setValue(2, 1, 1, 1, 9.0);
    a.setValue(2, 1, 1, 2, 10.0);
    a.setValue(2, 1, 2, 1, 11.0);
    a.setValue(2, 1, 2, 2, 12.0);
    
    a.setValue(2, 2, 1, 1, 13.0);
    a.setValue(2, 2, 1, 2, 14.0);
    a.setValue(2, 2, 2, 1, 15.0);
    a.setValue(2, 2, 2, 2, 16.0);
    
    Tensor b = new Tensor(4, dimB);
    b.setValue(1, 1, 1, 1, 1.0);
    b.setValue(1, 1, 1, 2, 2.0);
    b.setValue(1, 1, 2, 1, 3.0);
    b.setValue(1, 1, 2, 2, 4.0);
    
    Tensor c = a.ijmndotklmn(b);
    
    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");

    assertEquals(30.0, c.getValue(1, 1, 1, 1), 0.0);
    assertEquals(70.0, c.getValue(1, 2, 1, 1), 0.0);
    assertEquals(110.0, c.getValue(2, 1, 1, 1), 0.0);
    assertEquals(150.0, c.getValue(2, 2, 1, 1), 0.0);
    
    
  }

  
  
}
