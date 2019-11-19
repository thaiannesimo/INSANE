package br.ufmg.dees.insane.util.linearalgebra;

import junit.framework.TestCase;

import org.junit.Test;

public class SparseMatrixAdd extends TestCase {

  private IMatrix m1;
  private IMatrix m2;
  
  private SparseMatrix a;
  private SparseMatrix b;
  
  @Override
  protected void setUp() throws Exception {
    m1 = new IMatrix(6, 6);
    m1.setZero();
    m1.setElement(0, 2, 2);
    m1.setElement(0, 4, -1);
    m1.setElement(1, 0, 4);
    m1.setElement(1, 2, 3);
    m1.setElement(1, 3, 3);
    m1.setElement(1, 4, 7);
    m1.setElement(2, 0, -2);
    m1.setElement(2, 5, -1);
    m1.setElement(3, 1, 1);
    m1.setElement(3, 3, 1);
    
    m2 = new IMatrix(6, 6);
    m2.setZero();
    m2.setElement(0, 0, 1);
    m2.setElement(0, 2, -1);
    m2.setElement(0, 5, 5);
    m2.setElement(1, 4, -2);
    m2.setElement(2, 0, 4);
    m2.setElement(2, 1, 6);
    m2.setElement(2, 3, 2);
    m2.setElement(3, 1, -1);
    m2.setElement(3, 2, 1);
    
    a = new SparseMatrix(m1);
    b = new SparseMatrix(m2);
  }
  
  @Test
  public void testAdd() {
    m1.add(m2);
    a.add(b);
  }
}
