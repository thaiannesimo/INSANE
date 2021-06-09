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
import br.ufmg.dees.insane.model.femmodel.shape.BH20;
import br.ufmg.dees.insane.model.femmodel.shape.BH8;
import br.ufmg.dees.insane.model.femmodel.shape.BL1;
import br.ufmg.dees.insane.model.femmodel.shape.BL2;
import br.ufmg.dees.insane.model.femmodel.shape.BL3;
import br.ufmg.dees.insane.model.femmodel.shape.BQ4;
import br.ufmg.dees.insane.model.femmodel.shape.BQ8;
import br.ufmg.dees.insane.model.femmodel.shape.BU1;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class which responsible for the regular integration.
 * @author Filipe Emanuel
 * @since August 2012
 */
public class BemRegularIntegrator extends BemIntegrator {

  private static double subdivisionFactor = 1;

  // (* Types of regular integrations available. *)
  public static final int KERNEL = 0;
  public static final int SHAPE_KERNEL = 1;
  public static final int NORMAL_KERNEL = 2;
  public static final int COORDINATE_KERNEL = 3;

  @Override
  public void integrate(HashMap<String, IMatrix> coefficientsMap, String kernelKey, int[] kernelToIntegrate, BemElement e, BemNode cp, FundamentalSolution fs) {

    HashMap<String, int[]> integrations = new HashMap<String, int[]>();
    integrations.put(kernelKey, kernelToIntegrate);

    integrate(coefficientsMap, integrations, e, cp, 12, fs);

  }

  /**
   * Evaluates BEM regular integrations.
   * @param coefficientsMap A hash map to hold the integration coefficients.
   * @param integrations A hash map containing various id key tags to identify: what to integrate, which type of regular
   *          integration to perform, and where to store.
   * @param e The element to be integrated.
   * @param cp The collocation node.
   * @param io The integration order to be used.
   * @param fs The fundamental solution.
   */
  public static void integrate(HashMap<String, IMatrix> coefficientsMap, HashMap<String, int[]> integrations, BemElement e, BemNode cp, int io, FundamentalSolution fs) {

    ArrayList<double[]> gaussPoints = new ArrayList<double[]>();
    ArrayList<Double> gaussWeights = new ArrayList<Double>();

    initMatrices(coefficientsMap, integrations, e, fs);

    BemAnalysisModel analysisModel = (BemAnalysisModel) e.getAnalysisModel();
    Shape gShape = e.getGeometricShape();
    Shape shape = e.getShape();
    double[] lb = e.getShiftLambda();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    HashMap<String, Double> materialvalues = cp.getDgn().getMaterial().getMaterialValues();

    // (* Number of subelements: 1D = nse; 2D = nse * nse; 3D = nse * nse * nse.
    // *)
//    int nse = getNumberOfSubElements(e, cp);
    int nse = getNumberOfSubElements2(io, e, cp);     // new criterion, based on Eberwien et al (2005).

    ArrayList<IMatrix> subelements = getSubelementsNaturalCoordsLimits(gShape, nse);

    for (int j = 0; j < subelements.size(); j++) {

      IntegrationPoint.fillArrayWithIntegrationPoints(gShape.getNumberOfNaturalCoords(), io, IntegrationPoint.GAUSS, gaussPoints, gaussWeights);

      IMatrix subelementLimits = subelements.get(j);

      for (int i = 0; i < gaussPoints.size(); i++) {

        double[] gaussPoint = gaussPoints.get(i);
        double gaussWeight = gaussWeights.get(i);

        double subelementJac = getSubelementJacobian(e, subelementLimits, gaussPoint);
        transformSubelementNatCoordsToElementNatCoords(e, subelementLimits, gaussPoint);

        IVector shapeFunction = shape.getShapeFunction(gaussPoint, cartesianNodalCoordsMatrix, lb);
        IMatrix derivedShapeFunction = gShape.getDerivedShapeFunction(gaussPoint, cartesianNodalCoordsMatrix, lb);
        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
        IVector vNormal = e.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);

        IPoint3d cartesianGaussPoint = new IPoint3d(e.getCartesianPointCoords(gaussPoint, lb).toDoubleArray());

        for (int r = 0; r < integrations.size(); r++) {

          int kernelkey = integrations.get(integrations.keySet().toArray()[r])[0];
          int typekey = integrations.get(integrations.keySet().toArray()[r])[1];
          IMatrix coefficients = coefficientsMap.get(integrations.keySet().toArray()[r].toString());

          IMatrix kernel = fs.getKernel(kernelkey, cp.getPoint(), cartesianGaussPoint, vNormal, materialvalues);
          kernel.scale(jac * subelementJac * gaussWeight);

          integrationType(typekey, coefficients, analysisModel, kernel, shapeFunction, vNormal, cartesianGaussPoint);

        }
      }
    }
  }

  @Override
  public IMatrix integrate(int key, BemElement e, BemNode cp, FundamentalSolution fs) {
    throw new UnsupportedOperationException("Regular integration not allowed.");
  }

  /**
   * This method transforms the local subelement natural coordinates of a point to the corresponding original element's
   * natural coordinates.
   * @param e The BemElement which is being integrated.
   * @param subelementLimits An IMatrix with the limits of the subelement in the original natural coordinates system.
   * @param originalNaturalCoordinate The coordinate of the integration point in the original natural coordinates
   *          system.
   */
  private static void transformSubelementNatCoordsToElementNatCoords(BemElement e, IMatrix subelementLimits, double[] originalNaturalCoordinate) {

    if (!(e.getGeometricShape() instanceof BU1)) {

      for (int i = 0; i < originalNaturalCoordinate.length; i++) {

        double k1 = (subelementLimits.getElement(i, 1) - subelementLimits.getElement(i, 0)) / 2.0;
        double k2 = (subelementLimits.getElement(i, 1) + subelementLimits.getElement(i, 0)) / 2.0;

        originalNaturalCoordinate[i] = k1 * originalNaturalCoordinate[i] + k2;

      }

    }

  }

  /**
   * Get the subelement jacobian relating original natural coordinates to subelement's local natural coordinates.
   * @param e The BemElement which is being integrated.
   * @param subelementLimits An IMatrix with the limits of the subelement in the original natural coordinates system.
   * @param originalNaturalCoordinate The coordinate of the integration point in the original natural coordinates
   *          system.
   * @return A double (the jacobian).
   */
  private static double getSubelementJacobian(BemElement e, IMatrix subelementLimits, double[] originalNaturalCoordinate) {

    double jac = 1.0;

    if (!(e.getGeometricShape() instanceof BU1)) {

      for (int i = 0; i < subelementLimits.getNumRow(); i++) {

        jac = jac * 0.5 * (subelementLimits.getElement(i, 1) - subelementLimits.getElement(i, 0));

      }

    }

    return jac;
  }

  /**
   * Get an array of matrices which contains informations about subelements limits in the original natural coordinates
   * system.
   * @param shape The shape of the element being integrated.
   * @param nse The number of subelements.
   * @return An array of matrices.
   */
  private static ArrayList<IMatrix> getSubelementsNaturalCoordsLimits(Shape shape, int nse) {

    ArrayList<IMatrix> subElementsMatrices = new ArrayList<IMatrix>();

    if (shape instanceof BU1) {

      IMatrix subelementMatrix = new IMatrix(1, 1);
      subelementMatrix.setElement(0, 0, 1.0);
      subElementsMatrices.add(subelementMatrix);

    }

    if (shape instanceof BL1 || shape instanceof BL2 || shape instanceof BL3) {

      double a = 0.0;
      double b = -1.0;

      for (int i = 0; i < nse; i++) {

        a = b;
        b = b + (2.0 / nse);

        IMatrix subelementMatrix = new IMatrix(1, 2);
        subelementMatrix.setElement(0, 0, a);
        subelementMatrix.setElement(0, 1, b);

        subElementsMatrices.add(subelementMatrix);

      }

    }

    if (shape instanceof BQ4 || shape instanceof BQ8) {

      double a1 = 0.0;
      double b1 = -1.0;

      for (int i = 0; i < nse; i++) {

        a1 = b1;
        b1 = b1 + (2.0 / nse);

        double a2 = 0.0;
        double b2 = -1.0;

        for (int j = 0; j < nse; j++) {

          a2 = b2;
          b2 = b2 + (2.0 / nse);

          IMatrix subelementMatrix = new IMatrix(2, 2);
          subelementMatrix.setElement(0, 0, a1);
          subelementMatrix.setElement(0, 1, b1);
          subelementMatrix.setElement(1, 0, a2);
          subelementMatrix.setElement(1, 1, b2);

          subElementsMatrices.add(subelementMatrix);

        }

      }

    }

    if (shape instanceof BH8 || shape instanceof BH20) {

      double a1 = 0.0;
      double b1 = -1.0;

      for (int i = 0; i < nse; i++) {

        a1 = b1;
        b1 = b1 + (2.0 / nse);

        double a2 = 0.0;
        double b2 = -1.0;

        for (int j = 0; j < nse; j++) {

          a2 = b2;
          b2 = b2 + (2.0 / nse);

          double a3 = 0.0;
          double b3 = -1.0;

          for (int k = 0; k < nse; k++) {

            a3 = b3;
            b3 = b3 + (2.0 / nse);

            IMatrix subelementMatrix = new IMatrix(3, 2);
            subelementMatrix.setElement(0, 0, a1);
            subelementMatrix.setElement(0, 1, b1);
            subelementMatrix.setElement(1, 0, a2);
            subelementMatrix.setElement(1, 1, b2);
            subelementMatrix.setElement(2, 0, a3);
            subelementMatrix.setElement(2, 1, b3);

            subElementsMatrices.add(subelementMatrix);

          }

        }

      }

    }

    return subElementsMatrices;
  }

  /**
   * Get the number of subelements for numerical integration.
   * @param e The element being integrated.
   * @param cp The collocation point (a BemNode).
   * @return An int as the number of subelements.
   */
  private static int getNumberOfSubElements(BemElement e, BemNode cp) {

    double dL = e.getElementMeanLengthOfSides();
    double dR = e.getMinDistanceToAnIncidenceOrBoundaryPoint(cp.getPoint());

    if (subdivisionFactor == 0) {
      return 1;
    }

    if (dR <= 0.001 * dL) {
      return 7;
    } else if (dR <= 0.01 * dL) {
      return 6;
    } else if (dR <= 0.1 * dL) {
      return 5;
    } else if (dR <= 1.0 * dL) {
      return 4;
    } else if (dR <= 10.0 * dL) {
      return 3;
    } else if (dR <= 100.0 * dL) {
      return 2;
    } else {
      return 1;
    }

    // Esquema proposto prof. Rodrigo
//    if (dR <= 0.001 * dL) {
//      return 4;
//    } else if (dR <= 0.01 * dL) {
//      return 3;
//    } else if (dR <= 0.1 * dL) {
//      return 2;
//    } else if (dR <= 1.0 * dL) {
//      return 1;
//    } else if (dR <= 10.0 * dL) {
//      return 1;
//    } else if (dR <= 100.0 * dL) {
//      return 1;
//    } else {
//      return 1;
//    }
    
    
    // Esquema alterado 05jun21
//  if (dR <= 0.001 * dL) {
//    return 30;
//  } else if (dR <= 0.01 * dL) {
//    return 20;
//  } else if (dR <= 0.1 * dL) {
//    return 10;
//  } else if (dR <= 1.0 * dL) {
//    return 4;
//  } else if (dR <= 10.0 * dL) {
//    return 1;
//  } else if (dR <= 100.0 * dL) {
//    return 1;
//  } else {
//    return 1;
//  }
  
  }
    
  /**
   * Get the number of subelements for numerical integration. This is an adaptation for the
   * Eberwin et al (2005) criterion, where the number of subelements times dR/dL have to be
   * greater than a constant (given in Table 2, for a given Gauss order) to ensure integration
   * results with error lower than 10^-3.
   * @param io
   * @param e
   * @param cp
   * @return
   */
  private static int getNumberOfSubElements2(int io, BemElement e, BemNode cp) {

    double dL = e.getElementMeanLengthOfSides();
    double dR = e.getMinDistanceToAnIncidenceOrBoundaryPoint(cp.getPoint());
    int nse2 = 1;
    if (subdivisionFactor == 0) {
      return 1;
    }
    if (io == 6) {
      nse2 = (int) Math.ceil( 1.01772 / (dR/dL) );    // 1.01772 from Table 2, Eberwien et al (2005), for O(1/r2), Gauss order = 6
    } else if (io >= 12) {
      nse2 = (int) Math.ceil( 0.24490 / (dR/dL) );    // 0.24490 from Table 2, Eberwien et al (2005), for O(1/r2), Gauss order = 12
    }
    if (nse2 > 30) {                                 // limitate max. number os subelements arbitrarily as 30
      return 30;
    }
    if (nse2 == 0) {                                  // for CPV contributionForDiagonalTermsBoundaryNodes
      return 24;
    }
    
    return nse2;
  }

  
  private static void elseif(boolean b) {
    // TODO Auto-generated method stub
    
  }

  /**
   * Initiates the integration matrices setting the size of each one on the coefficientsMap.
   * @param coefficientsMap A hash map which will hold the integration coefficients.
   * @param integrations A hash map containing various id key tags to identify: what to integrate, which type of regular
   *          integration to perform, and where to store.
   * @param e The element to be integrated.
   * @param fs The fundamental solution.
   */
  private static void initMatrices(HashMap<String, IMatrix> coefficientsMap, HashMap<String, int[]> integrations, BemElement e, FundamentalSolution fs) {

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
          coefficients.setSize(coefficients.getNumRow(), e.getAnalysisModel().getDominion() * e.getAnalysisModel().getDominion());
          break;

        default:
          throw new UnsupportedOperationException("Undefined regular integration type!");
      }

      coefficientsMap.put(integrations.keySet().toArray()[r].toString(), coefficients);

    }

  }

  /**
   * Considers the peculiarities of the various types of regular integrations.
   * @param typekey An id key tag for which type of regular integration been performed (see the static key integers
   *          defined in BemRegularIntegrator class).
   * @param coefficients The matrix to hold the integration coefficients.
   * @param kernel The kernel being integrated.
   * @param am The element's analysis model.
   * @param shapeFunction The integration point shape function values.
   * @param vNormal The integration point outward normal.
   * @param cartesianGaussPoint The integration point Cartesian coordinates.
   * @return The coefficients matrix.
   */
  private static IMatrix integrationType(int typekey, IMatrix coefficients, BemAnalysisModel am, IMatrix kernel, IVector shapeFunction, IVector vNormal, IPoint3d cartesianGaussPoint) {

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

  /**
   * Set the regular integration subdivision factor subdivisionFactor.
   * @param n A int.
   */
  public static void setSubdivisionFactor(double n) {
    subdivisionFactor = n;
  }

}