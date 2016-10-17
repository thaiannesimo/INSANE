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
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.node.ElementArea;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.ElementVolume;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.AreaGaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing the shape functions of triangular C0 elements.
 * 
 * @author Samuel Penna & Roque Pitangueira
 * @since September 2007
 */
public abstract class NCSTriangular extends NaturalCoordsShape implements Serializable {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public IMatrix getSecondDerivedShapeFunction(double[] g, IMatrix cN) {
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getIntegrationPointsNaturalCoords() {

    IntegrationPoint ip = new AreaGaussPoint();
    IMatrix ipMatrix = new IMatrix(2, this.getIntegrationOrder());
    for (int m = 0; m < (this.getIntegrationOrder()); m++) {
      ipMatrix.setElement(0, m, ip.getCoord(this.getIntegrationOrder() - 1, 3 * m));
      ipMatrix.setElement(1, m, ip.getCoord(this.getIntegrationOrder() - 1, 3 * m + 1));
    }
    return ipMatrix;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getIntegrationPointsNaturalCoords(int intOrder) {

    IntegrationPoint ip = new AreaGaussPoint();
    IMatrix ipMatrix = new IMatrix(2, intOrder);
    for (int m = 0; m < (intOrder); m++) {
      ipMatrix.setElement(0, m, ip.getCoord(intOrder - 1, 3 * m));
      ipMatrix.setElement(1, m, ip.getCoord(intOrder - 1, 3 * m + 1));
    }
    return ipMatrix;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getIntegrationPointsWeights() {
    IntegrationPoint ip = new AreaGaussPoint();
    IVector weight = new IVector(this.getIntegrationOrder());
    for (int m = 0; m < (this.getIntegrationOrder()); m++) {
      weight.setElement(m, ip.getWeight(this.getIntegrationOrder() - 1, m));
    }
    return weight;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getIntegrationPointsWeights(int intOrder) {
    IntegrationPoint ip = new AreaGaussPoint();
    IVector weight = new IVector(intOrder);
    for (int m = 0; m < (intOrder); m++) {
      weight.setElement(m, ip.getWeight(intOrder - 1, m));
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
    ArrayList<ElementLine> lines = new ArrayList<ElementLine>(3);
    NaturalCoordsShape lineShape = (NaturalCoordsShape) this.getLineShape();
    int numberOfNodesPerLine = lineShape.getNumberOfNodes();

    int cont = 0;
    for (int i = 0; i < 3; i++) {
      ElementLine l = new ElementLine();
      l.setShape(lineShape);
      ArrayList<ElementNode> nodes = new ArrayList<ElementNode>();
      for (int j = 0; j < numberOfNodesPerLine; j++) {
        if ((cont + j) != 3 * (numberOfNodesPerLine - 1)) {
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
    return new Triangular();
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(Element elm) {
    if (elm instanceof Triangular) {
      return true;
    }
    return false;
  }

}
