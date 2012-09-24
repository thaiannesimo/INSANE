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
public class IndirectCPVDiagonalTerms extends DiagonalTerms {

	/** {@inheritDoc} */
	public void contributionForBoundaryDiagonalTerms(IMatrix mCuu, IMatrix mCup, BemNode ccp, BemElement bemElement, HashMap<String, IMatrix> coefficients, ArrayList<BemElement> nbnElements) {

		if (bemElement.containNode(ccp)) {
			((BemProblemDriver) bemElement.getProblemDriver()).getFirstBIESecondKernelSingularCoefficientsForIndirectCPV(bemElement, ccp, coefficients);
			}

		if (!ccp.isInternal()) {
			for (int en = 0; en < bemElement.getIncidence().size(); en++) {
				if (!bemElement.getIncidence().get(en).getNode().equals(ccp)) {

					IMatrix mTij = coefficients.get(BemElement.FIRST_BIE_SECOND_KERNEL);
					ArrayList<Integer> ccpEquations = ccp.getNodeValues(Node.EQUATIONS).getIntPointValue();

					for (int j = 0; j < ccp.getNumberOfDegreesOfFreedom(); j++) {
						for (int k = 0; k < ccp.getNumberOfDegreesOfFreedom(); k++) {

							double coefficient = mTij.getElement(k, ccp.getNumberOfDegreesOfFreedom() * en + j);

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
								mCuu.addElement(ccpEquations.get(k) - 1, ccpEquations.get(j) - 1, -coefficient);
							}				
						}
					}
				}
			}
		}
	}
	
	/** {@inheritDoc} */
	public void contributionForInternalDisplacements(IVector vInternalDisplacements, BemNode ccp, BemElement bemElement, BemNode nearestBoundaryNode, HashMap<String, IMatrix> coefficients) {
		if (bemElement.containNode(ccp)) {
			((BemProblemDriver) bemElement.getProblemDriver()).getFirstBIESecondKernelSingularCoefficientsForIndirectCPV(bemElement, ccp, coefficients);
		}
	}

}
