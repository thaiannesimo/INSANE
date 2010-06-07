package br.ufmg.dees.insane.util.xfem;

import junit.framework.TestCase;
import br.ufmg.dees.insane.util.eigenvalueSolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

public class IEigenvalueDecompositionTest extends TestCase { 
	
	private IMatrix matA, eigenvaluesA, eigenvaluesAa, eigenvectorsA, eigenvectorsAa; 
	private IMatrix matB, eigenvaluesB, eigenvaluesBb, eigenvectorsB, eigenvectorsBb;
	private IMatrix matC, eigenvaluesC, eigenvaluesCc, eigenvectorsC, eigenvectorsCc;

	protected void setUp() throws Exception { 
		IMatrix mA = new IMatrix(3,3);
		IMatrix evaluesA = new IMatrix(3,3);
		IMatrix evectorsA = new IMatrix(3,3);
		mA.setElement(0,0,3.0);
		mA.setElement(0,1,0.0);
		mA.setElement(0,2,-4.0);
		mA.setElement(1,0,0.0);
		mA.setElement(1,1,3.0);
		mA.setElement(1,2,5.0);
		mA.setElement(2,0,0.0);
		mA.setElement(2,1,0.0);
		mA.setElement(2,2,-1.0);
		matA = new IMatrix(3,3);
		matA.set(mA);
		
		evaluesA.setElement(0,0,3.0);
		evaluesA.setElement(0,1,0.0);
		evaluesA.setElement(0,2,0.0);
		evaluesA.setElement(1,0,0.0);
		evaluesA.setElement(1,1,3.0);
		evaluesA.setElement(1,2,0.0);
		evaluesA.setElement(2,0,0.0);
		evaluesA.setElement(2,1,0.0);
		evaluesA.setElement(2,2,-1.0);
		eigenvaluesA = new IMatrix(3,3);
		eigenvaluesA.set(evaluesA);
		
		evectorsA.setElement(0,0,1.0);
		evectorsA.setElement(0,1,0.0);
		evectorsA.setElement(0,2,1.0);
		evectorsA.setElement(1,0,0.0);
		evectorsA.setElement(1,1,1.0);
		evectorsA.setElement(1,2,-1.25);
		evectorsA.setElement(2,0,0.0);
		evectorsA.setElement(2,1,0.0);
		evectorsA.setElement(2,2,1.0);
		eigenvectorsA = new IMatrix(3,3);
		eigenvectorsA.set(evectorsA);
	
		IMatrix mB = new IMatrix(3,3);
		IMatrix evaluesB = new IMatrix(3,3);
		IMatrix evectorsB = new IMatrix(3,3);
		mB.setElement(0,0,3.0);
		mB.setElement(0,1,1.0);
		mB.setElement(0,2,1.0);
		mB.setElement(1,0,1.0);
		mB.setElement(1,1,0.0);
		mB.setElement(1,2,2.0);
		mB.setElement(2,0,1.0);
		mB.setElement(2,1,2.0);
		mB.setElement(2,2,0.0);
		matB = new IMatrix(3,3);
		matB.set(mB);
		
		evaluesB.setElement(0,0,-2.0);
		evaluesB.setElement(0,1,0.0);
		evaluesB.setElement(0,2,0.0);
		evaluesB.setElement(1,0,0.0);
		evaluesB.setElement(1,1,1.0);
		evaluesB.setElement(1,2,0.0);
		evaluesB.setElement(2,0,0.0);
		evaluesB.setElement(2,1,0.0);
		evaluesB.setElement(2,2,4.0);
		eigenvaluesB = new IMatrix(3,3);
		eigenvaluesB.set(evaluesB);
		
		evectorsB.setElement(0,0,-1.14E-16);
		evectorsB.setElement(0,1,-1/Math.sqrt(3));
		evectorsB.setElement(0,2,-2/Math.sqrt(6));
		evectorsB.setElement(1,0,1/Math.sqrt(2));
		evectorsB.setElement(1,1,1/Math.sqrt(3));
		evectorsB.setElement(1,2,-1/Math.sqrt(6));
		evectorsB.setElement(2,0,-1/Math.sqrt(2));
		evectorsB.setElement(2,1,1/Math.sqrt(3));
		evectorsB.setElement(2,2,-1/Math.sqrt(6));
		eigenvectorsB = new IMatrix(3,3);
		eigenvectorsB.set(evectorsB);
		
		IMatrix mC = new IMatrix(3,3);
		IMatrix evaluesC = new IMatrix(3,3);
		IMatrix evectorsC = new IMatrix(3,3);
		mC.setElement(0,0,1.0);
		mC.setElement(0,1,2.0);
		mC.setElement(0,2,0.0);
		mC.setElement(1,0,2.0);
		mC.setElement(1,1,1.0);
		mC.setElement(1,2,0.0);
		mC.setElement(2,0,0.0);
		mC.setElement(2,1,0.0);
		mC.setElement(2,2,0.0);
		matC = new IMatrix(3,3);
		matC.set(mC);
		
		evaluesC.setElement(0,0,-1.0);
		evaluesC.setElement(0,1,0.0);
		evaluesC.setElement(0,2,0.0);
		evaluesC.setElement(1,0,0.0);
		evaluesC.setElement(1,1,0.0);
		evaluesC.setElement(1,2,0.0);
		evaluesC.setElement(2,0,0.0);
		evaluesC.setElement(2,1,0.0);
		evaluesC.setElement(2,2,3.0);
		eigenvaluesC = new IMatrix(3,3);
		eigenvaluesC.set(evaluesC);
		
		evectorsC.setElement(0,0,Math.sqrt(2)/2);
		evectorsC.setElement(0,1,0.0);
		evectorsC.setElement(0,2,Math.sqrt(2)/2);
		evectorsC.setElement(1,0,-Math.sqrt(2)/2);
		evectorsC.setElement(1,1,0.0);
		evectorsC.setElement(1,2,Math.sqrt(2)/2);
		evectorsC.setElement(2,0,-0.0);
		evectorsC.setElement(2,1,1.0);
		evectorsC.setElement(2,2,0.0);
		eigenvectorsC = new IMatrix(3,3);
		eigenvectorsC.set(evectorsC);
	}

	/*
	 * Test method for 'br.ufmg.dees.insane.util.IEigenvalueDecomposition.IEigenvalueDecomposition(IMatrix)'
	 */
	public void testIEigenvalueDecomposition() {
		IEigenvalueDecomposition testA = new IEigenvalueDecomposition(matA);
		assertEquals("MATRIX A - THE RESULTS DON'T MATCH FOR EIGENVALUES", testA.getD(), eigenvaluesA);
		eigenvaluesAa = new IMatrix(3,3);
		eigenvaluesAa.set(testA.getD());
		assertEquals("MATRIX A - THE RESULTS DON'T MATCH FOR EIGENVECTORS", testA.getV(), eigenvectorsA);
		eigenvectorsAa = new IMatrix(3,3);
		eigenvectorsAa.set(testA.getV());
		
		IEigenvalueDecomposition testB = new IEigenvalueDecomposition(matB);
		testB.sort();
		assertEquals("MATRIX B - THE RESULTS DON'T MATCH FOR EIGENVALUES", (testB.getD()).toString(), (eigenvaluesB).toString());
		eigenvaluesBb = new IMatrix(3,3);
		eigenvaluesBb.set(testB.getD());
		assertEquals("MATRIX B - THE RESULTS DON'T MATCH FOR EIGENVECTORS", (testB.getV()).toString(), (eigenvectorsB).toString());
		eigenvectorsBb = new IMatrix(3,3);
		eigenvectorsBb.set(testB.getV());
		
		IEigenvalueDecomposition testC = new IEigenvalueDecomposition(matC);
		testC.sort();
		assertEquals("MATRIX C - THE RESULTS DON'T MATCH FOR EIGENVALUES", (testC.getD()).toString(), (eigenvaluesC).toString());
		eigenvaluesCc = new IMatrix(3,3);
		eigenvaluesCc.set(testC.getD());
		assertEquals("MATRIX C - THE RESULTS DON'T MATCH FOR EIGENVECTORS", (testC.getV()).toString(), (eigenvectorsC).toString());
		eigenvectorsCc = new IMatrix(3,3);
		eigenvectorsCc.set(testC.getV());
		
	}
	
	protected void tearDown() throws Exception{
		System.out.println("Matriz A = "+matA);
		System.out.println("Autovalores de A = "+eigenvaluesAa);
		System.out.println("Autovetores de A = "+eigenvectorsAa);
		System.out.println("=================================");
		System.out.println("Matriz B = "+matB);
		System.out.println("Autovalores de B = "+eigenvaluesBb);
		System.out.println("Autovetores de B = "+eigenvectorsBb);
		System.out.println("=================================");
		System.out.println("Matriz C = "+matC);
		System.out.println("Autovalores de C = "+eigenvaluesCc);
		System.out.println("Autovetores de C = "+eigenvectorsCc);
		System.out.println("=================================");
		System.out.println("======TESTE BEM SUCEDIDO!!!======");
		System.out.println("=================================");
	}

}

