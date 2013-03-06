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
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * Test class for xxx.
 * @author Saulo Silvestre de castro
 * @since November 2007
 */
public class ComposedTest extends TestCase {
	
	private EmbeddedBond analysisModel;
	private IMatrix cNSteelLayer;
	private IMatrix cNParentElement;
	private IMatrix dlSteelLayer;
	private IMatrix dlParentElement;
	private IMatrix d;
	private IVector cosDir;
    
    /** {@inheritDoc} */
    @Override
	protected void setUp() throws Exception {
 
		analysisModel = new EmbeddedBond();
		cNSteelLayer = new IMatrix(3, 2);
		cNParentElement = new IMatrix(8, 2);
		dlSteelLayer = new IMatrix(1, 3);
		dlParentElement = new IMatrix(2, 8);
		cosDir = new IVector(2);
		d = new IMatrix(1, 3);
	    
		cNParentElement.setElement(0, 0, 2.0);
		cNParentElement.setElement(1, 0, 3.0);
		cNParentElement.setElement(2, 0, 4.0);
		cNParentElement.setElement(3, 0, 4.0);
		cNParentElement.setElement(4, 0, 4.0);
		cNParentElement.setElement(5, 0, 3.0);
		cNParentElement.setElement(6, 0, 2.0);
		cNParentElement.setElement(7, 0, 2.0);
		
		cNSteelLayer.setElement(0, 0, 2.0);
		cNSteelLayer.setElement(1, 0, 3.0);
		cNSteelLayer.setElement(2, 0, 4.0);

	    cNParentElement.setElement(0, 1, 3.0);
		cNParentElement.setElement(1, 1, 3.0);
		cNParentElement.setElement(2, 1, 3.0);
		cNParentElement.setElement(3, 1, 4.0);
		cNParentElement.setElement(4, 1, 5.0);
		cNParentElement.setElement(5, 1, 5.0);
		cNParentElement.setElement(6, 1, 5.0);
		cNParentElement.setElement(7, 1, 4.0);
		
		cNSteelLayer.setElement(0, 1, 3.1);
		cNSteelLayer.setElement(1, 1, 4.0);
		cNSteelLayer.setElement(2, 1, 4.9);
 
	    d.setElement(0, 0, -0.5);
	    d.setElement(0, 1, 0.5);
	    d.setElement(0, 2, 0.5);
	        
	    dlSteelLayer.setElement(0, 0, -1.274596669241483);
	    dlSteelLayer.setElement(0, 1,  1.549193338482966);
	    dlSteelLayer.setElement(0, 2, -0.274596669241483);
	    
	    dlParentElement.setElement(0, 0, -1.0309475019311118119);
	    dlParentElement.setElement(0, 1, 1.3745966692414824159);
	    dlParentElement.setElement(0, 2, -0.34364916731037060397);
	    dlParentElement.setElement(0, 3, 0.20000000000000029205);
	    dlParentElement.setElement(0, 4, -0.13094750193111268808);
	    dlParentElement.setElement(0, 5, 0.1745966692414835841);
	    dlParentElement.setElement(0, 6, -0.043649167310370896025);
	    dlParentElement.setElement(0, 7, -0.20000000000000029205);

	    dlParentElement.setElement(1, 0, -1.0309475019311118119);
	    dlParentElement.setElement(1, 1, -0.20000000000000029205);
	    dlParentElement.setElement(1, 2, -0.043649167310370896025);
	    dlParentElement.setElement(1, 3, 0.1745966692414835841);
	    dlParentElement.setElement(1, 4, -0.13094750193111268808);
	    dlParentElement.setElement(1, 5, 0.20000000000000029205);
	    dlParentElement.setElement(1, 6, -0.34364916731037060397);
	    dlParentElement.setElement(1, 7, 1.3745966692414824159);
	    
	    cosDir.setElement(0, 0.74329414624716631587);
	    cosDir.setElement(1, 0.668964731622449684283);
    }

    /**
     * Class under test for IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c).
     */
    public void testgetlayerJacobianTransformation() {
    	
    	double j = analysisModel.getlayerJacobianTransformation(dlSteelLayer, cNSteelLayer);
        
        assertEquals(j, 0.7432941462471665, 0.0000000000000001);
    }
    
//    /**
//     * Class under test for getSteelInternalVariablesOperator(IMatrix d, IMatrix cN, IVector cosDir).
//     */
//	public void testgetSteelInternalVariablesOperator() {
//    	
//		IMatrix bs = analysisModel.getSteelInternalVariablesOperator(dlParentElement, cNParentElement, cosDir);
//
//		IMatrix valor = new IMatrix(1, 2 * cNParentElement.getNumRow());
//
//		valor.setElement(0, 0, -1.0822100849000621230022);
//		valor.setElement(0, 1, 0.65999815980192384147483);
//		valor.setElement(0, 2, -0.21156542424845547535759);
//		valor.setElement(0, 3, 0.19731326094880415344994);
//		valor.setElement(0, 4, -0.13745870368459342947793);
//		valor.setElement(0, 5, 0.1959097620118695287013);
//		valor.setElement(0, 6, -0.19499083861309637547091);
//		valor.setElement(0, 7, 0.5730038686836098797088);
//
//		valor.setElement(0, 8, -1.2276604899940874007707);
//		valor.setElement(0, 9, 0.93222689526710677742714);
//		valor.setElement(0, 10, -0.27496601968495375784553);
//		valor.setElement(0, 11, 0.22679325029120237700601);
//		valor.setElement(0, 12, -0.1559333274324122405078);
//		valor.setElement(0, 13, 0.21927944463238678113306);
//		valor.setElement(0, 14, -0.18623191945721278924935);
//		valor.setElement(0, 15, 0.4664921663779702528369);
//
//		for (int i = 0; i < valor.getNumRow(); i++) {
//			for (int j = 0; j < valor.getNumCol(); j++) {
//				assertEquals(valor.getElement(i, j), bs.getElement(i, j), 0.00000000000001);
//			}
//
//		}
//    }
    
    /**
     * Class under test for getBondInternalVariablesOperator(IMatrix d, IMatrix cN).
     */
    public void testgetBondInternalVariablesOperator() {
    	
		IMatrix bB = analysisModel.getBondInternalVariablesOperator(dlSteelLayer, cNSteelLayer);
		IMatrix valor = new IMatrix(1, 3);
		valor.setElement(0, 0, -0.94740024307333);
		valor.setElement(0, 1, 1.15150633989949);
		valor.setElement(0, 2, -0.20410609682616);

		for (int i = 0; i < valor.getNumCol(); i++) {

			assertEquals(valor.getElement(0, i), bB.getElement(0, i), 0.00000000000001);

		}
    }
}
