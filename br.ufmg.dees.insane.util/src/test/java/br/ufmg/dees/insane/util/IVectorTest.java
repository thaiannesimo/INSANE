package br.ufmg.dees.insane.util;

import junit.framework.TestCase;


public class IVectorTest extends TestCase {

	protected void setUp() throws Exception {
		super.setUp();
	}

	/*
	 * Test method for 'br.ufmg.dees.insane.util.IVector.mul(IMatrix, IVector)'
	 */
	public void testMul() {
		IMatrix A = new IMatrix(3,3);
		A.setZero();
		A.setElement(0,0,.6);
		A.setElement(0,1,.8);
		A.setElement(1,1,.6);
		A.setElement(1,0,-.8);
		A.setElement(2,2,1.0);
		IVector B = new IVector(3);
		B.zero();
		B.setElement(0,7);
		B.setElement(1,-5);
		IVector resp = new IVector(3);
		resp.zero();
		resp.mul(A,B);
		assertEquals("error",0.2, resp.getElement(0),0.00000000000001);
		assertEquals("error",-8.6, resp.getElement(1),0.00000000000001);
		assertEquals("error",0.0, resp.getElement(2),0.0);
	}
	
	public void testMul2() {
//		IMatrix A = new IMatrix(3,3);
//		A.setZero();
//		A.setElement(0,0,.6);
//		A.setElement(0,1,.8);
//		A.setElement(1,1,.6);
//		A.setElement(1,0,-.8);
//		A.setElement(2,2,1.0);
//		IVector B = new IVector(3);
//		B.zero();
//		B.setElement(0,7);
//		B.setElement(1,-5);
//		B.mul(A,B);
//		assertEquals("error",0.2, B.getElement(0),0.00000000000001);
//		assertEquals("error",-8.6, B.getElement(1),0.00000000000001);
//		assertEquals("error",0.0, B.getElement(2),0.0);
	}
}
