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

package br.ufmg.dees.insane.model.bemmodel.integration;

import br.ufmg.dees.insane.analysismodel.BemAnalysisModel;
import br.ufmg.dees.insane.fundamentalsolution.FundamentalSolution;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;

import java.util.HashMap;

/**
 * A class which is responsible for 1D weakly singular integrations.
 * 
 * @author Filipe Emanuel
 * @since August 2012
 */
public class Weakly1DHuang extends BemIntegrator {

  private static int rio = 25;
  private static int lio = 12;

  @Override
  public IMatrix integrate(int key, BemElement e, BemNode cp, FundamentalSolution fs) {

    // (* Q. Huang and T. A. Cruse. Some notes on singular integral techniques
    // in boundary
    // element analysis. International Journal for Numerical Methods in
    // Engineering, 1993. *)

    HashMap<String, Double> materialvalues = cp.getDgn().getMaterial().getMaterialValues();

    BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    int iNodesPerElem = shape.getNumberOfNodes();

    double[] lb = e.getShiftLambda();
    double d1 = lb[0];
    double d2 = lb[1];

    IMatrix coefficients = fs.getKernelSize(key);
    int numRow = coefficients.getNumRow();
    int numCol = coefficients.getNumCol();
    coefficients.setSize(numRow, numCol * iNodesPerElem);

    int iSingularNode = e.coincidesWithWhichIncidence(cp);

    // (* Region I and Region II: *)
    for (int region = 0; region < 2; region++) {

      if ((region == 0 && (iSingularNode != 0 || d1 < 1.0)) || (region == 1 && (iSingularNode != 1 || d2 < 1.0))) {

        IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);
        int iIntegrationOrderReg = rio;

        for (int k = 0; k < iIntegrationOrderReg; k++) {

          double gaussCoord = iGaussIntegrationPoints.getCoord(iIntegrationOrderReg - 1, k);

          // (* Transformations for the regular part: *)
          double[] xiDueXiBar = new double[1];
          double jacXiXiBar;
          double etaDueXiXiBar;

          switch (iSingularNode) {
          case 0:
            switch (region) {
            case 0: // (* Transformations for Region I with collocation point at
                    // node 1: *)
              xiDueXiBar[0] = (-(d1 + 1.0) / 2.0) + gaussCoord * ((1.0 - d1) / 2.0);
              jacXiXiBar = (1.0 - d1) / 2.0;
              etaDueXiXiBar = -(xiDueXiBar[0] + d1) / (1.0 - d1);
              break;
            case 1: // (* Transformations for Region II with collocation point
                    // at node 1: *)
              xiDueXiBar[0] = (-(d1 - 1.0) / 2.0) + gaussCoord * ((1.0 + d1) / 2.0);
              jacXiXiBar = (1.0 + d1) / 2.0;
              etaDueXiXiBar = (xiDueXiBar[0] + d1) / (1.0 + d1);
              break;
            default:
              throw new UnsupportedOperationException(
                  "Problem defining transformations during 1D weakly singular integration.");
            }
            break;
          case 1:
            switch (region) {
            case 0: // (* Transformations for Region I with collocation point at
                    // node 2: *)
              xiDueXiBar[0] = ((d2 - 1.0) / 2.0) + gaussCoord * ((1.0 + d2) / 2.0);
              jacXiXiBar = (1.0 + d2) / 2.0;
              etaDueXiXiBar = -(xiDueXiBar[0] - d2) / (1.0 + d2);
              break;
            case 1: // (* Transformations for Region II with collocation point
                    // at node 2: *)
              xiDueXiBar[0] = ((d2 + 1.0) / 2.0) + gaussCoord * ((1.0 - d2) / 2.0);
              jacXiXiBar = (1.0 - d2) / 2.0;
              etaDueXiXiBar = (xiDueXiBar[0] - d2) / (1.0 - d2);
              break;
            default:
              throw new UnsupportedOperationException(
                  "Problem defining transformations during 1D weakly singular integration.");
            }
            break;
          case 2:
            switch (region) {
            case 0: // (* Transformations for Region I with collocation point at
                    // node 3: *)
              xiDueXiBar[0] = (1.0 / 2.0) * (gaussCoord - 1.0);
              jacXiXiBar = 1.0 / 2.0;
              etaDueXiXiBar = -xiDueXiBar[0];
              break;
            case 1: // (* Transformations for Region II with collocation point
                    // at node 3: *)
              xiDueXiBar[0] = (1.0 / 2.0) * (gaussCoord + 1.0);
              jacXiXiBar = 1.0 / 2.0;
              etaDueXiXiBar = xiDueXiBar[0];
              break;
            default:
              throw new UnsupportedOperationException(
                  "Problem defining transformations during 1D weakly singular integration.");
            }
            break;
          default:
            throw new UnsupportedOperationException("Undefined singular node during 1D weakly singular integration.");
          }

          // (----------------------------------)
          // (* EVALUATION OF THE REGULAR PART *)
          // (----------------------------------)

          IVector shapeFunctionR = shape.getShapeFunction(xiDueXiBar, cartesianNodalCoordsMatrix, lb);
          IMatrix derivedShapeFunctionR = shape.getDerivedShapeFunction(xiDueXiBar, cartesianNodalCoordsMatrix, lb);
          IPoint3d cartesianGaussPointR = new IPoint3d(e.getCartesianPointCoords(xiDueXiBar, lb).toDoubleArray());
          double weightR = iGaussIntegrationPoints.getWeight(iIntegrationOrderReg - 1, k);
          double jacR1 = analysisModel.getJacobianTransformation(derivedShapeFunctionR, cartesianNodalCoordsMatrix);
          IVector vNormalR = e.getNormal(derivedShapeFunctionR, cartesianNodalCoordsMatrix);

          double g1xR = Math.pow((cartesianGaussPointR.getX() - e.getIncidence().get(iSingularNode).getX()), 2);
          double g1yR = Math.pow((cartesianGaussPointR.getY() - e.getIncidence().get(iSingularNode).getY()), 2);
          double gXiR = Math.sqrt(g1xR + g1yR) / etaDueXiXiBar;

          IMatrix kernelR = fs.getKernelRegularPartFor1DWeaklyIntegration(key, cp.getPoint(), cartesianGaussPointR,
              vNormalR, materialvalues, gXiR);

          for (int i = 0; i < iNodesPerElem; i++) {
            IMatrix scaledRegKernelR = kernelR.scale2(shapeFunctionR.getElement(i) * jacR1 * jacXiXiBar * weightR);
            coefficients.add(scaledRegKernelR, 0, i * numCol);
          }

        }

        int logRSign = 1;
        if (region == 0) {
          logRSign = -1;
        }

        IntegrationPoint iLogarithmicIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.LOGARITHMIC);
        int iIntegrationOrderLog = lio;

        for (int k = 0; k < iIntegrationOrderLog; k++) {

          double logGaussCoord = iLogarithmicIntegrationPoints.getCoord(iIntegrationOrderLog - 1, k);

          // (* Transformations for the singular part: *)
          double[] xiDueEta = new double[1];
          double jacXiEta;

          switch (iSingularNode) {
          case 0:
            switch (region) {
            case 0: // (* Transformations for Region I with collocation point at
                    // node 1: *)
              xiDueEta[0] = -d1 - logGaussCoord * (1.0 - d1);
              jacXiEta = -(1.0 - d1);
              break;
            case 1: // (* Transformations for Region II with collocation point
                    // at node 1: *)
              xiDueEta[0] = -d1 + logGaussCoord * (1.0 + d1);
              jacXiEta = 1.0 + d1;
              break;
            default:
              throw new UnsupportedOperationException(
                  "Problem defining transformations during 1D weakly singular integration.");
            }
            break;
          case 1:
            switch (region) {
            case 0: // (* Transformations for Region I with collocation point at
                    // node 2: *)
              xiDueEta[0] = d2 - logGaussCoord * (1.0 + d2);
              jacXiEta = -(1.0 + d2);
              break;
            case 1: // (* Transformations for Region II with collocation point
                    // at node 2: *)
              xiDueEta[0] = d2 + logGaussCoord * (1.0 - d2);
              jacXiEta = 1.0 - d2;
              break;
            default:
              throw new UnsupportedOperationException(
                  "Problem defining transformations during 1D weakly singular integration.");
            }
            break;
          case 2:
            switch (region) {
            case 0: // (* Transformations for Region I with collocation point at
                    // node 3: *)
              xiDueEta[0] = -logGaussCoord;
              jacXiEta = -1.0;
              break;
            case 1: // (* Transformations for Region II with collocation point
                    // at node 3: *)
              xiDueEta[0] = logGaussCoord;
              jacXiEta = 1.0;
              break;
            default:
              throw new UnsupportedOperationException(
                  "Problem defining transformations during 1D weakly singular integration.");
            }
            break;
          default:
            throw new UnsupportedOperationException("Undefined singular node during 1D weakly singular integration.");
          }

          // (-------------------------------------------)
          // (* EVALUATION OF THE SINGULAR PART LN(ETA) *)
          // (-------------------------------------------)

          IVector logShapeFunctionS = shape.getShapeFunction(xiDueEta, cartesianNodalCoordsMatrix, lb);
          IMatrix logDerivedShapeFunctionS = shape.getDerivedShapeFunction(xiDueEta, cartesianNodalCoordsMatrix, lb);
          IPoint3d logCartesianPointS = new IPoint3d(e.getCartesianPointCoords(xiDueEta, lb).toDoubleArray());
          double logWeightS = iLogarithmicIntegrationPoints.getWeight(iIntegrationOrderLog - 1, k);
          double logJacS = analysisModel.getJacobianTransformation(logDerivedShapeFunctionS,
              cartesianNodalCoordsMatrix);
          IVector vLogNormalS = e.getNormal(logDerivedShapeFunctionS, cartesianNodalCoordsMatrix);

          IMatrix kernelS = fs.getKernelSingularPartFor1DWeaklyIntegration(key, cp.getPoint(), logCartesianPointS,
              vLogNormalS, materialvalues);

          for (int i = 0; i < iNodesPerElem; i++) {
            IMatrix scaledSingKernelS = kernelS
                .scale2(logRSign * logShapeFunctionS.getElement(i) * logJacS * jacXiEta * logWeightS);
            coefficients.add(scaledSingKernelS, 0, i * numCol);
          }

        }
      }
    }

    return coefficients;

  }

  /**
   * Set the number of gauss points for the regular part integration. See
   * criterion for details.
   * 
   * @param n A int.
   */
  public static void setNumberOfGaussPointsRegularPart(int n) {
    rio = n;
  }

  /**
   * Set the number of gauss points for the logarithmic part integration. See
   * criterion for details.
   * 
   * @param n A int.
   */
  public static void setNumberOfGaussPointsLogarithmicPart(int n) {
    lio = n;
  }

}
