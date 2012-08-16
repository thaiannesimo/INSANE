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
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.integration.BemIntegrationCriteria;
import br.ufmg.dees.insane.model.bemModel.integration.BemRegularIntegrator;
import br.ufmg.dees.insane.model.bemModel.integration.BemStronglySingularIntegrator;
import br.ufmg.dees.insane.model.bemModel.integration.BemWeaklySingularIntegrator;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**  An abstract BEM problem driver class for 2D problems.
 * @author Filipe Emanuel
 * @since July 2012 */
public abstract class BemProblemDriver2D extends BemProblemDriver {

	/** */
	private static final long serialVersionUID = 1L;	

	/** {@inheritDoc} */
	public void getSecondBIEBoundaryCoefficients(BemElement be, BemNode cp, HashMap<String, IMatrix> coefficients) {

		FundamentalSolution fs = getFundamentalSolution();

		int	io = getIntegrationCriteria().getNumberOfGaussPoints(be, cp, BemIntegrationCriteria.ELASTICITY_KERNELS, BemIntegrationCriteria.SINGULARITY_O1);
		
		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put(BemElement.SECOND_BIE_SECOND_KERNEL, new int[] {this.getSecondBieSecondFundSol(), BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put(BemElement.SECOND_BIE_FIRST_KERNEL, new int[] {this.getSecondBieFirstFundSol(), BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put(BemElement.SR_SECOND_BIE_SECOND_KERNEL, new int[] {this.getSecondBieSecondFundSol(), BemRegularIntegrator.KERNEL});
		integrations.put(BemElement.SR_COORDINATE_SECOND_BIE_SECOND_KERNEL, new int[] {this.getSecondBieSecondFundSol(), BemRegularIntegrator.COORDINATE_KERNEL});
		integrations.put(BemElement.SR_NORMAL_SECOND_BIE_FIRST_KERNEL, new int[] {this.getSecondBieFirstFundSol(), BemRegularIntegrator.NORMAL_KERNEL});

		BemRegularIntegrator.initMatrices(coefficients, integrations, be, fs);
		BemRegularIntegrator.integrate1D(coefficients, integrations, be, cp, io, fs);

	}
	
	/** {@inheritDoc} */
	public void getFirstBIEDomainCoefficients(BemElement dc, BemNode cp, HashMap<String, IMatrix> coefficients) {

		FundamentalSolution fs = getFundamentalSolution();
		boolean singular = dc.containNode(cp);		

		if (singular) { coefficients.put(BemElement.FIRST_BIE_THIRD_KERNEL, BemWeaklySingularIntegrator.integrateShapeFundSol2D(this.getFirstBieThirdFundSol(), dc, cp, fs));
		} else {
			int io = 10;
			HashMap<String, int[]> integrations = new HashMap<String, int[]>();
			integrations.put(BemElement.FIRST_BIE_THIRD_KERNEL, new int[] {this.getFirstBieThirdFundSol(), BemRegularIntegrator.SHAPE_KERNEL});				
			BemRegularIntegrator.initMatrices(coefficients, integrations, dc, fs);
			BemRegularIntegrator.integrate2D(coefficients, integrations, dc, cp, io, fs);		
		}			

	}

	/** {@inheritDoc} */
	public void getSecondBIEDomainCoefficients(BemElement dc, BemNode cp, HashMap<String, IMatrix> coefficients) {

		FundamentalSolution fs = getFundamentalSolution();
		boolean singular = dc.containNode(cp);

		if (singular) {	coefficients.put(BemElement.SECOND_BIE_THIRD_KERNEL, BemStronglySingularIntegrator.integrateShapeFundSol2D(this.getSecondBieThirdFundSol(), dc, cp, fs));
		} else {
			int io = 10;
			HashMap<String, int[]> integrations = new HashMap<String, int[]>();
			integrations.put(BemElement.SECOND_BIE_THIRD_KERNEL, new int[] {this.getSecondBieThirdFundSol(), BemRegularIntegrator.SHAPE_KERNEL});				
			BemRegularIntegrator.initMatrices(coefficients, integrations, dc, fs);
			BemRegularIntegrator.integrate2D(coefficients, integrations, dc, cp, io, fs);				
		}

	}

}