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
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;

import java.util.ListIterator;

/**
 * A class to obtain the equivalent nodal values associated with a dual value
 * prescribed in a line of an element.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since October 2007, last modified October 2007
 *
 */
public class LineEquivalentNodalValue extends EquivalentNodalValue {

  /**
   * The constructor.
   * 
   * @param element The element that contains the prescribed dual value
   * @param load The dual value prescribed in a line of the element
   */
  public LineEquivalentNodalValue(Element element, ElementLoad load) {
    super(element, load);
  }

  /** {@inheritDoc} */
  @Override
  public double getTransformationFactor(double[] naturalCoords) {

    PointLoad pf;
    double delX, delY, delZ;
    IMatrix aux;
    IVector n = new IVector(this.getElmLoad().getPointLoadsList().size());
    IVector x = new IVector(this.getElmLoad().getPointLoadsList().size());
    IVector y = new IVector(this.getElmLoad().getPointLoadsList().size());
    IVector z = new IVector(this.getElmLoad().getPointLoadsList().size());

    n.zero();
    aux = (this.getElmLoad().getShape()).getDerivedShapeFunction(naturalCoords, null);
    aux.getRow(0, n);
    ListIterator<PointLoad> pfs = this.getElmLoad().getPointLoadsList().listIterator();
    int i = 0;
    while (pfs.hasNext()) {
      pf = pfs.next();
      x.setElement(i, ((pf.getCoord()).getX()));
      y.setElement(i, ((pf.getCoord()).getY()));
      z.setElement(i, ((pf.getCoord()).getZ()));
      i++;
    }
    delX = n.dot(x); // n x x
    delY = n.dot(y); // n x y
    delZ = n.dot(z); // n x z

    return (Math.sqrt((delX * delX) + (delY * delY) + (delZ * delZ)));
  }

  // /** {@inheritDoc} */
  // @Override
  // public double getTransformationFactorFromElement(double[] naturalCoords) {
  //
  // PointLoad pf;
  // double delX, delY, delZ;
  // IMatrix aux;
  // IVector n = new IVector(this.getElmLoad().getPointLoadsList().size());
  // IVector x = new IVector(this.getElmLoad().getPointLoadsList().size());
  // IVector y = new IVector(this.getElmLoad().getPointLoadsList().size());
  // IVector z = new IVector(this.getElmLoad().getPointLoadsList().size());
  //
  // n.zero();
  // aux = (this.getElmLoad().getShape()).getDerivedShapeFunction(naturalCoords,
  // null);
  // aux.getRow(0, n);
  // ListIterator<PointLoad> pfs =
  // this.getElmLoad().getPointLoadsList().listIterator();
  // int i = 0;
  // while (pfs.hasNext()) {
  // pf = pfs.next();
  // x.setElement(i, ((pf.getCoord()).getX()));
  // y.setElement(i, ((pf.getCoord()).getY()));
  // z.setElement(i, ((pf.getCoord()).getZ()));
  // i++;
  // }
  // delX = n.dot(x); //n x x
  // delY = n.dot(y); //n x y
  // delZ = n.dot(z); //n x z
  //
  // return (Math.sqrt((delX * delX) + (delY * delY) + (delZ * delZ)));
  // }

}
