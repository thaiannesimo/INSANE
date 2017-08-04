package br.ufmg.dees.insane.util.complexvariables;

import junit.framework.TestCase;

/**
 * A class representing IComplexTest.
 */
public class IComplexTest extends TestCase {
  
  @Override
  protected void setUp() throws Exception {
    super.setUp();
  }
  
  /**
   * Test getAbsoluteValue().
   */
  public void testGetAbsoluteValue() {
    IComplex z = new IComplex(4.0, 5.0);
    double absz = z.getAbsoluteValue();
    double res = 6.4031;
    assertEquals("error", res, absz, 1e-4);
  }
  
  /**
   * Test log2().
   */
  public void testLog2() {
    
    IComplex z1 = new IComplex(4.0, 5.0);
    z1.log2();
    assertEquals("error", 1.8568, z1.getRealPart(), 1e-4);
    assertEquals("error", 0.8961, z1.getImaginaryPart(), 1e-4);
    
    IComplex z2 = new IComplex(0.0, 4.0);
    z2.log2();
    //System.out.print(z2.getImaginaryPart());
    assertEquals("error", 1.3863, z2.getRealPart(), 1e-4);
    assertEquals("error", 1.5708, z2.getImaginaryPart(), 1e-4);
    
  }

}
