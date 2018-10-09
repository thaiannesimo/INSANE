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

package br.ufmg.dees.insane.model.femmodel.shape;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing a shape function for the SET3 element.
 * @author Filipe Emanuel, Rodrigo Peixoto
 * @since April 2013
 */
public class BT3 extends NcsTriangular implements SubElementable, Serializable {

  private static final long serialVersionUID = 1L;

  @Override
  public String getType() {
    return "BT3";
  }

  @Override
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {

    return getDerivedShapeFunction(g, cN, new double[] { 0.0, 0.0, 0.0 });

  }

  @Override
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN, double[] lb) {

    double d1 = lb[0];
    double d2 = lb[1];
    double d3 = lb[2];

    double c = 1.0 - d1 - d2 - d3;

    IMatrix dl = new IMatrix(2, 3);

    // dN/dxi1
    dl.setElement(0, 0, 1.0 / c);
    dl.setElement(0, 1, 0.0);
    dl.setElement(0, 2, -1.0 / c);

    // dN/dxi2
    dl.setElement(1, 0, 0.0);
    dl.setElement(1, 1, 1.0 / c);
    dl.setElement(1, 2, -1.0 / c);

    return (dl);

  }

  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN, double[] lb) {

    return getShapeFunction(g, lb);

  }

  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN) {
    double a = g[0];
    double b = g[1];

    IVector n = new IVector(3);

    double n0 = (a);
    double n1 = (b);
    double n2 = (1 - a - b);

    n.setElement(0, n0);
    n.setElement(1, n1);
    n.setElement(2, n2);

    return (n);
  }

  /**
   * getShapeFunction.
   * @param g g
   * @param lb lb
   * @return IVector
   */
  public IVector getShapeFunction(double[] g, double[] lb) {

    double xi1 = g[0];
    double xi2 = g[1];

    double d1 = lb[0];
    double d2 = lb[1];
    double d3 = lb[2];

    double c = 1.0 - d1 - d2 - d3;

    IVector n = new IVector(3);

    n.setElement(0, (xi1 - d1) / c);
    n.setElement(1, (xi2 - d2) / c);
    n.setElement(2, (1.0 - xi1 - xi2 - d3) / c);

    return (n);

  }

  @Override
  public Shape getSubElementShape() {
    return new BT3();
  }

  @Override
  public Shape getBoundaryShape() {
    return new BL2();
  }

  @Override
  public int getNumberOfNaturalCoords() {
    return 2;
  }

  /**
   * getListOfSubElementsTransformationMatrices.
   * @param n n
   * @param lb lb
   * @return ArrayList
   */
  public ArrayList<IMatrix> getListOfSubElementsTransformationMatrices(int n, double[] lb) {

    // This method creates transformation matrices for subelements in regular
    // integrations.
    // (n * n) is the number of subelements.

    ArrayList<IMatrix> subElementsTransfMatrices = new ArrayList<IMatrix>();

    ArrayList<double[]> previousRowOfPoints = new ArrayList<double[]>();
    ArrayList<double[]> currentRowOfPoints = new ArrayList<double[]>();

    double[] g = new double[2];
    g[0] = 0.0;
    g[1] = 0.0;

    currentRowOfPoints.add(g);

    for (int i = 0; i < n; i++) {

      previousRowOfPoints.clear();
      previousRowOfPoints.addAll(currentRowOfPoints);
      currentRowOfPoints.clear();

      double xi1Num = i + 1;

      for (int k = 0; k < (i + 2); k++) {

        double kl = k;
        double[] gl = new double[2];
        gl[0] = xi1Num / n;
        gl[1] = kl / n;
        currentRowOfPoints.add(gl);
        xi1Num = xi1Num - 1.0;

      }

      for (int j = 0; j < previousRowOfPoints.size(); j++) {

        IMatrix m1 = new IMatrix(3, 3);

        IVector v0 = this.getShapeFunction(currentRowOfPoints.get(j), lb);
        IVector v1 = this.getShapeFunction(currentRowOfPoints.get(j + 1), lb);
        IVector v2 = this.getShapeFunction(previousRowOfPoints.get(j), lb);

        m1.setColumn(0, v0);
        m1.setColumn(1, v1);
        m1.setColumn(2, v2);

        subElementsTransfMatrices.add(m1);

        if (j < previousRowOfPoints.size() - 1) {

          IMatrix m2 = new IMatrix(3, 3);

          IVector v3 = this.getShapeFunction(currentRowOfPoints.get(j + 1), lb);
          IVector v4 = this.getShapeFunction(previousRowOfPoints.get(j + 1), lb);
          IVector v5 = this.getShapeFunction(previousRowOfPoints.get(j), lb);

          m2.setColumn(0, v3);
          m2.setColumn(1, v4);
          m2.setColumn(2, v5);

          subElementsTransfMatrices.add(m2);

        }

      }

    }

    return subElementsTransfMatrices;

  }

  @Override
  public IMatrix getNaturalNodalCoords() {
    IMatrix natCoords = new IMatrix(2, 3);

    // coordenadas naturais de xi_1
    natCoords.setElement(0, 0, 1);
    natCoords.setElement(0, 1, 0);
    natCoords.setElement(0, 2, 0);

    // coordenadas naturais de xi_2
    natCoords.setElement(1, 0, 0);
    natCoords.setElement(1, 1, 1);
    natCoords.setElement(1, 2, 0);

    return natCoords;
  }

  @Override
  public IMatrix getNaturalNodalCoords(double[] lb) {
    return getNaturalNodalCoords();
  }

  @Override
  public int getIntegrationOrder() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public int[] getDerivedIntegrationOrder() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public int getNumberOfNodes() {
    return 3;
  }

  @Override
  public NaturalCoordsShape getLineShape() {
    return new BL2();
  }

  @Override
  public NaturalCoordsShape getAreaShape() {
    return new BT3();
  }

  @Override
  public NaturalCoordsShape getVolumeShape() {
    return new BT3();
  }

  @Override
  public double[] getNaturalCoordsArrayToMakeSubElements(int n, double[] lb) {
    throw new UnsupportedOperationException((Thread.currentThread().getStackTrace())[1].getMethodName());
  }

  @Override
  public ArrayList<double[][]> getSubElementsNodesNaturalCoordinates(int n, double[] lb) {
    throw new UnsupportedOperationException((Thread.currentThread().getStackTrace())[1].getMethodName());
  }

  @Override
  public ArrayList<double[][]> getOuterBoundaryNodesNaturalCoordinates(int n, double[] lb) {
    throw new UnsupportedOperationException((Thread.currentThread().getStackTrace())[1].getMethodName());
  }

  @Override
  public ArrayList<double[][]> getSubElementsNodesNaturalCoordinatesForConstElem() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<double[][]> getOuterBoundaryNodesNaturalCoordinatesForConstElem() {
    // TODO Auto-generated method stub
    return null;
  }
  
  @Override
  public int getMaxPolynomialOrder() {
    return 1;
  }

}