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
 * A class representing a shape function for the element ContactL2.
 * 
 * @author Saulo Silvestre, Samuel Penna, Roque Pitangueira
 * @since August 2012.
 */
public class ContactL2 extends L2 implements Serializable {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN) {
    double a = g[0];

    IVector n = new IVector(4);

    double n0 = ((0.5) * (1 - a));
    double n1 = ((0.5) * (1 + a));

    n.setElement(0, n0);
    n.setElement(1, n1);
    n.setElement(2, n1);
    n.setElement(3, n0);

    return (n);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
    IMatrix dl = new IMatrix(1, 4);

    // derivadas em relacao a xi (a = xi e b = eta)
    double dl0 = ((-1) * (0.5));
    double dl1 = ((0.5));

    // derivadas em relacao a xi na linha 0 da IMatrix
    dl.setElement(0, 0, dl0);
    dl.setElement(0, 1, dl1);
    dl.setElement(0, 2, dl1);
    dl.setElement(0, 3, dl0);

    return (dl);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getNaturalNodalCoords() {
    IMatrix natCoords = new IMatrix(1, 4);

    // Alinhamento i
    natCoords.setElement(0, 0, -1);
    natCoords.setElement(0, 1, 1);

    // Alinhamento j
    natCoords.setElement(0, 2, 1);
    natCoords.setElement(0, 3, -1);

    return natCoords;
  }

  /** {@inheritDoc} */
  @Override
  public String getType() {
    return "ContactL2";
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getLineShape() {
    return new ContactL2();
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getAreaShape() {
    return new ContactL2();
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getVolumeShape() {
    return new ContactL2();
  }

}
