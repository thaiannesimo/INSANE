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

/** A test of class KirchhoffPlate.
 * @author Samir
 * @since 16/10/2006
 */
public class KirchhoffPlateTest extends TestCase {

	private KirchhoffPlate kP;
    private IMatrix e;
    private IMatrix d;  private IMatrix d2;  private IVector n;  private IMatrix c;

    private final IVector iV = new IVector(5);
    private final IVector a = new IVector(6);
    private IMatrix a1;
    
    
    /** {@inheritDoc} */
    @Override
	protected void setUp() throws Exception {
        kP = new MZCKirchhoffPlate();
        
        e = new IMatrix(6, 6);
        e.setZero();
        e.setElement(0, 0, 1092000);
        e.setElement(0, 1, 0.3);
        e.setElement(1, 0, 0.3);
        e.setElement(1, 1, 1092000);
                                                                
        e.setElement(2, 2, 1092000);
        e.setElement(3, 3, 420000);
        e.setElement(4, 4, 420000);
        e.setElement(5, 5, 420000);
 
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

        d2 = new IMatrix(3, 12);
        d2.setZero();
        d2.setElement(0, 1, -0.1);
        d2.setElement(0, 4, 0.1);
        d2.setElement(0, 7, 0.1);
        d2.setElement(0, 10, -0.1);
        d2.setElement(1, 2, -0.1);
        d2.setElement(1, 5, -0.1);
        d2.setElement(1, 8, 0.1);
        d2.setElement(1, 11, 0.1);
        d2.setElement(2, 0, 0.08);
        d2.setElement(2, 1, 0.05);
        d2.setElement(2, 2, 0.05);
        d2.setElement(2, 3, -0.08);
        d2.setElement(2, 4, 0.05);
        d2.setElement(2, 5, -0.05);
        d2.setElement(2, 6, 0.08);
        d2.setElement(2, 7, -0.05);
        d2.setElement(2, 8, -0.05);
        d2.setElement(2, 9, -0.08);
        d2.setElement(2, 10, -0.05);
        d2.setElement(2, 11, 0.05);
        
        n = new IVector(12);
        n.setElement(0, 0.25);
        n.setElement(3, 0.25);
        n.setElement(6, 0.25);
        n.setElement(9, 0.25);
        
        c = new IMatrix(4, 2);
        c.setZero();
        c.setElement(0, 0, 0);
        c.setElement(1, 0, 5);
        c.setElement(2, 0, 5);
        c.setElement(3, 0, 0);
        c.setElement(0, 1, 0);
        c.setElement(1, 1, 0);
        c.setElement(2, 1, 5);
        c.setElement(3, 1, 5);
        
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
    	IMatrix b = new IMatrix(3, 12);
    	b.setZero();
    	
    	b.setElement(0, 1, 0.1);
    	b.setElement(0, 4, -0.1);
    	b.setElement(0, 7, -0.1);
    	b.setElement(0, 10, 0.1);
    	b.setElement(1, 2, 0.1);
    	b.setElement(1, 5, 0.1);
    	b.setElement(1, 8, -0.1);
    	b.setElement(1, 11, -0.1);
    	b.setElement(2, 0, -0.16);
    	b.setElement(2, 1, -0.1);
    	b.setElement(2, 2, -0.1);
    	b.setElement(2, 3, 0.16);
    	b.setElement(2, 4, -0.1);
    	b.setElement(2, 5, 0.1);
    	b.setElement(2, 6, -0.16);
    	b.setElement(2, 7, 0.1);
    	b.setElement(2, 8, 0.1);
    	b.setElement(2, 9, 0.16);
    	b.setElement(2, 10, 0.1);
    	b.setElement(2, 11, -0.1);
    	
		assertEquals(b, kP.getInternalVariablesOperator(null, d2, n, c)); 
    }
    
    /**
     * 
     */
    public void testGetStateVariableOperator() {
    	IMatrix n1 = new IMatrix(1, 12);
    	n1.setZero();
    	
    	n1.setElement(0, 0, 0.25);
    	n1.setElement(0, 3, 0.25);
    	n1.setElement(0, 6, 0.25);
    	n1.setElement(0, 9, 0.25);
    	
    	assertEquals(n1, kP.getStateVariablesOperator(null, n, c));
    }
    
    /**
     * 
     */
    public void testGetDualInternalVariableOperator() {
    	IMatrix d1 = new IMatrix(3, 3);
		d1.setZero();
		
		double elast = 1092000;
		double v = 0.3;
		double g = 420000;
		double cte = 1 / (1 - v * v);
		
		d1.setElement(0, 0, (elast * cte));
		d1.setElement(0, 1, (elast * v * cte));
		d1.setElement(1, 0, (elast * v * cte));
		d1.setElement(1, 1, (elast * cte));
		d1.setElement(2, 2, g);
		
		for (int i = 0; i < d1.getNumRow(); i++) {
			for (int j = 0; j < d1.getNumCol(); j++) {
				assertEquals("error", d1.getElement(i, j), kP.getDualInternalVariablesOperator(e).getElement(i, j), 0.001); 
			}
		}
    }

    /**
     * 
     */
	public void testModifyDualInternalVariableOperator() {
		IMatrix dM = new IMatrix(3, 3);
		dM.setZero();
		
		double elast = 1092000;
		double v = 0.3;
		double g = 420000;
		double cte = 1 / (1 - v * v);
		double t = 0.1;    
		double cf = t * t / 12;
		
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
		
		for (int i = 0; i < dM.getNumRow(); i++) {
			for (int j = 0; j < dM.getNumCol(); j++) {
				assertEquals("error", dM.getElement(i, j), kP.modifyDualInternalVariablesOperator(kP.getDualInternalVariablesOperator(e), gps).getElement(i, j), 0.001); 
			}
		}
	}
	
	/**
	 * 
	 */
    public void testGetNumberOfInternalVariables() {
        assertEquals("error", 3, kP.getNumberOfInternalVariables(), 0);
    }

    /**
     * 
     */
    public void testGetNumberOfDualInternalVariables() {
        assertEquals("error", 3, kP.getNumberOfDualInternalVariables(), 0);
    }

    /**
     * 
     */
    public void testGetJacobianTransformation() {
    	double detJ = 6.25;    	
    	
    	assertEquals(detJ, kP.getJacobianTransformation(d, c));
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
    	
    	//assertEquals(t, kP.getTransformationMatrix(d, c));
    }
    
    /**
     * 
     */
    public void testExpandVector() {
    	IVector v = new IVector(6);

    	v.setElement(0, 1);
    	v.setElement(1, 2);
    	v.setElement(2, 3);
    	
    	assertEquals(v, kP.expandVector(iV));
    }
	
    /**
     * 
     */
    public void testGetActiveInternalVariablesTensor() {
    	IMatrix m = new IMatrix(3, 3);
    	m.setZero();
    	
    	m.setElement(0, 0, 1.0);
    	m.setElement(0, 1, 3.0 / 2.0);
    	m.setElement(1, 0, 3.0 / 2.0);
    	m.setElement(1, 1, 2.0);
    	
    	assertEquals(m, kP.getActiveInternalVariablesTensor(iV));
    }
    
    /**
     * 
     */
    public void testReduceVector() {
    	IVector v = new IVector(3);
    	
    	v.setElement(0, 1);
    	v.setElement(1, 2);
    	v.setElement(2, 3);
    
    	assertEquals(v, kP.reducedVector(a));
    }
    
    /**
     * 
     */
    public void testGetInternalVariablesVector() {
    	IVector v = new IVector(6);
    	
    	v.setElement(0, 1.0);
    	v.setElement(1, 2.0);
    	v.setElement(3, 3.0 * 2.0);
    
    	assertEquals(v, kP.getInternalVariablesVector(a1, null));
    }
}
