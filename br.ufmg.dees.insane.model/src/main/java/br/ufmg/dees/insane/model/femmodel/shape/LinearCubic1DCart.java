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

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;

/**
 * A class representing a linear-cubic shape in one dimension and cartesian
 * coordinates.
 *
 * @author Flavio Fonseca, Roque Pitangueira
 * @since September 2003, last modified August 2007
 * @see model.discrete.element.FrameElement
 */

public class LinearCubic1DCart extends CCSUnidimensional implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a LinearCubic1DCart shape.
   */
  public LinearCubic1DCart() {
  }

  /** {@inheritDoc} */
  @Override
  public IVector getShapeFunction(IPoint3d pt, IMatrix cN) {
    double l = this.getLenght(cN);
    double a = pt.getX();
    IVector n = new IVector(6);
    double n0 = 1 - (a / l);
    double n1 = (2 * a * a * a - 3 * a * a * l + l * l * l) / (l * l * l);
    double n2 = (a * a * a * l - 2 * a * a * l * l + a * l * l * l) / (l * l * l);
    double n3 = a / l;
    double n4 = (-2 * a * a * a + 3 * a * a * l) / (l * l * l);
    double n5 = (a * a * a * l - a * a * l * l) / (l * l * l);
    n.setElement(0, n0);
    n.setElement(1, n1);
    n.setElement(2, n2);
    n.setElement(3, n3);
    n.setElement(4, n4);
    n.setElement(5, n5);
    return (n);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDerivedShapeFunction(IPoint3d pt, IMatrix cN) {
    double l = this.getLenght(cN);
    double a = pt.getX();
    IMatrix n = new IMatrix(6, 1);
    double n0 = -1 / l;
    double n1 = (6 * a * a - 6 * a * l) / (l * l * l);
    double n2 = (3 * a * a * l - 4 * a * l * l + l * l * l) / (l * l * l);
    double n3 = 1 / l;
    double n4 = (-6 * a * a + 6 * a * l) / (l * l * l);
    double n5 = (3 * a * a * l - 2 * a * l * l) / (l * l * l);
    n.setElement(0, 0, n0);
    n.setElement(1, 0, n1);
    n.setElement(2, 0, n2);
    n.setElement(3, 0, n3);
    n.setElement(4, 0, n4);
    n.setElement(5, 0, n5);
    return (n);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getSecondDerivedShapeFunction(IPoint3d pt, IMatrix cN) {
    double l = this.getLenght(cN);
    double a = pt.getX();
    IMatrix n = new IMatrix(6, 1);
    double n0 = -1 / l;
    double n1 = (12 * a - 6 * l) / (l * l * l);
    double n2 = (6 * a * l - 4 * l * l) / (l * l * l);
    double n3 = 1 / l;
    double n4 = (-12 * a + 6 * l) / (l * l * l);
    double n5 = (6 * a * l - 2 * l * l) / (l * l * l);

    n.setElement(0, 0, n0);
    n.setElement(1, 0, n1);
    n.setElement(2, 0, n2);
    n.setElement(3, 0, n3);
    n.setElement(4, 0, n4);
    n.setElement(5, 0, n5);
    return (n);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getThirdDerivedShapeFunction(IPoint3d pt, IMatrix cN) {
    double l = this.getLenght(cN);
    IMatrix n = new IMatrix(6, 1);
    double n0 = -1 / l;
    double n1 = 12 / (l * l * l);
    double n2 = 6 / (l * l);
    double n3 = 1 / l;
    double n4 = -12 / (l * l * l);
    double n5 = 6 / (l * l);

    n.setElement(0, 0, n0);
    n.setElement(1, 0, n1);
    n.setElement(2, 0, n2);
    n.setElement(3, 0, n3);
    n.setElement(4, 0, n4);
    n.setElement(5, 0, n5);
    return (n);
  }

  /** {@inheritDoc} */
  @Override
  public IVector getIntegratedShapeFunction(IPoint3d a, IPoint3d b, IMatrix cN) {
    double l = this.getLenght(cN);
    double x1 = a.getX();
    double x2 = b.getX();
    IVector n = new IVector(6);
    double n0 = (x2 - x2 * x2 / (2 * l)) - (x1 - x1 * x1 / (2 * l));
    double n1 = ((x2 * x2 * x2 * x2 / 2 - x2 * x2 * x2 * l + x2 * l * l * l)
        - (x1 * x1 * x1 * x1 / 2 - x1 * x1 * x1 * l + x1 * l * l * l)) / (l * l * l);
    double n2 = ((x2 * x2 * x2 * x2 * l / 4 - 2 * x2 * x2 * x2 * l * l / 3 + x2 * x2 * l * l * l / 2)
        - (x1 * x1 * x1 * x1 * l / 4 - 2 * x1 * x1 * x1 * l * l / 3 + x1 * x1 * l * l * l / 2)) / (l * l * l);
    double n3 = (x2 * x2 / (2 * l)) - (x1 * x1 / (2 * l));
    double n4 = ((-x2 * x2 * x2 * x2 / 2 + x2 * x2 * x2 * l) - (-x1 * x1 * x1 * x1 / 2 + x1 * x1 * x1 * l))
        / (l * l * l);
    double n5 = ((x2 * x2 * x2 * x2 * l / 4 - x2 * x2 * x2 * l * l / 3)
        - (x1 * x1 * x1 * x1 * l / 4 - x1 * x1 * x1 * l * l / 3)) / (l * l * l);
    n.setElement(0, n0);
    n.setElement(1, n1);
    n.setElement(2, n2);
    n.setElement(3, n3);
    n.setElement(4, n4);
    n.setElement(5, n5);
    return (n);
  }

  /** {@inheritDoc} */
  @Override
  public IVector getIntegratedShapeFunctionTimesX(IPoint3d a, IPoint3d b, IMatrix cN) {
    double l = this.getLenght(cN);
    double x1 = a.getX();
    double x2 = b.getX();
    IVector n = new IVector(6);
    double n0 = (x2 * x2 / 2 - x2 * x2 * x2 / (3 * l)) - (x1 * x1 / 2 - x1 * x1 * x1 / (3 * l));
    double n1 = ((2 * x2 * x2 * x2 * x2 * x2 / 5 - 3 * x2 * x2 * x2 * x2 * l / 4 + x2 * x2 * l * l * l / 2)
        - (2 * x1 * x1 * x1 * x1 * x1 / 5 - 3 * x1 * x1 * x1 * x1 * l / 4 + x1 * x1 * l * l * l / 2)) / (l * l * l);
    double n2 = ((x2 * x2 * x2 * x2 * x2 * l / 5 - x2 * x2 * x2 * x2 * l * l / 2 + x2 * x2 * x2 * l * l * l / 3)
        - (x1 * x1 * x1 * x1 * x1 * l / 5 - x1 * x1 * x1 * x1 * l * l / 2 + x1 * x1 * x1 * l * l * l / 3))
        / (l * l * l);
    double n3 = (x2 * x2 * x2 / (3 * l)) - (x1 * x1 * x1 / (3 * l));
    double n4 = ((-2 * x2 * x2 * x2 * x2 * x2 / 5 + 3 * x2 * x2 * x2 * x2 * l / 4)
        - (-2 * x1 * x1 * x1 * x1 * x1 / 5 + 3 * x1 * x1 * x1 * x1 * l / 4)) / (l * l * l);
    double n5 = ((x2 * x2 * x2 * x2 * x2 * l / 5 - x2 * x2 * x2 * x2 * l * l / 4)
        - (x1 * x1 * x1 * x1 * x1 * l / 5 - x1 * x1 * x1 * x1 * l * l / 4)) / (l * l * l);
    n.setElement(0, n0);
    n.setElement(1, n1);
    n.setElement(2, n2);
    n.setElement(3, n3);
    n.setElement(4, n4);
    n.setElement(5, n5);
    return (n);
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfNodes() {
    return 2;
  }

  /** {@inheritDoc} */
  @Override
  public String getType() {
    return "LinearCubic1DCart";
  }

  /** {@inheritDoc} */
  @Override
  public Shape getAreaShape() {
    return this;
  }

  /** {@inheritDoc} */
  @Override
  public Shape getLineShape() {
    return this;
  }

  /** {@inheritDoc} */
  @Override
  public Shape getVolumeShape() {
    return this;
  }

}
