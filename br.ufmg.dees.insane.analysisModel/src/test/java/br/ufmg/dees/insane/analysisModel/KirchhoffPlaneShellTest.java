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

import junit.framework.TestCase;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** A test of class KirchhoffPlaneShell.
 * @author Flavio Ajeje
 * @since 16/07/2008
 */
public class KirchhoffPlaneShellTest extends TestCase {
	private KirchhoffPlaneShell kps;
	private IMatrix cN;
	
	/** {@inheritDoc} */
    @Override
	protected void setUp() throws Exception {
        kps = new KirchhoffPlaneShell();
        cN = new IMatrix(4, 3);
	    cN.setZero();
	    cN.setElement(0, 0, 1.0);
	    cN.setElement(0, 1, 1.0);
	    cN.setElement(0, 2, 1.0);
	    cN.setElement(1, 0, 3.0);
	    cN.setElement(1, 1, 1.0);
	    cN.setElement(1, 2, 1.0);
	    cN.setElement(2, 0, 4.0);
	    cN.setElement(2, 1, 1.0);
	    cN.setElement(2, 2, 4.0);
	    cN.setElement(3, 0, 2.0);
	    cN.setElement(3, 1, 1.0);
	    cN.setElement(3, 2, 4.0);
    }
    
    /**
     * Class under test for IVector getLocalInternalForceVector(double[] properties, IVector u).
     */
    public void testGetTransformationMatrix() {
        IMatrix t = new IMatrix(20, 24);
        t.setZero();
        t.setElement(0, 0, 1.0);
        t.setElement(1, 2, 1.0);
        t.setElement(2, 1, -1.0);
        t.setElement(3, 5, -1.0);
        t.setElement(4, 3, 1.0);
        
        t.setElement(5, 6, 1.0);
        t.setElement(6, 8, 1.0);
        t.setElement(7, 7, -1.0);
        t.setElement(8, 11, -1.0);
        t.setElement(9, 9, 1.0);
        
        t.setElement(10, 12, 1.0);
        t.setElement(11, 14, 1.0);
        t.setElement(12, 13, -1.0);
        t.setElement(13, 17, -1.0);
        t.setElement(14, 15, 1.0);
        
        t.setElement(15, 18, 1.0);
        t.setElement(16, 20, 1.0);
        t.setElement(17, 19, -1.0);
        t.setElement(18, 23, -1.0);
        t.setElement(19, 21, 1.0);
        
        assertEquals(t, kps.getTransformationMatrix(null, cN));
    }
}
