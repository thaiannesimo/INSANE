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
import br.ufmg.dees.insane.model.femmodel.element.FrameElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementArea;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.ElementVolume;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing a shape in one dimension and cartesian coordinates.
 *
 * @author Flavio Fonseca, Roque Pitangueira
 * @since September 2003, last modified August 2007
 */
public abstract class CCSUnidimensional extends CartesianCoordsShape implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Returns the lenght of an 1D element.
   * 
   * @param cN A matrix containing the nodal cartesian coordinates of the
   *          initial and final nodes
   * @return the length of the 1D element (ex.: FrameElement)
   */
  protected double getLenght(IMatrix cN) {
    IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
    IPoint3d point2 = new IPoint3d(cN.getElement(1, 0), cN.getElement(1, 1), cN.getElement(1, 2));
    double length = point1.distance(point2);
    return length;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getNaturalNodalCoords() {
    IMatrix natCoords = new IMatrix(1, 2);
    natCoords.setElement(0, 0, -1);
    natCoords.setElement(0, 1, 1);
    return natCoords;
  }

  /**
   * Returs an IPoint3d containing the cartesian coordinates corresponding to
   * the specified natural coordinates.
   * 
   * @param natCoords The natural coords
   * @param cN A matrix containing the nodal cartesian coordinates of the
   *          initial and final nodes
   * @return the cartesian coordinates
   */
  private IPoint3d getCartesianCoords(double[] natCoords, IMatrix cN) {
    IPoint3d cc = new IPoint3d();
    cc.setX((1 + natCoords[0]) * getLenght(cN) / 2);
    return cc;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getShapeFunction(double[] g, IMatrix cn) {
    IPoint3d pt = this.getCartesianCoords(g, cn);
    return this.getShapeFunction(pt, cn);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cn) {
    IPoint3d pt = this.getCartesianCoords(g, cn);
    return this.getDerivedShapeFunction(pt, cn);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getSecondDerivedShapeFunction(double[] g, IMatrix cn) {
    IPoint3d pt = this.getCartesianCoords(g, cn);
    return this.getSecondDerivedShapeFunction(pt, cn);
  }

  /** {@inheritDoc} */
  @Override
  public int[] getDerivedIntegrationOrder() {
    int[] a = { 2 };
    return a;
  }

  /** {@inheritDoc} */
  @Override
  public int getIntegrationOrder() {
    return 2;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<ElementArea> getAreas(ArrayList<ElementNode> incidence) {
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<ElementLine> getLines(ArrayList<ElementNode> incidence) {
    ArrayList<ElementLine> lines = new ArrayList<ElementLine>();
    ElementLine l = new ElementLine();
    l.setNodes(incidence);
    l.setShape(this.getLineShape());
    lines.add(l);
    return lines;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<ElementVolume> getVolumes(ArrayList<ElementNode> incidence) {
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public Element getElement() {
    return new FrameElement();
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(Element elm) {
    if (elm instanceof FrameElement) {
      return true;
    }
    return false;
  }

}
