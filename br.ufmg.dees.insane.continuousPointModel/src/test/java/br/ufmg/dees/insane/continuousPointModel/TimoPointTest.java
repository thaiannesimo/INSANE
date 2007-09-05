package br.ufmg.dees.insane.continuousPointModel;

import junit.framework.TestCase;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

public class TimoPointTest extends TestCase {
	
	private TimoPoint tp;
	private IVector coord;
	private IMatrix ep;
	private IVector v3;
	private IMatrix tensor;
	private IVector v6;

	@Override
	protected void setUp() throws Exception {
		tp= new TimoPoint();
		coord = new IVector(3);
		coord.setElement(0,1.0);
	    coord.setElement(1,2.0);
	    coord.setElement(2,3.0);
	    ep = new IMatrix (6,6);
        ep.setElement(0,0,0.1);
        ep.setElement(0,1,0.1);
        ep.setElement(0,2,0.1);
        ep.setElement(1,0,0.1);
        ep.setElement(1,1,0.2);
        ep.setElement(1,2,0.1);
        ep.setElement(2,0,0.1);
        ep.setElement(2,1,0.1);
        ep.setElement(2,2,0.3);
        ep.setElement(3,3,0.4);
        ep.setElement(4,4,0.5);
        ep.setElement(5,5,0.6);
        v3 = new IVector(3);
        v3.setElement(0,100.0);
        v3.setElement(1,200.0);
        v3.setElement(2,300.0);
        tensor = new IMatrix(3,3);
        tensor.setElement(0,0, 100.0);
        tensor.setElement(0,1, 200.0);
        tensor.setElement(0,2, 300.0);
        tensor.setElement(1,0, 200.0);
        tensor.setElement(2,0, 300.0);
        v6 = new IVector(6);
        v6.setElement(0,100.0);
        v6.setElement(1,0.0);
        v6.setElement(2,0.0);
        v6.setElement(3,200.0);
        v6.setElement(4,300.0);
        v6.setElement(5,0.0);
        
	}

	/*
	 * Test method for 'br.ufmg.dees.insane.continuousPointModel.TimoPoint.getInternalVariableOperator(IMatrix, IVector, IMatrix)'
	 */
	public void testGetInternalVariableOperatorIMatrixIVectorIMatrix() {
		IMatrix resp = new IMatrix(3,6);
		resp.setElement(0,0,1.0);
		resp.setElement(1,1,1.0);
		resp.setElement(2,2,1.0);
		resp.setElement(0,4,3.0);
		resp.setElement(0,5,-2.0);
		resp.setElement(1,3,-3.0);
		resp.setElement(2,3,2.0);
		assertEquals(resp, tp.getInternalVariableOperator(null,null,null,coord.toMatrix()));
	}

	/*
	 * Test method for 'br.ufmg.dees.insane.continuousPointModel.TimoPoint.getInternalVariableOperator(IMatrix, IVector, IMatrix, IMatrix)'
	 */
	public void testGetInternalVariableOperatorIMatrixIVectorIMatrixIMatrix() {
		IMatrix resp = new IMatrix(3,6);
		resp.setElement(0,0,1.0);
		resp.setElement(1,1,1.0);
		resp.setElement(2,2,1.0);
		resp.setElement(0,4,3.0);
		resp.setElement(0,5,-2.0);
		resp.setElement(1,3,-3.0);
		resp.setElement(2,3,2.0);
		assertEquals(resp, tp.getInternalVariableOperator(null,null,null, coord.toMatrix(),null));

	}
    
    /*
     * Class under test for IMatrix modifiyInternalVariableOperator(IMatrix, IMatrix)
     */
    public void testModifiyInternalVariableOperatorIMatrixIMatrix() {
        IMatrix resp = new IMatrix(3,6);
        resp.setElement(0,0,1.0);
        resp.setElement(1,1,5.0/6.0);
        resp.setElement(2,2,5.0/6.0);
        resp.setElement(0,4,3.0);
        resp.setElement(0,5,-2.0);
        resp.setElement(1,3,-3.0);
        resp.setElement(2,3,2.0);
        IMatrix mat = new IMatrix(6,6);
        mat.setIdentity();
        mat.setElement(3,4,5.0/6.0);
        assertEquals(resp, tp.modifyInternalVariableOperator(tp.getInternalVariableOperator(null,null,null,coord.toMatrix(),null),mat));
    }

	/*
	 * Test method for 'br.ufmg.dees.insane.continuousPointModel.TimoPoint.getDualInternalVariableOperator(IMatrix)'
	 */
	public void testGetDualInternalVariableOperator() {
		IMatrix C = new IMatrix (3,3);
        C.setElement(0,0,0.1);
        C.setElement(1,1,0.4);
        C.setElement(2,2,0.5);
        assertEquals(C, tp.getDualInternalVariableOperator(ep));
	}

	/*
	 * Test method for 'br.ufmg.dees.insane.continuousPointModel.TimoPoint.getStateVariableOperator(IVector)'
	 */
	public void testGetStateVariableOperator() {
		IMatrix resp = new IMatrix(3,6);
		resp.setElement(0,0,1.0);
		resp.setElement(1,1,1.0);
		resp.setElement(2,2,1.0);
		resp.setElement(0,4,3.0);
		resp.setElement(0,5,-2.0);
		resp.setElement(1,3,-3.0);
		resp.setElement(2,3,2.0);
		assertEquals(resp, tp.getStateVariableOperator(null, null, coord.toMatrix()));
	}

	/*
	 * Test method for 'br.ufmg.dees.insane.continuousPointModel.TimoPoint.getNumberOfInternalVariables()'
	 */
	public void testGetNumberOfInternalVariables() {
		assertEquals("error", 3, tp.getNumberOfInternalVariables(),0);
	}

	/*
	 * Test method for 'br.ufmg.dees.insane.continuousPointModel.TimoPoint.getNumberOfDualInternalVariables()'
	 */
	public void testGetNumberOfDualInternalVariables() {
		assertEquals("error", 3, tp.getNumberOfDualInternalVariables(),0);
	}

	/*
	 * Test method for 'br.ufmg.dees.insane.continuousPointModel.TimoPoint.getInternalVariablesVector(IVector, IMatrix)'
	 */
	public void testGetInternalVariablesVector() {
		assertEquals(v3, tp.getInternalVariablesVector(v3,null));
	}

	/*
	 * Test method for 'br.ufmg.dees.insane.continuousPointModel.TimoPoint.getDualInternalVariablesVector(IVector, IMatrix)'
	 */
	public void testGetDualInternalVariablesVector() {
		assertEquals(v3, tp.getDualInternalVariablesVector(v3,null));
	}

	/*
	 * Test method for 'br.ufmg.dees.insane.continuousPointModel.TimoPoint.getInternalVariablesTensor(IVector, IMatrix)'
	 */
	public void testGetInternalVariablesTensor() {
		assertEquals("error", 100.0, tp.getInternalVariablesTensor(v3,null).getElement(0,0),0);
        assertEquals("error", 200.0, tp.getInternalVariablesTensor(v3,null).getElement(0,1),0);
        assertEquals("error", 300.0, tp.getInternalVariablesTensor(v3,null).getElement(0,2),0);
        assertEquals("error", 200.0, tp.getInternalVariablesTensor(v3,null).getElement(1,0),0);
        assertEquals("error", 300.0, tp.getInternalVariablesTensor(v3,null).getElement(2,0),0);
	}

	/*
	 * Test method for 'br.ufmg.dees.insane.continuousPointModel.TimoPoint.getDualInternalVariablesTensor(IVector, IMatrix)'
	 */
	public void testGetDualInternalVariablesTensor() {
		assertEquals("error", 100.0, tp.getDualInternalVariablesTensor(v3,null).getElement(0,0),0);
        assertEquals("error", 200.0, tp.getDualInternalVariablesTensor(v3,null).getElement(0,1),0);
        assertEquals("error", 300.0, tp.getDualInternalVariablesTensor(v3,null).getElement(0,2),0);
        assertEquals("error", 200.0, tp.getDualInternalVariablesTensor(v3,null).getElement(1,0),0);
        assertEquals("error", 300.0, tp.getDualInternalVariablesTensor(v3,null).getElement(2,0),0);
	}

	/*
	 * Test method for 'br.ufmg.dees.insane.continuousPointModel.TimoPoint.expandVector(IVector)'
	 */
	public void testExpandVector() {
		assertEquals(v6,tp.expandVector(v3));
	}

	/*
	 * Test method for 'br.ufmg.dees.insane.continuousPointModel.TimoPoint.expandTensor(IVector)'
	 */
	public void testExpandTensor() {
		assertEquals("error", 100.0, tp.expandTensor(v3).getElement(0,0),0);
        assertEquals("error", 200.0, tp.expandTensor(v3).getElement(0,1),0);
        assertEquals("error", 300.0, tp.expandTensor(v3).getElement(0,2),0);
        assertEquals("error", 200.0, tp.expandTensor(v3).getElement(1,0),0);
        assertEquals("error", 300.0, tp.expandTensor(v3).getElement(2,0),0);

	}

	/*
	 * Test method for 'br.ufmg.dees.insane.continuousPointModel.TimoPoint.reduceVector(IVector)'
	 */
	public void testReduceVector() {
		assertEquals(v3,tp.reduceVector(v6));
	}

	/*
	 * Test method for 'br.ufmg.dees.insane.continuousPointModel.TimoPoint.reduceTensor(IMatrix)'
	 */
	public void testReduceTensor() {
		assertEquals(v3,tp.reduceTensor(tensor));
	}

}
