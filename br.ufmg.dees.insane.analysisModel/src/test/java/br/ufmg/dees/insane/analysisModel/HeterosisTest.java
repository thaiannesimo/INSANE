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

/** A test of class Heterosis.
 * @author Samir
 * @since 16/10/2006
 */

public class HeterosisTest extends TestCase {
	
    private Heterosis het;
    private IMatrix d;  private IVector n;  private IMatrix c;

    /*
     * @see TestCase#setUp()
     */
    @Override
	protected void setUp() throws Exception {
        het = new Heterosis();
        
        d = new IMatrix(2,17);
        d.setZero();
        d.setElement(0,3,0.5);  d.setElement(0,7,-0.5);  d.setElement(0,12,0.5);  d.setElement(0,16,-0.5);
        d.setElement(1,1,-0.5); d.setElement(1,5,0.5);   d.setElement(1,10,-0.5); d.setElement(1,14,0.5);
        
        n = new IVector(17);
        n.setElement(0,0);  n.setElement(1,0);  n.setElement(2,0);  n.setElement(3,0);  n.setElement(4,0);
        n.setElement(5,0);  n.setElement(6,0);  n.setElement(7,0);  n.setElement(8,1);
        
        n.setElement(9,-0.25);  n.setElement(10,0.5);  n.setElement(11,-0.25);  n.setElement(12,0.5);
        n.setElement(13,-0.25); n.setElement(14,0.5);  n.setElement(15,-0.25);  n.setElement(16,0.5);
        
        c = new IMatrix(9,2);
        c.setZero();
        c.setElement(1,0,2.5);  c.setElement(2,0,5);    c.setElement(3,0,5);    c.setElement(3,1,2.5);
        c.setElement(4,0,5);    c.setElement(4,1,5);    c.setElement(5,0,2.5);  c.setElement(5,1,5);
        c.setElement(6,1,5);    c.setElement(7,1,2.5);  c.setElement(8,0,2.5);  c.setElement(8,1,2.5);

    }

    public void testGetInternalVariableOperator() {
    	IMatrix B = new IMatrix(5,26);
    	B.setZero();

    	B.setElement(0,10,0.2);  B.setElement(0,22,-0.2);  B.setElement(1,5,-0.2);  B.setElement(1,17,0.2);
    	B.setElement(2,4,-0.2);  B.setElement(2,11,0.2);   B.setElement(2,16,0.2);  B.setElement(2,23,-0.2);
    	B.setElement(3,9,0.2);   B.setElement(3,21,-0.2);  B.setElement(3,24,-1);
    	B.setElement(4,3,-0.2);  B.setElement(4,15,0.2);   B.setElement(4,25,-1);

    	IMatrix auxB = het.getInternalVariableOperator(d,null,n,c);
    	
		assertEquals(B, auxB); 
    }

    public void testGetStateVariableOperator(){
    	IMatrix N = new IMatrix(3,26);
    	N.setZero();
    	
    	N.setElement(0,0,-0.25);   N.setElement(0,3,0.5);   N.setElement(0,6,-0.25);   N.setElement(0,9,0.5);
    	N.setElement(0,12,-0.25);  N.setElement(0,15,0.5);  N.setElement(0,18,-0.25);  N.setElement(0,21,0.5);
    	N.setElement(1,24,1);      N.setElement(2,25,1);

    	assertEquals(N, het.getStateVariableOperator(d,n,c)); 
    }

    public void testGetGeometricOperator(){
    	IMatrix N = new IMatrix(3, 27);
    	N.setZero();
    	
    	N.setElement(0,0,-0.25);    N.setElement(0,3,0.5);   N.setElement(0,6,-0.25);   N.setElement(0,9,0.5);
    	N.setElement(0,12,-0.25);   N.setElement(0,15,0.5);  N.setElement(0,18,-0.25);  N.setElement(0,21,0.5);
    	N.setElement(1,1,-0.25);    N.setElement(1,4,0.5);   N.setElement(1,7,-0.25);   N.setElement(1,10,0.5);
    	N.setElement(1,13,-0.25);   N.setElement(1,16,0.5);  N.setElement(1,19,-0.25);  N.setElement(1,22,0.5);
    	N.setElement(2,2,-0.25);    N.setElement(2,5,0.5);   N.setElement(2,8,-0.25);   N.setElement(2,11,0.5);
    	N.setElement(2,14,-0.25);   N.setElement(2,17,0.5);  N.setElement(2,20,-0.25);  N.setElement(2,23,0.5);
    	
    	assertEquals(N, het.getGeometricOperator(n));
    }
    	
    public void testGetJacobianTransformation(){
    	double detJ = 6.25;
    	
    	assertEquals(detJ, het.getJacobianTransformation(d,c));
    }
    
    public void testGetTransformationMatrix(){
    	IMatrix t = new IMatrix(26,26);
    	t.setZero();
    	
    	for(int i = 0; i < 26; i++){
    		for(int j = 0; j < 26; j++){
    			if(i == j)
    				t.setElement(i, j, 1);
    		}
    	}
    	
    	assertEquals(t, het.getTransformationMatrix(d, c));
    }
    
	public void testGetJacobian(){
    	IMatrix J = new IMatrix(2,2);
    	J.setZero();
    	
    	J.setElement(0,0,2.5);  J.setElement(1,1,2.5);
    	
    	assertEquals(J, het.getJacobian(d,c));
	}
}
