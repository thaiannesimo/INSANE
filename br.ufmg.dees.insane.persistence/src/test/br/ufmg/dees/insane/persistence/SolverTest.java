package br.ufmg.dees.insane.persistence;

import junit.framework.TestCase;

public class SolverTest extends TestCase {
/*	
	private Tester t;
	private String[] files;
	private IVector d1;
	private IVector r1;
	private IVector d2;
	private IVector r2;
	private IVector f2;
	private Integer a;
	private Integer b;
*/
	protected void setUp() throws Exception {
//		d1 = new IVector(6);
//		d1.zero();
//		r1 = new IVector(6);
//		r1.zero();
//		d2 = new IVector(6);
//		d2.zero();
//		r2 = new IVector(6);
//		r2.zero();
//		f2 = new IVector(6);
//		f2.zero();
//		a = new Integer(1);
//		b = new Integer(2);
//		files = new String[12];
//		files[0]="ex1";
//		files[1]="ex1a";
//		files[2]="ex2";
//		files[3]="ex2a";
//		files[4]="ex3";
//		files[5]="ex3a";
//		files[6]="ex04";
//		files[7]="ex04a";
//		files[8]="ex05";
//		files[9]="ex05a";
//		files[10]="ex06";
//		files[11]="ex06a";
	}

	/*
	 * Test method for 'br.ufmg.dees.insane.persistence.Solver.main(String[])'
	 */
	public void testMainEx1() {
//		t = new Tester(files[0]);
//        r1.setElement(1,10.0);
//        r1.setElement(5,10.0);
//        d2.setElement(1,-31.48);
//        d2.setElement(5,-29.62);
//        f2.setElement(1,-10);
//        IVector resp1 = t.getDisplacementVector(a);
//        IVector resp2 = t.getReactionsVector(a);
//        IVector resp3 = t.getDisplacementVector(b);
//        IVector resp4 = t.getForceVector(b);
//        IVector resp5 = t.getReactionsVector(b);
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d1.getElement(i), resp1.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r1.getElement(i), resp2.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d2.getElement(i), resp3.getElement(i),0.01);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", f2.getElement(i), resp4.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r2.getElement(i), resp5.getElement(i),0.00001);
//		}
	}
	
//	public void testMainEx1a() {
//		t = new Tester(files[1]);
//        r1.setElement(2,10.0);
//        r1.setElement(4,-10.0);
//        d2.setElement(2,-31.48);
//        d2.setElement(4,29.62);
//        f2.setElement(2,-10);
//        IVector resp1 = t.getDisplacementVector(a);
//        IVector resp2 = t.getReactionsVector(a);
//        IVector resp3 = t.getDisplacementVector(b);
//        IVector resp4 = t.getForceVector(b);
//        IVector resp5 = t.getReactionsVector(b);
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d1.getElement(i), resp1.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r1.getElement(i), resp2.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d2.getElement(i), resp3.getElement(i),0.01);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", f2.getElement(i), resp4.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r2.getElement(i), resp5.getElement(i),0.00001);
//		}
//	}
//	
//	public void testMainEx2() {
//		t = new Tester(files[2]);
//        r1.setElement(0,10.0);
//        r1.setElement(5,-10.0);
//        d2.setElement(0,-31.48);
//        d2.setElement(5,29.62);
//        f2.setElement(0,-10);
//        IVector resp1 = t.getDisplacementVector(a);
//        IVector resp2 = t.getReactionsVector(a);
//        IVector resp3 = t.getDisplacementVector(b);
//        IVector resp4 = t.getForceVector(b);
//        IVector resp5 = t.getReactionsVector(b);
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d1.getElement(i), resp1.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r1.getElement(i), resp2.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d2.getElement(i), resp3.getElement(i),0.01);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", f2.getElement(i), resp4.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r2.getElement(i), resp5.getElement(i),0.00001);
//		}
//	}
//	
//	public void testMainEx2a() {
//		t = new Tester(files[3]);
//        r1.setElement(2,10.0);
//        r1.setElement(3,10.0);
//        d2.setElement(2,-31.48);
//        d2.setElement(3,-29.62);
//        f2.setElement(2,-10);
//        IVector resp1 = t.getDisplacementVector(a);
//        IVector resp2 = t.getReactionsVector(a);
//        IVector resp3 = t.getDisplacementVector(b);
//        IVector resp4 = t.getForceVector(b);
//        IVector resp5 = t.getReactionsVector(b);
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d1.getElement(i), resp1.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r1.getElement(i), resp2.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d2.getElement(i), resp3.getElement(i),0.01);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", f2.getElement(i), resp4.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r2.getElement(i), resp5.getElement(i),0.00001);
//		}
//	}
//	
//	public void testMainEx3() {
//		t = new Tester(files[4]);
//        r1.setElement(1,10.0);
//        r1.setElement(3,-10.0);
//        d2.setElement(1,-31.48);
//        d2.setElement(3,29.62);
//        f2.setElement(1,-10);
//        IVector resp1 = t.getDisplacementVector(a);
//        IVector resp2 = t.getReactionsVector(a);
//        IVector resp3 = t.getDisplacementVector(b);
//        IVector resp4 = t.getForceVector(b);
//        IVector resp5 = t.getReactionsVector(b);
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d1.getElement(i), resp1.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r1.getElement(i), resp2.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d2.getElement(i), resp3.getElement(i),0.01);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", f2.getElement(i), resp4.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r2.getElement(i), resp5.getElement(i),0.00001);
//		}
//	}
//	
//	public void testMainEx3a() {
//		t = new Tester(files[5]);
//        r1.setElement(0,10.0);
//        r1.setElement(4,10.0);
//        d2.setElement(0,-31.48);
//        d2.setElement(4,-29.62);
//        f2.setElement(0,-10);
//        IVector resp1 = t.getDisplacementVector(a);
//        IVector resp2 = t.getReactionsVector(a);
//        IVector resp3 = t.getDisplacementVector(b);
//        IVector resp4 = t.getForceVector(b);
//        IVector resp5 = t.getReactionsVector(b);
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d1.getElement(i), resp1.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r1.getElement(i), resp2.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d2.getElement(i), resp3.getElement(i),0.01);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", f2.getElement(i), resp4.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r2.getElement(i), resp5.getElement(i),0.00001);
//		}
//	}
//	
//	public void testMainEx04() {
//		t = new Tester(files[6]);
//        r1.setElement(1,10.0);
//        r1.setElement(5,10.0);
//        d2.setElement(1,-28.06);
//        d2.setElement(5,-42.09);
//        f2.setElement(1,-10);
//        IVector resp1 = t.getDisplacementVector(a);
//        IVector resp2 = t.getReactionsVector(a);
//        IVector resp3 = t.getDisplacementVector(b);
//        IVector resp4 = t.getForceVector(b);
//        IVector resp5 = t.getReactionsVector(b);
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d1.getElement(i), resp1.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r1.getElement(i), resp2.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d2.getElement(i), resp3.getElement(i),0.01);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", f2.getElement(i), resp4.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r2.getElement(i), resp5.getElement(i),0.00001);
//		}
//	}
//	
//	public void testMainEx04a() {
//		t = new Tester(files[7]);
//        r1.setElement(2,10.0);
//        r1.setElement(4,-10.0);
//        d2.setElement(2,-28.06);
//        d2.setElement(4,42.09);
//        f2.setElement(2,-10);
//        IVector resp1 = t.getDisplacementVector(a);
//        IVector resp2 = t.getReactionsVector(a);
//        IVector resp3 = t.getDisplacementVector(b);
//        IVector resp4 = t.getForceVector(b);
//        IVector resp5 = t.getReactionsVector(b);
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d1.getElement(i), resp1.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r1.getElement(i), resp2.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d2.getElement(i), resp3.getElement(i),0.01);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", f2.getElement(i), resp4.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r2.getElement(i), resp5.getElement(i),0.00001);
//		}
//	}
//	
//	public void testMainEx05() {
//		t = new Tester(files[8]);
//        r1.setElement(0,10.0);
//        r1.setElement(5,-10.0);
//        d2.setElement(0,-28.06);
//        d2.setElement(5,42.09);
//        f2.setElement(0,-10);
//        IVector resp1 = t.getDisplacementVector(a);
//        IVector resp2 = t.getReactionsVector(a);
//        IVector resp3 = t.getDisplacementVector(b);
//        IVector resp4 = t.getForceVector(b);
//        IVector resp5 = t.getReactionsVector(b);
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d1.getElement(i), resp1.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r1.getElement(i), resp2.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d2.getElement(i), resp3.getElement(i),0.01);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", f2.getElement(i), resp4.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r2.getElement(i), resp5.getElement(i),0.00001);
//		}
//	}
//	
//	public void testMainEx05a() {
//		t = new Tester(files[9]);
//        r1.setElement(2,10.0);
//        r1.setElement(3,10.0);
//        d2.setElement(2,-28.06);
//        d2.setElement(3,-42.09);
//        f2.setElement(2,-10);
//        IVector resp1 = t.getDisplacementVector(a);
//        IVector resp2 = t.getReactionsVector(a);
//        IVector resp3 = t.getDisplacementVector(b);
//        IVector resp4 = t.getForceVector(b);
//        IVector resp5 = t.getReactionsVector(b);
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d1.getElement(i), resp1.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r1.getElement(i), resp2.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d2.getElement(i), resp3.getElement(i),0.01);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", f2.getElement(i), resp4.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r2.getElement(i), resp5.getElement(i),0.00001);
//		}
//	}
//	
//	public void testMainEx06() {
//		t = new Tester(files[10]);
//        r1.setElement(1,10.0);
//        r1.setElement(3,-10.0);
//        d2.setElement(1,-28.06);
//        d2.setElement(3,42.09);
//        f2.setElement(1,-10);
//        IVector resp1 = t.getDisplacementVector(a);
//        IVector resp2 = t.getReactionsVector(a);
//        IVector resp3 = t.getDisplacementVector(b);
//        IVector resp4 = t.getForceVector(b);
//        IVector resp5 = t.getReactionsVector(b);
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d1.getElement(i), resp1.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r1.getElement(i), resp2.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d2.getElement(i), resp3.getElement(i),0.01);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", f2.getElement(i), resp4.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r2.getElement(i), resp5.getElement(i),0.00001);
//		}
//	}
//	
//	public void testMainEx06a() {
//		t = new Tester(files[11]);
//        r1.setElement(0,10.0);
//        r1.setElement(4,10.0);
//        d2.setElement(0,-28.06);
//        d2.setElement(4,-42.09);
//        f2.setElement(0,-10);
//        IVector resp1 = t.getDisplacementVector(a);
//        IVector resp2 = t.getReactionsVector(a);
//        IVector resp3 = t.getDisplacementVector(b);
//        IVector resp4 = t.getForceVector(b);
//        IVector resp5 = t.getReactionsVector(b);
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d1.getElement(i), resp1.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r1.getElement(i), resp2.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", d2.getElement(i), resp3.getElement(i),0.01);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", f2.getElement(i), resp4.getElement(i),0.00001);
//		}
//        for (int i = 0; i < 6; i++) {
//        	assertEquals("error!", r2.getElement(i), resp5.getElement(i),0.00001);
//		}
//	}
	
}
