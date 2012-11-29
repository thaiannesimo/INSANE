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

import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A auxiliary class to assemble the diagonal terms of the first BIE using the self-regular formulation.
 * @author Filipe Emanuel
 * @since July 2012 */
public class SelfRegularDiagonalTerms extends DiagonalTerms {

	@Override
	public void contributionForBoundaryDiagonalTerms(BemModel model, IMatrix mCuu, IMatrix mCup, BemNode ccp, BemElement bemElement, HashMap<String, IMatrix> coefficients, ArrayList<BemElement> nbnElements) {		

		if (bemElement.containNode(ccp)) {
			((BemProblemDriver) bemElement.getProblemDriver()).getFirstBIESecondKernelSingularCoefficientsForSelfRegular(bemElement, ccp, coefficients);
		}

		((BemProblemDriver) bemElement.getProblemDriver()).getFirstBIESecondKernelAdditionalCoefficientsForSelfRegular(bemElement, ccp, coefficients);		
		IMatrix mTijSR = coefficients.get(BemElement.SR_FIRST_BIE_SECOND_KERNEL);
		int ccpDoF = ccp.getNumberOfDegreesOfFreedom();
		ArrayList<Integer> ccpEquations = ccp.getNodeValues(Node.EQUATIONS).getIntPointValue();

		for (int j = 0; j < ccpDoF; j++) {
			for (int k = 0; k < ccpDoF; k++) {

				double coefficient = mTijSR.getElement(k, j);
				if (model.hasInfiniteDomain()) { coefficient *= -1.0; }

				if (ccp.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {
					for (int t = 0; t < nbnElements.size(); t++) {
						int iNodeLocId = nbnElements.get(t).whichNode(ccp);
						ElementNode equivalentcen = nbnElements.get(t).getIncidence().get(iNodeLocId);
						ArrayList<Integer> equivalentcenExpEquations = equivalentcen.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();
						mCup.addElement(ccpEquations.get(k) - 1, equivalentcenExpEquations.get(j) - 1, coefficient / nbnElements.size());
					}
				} else {
					mCuu.addElement(ccpEquations.get(k) - 1, ccpEquations.get(j) - 1, -coefficient);
				}
			}
		}
	}

	@Override
	public void contributionForDiagonalTermsImplicitBoundaryNodes(BemModel model, IMatrix mAdisp, IMatrix mBdisp,
			BemNode ccp, BemNode nbn, BemElement bemElement, HashMap<String, IMatrix> coefficients, ArrayList<BemElement> nbnElements) {

		if (bemElement.containNode(ccp)) {
			((BemProblemDriver) bemElement.getProblemDriver()).getFirstBIESecondKernelSingularCoefficientsForSelfRegular(bemElement, ccp, coefficients);
		}
		((BemProblemDriver) bemElement.getProblemDriver()).getFirstBIESecondKernelAdditionalCoefficientsForSelfRegular(bemElement, ccp, coefficients);

		IMatrix mTijSR = coefficients.get(BemElement.SR_FIRST_BIE_SECOND_KERNEL);
		int ccpDoF = ccp.getNumberOfDegreesOfFreedom();
		ArrayList<Integer> ccpEquations = ccp.getNodeValues(Node.EQUATIONS).getIntPointValue();
		ArrayList<Integer> nbnEquations = nbn.getNodeValues(Node.EQUATIONS).getIntPointValue();

		for (int r = 0; r < ccpDoF; r++) {
			for (int k = 0; k < ccpDoF; k++) {

				double coefficient = mTijSR.getElement(k, r);
				if (model.hasInfiniteDomain()) { coefficient *= -1.0; }

				if (nbn.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
					for (int t = 0; t < nbnElements.size(); t++) {
						ElementNode nearestBoundaryElementNode = nbnElements.get(t).getIncidence().get(nbnElements.get(t).whichNode(nbn));
						ArrayList<Integer> nbenExpEquations = nearestBoundaryElementNode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();
						mBdisp.addElement(ccpEquations.get(k) - 1, nbenExpEquations.get(r) - 1, coefficient / nbnElements.size());
					}
				} else {
					mAdisp.addElement(ccpEquations.get(k) - 1, nbnEquations.get(r) - 1, -coefficient);

				}


			}
		}
	}

	@Override
	public void contributionForDiagonalTermsImplicitInternalNodes(BemModel model, IMatrix mAidisp, IMatrix mBidisp,
			BemNode ccp, BemNode nbn, BemElement bemElement, HashMap<String, IMatrix> coefficients, ArrayList<BemElement> nbnElements) {

		if (bemElement.containNode(ccp)) {
			((BemProblemDriver) bemElement.getProblemDriver()).getFirstBIESecondKernelSingularCoefficientsForSelfRegular(bemElement, ccp, coefficients);
		}

		int nElements = model.getNumberOfActiveBoundaryElements();

		((BemProblemDriver) bemElement.getProblemDriver()).getFirstBIESecondKernelAdditionalCoefficientsForSelfRegular(bemElement, ccp, coefficients);		
		IMatrix mTijSR = coefficients.get(BemElement.SR_FIRST_BIE_SECOND_KERNEL);
		int ccpDoF = ccp.getNumberOfDegreesOfFreedom();
		ArrayList<Integer> ccpEquations = ccp.getNodeValues(Node.EQUATIONS).getIntPointValue();
		ArrayList<Integer> nbnEquations = nbn.getNodeValues(Node.EQUATIONS).getIntPointValue();

		for (int r = 0; r < ccpDoF; r++) {

			if (nbn.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {

				for (int t = 0; t < nbnElements.size(); t++) {

					ElementNode nearestBoundaryElementNode = nbnElements.get(t).getIncidence().get(nbnElements.get(t).whichNode(nbn));
					ArrayList<Integer> nbenExpEquations = nearestBoundaryElementNode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

					for (int k = 0; k < ccpDoF; k++) {
						double coefficient = mTijSR.getElement(k, r);

						if (model.hasInfiniteDomain()) { coefficient *= -1.0; }

						IMatrix mAux = new IMatrix(ccpDoF, ccpDoF);
						mAux.setIdentity();
						mAux.scale(1.0 / nElements);
						coefficient = coefficient + mAux.getElement(k, r);
						mBidisp.addElement(ccpEquations.get(k) - 1, nbenExpEquations.get(r) - 1, coefficient / nbnElements.size());							

					}
				}

			} else {


				for (int k = 0; k < ccpDoF; k++) {
					double coefficient = mTijSR.getElement(k, r);

					if (model.hasInfiniteDomain()) { coefficient *= -1.0; }

					IMatrix mAux = new IMatrix(ccpDoF, ccpDoF);
					mAux.setIdentity();
					mAux.scale(1.0 / nElements);
					coefficient = coefficient + mAux.getElement(k, r);											
					mAidisp.addElement(ccpEquations.get(k) - 1, nbnEquations.get(r) - 1, coefficient);

				}

			}

		}
	}

	@Override
	public void contributionForInternalDisplacements(BemModel model, IVector vInternalDisplacements, BemNode ccp,
			BemElement bemElement, BemNode nearestBoundaryNode, HashMap<String, IMatrix> coefficients,
			ArrayList<BemElement> nbnElements) {

		if (bemElement.containNode(ccp)) {
			((BemProblemDriver) bemElement.getProblemDriver()).getFirstBIESecondKernelSingularCoefficientsForSelfRegular(bemElement, ccp, coefficients);
		}

		((BemProblemDriver) bemElement.getProblemDriver()).getFirstBIESecondKernelAdditionalCoefficientsForSelfRegular(bemElement, ccp, coefficients);
		IMatrix mTijSR = coefficients.get(BemElement.SR_FIRST_BIE_SECOND_KERNEL);
		int ccpDoF = ccp.getNumberOfDegreesOfFreedom();

		for (int i = 0; i < ccpDoF; i++) {
			// EVALUATION OF + Uk(P) TikSR(p,Q) INTEGRAL TERM
			for (int k = 0; k < ccpDoF; k++) {
				double dTikSR = mTijSR.getElement(i, k);

				if (model.hasInfiniteDomain()) { dTikSR *= -1.0; }

				double duPk = nearestBoundaryNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k);
				vInternalDisplacements.addElement(i, duPk * dTikSR);
			}
		}

	}

	@Override
	public void contributionForInternalDisplacementsFreeTerm(IVector vInternalDisplacements, BemNode nearestBoundaryNode) {
		for (int i = 0; i < nearestBoundaryNode.getNumberOfDegreesOfFreedom(); i++) {
			vInternalDisplacements.addElement(i, nearestBoundaryNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
		}
	}

}
