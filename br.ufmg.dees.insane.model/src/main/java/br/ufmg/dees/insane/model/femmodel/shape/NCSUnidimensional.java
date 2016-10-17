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

import br.ufmg.dees.insane.model.femmodel.element.Bar;
import br.ufmg.dees.insane.model.femmodel.element.Element;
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
 * A class representing the shape functions of unidimensional C0 elements.
 * 
 * @author Samuel Penna & Roque Pitangueira
 * @version 1.0
 * @since September 2007
 *
 */
public abstract class NCSUnidimensional extends NaturalCoordsShape implements Serializable {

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
    IMatrix ipMatrix = new IMatrix(1, this.getIntegrationOrder());
    for (int m = 0; m < (this.getIntegrationOrder()); m++) {
      ipMatrix.setElement(0, m, ip.getCoord(this.getIntegrationOrder() - 1, m));
    }

    return ipMatrix;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getIntegrationPointsNaturalCoords(int intOrder) {

    IntegrationPoint ip = new GaussPoint();
    IMatrix ipMatrix = new IMatrix(1, intOrder);
    for (int m = 0; m < (intOrder); m++) {
      ipMatrix.setElement(0, m, ip.getCoord(intOrder - 1, m));
    }

    return ipMatrix;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getIntegrationPointsWeights() {
    IntegrationPoint ip = new GaussPoint();
    IVector weight = new IVector(this.getIntegrationOrder());
    for (int m = 0; m < (this.getIntegrationOrder()); m++) {
      weight.setElement(m, ip.getWeight(this.getIntegrationOrder() - 1, m));
    }
    return weight;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getIntegrationPointsWeights(int intOrder) {
    IntegrationPoint ip = new GaussPoint();
    IVector weight = new IVector(intOrder);
    for (int m = 0; m < (intOrder); m++) {
      weight.setElement(m, ip.getWeight(intOrder - 1, m));
    }
    return weight;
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
    return new Bar();
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(Element elm) {
    if (elm instanceof Bar) {
      return true;
    }
    return false;
  }

}
