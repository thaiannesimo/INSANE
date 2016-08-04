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

package br.ufmg.dees.insane.assembler.bemdiagonalevaluation;

import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * An abstract class which contains the signatures for auxiliary classes to
 * assemble the diagonal terms of the first BIE using different formulations.
 * 
 * @since July 2012.
 */
public abstract class DiagonalTerms {

  /**
   * Adds the contribution for the matrix diagonal.
   * 
   * @param model A BemModel.
   * @param mA A IMatrix.
   * @param mB A IMatrix.
   * @param ccp A BemNode.
   * @param bemElement A BemElement.
   * @param coefficients A HashMap with IMatrices.
   */
  public void contributionForDiagonalTerms(BemModel model, IMatrix mA, IMatrix mB, BemNode ccp,
      BemElement bemElement, HashMap<String, IMatrix> coefficients) {

    if (!bemElement.isInternal()) {

      BemNode nbn = model.getNearestBoundaryNode(ccp);
      ArrayList<BemElement> nbnElements = model.getNodeBoundaryElements(nbn);

      if (!ccp.isInternal()) {
        contributionForDiagonalTermsBoundaryNodes(model, mA, mB, ccp, nbn, bemElement, coefficients,
            nbnElements);
      } else {
        contributionForDiagonalTermsInternalNodes(model, mA, mB, ccp, nbn, bemElement, coefficients,
            nbnElements);
      }
    }

  }

  /**
   * Adds the contribution for the matrix diagonal.
   * 
   * @param model A BemModel.
   * @param mAdisp A IMatrix.
   * @param mBdisp A IMatrix.
   * @param ccp A BemNode.
   * @param nbn A BemNode.
   * @param bemElement A BemElement.
   * @param coefficients A HashMap with IMatrices.
   * @param nbnElements An ArrayList with BemElement.
   */
  public void contributionForDiagonalTermsBoundaryNodes(BemModel model, IMatrix mAdisp,
      IMatrix mBdisp, BemNode ccp, BemNode nbn, BemElement bemElement,
      HashMap<String, IMatrix> coefficients, ArrayList<BemElement> nbnElements) {
  }

  /**
   * Adds the contribution for the matrix diagonal.
   * 
   * @param model A BemModel.
   * @param mAidisp A IMatrix.
   * @param mBidisp A IMatrix.
   * @param ccp A BemNode.
   * @param nbn A BemNode.
   * @param bemElement A BemElement.
   * @param coefficients A HashMap with IMatrices.
   * @param nbnElements An ArrayList with BemElement.
   */
  public void contributionForDiagonalTermsInternalNodes(BemModel model, IMatrix mAidisp,
      IMatrix mBidisp, BemNode ccp, BemNode nbn, BemElement bemElement,
      HashMap<String, IMatrix> coefficients, ArrayList<BemElement> nbnElements) {
  }

  /**
   * Adds the contribution for the internal displacements evaluation.
   * 
   * @param bemElement BemElement
   * @param vInternalDisplacements A IVector.
   * @param ccp A BemNode.
   * @param nearestBoundaryNode A BemNode.
   * @param coefficients A HashMap with IMatrices.
   */
  public void contributionForInternalDisplacements(IVector vInternalDisplacements, BemNode ccp,
      BemElement bemElement, BemNode nearestBoundaryNode, HashMap<String, IMatrix> coefficients) {
  }

  /**
   * Adds the contribution for the internal displacements evaluation.
   * 
   * @param model A BemModel.
   * @param vInternalDisplacements A IVector.
   * @param ccp A BemNode.
   * @param nearestBoundaryNode A BemNode.
   */
  public void contributionForInternalDisplacementsInfiniteDomain(BemModel model,
      IVector vInternalDisplacements, BemNode ccp, BemNode nearestBoundaryNode) {
  }

  /**
   * Adds the contribution of the free term for the internal displacements
   * evaluation.
   * 
   * @param vInternalDisplacements A IVector.
   * @param nearestBoundaryNode A BemNode.
   */
  public void contributionForInternalDisplacementsFreeTerm(IVector vInternalDisplacements,
      BemNode nearestBoundaryNode) {
  }

  /**
   * Adds the contribution of the free term Cij to the matrix diagonal.
   * 
   * @param mCuu A IMatrix.
   * @param mCup A IMatrix.
   * @param ccp A BemNode.
   * @param nbnElements An ArrayList with BemElements.
   */
  public void contributionForBoundaryDiagonalClassicalFreeTerm(IMatrix mCuu, IMatrix mCup,
      BemNode ccp, ArrayList<BemElement> nbnElements) {
  }

  /**
   * Adds the contribution of the infinite domain change (I-) to the matrix
   * diagonal.
   * 
   * @param model A BemModel.
   * @param mCuu A IMatrix.
   * @param mCup A IMatrix.
   * @param ccp A BemNode.
   * @param nbnElements An ArrayList with BemElements.
   */
  public void contributionForBoundaryDiagonalInfiniteDomain(BemModel model, IMatrix mCuu,
      IMatrix mCup, BemNode ccp, ArrayList<BemElement> nbnElements) {
  }

  /**
   * Adds the contribution of the matrix diagonal.
   * 
   * @param mMij A IMatrix.
   * @param mCuu A IMatrix.
   * @param mCup A IMatrix.
   * @param ccp A BemNode.
   * @param nbnElements An ArrayList with BemElements.
   */
  public void contributionForBoundaryDiagonal(IMatrix mMij, IMatrix mCuu, IMatrix mCup, BemNode ccp,
      ArrayList<BemElement> nbnElements) {

    int ccpDoF = ccp.getNumberOfDegreesOfFreedom();
    ArrayList<Integer> ccpEquations = ccp.getNodeValues(Node.EQUATIONS).getIntPointValue();

    for (int j = 0; j < ccpDoF; j++) {
      for (int k = 0; k < ccpDoF; k++) {

        double coefficient = mMij.getElement(k, j);

        if (ccp.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {

          coefficient = coefficient / nbnElements.size();

          for (int t = 0; t < nbnElements.size(); t++) {

            int iNodeLocId = nbnElements.get(t).coincidesWithWhichIncidence(ccp);
            ElementNode cen = nbnElements.get(t).getIncidence().get(iNodeLocId);
            ArrayList<Integer> cenExpEquations = cen.getElementNodeValues(ElementNode.EQUATIONS)
                .getIntPointValue();

            mCup.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(j) - 1, -coefficient);

          }

        } else {

          mCuu.addElement(ccpEquations.get(k) - 1, ccpEquations.get(j) - 1, coefficient);

        }
      }
    }
  }

}
