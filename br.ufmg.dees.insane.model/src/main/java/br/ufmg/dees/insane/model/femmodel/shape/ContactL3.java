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

/**
 * A class representing a shape function for the element ContactL3.
 * 
 * @author Saulo Silvestre, Samuel Penna, Roque Pitangueira
 * @since August 2012.
 */

public class ContactL3 extends L3 implements Serializable {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN) {
    double a = g[0];

    IVector n = new IVector(6);

    double n0 = ((0.5) * (a) * (a - 1));
    double n1 = ((1 + a) * (1 - a));
    double n2 = ((0.5) * (a) * (1 + a));

    // Alinhamento i
    n.setElement(0, n0);
    n.setElement(1, n1);
    n.setElement(2, n2);

    // Alinhamento j
    n.setElement(3, n2);
    n.setElement(4, n1);
    n.setElement(5, n0);

    return (n);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
    double a = g[0];

    IMatrix dl = new IMatrix(1, 6);

    // Alinhamento i
    double dl0 = ((0.5) * (-1 + 2 * a));
    double dl1 = ((0.5) * (-4 * a));
    double dl2 = ((0.5) * (1 + 2 * a));

    // Alinhamento i
    dl.setElement(0, 0, dl0);
    dl.setElement(0, 1, dl1);
    dl.setElement(0, 2, dl2);

    // Alinhamento j
    dl.setElement(0, 3, dl2);
    dl.setElement(0, 4, dl1);
    dl.setElement(0, 5, dl0);

    return (dl);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getNaturalNodalCoords() {
    IMatrix natCoords = new IMatrix(1, 6);

    // Alinhamento i
    natCoords.setElement(0, 0, -1);
    natCoords.setElement(0, 1, 0);
    natCoords.setElement(0, 2, 1);

    // Alinhamento j
    natCoords.setElement(0, 3, 1);
    natCoords.setElement(0, 4, 0);
    natCoords.setElement(0, 5, -1);

    return natCoords;
  }

  /** {@inheritDoc} */
  @Override
  public String getType() {
    return "ContactL3";
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getLineShape() {
    return new ContactL3();
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getAreaShape() {
    return new ContactL3();
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getVolumeShape() {
    return new ContactL3();
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfNodes() {
    return 6;
  }

}
