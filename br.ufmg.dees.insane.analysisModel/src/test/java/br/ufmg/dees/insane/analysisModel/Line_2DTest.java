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
 * Test class for Line_2D.
 * @author Flavio Fonseca
 * @since November 2007
 */
public class Line_2DTest extends TestCase {
    
    private Line_2D line; 
    private IMatrix cN;
    private IMatrix d;
    private IVector n;
    private IMatrix u;
    
    /** {@inheritDoc} */
    @Override
	protected void setUp() throws Exception {
        line = new Line_2D();
        
        cN = new IMatrix(2, 3);
	    cN.setZero();
	    cN.setElement(0, 0, 1.0);
	    cN.setElement(0, 1, 1.0);
	    cN.setElement(0, 2, 0.0);
	    cN.setElement(1, 0, 4.0);
	    cN.setElement(1, 1, 5.0);
	    cN.setElement(1, 2, 0.0);
	    
	    d = new IMatrix(1, 2);
	    d.setZero();
	    d.setElement(0, 0, -0.5);
	    d.setElement(0, 1, 0.5);
	    
	    n = new IVector(2);
	    n.zero();
	    n.setElement(0, 0.5);
	    n.setElement(1, 0.5);
	    
	    u = new IMatrix(2, 3);
	    u.setZero();
	    u.setElement(0, 0, 0.05);
	    u.setElement(0, 1, 0.1);
	    u.setElement(0, 2, 0.0);
	    u.setElement(1, 0, -0.5);
	    u.setElement(1, 1, 0.25);
	    u.setElement(1, 2, 0.0);
	    
    }

    /**
     * Class under test for IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c).
     */
    public void testGetInternalVariablesOperator() {
        IMatrix bl = new IMatrix(1, 4);
        bl.setElement(0, 0, -0.2);
        bl.setElement(0, 1, 0.0);
        bl.setElement(0, 2, 0.2);
        bl.setElement(0, 3, 0.0);
        
        assertEquals(bl, line.getInternalVariablesOperator(d, null, n, cN));
    }
    
    /**
     * Class under test for IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c).
     */
    public void testGetInternalVariablesOperator2() {
        IMatrix bnl = new IMatrix(2, 4);
        bnl.setElement(0, 0, -0.2);
        bnl.setElement(0, 1, 0.0);
        bnl.setElement(0, 2, 0.2);
        bnl.setElement(0, 3, 0.0);
        
        bnl.setElement(1, 0, 0.0);
        bnl.setElement(1, 1, -0.2);
        bnl.setElement(1, 2, 0.0);
        bnl.setElement(1, 3, 0.2);

        assertEquals(bnl, line.getNonLinearInternalVariablesOperator(d, null, n, cN));
    }
    
}
