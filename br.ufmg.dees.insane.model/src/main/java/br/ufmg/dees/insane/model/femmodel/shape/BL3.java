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
 * A class representing a shape function for L3 discontinuous elements. When
 * lambda = 1.0 behave as continuous. OBS. Nodes numbered differently from L3.
 * 
 * @since June 2011
 */
public class BL3 extends L3 implements SubElementable, Serializable {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  public String getType() {
    return "BL3";
  }

  /** {@inheritDoc} */
  public IVector getShapeFunction(double[] g, IMatrix cN) {

    return getShapeFunction(g, cN, new double[] { 1.0, 1.0 });

  }

  /** {@inheritDoc} */
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {

    return getDerivedShapeFunction(g, cN, new double[] { 1.0, 1.0 });

  }

  /** {@inheritDoc} */
  public IVector getShapeFunction(double[] g, IMatrix cN, double[] lb) {

    double xi = g[0];

    double d1 = lb[0];
    double d2 = lb[1];

    IVector n = new IVector(3);

    n.setElement(0, (xi * (xi - d2)) / (d1 * (d1 + d2)));
    n.setElement(1, (xi * (xi + d1)) / (d2 * (d1 + d2)));
    n.setElement(2, ((xi + d1) * (d2 - xi)) / (d1 * d2));

    return (n);

  }

  /** {@inheritDoc} */
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN, double[] lb) {

    double xi = g[0];

    double d1 = lb[0];
    double d2 = lb[1];

    IMatrix dl = new IMatrix(1, 3);

    dl.setElement(0, 0, (2.0 * xi - d2) / (d1 * (d1 + d2)));
    dl.setElement(0, 1, (2.0 * xi + d1) / (d2 * (d1 + d2)));
    dl.setElement(0, 2, (d2 - d1 - 2.0 * xi) / (d1 * d2));

    return (dl);

  }

  /** {@inheritDoc} */
  public IMatrix getNaturalNodalCoords() {

    IMatrix natCoords = new IMatrix(1, 3);

    natCoords.setElement(0, 0, -1);
    natCoords.setElement(0, 1, +1);
    natCoords.setElement(0, 2, 0.0);

    return natCoords;

  }

  /** {@inheritDoc} */
  public IMatrix getNaturalNodalCoords(double[] lb) {

    double d1 = lb[0];
    double d2 = lb[1];

    IMatrix natCoords = new IMatrix(1, 3);

    // xi1
    natCoords.setElement(0, 0, -d1);
    natCoords.setElement(0, 1, +d2);
    natCoords.setElement(0, 2, 0.0);

    return natCoords;

  }

  /** {@inheritDoc} */
  public Shape getSubElementShape() {
    throw new UnsupportedOperationException((Thread.currentThread().getStackTrace())[1].getMethodName());
  }

  /** {@inheritDoc} */
  public double[] getNaturalCoordsArrayToMakeSubElements(int n, double[] lb) {
    throw new UnsupportedOperationException((Thread.currentThread().getStackTrace())[1].getMethodName());
  }

  /** {@inheritDoc} */
  public ArrayList<double[][]> getSubElementsNodesNaturalCoordinates(int n, double[] lb) {
    throw new UnsupportedOperationException((Thread.currentThread().getStackTrace())[1].getMethodName());
  }

  /** {@inheritDoc} */
  public Shape getBoundaryShape() {
    throw new UnsupportedOperationException((Thread.currentThread().getStackTrace())[1].getMethodName());
  }

  /** {@inheritDoc} */
  public ArrayList<double[][]> getOuterBoundaryNodesNaturalCoordinates(int n, double[] lb) {
    throw new UnsupportedOperationException((Thread.currentThread().getStackTrace())[1].getMethodName());
  }

  /** {@inheritDoc} */
  public NaturalCoordsShape getLineShape() {
    return new BL3();
  }

  /** {@inheritDoc} */
  public NaturalCoordsShape getAreaShape() {
    return new BL3();
  }

  /** {@inheritDoc} */
  public NaturalCoordsShape getVolumeShape() {
    return new BL3();
  }

  /** {@inheritDoc} */
  public ArrayList<double[][]> getSubElementsNodesNaturalCoordinatesForConstElem() {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  public ArrayList<double[][]> getOuterBoundaryNodesNaturalCoordinatesForConstElem() {
    // TODO Auto-generated method stub
    return null;
  }

}
