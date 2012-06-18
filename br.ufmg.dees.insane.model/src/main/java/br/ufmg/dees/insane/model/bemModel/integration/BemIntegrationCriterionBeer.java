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

package br.ufmg.dees.insane.model.bemModel.integration;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** A class defining the Beer BEM integration criterion.
 * @author Filipe Emanuel
 * @since June 2012
 */
public class BemIntegrationCriterionBeer extends BemIntegrationCriteria {
	
	/** Integration criterion constructor. */
	public BemIntegrationCriterionBeer() {
		
		ArrayList<IMatrix> arrayCriterion = new ArrayList<IMatrix>();
		
		IMatrix mIntegCriterion0 = new IMatrix(7, 2);
		
		mIntegCriterion0.getMatrix()[0][0] = 1.6382;
		mIntegCriterion0.getMatrix()[1][0] = 0.6461;
		mIntegCriterion0.getMatrix()[2][0] = 0.3550;
		mIntegCriterion0.getMatrix()[3][0] = 0.2230;
		mIntegCriterion0.getMatrix()[4][0] = 0.1490;		
		mIntegCriterion0.getMatrix()[5][0] = 0.1021;
		mIntegCriterion0.getMatrix()[6][0] = 0.0698;
		
		mIntegCriterion0.getMatrix()[0][1] = 2;
		mIntegCriterion0.getMatrix()[1][1] = 3;
		mIntegCriterion0.getMatrix()[2][1] = 4;
		mIntegCriterion0.getMatrix()[3][1] = 5;
		mIntegCriterion0.getMatrix()[4][1] = 6;		
		mIntegCriterion0.getMatrix()[5][1] = 7;
		mIntegCriterion0.getMatrix()[6][1] = 8;
		
		arrayCriterion.add(0, mIntegCriterion0);
		
		setIntegCriterion(arrayCriterion);
		
	}
	
	/** {@inheritDoc} */
	public int getNumberOfGaussPoints(BemElement be, BemNode cp, int singularityOrder) {
		// TODO Auto-generated method stub
		return 0;
	}



}
