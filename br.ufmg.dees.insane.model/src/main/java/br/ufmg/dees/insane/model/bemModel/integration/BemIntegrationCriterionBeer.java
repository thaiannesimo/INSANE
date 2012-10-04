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

		IMatrix mIntegCriterion0 = new IMatrix(8, BemIntegrationCriteria.TOTAL_ORDERS + 1);

		mIntegCriterion0.getMatrix()[0][0] = 2;
		mIntegCriterion0.getMatrix()[1][0] = 3;
		mIntegCriterion0.getMatrix()[2][0] = 4;
		mIntegCriterion0.getMatrix()[3][0] = 5;
		mIntegCriterion0.getMatrix()[4][0] = 6;		
		mIntegCriterion0.getMatrix()[5][0] = 7;
		mIntegCriterion0.getMatrix()[6][0] = 8;
		mIntegCriterion0.getMatrix()[7][0] = 12;
		
		mIntegCriterion0.getMatrix()[0][BemIntegrationCriteria.SINGULARITY_O1] = 1.6382;
		mIntegCriterion0.getMatrix()[1][BemIntegrationCriteria.SINGULARITY_O1] = 0.6461;
		mIntegCriterion0.getMatrix()[2][BemIntegrationCriteria.SINGULARITY_O1] = 0.3550;
		mIntegCriterion0.getMatrix()[3][BemIntegrationCriteria.SINGULARITY_O1] = 0.2230;
		mIntegCriterion0.getMatrix()[4][BemIntegrationCriteria.SINGULARITY_O1] = 0.1490;		
		mIntegCriterion0.getMatrix()[5][BemIntegrationCriteria.SINGULARITY_O1] = 0.1021;
		mIntegCriterion0.getMatrix()[6][BemIntegrationCriteria.SINGULARITY_O1] = 0.0698;
		mIntegCriterion0.getMatrix()[7][BemIntegrationCriteria.SINGULARITY_O1] = 0.0;
		
		mIntegCriterion0.getMatrix()[0][BemIntegrationCriteria.SINGULARITY_O2] = 2.6230;
		mIntegCriterion0.getMatrix()[1][BemIntegrationCriteria.SINGULARITY_O2] = 1.0276;
		mIntegCriterion0.getMatrix()[2][BemIntegrationCriteria.SINGULARITY_O2] = 0.5779;
		mIntegCriterion0.getMatrix()[3][BemIntegrationCriteria.SINGULARITY_O2] = 0.3783;
		mIntegCriterion0.getMatrix()[4][BemIntegrationCriteria.SINGULARITY_O2] = 0.2679;		
		mIntegCriterion0.getMatrix()[5][BemIntegrationCriteria.SINGULARITY_O2] = 0.1986;
		mIntegCriterion0.getMatrix()[6][BemIntegrationCriteria.SINGULARITY_O2] = 0.1512;
		mIntegCriterion0.getMatrix()[7][BemIntegrationCriteria.SINGULARITY_O2] = 0.0;
		
		mIntegCriterion0.getMatrix()[0][BemIntegrationCriteria.SINGULARITY_O3] = 3.5627;
		mIntegCriterion0.getMatrix()[1][BemIntegrationCriteria.SINGULARITY_O3] = 1.3857;
		mIntegCriterion0.getMatrix()[2][BemIntegrationCriteria.SINGULARITY_O3] = 0.7846;
		mIntegCriterion0.getMatrix()[3][BemIntegrationCriteria.SINGULARITY_O3] = 0.5212;
		mIntegCriterion0.getMatrix()[4][BemIntegrationCriteria.SINGULARITY_O3] = 0.3767;		
		mIntegCriterion0.getMatrix()[5][BemIntegrationCriteria.SINGULARITY_O3] = 0.2864;
		mIntegCriterion0.getMatrix()[6][BemIntegrationCriteria.SINGULARITY_O3] = 0.2249;
		mIntegCriterion0.getMatrix()[7][BemIntegrationCriteria.SINGULARITY_O3] = 0.0;
		
		arrayCriterion.add(BemIntegrationCriteria.ELASTICITY_KERNELS, mIntegCriterion0);

		setIntegCriterion(arrayCriterion);

	}

	/** {@inheritDoc} */
	public int getNumberOfGaussPoints(BemElement be, BemNode cp, int kernelType, int singularityOrder) {
		
		if (be.getShape().getNumberOfNaturalCoords() == 0) { return 1; }

		double dR = be.getMinDistance(cp);
		
		if (dR == 0) {
			//System.out.print(" 12");
			return 12;
			
		} else {
			//System.out.print(" 3");
			return 3;			

		}
		
//		IVector dL = be.getElementLength();
//		
//		double mindRdL = dR / dL.getElement(0);
//		
//		for (int i = 0; i < dL.getSize(); i++) {
//			if (mindRdL > dR / dL.getElement(i)) {
//				mindRdL = dR / dL.getElement(i);
//			}
//		}
//
//		IMatrix m = getIntegCriterion().get(kernelType);		
//
//		for (int i = 0; i < m.getNumRow(); i++) {
//			if (m.getElement(i, singularityOrder) <= mindRdL) {
//				System.out.print("  " + m.getElement(i, 0));
//				return (int) m.getElement(i, 0);
//			}
//		}
//		
//		return 10;
		
	}



}
