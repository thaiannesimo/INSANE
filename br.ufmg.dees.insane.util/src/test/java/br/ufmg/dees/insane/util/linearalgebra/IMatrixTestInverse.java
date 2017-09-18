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
    
    IMatrix inv = this.mat.inverse();
    System.out.println(inv);
    
    IMatrix pseudoInv = this.mat.pseudoInverse();
    System.out.println(pseudoInv);
    
    IMatrix pseudoInv2 = this.mat2.pseudoInverse();
    System.out.println(pseudoInv2);
  }

}
