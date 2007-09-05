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

import java.util.ArrayList;

import junit.framework.TestCase;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.geometricProperties.PrescribedGeometricProperties;

/** A test of class ReissnerMindlinPlate.
 * @author Samir
 * @since 18/07/2006
 */
public class ReissnerMindlinPlateTest extends TestCase {
	
    private ReissnerMindlinPlate rMP;
    private IMatrix e;
    private IMatrix d;  private IVector n;  private IMatrix c;

    private IVector iV = new IVector(5);
    private IVector a = new IVector(6);
    private IMatrix A;
    
    /*
     * @see TestCase#setUp()
     */
    @Override
	protected void setUp() throws Exception {
        rMP = new ReissnerMindlinPlate();
        
        e = new IMatrix(6,6);
        e.setZero();
        e.setElement(0,0,1);  e.setElement(0,1,0.25);  e.setElement(1,0,0.25);  e.setElement(1,1,1);
        e.setElement(2,2,1);   e.setElement(3,3,0.4); e.setElement(4,4,0.4); e.setElement(5,5,0.4);  
        
        d = new IMatrix(2,4);
        d.setZero();
        d.setElement(0,0,-0.25);  d.setElement(0,1,0.25);  d.setElement(0,2,0.25);  d.setElement(0,3,-0.25);
        d.setElement(1,0,-0.25);  d.setElement(1,1,-0.25); d.setElement(1,2,0.25);  d.setElement(1,3,0.25);
        
        n = new IVector(4);
        n.setElement(0,0.25);     n.setElement(1,0.25);    n.setElement(2,0.25);    n.setElement(3,0.25);
        
        c = new IMatrix(4,2);
        c.setZero();
        c.setElement(0,0,0);      c.setElement(1,0,1);     c.setElement(2,0,1);     c.setElement(3,0,0);
        c.setElement(0,1,0);      c.setElement(1,1,0);     c.setElement(2,1,1);     c.setElement(3,1,1);
        
        iV.setElement(0,1);  iV.setElement(1,2);  iV.setElement(2,3);  iV.setElement(3,4);  iV.setElement(4,5);
        
        a.setElement(0,1);  a.setElement(1,2);  a.setElement(2,3);  
        a.setElement(3,4);  a.setElement(4,5);  a.setElement(5,0);
        
        A  = new IMatrix(3,3);
        A.setZero();
        A.setElement(0,0,1);  A.setElement(0,1,3);  A.setElement(0,2,4);
        A.setElement(1,0,3);  A.setElement(1,1,2);  A.setElement(1,2,5);
        A.setElement(2,0,4);  A.setElement(2,1,5); 
        
    }
    
    public void testGetInternalVariableOperator(){
    	IMatrix b = new IMatrix(5,12);
    	b.setZero();
    	
    	b.setElement(0,1,-0.5);    b.setElement(0,4,0.5);   b.setElement(0,7,0.5);   b.setElement(0,10,-0.5);
    	b.setElement(1,2,-0.5);    b.setElement(1,5,-0.5);    b.setElement(1,8,0.5);   b.setElement(1,11,0.5);
    	b.setElement(2,1,-0.5);    b.setElement(2,4,-0.5);    b.setElement(2,7,0.5);   b.setElement(2,10,0.5);
    	b.setElement(2,2,-0.5);    b.setElement(2,5,0.5);   b.setElement(2,8,0.5);   b.setElement(2,11,-0.5);
    	b.setElement(3,0,0.5);   b.setElement(3,3,-0.5);    b.setElement(3,6,-0.5);    b.setElement(3,9,0.5);
    	b.setElement(3,1,0.25);  b.setElement(3,4,0.25);  b.setElement(3,7,0.25);  b.setElement(3,10,0.25);
    	b.setElement(4,0,0.5);   b.setElement(4,3,0.5);   b.setElement(4,6,-0.5);    b.setElement(4,9,-0.5);
    	b.setElement(4,2,0.25);  b.setElement(4,5,0.25);  b.setElement(4,8,0.25);  b.setElement(4,11,0.25);
    	
		assertEquals(b, rMP.getInternalVariableOperator(d,null,n,c)); 
    }
    
    public void testGetStateVariableOperator(){
    	IMatrix N = new IMatrix(3,12);
    	N.setZero();
    	
    	N.setElement(0,0,0.25);  N.setElement(0,3,0.25);  N.setElement(0,6,0.25);  N.setElement(0,9,0.25);
    	N.setElement(1,1,0.25);  N.setElement(1,4,0.25);  N.setElement(1,7,0.25);  N.setElement(1,10,0.25);
    	N.setElement(2,2,0.25);  N.setElement(2,5,0.25);  N.setElement(2,8,0.25);  N.setElement(2,11,0.25);
    	
    	assertEquals(N, rMP.getStateVariableOperator(d,n,c));
    }
    
    public void testGetGeometricOperator() {
    	IMatrix N = new IMatrix(3,12);
    	N.setZero();
    	
    	N.setElement(0,0,0.25);  N.setElement(0,3,0.25);  N.setElement(0,6,0.25);  N.setElement(0,9,0.25);
    	N.setElement(1,1,0.25);  N.setElement(1,4,0.25);  N.setElement(1,7,0.25);  N.setElement(1,10,0.25);
    	N.setElement(2,2,0.25);  N.setElement(2,5,0.25);  N.setElement(2,8,0.25);  N.setElement(2,11,0.25);
    	
    	assertEquals(N, rMP.getGeometricOperator(n));
    }
    
    public void testGetDualInternalVariableOperator(){
    	IMatrix D = new IMatrix(5,5);
		D.setZero();
		
		double E = 1;  double v = 0.25;  double G = 0.4;  double cte = 1/(1-v*v);
		
		D.setElement(0,0,(E*cte));    D.setElement(0,1,(E*v*cte));
		D.setElement(1,0,(E*v*cte));  D.setElement(1,1,(E*cte));
		D.setElement(2,2,G);
		D.setElement(3,3,(5*G/6));
		D.setElement(4,4,(5*G/6));
		
		assertEquals(D, rMP.getDualInternalVariableOperator(e)); 
    }

	public void testModifyDualInternalVariableOperator(){
		IMatrix DM = new IMatrix(5,5);
		DM.setZero();
		
		double E = 1.0;    double v = 0.25;       double G = 0.4;  double cte = 1/(1-v*v);
		Double t = 1.0;    double cf = t*t*t/12;  double cc = t;
		
        ArrayList<Double> a = new ArrayList<Double>(5);
        a.add(0,0.0);
        a.add(1,0.0);
        a.add(2,0.0);
        a.add(3,0.0);
        a.add(4,t);
        PrescribedGeometricProperties gps = new PrescribedGeometricProperties(a);
		
		DM.setElement(0,0,(cf*E*cte));    DM.setElement(0,1,(cf*E*v*cte));
		DM.setElement(1,0,(cf*E*v*cte));  DM.setElement(1,1,(cf*E*cte));
		DM.setElement(2,2,cf*G);
		DM.setElement(3,3,(cc*5*G/6));
		DM.setElement(4,4,(cc*5*G/6));
		
		IMatrix auxDM = new IMatrix(5,5);
		auxDM.setZero();
		auxDM = rMP.modifyDualInternalVariableOperator(rMP.getDualInternalVariableOperator(e),gps);
		
		assertEquals(DM, auxDM); 
	}
	
    public void testGetJacobianTransformation(){
    	double detJ = 0.25;    	
    	
    	assertEquals(detJ, rMP.getJacobianTransformation(d, c));
    }
    
    public void testGetTransformationMatrix(){
    	IMatrix t = new IMatrix(12,12);
    	t.setZero();
    	
    	for(int i = 0; i < 12; i++){
    		for(int j = 0; j < 12; j++){
    			if(i == j)
    				t.setElement(i, j, 1);
    		}
    	}
    	
    	assertEquals(t, rMP.getTransformationMatrix(d, c));
    }
    
    public void testExpandVector(){
    	IVector v = new IVector(6);

    	v.setElement(0,1);  v.setElement(1,2);  v.setElement(2,3);  v.setElement(3,4);  v.setElement(4,5);
    	
    	assertEquals(v, rMP.expandVector(iV));
    }
	
    public void testExpandTensor(){
    	IMatrix m = new IMatrix(3,3);
    	m.setZero();
    	
    	m.setElement(0,0,1);  m.setElement(0,1,3);  m.setElement(0,2,4);
    	m.setElement(1,0,3);  m.setElement(1,1,2);  m.setElement(1,2,5);
    	m.setElement(2,0,4);  m.setElement(2,1,5);
    	
    	assertEquals(m, rMP.expandTensor(iV));
    }
    
    public void testReduceVector(){
    	IVector v = new IVector(5);
    	
    	v.setElement(0,1);  v.setElement(1,2);  v.setElement(2,3);  v.setElement(3,4);  v.setElement(4,5);
    
    	assertEquals(v, rMP.reduceVector(a));
    }
    
    public void testReduceTensor(){
    	IVector v = new IVector(5);
    	
    	v.setElement(0,1);  v.setElement(1,2);  v.setElement(2,3);  v.setElement(3,4);  v.setElement(4,5);
    
    	assertEquals(v, rMP.reduceTensor(A));
    }
}
