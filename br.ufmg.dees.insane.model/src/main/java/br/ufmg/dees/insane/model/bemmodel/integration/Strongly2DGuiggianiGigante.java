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
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.element.BemAuxiliaryShapePolarTriangle;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;

import java.util.HashMap;

/**
 * A class which is responsible for 2D strongly singular integrations.
 * 
 * @author Filipe Emanuel
 * @since August 2012
 */
public class Strongly2DGuiggianiGigante extends BemIntegrator {

  @Override
  public IMatrix integrate(int key, BemElement e, BemNode cp, FundamentalSolution fs) {

    BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
    Shape shape = e.getShape();
    double[] lb = e.getShiftLambda();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    int iNodesPerElem = shape.getNumberOfNodes();

    HashMap<String, Double> materialvalues = cp.getDgn().getMaterial().getMaterialValues();

    IMatrix coefficients = fs.getKernelSize(key);
    int numRow = coefficients.getNumRow();
    int numCol = coefficients.getNumCol();
    coefficients.setSize(numRow, numCol * iNodesPerElem);

    int iSingularNode = e.coincidesWithWhichIncidence(cp);

    IntegrationPoint iGaussIntegrationPoints = IntegrationPoint.createInstance(IntegrationPoint.GAUSS);
    int xsiIntegrationOrder = 8;
    int etaIntegrationOrder = 8;
    int rhoIntegrationOrder = 6;
    int thetaIntegrationOrder = 4;

    // check which node coincides with the collocation point and defining number
    // of sub-regions;
    int iNumSubregions = 2;
    if (iSingularNode > 3) {
      iNumSubregions = 3;
    }

    // loop over the element node
    for (int k = 0; k < iNodesPerElem; k++) {

      if (k == iSingularNode) {

        // -------------------------------------------------------
        // -------------------------------------------------------
        // nodes coincide - strongly singular integration
        // -------------------------------------------------------
        // -------------------------------------------------------
        // -----------------------------------------------------
        // compute C.P.V. by the Guiggiani-Gigante procedure
        // -----------------------------------------------------

        // intrinsic coordinate, mapping function derivatives and normal at
        // singular point
        double[] intrPt = new double[2];
        shape.getNaturalNodalCoords().getColumn(iSingularNode, intrPt);
        IMatrix singDerivedShapeFunction = shape.getDerivedShapeFunction(intrPt, cartesianNodalCoordsMatrix, lb);
        IVector singNormal = e.getNormal(singDerivedShapeFunction, cartesianNodalCoordsMatrix);
        double singJac = analysisModel.getJacobianTransformation(singDerivedShapeFunction, cartesianNodalCoordsMatrix);

        IVector vAngles = new IVector(2);
        IVector vA = new IVector(3);
        IMatrix mfFunc = new IMatrix(3, 3);
        IMatrix mTmp = new IMatrix(3, 3);

        // basis for A-Matrix
        IMatrix mABar = new IMatrix(singDerivedShapeFunction.getNumRow(), cartesianNodalCoordsMatrix.getNumCol());
        mABar.mul(singDerivedShapeFunction, cartesianNodalCoordsMatrix);
        mABar.transpose();

        // (* Loop over triangles. *)
        for (int s = 0; s < iNumSubregions; ++s) {

          BemAuxiliaryShapePolarTriangle triangle = new BemAuxiliaryShapePolarTriangle(iSingularNode, s + 1);
          double dJacTheta = 0.5 * triangle.getIntegrationAngle();

          for (int t = 0; t < thetaIntegrationOrder; ++t) {

            double dTheta = dJacTheta * (1.0 + iGaussIntegrationPoints.getCoord(thetaIntegrationOrder - 1, t));
            double thetaWeight = iGaussIntegrationPoints.getWeight(thetaIntegrationOrder - 1, t);
            double dGlobalTheta = triangle.getGlobalTheta(dTheta);

            vAngles.setElement(0, Math.cos(dGlobalTheta));
            vAngles.setElement(1, Math.sin(dGlobalTheta));
            vA = mABar.mul(vAngles);

            // ----------------------------------------------------

            double dNu = materialvalues.get(Material.POISSON);
            double dC = (1. - 2. * dNu) / (8. * Math.PI * (1. - dNu));

            for (int i = 0; i < 3; ++i) {
              for (int j = 0; j < 3; ++j) {
                mfFunc.setElement(i, j,
                    singNormal.getElement(j) * vA.getElement(i) - singNormal.getElement(i) * vA.getElement(j));
              }
            }

            mfFunc.scale(singJac * dC);
            double div = Math.pow(vA.norm(), 3);
            mfFunc.scale(1 / div);

            // ----------------------------------------------------

            double dRhoBar = triangle.getRhoBar(dTheta);
            double dJacRho = 0.5 * dRhoBar;

            mTmp.add(mfFunc.scale2(thetaWeight * Math.log(dRhoBar * vA.norm()) * dJacTheta));

            for (int r = 0; r < rhoIntegrationOrder; ++r) {
              double dRho = dJacRho * (1.0 + iGaussIntegrationPoints.getCoord(rhoIntegrationOrder - 1, r));
              double rhoWeight = iGaussIntegrationPoints.getWeight(rhoIntegrationOrder - 1, r);

              // (* Evaluating for polar natural coordinates: mapping function,
              // derived shape functions, jacobian, normal and respective
              // Cartesian coordinates values. *)
              intrPt = triangle.getIntrPtByPolar(dRho, dTheta);
              IVector shapeFunction = shape.getShapeFunction(intrPt, cartesianNodalCoordsMatrix, lb);
              IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(intrPt, cartesianNodalCoordsMatrix, lb);
              double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
              IVector vNormal = e.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

              IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(intrPt).toDoubleArray());

              // (* Computing the fundamental solution. *)
              IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);

              double aux = dJacRho * dJacTheta * thetaWeight * rhoWeight;
              IMatrix auxI = kernel.scale2(aux * shapeFunction.getElement(k) * jac * dRho);
              IMatrix auxII = mfFunc.scale2(-aux / dRho);
              auxI.add(auxII);
              mTmp.add(auxI);

            }
          }
        }

        coefficients.add(mTmp, 0, k * numCol);

      } else {

        double[] naturalGaussCoords = new double[2];

        for (int s = 0; s < iNumSubregions; ++s) {
          BemAuxiliaryShapePolarTriangle triangle = new BemAuxiliaryShapePolarTriangle(iSingularNode, s + 1);

          for (int i = 0; i < xsiIntegrationOrder; ++i) {
            naturalGaussCoords[0] = iGaussIntegrationPoints.getCoord(xsiIntegrationOrder - 1, i);
            double xsiWeight = iGaussIntegrationPoints.getWeight(xsiIntegrationOrder - 1, i);

            for (int j = 0; j < etaIntegrationOrder; ++j) {
              naturalGaussCoords[1] = iGaussIntegrationPoints.getCoord(etaIntegrationOrder - 1, j);
              double etaWeight = iGaussIntegrationPoints.getWeight(etaIntegrationOrder - 1, j);

              // (* Evaluating the modified: natural coordinates, mapping
              // function, derived shape functions, jacobian, normal and
              // respective Cartesian coordinates values. *)
              double[] modifiedNaturalCoords = triangle.getIntrPtByDegenTriangle(naturalGaussCoords);
              IVector shapeFunction = shape.getShapeFunction(modifiedNaturalCoords, cartesianNodalCoordsMatrix, lb);
              IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(modifiedNaturalCoords,
                  cartesianNodalCoordsMatrix, lb);
              double dModifiedJacobian = analysisModel.getJacobianTransformation(derivedShapeFunction,
                  cartesianNodalCoordsMatrix);
              double dJacobian = triangle.getJacobian(naturalGaussCoords);
              double jac = dModifiedJacobian * dJacobian;
              IVector vNormal = e.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

              IPoint3d cartesianGaussPoint = new IPoint3d(
                  e.getCartesianPointCoords(modifiedNaturalCoords).toDoubleArray());

              // (* Computing the fundamental solution. *)
              IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
              IMatrix scaledKernel = kernel.scale2(shapeFunction.getElement(k) * jac * xsiWeight * etaWeight);
              coefficients.add(scaledKernel, 0, k * numCol);
            }
          }
        }
      }
    }

    return coefficients;

  }

}
