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
import java.util.ArrayList;

/**
 * A class representing a shape function for the L4 element.
 * 
 * @author Marcelo Lucas, Roque Penna, Roque Pitangueira
 * @since July 2004, last modified September 2007
 */
public class L4 extends NCSUnidimensional implements Serializable {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN) {
    double a = g[0];

    IVector n = new IVector(4);

    double n0 = ((0.0625) * (-1) * (1 - a) * (1 - 9 * (a * a)));
    double n1 = ((0.0625) * (9) * (1 - (a * a)) * (1 - 3 * a));
    double n2 = ((0.0625) * (9) * (1 - (a * a)) * (1 + 3 * a));
    double n3 = ((0.0625) * (-1) * (1 + a) * (1 - 9 * (a * a)));

    n.setElement(0, n0);
    n.setElement(1, n1);
    n.setElement(2, n2);
    n.setElement(3, n3);

    return (n);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
    double a = g[0];

    // definir o numero de colunas de IMatrix
    IMatrix dl = new IMatrix(1, 4);

    // derivadas em relacao a xi (a = xi e b = eta)
    double dl0 = ((0.0625) * (1 + 18 * a - 27 * (a * a)));
    double dl1 = ((0.0625) * (-27 - 18 * a + 81 * (a * a)));
    double dl2 = ((0.0625) * (27 - 18 * a - 81 * (a * a)));
    double dl3 = ((0.0625) * (-1 + 18 * a + 27 * (a * a)));

    // derivadas em relacao a xi na linha 0 da IMatrix
    dl.setElement(0, 0, dl0);
    dl.setElement(0, 1, dl1);
    dl.setElement(0, 2, dl2);
    dl.setElement(0, 3, dl3);

    return (dl);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getNaturalNodalCoords() {
    IMatrix natCoords = new IMatrix(1, 4);

    // coordenadas naturais de xi
    natCoords.setElement(0, 0, -1);
    natCoords.setElement(0, 1, -0.333333333333333333);
    natCoords.setElement(0, 2, 0.333333333333333333);
    natCoords.setElement(0, 3, 1);

    return natCoords;
  }

  /** {@inheritDoc} */
  @Override
  public String getType() {
    return "L4";
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getLineShape() {
    return new L4();
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getAreaShape() {
    return new L4();
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getVolumeShape() {
    return new L4();
  }

  /** {@inheritDoc} */
  @Override
  public int getIntegrationOrder() {
    return 3;
  }

  /** {@inheritDoc} */
  @Override
  public int[] getDerivedIntegrationOrder() {
    int[] a = { 3 };
    return a;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfNodes() {
    return 4;
  }

  /** {@inheritDoc} */
  public int getNumberOfNaturalCoords() {
    return 1;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<Double> getNodeIntegrationWeigths(double l) {
    ArrayList<Double> weigths = new ArrayList<Double>();
    weigths.add(1.0 / 8.0 * l);
    weigths.add(3.0 / 8.0 * l);
    weigths.add(3.0 / 8.0 * l);
    weigths.add(1.0 / 8.0 * l);
    return weigths;
  }

}
