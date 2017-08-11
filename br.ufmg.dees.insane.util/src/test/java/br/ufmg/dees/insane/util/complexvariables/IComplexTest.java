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
   * Test log().
   */
  public void testLog() {
    
    IComplex z1 = new IComplex(4.0, 5.0);
    IComplex resp = z1.log();
    assertEquals("error", 1.8568, resp.getRealPart(), 1e-4);
    assertEquals("error", 0.8961, resp.getImaginaryPart(), 1e-4);
    
    IComplex z2 = new IComplex(0.0, 4.0);
    IComplex resp2 = z2.log();
    //System.out.print(z2.getImaginaryPart());
    assertEquals("error", 1.3863, resp2.getRealPart(), 1e-4);
    assertEquals("error", 1.5708, resp2.getImaginaryPart(), 1e-4);
    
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
  
  /**
   * Test getSquareAbsoluteValue().
   */
  public void testGetSquareAbsoluteValue() {
    IComplex z1 = new IComplex(4.0, 5.0);
    double absqz = z1.getSquareAbsoluteValue();
    double res = 41.0;
    assertEquals("error", res, absqz, 1e-4);
    
    IComplex z2 = new IComplex(0.0, 4.0);
    z2.getSquareAbsoluteValue();
    assertEquals("error", 16.0, z2.getSquareAbsoluteValue(), 1e-4);
  }
  
  /**
   * Test add(IComplex cn).
   */
  public void testAdd() {
    IComplex d = new IComplex(8.0, 10.0);
    IComplex z = new IComplex(4.0, 5.0);
    IComplex resp = z.add(d);
    assertEquals("error", 12.0, resp.getRealPart(), 1e-4);
    assertEquals("error", 15.0, resp.getImaginaryPart(), 1e-4);
  }
  
  /**
   * Test add2(IComplex cn).
   */
  public void testAdd2() {
    IComplex d = new IComplex(8.0, 10.0);
    IComplex z = new IComplex(4.0, 5.0);
    z.add2(d);
    assertEquals("error", 12.0, z.getRealPart(), 1e-4);
    assertEquals("error", 15.0, z.getImaginaryPart(), 1e-4);
  }
  
  /**
   * Test squareComplex().
   */
  public void testSquareComplex() {
    IComplex z1 = new IComplex(3.0, -2.0);
    IComplex resp = z1.squareComplex();
    assertEquals("error", 5.0, resp.getRealPart(), 1e-4);
    assertEquals("error", -12.0, resp.getImaginaryPart(), 1e-4);
    
    IComplex z2 = new IComplex(3.0, 4.0);
    IComplex resp2 = z2.squareComplex();
    assertEquals("error", -7.0, resp2.getRealPart(), 1e-4);
    assertEquals("error", 24.0, resp2.getImaginaryPart(), 1e-4);
  }
  
  /**
   * Test squareComplex2().
   */
  public void testSquareComplex2() {
    IComplex z1 = new IComplex(3.0, -2.0);
    z1.squareComplex2();
    assertEquals("error", 5.0, z1.getRealPart(), 1e-4);
    assertEquals("error", -12.0, z1.getImaginaryPart(), 1e-4);
    
    IComplex z2 = new IComplex(3.0, 4.0);
    z2.squareComplex2();
    assertEquals("error", -7.0, z2.getRealPart(), 1e-4);
    assertEquals("error", 24.0, z2.getImaginaryPart(), 1e-4);
  }
  
  /**
   * Test divByComplex(IComplex denominator).
   */
  public void testDivByComplex() {
    IComplex d1 = new IComplex(8.0, -2.0);
    IComplex z1 = new IComplex(4.0, -2.0);
    IComplex resp = d1.divByComplex(z1);
    assertEquals("error", 1.8, resp.getRealPart(), 1e-4);
    assertEquals("error", 0.4, resp.getImaginaryPart(), 1e-4);
    
    IComplex d2 = new IComplex(3.0, 1.0);
    IComplex z2 = new IComplex(4.0, 2.0);
    IComplex resp2 = d2.divByComplex(z2);
    assertEquals("error", 0.7, resp2.getRealPart(), 1e-4);
    assertEquals("error", -0.1, resp2.getImaginaryPart(), 1e-4);
  }
  
  /**
   * Test divByComplex2(IComplex denominator).
   */
  public void testDivByComplex2() {
    IComplex d1 = new IComplex(8.0, -2.0);
    IComplex z1 = new IComplex(4.0, -2.0);
    d1.divByComplex2(z1);
    assertEquals("error", 1.8, d1.getRealPart(), 1e-4);
    assertEquals("error", 0.4, d1.getImaginaryPart(), 1e-4);
    
    IComplex d2 = new IComplex(3.0, 1.0);
    IComplex z2 = new IComplex(4.0, 2.0);
    d2.divByComplex2(z2);
    assertEquals("error", 0.7, d2.getRealPart(), 1e-4);
    assertEquals("error", -0.1, d2.getImaginaryPart(), 1e-4);
  }
  
  /**
   * Test multByReal(double alpha).
   */
  public void testMultByReal() {
    IComplex z1 = new IComplex(4.0, 5.0);
    IComplex resp = z1.multByReal(5);
    assertEquals("error", 20.0, resp.getRealPart(), 1e-4);
    assertEquals("error", 25.0, resp.getImaginaryPart(), 1e-4);
    
    IComplex z2 = new IComplex(0.0, 5.0);
    IComplex resp2 = z2.multByReal(5);
    assertEquals("error", 0.0, resp2.getRealPart(), 1e-4);
    assertEquals("error", 25.0, resp2.getImaginaryPart(), 1e-4);
  }
  
  /**
   * Test multByReal2(double alpha).
   */
  public void testMultByReal2() {
    IComplex z1 = new IComplex(4.0, 5.0);
    z1.multByReal2(5);
    assertEquals("error", 20.0, z1.getRealPart(), 1e-4);
    assertEquals("error", 25.0, z1.getImaginaryPart(), 1e-4);
    
    IComplex z2 = new IComplex(0.0, 5.0);
    z2.multByReal2(5);
    assertEquals("error", 0.0, z2.getRealPart(), 1e-4);
    assertEquals("error", 25.0, z2.getImaginaryPart(), 1e-4);
  }
  
  /**
   * Test multByComplex(IComplex mul)).
   */
  public void testmultByComplex() {
    IComplex d1 = new IComplex(3.0, 1.0);
    IComplex z1 = new IComplex(4.0, 4.0);
    IComplex resp = z1.multByComplex(d1);
    assertEquals("error", 8.0, resp.getRealPart(), 1e-4);
    assertEquals("error", 16.0, resp.getImaginaryPart(), 1e-4);
    
    IComplex d2 = new IComplex(2.0, 5.0);
    IComplex z2 = new IComplex(1.0, -2.0);
    IComplex resp2 = z2.multByComplex(d2);
    assertEquals("error", 12.0, resp2.getRealPart(), 1e-4);
    assertEquals("error", 1.0, resp2.getImaginaryPart(), 1e-4);
  }
  
  /**
   * Test multByComplex2(IComplex mul)).
   */
  public void testmultByComplex2() {
    IComplex d1 = new IComplex(3.0, 1.0);
    IComplex z1 = new IComplex(4.0, 4.0);
    z1.multByComplex2(d1);
    assertEquals("error", 8.0, z1.getRealPart(), 1e-4);
    assertEquals("error", 16.0, z1.getImaginaryPart(), 1e-4);
    
    IComplex d2 = new IComplex(2.0, 5.0);
    IComplex z2 = new IComplex(1.0, -2.0);
    z2.multByComplex2(d2);
    assertEquals("error", 12.0, z2.getRealPart(), 1e-4);
    assertEquals("error", 1.0, z2.getImaginaryPart(), 1e-4);
  }
  
  /**
   * Test sub(IComplex cn).
   */
  public void testSub() {
    IComplex d1 = new IComplex(0.0, 9.0);
    IComplex z1 = new IComplex(-2.0, 0.0);
    IComplex resp = d1.sub(z1);
    assertEquals("error", 2.0, resp.getRealPart(), 1e-4);
    assertEquals("error", 9.0, resp.getImaginaryPart(), 1e-4);
    
    IComplex d2 = new IComplex(1.0, 1.0);
    IComplex z2 = new IComplex(3.0, 2.0);
    IComplex resp2 = d2.sub(z2);
    assertEquals("error", -2.0, resp2.getRealPart(), 1e-4);
    assertEquals("error", -1.0, resp2.getImaginaryPart(), 1e-4);
  }
  
  /**
   * Test sub2(IComplex cn).
   */
  public void testSub2() {
    IComplex d1 = new IComplex(0.0, 9.0);
    IComplex z1 = new IComplex(-2.0, 0.0);
    d1.sub2(z1);
    assertEquals("error", 2.0, d1.getRealPart(), 1e-4);
    assertEquals("error", 9.0, d1.getImaginaryPart(), 1e-4);
    
    IComplex d2 = new IComplex(1.0, 1.0);
    IComplex z2 = new IComplex(3.0, 2.0);
    d2.sub2(z2);
    assertEquals("error", -2.0, d2.getRealPart(), 1e-4);
    assertEquals("error", -1.0, d2.getImaginaryPart(), 1e-4);
  }

}
