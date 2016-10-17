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

package br.ufmg.dees.insane.model.femmodel.load;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;

import java.util.ListIterator;

/**
 * A class to obtain the equivalent nodal values associated with temperature
 * variations prescribed in an area of an element.
 * 
 * @author Guilherme Botelho, Roque Pitangueira
 * @since July 2015
 * 
 */
public class AreaTemperatureVariationEquivalentNodalValue extends TemperatureVariationEquivalentNodalValue {

  /**
   * The constructor.
   * 
   * @param element The element that contains the prescribed initial strain
   * @param load The load prescribed in an area of the element
   */
  public AreaTemperatureVariationEquivalentNodalValue(Element element, ElementLoad load) {
    super(element, load);
  }

  /** {@inheritDoc} */
  @Override
  public double getTransformationFactor(double[] naturalCoords) {

    PointLoad pf;
    IMatrix n;
    IPoint3d a = new IPoint3d();
    IPoint3d b = new IPoint3d();
    IPoint3d aVecB = new IPoint3d();
    IVector vectorX = new IVector(this.getElmLoad().getPointLoadsList().size());
    IVector vectorY = new IVector(this.getElmLoad().getPointLoadsList().size());
    IVector vectorZ = new IVector(this.getElmLoad().getPointLoadsList().size());
    IVector nXi = new IVector(this.getElmLoad().getPointLoadsList().size());
    IVector nEta = new IVector(this.getElmLoad().getPointLoadsList().size());

    ListIterator<PointLoad> pfs = this.getElmLoad().getPointLoadsList().listIterator();
    int i = 0;
    while (pfs.hasNext()) {
      pf = pfs.next();
      vectorX.setElement(i, ((pf.getCoord()).getX()));
      vectorY.setElement(i, ((pf.getCoord()).getY()));
      vectorZ.setElement(i, ((pf.getCoord()).getZ()));
      i++;
    }
    n = (this.getElmLoad().getShape()).getDerivedShapeFunction(naturalCoords, null);
    n.getRow(0, nXi);
    n.getRow(1, nEta);
    a.setX(nXi.dot(vectorX));
    a.setY(nXi.dot(vectorY));
    a.setZ(nXi.dot(vectorZ));
    b.setX(nEta.dot(vectorX));
    b.setY(nEta.dot(vectorY));
    b.setZ(nEta.dot(vectorZ));

    aVecB.setX((a.getY() * b.getZ()) - (a.getZ() * b.getY()));
    aVecB.setY((a.getZ() * b.getX()) - (a.getX() * b.getZ()));
    aVecB.setZ((a.getX() * b.getY()) - (a.getY() * b.getX()));

    double j;
    j = (Math.sqrt((aVecB.getX() * aVecB.getX()) + (aVecB.getY() * aVecB.getY()) + (aVecB.getZ() * aVecB.getZ())));

    if (this.getElement() instanceof Triangular) {
      j *= 0.5;
    }

    return j;

  }

}
