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
import br.ufmg.dees.insane.model.femmodel.shape.SubElementable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

/**
 * A class which is responsible for 2D and 3D strongly singular integrations.
 * 
 * @author Filipe Emanuel
 * @since August 2012
 */
public class Strongly2D3DGaoDavies extends BemIntegrator {

  private static int wn = 20;
  private static int sn = 24;

  @Override
  public IMatrix integrate(int key, BemElement e, BemNode cp, FundamentalSolution fs) {

    ArrayList<double[]> gaussPoints = new ArrayList<double[]>();
    ArrayList<Double> gaussWeights = new ArrayList<Double>();

    BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
    Shape shape = e.getShape();
    double[] lb = e.getShiftLambda();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    HashMap<String, Double> materialvalues = cp.getDgn().getMaterial().getMaterialValues();
    int iNodesPerElem = shape.getNumberOfNodes();

    IMatrix coefficients = fs.getKernelSize(key);
    int numRow = coefficients.getNumRow();
    int numCol = coefficients.getNumCol();
    coefficients.setSize(numRow, numCol * iNodesPerElem);

    // ---

    double[] singXis = new double[e.getShape().getNumberOfNaturalCoords()];

    if (e.coincidesWithAnElementIncidence(cp)) {
      ((SubElementable) e.getShape()).getNaturalNodalCoords(lb).getColumn(e.coincidesWithWhichIncidence(cp), singXis);
    } else if (e.coincidesWithAnElementBoundaryPoint(cp)) {
      e.getShape().getNaturalNodalCoords().getColumn(e.coincidesWithWhichBoundaryPoint(cp), singXis);
    }

    IVector shapeFunctionSing = shape.getShapeFunction(singXis, null, lb);

    // ---

    // (* Evaluation for each sub element. *)

    int subElementShapeNumberOfNaturalCoords = ((SubElementable) e.getShape()).getSubElementShape()
        .getNumberOfNaturalCoords();
    IntegrationPoint.fillArrayWithIntegrationPoints(subElementShapeNumberOfNaturalCoords, wn, IntegrationPoint.GAUSS,
        gaussPoints, gaussWeights);

    ArrayList<BemElement> subElementsArray = e.instanciateSubElements(cp);
    ListIterator<BemElement> subElementsIterator = subElementsArray.listIterator();
    while (subElementsIterator.hasNext()) {

      BemElement subElement = subElementsIterator.next();
      Shape subShape = subElement.getShape();
      IMatrix subCartesianNodalCoordsMatrix = subElement.getCartesianNodalCoordsMatrix();

      for (int i = 0; i < gaussPoints.size(); i++) {

        double[] gaussPoint = gaussPoints.get(i);
        double gaussWeight = gaussWeights.get(i);

        IMatrix subDerivedShapeFunction = subShape.getDerivedShapeFunction(gaussPoint, subCartesianNodalCoordsMatrix);
        double subElementJacobian = analysisModel.getJacobianTransformation(subDerivedShapeFunction,
            subCartesianNodalCoordsMatrix);

        double[] modifiedNaturalCoords = subElement.getCartesianPointCoords(gaussPoint).toDoubleArray();

        IVector shapeFunction = shape.getShapeFunction(modifiedNaturalCoords, null, lb);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(modifiedNaturalCoords, null, lb);
        IVector vNormal = e.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);
        IPoint3d cartesianGaussPoint = new IPoint3d(
            e.getCartesianPointCoords(modifiedNaturalCoords, lb).toDoubleArray());
        double elementJacobian = analysisModel.getJacobianTransformation(derivedShapeFunction,
            cartesianNodalCoordsMatrix);

        double jac = elementJacobian * subElementJacobian;

        IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
        for (int k = 0; k < iNodesPerElem; k++) {
          IMatrix scaledKernel = kernel
              .scale2((shapeFunction.getElement(k) - shapeFunctionSing.getElement(k)) * jac * gaussWeight);
          coefficients.add(scaledKernel, 0, numCol * k);
        }
      }
    }

    // (* Evaluation of each outer boundary. *)

    int outerBoundaryShapeNumberOfNaturalCoords = ((SubElementable) e.getShape()).getBoundaryShape()
        .getNumberOfNaturalCoords();
    IntegrationPoint.fillArrayWithIntegrationPoints(outerBoundaryShapeNumberOfNaturalCoords, sn, IntegrationPoint.GAUSS,
        gaussPoints, gaussWeights);

    ArrayList<BemElement> outerBoundariesList = e.instanciateOuterElementBoundaries(cp);
    ListIterator<BemElement> outerBoundaries = outerBoundariesList.listIterator();
    while (outerBoundaries.hasNext()) {

      BemElement cOuterBoundary = outerBoundaries.next();

      Shape outerShape = cOuterBoundary.getShape();
      IMatrix outerCartesianNodalCoordsMatrix = cOuterBoundary.getCartesianNodalCoordsMatrix();

      for (int i = 0; i < gaussPoints.size(); i++) {

        double[] gaussPoint = gaussPoints.get(i);
        double gaussWeight = gaussWeights.get(i);

        IMatrix outerDerivedShapeFunction = outerShape.getDerivedShapeFunction(gaussPoint,
            outerCartesianNodalCoordsMatrix);
        double jac = analysisModel.getJacobianTransformation(outerDerivedShapeFunction,
            outerCartesianNodalCoordsMatrix);
        IVector outerNormal = cOuterBoundary.getNormal(outerDerivedShapeFunction, outerCartesianNodalCoordsMatrix);

        IPoint3d cartesianGaussPoint = new IPoint3d(cOuterBoundary.getCartesianPointCoords(gaussPoint).toDoubleArray());

        IVector vDistanceVector = new IVector(analysisModel.getDominion());
        double dR = cp.getPoint().computeRadiusAndDirectionData(cartesianGaussPoint, vDistanceVector);
        vDistanceVector.scale(dR);

        double dot = vDistanceVector.dot(outerNormal);
        double clog = Math.log(dR);

        IMatrix kernel = fs.getKernel(key, cp.getPoint(), cartesianGaussPoint, outerNormal, materialvalues);

        for (int k = 0; k < iNodesPerElem; k++) {
          IMatrix scaledKernel = kernel.scale2(shapeFunctionSing.getElement(k) * jac * gaussWeight * dot * clog);
          coefficients.add(scaledKernel, 0, numCol * k);
        }

      }
    }

    return coefficients;

  }

  /**
   * Set the number of gauss points for the weakly singular part integration.
   * See criterion for details.
   * 
   * @param n A int.
   */
  public static void setNumberOfGaussPointsWeaklySingPart(int n) {
    wn = n;
  }

  /**
   * Set the number of gauss points for the strongly singular part integration.
   * See criterion for details.
   * 
   * @param n A int.
   */
  public static void setNumberOfGaussPointsStronglySingPart(int n) {
    sn = n;
  }

}
