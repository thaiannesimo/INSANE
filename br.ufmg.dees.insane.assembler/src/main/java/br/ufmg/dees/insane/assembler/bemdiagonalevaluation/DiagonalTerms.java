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
 * An abstract class which contains the signatures for auxiliary classes to assemble the diagonal terms of the first BIE
 * using different formulations.
 * @since July 2012.
 */
public abstract class DiagonalTerms {

  /**
   * Adds the contribution for the matrix diagonal.
   * @param model A BemModel.
   * @param matA A IMatrix.
   * @param matB A IMatrix.
   * @param ccp A BemNode.
   * @param bemElement A BemElement.
   * @param coefficients A HashMap with IMatrices.
   */
  public void contributionForDiagonalTerms(BemModel model, IMatrix matA, IMatrix matB, 
      BemNode ccp, BemElement bemElement, HashMap<String, IMatrix> coefficients) {

    if (!bemElement.isInternal()) {

      BemNode nbn = model.getNearestBoundaryNode(ccp);
      ArrayList<BemElement> nbnElements = model.getNodeBoundaryElements(nbn);

      if (!ccp.isInternal()) {
        contributionForDiagonalTermsBoundaryNodes(model, matA, matB, 
            ccp, nbn, bemElement, coefficients, nbnElements);
      } else {
        contributionForDiagonalTermsInternalNodes(model, matA, matB, 
            ccp, nbn, bemElement, coefficients, nbnElements);
      }
    }

  }

  /**
   * Adds the contribution for the matrix diagonal.
   * @param model A BemModel.
   * @param matAdisp A IMatrix.
   * @param matBdisp A IMatrix.
   * @param ccp A BemNode.
   * @param nbn A BemNode.
   * @param bemElement A BemElement.
   * @param coefficients A HashMap with IMatrices.
   * @param nbnElements An ArrayList with BemElement.
   */
  public void contributionForDiagonalTermsBoundaryNodes(BemModel model,
      IMatrix matAdisp, IMatrix matBdisp, BemNode ccp,BemNode nbn, BemElement bemElement,
      HashMap<String, IMatrix> coefficients, ArrayList<BemElement> nbnElements) {
  }

  /**
   * Adds the contribution for the matrix diagonal.
   * @param model A BemModel.
   * @param matAidisp A IMatrix.
   * @param matBidisp A IMatrix.
   * @param ccp A BemNode.
   * @param nbn A BemNode.
   * @param bemElement A BemElement.
   * @param coefficients A HashMap with IMatrices.
   * @param nbnElements An ArrayList with BemElement.
   */
  public void contributionForDiagonalTermsInternalNodes(BemModel model,
      IMatrix matAidisp, IMatrix matBidisp, BemNode ccp, BemNode nbn, BemElement bemElement,
      HashMap<String, IMatrix> coefficients, ArrayList<BemElement> nbnElements) {
  }

  /**
   * Adds the contribution for the internal displacements evaluation.
   * @param bemElement BemElement
   * @param internalDisplacements A IVector.
   * @param ccp A BemNode.
   * @param nearestBoundaryNode A BemNode.
   * @param coefficients A HashMap with IMatrices.
   */
  public void contributionForInternalDisplacements(IVector internalDisplacements, BemNode ccp, 
      BemElement bemElement, BemNode nearestBoundaryNode, HashMap<String, IMatrix> coefficients) {
  }

  /**
   * Adds the contribution for the internal displacements evaluation.
   * @param model A BemModel.
   * @param internalDisplacements A IVector.
   * @param ccp A BemNode.
   * @param nearestBoundaryNode A BemNode.
   */
  public void contributionForInternalDisplacementsInfiniteDomain(BemModel model, 
      IVector internalDisplacements, BemNode ccp, BemNode nearestBoundaryNode) {
  }

  /**
   * Adds the contribution of the free term for the internal displacements
   * evaluation.
   * 
   * @param internalDisplacements A IVector.
   * @param nearestBoundaryNode A BemNode.
   */
  public void contributionForInternalDisplacementsFreeTerm(IVector internalDisplacements,
      BemNode nearestBoundaryNode) {
  }

  /**
   * Adds the contribution of the free term Cij to the matrix diagonal.
   * 
   * @param matCuu A IMatrix.
   * @param matCup A IMatrix.
   * @param ccp A BemNode.
   * @param nbnElements An ArrayList with BemElements.
   */
  public void contributionForBoundaryDiagonalClassicalFreeTerm(IMatrix matCuu, IMatrix matCup, 
      BemNode ccp, ArrayList<BemElement> nbnElements) {
  }

  /**
   * Adds the contribution of the infinite domain change (I-) to the matrix diagonal.
   * @param model A BemModel.
   * @param matCuu A IMatrix.
   * @param matCup A IMatrix.
   * @param ccp A BemNode.
   * @param nbnElements An ArrayList with BemElements.
   */
  public void contributionForBoundaryDiagonalInfiniteDomain(BemModel model, 
      IMatrix matCuu, IMatrix matCup, BemNode ccp, ArrayList<BemElement> nbnElements) {
  }

  /**
   * Adds the contribution of the matrix diagonal.
   * 
   * @param matMij A IMatrix.
   * @param matCuu A IMatrix.
   * @param matCup A IMatrix.
   * @param ccp A BemNode.
   * @param nbnElements An ArrayList with BemElements.
   */
  public void contributionForBoundaryDiagonal(IMatrix matMij, IMatrix matCuu, IMatrix matCup, 
      BemNode ccp, ArrayList<BemElement> nbnElements) {
                                          // (mTij.scale2(-1.0),   mAdisp,      mBdisp,      ccp, nbnElements)
    int ccpDoF = ccp.getNumberOfDegreesOfFreedom();
    ArrayList<Integer> ccpEquations = ccp.getNodeValues(Node.EQUATIONS).getIntPointValue();

    for (int j = 0; j < ccpDoF; j++) {
      for (int k = 0; k < ccpDoF; k++) {

        double coefficient = matMij.getElement(k, j);               // um termo de mTij

        if (ccp.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {   // se incógnita é deslocam., soma à matriz mBdisp

          coefficient = coefficient / nbnElements.size();

          for (int t = 0; t < nbnElements.size(); t++) {      //  loop para cada elemento que compartilha o nó

            int nodeLocId = nbnElements.get(t).coincidesWithWhichIncidence(ccp);      // posição do nó na incidenca do elem.
            ElementNode cen = nbnElements.get(t).getIncidence().get(nodeLocId);       // ElementNode com nó da incidencia
            ArrayList<Integer> cenExpEquations = cen                                  // lista de cenExpEquations de nós do elem.
                .getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

            matCup.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(j) - 1, -coefficient);
                // posição : linha do pto de coloc. , coluna da equação do nó nos elementos ===>> alterar p/ desocntinhidade ???
          }

        } else {                                                            // se incógnita é traction, soma à matriz mAdisp

          matCuu.addElement(ccpEquations.get(k) - 1, ccpEquations.get(j) - 1, coefficient);
                // posição :  linha do pto de colocação , coluna do pto de colocação (situação mais simples)
        }
      }
    }
  }

}
