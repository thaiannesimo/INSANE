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

package br.ufmg.dees.insane.assembler.bemDiagonalEvaluation;

import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.fundamentalSolution.ReissnerMindlinPlate;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.integration.BemIntegrationCriteria;
import br.ufmg.dees.insane.model.bemModel.integration.BemRegularIntegrator;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A auxiliary class to assemble the diagonal terms of the first BIE using the indirect formulation.
 * @author Adimar Maia.
 * @since August 2012. */
public class IndirectCPVDiagonalTermsPlates extends IndirectCPVDiagonalTerms {

	@Override
	public String contributionForBoundaryDiagonalTermsDueToProblem(BemNode ccp, BemElement bemElement, HashMap<String, IMatrix> coefficients, ArrayList<BemElement> nbnElements) {

			BemProblemDriver pd = (BemProblemDriver) bemElement.getProblemDriver();

			FundamentalSolution fs = pd.getFundamentalSolution();
			boolean singular = bemElement.containNode(ccp);

			int io0 = pd.getIntegrationCriteria().getNumberOfGaussPoints(bemElement, ccp, BemIntegrationCriteria.ELASTICITY_KERNELS, BemIntegrationCriteria.SINGULARITY_O1);
			HashMap<String, int[]> integrations = new HashMap<String, int[]>();
			
			integrations.put("TD", new int[] {ReissnerMindlinPlate.T_D, BemRegularIntegrator.SHAPE_KERNEL});			
			if (singular) { integrations.put(BemElement.FIRST_BIE_SECOND_KERNEL, new int[] {pd.getFirstBieSecondFundSol(), BemRegularIntegrator.SHAPE_KERNEL}); }

			BemRegularIntegrator.integrate(coefficients, integrations, bemElement, ccp, io0, fs);

			if (singular) {
				cancelStronglySingularContribution(bemElement, ccp, coefficients, BemElement.FIRST_BIE_SECOND_KERNEL);
				cancelStronglySingularContribution(bemElement, ccp, coefficients, "TD");
				}
			

			IMatrix mTDij = coefficients.get("TD");

			diagPlateTransformation(mTDij, ccp, bemElement, nbnElements);
			
			return "TD";

	}

	/** Transforms each sub matrix considering the collocation point normal.
	 * @param mTij A IMatrix.
	 * @param ccp A BemNode.
	 * @param bemElement A BemElement.
	 * @param nbnElements A ArrayList with BemElement. */
	private void diagPlateTransformation(IMatrix mTij, BemNode ccp, BemElement bemElement, ArrayList<BemElement> nbnElements) {

		int iDoF = bemElement.getAnalysisModel().getDOFLabels().getSize();

		IVector vNormal = new IVector(2);

		vNormal.add(nbnElements.get(0).getNodeNormal(ccp));

		double n1 = vNormal.getElement(0);
		double n2 = vNormal.getElement(1);

		vNormal.scale(1.0 / vNormal.norm());

		for (int i = 0; i < bemElement.getIncidence().size(); i++) {

			IMatrix target = new IMatrix(iDoF, iDoF);

			mTij.copySubMatrix(0, iDoF * i, iDoF, iDoF, 0, 0, target);

			// Computation of local system into global system
			double a1 = +target.getMatrix()[0][0] * n1 + target.getMatrix()[0][1] * n2;
			double a2 = -target.getMatrix()[0][0] * n2 + target.getMatrix()[0][1] * n1;

			double a3 = +target.getMatrix()[1][0] * n1 + target.getMatrix()[1][1] * n2;
			double a4 = -target.getMatrix()[1][0] * n2 + target.getMatrix()[1][1] * n1;

			double a5 = +target.getMatrix()[2][0] * n1 + target.getMatrix()[2][1] * n2;
			double a6 = -target.getMatrix()[2][0] * n2 + target.getMatrix()[2][1] * n1;

			target.getMatrix()[0][0] = a1;
			target.getMatrix()[0][1] = a2;
			target.getMatrix()[1][0] = a3;
			target.getMatrix()[1][1] = a4;
			target.getMatrix()[2][0] = a5;
			target.getMatrix()[2][1] = a6;

			setMatrix(mTij, target, 0, iDoF * i);
		}

	}

	/** Sets a matrix inside other matrix starting by the given position. (Change this method to IMatrix class!).
	 * @param n A IMatrix.
	 * @param m A IMatrix.
	 * @param row A int.
	 * @param col A int. */
	private void setMatrix(IMatrix n, IMatrix m, int row, int col) {
		int a = 0;
		int b = 0;
		for (int i = row; i < row + m.getNumRow(); i++) {
			b = 0;
			for (int j = col; j < col + m.getNumCol(); j++) {
				n.getMatrix()[i][j] = m.getElement(a, b);
				b++;
			}
			a++;
		}
	}


}
