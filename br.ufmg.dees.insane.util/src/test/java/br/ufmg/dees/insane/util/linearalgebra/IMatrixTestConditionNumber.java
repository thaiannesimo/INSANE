package br.ufmg.dees.insane.util.linearalgebra;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;

public class IMatrixTestConditionNumber {

  private IMatrix mat;

  private double toll = 0.000000000001;

  /**
   * setUp.
   * @throws java.lang.Exception e
   */
  @Before
  public void setUp() throws Exception {

    this.mat = new IMatrix(4, 4);
    this.mat.setElement(0, 0, 5.0);
    this.mat.setElement(0, 1, 7.0);
    this.mat.setElement(0, 2, 7.0);
    this.mat.setElement(0, 3, 7.0);

    this.mat.setElement(1, 0, 10.0);
    this.mat.setElement(1, 1, 1.0);
    this.mat.setElement(1, 2, 8.0);
    this.mat.setElement(1, 3, 2.0);

    this.mat.setElement(2, 0, 8.0);
    this.mat.setElement(2, 1, 9.0);
    this.mat.setElement(2, 2, 8.0);
    this.mat.setElement(2, 3, 8.0);

    this.mat.setElement(3, 0, 10.0);
    this.mat.setElement(3, 1, 10.0);
    this.mat.setElement(3, 2, 4.0);
    this.mat.setElement(3, 3, 1.0);

  }

  /**
   * Test method for {@link br.ufmg.dees.insane.util.linearalgebra.IMatrix#cond2norm()}.
   */
  @Test
  public void testInverse() {

    System.out.println("-------------------------------------------------");
    System.out.println("Testing the cond2norm() method with the matrix: ");
    System.out.println(this.mat);
    System.out.println("Condition number (norm 2):");
    double condNumber = this.mat.cond2norm();
    System.out.println(condNumber);

    assertEquals(51.65424842229202, condNumber, toll);

    System.out.println("-------------------------------------------------");
    System.out.println("Testing the cond2norm() method with the matrix: ");
    System.out.println(this.mat);
    System.out.println("Condition number (norm 2):");
    double norm2 = this.mat.norm2();
    IMatrix inv = this.mat.inverseJama();
    double invNorm2 = inv.norm2();
    double condNumber2 = norm2 * invNorm2;
    System.out.println(condNumber2);

    assertEquals(51.65424842229202, condNumber2, toll);
    
    System.out.println("-------------------------------------------------");
    System.out.println("Testing the cond2norm() method with the matrix: ");
    System.out.println(this.mat);
    System.out.println("Condition number (norm 2):");
    IVector tij = new IVector(this.mat.getNumRow());
    tij.setAllElements(1.0);
    IMatrix kn = (IMatrix) this.mat.clone();
    kn.sqrt();
    tij.divideBy(kn);
    IMatrix ke = new IMatrix(this.mat.getNumRow(), this.mat.getNumCol());
    ke.normPrincDiag(tij, this.mat);
    kn.set(ke);
    
    System.out.println(kn.cond2norm());
  }

}
