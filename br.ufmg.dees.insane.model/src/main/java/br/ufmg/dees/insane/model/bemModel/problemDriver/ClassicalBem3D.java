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
import br.ufmg.dees.insane.model.bemModel.integration.BemStronglySingularIntegrator;
import br.ufmg.dees.insane.model.bemModel.integration.BemWeaklySingularIntegrator;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**  A class defining a BEM problem driver for a 3D problem formulated using the Classical approach.
 * @author Filipe Emanuel
 * @since July 2012 */
public class ClassicalBem3D extends BemProblemDriver3D implements ClassicalBem {

	/** */
	private static final long serialVersionUID = 1L;
	
	/** {@inheritDoc} */
	public String getLabel() {
		return "ClassicalBem3D";
	}

	/** {@inheritDoc} */
	public void getFirstBIECoefficients(BemBoundaryElement be, BemNode cp, HashMap<String, IMatrix> coefficients) {

		FundamentalSolution fs = getFundamentalSolution();
		boolean singular = be.containNode(cp);	

		if (singular) {
			coefficients.put(BemBoundaryElement.FIRST_BIE_SECOND_KERNEL, BemStronglySingularIntegrator.integrateShapeFundSol2D(this.getFirstBieSecondFundSol(), be, cp, fs));
			coefficients.put(BemBoundaryElement.FIRST_BIE_FIRST_KERNEL, BemWeaklySingularIntegrator.integrateShapeFundSol2D(this.getFirstBieFirstFundSol(), be, cp, fs));				
		} else {			
			int io0 = getIntegrationCriteria().getNumberOfGaussPoints(be, cp, BemIntegrationCriteria.ELASTICITY_KERNELS, BemIntegrationCriteria.SINGULARITY_O1);			
			HashMap<String, int[]> integrations = new HashMap<String, int[]>();
			integrations.put(BemBoundaryElement.FIRST_BIE_SECOND_KERNEL, new int[] {this.getFirstBieSecondFundSol(), BemRegularIntegrator.SHAPE_KERNEL});
			integrations.put(BemBoundaryElement.FIRST_BIE_FIRST_KERNEL, new int[] {this.getFirstBieFirstFundSol(), BemRegularIntegrator.SHAPE_KERNEL});
			BemRegularIntegrator.initMatrices(coefficients, integrations, be, fs);			
			BemRegularIntegrator.integrate2D(coefficients, integrations, be, cp, io0, fs);
		}
		
	}
	
}
