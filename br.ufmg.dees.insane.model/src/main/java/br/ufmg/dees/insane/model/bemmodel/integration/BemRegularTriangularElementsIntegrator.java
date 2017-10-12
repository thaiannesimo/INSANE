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
import br.ufmg.dees.insane.model.femmodel.shape.BT3;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

/**
 * A class which responsible for the regular integration.
 * 
 * @author Rodrigo Peixoto
 * @since August 2013
 */
public class BemRegularTriangularElementsIntegrator extends BemIntegrator {

  // (* Types of regular integrations available. *)
  public static final int KERNEL = 0;
  public static final int SHAPE_KERNEL = 1;
  public static final int NORMAL_KERNEL = 2;
  public static final int COORDINATE_KERNEL = 3;

  @Override
  public void integrate(HashMap<String, IMatrix> coefficientsMap, String kernelKey, int[] kernelToIntegrate,
      BemElement e, BemNode cp, FundamentalSolution fs) {

    HashMap<String, int[]> integrations = new HashMap<String, int[]>();
    integrations.put(kernelKey, kernelToIntegrate);
    integrate(coefficientsMap, integrations, e, cp, 13, fs);

  }

  /**
   * Integration drive for specified numbers of Hammer integration Points and
   * subelements.
   * 
   * @param coefficientsMap A hash map to hold the integration coefficients.
   * @param kernelKey The string of the current kernel.
   * @param kernelToIntegrate A int[] with the kernel to be integrated.
   * @param e The element to be integrated.
   * @param cp The collocation node.
   * @param io The integration order to be used.
   * @param fs The fundamental solution.
   */
  public void integrate(HashMap<String, IMatrix> coefficientsMap, String kernelKey, int[] kernelToIntegrate,
      BemElement e, BemNode cp, int io, FundamentalSolution fs) {

    HashMap<String, int[]> integrations = new HashMap<String, int[]>();
    integrations.put(kernelKey, kernelToIntegrate);
    integrate(coefficientsMap, integrations, e, cp, io, fs);

  }

  /**
   * Evaluates BEM regular integrations.
   * 
   * @param coefficientsMap A hash map to hold the integration coefficients.
   * @param integrations A hash map containing various id key tags to identify:
   *          what to integrate, which type of regular integration to perform,
   *          and where to store.
   * @param e The element to be integrated.
   * @param cp The collocation node.
   * @param io The integration order to be used.
   * @param fs The fundamental solution.
   */
  public static void integrate(HashMap<String, IMatrix> coefficientsMap, HashMap<String, int[]> integrations,
      BemElement e, BemNode cp, int io, FundamentalSolution fs) {

    ArrayList<double[]> gaussPoints = new ArrayList<double[]>();
    ArrayList<Double> gaussWeights = new ArrayList<Double>();

    IntegrationPoint.fillArrayWithIntegrationPoints(e.getShape().getNumberOfNaturalCoords(), io,
        IntegrationPoint.TRIANG_AREA_GAUSS, gaussPoints, gaussWeights);

    initMatrices(coefficientsMap, integrations, e, fs);

    BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
    Shape shape = e.getShape();
    double[] lb = e.getShiftLambda();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    HashMap<String, Double> materialvalues = cp.getDgn().getMaterial().getMaterialValues();

    int nse = getNumberOfSubElements(e, cp);

    ListIterator<IMatrix> naturalCoordsTransfMatrices = ((BT3) shape)
        .getListOfSubElementsTransformationMatrices(nse, lb).listIterator();

    while (naturalCoordsTransfMatrices.hasNext()) {

      IMatrix mNaturalCoordsTransf = naturalCoordsTransfMatrices.next();

      for (int i = 0; i < gaussPoints.size(); i++) {

        double[] gaussPoint = gaussPoints.get(i);
        double gaussWeight = gaussWeights.get(i);

        IVector shapeFunction = shape.getShapeFunction(gaussPoint, cartesianNodalCoordsMatrix, lb);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(gaussPoint, cartesianNodalCoordsMatrix, lb);
        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
        jac = jac / (nse * nse);
        IVector vNormal = e.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

        IPoint3d cartesianGaussPoint = new IPoint3d(
            e.getCartesianPointCoords(mNaturalCoordsTransf, gaussPoint, lb).toDoubleArray());

        for (int r = 0; r < integrations.size(); r++) {

          int kernelkey = integrations.get(integrations.keySet().toArray()[r])[0];
          int typekey = integrations.get(integrations.keySet().toArray()[r])[1];
          IMatrix coefficients = coefficientsMap.get(integrations.keySet().toArray()[r].toString());

          IMatrix kernel = fs.getKernel(kernelkey, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
          kernel.scale(0.5 * jac * gaussWeight);

          integrationType(typekey, coefficients, analysisModel, kernel, shapeFunction, vNormal, cartesianGaussPoint);

        }
      }
    }

  }

  /**
   * Get the number of subelements for regular integration.
   * 
   * @param be The boundary element to be integrated.
   * @param cp The current collocation node.
   * @return The number of subelements.
   */
  public static int getNumberOfSubElements(BemElement be, BemNode cp) {

    double dL = be.getElementMeanLengthOfSides();
    // IPoint3d elementCentroid = be.getElementCentroid();
    // double dR = cp.getPoint().distance(elementCentroid);
    double dR = be.getMinDistanceToAnIncidenceOrBoundaryPoint(cp.getPoint());

    if (dR <= 0.1 * dL) {
      // 100 Subelements
      return 10;
    } else if (dR <= 1.0 * dL) {
      // 81 Subelements
      return 9;
    } else if (dR <= 2.0 * dL) {
      // 64 Subelements
      return 8;
    } else if (dR <= 5.0 * dL) {
      // 49 Subelements
      return 7;
    } else if (dR <= 10.0 * dL) {
      // 36 Subelements
      return 6;
    } else if (dR <= 20.0 * dL) {
      // 25 Subelements
      return 5;
    } else if (dR <= 50.0 * dL) {
      // 16 Subelements
      return 4;
    } else if (dR <= 100.0 * dL) {
      // 9 Subelements
      return 3;
    } else if (dR <= 150.0 * dL) {
      // 4 Subelements
      return 2;
    } else {
      // no Subelements
      return 1;
    }
  }

  /**
   * Initiates the integration matrices setting the size of each one on the
   * coefficientsMap.
   * 
   * @param coefficientsMap A hash map which will hold the integration
   *          coefficients.
   * @param integrations A hash map containing various id key tags to identify:
   *          what to integrate, which type of regular integration to perform,
   *          and where to store.
   * @param e The element to be integrated.
   * @param fs The fundamental solution.
   */
  private static void initMatrices(HashMap<String, IMatrix> coefficientsMap, HashMap<String, int[]> integrations,
      BemElement e, FundamentalSolution fs) {

    for (int r = 0; r < integrations.size(); r++) {

      int kernelkey = integrations.get(integrations.keySet().toArray()[r])[0];
      int typekey = integrations.get(integrations.keySet().toArray()[r])[1];

      IMatrix coefficients = fs.getKernelSize(kernelkey);

      switch (typekey) {

      case BemRegularIntegrator.KERNEL:
        break;

      case BemRegularIntegrator.SHAPE_KERNEL:
        coefficients.setSize(coefficients.getNumRow(), coefficients.getNumCol() * e.getIncidence().size());
        break;

      case BemRegularIntegrator.NORMAL_KERNEL:
        coefficients.setSize(coefficients.getNumRow(), coefficients.getNumRow());
        break;

      case BemRegularIntegrator.COORDINATE_KERNEL:
        coefficients.setSize(coefficients.getNumRow(),
            e.getAnalysisModel().getDominion() * e.getAnalysisModel().getDominion());
        break;

      default:
        throw new UnsupportedOperationException("Undefined regular integration type!");
      }

      coefficientsMap.put(integrations.keySet().toArray()[r].toString(), coefficients);

    }

  }

  /**
   * Considers the peculiarities of the various types of regular integrations.
   * 
   * @param typekey An id key tag for which type of regular integration been
   *          performed (see the static key integers defined in
   *          BemRegularIntegrator class).
   * @param coefficients The matrix to hold the integration coefficients.
   * @param kernel The kernel being integrated.
   * @param am The element's analysis model.
   * @param shapeFunction The integration point shape function values.
   * @param vNormal The integration point outward normal.
   * @param cartesianGaussPoint The integration point Cartesian coordinates.
   * @return The coefficients matrix.
   */
  private static IMatrix integrationType(int typekey, IMatrix coefficients, BemAnalysisModel am, IMatrix kernel,
      IVector shapeFunction, IVector vNormal, IPoint3d cartesianGaussPoint) {

    switch (typekey) {

    case BemRegularIntegrator.KERNEL:
      coefficients.add(kernel, 0, 0);
      break;

    case BemRegularIntegrator.SHAPE_KERNEL:
      for (int k = 0; k < shapeFunction.getSize(); k++) {
        coefficients.add(kernel.scale2(shapeFunction.getElement(k)), 0, kernel.getNumCol() * k);
      }
      break;
    case BemRegularIntegrator.NORMAL_KERNEL:
      coefficients.add(kernel.mul2(am.getDisplacementGradientNMatrix(vNormal)));
      break;

    case BemRegularIntegrator.COORDINATE_KERNEL:
      coefficients.add(kernel.mul2(am.getDisplacementGradientXMatrix(cartesianGaussPoint.getCoords())));
      break;

    default:
      throw new UnsupportedOperationException("Undefined regular integration type!");
    }

    return coefficients;

  }

  @Override
  public IMatrix integrate(int key, BemElement e, BemNode cp, FundamentalSolution fs) {
    throw new UnsupportedOperationException("Regular integration not allowed.");
  }

}
