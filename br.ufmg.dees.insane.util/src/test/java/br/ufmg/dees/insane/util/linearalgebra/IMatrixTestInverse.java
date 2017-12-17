/**
 * 
 */
package br.ufmg.dees.insane.util.linearalgebra;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

/**
 * @author lapo
 *
 */
public class IMatrixTestInverse {

  private IMatrix mat;
  
  private IMatrix mat2;
  
  private double toll = 0.000000000001;
  
  /**
   * @throws java.lang.Exception
   */
  @Before
  public void setUp() throws Exception {
    
    this.mat = new IMatrix(2, 2);
    this.mat.setElement(0, 0, 2.0);
    this.mat.setElement(0, 1, 2.0);
    this.mat.setElement(1, 0, 1.0);
    this.mat.setElement(1, 1, 3.0);
    
    this.mat2 = new IMatrix(3, 3);
    this.mat2.setElement(0, 0, 1.0);
    this.mat2.setElement(0, 1, 1.0);
    this.mat2.setElement(0, 2, 0.5);
    
    this.mat2.setElement(1, 0, 1.0);
    this.mat2.setElement(1, 1, 1.0);
    this.mat2.setElement(1, 2, 0.6);
    
    this.mat2.setElement(2, 0, 1.0);
    this.mat2.setElement(2, 1, 0.934);
    this.mat2.setElement(2, 2, 0.547);
    
  }

  /**
   * Test method for {@link br.ufmg.dees.insane.util.linearalgebra.IMatrix#inverse()}.
   */
  @Test
  public void testInverse() {
    
//    System.out.println("-------------------------------------------------");
//    System.out.println("Testing the inverse() method with the matrix: ");
//    System.out.println(this.mat);
//    System.out.println("Inverse:");
//    IMatrix inv = this.mat.inverse();
//    System.out.println(inv);
//    
//    assertEquals(0.75, inv.getElement(0, 0), toll);
//    assertEquals(-0.5, inv.getElement(0, 1), toll);
//    assertEquals(-0.25, inv.getElement(1, 0), toll);
//    assertEquals(0.5, inv.getElement(1, 1), toll);
//    
//    System.out.println("-------------------------------------------------");
//    System.out.println("Testing the pseudoInverse() method with the matrix: ");
//    System.out.println(this.mat);
//    System.out.println("Inverse:");
//    IMatrix pseudoInv = this.mat.pseudoInverse();
//    System.out.println(pseudoInv);
//    
//    assertEquals(0.75, pseudoInv.getElement(0, 0), toll);
//    assertEquals(-0.5, pseudoInv.getElement(0, 1), toll);
//    assertEquals(-0.25, pseudoInv.getElement(1, 0), toll);
//    assertEquals(0.5, pseudoInv.getElement(1, 1), toll);
//    
//    System.out.println("-------------------------------------------------");
//    System.out.println("Testing the pseudoInverse() method with the matrix: ");
//    System.out.println(this.mat2);
//    System.out.println("Inverse:");
//    IMatrix pseudoInv2 = this.mat2.inverseTest();
////    IMatrix pseudoInv2 = this.mat2.pseudoInverse();
//    System.out.println(pseudoInv2);
//    
//    assertEquals(-2.030303030303028, pseudoInv2.getElement(0, 0), toll);
//    assertEquals(-12.121212121212135, pseudoInv2.getElement(0, 1), toll);
//    assertEquals(15.151515151515163, pseudoInv2.getElement(0, 2), toll);
//    
//    assertEquals(8.030303030303029, pseudoInv2.getElement(1, 0), toll);
//    assertEquals(7.121212121212134, pseudoInv2.getElement(1, 1), toll);
//    assertEquals(-15.151515151515163, pseudoInv2.getElement(1, 2), toll);
//    
//    assertEquals(-10.000000000000002, pseudoInv2.getElement(2, 0), toll);
//    assertEquals(10.000000000000002, pseudoInv2.getElement(2, 1), toll);
//    assertEquals(0.0, pseudoInv2.getElement(2, 2), toll);
    
  }

}
