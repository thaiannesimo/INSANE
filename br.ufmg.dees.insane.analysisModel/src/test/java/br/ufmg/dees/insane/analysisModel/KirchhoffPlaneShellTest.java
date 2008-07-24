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
package br.ufmg.dees.insane.analysisModel;

import java.util.ArrayList;

import junit.framework.TestCase;
import br.ufmg.dees.insane.util.geometricProperties.PrescribedGeometricProperties;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A test of class KirchhoffPlaneShell.
 * @author Flavio Ajeje
 * @since 06/07/2008
 */
public class KirchhoffPlaneShellTest extends TestCase {
	private KirchhoffPlaneShell mzc;
	private IMatrix e;
	private IMatrix dl;
	private IVector n;
	private IMatrix cN;
	
	/** {@inheritDoc} */
    @Override
	protected void setUp() throws Exception {
        mzc = new MZCKirchhoffPlaneShell();
	    
	    e = new IMatrix(6, 6);
	    e.setZero();
		e.setElement(0, 0, 0.96);
		e.setElement(0, 1, 0.2);
		e.setElement(0, 2, 0.2);
		e.setElement(1, 2, 0.2);
		e.setElement(2, 1, 0.2);	
		e.setElement(2, 0, 0.2);		
		e.setElement(1, 0, 0.2);
		e.setElement(1, 1, 0.96);
		e.setElement(2, 2, 0.96);
		e.setElement(3, 3, 0.4);
		e.setElement(4, 4, 0.4);
		e.setElement(5, 5, 0.4);
		e.setElement(4, 3, 1);
		e.setElement(5, 3, 1);
		e.setElement(5, 4, 1);
		e.setElement(3, 4, 1);
		e.setElement(3, 5, 1);
		e.setElement(4, 5, 1);
		

		dl = new IMatrix(2, 4);
		dl.setZero();
		dl.setElement(0, 0, -0.25);
		dl.setElement(0, 1, 0.25);
		dl.setElement(0, 2, 0.25);
		dl.setElement(0, 3, -0.25);
		dl.setElement(1, 0, -0.25);
		dl.setElement(1, 1, -0.25);
		dl.setElement(1, 2, 0.25);
		dl.setElement(1, 3, 0.25);
		
		n = new IVector(4);

		n.setElement(0, 0.25);
		n.setElement(1, 0.25);
		n.setElement(2, 0.25);
		n.setElement(3, 0.25);
		
		cN = new IMatrix(4, 3);
		cN.setZero();
		cN.setElement(0, 0, 0);
		cN.setElement(0, 1, 0);
		cN.setElement(0, 2, 0);
		cN.setElement(1, 0, 2.0);
		cN.setElement(1, 1, 0);
		cN.setElement(1, 2, 0);
		cN.setElement(2, 0, 2.0);
		cN.setElement(2, 1, 2.0);
		cN.setElement(2, 2, 0);
		cN.setElement(3, 0, 0);
		cN.setElement(3, 1, 2.0);
		cN.setElement(3, 2, 0);
    }
    
      
    /**
     * Class under test for IMatrix getDualInternalVariablesOperator(IMatrix e).
     */
    public void testGetDualInternalVariablesOperator() {
        IMatrix d = new IMatrix(6, 6);
        d.setZero();
        
        d.setElement(0, 0, 1.0);
        d.setElement(1, 0, 0.2);
        d.setElement(2, 0, 0);
        d.setElement(3, 0, 0);
        d.setElement(4, 0, 0);
        d.setElement(5, 0, 0);
        
        d.setElement(0, 1, 0.2);
        d.setElement(1, 1, 1.0);
        d.setElement(2, 1, 0);
        d.setElement(3, 1, 0);
        d.setElement(4, 1, 0);
        d.setElement(5, 1, 0);
        
        d.setElement(0, 2, 0);
        d.setElement(1, 2, 0);
        d.setElement(2, 2, 0.4);
        d.setElement(3, 2, 0);
        d.setElement(4, 2, 0);
        d.setElement(5, 2, 0);
        
        d.setElement(0, 3, 0);
        d.setElement(1, 3, 0);
        d.setElement(2, 3, 0);
        d.setElement(3, 3, 1);
        d.setElement(4, 3, 0.2);
        d.setElement(5, 3, 0);
        
        d.setElement(0, 4, 0);
        d.setElement(1, 4, 0);
        d.setElement(2, 4, 0);
        d.setElement(3, 4, 0.2);
        d.setElement(4, 4, 1);
        d.setElement(5, 4, 0);
        
        d.setElement(0, 5, 0);
        d.setElement(1, 5, 0);
        d.setElement(2, 5, 0);
        d.setElement(3, 5, 0);
        d.setElement(4, 5, 0);
        d.setElement(5, 5, 0.4);
        
        for (int i = 0; i < 6; i++) {
        	for (int j = 0; j < 6; j++) {
            	assertEquals(d.getElement(i, j), mzc.getDualInternalVariablesOperator(e).getElement(i, j), 0.00000001);
			}
		}
        
    }


	/**
	 * Class under test for IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps).
	 */
	public void testModifyDualInternalVariablesOperator() {
	    IMatrix d = new IMatrix(6, 6);
	    d.setZero();
	    
	    d.setElement(0, 0, 1.0);
	    d.setElement(1, 0, 0.2);
	    d.setElement(2, 0, 0);
	    d.setElement(3, 0, 0);
	    d.setElement(4, 0, 0);
	    d.setElement(5, 0, 0);
	    
	    d.setElement(0, 1, 0.2);
	    d.setElement(1, 1, 1.0);
	    d.setElement(2, 1, 0);
	    d.setElement(3, 1, 0);
	    d.setElement(4, 1, 0);
	    d.setElement(5, 1, 0);
	    
	    d.setElement(0, 2, 0);
	    d.setElement(1, 2, 0);
	    d.setElement(2, 2, 0.4);
	    d.setElement(3, 2, 0);
	    d.setElement(4, 2, 0);
	    d.setElement(5, 2, 0);
	    
	    d.setElement(0, 3, 0);
	    d.setElement(1, 3, 0);
	    d.setElement(2, 3, 0);
	    d.setElement(3, 3, 0.12);
	    d.setElement(4, 3, 0.024);
	    d.setElement(5, 3, 0);
	    
	    d.setElement(0, 4, 0);
	    d.setElement(1, 4, 0);
	    d.setElement(2, 4, 0);
	    d.setElement(3, 4, 0.024);
	    d.setElement(4, 4, 0.12);
	    d.setElement(5, 4, 0);
	    
	    d.setElement(0, 5, 0);
	    d.setElement(1, 5, 0);
	    d.setElement(2, 5, 0);
	    d.setElement(3, 5, 0);
	    d.setElement(4, 5, 0);
	    d.setElement(5, 5, 0.048);
	    
	    ArrayList<Double> a2 = new ArrayList<Double>(5);
	    a2.add(0, 0.0);
	    a2.add(1, 0.0);
	    a2.add(2, 0.0);
	    a2.add(3, 0.0);
	    a2.add(4, 1.2);
	    PrescribedGeometricProperties gps = new PrescribedGeometricProperties(a2);
	    
	    for (int i = 0; i < 6; i++) {
	    	for (int j = 0; j < 6; j++) {
	        	assertEquals(d.getElement(i, j), mzc.modifyDualInternalVariablesOperator(mzc.getDualInternalVariablesOperator(e), gps).getElement(i, j), 0.00000001);
			}
		}
	    
	}


	/**
	 * Class under test for IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c).
	 */
	public void testGetInternalVariablesOperator() {
		IMatrix b = new IMatrix(6, 20);
		b.setZero();
	
		b.setElement(0, 0, -3.94E-01);
		b.setElement(1, 0, 0);
		b.setElement(2, 0, -3.94E-01);
		b.setElement(3, 0, 0);
		b.setElement(4, 0, 0);
		b.setElement(5, 0, 0);
	
		b.setElement(0, 1, 0);
		b.setElement(1, 1, -3.94E-01);
		b.setElement(2, 1, -3.94E-01);
		b.setElement(3, 1, 0);
		b.setElement(4, 1, 0);
		b.setElement(5, 1, 0);
	
		b.setElement(0, 2, 0);
		b.setElement(1, 2, 0);
		b.setElement(2, 2, 0);
		b.setElement(3, 2, -6.83E-01);
		b.setElement(4, 2, -6.83E-01);
		b.setElement(5, 2, +5.00E-01);
	
		b.setElement(0, 3, 0);
		b.setElement(1, 3, 0);
		b.setElement(2, 3, 0);
		b.setElement(3, 3, -1.08E-00);
		b.setElement(4, 3, 0);
		b.setElement(5, 3, -2.89E-01);
	
		b.setElement(0, 4, 0);
		b.setElement(1, 4, 0);
		b.setElement(2, 4, 0);
		b.setElement(3, 4, 0);
		b.setElement(4, 4, -1.08E-00);
		b.setElement(5, 4, -2.89E-01);
	
		b.setElement(0, 5, +3.94E-01);
		b.setElement(1, 5, 0);
		b.setElement(2, 5, -1.06E-01);
		b.setElement(3, 5, 0);
		b.setElement(4, 5, 0);
		b.setElement(5, 5, 0);
	
		b.setElement(0, 6, 0);
		b.setElement(1, 6, -1.06E-01);
		b.setElement(2, 6, +3.94E-01);
		b.setElement(3, 6, 0);
		b.setElement(4, 6, 0);
		b.setElement(5, 6, 0);
	
		b.setElement(0, 7, 0);
		b.setElement(1, 7, 0);
		b.setElement(2, 7, 0);
		b.setElement(3, 7, +6.83E-01);
		b.setElement(4, 7, -1.83E-01);
		b.setElement(5, 7, -5.00E-01);
	
		b.setElement(0, 8, 0);
		b.setElement(1, 8, 0);
		b.setElement(2, 8, 0);
		b.setElement(3, 8, -2.89E-01);
		b.setElement(4, 8, 0);
		b.setElement(5, 8, +2.89E-01);
	
		b.setElement(0, 9, 0);
		b.setElement(1, 9, 0);
		b.setElement(2, 9, 0);
		b.setElement(3, 9, 0);
		b.setElement(4, 9, -2.89E-01);
		b.setElement(5, 9, +2.89E-01);
	
		b.setElement(0, 10, +1.06E-01);
		b.setElement(1, 10, 0);
		b.setElement(2, 10, +1.06E-01);
		b.setElement(3, 10, 0);
		b.setElement(4, 10, 0);
		b.setElement(5, 10, 0);
	
		b.setElement(0, 11, 0);
		b.setElement(1, 11, +1.06E-01);
		b.setElement(2, 11, +1.06E-01);
		b.setElement(3, 11, 0);
		b.setElement(4, 11, 0);
		b.setElement(5, 11, 0);
	
		b.setElement(0, 12, 0);
		b.setElement(1, 12, 0);
		b.setElement(2, 12, 0);
		b.setElement(3, 12, +1.83E-01);
		b.setElement(4, 12, +1.83E-01);
		b.setElement(5, 12, +5.00E-01);
	
		b.setElement(0, 13, 0);
		b.setElement(1, 13, 0);
		b.setElement(2, 13, 0);
		b.setElement(3, 13, -7.74E-02);
		b.setElement(4, 13, 0);
		b.setElement(5, 13, -2.89E-01);
	
		b.setElement(0, 14, 0);
		b.setElement(1, 14, 0);
		b.setElement(2, 14, 0);
		b.setElement(3, 14, 0);
		b.setElement(4, 14, -7.74E-02);
		b.setElement(5, 14, -2.89E-01);
	
		b.setElement(0, 15, -1.06E-01);
		b.setElement(1, 15, 0);
		b.setElement(2, 15, +3.94E-01);
		b.setElement(3, 15, 0);
		b.setElement(4, 15, 0);
		b.setElement(5, 15, 0);
	
		b.setElement(0, 16, 0);
		b.setElement(1, 16, +3.94E-01);
		b.setElement(2, 16, -1.06E-01);
		b.setElement(3, 16, 0);
		b.setElement(4, 16, 0);
		b.setElement(5, 16, 0);
	
		b.setElement(0, 17, 0);
		b.setElement(1, 17, 0);
		b.setElement(2, 17, 0);
		b.setElement(3, 17, -1.83E-01);
		b.setElement(4, 17, +6.83E-01);
		b.setElement(5, 17, -5.00E-01);
	
		b.setElement(0, 18, 0);
		b.setElement(1, 18, 0);
		b.setElement(2, 18, 0);
		b.setElement(3, 18, -2.89E-01);
		b.setElement(4, 18, 0);
		b.setElement(5, 18, +2.89E-01);
	
		b.setElement(0, 19, 0);
		b.setElement(1, 19, 0);
		b.setElement(2, 19, 0);
		b.setElement(3, 19, 0);
		b.setElement(4, 19, -2.89E-01);
		b.setElement(5, 19, +2.89E-01);
		
		IMatrix d = new IMatrix(2, 4);
		d.setZero();
		d.setElement(0, 0, -3.94E-01);
		d.setElement(0, 1, +3.94E-01);
		d.setElement(0, 2, +1.06E-01);
		d.setElement(0, 3, -1.06E-01);
		d.setElement(1, 0, -3.94E-01);
		d.setElement(1, 1, -1.06E-01);
		d.setElement(1, 2, +1.06E-01);
		d.setElement(1, 3, +3.94E-01);
		
		IMatrix d2 = new IMatrix(3, 12);
		d2.setZero();
		d2.setElement(0, 0, +6.83E-01);
		d2.setElement(0, 1, +1.08E+00);
		d2.setElement(0, 2, +0.00E+00);
		d2.setElement(0, 3, -6.83E-01);
		d2.setElement(0, 4, +2.89E-01);
		d2.setElement(0, 5, +0.00E-00);
		d2.setElement(0, 6, -1.83E-01);
		d2.setElement(0, 7, +7.74E-02);
		d2.setElement(0, 8, +0.00E-00);
		d2.setElement(0, 9, +1.83E-01);
		d2.setElement(0, 10, +2.89E-01);
		d2.setElement(0, 11, +0.00E-00);
		d2.setElement(1, 0, +6.83E-01);
		d2.setElement(1, 1, +0.00E+00);
		d2.setElement(1, 2, +1.08E+00);
		d2.setElement(1, 3, +1.83E-01);
		d2.setElement(1, 4, +0.00E-00);
		d2.setElement(1, 5, +2.89E-01);
		d2.setElement(1, 6, -1.83E-01);
		d2.setElement(1, 7, +0.00E-00);
		d2.setElement(1, 8, +7.74E-02);
		d2.setElement(1, 9, -6.83E-01);
		d2.setElement(1, 10, +0.00E-00);
		d2.setElement(1, 11, +2.89E-01);
		d2.setElement(2, 0, -2.50E-01);
		d2.setElement(2, 1, +1.44E-01);
		d2.setElement(2, 2, +1.44E-01);
		d2.setElement(2, 3, +2.50E-01);
		d2.setElement(2, 4, -1.44E-01);
		d2.setElement(2, 5, -1.44E-01);
		d2.setElement(2, 6, -2.50E-01);
		d2.setElement(2, 7, +1.44E-01);
		d2.setElement(2, 8, +1.44E-01);
		d2.setElement(2, 9, +2.50E-01);
		d2.setElement(2, 10, -1.44E-01);
		d2.setElement(2, 11, -1.44E-01);

		IVector n1 = new IVector(12);
		n1.setElement(0, +7.74E-01);
		n1.setElement(1, +2.07E-01);
		n1.setElement(2, +2.07E-01);
		n1.setElement(3, +1.11E-01);
		n1.setElement(4, -5.56E-02);
		n1.setElement(5, +5.56E-02);
		n1.setElement(6, +3.99E-03);
		n1.setElement(7, -1.49E-02);
		n1.setElement(8, -1.49E-02);
		n1.setElement(9, +1.11E-01);
		n1.setElement(10, +5.56E-02);
		n1.setElement(11, -5.56E-02);
		
		
		for (int i = 0; i < 6; i++) {
			for (int j = 0; j < 20; j++) {
				double b1 = b.getElement(i, j);
				double b2 = mzc.getInternalVariablesOperator(d, d2, n1, cN).getElement(i, j);
				System.out.println(b1);
				System.out.print(i);
				System.out.print(" ");
				System.out.print(j);
				System.out.print(" ");
				System.out.println(b2);
				System.out.println(" ");
				assertEquals(b.getElement(i, j), mzc.getInternalVariablesOperator(d, d2, n1, cN).getElement(i, j), 0.002);
	
			}
		}
	
	}
}
