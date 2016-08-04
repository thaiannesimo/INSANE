/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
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
package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.geometricproperties.PrescribedGeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

import junit.framework.TestCase;

/** A test of class ReissnerMindlinPlate.
 * @author Samir
 * @since 18/07/2006
 */
public class ReissnerMindlinPlateTest extends TestCase {
	
    private ReissnerMindlinPlate rMP;
    private IMatrix e;
    private IMatrix d;  private IVector n;  private IMatrix c;

    private final IVector iV = new IVector(5);
    private final IVector a = new IVector(6);
    private IMatrix a1;
    
    /** {@inheritDoc} */
    @Override
	protected void setUp() throws Exception {
        rMP = new ReissnerMindlinPlate();
        
        e = new IMatrix(6, 6);
        e.setZero();
        e.setElement(0, 0, 1);
        e.setElement(0, 1, 0.25);
        e.setElement(1, 0, 0.25);
        e.setElement(1, 1, 1);
        e.setElement(2, 2, 1);
        e.setElement(3, 3, 0.4);
        e.setElement(4, 4, 0.4);
        e.setElement(5, 5, 0.4);  
        
        d = new IMatrix(2, 4);
        d.setZero();
        d.setElement(0, 0, -0.25);
        d.setElement(0, 1, 0.25);
        d.setElement(0, 2, 0.25);
        d.setElement(0, 3, -0.25);
        d.setElement(1, 0, -0.25);
        d.setElement(1, 1, -0.25);
        d.setElement(1, 2, 0.25);
        d.setElement(1, 3, 0.25);
        
        n = new IVector(4);
        n.setElement(0, 0.25);
        n.setElement(1, 0.25);
        n.setElement(2, 0.25);
        n.setElement(3, 0.25);
        
        c = new IMatrix(4, 2);
        c.setZero();
        c.setElement(0, 0, 0);
        c.setElement(1, 0, 1);
        c.setElement(2, 0, 1);
        c.setElement(3, 0, 0);
        c.setElement(0, 1, 0);
        c.setElement(1, 1, 0);
        c.setElement(2, 1, 1);
        c.setElement(3, 1, 1);
        
        iV.setElement(0, 1);
        iV.setElement(1, 2);
        iV.setElement(2, 3);
        iV.setElement(3, 4);
        iV.setElement(4, 5);
        
        a.setElement(0, 1);
        a.setElement(1, 2);
        a.setElement(2, 3);
        a.setElement(3, 4);
        a.setElement(4, 5);
        a.setElement(5, 0);
        
        a1  = new IMatrix(3, 3);
        a1.setZero();
        a1.setElement(0, 0, 1);
        a1.setElement(0, 1, 3);
        a1.setElement(0, 2, 4);
        a1.setElement(1, 0, 3);
        a1.setElement(1, 1, 2);
        a1.setElement(1, 2, 5);
        a1.setElement(2, 0, 4);
        a1.setElement(2, 1, 5); 
        
    }
    
    /**
     * 
     */
    public void testGetInternalVariableOperator() {
    	IMatrix b = new IMatrix(5, 12);
    	b.setZero();
    	
    	b.setElement(0, 1, -0.5);    
    	b.setElement(0, 4, 0.5);   
    	b.setElement(0, 7, 0.5);   
    	b.setElement(0, 10, -0.5);
    	b.setElement(1, 2, -0.5);    
    	b.setElement(1, 5, -0.5);    
    	b.setElement(1, 8, 0.5);   
    	b.setElement(1, 11, 0.5);
    	b.setElement(2, 1, -0.5);    
    	b.setElement(2, 4, -0.5);    
    	b.setElement(2, 7, 0.5);   
    	b.setElement(2, 10, 0.5);
    	b.setElement(2, 2, -0.5);    
    	b.setElement(2, 5, 0.5);   
    	b.setElement(2, 8, 0.5);   
    	b.setElement(2, 11, -0.5);
    	b.setElement(3, 0, 0.5);   
    	b.setElement(3, 3, -0.5);    
    	b.setElement(3, 6, -0.5);    
    	b.setElement(3, 9, 0.5);
    	b.setElement(3, 1, 0.25);  
    	b.setElement(3, 4, 0.25);  
    	b.setElement(3, 7, 0.25);  
    	b.setElement(3, 10, 0.25);
    	b.setElement(4, 0, 0.5);   
    	b.setElement(4, 3, 0.5);   
    	b.setElement(4, 6, -0.5);    
    	b.setElement(4, 9, -0.5);
    	b.setElement(4, 2, 0.25);
    	b.setElement(4, 5, 0.25);  
    	b.setElement(4, 8, 0.25);  
    	b.setElement(4, 11, 0.25);
    	
		assertEquals(b, rMP.getInternalVariablesOperator(d, null, n, c)); 
    }
    
    /**
     * 
     */
    public void testGetStateVariableOperator() {
    	IMatrix n1 = new IMatrix(3, 12);
    	n1.setZero();
    	
    	n1.setElement(0, 0, 0.25);
    	n1.setElement(0, 3, 0.25);
    	n1.setElement(0, 6, 0.25);
    	n1.setElement(0, 9, 0.25);
    	n1.setElement(1, 1, 0.25);
    	n1.setElement(1, 4, 0.25);
    	n1.setElement(1, 7, 0.25);
    	n1.setElement(1, 10, 0.25);
    	n1.setElement(2, 2, 0.25);
    	n1.setElement(2, 5, 0.25);
    	n1.setElement(2, 8, 0.25);
    	n1.setElement(2, 11, 0.25);
    	
    	assertEquals(n1, rMP.getStateVariablesOperator(d, n, c));
    }
    
    /**
     * 
     */
    public void testGetGeometricOperator() {
    	IMatrix n1 = new IMatrix(3, 12);
    	n1.setZero();
    	
    	n1.setElement(0, 0, 0.25);
    	n1.setElement(0, 3, 0.25);
    	n1.setElement(0, 6, 0.25);
    	n1.setElement(0, 9, 0.25);
    	n1.setElement(1, 1, 0.25);
    	n1.setElement(1, 4, 0.25);
    	n1.setElement(1, 7, 0.25);
    	n1.setElement(1, 10, 0.25);
    	n1.setElement(2, 2, 0.25);
    	n1.setElement(2, 5, 0.25);
    	n1.setElement(2, 8, 0.25);
    	n1.setElement(2, 11, 0.25);
    	
    	assertEquals(n1, rMP.getGeometricOperator(n));
    }
    
    /**
     * 
     */
    public void testGetDualInternalVariableOperator() {
    	IMatrix d1 = new IMatrix(5, 5);
		d1.setZero();
		
		double elast = 1;
		double v = 0.25;
		double g = 0.4;
		double cte = 1 / (1 - v * v);
		
		d1.setElement(0, 0, (elast * cte));
		d1.setElement(0, 1, (elast * v * cte));
		d1.setElement(1, 0, (elast * v * cte));
		d1.setElement(1, 1, (elast * cte));
		d1.setElement(2, 2, g);
		d1.setElement(3, 3, (5 * g / 6));
		d1.setElement(4, 4, (5 * g / 6));
		
		assertEquals(d1, rMP.getDualInternalVariablesOperator(e)); 
    }

    /**
     * 
     */
	public void testModifyDualInternalVariableOperator() {
		IMatrix dM = new IMatrix(5, 5);
		dM.setZero();
		
		double elast = 1.0;
		double v = 0.25;
		double g = 0.4;
		double cte = 1 / (1 - v * v);
		Double t = 1.0;    
		double cf = t * t * t / 12;
		double cc = t;
		
        ArrayList<Double> a2 = new ArrayList<Double>(5);
        a2.add(0, 0.0);
        a2.add(1, 0.0);
        a2.add(2, 0.0);
        a2.add(3, 0.0);
        a2.add(4, t);
        PrescribedGeometricProperties gps = new PrescribedGeometricProperties(a2);
        
		dM.setElement(0, 0, (cf * elast * cte));
		dM.setElement(0, 1, (cf * elast * v * cte));
		dM.setElement(1, 0, (cf * elast * v * cte));
		dM.setElement(1, 1, (cf * elast * cte));
		dM.setElement(2, 2, cf * g);
		dM.setElement(3, 3, (cc * 5 * g / 6));
		dM.setElement(4, 4, (cc * 5 * g / 6));
		
		IMatrix auxDM = new IMatrix(5, 5);
		auxDM.setZero();
		auxDM = rMP.modifyDualInternalVariablesOperator(rMP.getDualInternalVariablesOperator(e), gps);
		
		assertEquals(dM, auxDM); 
	}
	
	/**
	 * 
	 */
    public void testGetJacobianTransformation() {
    	double detJ = 0.25;    	
    	
    	assertEquals(detJ, rMP.getJacobianTransformation(d, c));
    }
    
    /**
     * 
     */
    public void testGetTransformationMatrix() {
    	IMatrix t = new IMatrix(12, 12);
    	t.setZero();
    	
    	for (int i = 0; i < 12; i++) {
    		for (int j = 0; j < 12; j++) {
    			if (i == j) {
    				t.setElement(i, j, 1);
    			}
    		}
    	}
    	
    //	assertEquals(t, rMP.getTransformationMatrix(d, c));
    }
    
    /**
     * 
     */
    public void testExpandVector() {
    	IVector v = new IVector(6);

    	v.setElement(0, 1);
    	v.setElement(1, 2);
    	v.setElement(2, 3);
    	v.setElement(3, 4);
    	v.setElement(4, 5);
    	
    	assertEquals(v, rMP.expandVector(iV));
    }
	
    /**
     * 
     */
    public void testGetActiveInternalVariablesTensor() {
    	IMatrix m = new IMatrix(3, 3);
    	m.setZero();
    	
    	m.setElement(0, 0, 1.0);
    	m.setElement(0, 1, 3.0 / 2.0);
    	m.setElement(0, 2, 4.0);
    	m.setElement(1, 0, 3.0 / 2.0);
    	m.setElement(1, 1, 2.0);
    	m.setElement(1, 2, 5.0);
    	m.setElement(2, 0, 4.0);
    	m.setElement(2, 1, 5.0);
    	
    	assertEquals(m, rMP.getActiveInternalVariablesTensor(iV));
    }
    
    /**
     * 
     */
    public void testReduceVector() {
    	IVector v = new IVector(5);
    	
    	v.setElement(0, 1);
    	v.setElement(1, 2);
    	v.setElement(2, 3);
    	v.setElement(3, 4);
    	v.setElement(4, 5);
    
    	assertEquals(v, rMP.reducedVector(a));
    }
    
    /**
     * 
     */
    public void testGetInternalVariablesVector() {
    	IVector v = new IVector(6);
    	
    	v.setElement(0, 1.0);
    	v.setElement(1, 2.0);
    	v.setElement(2, 3.0 * 2.0);
    	v.setElement(3, 4.0);
    	v.setElement(4, 5.0);
    
    	assertEquals(v, rMP.getInternalVariablesVector(a1, null));
    }
}
