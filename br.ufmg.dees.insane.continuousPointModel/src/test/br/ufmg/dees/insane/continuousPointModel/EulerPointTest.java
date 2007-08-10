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
package br.ufmg.dees.insane.continuousPointModel;

import junit.framework.TestCase;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/** A class representing EulerPointTest
 * @author CENOURA!!!
 * @since 16/01/2006
 */
public class EulerPointTest extends TestCase {
    
    private EulerPoint tp;
    private IVector coord;
    private IMatrix ep;
    private IVector v3;
    private IMatrix tensor;
    private IVector v6;

    /*
     * @see TestCase#setUp()
     */
    @Override
	protected void setUp() throws Exception {
        tp= new EulerPoint();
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
     * Class under test for IMatrix getInternalVariableOperator(IMatrix, IMatrix, IVector, IMatrix)
     */
    public void testGetInternalVariableOperatorIMatrixIMatrixIVectorIMatrix() {
        IMatrix resp = new IMatrix(3,4);
        resp.setZero();
        resp.setElement(0,0,1.0);
        resp.setElement(0,2,3.0);
        resp.setElement(0,3,-2.0);
        resp.setElement(1,1,-3.0);
        resp.setElement(2,1,2.0);
        assertEquals(resp, tp.getInternalVariableOperator(null,null,null,coord.toMatrix()));
    }

    /*
     * Class under test for IMatrix getInternalVariableOperator(IMatrix, IMatrix, IVector, IMatrix, IMatrix)
     */
    public void testGetInternalVariableOperatorIMatrixIMatrixIVectorIMatrixIMatrix() {
        IMatrix resp = new IMatrix(3,4);
        resp.setZero();
        resp.setElement(0,0,1.0);
        resp.setElement(0,2,3.0);
        resp.setElement(0,3,-2.0);
        resp.setElement(1,1,-3.0);
        resp.setElement(2,1,2.0);
        assertEquals(resp, tp.getInternalVariableOperator(null,null,null,coord.toMatrix(),null));
    }
    
    /*
     * Class under test for IMatrix modifiyInternalVariableOperator(IMatrix, IMatrix)
     */
    public void testModifiyInternalVariableOperatorIMatrixIMatrix() {
        IMatrix resp = new IMatrix(3,4);
        resp.setZero();
        resp.setElement(0,0,1.0);
        resp.setElement(0,2,3.0);
        resp.setElement(0,3,-2.0);
        resp.setElement(1,1,-3.0);
        resp.setElement(2,1,2.0);
        IMatrix mat = new IMatrix(6,6);
        mat.setIdentity();
        assertEquals(resp, tp.modifyInternalVariableOperator(tp.getInternalVariableOperator(null,null,null,coord.toMatrix(),null),mat));
    }
    
    

    public void testGetDualInternalVariableOperator() {
        IMatrix C = new IMatrix (3,3);
        C.setElement(0,0,0.1);
        C.setElement(1,1,0.4);
        C.setElement(2,2,0.5);
        assertEquals(C, tp.getDualInternalVariableOperator(ep));
    }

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

    public void testGetNumberOfInternalVariables() {
        assertEquals("error", 3, tp.getNumberOfInternalVariables(),0);
    }

    public void testGetNumberOfDualInternalVariables() {
        assertEquals("error", 3, tp.getNumberOfDualInternalVariables(),0);
    }

    public void testGetInternalVariablesVector() {
        assertEquals(v3, tp.getInternalVariablesVector(v3,null));
    }

    public void testGetDualInternalVariablesVector() {
        assertEquals(v3, tp.getDualInternalVariablesVector(v3,null));
    }

    public void testGetInternalVariablesTensor() {
        assertEquals("error", 100.0, tp.getInternalVariablesTensor(v3,null).getElement(0,0),0);
        assertEquals("error", 200.0, tp.getInternalVariablesTensor(v3,null).getElement(0,1),0);
        assertEquals("error", 300.0, tp.getInternalVariablesTensor(v3,null).getElement(0,2),0);
        assertEquals("error", 200.0, tp.getInternalVariablesTensor(v3,null).getElement(1,0),0);
        assertEquals("error", 300.0, tp.getInternalVariablesTensor(v3,null).getElement(2,0),0);
    }

    public void testGetDualInternalVariablesTensor() {
        assertEquals("error", 100.0, tp.getDualInternalVariablesTensor(v3,null).getElement(0,0),0);
        assertEquals("error", 200.0, tp.getDualInternalVariablesTensor(v3,null).getElement(0,1),0);
        assertEquals("error", 300.0, tp.getDualInternalVariablesTensor(v3,null).getElement(0,2),0);
        assertEquals("error", 200.0, tp.getDualInternalVariablesTensor(v3,null).getElement(1,0),0);
        assertEquals("error", 300.0, tp.getDualInternalVariablesTensor(v3,null).getElement(2,0),0);
    }

    public void testExpandVector() {
        assertEquals(v6,tp.expandVector(v3));
    }

    public void testExpandTensor() {
        assertEquals("error", 100.0, tp.expandTensor(v3).getElement(0,0),0);
        assertEquals("error", 200.0, tp.expandTensor(v3).getElement(0,1),0);
        assertEquals("error", 300.0, tp.expandTensor(v3).getElement(0,2),0);
        assertEquals("error", 200.0, tp.expandTensor(v3).getElement(1,0),0);
        assertEquals("error", 300.0, tp.expandTensor(v3).getElement(2,0),0);
    }

    public void testReduceVector() {
        assertEquals(v3,tp.reduceVector(v6));
    }

    public void testReduceTensor() {
        assertEquals(v3,tp.reduceTensor(tensor));
    }

}
