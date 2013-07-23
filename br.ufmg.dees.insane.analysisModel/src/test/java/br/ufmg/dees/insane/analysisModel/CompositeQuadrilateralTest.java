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
 * Test class for ContactPlaneTest.
 * 
 * @author Saulo Silvestre de Castro
 * @since Agosto 2012
 */
public class CompositeQuadrilateralTest extends TestCase {

	private CompositeReinforcedConcrete analysisModel;
	private IVector nL;
	private IMatrix cNparent;
	private IMatrix cNlayer;
	private IMatrix dLayer;
	private IMatrix dParent;
	private IVector cosDir;

	/** {@inheritDoc} */
	@Override
	protected void setUp() throws Exception {
		analysisModel = new CompositeReinforcedConcrete();

		cNparent = new IMatrix(8, 2);
		cNparent.setZero();
		
		cNlayer = new IMatrix(3, 2);
		cNlayer.setZero();

		dParent = new IMatrix(2, 8);
		dParent.setZero();
		dLayer = new IMatrix(1, 3);
		dLayer.setZero();
		cosDir = new IVector(2);
			
		// Coordenadas locais do elemento pai
		cNparent.setElement(0, 0, 2);
		cNparent.setElement(1, 0, 3);
		cNparent.setElement(2, 0, 4);
		cNparent.setElement(3, 0, 4);
		cNparent.setElement(4, 0, 4);
		cNparent.setElement(5, 0, 3);
		cNparent.setElement(6, 0, 2);
		cNparent.setElement(7, 0, 2);
		
		cNparent.setElement(0, 1, 3);
		cNparent.setElement(1, 1, 3);
		cNparent.setElement(2, 1, 3);
		cNparent.setElement(3, 1, 4);
		cNparent.setElement(4, 1, 5);
		cNparent.setElement(5, 1, 5);
		cNparent.setElement(6, 1, 5);
		cNparent.setElement(7, 1, 4);

		// Coordenadas do layer
		cNlayer.setElement(0, 0, 2);
		cNlayer.setElement(1, 0, 3);
		cNlayer.setElement(2, 0, 4);
		cNlayer.setElement(0, 1, 3.1);
		cNlayer.setElement(1, 1, 4);
		cNlayer.setElement(2, 1, 4.9);

		// derivadas globais do elemento pai

		dParent.setElement(0, 0, 0.36151408403724474397);
		dParent.setElement(0, 1, -1.3145966692255730976);
		dParent.setElement(0, 2, 0.95308258518832835364);
		dParent.setElement(0, 3, 0.25700000000441639033);
		dParent.setElement(0, 4, 0.064514084042255256034);
		dParent.setElement(0, 5, -0.2345966692444269024);
		dParent.setElement(0, 6, 0.17008258520217164636);
		dParent.setElement(0, 7, -0.25700000000441639033);

		dParent.setElement(1, 0, -0.03491933384895245007);
		dParent.setElement(1, 1, -0.20000000000502200226);
		dParent.setElement(1, 2, -0.96221766845702554767);
		dParent.setElement(1, 3, 1.2371370023015730976);
		dParent.setElement(1, 4, -0.27491933384454754993);
		dParent.setElement(1, 5, 0.20000000000502200226);
		dParent.setElement(1, 6, -0.12221766847147445233);
		dParent.setElement(1, 7, 0.1571370023204269024);
				
		// derivadas globais do layer
		dLayer.setElement(0, 0, -1.274596669241483);
		dLayer.setElement(0, 1, 1.549193338482966);
		dLayer.setElement(0, 2, -0.274596669241483);
		
		nL = new IVector(8);
		nL.zero();

		cosDir.setElement(0, 0.74329414624716631587);
		cosDir.setElement(1, 0.668964731622449684283);

	}

	/**
	 * Class under test for getBs(IMatrix d, IMatrix cN, IVector cosDir).
	 */
	public void testGetBs() {


		IMatrix t = new IMatrix(1, 16);
		t.setZero();
		t.setElement(0, 0, 0.1823683334658494690092);
		t.setElement(0, 1, 0.1641315001192645221084);
		t.setElement(0, 2, -0.8257440161492225964782);
		t.setElement(0, 3, -0.743169614534300336815);
		t.setElement(0, 4, 0.04811418982154992305912);
		t.setElement(0, 5, 0.0433027708393949307529);
		t.setElement(0, 6, 0.75713994589824982217);
		t.setElement(0, 7, 0.6814259513084248399721);
		t.setElement(0, 8, -0.1010570808938328944215);
		t.setElement(0, 9, -0.090951372804449604979149);
		t.setElement(0, 10, -0.03016390565740723777182);
		t.setElement(0, 11, -0.0271475150916665139941);
		t.setElement(0, 12, 0.0331970627501904084326);
		t.setElement(0, 13, 0.02987735647517136758937);
		t.setElement(0, 14, -0.0638545292353768940166);
		t.setElement(0, 15, -0.0574690763118392046151);

		IMatrix bs = analysisModel.getBs(dParent, cNparent, cosDir);

		for (int i = 0; i < bs.getNumRow(); i++) {
			for (int j = 0; j < bs.getNumCol(); j++) {
				assertEquals(bs.getElement(i, j), t.getElement(i, j), 0.00000000001);
			}
		}
	}

	/**
	 * Class under test for getBondInternalVariablesOperator(IMatrix d, IMatrix cN).
	 *
	 */
	public void testgetBondInternalVariablesOperator() {
		
		IMatrix t = new IMatrix(1, 3);
		t.setElement(0, 0, -0.947400243073329937215);
		t.setElement(0, 1, 1.15150633989949355856);
		t.setElement(0, 2, -0.204106096826163621345);
		
		IMatrix bb = analysisModel.getBondInternalVariablesOperator(dLayer, cNlayer);
		
		for (int i = 0; i < bb.getNumRow(); i++) {
			for (int j = 0; j < bb.getNumCol(); j++) {
				assertEquals(bb.getElement(i, j), t.getElement(i, j), 0.00000000001);
			}
		}
	}
	
	/**
	 * Class under test for getLayerInternalVariablesOperator(IMatrix d, IMatrix cN, IMatrix dlayer, IMatrix cNLayer, IVector cosDir).
	 * 
	 */
	public void testGetLayerInternalVariablesOperator() {

		IMatrix t = new IMatrix(1, 19);
		t.setZero();

		t.setElement(0, 0, 0.1823683334658494690092);
		t.setElement(0, 1, 0.1641315001192645221084);
		t.setElement(0, 2, -0.8257440161492225964782);
		t.setElement(0, 3, -0.743169614534300336815);
		t.setElement(0, 4, 0.04811418982154992305912);
		t.setElement(0, 5, 0.0433027708393949307529);
		t.setElement(0, 6, 0.75713994589824982217);
		t.setElement(0, 7, 0.6814259513084248399721);
		t.setElement(0, 8, -0.1010570808938328944215);
		t.setElement(0, 9, -0.090951372804449604979149);
		t.setElement(0, 10, -0.03016390565740723777182);
		t.setElement(0, 11, -0.0271475150916665139941);
		t.setElement(0, 12, 0.0331970627501904084326);
		t.setElement(0, 13, 0.02987735647517136758937);
		t.setElement(0, 14, -0.0638545292353768940166);
		t.setElement(0, 15, -0.0574690763118392046151);
		t.setElement(0, 16, -0.947400243073329937215);
		t.setElement(0, 17, 1.15150633989949355856);
		t.setElement(0, 18, -0.204106096826163621345);

		IMatrix b = analysisModel.getLayerInternalVariablesOperator(dParent, cNparent, dLayer, cNlayer, cosDir);

		for (int i = 0; i < b.getNumRow(); i++) {
			for (int j = 0; j < b.getNumCol(); j++) {
				assertEquals(b.getElement(i, j), t.getElement(i, j), 0.00000000001);
			}
		}
	}
	
}

