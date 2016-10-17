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
 * A class which is responsible for 1D strongly singular integrations.
 * 
 * @author Filipe Emanuel
 * @since August 2012
 */
public class Strongly1DGuiggianiCasalini extends BemIntegrator {

  @Override
  public IMatrix integrate(int key, BemElement e, BemNode cp, FundamentalSolution fs) {

    // -----------------------------------------------------
    // compute C.P.V. by the Guiggiani-Casalini procedure
    // -----------------------------------------------------

    IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);
    int iIntegrationOrder = 10;

    HashMap<String, Double> materialvalues = cp.getDgn().getMaterial().getMaterialValues();

    BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    int iNodesPerElem = shape.getNumberOfNodes();
    double[] lb = e.getShiftLambda();

    IMatrix coefficients = fs.getKernelSize(key);
    int numRow = coefficients.getNumRow();
    int numCol = coefficients.getNumCol();
    coefficients.setSize(numRow, numCol * iNodesPerElem);

    // (* Initialization of some terms for the CPV evaluation. *)

    double[] intrinsicPtA = new double[1];
    intrinsicPtA[0] = -1;
    double[] intrinsicPtB = new double[1];
    intrinsicPtB[0] = 1;
    IMatrix derivedShapeFunctionPtA = shape.getDerivedShapeFunction(intrinsicPtA, cartesianNodalCoordsMatrix, lb);
    IMatrix derivedShapeFunctionPtB = shape.getDerivedShapeFunction(intrinsicPtB, cartesianNodalCoordsMatrix, lb);
    double jacPtA = analysisModel.getJacobianTransformation(derivedShapeFunctionPtA, cartesianNodalCoordsMatrix);
    double jacPtB = analysisModel.getJacobianTransformation(derivedShapeFunctionPtB, cartesianNodalCoordsMatrix);

    IMatrix mH = fs.getKernelPartFor1DStronglyIntegration(key, materialvalues);

    // (* Evaluation of the number of sub-regions due to the location of the
    // singular node. *)

    int iSingularNode = e.coincidesWithWhichIncidence(cp);
    int iNumSubReg = 0;

    if (iSingularNode == 2) {
      iNumSubReg = 2;
    } else {
      iNumSubReg = 1;
    }

    for (int k = 0; k < iNodesPerElem; k++) {

      if (k == iSingularNode) {

        // (* Singular node. Evaluation using sub-element coordinate
        // transformation.*)

        for (int region = 0; region < iNumSubReg; region++) {

          for (int i = 0; i < iIntegrationOrder; i++) {

            double dXdXb = 0.0;
            double dTransformedGaussCoord = 0.0;
            double currentXsiGaussPoint = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, i);

            if (iSingularNode == 0 || iSingularNode == 1) {
              dXdXb = 1.0;
              dTransformedGaussCoord = currentXsiGaussPoint;
            } else if (iSingularNode == 2) {
              dXdXb = 0.5;
              if (region == 1) {
                dTransformedGaussCoord = (currentXsiGaussPoint - 1.0) * 0.5;
              } else {
                dTransformedGaussCoord = (currentXsiGaussPoint + 1.0) * 0.5;
              }
            }

            double[] naturalGaussCoords = new double[1];
            naturalGaussCoords[0] = dTransformedGaussCoord;

            IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
            IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix,
                lb);
            IPoint3d cartesianGaussPoint = new IPoint3d(
                e.getCartesianPointCoords(naturalGaussCoords, lb).toDoubleArray());
            double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, i);
            double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
            IVector vNormal = e.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

            IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);

            IMatrix scaledKernel = kernel.scale2(shapeFunction.getElement(k) * jac * weight * dXdXb);
            coefficients.add(scaledKernel, 0, k * numCol);

            if (iSingularNode == 0) {
              IMatrix scaledmHb = mH.scale2(weight * (1 / (-dTransformedGaussCoord + 1.0)));
              coefficients.add(scaledmHb, 0, k * numCol);
              if (i == 0) {
                scaledmHb = mH.scale2(Math.log(jacPtB));
                coefficients.add(scaledmHb, 0, k * numCol);
              }
            } else if (iSingularNode == 1) {
              IMatrix scaledmHa = mH.scale2(weight * (1 / (-dTransformedGaussCoord - 1.0)));
              coefficients.add(scaledmHa, 0, k * numCol);
              if (i == 0) {
                scaledmHa = mH.scale2(-Math.log(jacPtA));
                coefficients.add(scaledmHa, 0, k * numCol);
              }
            }
          }
        }

      } else {

        // (* Not the singular node. Evaluation using Gauss standard
        // quadrature.*)

        for (int i = 0; i < iIntegrationOrder; ++i) {

          double[] naturalGaussCoords = new double[2];
          naturalGaussCoords[0] = iGaussIntegrationPoints.getCoord(iIntegrationOrder - 1, i);
          IVector shapeFunction = shape.getShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix, lb);
          IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalGaussCoords, cartesianNodalCoordsMatrix,
              lb);
          IPoint3d cartesianGaussPoint = new IPoint3d(
              e.getCartesianPointCoords(naturalGaussCoords, lb).toDoubleArray());
          double weight = iGaussIntegrationPoints.getWeight(iIntegrationOrder - 1, i);
          double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
          IVector vNormal = e.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

          IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
          IMatrix scaledKernel = kernel.scale2(shapeFunction.getElement(k) * jac * weight);
          coefficients.add(scaledKernel, 0, k * numCol);

        }
      }
    }

    return coefficients;

  }

}
