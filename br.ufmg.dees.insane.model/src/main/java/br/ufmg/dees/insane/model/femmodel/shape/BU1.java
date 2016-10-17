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

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementArea;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.ElementVolume;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing a shape function for one node elements.
 * 
 * @since October 2012
 */
public class BU1 extends NaturalCoordsShape implements SubElementable, Serializable {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  public String getType() {
    return "BU1";
  }

  /** {@inheritDoc} */
  public IVector getShapeFunction(double[] g, IMatrix cN) {

    IVector n = new IVector(1);

    n.setElement(0, 1.0);

    return (n);

  }

  /** {@inheritDoc} */
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {

    IMatrix dl = new IMatrix(1, 1);

    dl.setElement(0, 0, 0.0);

    return (dl);

  }

  /** {@inheritDoc} */
  public IMatrix getNaturalNodalCoords() {

    IMatrix natCoords = new IMatrix(1, 1);

    natCoords.setElement(0, 0, 1);

    return natCoords;

  }

  /** {@inheritDoc} */
  public IMatrix getNaturalNodalCoords(double[] lb) {

    return getNaturalNodalCoords();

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
    return new BU1();
  }

  /** {@inheritDoc} */
  public NaturalCoordsShape getAreaShape() {
    return new BU1();
  }

  /** {@inheritDoc} */
  public NaturalCoordsShape getVolumeShape() {
    return new BU1();
  }

  /** {@inheritDoc} */
  public int getNumberOfNodes() {
    return 0;
  }

  /** {@inheritDoc} */
  public int getIntegrationOrder() {
    return 0;
  }

  /** {@inheritDoc} */
  public int getNumberOfNaturalCoords() {
    return 0;
  }

  @Override
  public IMatrix getIntegrationPointsNaturalCoords() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIntegrationPointsNaturalCoords(int integrationOrder) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getIntegrationPointsWeights() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getIntegrationPointsWeights(int integrationOrder) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getSecondDerivedShapeFunction(double[] g, IMatrix cN) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public int[] getDerivedIntegrationOrder() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ElementLine> getLines(ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ElementArea> getAreas(ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ElementVolume> getVolumes(ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public Element getElement() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isCombinable(Element a) {
    // TODO Auto-generated method stub
    return false;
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
