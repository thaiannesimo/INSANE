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

package br.ufmg.dees.insane.model.bemModel.problemDriver;

import java.util.HashMap;

import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.model.bemModel.element.BemBoundaryElement;
import br.ufmg.dees.insane.model.bemModel.integration.BemIntegrationCriteria;
import br.ufmg.dees.insane.model.bemModel.integration.BemRegularIntegrator;
import br.ufmg.dees.insane.model.bemModel.integration.BemWeaklySingularIntegrator;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**  A class defining a BEM problem driver for a 3D problem formulated using the rigid body motion solution approach.
 * @author Filipe Emanuel
 * @since July 2012 */
public class RigidBodyMotionConsiderationBem3D extends BemProblemDriver3D implements RigidBodyMotionConsiderationBem {

	/** */
	private static final long serialVersionUID = 1L;
	
	/** {@inheritDoc} */
	public String getLabel() {
		return "RigidBodyMotionConsiderationBem3D";
	}

	/** {@inheritDoc} */
	public void getFirstBIECoefficients(BemBoundaryElement be, BemNode cp, HashMap<String, IMatrix> coefficients) {

		FundamentalSolution fs = getFundamentalSolution();
		boolean singular = be.containNode(cp);

		int io0 = getIntegrationCriteria().getNumberOfGaussPoints(be, cp, BemIntegrationCriteria.ELASTICITY_KERNELS, BemIntegrationCriteria.SINGULARITY_O1);			
		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put(BemBoundaryElement.FIRST_BIE_SECOND_KERNEL, new int[] {this.getFirstBieSecondFundSol(), BemRegularIntegrator.SHAPE_KERNEL});

		if (singular) {
			coefficients.put(BemBoundaryElement.FIRST_BIE_FIRST_KERNEL, BemWeaklySingularIntegrator.integrateShapeFundSol2D(this.getFirstBieFirstFundSol(), be, cp, fs));
			BemRegularIntegrator.initMatrices(coefficients, integrations, be, fs);
			BemRegularIntegrator.integrate2D(coefficients, integrations, be, cp, io0, fs);
			cancelStronglySingularContribution(be, cp, coefficients, BemBoundaryElement.FIRST_BIE_SECOND_KERNEL);
		} else {			
			integrations.put(BemBoundaryElement.FIRST_BIE_FIRST_KERNEL, new int[] {this.getFirstBieFirstFundSol(), BemRegularIntegrator.SHAPE_KERNEL});
			BemRegularIntegrator.initMatrices(coefficients, integrations, be, fs);
			BemRegularIntegrator.integrate2D(coefficients, integrations, be, cp, io0, fs);
		}

	}
	
	/** Cancels the coefficients regularly integrated for the singular point (used when considering rigid body motion during the matrix system formulation). 
	 * @param cp The current collocation node.
	 * @param be The boundary element to be integrated.
	 * @param coefficients A matrix to hold the coefficients with the collocation point at cp.
	 * @param key A string to identified which matrix in the map.*/
	private void cancelStronglySingularContribution(BemBoundaryElement be, BemNode cp, HashMap<String, IMatrix> coefficients, String key) {
		int iNodeLocId = be.whichNode(cp);
		for (int j = 0; j < cp.getNumberOfDegreesOfFreedom(); j++) {
			for (int k = 0; k < cp.getNumberOfDegreesOfFreedom(); k++) {						
				coefficients.get(key).setElement(j, cp.getNumberOfDegreesOfFreedom() * iNodeLocId + k, 0.0);						
			}
		}

	}
	
}