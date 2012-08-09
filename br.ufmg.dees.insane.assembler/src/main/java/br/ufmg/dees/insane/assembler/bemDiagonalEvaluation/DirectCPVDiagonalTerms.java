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

import br.ufmg.dees.insane.fundamentalSolution.Kelvin2D;
import br.ufmg.dees.insane.fundamentalSolution.Potential2D;
import br.ufmg.dees.insane.model.bemModel.element.BemBoundaryElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A auxiliary class to assemble the diagonal terms of the first BIE using the classical formulation.
 * @author Filipe Emanuel
 * @since July 2012 */
public class DirectCPVDiagonalTerms extends DiagonalTerms {

	/** {@inheritDoc} */
	public void contributionForBoundaryDiagonalClassicalFreeTerm(IMatrix mCuu, IMatrix mCup, BemNode ccp, ArrayList<BemBoundaryElement> nbnElements) {

		IMatrix mCij = this.getFreeTermCij(ccp, nbnElements);
		int ccpDoF = ccp.getNumberOfDegreesOfFreedom();
		ArrayList<Integer> ccpEquations = ccp.getNodeValues(Node.EQUATIONS).getIntPointValue();

		for (int j = 0; j < ccpDoF; j++) {
			for (int k = 0; k < ccpDoF; k++) {

				double coefficient = mCij.getElement(k, j);

				if (ccp.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {
					// The following code needs checking and/or testing. Will be tested for problems with prescribed boundary state variable different from zero.
					coefficient = coefficient / nbnElements.size();
					for (int t = 0; t < nbnElements.size(); t++) {
						int iNodeLocId = nbnElements.get(t).whichNode(ccp);
						ElementNode equivalentcen = nbnElements.get(t).getIncidence().get(iNodeLocId);
						ArrayList<Integer> equivalentcenExpEquations = equivalentcen.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();
						mCup.addElement(ccpEquations.get(k) - 1, equivalentcenExpEquations.get(j) - 1, coefficient);
					}

				} else {
					mCuu.addElement(ccpEquations.get(k) - 1, ccpEquations.get(j) - 1, coefficient);
				}
			}
		}		
	}

	/** {@inheritDoc} */
	public void contributionForBoundaryDiagonalClassicalFreeTermImplicit(IMatrix mAdisp, IMatrix mBdisp, BemNode ccp, ArrayList<BemBoundaryElement> nbnElements) {
		if (!ccp.isInternal()) {			
			contributionForBoundaryDiagonalClassicalFreeTerm(mAdisp, mBdisp, ccp, nbnElements);			
		}
	}


	/** Evaluates the free term Cij for the given node considering the elements which share it.
	 * @param ccp temp
	 * @param nbnElements temp.
	 * @return The Cij free term. */
	private IMatrix getFreeTermCij(BemNode ccp, ArrayList<BemBoundaryElement> nbnElements) {

		if (((BemProblemDriver) nbnElements.get(0).getProblemDriver()).getFundamentalSolution() instanceof Potential2D) {			

			IMatrix mJumpTerm = new IMatrix(1, 1);

			double nElements = nbnElements.size();

			if (nElements == 1) {

				mJumpTerm.setElement(0, 0, 0.5);

			} else {

				boundaryElementsCounterClockwiseOrdering(ccp, nbnElements);

				IVector vNormal1 = nbnElements.get(0).getNodeNormal(ccp);
				IVector vNormal2 = nbnElements.get(1).getNodeNormal(ccp);

				double dTheta1 = Math.atan2(vNormal1.getElement(1), vNormal1.getElement(0));
				double dTheta2 = Math.atan2(vNormal2.getElement(1), vNormal2.getElement(0));
				double dTheta = dTheta2 - dTheta1;

				if ((Math.abs(dTheta) - Math.PI) > 1.0E-6) {
					if (dTheta >= 0.0) {
						dTheta = dTheta - 2.0 * Math.PI;
					} else {
						dTheta = dTheta + 2.0 * Math.PI;
					}
				}

				mJumpTerm.setElement(0, 0, (Math.PI - dTheta) / (2.0 * Math.PI));

			}

			return (mJumpTerm);
		}

		//---------------------------------------------------------------------------------

		if (((BemProblemDriver) nbnElements.get(0).getProblemDriver()).getFundamentalSolution() instanceof Kelvin2D) {

			Kelvin2D fs = ((Kelvin2D) ((BemProblemDriver) nbnElements.get(0).getProblemDriver()).getFundamentalSolution());
			IMatrix mJumpTerm = new IMatrix(2, 2);

			double nElements = nbnElements.size();

			if (nElements == 1) {

				mJumpTerm.setElement(0, 0, 0.5);
				mJumpTerm.setElement(0, 1, 0.0);
				mJumpTerm.setElement(1, 0, 0.0);
				mJumpTerm.setElement(1, 1, 0.5);

			} else {

				boundaryElementsCounterClockwiseOrdering(ccp, nbnElements);

				IVector vNormal1 = nbnElements.get(0).getNodeNormal(ccp);
				IVector vNormal2 = nbnElements.get(1).getNodeNormal(ccp);

				double dTheta1 = Math.atan2(vNormal1.getElement(1), vNormal1.getElement(0));
				double dTheta2 = Math.atan2(vNormal2.getElement(1), vNormal2.getElement(0));
				double dTheta = dTheta2 - dTheta1;

				if ((Math.abs(dTheta) - Math.PI) > 1.0E-6) {
					if (dTheta >= 0.0) {
						dTheta = dTheta - 2.0 * Math.PI;
					} else {
						dTheta = dTheta + 2.0 * Math.PI;
					}
				}

				// (* OBS. Considering the altered Nu (Poisson's coefficient) to evaluate the Cij taking in account Plane Stress. *)
				double dNu	= fs.getPoissonCoefficient(nbnElements.get(0).getDegenerations().listIterator().next().getMaterial().getMaterialValues());
				double aux = -1.0 / (8.0 * Math.PI * (1.0 - dNu));				

				mJumpTerm.setElement(0, 0, 1.0 + aux * (4.0 * (1.0 - dNu) * (Math.PI + dTheta) + Math.sin(2.0 * dTheta1) - Math.sin(2.0 * dTheta2)));
				mJumpTerm.setElement(0, 1, aux * (-Math.cos(2.0 * dTheta1) + Math.cos(2.0 * dTheta2)));
				mJumpTerm.setElement(1, 0, mJumpTerm.getElement(0, 1));
				mJumpTerm.setElement(1, 1, 1.0 + aux * (4.0 * (1.0 - dNu) * (Math.PI + dTheta) - Math.sin(2.0 * dTheta1) + Math.sin(2.0 * dTheta2)));

			}

			return mJumpTerm;

		}

		//---------------------------------------------------------------------------------

		throw new UnsupportedOperationException("Operation not supported");

	}

	/** Evaluates the free term Cij for the given node considering the elements which share it.
	 * @param ccp temp
	 * @param nbnElements temp. */	
	private void boundaryElementsCounterClockwiseOrdering(BemNode ccp, ArrayList<BemBoundaryElement> nbnElements) {

		if (nbnElements.size() <= 2) {

			int[] localNumbers = new int[nbnElements.size()];

			for (int k = 0; k < nbnElements.size(); ++k) {	
				localNumbers[k] = nbnElements.get(0).whichNode(ccp);
			}

			if (localNumbers[0] != 1) {
				ArrayList<BemBoundaryElement> dummy = new ArrayList<BemBoundaryElement>(); 
				dummy.add(0, nbnElements.get(1));
				dummy.add(1, nbnElements.get(0));
				nbnElements.set(0, dummy.get(0));
				nbnElements.set(1, dummy.get(1));				
			}

		}

		//---------------------------------------------------------------------------------

		if (nbnElements.size() > 2) {

			throw new UnsupportedOperationException("Operation not supported");

		}

	}

}
