<<<<<<< HEAD
package br.ufmg.dees.insane.util.linearalgebra;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;

public class TensorTestGetSetValues {

  @Before
  public void setUp() throws Exception {
  }

  @Test
  public void testSetValueDouble() {

    System.out.println("-------------------------------------------------");
    System.out.println("TEST: Get-Set Zero Order");

    Tensor a = new Tensor(0);
    a.setValue(10.0);

    assertEquals(10.0, a.getValue(), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("-------------------------------------------------");

  }

  @Test
  public void testSetValueIntDouble() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: Get-Set First Order");

    Tensor a = new Tensor(1, 4);
    a.setValue(1, 10.0);
    a.setValue(2, 20.0);
    a.setValue(3, 30.0);
    a.setValue(4, 40.0);

    assertEquals(10.0, a.getValue(1), 0.0);
    assertEquals(20.0, a.getValue(2), 0.0);
    assertEquals(30.0, a.getValue(3), 0.0);
    assertEquals(40.0, a.getValue(4), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("-------------------------------------------------");
  }

  @Test
  public void testSetValueIntIntDouble() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: Get-Set Second Order");

    int[] dim = { 2, 3 };
    Tensor a = new Tensor(2, dim);
    a.setValue(1, 1, 10.0);
    a.setValue(1, 2, 20.0);
    a.setValue(1, 3, 30.0);
    a.setValue(2, 1, 15.0);
    a.setValue(2, 2, 25.0);
    a.setValue(2, 3, 35.0);

    assertEquals(10.0, a.getValue(1, 1), 0.0);
    assertEquals(20.0, a.getValue(1, 2), 0.0);
    assertEquals(30.0, a.getValue(1, 3), 0.0);
    assertEquals(15.0, a.getValue(2, 1), 0.0);
    assertEquals(25.0, a.getValue(2, 2), 0.0);
    assertEquals(35.0, a.getValue(2, 3), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("-------------------------------------------------");
  }

  @Test
  public void testSetValueIntIntIntDouble() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: Get-Set Third Order");

    int[] dim = { 2, 2, 2 };
    Tensor a = new Tensor(3, dim);
    a.setValue(1, 1, 1, 10.0);
    a.setValue(1, 1, 2, 20.0);
    a.setValue(1, 2, 1, 30.0);
    a.setValue(1, 2, 2, 40.0);

    a.setValue(2, 1, 1, 15.0);
    a.setValue(2, 1, 2, 25.0);
    a.setValue(2, 2, 1, 35.0);
    a.setValue(2, 2, 2, 45.0);

    assertEquals(10.0, a.getValue(1, 1, 1), 0.0);
    assertEquals(20.0, a.getValue(1, 1, 2), 0.0);
    assertEquals(30.0, a.getValue(1, 2, 1), 0.0);
    assertEquals(40.0, a.getValue(1, 2, 2), 0.0);

    assertEquals(15.0, a.getValue(2, 1, 1), 0.0);
    assertEquals(25.0, a.getValue(2, 1, 2), 0.0);
    assertEquals(35.0, a.getValue(2, 2, 1), 0.0);
    assertEquals(45.0, a.getValue(2, 2, 2), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("-------------------------------------------------");
  }

  @Test
  public void testSetValueIntIntIntIntDouble() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: Get-Set Fourth Order");

    int[] dim = { 2, 3, 2, 3 };
    Tensor a = new Tensor(4, dim);
    a.setValue(1, 1, 1, 1, 10.0);
    a.setValue(1, 1, 1, 2, 20.0);
    a.setValue(1, 1, 1, 3, 30.0);
    a.setValue(1, 1, 2, 1, 40.0);
    a.setValue(1, 1, 2, 2, 50.0);
    a.setValue(1, 1, 2, 3, 60.0);

    a.setValue(1, 2, 1, 1, 11.0);
    a.setValue(1, 2, 1, 2, 21.0);
    a.setValue(1, 2, 1, 3, 31.0);
    a.setValue(1, 2, 2, 1, 41.0);
    a.setValue(1, 2, 2, 2, 51.0);
    a.setValue(1, 2, 2, 3, 61.0);

    a.setValue(1, 3, 1, 1, 12.0);
    a.setValue(1, 3, 1, 2, 22.0);
    a.setValue(1, 3, 1, 3, 32.0);
    a.setValue(1, 3, 2, 1, 42.0);
    a.setValue(1, 3, 2, 2, 52.0);
    a.setValue(1, 3, 2, 3, 62.0);

    a.setValue(2, 1, 1, 1, 13.0);
    a.setValue(2, 1, 1, 2, 23.0);
    a.setValue(2, 1, 1, 3, 33.0);
    a.setValue(2, 1, 2, 1, 43.0);
    a.setValue(2, 1, 2, 2, 53.0);
    a.setValue(2, 1, 2, 3, 63.0);

    a.setValue(2, 2, 1, 1, 14.0);
    a.setValue(2, 2, 1, 2, 24.0);
    a.setValue(2, 2, 1, 3, 34.0);
    a.setValue(2, 2, 2, 1, 44.0);
    a.setValue(2, 2, 2, 2, 54.0);
    a.setValue(2, 2, 2, 3, 64.0);

    a.setValue(2, 3, 1, 1, 15.0);
    a.setValue(2, 3, 1, 2, 25.0);
    a.setValue(2, 3, 1, 3, 35.0);
    a.setValue(2, 3, 2, 1, 45.0);
    a.setValue(2, 3, 2, 2, 55.0);
    a.setValue(2, 3, 2, 3, 65.0);

    assertEquals(10.0, a.getValue(1, 1, 1, 1), 0.0);
    assertEquals(20.0, a.getValue(1, 1, 1, 2), 0.0);
    assertEquals(30.0, a.getValue(1, 1, 1, 3), 0.0);
    assertEquals(40.0, a.getValue(1, 1, 2, 1), 0.0);
    assertEquals(50.0, a.getValue(1, 1, 2, 2), 0.0);
    assertEquals(60.0, a.getValue(1, 1, 2, 3), 0.0);

    assertEquals(11.0, a.getValue(1, 2, 1, 1), 0.0);
    assertEquals(21.0, a.getValue(1, 2, 1, 2), 0.0);
    assertEquals(31.0, a.getValue(1, 2, 1, 3), 0.0);
    assertEquals(41.0, a.getValue(1, 2, 2, 1), 0.0);
    assertEquals(51.0, a.getValue(1, 2, 2, 2), 0.0);
    assertEquals(61.0, a.getValue(1, 2, 2, 3), 0.0);

    assertEquals(12.0, a.getValue(1, 3, 1, 1), 0.0);
    assertEquals(22.0, a.getValue(1, 3, 1, 2), 0.0);
    assertEquals(32.0, a.getValue(1, 3, 1, 3), 0.0);
    assertEquals(42.0, a.getValue(1, 3, 2, 1), 0.0);
    assertEquals(52.0, a.getValue(1, 3, 2, 2), 0.0);
    assertEquals(62.0, a.getValue(1, 3, 2, 3), 0.0);

    assertEquals(13.0, a.getValue(2, 1, 1, 1), 0.0);
    assertEquals(23.0, a.getValue(2, 1, 1, 2), 0.0);
    assertEquals(33.0, a.getValue(2, 1, 1, 3), 0.0);
    assertEquals(43.0, a.getValue(2, 1, 2, 1), 0.0);
    assertEquals(53.0, a.getValue(2, 1, 2, 2), 0.0);
    assertEquals(63.0, a.getValue(2, 1, 2, 3), 0.0);

    assertEquals(14.0, a.getValue(2, 2, 1, 1), 0.0);
    assertEquals(24.0, a.getValue(2, 2, 1, 2), 0.0);
    assertEquals(34.0, a.getValue(2, 2, 1, 3), 0.0);
    assertEquals(44.0, a.getValue(2, 2, 2, 1), 0.0);
    assertEquals(54.0, a.getValue(2, 2, 2, 2), 0.0);
    assertEquals(64.0, a.getValue(2, 2, 2, 3), 0.0);

    assertEquals(15.0, a.getValue(2, 3, 1, 1), 0.0);
    assertEquals(25.0, a.getValue(2, 3, 1, 2), 0.0);
    assertEquals(35.0, a.getValue(2, 3, 1, 3), 0.0);
    assertEquals(45.0, a.getValue(2, 3, 2, 1), 0.0);
    assertEquals(55.0, a.getValue(2, 3, 2, 2), 0.0);
    assertEquals(65.0, a.getValue(2, 3, 2, 3), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("-------------------------------------------------");
  }

  @Test
  public void testSetValueIntIntIntIntIntDouble() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: Get-Set Fifth Order");

    int[] dim = { 2, 2, 3, 2, 3 };
    Tensor a = new Tensor(5, dim);
    a.setValue(1, 1, 1, 1, 1, 10.0);
    a.setValue(1, 1, 1, 1, 2, 20.0);
    a.setValue(1, 1, 1, 1, 3, 30.0);
    a.setValue(1, 1, 1, 2, 1, 40.0);
    a.setValue(1, 1, 1, 2, 2, 50.0);
    a.setValue(1, 1, 1, 2, 3, 60.0);

    a.setValue(1, 1, 2, 1, 1, 11.0);
    a.setValue(1, 1, 2, 1, 2, 21.0);
    a.setValue(1, 1, 2, 1, 3, 31.0);
    a.setValue(1, 1, 2, 2, 1, 41.0);
    a.setValue(1, 1, 2, 2, 2, 51.0);
    a.setValue(1, 1, 2, 2, 3, 61.0);

    a.setValue(1, 1, 3, 1, 1, 12.0);
    a.setValue(1, 1, 3, 1, 2, 22.0);
    a.setValue(1, 1, 3, 1, 3, 32.0);
    a.setValue(1, 1, 3, 2, 1, 42.0);
    a.setValue(1, 1, 3, 2, 2, 52.0);
    a.setValue(1, 1, 3, 2, 3, 62.0);

    a.setValue(1, 2, 1, 1, 1, 13.0);
    a.setValue(1, 2, 1, 1, 2, 23.0);
    a.setValue(1, 2, 1, 1, 3, 33.0);
    a.setValue(1, 2, 1, 2, 1, 43.0);
    a.setValue(1, 2, 1, 2, 2, 53.0);
    a.setValue(1, 2, 1, 2, 3, 63.0);

    a.setValue(1, 2, 2, 1, 1, 14.0);
    a.setValue(1, 2, 2, 1, 2, 24.0);
    a.setValue(1, 2, 2, 1, 3, 34.0);
    a.setValue(1, 2, 2, 2, 1, 44.0);
    a.setValue(1, 2, 2, 2, 2, 54.0);
    a.setValue(1, 2, 2, 2, 3, 64.0);

    a.setValue(1, 2, 3, 1, 1, 15.0);
    a.setValue(1, 2, 3, 1, 2, 25.0);
    a.setValue(1, 2, 3, 1, 3, 35.0);
    a.setValue(1, 2, 3, 2, 1, 45.0);
    a.setValue(1, 2, 3, 2, 2, 55.0);
    a.setValue(1, 2, 3, 2, 3, 65.0);

    a.setValue(2, 1, 1, 1, 1, 100.0);
    a.setValue(2, 1, 1, 1, 2, 200.0);
    a.setValue(2, 1, 1, 1, 3, 300.0);
    a.setValue(2, 1, 1, 2, 1, 400.0);
    a.setValue(2, 1, 1, 2, 2, 500.0);
    a.setValue(2, 1, 1, 2, 3, 600.0);

    a.setValue(2, 1, 2, 1, 1, 110.0);
    a.setValue(2, 1, 2, 1, 2, 210.0);
    a.setValue(2, 1, 2, 1, 3, 310.0);
    a.setValue(2, 1, 2, 2, 1, 410.0);
    a.setValue(2, 1, 2, 2, 2, 510.0);
    a.setValue(2, 1, 2, 2, 3, 610.0);

    a.setValue(2, 1, 3, 1, 1, 120.0);
    a.setValue(2, 1, 3, 1, 2, 220.0);
    a.setValue(2, 1, 3, 1, 3, 320.0);
    a.setValue(2, 1, 3, 2, 1, 420.0);
    a.setValue(2, 1, 3, 2, 2, 520.0);
    a.setValue(2, 1, 3, 2, 3, 620.0);

    a.setValue(2, 2, 1, 1, 1, 130.0);
    a.setValue(2, 2, 1, 1, 2, 230.0);
    a.setValue(2, 2, 1, 1, 3, 330.0);
    a.setValue(2, 2, 1, 2, 1, 430.0);
    a.setValue(2, 2, 1, 2, 2, 530.0);
    a.setValue(2, 2, 1, 2, 3, 630.0);

    a.setValue(2, 2, 2, 1, 1, 140.0);
    a.setValue(2, 2, 2, 1, 2, 240.0);
    a.setValue(2, 2, 2, 1, 3, 340.0);
    a.setValue(2, 2, 2, 2, 1, 440.0);
    a.setValue(2, 2, 2, 2, 2, 540.0);
    a.setValue(2, 2, 2, 2, 3, 640.0);

    a.setValue(2, 2, 3, 1, 1, 150.0);
    a.setValue(2, 2, 3, 1, 2, 250.0);
    a.setValue(2, 2, 3, 1, 3, 350.0);
    a.setValue(2, 2, 3, 2, 1, 450.0);
    a.setValue(2, 2, 3, 2, 2, 550.0);
    a.setValue(2, 2, 3, 2, 3, 650.0);

    assertEquals(10.0, a.getValue(1, 1, 1, 1, 1), 0.0);
    assertEquals(20.0, a.getValue(1, 1, 1, 1, 2), 0.0);
    assertEquals(30.0, a.getValue(1, 1, 1, 1, 3), 0.0);
    assertEquals(40.0, a.getValue(1, 1, 1, 2, 1), 0.0);
    assertEquals(50.0, a.getValue(1, 1, 1, 2, 2), 0.0);
    assertEquals(60.0, a.getValue(1, 1, 1, 2, 3), 0.0);

    assertEquals(11.0, a.getValue(1, 1, 2, 1, 1), 0.0);
    assertEquals(21.0, a.getValue(1, 1, 2, 1, 2), 0.0);
    assertEquals(31.0, a.getValue(1, 1, 2, 1, 3), 0.0);
    assertEquals(41.0, a.getValue(1, 1, 2, 2, 1), 0.0);
    assertEquals(51.0, a.getValue(1, 1, 2, 2, 2), 0.0);
    assertEquals(61.0, a.getValue(1, 1, 2, 2, 3), 0.0);

    assertEquals(12.0, a.getValue(1, 1, 3, 1, 1), 0.0);
    assertEquals(22.0, a.getValue(1, 1, 3, 1, 2), 0.0);
    assertEquals(32.0, a.getValue(1, 1, 3, 1, 3), 0.0);
    assertEquals(42.0, a.getValue(1, 1, 3, 2, 1), 0.0);
    assertEquals(52.0, a.getValue(1, 1, 3, 2, 2), 0.0);
    assertEquals(62.0, a.getValue(1, 1, 3, 2, 3), 0.0);

    assertEquals(13.0, a.getValue(1, 2, 1, 1, 1), 0.0);
    assertEquals(23.0, a.getValue(1, 2, 1, 1, 2), 0.0);
    assertEquals(33.0, a.getValue(1, 2, 1, 1, 3), 0.0);
    assertEquals(43.0, a.getValue(1, 2, 1, 2, 1), 0.0);
    assertEquals(53.0, a.getValue(1, 2, 1, 2, 2), 0.0);
    assertEquals(63.0, a.getValue(1, 2, 1, 2, 3), 0.0);

    assertEquals(14.0, a.getValue(1, 2, 2, 1, 1), 0.0);
    assertEquals(24.0, a.getValue(1, 2, 2, 1, 2), 0.0);
    assertEquals(34.0, a.getValue(1, 2, 2, 1, 3), 0.0);
    assertEquals(44.0, a.getValue(1, 2, 2, 2, 1), 0.0);
    assertEquals(54.0, a.getValue(1, 2, 2, 2, 2), 0.0);
    assertEquals(64.0, a.getValue(1, 2, 2, 2, 3), 0.0);

    assertEquals(15.0, a.getValue(1, 2, 3, 1, 1), 0.0);
    assertEquals(25.0, a.getValue(1, 2, 3, 1, 2), 0.0);
    assertEquals(35.0, a.getValue(1, 2, 3, 1, 3), 0.0);
    assertEquals(45.0, a.getValue(1, 2, 3, 2, 1), 0.0);
    assertEquals(55.0, a.getValue(1, 2, 3, 2, 2), 0.0);
    assertEquals(65.0, a.getValue(1, 2, 3, 2, 3), 0.0);

    assertEquals(100.0, a.getValue(2, 1, 1, 1, 1), 0.0);
    assertEquals(200.0, a.getValue(2, 1, 1, 1, 2), 0.0);
    assertEquals(300.0, a.getValue(2, 1, 1, 1, 3), 0.0);
    assertEquals(400.0, a.getValue(2, 1, 1, 2, 1), 0.0);
    assertEquals(500.0, a.getValue(2, 1, 1, 2, 2), 0.0);
    assertEquals(600.0, a.getValue(2, 1, 1, 2, 3), 0.0);

    assertEquals(110.0, a.getValue(2, 1, 2, 1, 1), 0.0);
    assertEquals(210.0, a.getValue(2, 1, 2, 1, 2), 0.0);
    assertEquals(310.0, a.getValue(2, 1, 2, 1, 3), 0.0);
    assertEquals(410.0, a.getValue(2, 1, 2, 2, 1), 0.0);
    assertEquals(510.0, a.getValue(2, 1, 2, 2, 2), 0.0);
    assertEquals(610.0, a.getValue(2, 1, 2, 2, 3), 0.0);

    assertEquals(120.0, a.getValue(2, 1, 3, 1, 1), 0.0);
    assertEquals(220.0, a.getValue(2, 1, 3, 1, 2), 0.0);
    assertEquals(320.0, a.getValue(2, 1, 3, 1, 3), 0.0);
    assertEquals(420.0, a.getValue(2, 1, 3, 2, 1), 0.0);
    assertEquals(520.0, a.getValue(2, 1, 3, 2, 2), 0.0);
    assertEquals(620.0, a.getValue(2, 1, 3, 2, 3), 0.0);

    assertEquals(130.0, a.getValue(2, 2, 1, 1, 1), 0.0);
    assertEquals(230.0, a.getValue(2, 2, 1, 1, 2), 0.0);
    assertEquals(330.0, a.getValue(2, 2, 1, 1, 3), 0.0);
    assertEquals(430.0, a.getValue(2, 2, 1, 2, 1), 0.0);
    assertEquals(530.0, a.getValue(2, 2, 1, 2, 2), 0.0);
    assertEquals(630.0, a.getValue(2, 2, 1, 2, 3), 0.0);

    assertEquals(140.0, a.getValue(2, 2, 2, 1, 1), 0.0);
    assertEquals(240.0, a.getValue(2, 2, 2, 1, 2), 0.0);
    assertEquals(340.0, a.getValue(2, 2, 2, 1, 3), 0.0);
    assertEquals(440.0, a.getValue(2, 2, 2, 2, 1), 0.0);
    assertEquals(540.0, a.getValue(2, 2, 2, 2, 2), 0.0);
    assertEquals(640.0, a.getValue(2, 2, 2, 2, 3), 0.0);

    assertEquals(150.0, a.getValue(2, 2, 3, 1, 1), 0.0);
    assertEquals(250.0, a.getValue(2, 2, 3, 1, 2), 0.0);
    assertEquals(350.0, a.getValue(2, 2, 3, 1, 3), 0.0);
    assertEquals(450.0, a.getValue(2, 2, 3, 2, 1), 0.0);
    assertEquals(550.0, a.getValue(2, 2, 3, 2, 2), 0.0);
    assertEquals(650.0, a.getValue(2, 2, 3, 2, 3), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("-------------------------------------------------");
  }

  @Test
  public void testSetValueIntIntIntIntIntIntDouble() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: Get-Set Sixth Order");

    int[] dim = { 2, 2, 2, 2, 1, 3 };
    Tensor a = new Tensor(6, dim);
    a.setValue(1, 1, 1, 1, 1, 1, 10);
    a.setValue(1, 1, 1, 1, 1, 2, 20);
    a.setValue(1, 1, 1, 1, 1, 3, 30);
    a.setValue(1, 1, 1, 2, 1, 1, 11);
    a.setValue(1, 1, 1, 2, 1, 2, 21);
    a.setValue(1, 1, 1, 2, 1, 3, 31);
    a.setValue(1, 1, 2, 1, 1, 1, 12);
    a.setValue(1, 1, 2, 1, 1, 2, 22);
    a.setValue(1, 1, 2, 1, 1, 3, 32);
    a.setValue(1, 1, 2, 2, 1, 1, 13);
    a.setValue(1, 1, 2, 2, 1, 2, 23);
    a.setValue(1, 1, 2, 2, 1, 3, 33);

    a.setValue(1, 2, 1, 1, 1, 1, 14);
    a.setValue(1, 2, 1, 1, 1, 2, 24);
    a.setValue(1, 2, 1, 1, 1, 3, 34);
    a.setValue(1, 2, 1, 2, 1, 1, 15);
    a.setValue(1, 2, 1, 2, 1, 2, 25);
    a.setValue(1, 2, 1, 2, 1, 3, 35);
    a.setValue(1, 2, 2, 1, 1, 1, 16);
    a.setValue(1, 2, 2, 1, 1, 2, 26);
    a.setValue(1, 2, 2, 1, 1, 3, 36);
    a.setValue(1, 2, 2, 2, 1, 1, 17);
    a.setValue(1, 2, 2, 2, 1, 2, 27);
    a.setValue(1, 2, 2, 2, 1, 3, 37);

    a.setValue(2, 1, 1, 1, 1, 1, 18);
    a.setValue(2, 1, 1, 1, 1, 2, 28);
    a.setValue(2, 1, 1, 1, 1, 3, 38);
    a.setValue(2, 1, 1, 2, 1, 1, 19);
    a.setValue(2, 1, 1, 2, 1, 2, 29);
    a.setValue(2, 1, 1, 2, 1, 3, 39);
    a.setValue(2, 1, 2, 1, 1, 1, 120);
    a.setValue(2, 1, 2, 1, 1, 2, 220);
    a.setValue(2, 1, 2, 1, 1, 3, 320);
    a.setValue(2, 1, 2, 2, 1, 1, 130);
    a.setValue(2, 1, 2, 2, 1, 2, 230);
    a.setValue(2, 1, 2, 2, 1, 3, 330);

    a.setValue(2, 2, 1, 1, 1, 1, 140);
    a.setValue(2, 2, 1, 1, 1, 2, 240);
    a.setValue(2, 2, 1, 1, 1, 3, 340);
    a.setValue(2, 2, 1, 2, 1, 1, 150);
    a.setValue(2, 2, 1, 2, 1, 2, 250);
    a.setValue(2, 2, 1, 2, 1, 3, 350);
    a.setValue(2, 2, 2, 1, 1, 1, 160);
    a.setValue(2, 2, 2, 1, 1, 2, 260);
    a.setValue(2, 2, 2, 1, 1, 3, 360);
    a.setValue(2, 2, 2, 2, 1, 1, 170);
    a.setValue(2, 2, 2, 2, 1, 2, 270);
    a.setValue(2, 2, 2, 2, 1, 3, 370);

    assertEquals(10, a.getValue(1, 1, 1, 1, 1, 1), 0.0);
    assertEquals(20, a.getValue(1, 1, 1, 1, 1, 2), 0.0);
    assertEquals(30, a.getValue(1, 1, 1, 1, 1, 3), 0.0);
    assertEquals(11, a.getValue(1, 1, 1, 2, 1, 1), 0.0);
    assertEquals(21, a.getValue(1, 1, 1, 2, 1, 2), 0.0);
    assertEquals(31, a.getValue(1, 1, 1, 2, 1, 3), 0.0);
    assertEquals(12, a.getValue(1, 1, 2, 1, 1, 1), 0.0);
    assertEquals(22, a.getValue(1, 1, 2, 1, 1, 2), 0.0);
    assertEquals(32, a.getValue(1, 1, 2, 1, 1, 3), 0.0);
    assertEquals(13, a.getValue(1, 1, 2, 2, 1, 1), 0.0);
    assertEquals(23, a.getValue(1, 1, 2, 2, 1, 2), 0.0);
    assertEquals(33, a.getValue(1, 1, 2, 2, 1, 3), 0.0);

    assertEquals(14, a.getValue(1, 2, 1, 1, 1, 1), 0.0);
    assertEquals(24, a.getValue(1, 2, 1, 1, 1, 2), 0.0);
    assertEquals(34, a.getValue(1, 2, 1, 1, 1, 3), 0.0);
    assertEquals(15, a.getValue(1, 2, 1, 2, 1, 1), 0.0);
    assertEquals(25, a.getValue(1, 2, 1, 2, 1, 2), 0.0);
    assertEquals(35, a.getValue(1, 2, 1, 2, 1, 3), 0.0);
    assertEquals(16, a.getValue(1, 2, 2, 1, 1, 1), 0.0);
    assertEquals(26, a.getValue(1, 2, 2, 1, 1, 2), 0.0);
    assertEquals(36, a.getValue(1, 2, 2, 1, 1, 3), 0.0);
    assertEquals(17, a.getValue(1, 2, 2, 2, 1, 1), 0.0);
    assertEquals(27, a.getValue(1, 2, 2, 2, 1, 2), 0.0);
    assertEquals(37, a.getValue(1, 2, 2, 2, 1, 3), 0.0);

    assertEquals(18, a.getValue(2, 1, 1, 1, 1, 1), 0.0);
    assertEquals(28, a.getValue(2, 1, 1, 1, 1, 2), 0.0);
    assertEquals(38, a.getValue(2, 1, 1, 1, 1, 3), 0.0);
    assertEquals(19, a.getValue(2, 1, 1, 2, 1, 1), 0.0);
    assertEquals(29, a.getValue(2, 1, 1, 2, 1, 2), 0.0);
    assertEquals(39, a.getValue(2, 1, 1, 2, 1, 3), 0.0);
    assertEquals(120, a.getValue(2, 1, 2, 1, 1, 1), 0.0);
    assertEquals(220, a.getValue(2, 1, 2, 1, 1, 2), 0.0);
    assertEquals(320, a.getValue(2, 1, 2, 1, 1, 3), 0.0);
    assertEquals(130, a.getValue(2, 1, 2, 2, 1, 1), 0.0);
    assertEquals(230, a.getValue(2, 1, 2, 2, 1, 2), 0.0);
    assertEquals(330, a.getValue(2, 1, 2, 2, 1, 3), 0.0);

    assertEquals(140, a.getValue(2, 2, 1, 1, 1, 1), 0.0);
    assertEquals(240, a.getValue(2, 2, 1, 1, 1, 2), 0.0);
    assertEquals(340, a.getValue(2, 2, 1, 1, 1, 3), 0.0);
    assertEquals(150, a.getValue(2, 2, 1, 2, 1, 1), 0.0);
    assertEquals(250, a.getValue(2, 2, 1, 2, 1, 2), 0.0);
    assertEquals(350, a.getValue(2, 2, 1, 2, 1, 3), 0.0);
    assertEquals(160, a.getValue(2, 2, 2, 1, 1, 1), 0.0);
    assertEquals(260, a.getValue(2, 2, 2, 1, 1, 2), 0.0);
    assertEquals(360, a.getValue(2, 2, 2, 1, 1, 3), 0.0);
    assertEquals(170, a.getValue(2, 2, 2, 2, 1, 1), 0.0);
    assertEquals(270, a.getValue(2, 2, 2, 2, 1, 2), 0.0);
    assertEquals(370, a.getValue(2, 2, 2, 2, 1, 3), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("-------------------------------------------------");
  }

}
=======
package br.ufmg.dees.insane.util.linearalgebra;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;

public class TensorTestGetSetValues {

  @Before
  public void setUp() throws Exception {
  }

  @Test
  public void testSetValueDouble() {

    System.out.println("-------------------------------------------------");
    System.out.println("TEST: Get-Set Zero Order");

    Tensor a = new Tensor(0);
    a.setValue(10.0);

    assertEquals(10.0, a.getValue(), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("-------------------------------------------------");

  }

  @Test
  public void testSetValueIntDouble() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: Get-Set First Order");

    Tensor a = new Tensor(1, 4);
    a.setValue(1, 10.0);
    a.setValue(2, 20.0);
    a.setValue(3, 30.0);
    a.setValue(4, 40.0);

    assertEquals(10.0, a.getValue(1), 0.0);
    assertEquals(20.0, a.getValue(2), 0.0);
    assertEquals(30.0, a.getValue(3), 0.0);
    assertEquals(40.0, a.getValue(4), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("-------------------------------------------------");
  }

  @Test
  public void testSetValueIntIntDouble() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: Get-Set Second Order");

    int[] dim = { 2, 3 };
    Tensor a = new Tensor(2, dim);
    a.setValue(1, 1, 10.0);
    a.setValue(1, 2, 20.0);
    a.setValue(1, 3, 30.0);
    a.setValue(2, 1, 15.0);
    a.setValue(2, 2, 25.0);
    a.setValue(2, 3, 35.0);

    assertEquals(10.0, a.getValue(1, 1), 0.0);
    assertEquals(20.0, a.getValue(1, 2), 0.0);
    assertEquals(30.0, a.getValue(1, 3), 0.0);
    assertEquals(15.0, a.getValue(2, 1), 0.0);
    assertEquals(25.0, a.getValue(2, 2), 0.0);
    assertEquals(35.0, a.getValue(2, 3), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("-------------------------------------------------");
  }

  @Test
  public void testSetValueIntIntIntDouble() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: Get-Set Third Order");

    int[] dim = { 2, 2, 2 };
    Tensor a = new Tensor(3, dim);
    a.setValue(1, 1, 1, 10.0);
    a.setValue(1, 1, 2, 20.0);
    a.setValue(1, 2, 1, 30.0);
    a.setValue(1, 2, 2, 40.0);

    a.setValue(2, 1, 1, 15.0);
    a.setValue(2, 1, 2, 25.0);
    a.setValue(2, 2, 1, 35.0);
    a.setValue(2, 2, 2, 45.0);

    assertEquals(10.0, a.getValue(1, 1, 1), 0.0);
    assertEquals(20.0, a.getValue(1, 1, 2), 0.0);
    assertEquals(30.0, a.getValue(1, 2, 1), 0.0);
    assertEquals(40.0, a.getValue(1, 2, 2), 0.0);

    assertEquals(15.0, a.getValue(2, 1, 1), 0.0);
    assertEquals(25.0, a.getValue(2, 1, 2), 0.0);
    assertEquals(35.0, a.getValue(2, 2, 1), 0.0);
    assertEquals(45.0, a.getValue(2, 2, 2), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("-------------------------------------------------");
  }

  @Test
  public void testSetValueIntIntIntIntDouble() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: Get-Set Fourth Order");

    int[] dim = { 2, 3, 2, 3 };
    Tensor a = new Tensor(4, dim);
    a.setValue(1, 1, 1, 1, 10.0);
    a.setValue(1, 1, 1, 2, 20.0);
    a.setValue(1, 1, 1, 3, 30.0);
    a.setValue(1, 1, 2, 1, 40.0);
    a.setValue(1, 1, 2, 2, 50.0);
    a.setValue(1, 1, 2, 3, 60.0);

    a.setValue(1, 2, 1, 1, 11.0);
    a.setValue(1, 2, 1, 2, 21.0);
    a.setValue(1, 2, 1, 3, 31.0);
    a.setValue(1, 2, 2, 1, 41.0);
    a.setValue(1, 2, 2, 2, 51.0);
    a.setValue(1, 2, 2, 3, 61.0);

    a.setValue(1, 3, 1, 1, 12.0);
    a.setValue(1, 3, 1, 2, 22.0);
    a.setValue(1, 3, 1, 3, 32.0);
    a.setValue(1, 3, 2, 1, 42.0);
    a.setValue(1, 3, 2, 2, 52.0);
    a.setValue(1, 3, 2, 3, 62.0);

    a.setValue(2, 1, 1, 1, 13.0);
    a.setValue(2, 1, 1, 2, 23.0);
    a.setValue(2, 1, 1, 3, 33.0);
    a.setValue(2, 1, 2, 1, 43.0);
    a.setValue(2, 1, 2, 2, 53.0);
    a.setValue(2, 1, 2, 3, 63.0);

    a.setValue(2, 2, 1, 1, 14.0);
    a.setValue(2, 2, 1, 2, 24.0);
    a.setValue(2, 2, 1, 3, 34.0);
    a.setValue(2, 2, 2, 1, 44.0);
    a.setValue(2, 2, 2, 2, 54.0);
    a.setValue(2, 2, 2, 3, 64.0);

    a.setValue(2, 3, 1, 1, 15.0);
    a.setValue(2, 3, 1, 2, 25.0);
    a.setValue(2, 3, 1, 3, 35.0);
    a.setValue(2, 3, 2, 1, 45.0);
    a.setValue(2, 3, 2, 2, 55.0);
    a.setValue(2, 3, 2, 3, 65.0);

    assertEquals(10.0, a.getValue(1, 1, 1, 1), 0.0);
    assertEquals(20.0, a.getValue(1, 1, 1, 2), 0.0);
    assertEquals(30.0, a.getValue(1, 1, 1, 3), 0.0);
    assertEquals(40.0, a.getValue(1, 1, 2, 1), 0.0);
    assertEquals(50.0, a.getValue(1, 1, 2, 2), 0.0);
    assertEquals(60.0, a.getValue(1, 1, 2, 3), 0.0);

    assertEquals(11.0, a.getValue(1, 2, 1, 1), 0.0);
    assertEquals(21.0, a.getValue(1, 2, 1, 2), 0.0);
    assertEquals(31.0, a.getValue(1, 2, 1, 3), 0.0);
    assertEquals(41.0, a.getValue(1, 2, 2, 1), 0.0);
    assertEquals(51.0, a.getValue(1, 2, 2, 2), 0.0);
    assertEquals(61.0, a.getValue(1, 2, 2, 3), 0.0);

    assertEquals(12.0, a.getValue(1, 3, 1, 1), 0.0);
    assertEquals(22.0, a.getValue(1, 3, 1, 2), 0.0);
    assertEquals(32.0, a.getValue(1, 3, 1, 3), 0.0);
    assertEquals(42.0, a.getValue(1, 3, 2, 1), 0.0);
    assertEquals(52.0, a.getValue(1, 3, 2, 2), 0.0);
    assertEquals(62.0, a.getValue(1, 3, 2, 3), 0.0);

    assertEquals(13.0, a.getValue(2, 1, 1, 1), 0.0);
    assertEquals(23.0, a.getValue(2, 1, 1, 2), 0.0);
    assertEquals(33.0, a.getValue(2, 1, 1, 3), 0.0);
    assertEquals(43.0, a.getValue(2, 1, 2, 1), 0.0);
    assertEquals(53.0, a.getValue(2, 1, 2, 2), 0.0);
    assertEquals(63.0, a.getValue(2, 1, 2, 3), 0.0);

    assertEquals(14.0, a.getValue(2, 2, 1, 1), 0.0);
    assertEquals(24.0, a.getValue(2, 2, 1, 2), 0.0);
    assertEquals(34.0, a.getValue(2, 2, 1, 3), 0.0);
    assertEquals(44.0, a.getValue(2, 2, 2, 1), 0.0);
    assertEquals(54.0, a.getValue(2, 2, 2, 2), 0.0);
    assertEquals(64.0, a.getValue(2, 2, 2, 3), 0.0);

    assertEquals(15.0, a.getValue(2, 3, 1, 1), 0.0);
    assertEquals(25.0, a.getValue(2, 3, 1, 2), 0.0);
    assertEquals(35.0, a.getValue(2, 3, 1, 3), 0.0);
    assertEquals(45.0, a.getValue(2, 3, 2, 1), 0.0);
    assertEquals(55.0, a.getValue(2, 3, 2, 2), 0.0);
    assertEquals(65.0, a.getValue(2, 3, 2, 3), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("-------------------------------------------------");
  }

  @Test
  public void testSetValueIntIntIntIntIntDouble() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: Get-Set Fifth Order");

    int[] dim = { 2, 2, 3, 2, 3 };
    Tensor a = new Tensor(5, dim);
    a.setValue(1, 1, 1, 1, 1, 10.0);
    a.setValue(1, 1, 1, 1, 2, 20.0);
    a.setValue(1, 1, 1, 1, 3, 30.0);
    a.setValue(1, 1, 1, 2, 1, 40.0);
    a.setValue(1, 1, 1, 2, 2, 50.0);
    a.setValue(1, 1, 1, 2, 3, 60.0);

    a.setValue(1, 1, 2, 1, 1, 11.0);
    a.setValue(1, 1, 2, 1, 2, 21.0);
    a.setValue(1, 1, 2, 1, 3, 31.0);
    a.setValue(1, 1, 2, 2, 1, 41.0);
    a.setValue(1, 1, 2, 2, 2, 51.0);
    a.setValue(1, 1, 2, 2, 3, 61.0);

    a.setValue(1, 1, 3, 1, 1, 12.0);
    a.setValue(1, 1, 3, 1, 2, 22.0);
    a.setValue(1, 1, 3, 1, 3, 32.0);
    a.setValue(1, 1, 3, 2, 1, 42.0);
    a.setValue(1, 1, 3, 2, 2, 52.0);
    a.setValue(1, 1, 3, 2, 3, 62.0);

    a.setValue(1, 2, 1, 1, 1, 13.0);
    a.setValue(1, 2, 1, 1, 2, 23.0);
    a.setValue(1, 2, 1, 1, 3, 33.0);
    a.setValue(1, 2, 1, 2, 1, 43.0);
    a.setValue(1, 2, 1, 2, 2, 53.0);
    a.setValue(1, 2, 1, 2, 3, 63.0);

    a.setValue(1, 2, 2, 1, 1, 14.0);
    a.setValue(1, 2, 2, 1, 2, 24.0);
    a.setValue(1, 2, 2, 1, 3, 34.0);
    a.setValue(1, 2, 2, 2, 1, 44.0);
    a.setValue(1, 2, 2, 2, 2, 54.0);
    a.setValue(1, 2, 2, 2, 3, 64.0);

    a.setValue(1, 2, 3, 1, 1, 15.0);
    a.setValue(1, 2, 3, 1, 2, 25.0);
    a.setValue(1, 2, 3, 1, 3, 35.0);
    a.setValue(1, 2, 3, 2, 1, 45.0);
    a.setValue(1, 2, 3, 2, 2, 55.0);
    a.setValue(1, 2, 3, 2, 3, 65.0);

    a.setValue(2, 1, 1, 1, 1, 100.0);
    a.setValue(2, 1, 1, 1, 2, 200.0);
    a.setValue(2, 1, 1, 1, 3, 300.0);
    a.setValue(2, 1, 1, 2, 1, 400.0);
    a.setValue(2, 1, 1, 2, 2, 500.0);
    a.setValue(2, 1, 1, 2, 3, 600.0);

    a.setValue(2, 1, 2, 1, 1, 110.0);
    a.setValue(2, 1, 2, 1, 2, 210.0);
    a.setValue(2, 1, 2, 1, 3, 310.0);
    a.setValue(2, 1, 2, 2, 1, 410.0);
    a.setValue(2, 1, 2, 2, 2, 510.0);
    a.setValue(2, 1, 2, 2, 3, 610.0);

    a.setValue(2, 1, 3, 1, 1, 120.0);
    a.setValue(2, 1, 3, 1, 2, 220.0);
    a.setValue(2, 1, 3, 1, 3, 320.0);
    a.setValue(2, 1, 3, 2, 1, 420.0);
    a.setValue(2, 1, 3, 2, 2, 520.0);
    a.setValue(2, 1, 3, 2, 3, 620.0);

    a.setValue(2, 2, 1, 1, 1, 130.0);
    a.setValue(2, 2, 1, 1, 2, 230.0);
    a.setValue(2, 2, 1, 1, 3, 330.0);
    a.setValue(2, 2, 1, 2, 1, 430.0);
    a.setValue(2, 2, 1, 2, 2, 530.0);
    a.setValue(2, 2, 1, 2, 3, 630.0);

    a.setValue(2, 2, 2, 1, 1, 140.0);
    a.setValue(2, 2, 2, 1, 2, 240.0);
    a.setValue(2, 2, 2, 1, 3, 340.0);
    a.setValue(2, 2, 2, 2, 1, 440.0);
    a.setValue(2, 2, 2, 2, 2, 540.0);
    a.setValue(2, 2, 2, 2, 3, 640.0);

    a.setValue(2, 2, 3, 1, 1, 150.0);
    a.setValue(2, 2, 3, 1, 2, 250.0);
    a.setValue(2, 2, 3, 1, 3, 350.0);
    a.setValue(2, 2, 3, 2, 1, 450.0);
    a.setValue(2, 2, 3, 2, 2, 550.0);
    a.setValue(2, 2, 3, 2, 3, 650.0);

    assertEquals(10.0, a.getValue(1, 1, 1, 1, 1), 0.0);
    assertEquals(20.0, a.getValue(1, 1, 1, 1, 2), 0.0);
    assertEquals(30.0, a.getValue(1, 1, 1, 1, 3), 0.0);
    assertEquals(40.0, a.getValue(1, 1, 1, 2, 1), 0.0);
    assertEquals(50.0, a.getValue(1, 1, 1, 2, 2), 0.0);
    assertEquals(60.0, a.getValue(1, 1, 1, 2, 3), 0.0);

    assertEquals(11.0, a.getValue(1, 1, 2, 1, 1), 0.0);
    assertEquals(21.0, a.getValue(1, 1, 2, 1, 2), 0.0);
    assertEquals(31.0, a.getValue(1, 1, 2, 1, 3), 0.0);
    assertEquals(41.0, a.getValue(1, 1, 2, 2, 1), 0.0);
    assertEquals(51.0, a.getValue(1, 1, 2, 2, 2), 0.0);
    assertEquals(61.0, a.getValue(1, 1, 2, 2, 3), 0.0);

    assertEquals(12.0, a.getValue(1, 1, 3, 1, 1), 0.0);
    assertEquals(22.0, a.getValue(1, 1, 3, 1, 2), 0.0);
    assertEquals(32.0, a.getValue(1, 1, 3, 1, 3), 0.0);
    assertEquals(42.0, a.getValue(1, 1, 3, 2, 1), 0.0);
    assertEquals(52.0, a.getValue(1, 1, 3, 2, 2), 0.0);
    assertEquals(62.0, a.getValue(1, 1, 3, 2, 3), 0.0);

    assertEquals(13.0, a.getValue(1, 2, 1, 1, 1), 0.0);
    assertEquals(23.0, a.getValue(1, 2, 1, 1, 2), 0.0);
    assertEquals(33.0, a.getValue(1, 2, 1, 1, 3), 0.0);
    assertEquals(43.0, a.getValue(1, 2, 1, 2, 1), 0.0);
    assertEquals(53.0, a.getValue(1, 2, 1, 2, 2), 0.0);
    assertEquals(63.0, a.getValue(1, 2, 1, 2, 3), 0.0);

    assertEquals(14.0, a.getValue(1, 2, 2, 1, 1), 0.0);
    assertEquals(24.0, a.getValue(1, 2, 2, 1, 2), 0.0);
    assertEquals(34.0, a.getValue(1, 2, 2, 1, 3), 0.0);
    assertEquals(44.0, a.getValue(1, 2, 2, 2, 1), 0.0);
    assertEquals(54.0, a.getValue(1, 2, 2, 2, 2), 0.0);
    assertEquals(64.0, a.getValue(1, 2, 2, 2, 3), 0.0);

    assertEquals(15.0, a.getValue(1, 2, 3, 1, 1), 0.0);
    assertEquals(25.0, a.getValue(1, 2, 3, 1, 2), 0.0);
    assertEquals(35.0, a.getValue(1, 2, 3, 1, 3), 0.0);
    assertEquals(45.0, a.getValue(1, 2, 3, 2, 1), 0.0);
    assertEquals(55.0, a.getValue(1, 2, 3, 2, 2), 0.0);
    assertEquals(65.0, a.getValue(1, 2, 3, 2, 3), 0.0);

    assertEquals(100.0, a.getValue(2, 1, 1, 1, 1), 0.0);
    assertEquals(200.0, a.getValue(2, 1, 1, 1, 2), 0.0);
    assertEquals(300.0, a.getValue(2, 1, 1, 1, 3), 0.0);
    assertEquals(400.0, a.getValue(2, 1, 1, 2, 1), 0.0);
    assertEquals(500.0, a.getValue(2, 1, 1, 2, 2), 0.0);
    assertEquals(600.0, a.getValue(2, 1, 1, 2, 3), 0.0);

    assertEquals(110.0, a.getValue(2, 1, 2, 1, 1), 0.0);
    assertEquals(210.0, a.getValue(2, 1, 2, 1, 2), 0.0);
    assertEquals(310.0, a.getValue(2, 1, 2, 1, 3), 0.0);
    assertEquals(410.0, a.getValue(2, 1, 2, 2, 1), 0.0);
    assertEquals(510.0, a.getValue(2, 1, 2, 2, 2), 0.0);
    assertEquals(610.0, a.getValue(2, 1, 2, 2, 3), 0.0);

    assertEquals(120.0, a.getValue(2, 1, 3, 1, 1), 0.0);
    assertEquals(220.0, a.getValue(2, 1, 3, 1, 2), 0.0);
    assertEquals(320.0, a.getValue(2, 1, 3, 1, 3), 0.0);
    assertEquals(420.0, a.getValue(2, 1, 3, 2, 1), 0.0);
    assertEquals(520.0, a.getValue(2, 1, 3, 2, 2), 0.0);
    assertEquals(620.0, a.getValue(2, 1, 3, 2, 3), 0.0);

    assertEquals(130.0, a.getValue(2, 2, 1, 1, 1), 0.0);
    assertEquals(230.0, a.getValue(2, 2, 1, 1, 2), 0.0);
    assertEquals(330.0, a.getValue(2, 2, 1, 1, 3), 0.0);
    assertEquals(430.0, a.getValue(2, 2, 1, 2, 1), 0.0);
    assertEquals(530.0, a.getValue(2, 2, 1, 2, 2), 0.0);
    assertEquals(630.0, a.getValue(2, 2, 1, 2, 3), 0.0);

    assertEquals(140.0, a.getValue(2, 2, 2, 1, 1), 0.0);
    assertEquals(240.0, a.getValue(2, 2, 2, 1, 2), 0.0);
    assertEquals(340.0, a.getValue(2, 2, 2, 1, 3), 0.0);
    assertEquals(440.0, a.getValue(2, 2, 2, 2, 1), 0.0);
    assertEquals(540.0, a.getValue(2, 2, 2, 2, 2), 0.0);
    assertEquals(640.0, a.getValue(2, 2, 2, 2, 3), 0.0);

    assertEquals(150.0, a.getValue(2, 2, 3, 1, 1), 0.0);
    assertEquals(250.0, a.getValue(2, 2, 3, 1, 2), 0.0);
    assertEquals(350.0, a.getValue(2, 2, 3, 1, 3), 0.0);
    assertEquals(450.0, a.getValue(2, 2, 3, 2, 1), 0.0);
    assertEquals(550.0, a.getValue(2, 2, 3, 2, 2), 0.0);
    assertEquals(650.0, a.getValue(2, 2, 3, 2, 3), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("-------------------------------------------------");
  }

  @Test
  public void testSetValueIntIntIntIntIntIntDouble() {
    System.out.println("-------------------------------------------------");
    System.out.println("TEST: Get-Set Sixth Order");

    int[] dim = { 2, 2, 2, 2, 1, 3 };
    Tensor a = new Tensor(6, dim);
    a.setValue(1, 1, 1, 1, 1, 1, 10);
    a.setValue(1, 1, 1, 1, 1, 2, 20);
    a.setValue(1, 1, 1, 1, 1, 3, 30);
    a.setValue(1, 1, 1, 2, 1, 1, 11);
    a.setValue(1, 1, 1, 2, 1, 2, 21);
    a.setValue(1, 1, 1, 2, 1, 3, 31);
    a.setValue(1, 1, 2, 1, 1, 1, 12);
    a.setValue(1, 1, 2, 1, 1, 2, 22);
    a.setValue(1, 1, 2, 1, 1, 3, 32);
    a.setValue(1, 1, 2, 2, 1, 1, 13);
    a.setValue(1, 1, 2, 2, 1, 2, 23);
    a.setValue(1, 1, 2, 2, 1, 3, 33);

    a.setValue(1, 2, 1, 1, 1, 1, 14);
    a.setValue(1, 2, 1, 1, 1, 2, 24);
    a.setValue(1, 2, 1, 1, 1, 3, 34);
    a.setValue(1, 2, 1, 2, 1, 1, 15);
    a.setValue(1, 2, 1, 2, 1, 2, 25);
    a.setValue(1, 2, 1, 2, 1, 3, 35);
    a.setValue(1, 2, 2, 1, 1, 1, 16);
    a.setValue(1, 2, 2, 1, 1, 2, 26);
    a.setValue(1, 2, 2, 1, 1, 3, 36);
    a.setValue(1, 2, 2, 2, 1, 1, 17);
    a.setValue(1, 2, 2, 2, 1, 2, 27);
    a.setValue(1, 2, 2, 2, 1, 3, 37);

    a.setValue(2, 1, 1, 1, 1, 1, 18);
    a.setValue(2, 1, 1, 1, 1, 2, 28);
    a.setValue(2, 1, 1, 1, 1, 3, 38);
    a.setValue(2, 1, 1, 2, 1, 1, 19);
    a.setValue(2, 1, 1, 2, 1, 2, 29);
    a.setValue(2, 1, 1, 2, 1, 3, 39);
    a.setValue(2, 1, 2, 1, 1, 1, 120);
    a.setValue(2, 1, 2, 1, 1, 2, 220);
    a.setValue(2, 1, 2, 1, 1, 3, 320);
    a.setValue(2, 1, 2, 2, 1, 1, 130);
    a.setValue(2, 1, 2, 2, 1, 2, 230);
    a.setValue(2, 1, 2, 2, 1, 3, 330);

    a.setValue(2, 2, 1, 1, 1, 1, 140);
    a.setValue(2, 2, 1, 1, 1, 2, 240);
    a.setValue(2, 2, 1, 1, 1, 3, 340);
    a.setValue(2, 2, 1, 2, 1, 1, 150);
    a.setValue(2, 2, 1, 2, 1, 2, 250);
    a.setValue(2, 2, 1, 2, 1, 3, 350);
    a.setValue(2, 2, 2, 1, 1, 1, 160);
    a.setValue(2, 2, 2, 1, 1, 2, 260);
    a.setValue(2, 2, 2, 1, 1, 3, 360);
    a.setValue(2, 2, 2, 2, 1, 1, 170);
    a.setValue(2, 2, 2, 2, 1, 2, 270);
    a.setValue(2, 2, 2, 2, 1, 3, 370);

    assertEquals(10, a.getValue(1, 1, 1, 1, 1, 1), 0.0);
    assertEquals(20, a.getValue(1, 1, 1, 1, 1, 2), 0.0);
    assertEquals(30, a.getValue(1, 1, 1, 1, 1, 3), 0.0);
    assertEquals(11, a.getValue(1, 1, 1, 2, 1, 1), 0.0);
    assertEquals(21, a.getValue(1, 1, 1, 2, 1, 2), 0.0);
    assertEquals(31, a.getValue(1, 1, 1, 2, 1, 3), 0.0);
    assertEquals(12, a.getValue(1, 1, 2, 1, 1, 1), 0.0);
    assertEquals(22, a.getValue(1, 1, 2, 1, 1, 2), 0.0);
    assertEquals(32, a.getValue(1, 1, 2, 1, 1, 3), 0.0);
    assertEquals(13, a.getValue(1, 1, 2, 2, 1, 1), 0.0);
    assertEquals(23, a.getValue(1, 1, 2, 2, 1, 2), 0.0);
    assertEquals(33, a.getValue(1, 1, 2, 2, 1, 3), 0.0);

    assertEquals(14, a.getValue(1, 2, 1, 1, 1, 1), 0.0);
    assertEquals(24, a.getValue(1, 2, 1, 1, 1, 2), 0.0);
    assertEquals(34, a.getValue(1, 2, 1, 1, 1, 3), 0.0);
    assertEquals(15, a.getValue(1, 2, 1, 2, 1, 1), 0.0);
    assertEquals(25, a.getValue(1, 2, 1, 2, 1, 2), 0.0);
    assertEquals(35, a.getValue(1, 2, 1, 2, 1, 3), 0.0);
    assertEquals(16, a.getValue(1, 2, 2, 1, 1, 1), 0.0);
    assertEquals(26, a.getValue(1, 2, 2, 1, 1, 2), 0.0);
    assertEquals(36, a.getValue(1, 2, 2, 1, 1, 3), 0.0);
    assertEquals(17, a.getValue(1, 2, 2, 2, 1, 1), 0.0);
    assertEquals(27, a.getValue(1, 2, 2, 2, 1, 2), 0.0);
    assertEquals(37, a.getValue(1, 2, 2, 2, 1, 3), 0.0);

    assertEquals(18, a.getValue(2, 1, 1, 1, 1, 1), 0.0);
    assertEquals(28, a.getValue(2, 1, 1, 1, 1, 2), 0.0);
    assertEquals(38, a.getValue(2, 1, 1, 1, 1, 3), 0.0);
    assertEquals(19, a.getValue(2, 1, 1, 2, 1, 1), 0.0);
    assertEquals(29, a.getValue(2, 1, 1, 2, 1, 2), 0.0);
    assertEquals(39, a.getValue(2, 1, 1, 2, 1, 3), 0.0);
    assertEquals(120, a.getValue(2, 1, 2, 1, 1, 1), 0.0);
    assertEquals(220, a.getValue(2, 1, 2, 1, 1, 2), 0.0);
    assertEquals(320, a.getValue(2, 1, 2, 1, 1, 3), 0.0);
    assertEquals(130, a.getValue(2, 1, 2, 2, 1, 1), 0.0);
    assertEquals(230, a.getValue(2, 1, 2, 2, 1, 2), 0.0);
    assertEquals(330, a.getValue(2, 1, 2, 2, 1, 3), 0.0);

    assertEquals(140, a.getValue(2, 2, 1, 1, 1, 1), 0.0);
    assertEquals(240, a.getValue(2, 2, 1, 1, 1, 2), 0.0);
    assertEquals(340, a.getValue(2, 2, 1, 1, 1, 3), 0.0);
    assertEquals(150, a.getValue(2, 2, 1, 2, 1, 1), 0.0);
    assertEquals(250, a.getValue(2, 2, 1, 2, 1, 2), 0.0);
    assertEquals(350, a.getValue(2, 2, 1, 2, 1, 3), 0.0);
    assertEquals(160, a.getValue(2, 2, 2, 1, 1, 1), 0.0);
    assertEquals(260, a.getValue(2, 2, 2, 1, 1, 2), 0.0);
    assertEquals(360, a.getValue(2, 2, 2, 1, 1, 3), 0.0);
    assertEquals(170, a.getValue(2, 2, 2, 2, 1, 1), 0.0);
    assertEquals(270, a.getValue(2, 2, 2, 2, 1, 2), 0.0);
    assertEquals(370, a.getValue(2, 2, 2, 2, 1, 3), 0.0);

    System.out.println("a = " + a + " ");
    System.out.println("-------------------------------------------------");
  }

}
>>>>>>> refs/heads/style
