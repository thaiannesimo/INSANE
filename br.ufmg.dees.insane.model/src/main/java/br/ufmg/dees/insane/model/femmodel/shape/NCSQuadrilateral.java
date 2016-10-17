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
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.node.ElementArea;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.ElementVolume;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing the shape functions of quadrilateral C0 elements.
 * 
 * @author Samuel Penna & Roque Pitangueira
 * @since September 2007
 */
public abstract class NCSQuadrilateral extends NaturalCoordsShape implements Serializable {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public IMatrix getSecondDerivedShapeFunction(double[] g, IMatrix cN) {
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getIntegrationPointsNaturalCoords() {

    IntegrationPoint ip = new GaussPoint();
    IMatrix ipMatrix = new IMatrix(2, this.getIntegrationOrder() * this.getIntegrationOrder());
    int cont = 0;
    for (int m = 0; m < (this.getIntegrationOrder()); m++) {
      for (int q = 0; q < (this.getIntegrationOrder()); q++) {
        ipMatrix.setElement(0, cont, ip.getCoord(this.getIntegrationOrder() - 1, m));
        ipMatrix.setElement(1, cont, ip.getCoord(this.getIntegrationOrder() - 1, q));
        cont++;
      }
    }

    return ipMatrix;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getIntegrationPointsNaturalCoords(int intOrder) {

    IntegrationPoint ip = new GaussPoint();
    IMatrix ipMatrix = new IMatrix(2, intOrder * intOrder);
    int cont = 0;
    for (int m = 0; m < (intOrder); m++) {
      for (int q = 0; q < (intOrder); q++) {
        ipMatrix.setElement(0, cont, ip.getCoord(intOrder - 1, m));
        ipMatrix.setElement(1, cont, ip.getCoord(intOrder - 1, q));
        cont++;
      }
    }

    return ipMatrix;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getIntegrationPointsWeights() {
    IntegrationPoint ip = new GaussPoint();
    IVector weight = new IVector(this.getIntegrationOrder() * this.getIntegrationOrder());
    int cont = 0;
    for (int m = 0; m < (this.getIntegrationOrder()); m++) {
      for (int q = 0; q < (this.getIntegrationOrder()); q++) {
        weight.setElement(cont,
            ip.getWeight(this.getIntegrationOrder() - 1, m) * ip.getWeight(this.getIntegrationOrder() - 1, q));
        cont++;
      }
    }
    return weight;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getIntegrationPointsWeights(int intOrder) {
    IntegrationPoint ip = new GaussPoint();
    IVector weight = new IVector(intOrder * intOrder);
    int cont = 0;
    for (int m = 0; m < (intOrder); m++) {
      for (int q = 0; q < (intOrder); q++) {
        weight.setElement(cont, ip.getWeight(intOrder - 1, m) * ip.getWeight(intOrder - 1, q));
        cont++;
      }
    }
    return weight;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<ElementArea> getAreas(ArrayList<ElementNode> incidence) {
    ArrayList<ElementArea> areas = new ArrayList<ElementArea>();
    ElementArea a = new ElementArea();
    a.setNodes(incidence);
    a.setShape(this.getAreaShape());
    areas.add(a);
    return areas;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<ElementLine> getLines(ArrayList<ElementNode> incidence) {
    ArrayList<ElementLine> lines = new ArrayList<ElementLine>(4);
    NaturalCoordsShape lineShape = (NaturalCoordsShape) this.getLineShape();
    int numberOfNodesPerLine = lineShape.getNumberOfNodes();
    int cont = 0;
    for (int i = 0; i < 4; i++) {
      ElementLine l = new ElementLine();
      l.setShape(lineShape);
      ArrayList<ElementNode> nodes = new ArrayList<ElementNode>();
      for (int j = 0; j < numberOfNodesPerLine; j++) {
        if ((cont + j) != 4 * (numberOfNodesPerLine - 1)) {
          nodes.add(incidence.get(cont + j));
        } else {
          nodes.add(incidence.get(0));
        }
      }
      cont += numberOfNodesPerLine - 1;
      l.setNodes(nodes);
      lines.add(l);
    }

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
    return new Quadrilateral();
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(Element elm) {
    if (elm instanceof Quadrilateral) {
      return true;
    }
    return false;
  }

}
