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

import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.integration.BemRegularIntegrator;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**  A class defining a BEM problem driver for a problem using the self-regular approach.
 * @author Filipe Emanuel
 * @since July 2012 */
public class SelfRegularBem extends BemProblemDriver {

	/** */
	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	public String getLabel() {
		return this.getClass().getSimpleName();
	}
	
	/** {@inheritDoc} */
	public void getFirstBIESecondKernelSingularCoefficients(BemElement be, BemNode cp, HashMap<String, IMatrix> coefficients) {
		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put(BemElement.FIRST_BIE_SECOND_KERNEL, new int[] {this.getFirstBieSecondFundSol(), BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put(BemElement.SR_FIRST_BIE_SECOND_KERNEL, new int[] {this.getFirstBieSecondFundSol(), BemRegularIntegrator.KERNEL});
		BemRegularIntegrator.integrate(coefficients, integrations, be, cp, 12, getFundamentalSolution());
	}
	
	/** {@inheritDoc} */
	public void getFirstBIEAdditionalCoefficients(BemElement be, BemNode cp, HashMap<String, IMatrix> coefficients) {
		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put(BemElement.FIRST_BIE_SECOND_KERNEL, new int[] {this.getFirstBieSecondFundSol(), BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put(BemElement.SR_FIRST_BIE_SECOND_KERNEL, new int[] {this.getFirstBieSecondFundSol(), BemRegularIntegrator.KERNEL});
		BemRegularIntegrator.integrate(coefficients, integrations, be, cp, 12, getFundamentalSolution());
	}
	

}
