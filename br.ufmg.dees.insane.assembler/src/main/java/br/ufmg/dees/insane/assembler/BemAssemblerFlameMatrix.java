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

package br.ufmg.dees.insane.assembler;

import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

/**
 * A abstract class representing an assembler for a BemModel using libFlame.
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since October 2012
 */
public abstract class BemAssemblerFlameMatrix extends BemAssembler {

  @Override
  public void init() {

    bemmodel.init();

    this.numberEquations();
    setDiagonalTerms();
    this.assembleMatrices();

  }

  /** Assemble the matrix system. */
  @Override
  public void assembleMatrices() {

    startFirstTimer();

    final HashMap<String, IMatrix> matrices = this.initMatrices();
    final int numberOfThreads = getNumberOfThreads();
    
    BemModel model = ((BemModel) getModel());
    int numCollocationNodes = getNumberOfCollocationNodes();

    if (numberOfThreads == 1 || numCollocationNodes < numberOfThreads) {

      // (* Only one thread for all collocation nodes. *)

      for (Iterator<Node> nl = model.getNodesList().iterator(); nl.hasNext();) {
        final BemNode ccp = (BemNode) nl.next();
        if (getCollocationPointCondition(ccp)) {

          assembleMatricesRowsForGivenNode(matrices, ccp);
          print("CP: " + ccp.getLabel() + " ...[ok] \n");

        }
      }

    } else {

      // (* Multiple threads. *)

      int nodesPerThread = numCollocationNodes / numberOfThreads;
      int remainder = numCollocationNodes % numberOfThreads;

      Thread[] threads = new Thread[numberOfThreads];

      for (int n = 0; n < numberOfThreads; n++) {

        final int bLimit = n * nodesPerThread;

        final int uLimit;
        if (n == numberOfThreads - 1) {
          uLimit = bLimit + nodesPerThread + remainder - 1;
        } else {
          uLimit = bLimit + nodesPerThread - 1;
        }

        threads[n] = new Thread() {

          public void run() {
            int check = 0;
            int iter = 1;
            for (Iterator<Node> nl = BemAssemblerFlameMatrix.this.getModel().getNodesList().iterator(); nl.hasNext();) {
              final BemNode ccp = (BemNode) nl.next();

              if (BemAssemblerFlameMatrix.this.getCollocationPointCondition(ccp)) {

                if (bLimit <= check && check <= uLimit) {

                  BemAssemblerFlameMatrix.this.assembleMatricesRowsForGivenNode(matrices, ccp);
                  BemAssemblerFlameMatrix.this.print("CP: " + ccp.getLabel() + " [ok]");

                  if (iter <= nodesPerThread) {
                    int a = 100 - (100 * (uLimit + 1 - iter) / (nodesPerThread));
                    BemAssemblerFlameMatrix.this.print(" <=> +-" + a + "% of 1st thread\n");
                    } else {
                      BemAssemblerFlameMatrix.this.print("\n");
                  }
                  
                }

                check++;
                iter++;
              }
            }
          }

        };

      }

      try {
        for (int i = 0; i < numberOfThreads; i++) {
          threads[i].start();
        }
        for (int i = 0; i < numberOfThreads; i++) {
          threads[i].join();
        }
      } catch (Exception e) {
        e.printStackTrace();
      }

    }

    endFirstTimer("Assembled in ");

    prepareMatrices(matrices);

  }

  /**
   * Assemble the matrix system of the first BIE for the boundary nodes.
   * @param bieKey The current BIE key.
   * @param eqs The eqs key.
   * @param matA A IMatrix.
   * @param matB A IMatrix.
   * @param matQ A IMatrix.
   * @param ccp Current collocation point.
   * @param element Current integration element.
   * @param ccpElements A list with all the boundary elements which share ccp.
   * @param coefficients A matrix which holds the coefficients with the collocation point at cp.
   * @param sign A double.
   */
  @Override
  public void assembleBieClassicTerms(String bieKey, String eqs,
      IMatrix matA, IMatrix matB, IMatrix matQ, BemNode ccp, BemElement element,
      ArrayList<BemElement> ccpElements, HashMap<String, IMatrix> coefficients, double sign) {

    ArrayList<Integer> ccpEquations = ccp.getNodeValues(eqs).getIntPointValue();

    if (!element.isInternal()) {

      // ---------------------------------------------------------
      // ---------------------------------------------------------
      // CLASSIC FORMULATION BOUNDARY INTEGRATION TERMS
      // ---------------------------------------------------------
      // ---------------------------------------------------------

      IMatrix matU = coefficients.get(bieKey + BemElement.FIRST_KERNEL);
      IMatrix matT = coefficients.get(bieKey + BemElement.SECOND_KERNEL);

      for (int alpha = 0; alpha < element.getIncidence().size(); alpha++) {

        // (* 'cen' = current element node. *)
        ElementNode cen = element.getIncidence().get(alpha);

        ArrayList<Integer> cenEquations = cen.getNode().getNodeValues(Node.EQUATIONS)
            .getIntPointValue();
        
        ArrayList<Integer> cenExpEquations = cen.getElementNodeValues(ElementNode.EQUATIONS)
            .getIntPointValue();

        for (int k = 0; k < ccpEquations.size(); k++) {
          for (int r = 0; r < cenExpEquations.size(); r++) {

            // --------------------------------------------------------------------------------
            // (* Checking if the element node "alpha"'s node is restrained in
            //    the "r" DOF direction. *)

            // >> (* DISPLACEMENT PRESCRIBED. *)
            if (cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
              matB.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1,
                  -matT.getElement(k, cenExpEquations.size() * alpha + r));
            }

            // >> (* DISPLACEMENT NOT PRESCRIBED. *)
            if (!cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
              matA.addElement(ccpEquations.get(k) - 1, cenEquations.get(r) - 1,
                  sign * matT.getElement(k, cenExpEquations.size() * alpha + r));
            }

            // --------------------------------------------------------------------------------
            // (* Checking if the element node "alpha" has tractions prescribed
            //    in the "r" DOF direction. *)

            // >> (* TRACTION PRESCRIBED. *)
            if (cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
              if (!cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
                matB.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1,
                    matU.getElement(k, cenExpEquations.size() * alpha + r));
              }
            }

            // >> (* TRACTION NOT PRESCRIBED. *)
            if (!cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
              matA.addElement(ccpEquations.get(k) - 1, cenEquations.get(r) - 1,
                  sign * -matU.getElement(k, cenExpEquations.size() * alpha + r));
            }
          }
        }
      }

    } else {

      // ---------------------------------------------------------
      // ---------------------------------------------------------
      // CLASSIC FORMULATION DOMAIN INTEGRATION TERMS
      // ---------------------------------------------------------
      // ---------------------------------------------------------

      IMatrix matRijk = coefficients.get(bieKey + BemElement.THIRD_KERNEL);

      for (int i = 0; i < element.getIncidence().size(); i++) {
        for (int k = 0; k < ccpEquations.size(); k++) {

          // --------------------------------------------------------------------------------
          // (* Adding contribution of internal elements which approximate
          // prescribed conditions on the B matrices. *)

          if (!element.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {

            ArrayList<Integer> cenExpEquations = element.getIncidence().get(i).getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();
            for (int r = 0; r < cenExpEquations.size(); r++) {
              matB.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1,
                  matRijk.getElement(k, cenExpEquations.size() * i + r));
            }

          }

          // --------------------------------------------------------------------------------
          // (* Adding contribution of internal elements which approximate a
          // initial field on the Q matrices. *)

          if (element.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {

            ArrayList<Integer> cenDivEquations = element.getIncidence().get(i).getNode()
                .getNodeValues(Node.DIVEQUATIONS).getIntPointValue();
            for (int r = 0; r < cenDivEquations.size(); r++) {
              matQ.addElement(ccpEquations.get(k) - 1, cenDivEquations.get(r) - 1,
                  matRijk.getElement(k, cenDivEquations.size() * i + r));
            }

          }

        }
      }
    }
  }

}
