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
 * @since 16/07/2008
 */
public class PlaneShellTest extends TestCase {

	/**
	 * @uml.property  name="ps"
	 * @uml.associationEnd  
	 */
	private PlaneShell ps;
	/**
	 * @uml.property  name="dl"
	 * @uml.associationEnd  
	 */
	private IMatrix dl;
	/**
	 * @uml.property  name="cNT"
	 * @uml.associationEnd  
	 */
	private IMatrix cNT;
	/**
	 * @uml.property  name="kps"
	 * @uml.associationEnd  
	 */
	private KirchhoffPlaneShell kps;
	/**
	 * @uml.property  name="cN1"
	 * @uml.associationEnd  
	 */
	private IMatrix cN1;

	
	/** {@inheritDoc} */
    @Override
	protected void setUp() throws Exception {
        kps = new KirchhoffPlaneShell();
        
        cN1 = new IMatrix(4, 3);
	    cN1.setZero();
	    cN1.setElement(0, 0, 0);
	    cN1.setElement(0, 1, 0);
	    cN1.setElement(0, 2, 0);
	    cN1.setElement(1, 0, 2.0);
	    cN1.setElement(1, 1, 0);
	    cN1.setElement(1, 2, 0);
	    cN1.setElement(2, 0, 2.0);
	    cN1.setElement(2, 1, 2.0);
	    cN1.setElement(2, 2, 0);
	    cN1.setElement(3, 0, 0);
	    cN1.setElement(3, 1, 2.0);
	    cN1.setElement(3, 2, 0);
	    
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
	    
    	cNT = new IMatrix(4, 3);
	    cNT.setZero();
	    cNT.setElement(0, 0, 1.0);
	    cNT.setElement(0, 1, 1.0);
	    cNT.setElement(0, 2, 1.0);
	    cNT.setElement(1, 0, 3.0);
	    cNT.setElement(1, 1, 1.0);
	    cNT.setElement(1, 2, 1.0);
	    cNT.setElement(2, 0, 4.0);
	    cNT.setElement(2, 1, 1.0);
	    cNT.setElement(2, 2, 4.0);
	    cNT.setElement(3, 0, 2.0);
	    cNT.setElement(3, 1, 1.0);
	    cNT.setElement(3, 2, 4.0);
  
    }
    
  

	/**
	 * Class under test for double getJacobianTranformation(IMatrix dl, IMatrix cN).
	 */
	public void testGetJacobianTranformation() {
		ps = new ReissnerMindlinPlaneShell();
		double jac = ps.getJacobianTransformation(dl, cN1);
		assertEquals(1.0, jac);
	}



    /**
     * Class under test for IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN).
     */
    public void testGetTransformationMatrix() {
    	
//        IMatrix t = new IMatrix(20, 24);
//        t.setZero();
//        t.setElement(0, 0, 1.0);
//        t.setElement(1, 2, 1.0);
//        t.setElement(2, 1, -1.0);
//        t.setElement(3, 5, -1.0);
//        t.setElement(4, 3, 1.0);
//        
//        t.setElement(5, 6, 1.0);
//        t.setElement(6, 8, 1.0);
//        t.setElement(7, 7, -1.0);
//        t.setElement(8, 11, -1.0);
//        t.setElement(9, 9, 1.0);
//        
//        t.setElement(10, 12, 1.0);
//        t.setElement(11, 14, 1.0);
//        t.setElement(12, 13, -1.0);
//        t.setElement(13, 17, -1.0);
//        t.setElement(14, 15, 1.0);
//        
//        t.setElement(15, 18, 1.0);
//        t.setElement(16, 20, 1.0);
//        t.setElement(17, 19, -1.0);
//        t.setElement(18, 23, -1.0);
//        t.setElement(19, 21, 1.0);
//        
//        assertEquals(t, kps.getTransformationMatrix(null, cNT));
    }
    
    /**
     * Class under test for IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps).
     */
    public void testModifyDualInternalVariablesVector() {
    	
        IVector s = new IVector(3);
        
        s.setElement(0, 1.0);
        s.setElement(0, -1.5);
        s.setElement(0, 0.0);
        
		ArrayList<Double> a2 = new ArrayList<Double>(5);
		a2.add(0, 0.0);
		a2.add(1, 0.0);
		a2.add(2, 0.0);
		a2.add(3, 0.0);
		a2.add(4, 1.2);
		PrescribedGeometricProperties gps = new PrescribedGeometricProperties(a2);

        IVector s1 = new IVector(3);
        s1.scale(1.2, s); 
        
        assertEquals(s1, kps.modifyDualInternalVariablesVector(s, gps));
    }
    
    /**
     * Class under test for IMatrix getRotationMatrix(IMatrix dl, IMatrix cN).
     */
    public void testGetRotationMatrix() {
    	
        IMatrix t = new IMatrix(3, 3);
        t.setZero();
        t.setElement(0, 0, 1.0);
        t.setElement(1, 2, 1.0);
        t.setElement(2, 1, -1.0);

        
        assertEquals(t, kps.getRotationMatrix(null, cNT));
    }
    
    /**
     *Class under test for IMatrix getGeometricOperator(IVector n1). 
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
    	
    	IVector n = new IVector(4);
        n.setElement(0, 0.25);
        n.setElement(1, 0.25);
        n.setElement(2, 0.25);
        n.setElement(3, 0.25);
        
        ps = new ReissnerMindlinPlaneShell();
    	
    	assertEquals(n1, ps.getGeometricOperator(n));
    }
    
    /**
     *Class under test for IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c). 
     */
    public void testGetStateVariableOperator() {
    	IMatrix n1 = new IMatrix(5, 20);
    	n1.setZero();
    	
    	n1.setElement(0, 0, 0.25);
    	n1.setElement(1, 1, 0.25);
    	n1.setElement(2, 2, 0.25);
    	n1.setElement(3, 3, 0.25);
    	n1.setElement(4, 4, 0.25);
    	n1.setElement(0, 5, 0.25);
    	n1.setElement(2, 5, 0.25);
    	n1.setElement(1, 6, 0.25);
    	n1.setElement(3, 6, 0.25);
    	n1.setElement(4, 7, 0.25);
    	n1.setElement(2, 8, 0.25);
    	n1.setElement(3, 9, 0.25);
    	n1.setElement(4, 10, 0.25);
    	n1.setElement(0, 10, 0.25);
    	n1.setElement(3, 9, 0.25);
    	n1.setElement(1, 11, 0.25);
    	n1.setElement(2, 11, 0.25);
    	n1.setElement(3, 12, 0.25);
    	n1.setElement(4, 13, 0.25);
    	n1.setElement(0, 15, 0.25);
    	n1.setElement(1, 16, 0.25);
    	
    	
    	IVector n = new IVector(4);
        n.setElement(0, 0.25);
        n.setElement(1, 0.25);
        n.setElement(2, 0.25);
        n.setElement(3, 0.25);
        
        ps = new ReissnerMindlinPlaneShell();
    	
    	assertEquals(n1, ps.getStateVariablesOperator(dl, n, cNT));
    }
    
}
