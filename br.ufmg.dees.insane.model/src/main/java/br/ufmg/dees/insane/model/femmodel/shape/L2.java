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
 * A class representing a shape function for the element L2.
 * 
 * @author Marcelo Lucas, Samuel Penna, Roque Pitangueira
 * @since Jully 2004, last modified Sempember 2007
 */
public class L2 extends NCSUnidimensional implements Serializable {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN) {
    double a = g[0];

    IVector n = new IVector(2);

    double n0 = ((0.5) * (1 - a));
    double n1 = ((0.5) * (1 + a));

    n.setElement(0, n0);
    n.setElement(1, n1);

    return (n);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
    IMatrix dl = new IMatrix(1, 2);

    // derivadas em relacao a xi (a = xi e b = eta)
    double dl0 = ((-1) * (0.5));
    double dl1 = ((0.5));

    // derivadas em relacao a xi na linha 0 da IMatrix
    dl.setElement(0, 0, dl0);
    dl.setElement(0, 1, dl1);

    return (dl);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getNaturalNodalCoords() {
    IMatrix natCoords = new IMatrix(1, 2);

    // coordenadas naturais de xi
    natCoords.setElement(0, 0, -1);
    natCoords.setElement(0, 1, 1);

    return natCoords;
  }

  /** {@inheritDoc} */
  @Override
  public String getType() {
    return "L2";
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getLineShape() {
    return new L2();
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getAreaShape() {
    return new L2();
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getVolumeShape() {
    return new L2();
  }

  /** {@inheritDoc} */
  @Override
  public int getIntegrationOrder() {
    return 2;
  }

  /** {@inheritDoc} */
  @Override
  public int[] getDerivedIntegrationOrder() {
    int[] a = { 2 };
    return a;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfNodes() {
    return 2;
  }

  /** {@inheritDoc} */
  public int getNumberOfNaturalCoords() {
    return 1;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<Double> getNodeIntegrationWeigths(double l) {
    ArrayList<Double> weigths = new ArrayList<Double>();
    weigths.add(0.5 * l);
    weigths.add(0.5 * l);
    return weigths;
  }

}
