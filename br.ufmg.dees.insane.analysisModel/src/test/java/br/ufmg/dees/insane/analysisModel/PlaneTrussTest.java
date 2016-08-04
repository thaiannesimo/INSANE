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

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import junit.framework.TestCase;

/**
 * Test class for PlaneTruss.
 * @author Flavio Fonseca
 * @since November 2007
 */
public class PlaneTrussTest extends TestCase {
    
    //private PlaneTruss ptruss;
    private double[] properties; 
    private IMatrix cN;
    private IVector u;
    
    /** {@inheritDoc} */
    @Override
	protected void setUp() throws Exception {
        //ptruss = new PlaneTruss();
        
        properties = new double[15];
        properties[0] = 5.0; // this.getLength();
        properties[1] = 10.0; // this.getElasticity();
        properties[2] = 1.0; // this.getShearModulus();
        properties[3] = 0.0; // this.getThermalCoefficient();
        properties[4] = 0.0; // this.getIx();
		properties[5] = 0.0; // this.getIy();
		properties[6] = 0.0; // this.getIz();
		properties[7] = 2.0; // this.getArea();
		properties[8] = 1.0; // this.getHeight();
		properties[9] = 0.0; // this.getFormFactorY();
		properties[10] = 0.0; // this.getFormFactorZ();
		properties[11] = 0.0; // this.getDensity();
		properties[12] = 0.0; // this.getDampingFactor();
        
        cN = new IMatrix(2, 3);
	    cN.setZero();
	    cN.setElement(0, 0, 0.0);
	    cN.setElement(0, 1, 0.0);
	    cN.setElement(0, 2, 0.0);
	    cN.setElement(1, 0, 5.0);
	    cN.setElement(1, 1, 0.0);
	    cN.setElement(1, 2, 0.0);
	    
	    u = new IVector(4);
	    u.setElement(0, 0.0);
	    u.setElement(1, 0.0);
	    u.setElement(2, 0.25);
	    u.setElement(3, 0.0);
	    
    }

    /**
     * Class under test for IVector getLocalInternalForceVector(double[] properties, IVector u).
     */
    public void testGetLocalInternalForceVector() {
        IVector f = new IVector(4);
        f.setElement(0, -1.025);
        f.setElement(1, 0.0);
        f.setElement(2, 1.025);
        f.setElement(3, 0.0);
        //assertEquals(f, ptruss.getLocalInternalForceVector(properties, u));
    }
    
    /**
     * Class under test for IMatrix getLocalGeoNonLinearStiffnessMatrix(double[] properties, IVector u).
     */
    public void testGetLocalGeoNonLinearStiffnessMatrix() {
        IMatrix k = new IMatrix(4, 4);
        k.setElement(0, 0, 4.51);
        k.setElement(0, 1, 1.33e-2);
        k.setElement(0, 2, -4.51);
        k.setElement(0, 3, -1.33e-2);
        
        k.setElement(1, 0, 1.33e-2);
        k.setElement(1, 1, 3.07e-1);
        k.setElement(1, 2, -1.33e-2);
        k.setElement(1, 3, -3.07e-1);
        
        k.setElement(2, 0, -4.51);
        k.setElement(2, 1, -1.33e-2);
        k.setElement(2, 2, 4.51);
        k.setElement(2, 3, 1.33e-2);
        
        k.setElement(3, 0, -1.33e-2);
        k.setElement(3, 1, -3.07e-1);
        k.setElement(3, 2, 1.33e-2);
        k.setElement(3, 3, 3.07e-1);
        //assertEquals(k, ptruss.getLocalGeoNonLinearStiffnessMatrix(properties, u));
    }
    
}
