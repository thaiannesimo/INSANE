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
import br.ufmg.dees.insane.model.femmodel.element.Tetrahedral;
import br.ufmg.dees.insane.model.femmodel.node.ElementArea;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.ElementVolume;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.numericalintegration.VolumeGaussPoint;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * A class representing the shape functions of tetrahedral C0 elements.
 * 
 * @author Samuel Penna & Roque Pitangueira
 * @since September 2007
 */
public abstract class NCSTetrahedral extends NaturalCoordsShape implements Serializable {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public IMatrix getSecondDerivedShapeFunction(double[] g, IMatrix cN) {
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getIntegrationPointsNaturalCoords() {

    IntegrationPoint ip = new VolumeGaussPoint();
    IMatrix ipMatrix = new IMatrix(4, this.getIntegrationOrder());
    for (int m = 0; m < (this.getIntegrationOrder()); m++) {
      ipMatrix.setElement(0, m, ip.getCoord(this.getIntegrationOrder() - 1, 4 * m));
      ipMatrix.setElement(1, m, ip.getCoord(this.getIntegrationOrder() - 1, 4 * m + 1));
      ipMatrix.setElement(2, m, ip.getCoord(this.getIntegrationOrder() - 1, 4 * m + 2));
      ipMatrix.setElement(3, m, ip.getCoord(this.getIntegrationOrder() - 1, 4 * m + 3));
    }
    return ipMatrix;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getIntegrationPointsNaturalCoords(int intOrder) {

    IntegrationPoint ip = new VolumeGaussPoint();
    IMatrix ipMatrix = new IMatrix(4, intOrder);
    for (int m = 0; m < (intOrder); m++) {
      ipMatrix.setElement(0, m, ip.getCoord(intOrder - 1, 4 * m));
      ipMatrix.setElement(1, m, ip.getCoord(intOrder - 1, 4 * m + 1));
      ipMatrix.setElement(2, m, ip.getCoord(intOrder - 1, 4 * m + 2));
      ipMatrix.setElement(3, m, ip.getCoord(intOrder - 1, 4 * m + 3));
    }
    return ipMatrix;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getIntegrationPointsWeights() {
    IntegrationPoint ip = new VolumeGaussPoint();
    IVector weight = new IVector(this.getIntegrationOrder());
    for (int m = 0; m < (this.getIntegrationOrder()); m++) {
      weight.setElement(m, ip.getWeight(this.getIntegrationOrder() - 1, m));
    }
    return weight;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getIntegrationPointsWeights(int intOrder) {
    IntegrationPoint ip = new VolumeGaussPoint();
    IVector weight = new IVector(intOrder);
    for (int m = 0; m < (intOrder); m++) {
      weight.setElement(m, ip.getWeight(intOrder - 1, m));
    }
    return weight;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<ElementVolume> getVolumes(ArrayList<ElementNode> incidence) {
    ArrayList<ElementVolume> volume = new ArrayList<ElementVolume>();
    ElementVolume v = new ElementVolume();
    v.setNodes(incidence);
    v.setShape(this);
    volume.add(v);
    return volume;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<ElementArea> getAreas(ArrayList<ElementNode> incidence) {
    ArrayList<ElementArea> areas = new ArrayList<ElementArea>(4);
    for (int i = 0; i < 4; i++) {
      areas.add(new ElementArea());
    }
    areas.get(0).setNodes(this.getNodesOfA1(incidence));
    areas.get(1).setNodes(this.getNodesOfA2(incidence));
    areas.get(2).setNodes(this.getNodesOfA3(incidence));
    areas.get(3).setNodes(this.getNodesOfA4(incidence));

    NaturalCoordsShape areaShape = (NaturalCoordsShape) this.getAreaShape();
    Iterator<ElementArea> it = areas.iterator();
    while (it.hasNext()) {
      ElementArea area = it.next();
      area.setShape(areaShape);
    }
    return areas;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<ElementLine> getLines(ArrayList<ElementNode> incidence) {
    ArrayList<ElementLine> lines = new ArrayList<ElementLine>(6);
    for (int i = 0; i < 6; i++) {
      lines.add(new ElementLine());
    }
    lines.get(0).setNodes(this.getNodesOfL1(incidence));
    lines.get(1).setNodes(this.getNodesOfL2(incidence));
    lines.get(2).setNodes(this.getNodesOfL3(incidence));
    lines.get(3).setNodes(this.getNodesOfL4(incidence));
    lines.get(4).setNodes(this.getNodesOfL5(incidence));
    lines.get(5).setNodes(this.getNodesOfL6(incidence));

    NaturalCoordsShape lineShape = (NaturalCoordsShape) this.getLineShape();
    Iterator<ElementLine> it = lines.iterator();
    while (it.hasNext()) {
      ElementLine line = it.next();
      line.setShape(lineShape);
    }
    return lines;
  }

  /**
   * 
   * @param incidence The incidence of the element.
   * @return nodes of A1
   */
  protected abstract ArrayList<ElementNode> getNodesOfA1(ArrayList<ElementNode> incidence);

  /**
   * 
   * @param incidence The incidence of the element.
   * @return nodes of A2
   */
  protected abstract ArrayList<ElementNode> getNodesOfA2(ArrayList<ElementNode> incidence);

  /**
   * 
   * @param incidence The incidence of the element.
   * @return nodes of A3
   */
  protected abstract ArrayList<ElementNode> getNodesOfA3(ArrayList<ElementNode> incidence);

  /**
   * 
   * @param incidence The incidence of the element.
   * @return nodes of A4
   */
  protected abstract ArrayList<ElementNode> getNodesOfA4(ArrayList<ElementNode> incidence);

  /**
   * 
   * @param incidence The incidence of the element.
   * @return nodes of L1
   */
  protected abstract ArrayList<ElementNode> getNodesOfL1(ArrayList<ElementNode> incidence);

  /**
   * 
   * @param incidence The incidence of the element.
   * @return nodes of L2
   */
  protected abstract ArrayList<ElementNode> getNodesOfL2(ArrayList<ElementNode> incidence);

  /**
   * 
   * @param incidence The incidence of the element.
   * @return nodes of L3
   */
  protected abstract ArrayList<ElementNode> getNodesOfL3(ArrayList<ElementNode> incidence);

  /**
   * 
   * @param incidence The incidence of the element.
   * @return nodes of L4
   */
  protected abstract ArrayList<ElementNode> getNodesOfL4(ArrayList<ElementNode> incidence);

  /**
   * 
   * @param incidence The incidence of the element.
   * @return nodes of L5
   */
  protected abstract ArrayList<ElementNode> getNodesOfL5(ArrayList<ElementNode> incidence);

  /**
   * 
   * @param incidence The incidence of the element.
   * @return nodes of L6
   */
  protected abstract ArrayList<ElementNode> getNodesOfL6(ArrayList<ElementNode> incidence);

  /** {@inheritDoc} */
  @Override
  public Element getElement() {
    return new Tetrahedral();
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(Element elm) {
    if (elm instanceof Tetrahedral) {
      return true;
    }
    return false;
  }

}
