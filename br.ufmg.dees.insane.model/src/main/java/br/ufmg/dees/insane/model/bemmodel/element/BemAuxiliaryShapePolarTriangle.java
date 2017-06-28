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

package br.ufmg.dees.insane.model.bemmodel.element;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/**
 * An abstract class representing a parametric BEM DegenTriangle used for singular integration.
 * @since July 2012
 */
public class BemAuxiliaryShapePolarTriangle {

  private ArrayList<int[]> mElementLocalNodes;
  private double mdIntAngle;
  private double mdSecAngle;
  private double mdBasicLength;
  private double mdStartAngle;

  /**
   * Constructor.
   * @param iLocNd Singular node.
   * @param iTriN Number of degen shapes.
   */
  public BemAuxiliaryShapePolarTriangle(int iLocNd, int iTriN) {

    mElementLocalNodes = new ArrayList<int[]>(3);

    int[] n1 = { -1, -1 };
    int[] n2 = { 1, -1 };
    int[] n3 = { 1, 1 };
    int[] n4 = { -1, 1 };
    int[] n5 = { 0, -1 };
    int[] n6 = { 1, 0 };
    int[] n7 = { 0, 1 };
    int[] n8 = { -1, 0 };

    switch (iLocNd) {

      case 0:
        switch (iTriN) {
          case 1:
            mElementLocalNodes.add(0, n2);
            mElementLocalNodes.add(1, n3);
            mElementLocalNodes.add(2, n1);
            mdBasicLength = 2.;
            mdIntAngle = Math.PI / 4.;
            mdSecAngle = Math.PI / 2.;
            mdStartAngle = 0.;
            break;
          case 2:
            mElementLocalNodes.add(0, n3);
            mElementLocalNodes.add(1, n4);
            mElementLocalNodes.add(2, n1);
            mdBasicLength = Math.sqrt(8.);
            mdIntAngle = Math.PI / 4.;
            mdSecAngle = Math.PI / 4.;
            mdStartAngle = Math.PI / 4.;
            break;
          default:
            throw new UnsupportedOperationException("Operation not supported");
        }
        break;

      case 1:
        switch (iTriN) {
          case 1:
            mElementLocalNodes.add(0, n3);
            mElementLocalNodes.add(1, n4);
            mElementLocalNodes.add(2, n2);
            mdBasicLength = 2.;
            mdIntAngle = Math.PI / 4.;
            mdSecAngle = Math.PI / 2.;
            mdStartAngle = Math.PI / 2.;
            break;
          case 2:
            mElementLocalNodes.add(0, n4);
            mElementLocalNodes.add(1, n1);
            mElementLocalNodes.add(2, n2);
            mdBasicLength = Math.sqrt(8.);
            mdIntAngle = Math.PI / 4.;
            mdSecAngle = Math.PI / 4.;
            mdStartAngle = 3. * Math.PI / 4.;
            break;
          default:
            throw new UnsupportedOperationException("Operation not supported");
        }
        break;

      case 2:
        switch (iTriN) {
          case 1:
            mElementLocalNodes.add(0, n4);
            mElementLocalNodes.add(1, n1);
            mElementLocalNodes.add(2, n3);
            mdBasicLength = 2.;
            mdIntAngle = Math.PI / 4.;
            mdSecAngle = Math.PI / 2.;
            mdStartAngle = -Math.PI;
            break;
          case 2:
            mElementLocalNodes.add(0, n1);
            mElementLocalNodes.add(1, n2);
            mElementLocalNodes.add(2, n3);
            mdBasicLength = Math.sqrt(8.);
            mdIntAngle = Math.PI / 4.;
            mdSecAngle = Math.PI / 4.;
            mdStartAngle = -3. * Math.PI / 4.;
            break;
          default:
            throw new UnsupportedOperationException("Operation not supported");
        }
        break;

      case 3:
        switch (iTriN) {
          case 1:
            mElementLocalNodes.add(0, n1);
            mElementLocalNodes.add(1, n2);
            mElementLocalNodes.add(2, n4);
            mdBasicLength = 2.;
            mdIntAngle = Math.PI / 4.;
            mdSecAngle = Math.PI / 2.;
            mdStartAngle = -Math.PI / 2.;
            break;
          case 2:
            mElementLocalNodes.add(0, n2);
            mElementLocalNodes.add(1, n3);
            mElementLocalNodes.add(2, n4);
            mdBasicLength = Math.sqrt(8.);
            mdIntAngle = Math.PI / 4.;
            mdSecAngle = Math.PI / 4.;
            mdStartAngle = -Math.PI / 4.;
            break;
          default:
            throw new UnsupportedOperationException("Operation not supported");
        }
        break;

      case 4:
        switch (iTriN) {
          case 1:
            mElementLocalNodes.add(0, n4);
            mElementLocalNodes.add(1, n1);
            mElementLocalNodes.add(2, n5);
            mdBasicLength = Math.sqrt(5.);
            mdIntAngle = Math.acos(1. / mdBasicLength);
            mdSecAngle = Math.PI / 2. - mdIntAngle;
            mdStartAngle = Math.PI / 2. + mdSecAngle;
            break;
          case 2:
            mElementLocalNodes.add(0, n2);
            mElementLocalNodes.add(1, n3);
            mElementLocalNodes.add(2, n5);
            mdBasicLength = 1.;
            mdIntAngle = Math.acos(1. / Math.sqrt(5.));
            mdSecAngle = Math.PI / 2.;
            mdStartAngle = 0.;
            break;
          case 3:
            mElementLocalNodes.add(0, n3);
            mElementLocalNodes.add(1, n4);
            mElementLocalNodes.add(2, n5);
            mdBasicLength = Math.sqrt(5.);
            mdSecAngle = Math.acos(1. / mdBasicLength);
            mdStartAngle = mdSecAngle;
            mdIntAngle = Math.PI - 2. * mdSecAngle;
            break;
          default:
            throw new UnsupportedOperationException("Operation not supported");
        }
        break;

      case 5:
        switch (iTriN) {
          case 1:
            mElementLocalNodes.add(0, n1);
            mElementLocalNodes.add(1, n2);
            mElementLocalNodes.add(2, n6);
            mdBasicLength = Math.sqrt(5.);
            mdIntAngle = Math.acos(1. / mdBasicLength);
            mdSecAngle = Math.PI / 2. - mdIntAngle;
            mdStartAngle = -Math.PI + mdSecAngle;
            break;
          case 2:
            mElementLocalNodes.add(0, n3);
            mElementLocalNodes.add(1, n4);
            mElementLocalNodes.add(2, n6);
            mdBasicLength = 1.;
            mdIntAngle = Math.acos(1. / Math.sqrt(5.));
            mdSecAngle = Math.PI / 2.;
            mdStartAngle = Math.PI / 2.;
            break;
          case 3:
            mElementLocalNodes.add(0, n4);
            mElementLocalNodes.add(1, n1);
            mElementLocalNodes.add(2, n6);
            mdBasicLength = Math.sqrt(5.);
            mdSecAngle = Math.acos(1. / mdBasicLength);
            mdStartAngle = Math.PI / 2. + mdSecAngle;
            mdIntAngle = Math.PI - 2. * mdSecAngle;
            break;
          default:
            throw new UnsupportedOperationException("Operation not supported");
        }
        break;

      case 6:
        switch (iTriN) {
          case 1:
            mElementLocalNodes.add(0, n4);
            mElementLocalNodes.add(1, n1);
            mElementLocalNodes.add(2, n7);
            mdBasicLength = 1.;
            mdIntAngle = Math.acos(1. / Math.sqrt(5.));
            mdSecAngle = Math.PI / 2.;
            mdStartAngle = -Math.PI;
            break;
          case 2:
            mElementLocalNodes.add(0, n2);
            mElementLocalNodes.add(1, n3);
            mElementLocalNodes.add(2, n7);
            mdBasicLength = Math.sqrt(5.);
            mdIntAngle = Math.acos(1. / mdBasicLength);
            mdSecAngle = Math.PI / 2. - mdIntAngle;
            mdStartAngle = -mdIntAngle;
            break;
          case 3:
            mElementLocalNodes.add(0, n1);
            mElementLocalNodes.add(1, n2);
            mElementLocalNodes.add(2, n7);
            mdBasicLength = Math.sqrt(5.);
            mdSecAngle = Math.acos(1. / mdBasicLength);
            mdIntAngle = Math.PI - 2. * mdSecAngle;
            mdStartAngle = -(mdSecAngle + mdIntAngle);
            break;
          default:
            throw new UnsupportedOperationException("Operation not supported");
        }
        break;

      case 7:
        switch (iTriN) {
          case 1:
            mElementLocalNodes.add(0, n1);
            mElementLocalNodes.add(1, n2);
            mElementLocalNodes.add(2, n8);
            mdBasicLength = 1.;
            mdIntAngle = Math.acos(1. / Math.sqrt(5.));
            mdSecAngle = Math.PI / 2.;
            mdStartAngle = -Math.PI / 2.;
            break;
          case 2:
            mElementLocalNodes.add(0, n3);
            mElementLocalNodes.add(1, n4);
            mElementLocalNodes.add(2, n8);
            mdBasicLength = Math.sqrt(5.);
            mdIntAngle = Math.acos(1. / mdBasicLength);
            mdSecAngle = Math.PI / 2. - mdIntAngle;
            mdStartAngle = mdSecAngle;
            break;
          case 3:
            mElementLocalNodes.add(0, n2);
            mElementLocalNodes.add(1, n3);
            mElementLocalNodes.add(2, n8);
            mdBasicLength = Math.sqrt(5.);
            mdSecAngle = Math.acos(1. / mdBasicLength);
            mdIntAngle = Math.PI - 2. * mdSecAngle;
            mdStartAngle = -0.5 * mdIntAngle;
            break;
          default:
            throw new UnsupportedOperationException("Operation not supported");
        }
        break;

      default:
        throw new UnsupportedOperationException("Operation not supported");
    }

  }

  /**
   * getMappingFunctionValues.
   * @param rIntrCoords rIntrCoords
   * @return IVector
   */
  public IVector getMappingFunctionValues(double[] rIntrCoords) {

    IVector vMappingFunctionValues = new IVector(3);

    double dXsi = rIntrCoords[0];
    double dEta = rIntrCoords[1];

    double dPet = 1. + dEta;
    double dMet = 1. - dEta;
    double dPxs = 1. + dXsi;
    double dMxs = 1. - dXsi;

    vMappingFunctionValues.setElement(0, 0.25 * dPxs * dMet);
    vMappingFunctionValues.setElement(1, 0.25 * dPet * dPxs);
    vMappingFunctionValues.setElement(2, 0.50 * dMxs);

    return vMappingFunctionValues;

  }

  /**
   * getMappingFunctionDeriv.
   * @param rIntrCoords rIntrCoords
   * @return IMatrix
   */
  public IMatrix getMappingFunctionDeriv(double[] rIntrCoords) {

    IMatrix mMappingFunctionDeriv = new IMatrix(3, 2);

    double dXsi = rIntrCoords[0];
    double dEta = rIntrCoords[1];

    double dPet = 1. + dEta;
    double dMet = 1. - dEta;
    double dPxs = 1. + dXsi;

    mMappingFunctionDeriv.setElement(0, 0, 0.25 * dMet);
    mMappingFunctionDeriv.setElement(1, 0, 0.25 * dPet);
    mMappingFunctionDeriv.setElement(2, 0, -0.5);

    mMappingFunctionDeriv.setElement(0, 1, -0.25 * dPxs);
    mMappingFunctionDeriv.setElement(1, 1, 0.25 * dPxs);
    mMappingFunctionDeriv.setElement(2, 1, 0.0);

    return mMappingFunctionDeriv;

  }

  /**
   * getJacobian.
   * @param rIntrCoords rIntrCoords
   * @return double
   */
  public double getJacobian(double[] rIntrCoords) {

    IMatrix mJacobianMatrix = new IMatrix(2, 2);

    IMatrix mMappingFunctionDeriv = getMappingFunctionDeriv(rIntrCoords);

    IMatrix mLocalCoordinates = getAllLocalCoordinates();

    mJacobianMatrix.mul(mLocalCoordinates, mMappingFunctionDeriv);

    double jac = mJacobianMatrix.getElement(0, 0) * mJacobianMatrix.getElement(1, 1) - mJacobianMatrix.getElement(0, 1) * mJacobianMatrix.getElement(1, 0);

    return jac;

  }

  /**
   * getAllLocalCoordinates.
   * @return IMatrix
   */
  public IMatrix getAllLocalCoordinates() {
    IMatrix rLocalCoordinates = new IMatrix(2, 3);
    for (int i = 0; i < 3; ++i) {
      for (int j = 0; j < 2; ++j) {
        rLocalCoordinates.setElement(j, i, mElementLocalNodes.get(i)[j]);
      }
    }
    return rLocalCoordinates;
  }

  /**
   * getIntrPtByDegenTriangle.
   * @param rIntrCoords rIntrCoords
   * @return double[]
   */
  public double[] getIntrPtByDegenTriangle(double[] rIntrCoords) {

    IVector getMappingFunctionValues = getMappingFunctionValues(rIntrCoords);
    double dXsi = 0.0;
    double dEta = 0.0;

    for (int i = 0; i < 3; ++i) {
      dXsi = dXsi + getMappingFunctionValues.getElement(i) * mElementLocalNodes.get(i)[0];
      dEta = dEta + getMappingFunctionValues.getElement(i) * mElementLocalNodes.get(i)[1];
    }

    double[] intrPt = new double[2];
    intrPt[0] = dXsi;
    intrPt[1] = dEta;

    return intrPt;
  }

  /**
   * getIntrCoordOfLocNode.
   * @param iLocNod iLocNod
   * @return double[]
   */
  public double[] getIntrCoordOfLocNode(int iLocNod) {
    double[] intrPt = new double[2];
    intrPt[0] = mElementLocalNodes.get(iLocNod)[0];
    intrPt[1] = mElementLocalNodes.get(iLocNod)[1];
    return intrPt;
  }

  /**
   * getIntrPtByPolar.
   * @param dRho dRho
   * @param dTheta dTheta
   * @return double[]
   */
  public double[] getIntrPtByPolar(double dRho, double dTheta) {

    int[] vSing = mElementLocalNodes.get(2);
    double dXi0 = vSing[0] + dRho * Math.cos(mdStartAngle + dTheta);
    double dXi1 = vSing[1] + dRho * Math.sin(mdStartAngle + dTheta);

    double[] intrPt = new double[2];
    intrPt[0] = dXi0;
    intrPt[1] = dXi1;

    return intrPt;
  }

  /**
   * getRhoBar.
   * @param dTheta dTheta
   * @return double
   */
  public double getRhoBar(double dTheta) {
    assert (dTheta >= 0.);
    assert (dTheta <= Math.PI);
    double dRhoBar = mdBasicLength * Math.sin(mdSecAngle) / Math.sin(Math.PI - dTheta - mdSecAngle);
    return dRhoBar;
  }

  /**
   * getGlobalTheta.
   * @param dTheta dTheta
   * @return double
   */
  public double getGlobalTheta(double dTheta) {
    double dGlTheta = dTheta + mdStartAngle;
    if (dGlTheta > Math.PI) {
      dGlTheta -= 2 * Math.PI;
    }
    if (dGlTheta < -Math.PI) {
      dGlTheta += 2 * Math.PI;
    }
    return dGlTheta;
  }

  public double getIntegrationAngle() {
    return mdIntAngle;
  }

}