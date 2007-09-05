/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
* 
* This program is free software; you can redistribute it and/or
* modify it under the terms of the GNU General Public License
* as published by the Free Software Foundation; either version 2
* of the License, or any later version.
* 
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU General Public License for more details.
* 
* You should have received a copy of the GNU General Public License
* along with this program; if not, write to the Free Software
* Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
*/
package br.ufmg.dees.insane.analysisModel;

import junit.framework.TestCase;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/**
 * Class representing TimoSpaceFrameTest
 * @author roque
 * @since Jun 21, 2005
 */
public class TimoSpaceFrameTest extends TestCase {
    
    private TimoSpaceFrame timo;
    private IMatrix dforL2;
    private IVector nforL2;
    private IMatrix ep;
    private IVector v6;
    private IMatrix tensor;
    private IMatrix cN;
    private IMatrix cN2;
    private IMatrix cN3;
    private IMatrix cN4;
    
    /*
     * @see TestCase#setUp()
     */
    @Override
	protected void setUp() throws Exception {
        timo = new TimoSpaceFrame();
        dforL2 = new IMatrix(1,2);
        nforL2 = new IVector(2);
        dforL2.setElement(0,0,-0.5);
        dforL2.setElement(0,1,0.5);
        nforL2.setElement(0,0.5);
        nforL2.setElement(1,0.5);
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
        v6 = new IVector(6);
        v6.setElement(0,100.0);
        v6.setElement(1,200.0);
        v6.setElement(2,300.0);
        v6.setElement(3,400.0);
        v6.setElement(4,500.0);
        v6.setElement(5,600.0);
        tensor = new IMatrix(3,3);
        tensor.setElement(0,0, 400.0);
        tensor.setElement(0,1, 100.0);
        tensor.setElement(0,2, 200.0);
        tensor.setElement(1,0, 100.0);
        tensor.setElement(1,1, 500.0);
        tensor.setElement(1,2, 300.0);
        tensor.setElement(2,0, 200.0);
        tensor.setElement(2,1, 300.0);
        tensor.setElement(2,2, 600.0);
        cN = new IMatrix(2,3);
	    cN.setZero();
	    cN.setElement(1,0,2.0);
	    cN2 = new IMatrix(2,3);
	    cN2.setZero();
	    cN2.setElement(1,0,4.0);
	    cN2.setElement(1,1,3.0);
	    cN2.setElement(1,2,12.0);
	    cN3 = new IMatrix(2,3);
	    cN3.setZero();
	    cN3.setElement(1,2,2.0);
	    cN4 = new IMatrix(2,3);
	    cN4.setZero();
	    cN4.setElement(1,2,-2.0);
    }

    /*
     * Class under test for IMatrix getInternalVariableOperator(IMatrix, IVector, IMatrix)
     */
    public void testGetInternalVariableOperatorIMatrixIVectorIMatrix() {
        IMatrix B = new IMatrix(6,12);
        B.setElement(0,0,-0.5);
        B.setElement(1,1,-0.5);
        B.setElement(2,2,-0.5);
        B.setElement(3,3,-0.5);
        B.setElement(4,4,-0.5);
        B.setElement(5,5,-0.5);
        B.setElement(1,5,-0.5);
        B.setElement(2,4,0.5);
        B.setElement(0,6,0.5);
        B.setElement(1,7,0.5);
        B.setElement(2,8,0.5);
        B.setElement(3,9,0.5);
        B.setElement(4,10,0.5);
        B.setElement(5,11,0.5);
        B.setElement(1,11,-0.5);
        B.setElement(2,10,0.5);       
        assertEquals(B, timo.getInternalVariableOperator(dforL2,null,nforL2,cN));
    }

    /*
     * Class under test for IMatrix getInternalVariableOperator(IMatrix, IVector, IMatrix, IMatrix)
     */
    public void testGetInternalVariableOperatorIMatrixIVectorIMatrixIMatrix() {
        IMatrix B = new IMatrix(6,12);
        B.setElement(0,0,-0.5);
        B.setElement(1,1,-0.5);
        B.setElement(2,2,-0.5);
        B.setElement(3,3,-0.5);
        B.setElement(4,4,-0.5);
        B.setElement(5,5,-0.5);
        B.setElement(1,5,-0.5);
        B.setElement(2,4,0.5);
        B.setElement(0,6,0.5);
        B.setElement(1,7,0.5);
        B.setElement(2,8,0.5);
        B.setElement(3,9,0.5);
        B.setElement(4,10,0.5);
        B.setElement(5,11,0.5);
        B.setElement(1,11,-0.5);
        B.setElement(2,10,0.5);       
        assertEquals(B, timo.getInternalVariableOperator(dforL2,null,nforL2,cN,null));
    }

    /*
     * Class under test for IMatrix getDualInternalVariableOperator(IMatrix)
     */
    public void testGetDualInternalVariableOperator() {
        IMatrix C = new IMatrix (6,6);
        C.setElement(0,0,0.1);
        C.setElement(1,1,0.4);
        C.setElement(2,2,0.5);
        C.setElement(3,3,0.6);
        C.setElement(4,4,0.2);
        C.setElement(5,5,0.3);
        assertEquals(C, timo.getDualInternalVariableOperator(ep));
    }

    /*
     * Class under test for IMatrix getStateVariableOperator(IVector)
     */
    public void testGetStateVariableOperator() {
        IMatrix N = new IMatrix(6,12);
        N.setElement(0,0,0.5);
        N.setElement(1,1,0.5);
        N.setElement(2,2,0.5);
        N.setElement(3,3,0.5);
        N.setElement(4,4,0.5);
        N.setElement(5,5,0.5);
        N.setElement(0,6,0.5);
        N.setElement(1,7,0.5);
        N.setElement(2,8,0.5);
        N.setElement(3,9,0.5);
        N.setElement(4,10,0.5);
        N.setElement(5,11,0.5);
        assertEquals(N, timo.getStateVariableOperator(null, nforL2, null));
    }
    
    /*
     * Class under test for IMatrix getGeometricOperator(IVector)
     */
    public void testGetGeometricOperator() {
        IMatrix N = new IMatrix(3,6);
        N.setElement(0,0,0.5);
        N.setElement(1,1,0.5);
        N.setElement(2,2,0.5);
        N.setElement(0,3,0.5);
        N.setElement(1,4,0.5);
        N.setElement(2,5,0.5);
        assertEquals(N, timo.getGeometricOperator(nforL2));
    }

    /*
     * Class under test for IMatrix getNumberOfInternalVariables()
     */
    public void testGetNumberOfInternalVariables() {
        assertEquals("error", 6, timo.getNumberOfInternalVariables(),0);
    }

    /*
     * Class under test for IMatrix getNumberOfDualInternalVariables()
     */
    public void testGetNumberOfDualInternalVariables() {
        assertEquals("error", 6, timo.getNumberOfDualInternalVariables(),0);
    }

    /*
     * Class under test for IMatrix getInternalVariablesTensor(IVector, IMatrix)
     */
    public void testGetInternalVariablesTensor() {
        assertEquals("error", 400.0, timo.getInternalVariablesTensor(v6,null).getElement(0,0),0);
        assertEquals("error", 100.0, timo.getInternalVariablesTensor(v6,null).getElement(0,1),0);
        assertEquals("error", 200.0, timo.getInternalVariablesTensor(v6,null).getElement(0,2),0);
        assertEquals("error", 100.0, timo.getInternalVariablesTensor(v6,null).getElement(1,0),0);
        assertEquals("error", 500.0, timo.getInternalVariablesTensor(v6,null).getElement(1,1),0);
        assertEquals("error", 300.0, timo.getInternalVariablesTensor(v6,null).getElement(1,2),0);
        assertEquals("error", 200.0, timo.getInternalVariablesTensor(v6,null).getElement(2,0),0);
        assertEquals("error", 300.0, timo.getInternalVariablesTensor(v6,null).getElement(2,1),0);
        assertEquals("error", 600.0, timo.getInternalVariablesTensor(v6,null).getElement(2,2),0);
    }

    /*
     * Class under test for IMatrix getDualInternalVariablesTensor(IVector, IMatrix)
     */
    public void testGetDualInternalVariablesTensor() {
    	assertEquals("error", 400.0, timo.getDualInternalVariablesTensor(v6,null).getElement(0,0),0);
        assertEquals("error", 100.0, timo.getDualInternalVariablesTensor(v6,null).getElement(0,1),0);
        assertEquals("error", 200.0, timo.getDualInternalVariablesTensor(v6,null).getElement(0,2),0);
        assertEquals("error", 100.0, timo.getDualInternalVariablesTensor(v6,null).getElement(1,0),0);
        assertEquals("error", 500.0, timo.getDualInternalVariablesTensor(v6,null).getElement(1,1),0);
        assertEquals("error", 300.0, timo.getDualInternalVariablesTensor(v6,null).getElement(1,2),0);
        assertEquals("error", 200.0, timo.getDualInternalVariablesTensor(v6,null).getElement(2,0),0);
        assertEquals("error", 300.0, timo.getDualInternalVariablesTensor(v6,null).getElement(2,1),0);
        assertEquals("error", 600.0, timo.getDualInternalVariablesTensor(v6,null).getElement(2,2),0);
    }
    
    /*
     * Class under test for IVector ReduceTensor(IMatrix)
     */
    public void testReduceTensor() {
    	assertEquals(v6, timo.reduceTensor(tensor));
    }
    
    /*
	 * Test method for 'br.ufmg.dees.insane.analysisModel.TimoPoint.getJacobianTransformation(IMatrix, IMatrix)'
	 */
	public void testGetJacobianTransformation() {
	    assertEquals("error", 1.0, timo.getJacobianTransformation(dforL2,cN),0);
	}
	
	/*
	 * Test method for 'br.ufmg.dees.insane.analysisModel.TimoPoint.getTransformationMatrix(IMatrix, IMatrix)'
	 */
	public void testGetTransformationMatrix1() {
	    IMatrix resp = new IMatrix(12,12);
	    resp.setZero();
	    resp.setElement(0, 0, 0.307692307692);
	    resp.setElement(0, 1, 0.230769230769);
	    resp.setElement(0, 2, 0.923076923077);
	    resp.setElement(1, 0, -0.6);
	    resp.setElement(1, 1, 0.8);
	    resp.setElement(1, 2, 0);
	    resp.setElement(2, 0, -0.738461538463);
	    resp.setElement(2, 1, -0.553846153848);
	    resp.setElement(2, 2, 0.384615384614);
	    resp.setElement(3, 3, 0.307692307692);
	    resp.setElement(3, 4, 0.230769230769);
	    resp.setElement(3, 5, 0.923076923077);
	    resp.setElement(4, 3, -0.6);
	    resp.setElement(4, 4, 0.8);
	    resp.setElement(4, 5, 0);
	    resp.setElement(5, 3, -0.738461538463);
	    resp.setElement(5, 4, -0.553846153848);
	    resp.setElement(5, 5, 0.384615384614);
	    resp.setElement(6, 6, 0.307692307692);
	    resp.setElement(6, 7, 0.230769230769);
	    resp.setElement(6, 8, 0.923076923077);
	    resp.setElement(7, 6, -0.6);
	    resp.setElement(7, 7, 0.8);
	    resp.setElement(7, 8, 0);
	    resp.setElement(8, 6, -0.738461538463);
	    resp.setElement(8, 7, -0.553846153848);
	    resp.setElement(8, 8, 0.384615384614);
	    resp.setElement(9, 9, 0.307692307692);
	    resp.setElement(9, 10, 0.230769230769);
	    resp.setElement(9, 11, 0.923076923077);
	    resp.setElement(10, 9, -0.6);
	    resp.setElement(10, 10, 0.8);
	    resp.setElement(10, 11, 0);
	    resp.setElement(11, 9, -0.738461538463);
	    resp.setElement(11, 10, -0.553846153848);
	    resp.setElement(11, 11, 0.384615384614);
	    for (int i = 0; i < 12; i++) {
	        for (int j = 0; j < 12; j++) {
	            assertEquals("error", resp.getElement(i,j), timo.getTransformationMatrix(dforL2,cN2).getElement(i,j),0.000000001);
            }
        }
	}
	
	public void testGetTransformationMatrix2() {
	    IMatrix resp = new IMatrix(12,12);
	    resp.setZero();
	    resp.setElement(0, 2, 1);
	    resp.setElement(1, 1, 1);
	    resp.setElement(2, 0, -1);
	    resp.setElement(3, 5, 1);
	    resp.setElement(4, 4, 1);
	    resp.setElement(5, 3, -1);
	    resp.setElement(6, 8, 1);
	    resp.setElement(7, 7, 1);
	    resp.setElement(8, 6, -1);
	    resp.setElement(9, 11, 1);
	    resp.setElement(10, 10, 1);
	    resp.setElement(11, 9, -1);
	    for (int i = 0; i < 12; i++) {
	        for (int j = 0; j < 12; j++) {
	            assertEquals("error", resp.getElement(i,j), timo.getTransformationMatrix(dforL2,cN3).getElement(i,j),0.000000001);
            }
        }
	}
	
	public void testGetTransformationMatrix3() {
	    IMatrix resp = new IMatrix(12,12);
	    resp.setZero();
	    resp.setElement(0, 2, -1);
	    resp.setElement(1, 1, 1);
	    resp.setElement(2, 0, 1);
	    resp.setElement(3, 5, -1);
	    resp.setElement(4, 4, 1);
	    resp.setElement(5, 3, 1);
	    resp.setElement(6, 8, -1);
	    resp.setElement(7, 7, 1);
	    resp.setElement(8, 6, 1);
	    resp.setElement(9, 11, -1);
	    resp.setElement(10, 10, 1);
	    resp.setElement(11, 9, 1);
	    
	    for (int i = 0; i < 12; i++) {
	        for (int j = 0; j < 12; j++) {
	            assertEquals("error", resp.getElement(i,j), timo.getTransformationMatrix(dforL2,cN4).getElement(i,j),0.000000001);
            }
        }
	}
}
