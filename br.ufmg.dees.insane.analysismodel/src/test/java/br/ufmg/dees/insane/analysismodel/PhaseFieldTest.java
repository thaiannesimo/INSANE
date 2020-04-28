/**
 * 
 */
package br.ufmg.dees.insane.analysismodel;

import static org.junit.Assert.assertEquals;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import org.junit.Before;
import org.junit.Test;

/**
 * @author hugom
 *
 */
public class PhaseFieldTest {
  
  private IMatrix d;
  private IVector n;
  private IMatrix c;
  private IMatrix p;
  
  /**
   * @throws java.lang.Exception
   */
  @Before
  public void setUp() throws Exception {
    n = new IVector(3);
    n.setElement(0, 0.3333333333333);
    n.setElement(1, 0.3333333333333);
    n.setElement(2, 0.3333333333333);
    d = new IMatrix(2,3);
    d.setElement(0, 0, -1.0);
    d.setElement(0, 1, 1.0);
    d.setElement(1, 0, -1.0);
    d.setElement(1, 2, 1.0);
    c = new IMatrix(3,2);
    c.setElement(1, 0, 1.0);
    c.setElement(2, 0, 0.5);
    c.setElement(2, 1, 1.0);
    
  }

  /**
   * Test method for {@link br.ufmg.dees.insane.analysismodel.PlanePhaseField#getInternalVariablesOperator(br.ufmg.dees.insane.util.linearalgebra.IMatrix, br.ufmg.dees.insane.util.linearalgebra.IMatrix, br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.util.linearalgebra.IMatrix)}.
   */
  @Test
  public void testGetInternalVariablesOperatorIMatrixIMatrixIVectorIMatrix() {
    PlanePhaseField aux = new PlanePhaseField();
    IMatrix b = aux.getInternalVariablesOperator(d, null, n, c);
    
    assertEquals(-1.0, b.getElement(0, 0), 1.0e-7);
    assertEquals(-0.5, b.getElement(1, 1), 1.0e-7);
    assertEquals(-0.5, b.getElement(2, 0), 1.0e-7);
    assertEquals(-1.0, b.getElement(2, 1), 1.0e-7);
    
    assertEquals(1.0, b.getElement(0, 2), 1.0e-7);
    assertEquals(-0.5, b.getElement(1, 3), 1.0e-7);
    assertEquals(1.0, b.getElement(2, 3), 1.0e-7);
    assertEquals(-0.5, b.getElement(2, 2), 1.0e-7);
    
    assertEquals(0.0, b.getElement(0, 4), 1.0e-7);
    assertEquals(1.0, b.getElement(1, 5), 1.0e-7);
    assertEquals(0.0, b.getElement(2, 5), 1.0e-7);
    assertEquals(1.0, b.getElement(2, 4), 1.0e-7);
    
    assertEquals(0.3333333333333, b.getElement(3, 6), 1.0e-7);
    assertEquals(0.3333333333333, b.getElement(3, 7), 1.0e-7);
    assertEquals(0.3333333333333, b.getElement(3, 8), 1.0e-7);
    
    assertEquals(-1.0, b.getElement(4, 6), 1.0e-7);
    assertEquals(-0.5, b.getElement(5, 6), 1.0e-7);
    assertEquals(1.0, b.getElement(4, 7), 1.0e-7);
    assertEquals(-0.5, b.getElement(5, 7), 1.0e-7);
    assertEquals(0.0, b.getElement(4, 8), 1.0e-7);
    assertEquals(1.0, b.getElement(5, 8), 1.0e-7);
    
    }
  
  /**
   * Test method for {@link br.ufmg.dees.insane.analysismodel.PlanePhaseField#getInternalVariablesOperator(br.ufmg.dees.insane.util.linearalgebra.IMatrix, br.ufmg.dees.insane.util.linearalgebra.IMatrix, br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.util.linearalgebra.IMatrix)}.
   */
  @Test
  public void testGetDualInternalVariablesOperatorIMatrixIMatrixIVectorIMatrix() {
    PlanePhaseField aux = new PlanePhaseField();
    IMatrix b = aux.getInternalVariablesOperator(d, null, n, c);
    
  }
  
  

}
