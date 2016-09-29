<<<<<<< HEAD
<<<<<<< HEAD
/**
 * 
 */


package br.ufmg.dees.insane.util;

import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import junit.framework.TestCase;

/**
 * @author lapo
 *
 */
public class TensorTestConstructor extends TestCase {

  /*
   * (non-Javadoc)
   * 
   * @see junit.framework.TestCase#setUp()
   */
  protected void setUp() throws Exception {
    super.setUp();
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#Tensor(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
   */
  public void testTensorTensor() {
    // fail("Not yet implemented");
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#Tensor(int)}.
   */
  public void testTensorInt() {

    System.out.println("TENSORS WITH SPECIFIED ORDER AND DEFAULT DIMENSION");

    Tensor tn1 = new Tensor(0);
    Tensor tn2 = new Tensor(1);
    Tensor tn3 = new Tensor(2);
    Tensor tn4 = new Tensor(3);
    Tensor tn5 = new Tensor(4);
    Tensor tn6 = new Tensor(5);
    Tensor tn7 = new Tensor(6);

    System.out.println("Zero order tensor");
    System.out.println(tn1);

    System.out.println("First order tensor");
    System.out.println(tn2);

    System.out.println("Second order tensor");
    System.out.println(tn3);

    System.out.println("Third order tensor");
    System.out.println(tn4);

    System.out.println("Fourth order tensor");
    System.out.println(tn5);

    System.out.println("Fifth order tensor");
    System.out.println(tn6);

    System.out.println("Sixth order tensor");
    System.out.println(tn7);

  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#Tensor(double)}.
   */
  public void testTensorDouble() {
    // fail("Not yet implemented");
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#Tensor(int, int)}.
   */
  public void testTensorIntInt() {

    System.out.println("TENSORS WITH SPECIFIED ORDER AND SPECIFIED DIMENSION");

    Tensor tn1 = new Tensor(0, 1);
    Tensor tn2 = new Tensor(1, 2);
    Tensor tn3 = new Tensor(2, 2);
    Tensor tn4 = new Tensor(3, 2);
    Tensor tn5 = new Tensor(4, 2);
    Tensor tn6 = new Tensor(5, 2);
    Tensor tn7 = new Tensor(6, 2);

    System.out.println("Zero order tensor");
    System.out.println(tn1);

    System.out.println("First order tensor");
    System.out.println(tn2);

    System.out.println("Second order tensor");
    System.out.println(tn3);

    System.out.println("Third order tensor");
    System.out.println(tn4);

    System.out.println("Fourth order tensor");
    System.out.println(tn5);

    System.out.println("Fifth order tensor");
    System.out.println(tn6);

    System.out.println("Sixth order tensor");
    System.out.println(tn7);
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#Tensor(int, int[])}.
   */
  public void testTensorIntIntArray() {

    System.out.println("TENSORS WITH SPECIFIED ORDER AND SPECIFIED DIMENSIONS");

    int[] dim1 = { 1 };
    Tensor tn1 = new Tensor(0, dim1);
    int[] dim2 = { 2 };
    Tensor tn2 = new Tensor(1, dim2);
    int[] dim3 = { 2, 3 };
    Tensor tn3 = new Tensor(2, dim3);
    int[] dim4 = { 5, 2, 2 };
    Tensor tn4 = new Tensor(3, dim4);
    int[] dim5 = { 2, 3, 1, 3 };
    Tensor tn5 = new Tensor(4, dim5);
    int[] dim6 = { 3, 2, 2, 2, 2 };
    Tensor tn6 = new Tensor(5, dim6);
    int[] dim7 = { 2, 2, 2, 3, 2, 2 };
    Tensor tn7 = new Tensor(6, dim7);

    tn7.setValue(2, 1, 1, 2, 2, 2, 55);
    tn7.setValue(1, 2, 2, 3, 2, 2, 55);

    System.out.println("Zero order tensor");
    System.out.println(tn1);

    System.out.println("First order tensor");
    System.out.println(tn2);

    System.out.println("Second order tensor");
    System.out.println(tn3);

    System.out.println("Third order tensor");
    System.out.println(tn4);

    System.out.println("Fourth order tensor");
    System.out.println(tn5);

    System.out.println("Fifth order tensor");
    System.out.println(tn6);

    System.out.println("Sixth order tensor");
    System.out.println(tn7);
  }

}
=======
=======
>>>>>>> refs/heads/style
package br.ufmg.dees.insane.util;

import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import junit.framework.TestCase;

/**
 * @author lapo
 *
 */
public class TensorTestConstructor extends TestCase {

	/* (non-Javadoc)
	 * @see junit.framework.TestCase#setUp()
	 */
	protected void setUp() throws Exception {
		super.setUp();
	}

	/**
	 * Test method for {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#Tensor(br.ufmg.dees.insane.util.linearalgebra.Tensor)}.
	 */
	public void testTensorTensor() {
//		fail("Not yet implemented");
	}

	/**
	 * Test method for {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#Tensor(int)}.
	 */
	public void testTensorInt() {
		
		System.out.println("TENSORS WITH SPECIFIED ORDER AND DEFAULT DIMENSION");
		
		Tensor tn1 = new Tensor(0);
		Tensor tn2 = new Tensor(1);
		Tensor tn3 = new Tensor(2);
		Tensor tn4 = new Tensor(3);
		Tensor tn5 = new Tensor(4);
		Tensor tn6 = new Tensor(5);
		Tensor tn7 = new Tensor(6);
		
		System.out.println("Zero order tensor");
		System.out.println(tn1);
		
		System.out.println("First order tensor");
		System.out.println(tn2);
		
		System.out.println("Second order tensor");
		System.out.println(tn3);
		
		System.out.println("Third order tensor");
		System.out.println(tn4);
		
		System.out.println("Fourth order tensor");
		System.out.println(tn5);
		
		System.out.println("Fifth order tensor");
		System.out.println(tn6);
		
		System.out.println("Sixth order tensor");
		System.out.println(tn7);
		
	}

	/**
	 * Test method for {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#Tensor(double)}.
	 */
	public void testTensorDouble() {
//		fail("Not yet implemented");
	}

	/**
	 * Test method for {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#Tensor(int, int)}.
	 */
	public void testTensorIntInt() {

		System.out.println("TENSORS WITH SPECIFIED ORDER AND SPECIFIED DIMENSION");
		
		Tensor tn1 = new Tensor(0, 1);
		Tensor tn2 = new Tensor(1, 2);
		Tensor tn3 = new Tensor(2, 2);
		Tensor tn4 = new Tensor(3, 2);
		Tensor tn5 = new Tensor(4, 2);
		Tensor tn6 = new Tensor(5, 2);
		Tensor tn7 = new Tensor(6, 2);
		
		System.out.println("Zero order tensor");
		System.out.println(tn1);
		
		System.out.println("First order tensor");
		System.out.println(tn2);
		
		System.out.println("Second order tensor");
		System.out.println(tn3);
		
		System.out.println("Third order tensor");
		System.out.println(tn4);
		
		System.out.println("Fourth order tensor");
		System.out.println(tn5);
		
		System.out.println("Fifth order tensor");
		System.out.println(tn6);
		
		System.out.println("Sixth order tensor");
		System.out.println(tn7);
	}

	/**
	 * Test method for {@link br.ufmg.dees.insane.util.linearalgebra.Tensor#Tensor(int, int[])}.
	 */
	public void testTensorIntIntArray() {

		System.out.println("TENSORS WITH SPECIFIED ORDER AND SPECIFIED DIMENSIONS");
		
		int[] dim1 = {1}; 
		Tensor tn1 = new Tensor(0, dim1);
		int[] dim2 = {2};
		Tensor tn2 = new Tensor(1, dim2);
		int[] dim3 = {2, 3};
		Tensor tn3 = new Tensor(2, dim3);
		int[] dim4 = {5, 2, 2};
		Tensor tn4 = new Tensor(3, dim4);
		int[] dim5 = {2, 3, 1, 3};
		Tensor tn5 = new Tensor(4, dim5);
		int[] dim6 = {3, 2, 2, 2, 2};
		Tensor tn6 = new Tensor(5, dim6);
		int[] dim7 = {2, 2, 2, 3, 2, 2};
		Tensor tn7 = new Tensor(6, dim7);
		
		tn7.setValue(2, 1, 1, 2, 2, 2, 55);
		tn7.setValue(1, 2, 2, 3, 2, 2, 55);
		
		System.out.println("Zero order tensor");
		System.out.println(tn1);
		
		System.out.println("First order tensor");
		System.out.println(tn2);
		
		System.out.println("Second order tensor");
		System.out.println(tn3);
		
		System.out.println("Third order tensor");
		System.out.println(tn4);
		
		System.out.println("Fourth order tensor");
		System.out.println(tn5);
		
		System.out.println("Fifth order tensor");
		System.out.println(tn6);
		
		System.out.println("Sixth order tensor");
		System.out.println(tn7);
	}

}
>>>>>>> refs/heads/style
