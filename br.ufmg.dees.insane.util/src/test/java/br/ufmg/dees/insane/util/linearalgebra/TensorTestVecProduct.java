<<<<<<< HEAD
package br.ufmg.dees.insane.util.linearalgebra;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;

public class TensorTestVecProduct {

  @Before
  public void setUp() throws Exception {
  }

  @Test
  public void testIjVECkl() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: Tensor Product ijVECkl");

    Tensor a = new Tensor(2, 2);
    a.setValue(1, 1, 1);
    a.setValue(1, 2, 2);
    a.setValue(2, 1, 3);
    a.setValue(2, 2, 4);

    Tensor b = new Tensor(2, 2);
    b.setValue(1, 1, 5);
    b.setValue(1, 2, 6);
    b.setValue(2, 1, 7);
    b.setValue(2, 2, 8);

    Tensor c = a.ijVECkl(b);

    assertEquals(5, c.getValue(1, 1, 1, 1), 0.0);
    assertEquals(6, c.getValue(1, 1, 1, 2), 0.0);
    assertEquals(7, c.getValue(1, 1, 2, 1), 0.0);
    assertEquals(8, c.getValue(1, 1, 2, 2), 0.0);

    assertEquals(10, c.getValue(1, 2, 1, 1), 0.0);
    assertEquals(12, c.getValue(1, 2, 1, 2), 0.0);
    assertEquals(14, c.getValue(1, 2, 2, 1), 0.0);
    assertEquals(16, c.getValue(1, 2, 2, 2), 0.0);

    assertEquals(15, c.getValue(2, 1, 1, 1), 0.0);
    assertEquals(18, c.getValue(2, 1, 1, 2), 0.0);
    assertEquals(21, c.getValue(2, 1, 2, 1), 0.0);
    assertEquals(24, c.getValue(2, 1, 2, 2), 0.0);

    assertEquals(20, c.getValue(2, 2, 1, 1), 0.0);
    assertEquals(24, c.getValue(2, 2, 1, 2), 0.0);
    assertEquals(28, c.getValue(2, 2, 2, 1), 0.0);
    assertEquals(32, c.getValue(2, 2, 2, 2), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");
  }

  @Test
  public void testMijVECnkl() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: Tensor Product mijVECnkl");

    int[] dimA = { 2, 2, 2 };
    Tensor a = new Tensor(3, dimA);
    a.setValue(1, 1, 1, 1.0);
    a.setValue(1, 1, 2, 2.0);
    a.setValue(1, 2, 1, 3.0);
    a.setValue(1, 2, 2, 4.0);
    a.setValue(2, 1, 1, 5.0);
    a.setValue(2, 1, 2, 6.0);
    a.setValue(2, 2, 1, 7.0);
    a.setValue(2, 2, 2, 8.0);

    int[] dimB = { 3, 1, 3 };
    Tensor b = new Tensor(3, dimB);
    b.setValue(1, 1, 1, 1.0);
    b.setValue(1, 1, 2, 2.0);
    b.setValue(1, 1, 3, 3.0);
    b.setValue(2, 1, 1, 4.0);
    b.setValue(2, 1, 2, 5.0);
    b.setValue(2, 1, 3, 6.0);
    b.setValue(3, 1, 1, 7.0);
    b.setValue(3, 1, 2, 8.0);
    b.setValue(3, 1, 3, 9.0);

    Tensor c = a.mijVECnkl(b);

    assertEquals(1.0, c.getValue(1, 1, 1, 1, 1, 1), 0.0);
    assertEquals(2.0, c.getValue(1, 1, 1, 1, 1, 2), 0.0);
    assertEquals(3.0, c.getValue(1, 1, 1, 1, 1, 3), 0.0);
    assertEquals(2.0, c.getValue(1, 1, 1, 2, 1, 1), 0.0);
    assertEquals(4.0, c.getValue(1, 1, 1, 2, 1, 2), 0.0);
    assertEquals(6.0, c.getValue(1, 1, 1, 2, 1, 3), 0.0);
    assertEquals(3.0, c.getValue(1, 1, 2, 1, 1, 1), 0.0);
    assertEquals(6.0, c.getValue(1, 1, 2, 1, 1, 2), 0.0);
    assertEquals(9.0, c.getValue(1, 1, 2, 1, 1, 3), 0.0);
    assertEquals(4.0, c.getValue(1, 1, 2, 2, 1, 1), 0.0);
    assertEquals(8.0, c.getValue(1, 1, 2, 2, 1, 2), 0.0);
    assertEquals(12.0, c.getValue(1, 1, 2, 2, 1, 3), 0.0);

    assertEquals(4.0, c.getValue(1, 2, 1, 1, 1, 1), 0.0);
    assertEquals(5.0, c.getValue(1, 2, 1, 1, 1, 2), 0.0);
    assertEquals(6.0, c.getValue(1, 2, 1, 1, 1, 3), 0.0);
    assertEquals(8.0, c.getValue(1, 2, 1, 2, 1, 1), 0.0);
    assertEquals(10.0, c.getValue(1, 2, 1, 2, 1, 2), 0.0);
    assertEquals(12.0, c.getValue(1, 2, 1, 2, 1, 3), 0.0);
    assertEquals(12.0, c.getValue(1, 2, 2, 1, 1, 1), 0.0);
    assertEquals(15.0, c.getValue(1, 2, 2, 1, 1, 2), 0.0);
    assertEquals(18.0, c.getValue(1, 2, 2, 1, 1, 3), 0.0);
    assertEquals(16.0, c.getValue(1, 2, 2, 2, 1, 1), 0.0);
    assertEquals(20.0, c.getValue(1, 2, 2, 2, 1, 2), 0.0);
    assertEquals(24.0, c.getValue(1, 2, 2, 2, 1, 3), 0.0);

    assertEquals(7.0, c.getValue(1, 3, 1, 1, 1, 1), 0.0);
    assertEquals(8.0, c.getValue(1, 3, 1, 1, 1, 2), 0.0);
    assertEquals(9.0, c.getValue(1, 3, 1, 1, 1, 3), 0.0);
    assertEquals(14.0, c.getValue(1, 3, 1, 2, 1, 1), 0.0);
    assertEquals(16.0, c.getValue(1, 3, 1, 2, 1, 2), 0.0);
    assertEquals(18.0, c.getValue(1, 3, 1, 2, 1, 3), 0.0);
    assertEquals(21.0, c.getValue(1, 3, 2, 1, 1, 1), 0.0);
    assertEquals(24.0, c.getValue(1, 3, 2, 1, 1, 2), 0.0);
    assertEquals(27.0, c.getValue(1, 3, 2, 1, 1, 3), 0.0);
    assertEquals(28.0, c.getValue(1, 3, 2, 2, 1, 1), 0.0);
    assertEquals(32.0, c.getValue(1, 3, 2, 2, 1, 2), 0.0);
    assertEquals(36.0, c.getValue(1, 3, 2, 2, 1, 3), 0.0);

    assertEquals(5.0, c.getValue(2, 1, 1, 1, 1, 1), 0.0);
    assertEquals(10.0, c.getValue(2, 1, 1, 1, 1, 2), 0.0);
    assertEquals(15.0, c.getValue(2, 1, 1, 1, 1, 3), 0.0);
    assertEquals(6.0, c.getValue(2, 1, 1, 2, 1, 1), 0.0);
    assertEquals(12.0, c.getValue(2, 1, 1, 2, 1, 2), 0.0);
    assertEquals(18.0, c.getValue(2, 1, 1, 2, 1, 3), 0.0);
    assertEquals(7.0, c.getValue(2, 1, 2, 1, 1, 1), 0.0);
    assertEquals(14.0, c.getValue(2, 1, 2, 1, 1, 2), 0.0);
    assertEquals(21.0, c.getValue(2, 1, 2, 1, 1, 3), 0.0);
    assertEquals(8.0, c.getValue(2, 1, 2, 2, 1, 1), 0.0);
    assertEquals(16.0, c.getValue(2, 1, 2, 2, 1, 2), 0.0);
    assertEquals(24.0, c.getValue(2, 1, 2, 2, 1, 3), 0.0);

    assertEquals(20.0, c.getValue(2, 2, 1, 1, 1, 1), 0.0);
    assertEquals(25.0, c.getValue(2, 2, 1, 1, 1, 2), 0.0);
    assertEquals(30.0, c.getValue(2, 2, 1, 1, 1, 3), 0.0);
    assertEquals(24.0, c.getValue(2, 2, 1, 2, 1, 1), 0.0);
    assertEquals(30.0, c.getValue(2, 2, 1, 2, 1, 2), 0.0);
    assertEquals(36.0, c.getValue(2, 2, 1, 2, 1, 3), 0.0);
    assertEquals(28.0, c.getValue(2, 2, 2, 1, 1, 1), 0.0);
    assertEquals(35.0, c.getValue(2, 2, 2, 1, 1, 2), 0.0);
    assertEquals(42.0, c.getValue(2, 2, 2, 1, 1, 3), 0.0);
    assertEquals(32.0, c.getValue(2, 2, 2, 2, 1, 1), 0.0);
    assertEquals(40.0, c.getValue(2, 2, 2, 2, 1, 2), 0.0);
    assertEquals(48.0, c.getValue(2, 2, 2, 2, 1, 3), 0.0);

    assertEquals(35.0, c.getValue(2, 3, 1, 1, 1, 1), 0.0);
    assertEquals(40.0, c.getValue(2, 3, 1, 1, 1, 2), 0.0);
    assertEquals(45.0, c.getValue(2, 3, 1, 1, 1, 3), 0.0);
    assertEquals(42.0, c.getValue(2, 3, 1, 2, 1, 1), 0.0);
    assertEquals(48.0, c.getValue(2, 3, 1, 2, 1, 2), 0.0);
    assertEquals(54.0, c.getValue(2, 3, 1, 2, 1, 3), 0.0);
    assertEquals(49.0, c.getValue(2, 3, 2, 1, 1, 1), 0.0);
    assertEquals(56.0, c.getValue(2, 3, 2, 1, 1, 2), 0.0);
    assertEquals(63.0, c.getValue(2, 3, 2, 1, 1, 3), 0.0);
    assertEquals(56.0, c.getValue(2, 3, 2, 2, 1, 1), 0.0);
    assertEquals(64.0, c.getValue(2, 3, 2, 2, 1, 2), 0.0);
    assertEquals(72.0, c.getValue(2, 3, 2, 2, 1, 3), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");
  }
}
=======
package br.ufmg.dees.insane.util.linearalgebra;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;

public class TensorTestVecProduct {

  @Before
  public void setUp() throws Exception {
  }

  @Test
  public void testIjVECkl() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: Tensor Product ijVECkl");

    Tensor a = new Tensor(2, 2);
    a.setValue(1, 1, 1);
    a.setValue(1, 2, 2);
    a.setValue(2, 1, 3);
    a.setValue(2, 2, 4);

    Tensor b = new Tensor(2, 2);
    b.setValue(1, 1, 5);
    b.setValue(1, 2, 6);
    b.setValue(2, 1, 7);
    b.setValue(2, 2, 8);

    Tensor c = a.ijVECkl(b);

    assertEquals(5, c.getValue(1, 1, 1, 1), 0.0);
    assertEquals(6, c.getValue(1, 1, 1, 2), 0.0);
    assertEquals(7, c.getValue(1, 1, 2, 1), 0.0);
    assertEquals(8, c.getValue(1, 1, 2, 2), 0.0);

    assertEquals(10, c.getValue(1, 2, 1, 1), 0.0);
    assertEquals(12, c.getValue(1, 2, 1, 2), 0.0);
    assertEquals(14, c.getValue(1, 2, 2, 1), 0.0);
    assertEquals(16, c.getValue(1, 2, 2, 2), 0.0);

    assertEquals(15, c.getValue(2, 1, 1, 1), 0.0);
    assertEquals(18, c.getValue(2, 1, 1, 2), 0.0);
    assertEquals(21, c.getValue(2, 1, 2, 1), 0.0);
    assertEquals(24, c.getValue(2, 1, 2, 2), 0.0);

    assertEquals(20, c.getValue(2, 2, 1, 1), 0.0);
    assertEquals(24, c.getValue(2, 2, 1, 2), 0.0);
    assertEquals(28, c.getValue(2, 2, 2, 1), 0.0);
    assertEquals(32, c.getValue(2, 2, 2, 2), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");
  }

  @Test
  public void testMijVECnkl() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: Tensor Product mijVECnkl");

    int[] dimA = { 2, 2, 2 };
    Tensor a = new Tensor(3, dimA);
    a.setValue(1, 1, 1, 1.0);
    a.setValue(1, 1, 2, 2.0);
    a.setValue(1, 2, 1, 3.0);
    a.setValue(1, 2, 2, 4.0);
    a.setValue(2, 1, 1, 5.0);
    a.setValue(2, 1, 2, 6.0);
    a.setValue(2, 2, 1, 7.0);
    a.setValue(2, 2, 2, 8.0);

    int[] dimB = { 3, 1, 3 };
    Tensor b = new Tensor(3, dimB);
    b.setValue(1, 1, 1, 1.0);
    b.setValue(1, 1, 2, 2.0);
    b.setValue(1, 1, 3, 3.0);
    b.setValue(2, 1, 1, 4.0);
    b.setValue(2, 1, 2, 5.0);
    b.setValue(2, 1, 3, 6.0);
    b.setValue(3, 1, 1, 7.0);
    b.setValue(3, 1, 2, 8.0);
    b.setValue(3, 1, 3, 9.0);

    Tensor c = a.mijVECnkl(b);

    assertEquals(1.0, c.getValue(1, 1, 1, 1, 1, 1), 0.0);
    assertEquals(2.0, c.getValue(1, 1, 1, 1, 1, 2), 0.0);
    assertEquals(3.0, c.getValue(1, 1, 1, 1, 1, 3), 0.0);
    assertEquals(2.0, c.getValue(1, 1, 1, 2, 1, 1), 0.0);
    assertEquals(4.0, c.getValue(1, 1, 1, 2, 1, 2), 0.0);
    assertEquals(6.0, c.getValue(1, 1, 1, 2, 1, 3), 0.0);
    assertEquals(3.0, c.getValue(1, 1, 2, 1, 1, 1), 0.0);
    assertEquals(6.0, c.getValue(1, 1, 2, 1, 1, 2), 0.0);
    assertEquals(9.0, c.getValue(1, 1, 2, 1, 1, 3), 0.0);
    assertEquals(4.0, c.getValue(1, 1, 2, 2, 1, 1), 0.0);
    assertEquals(8.0, c.getValue(1, 1, 2, 2, 1, 2), 0.0);
    assertEquals(12.0, c.getValue(1, 1, 2, 2, 1, 3), 0.0);

    assertEquals(4.0, c.getValue(1, 2, 1, 1, 1, 1), 0.0);
    assertEquals(5.0, c.getValue(1, 2, 1, 1, 1, 2), 0.0);
    assertEquals(6.0, c.getValue(1, 2, 1, 1, 1, 3), 0.0);
    assertEquals(8.0, c.getValue(1, 2, 1, 2, 1, 1), 0.0);
    assertEquals(10.0, c.getValue(1, 2, 1, 2, 1, 2), 0.0);
    assertEquals(12.0, c.getValue(1, 2, 1, 2, 1, 3), 0.0);
    assertEquals(12.0, c.getValue(1, 2, 2, 1, 1, 1), 0.0);
    assertEquals(15.0, c.getValue(1, 2, 2, 1, 1, 2), 0.0);
    assertEquals(18.0, c.getValue(1, 2, 2, 1, 1, 3), 0.0);
    assertEquals(16.0, c.getValue(1, 2, 2, 2, 1, 1), 0.0);
    assertEquals(20.0, c.getValue(1, 2, 2, 2, 1, 2), 0.0);
    assertEquals(24.0, c.getValue(1, 2, 2, 2, 1, 3), 0.0);

    assertEquals(7.0, c.getValue(1, 3, 1, 1, 1, 1), 0.0);
    assertEquals(8.0, c.getValue(1, 3, 1, 1, 1, 2), 0.0);
    assertEquals(9.0, c.getValue(1, 3, 1, 1, 1, 3), 0.0);
    assertEquals(14.0, c.getValue(1, 3, 1, 2, 1, 1), 0.0);
    assertEquals(16.0, c.getValue(1, 3, 1, 2, 1, 2), 0.0);
    assertEquals(18.0, c.getValue(1, 3, 1, 2, 1, 3), 0.0);
    assertEquals(21.0, c.getValue(1, 3, 2, 1, 1, 1), 0.0);
    assertEquals(24.0, c.getValue(1, 3, 2, 1, 1, 2), 0.0);
    assertEquals(27.0, c.getValue(1, 3, 2, 1, 1, 3), 0.0);
    assertEquals(28.0, c.getValue(1, 3, 2, 2, 1, 1), 0.0);
    assertEquals(32.0, c.getValue(1, 3, 2, 2, 1, 2), 0.0);
    assertEquals(36.0, c.getValue(1, 3, 2, 2, 1, 3), 0.0);

    assertEquals(5.0, c.getValue(2, 1, 1, 1, 1, 1), 0.0);
    assertEquals(10.0, c.getValue(2, 1, 1, 1, 1, 2), 0.0);
    assertEquals(15.0, c.getValue(2, 1, 1, 1, 1, 3), 0.0);
    assertEquals(6.0, c.getValue(2, 1, 1, 2, 1, 1), 0.0);
    assertEquals(12.0, c.getValue(2, 1, 1, 2, 1, 2), 0.0);
    assertEquals(18.0, c.getValue(2, 1, 1, 2, 1, 3), 0.0);
    assertEquals(7.0, c.getValue(2, 1, 2, 1, 1, 1), 0.0);
    assertEquals(14.0, c.getValue(2, 1, 2, 1, 1, 2), 0.0);
    assertEquals(21.0, c.getValue(2, 1, 2, 1, 1, 3), 0.0);
    assertEquals(8.0, c.getValue(2, 1, 2, 2, 1, 1), 0.0);
    assertEquals(16.0, c.getValue(2, 1, 2, 2, 1, 2), 0.0);
    assertEquals(24.0, c.getValue(2, 1, 2, 2, 1, 3), 0.0);

    assertEquals(20.0, c.getValue(2, 2, 1, 1, 1, 1), 0.0);
    assertEquals(25.0, c.getValue(2, 2, 1, 1, 1, 2), 0.0);
    assertEquals(30.0, c.getValue(2, 2, 1, 1, 1, 3), 0.0);
    assertEquals(24.0, c.getValue(2, 2, 1, 2, 1, 1), 0.0);
    assertEquals(30.0, c.getValue(2, 2, 1, 2, 1, 2), 0.0);
    assertEquals(36.0, c.getValue(2, 2, 1, 2, 1, 3), 0.0);
    assertEquals(28.0, c.getValue(2, 2, 2, 1, 1, 1), 0.0);
    assertEquals(35.0, c.getValue(2, 2, 2, 1, 1, 2), 0.0);
    assertEquals(42.0, c.getValue(2, 2, 2, 1, 1, 3), 0.0);
    assertEquals(32.0, c.getValue(2, 2, 2, 2, 1, 1), 0.0);
    assertEquals(40.0, c.getValue(2, 2, 2, 2, 1, 2), 0.0);
    assertEquals(48.0, c.getValue(2, 2, 2, 2, 1, 3), 0.0);

    assertEquals(35.0, c.getValue(2, 3, 1, 1, 1, 1), 0.0);
    assertEquals(40.0, c.getValue(2, 3, 1, 1, 1, 2), 0.0);
    assertEquals(45.0, c.getValue(2, 3, 1, 1, 1, 3), 0.0);
    assertEquals(42.0, c.getValue(2, 3, 1, 2, 1, 1), 0.0);
    assertEquals(48.0, c.getValue(2, 3, 1, 2, 1, 2), 0.0);
    assertEquals(54.0, c.getValue(2, 3, 1, 2, 1, 3), 0.0);
    assertEquals(49.0, c.getValue(2, 3, 2, 1, 1, 1), 0.0);
    assertEquals(56.0, c.getValue(2, 3, 2, 1, 1, 2), 0.0);
    assertEquals(63.0, c.getValue(2, 3, 2, 1, 1, 3), 0.0);
    assertEquals(56.0, c.getValue(2, 3, 2, 2, 1, 1), 0.0);
    assertEquals(64.0, c.getValue(2, 3, 2, 2, 1, 2), 0.0);
    assertEquals(72.0, c.getValue(2, 3, 2, 2, 1, 3), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("b = " + b + " ");
    System.out.println("c = " + c + " ");
    System.out.println("-------------------------------------------------");
  }
}
>>>>>>> refs/heads/style
