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
 * A class representing a shape function for quadrilateral element Q8QP.
 * 
 * @author Marcelo Lucas, Samuel Penna, Roque Pitangueira
 * @since May 2004, last modified September 2007
 */
public class Q8QPC extends NCSQuadrilateral implements Serializable {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN) {
    double a = g[0];
    double b = g[1];

    IVector n = new IVector(6);

    double n0 = 0.25 * (a - 1) * (b - 1) - 0.5 * (a - 1) * (b - 1) * (b + 1) - 0.25 * (a + 1) * (a - 1) * (b - 1)
        + 0.5 * (a - 1) * (a + 1) * (b - 1) + -0.25 * (a + 1) * (b - 1) + 0.5 * (a + 1) * (b - 1) * (b + 1)
        - 0.25 * (a + 1) * (a - 1) * (b - 1);
    // double n1 = 0.5 * (a - 1) * (a + 1) * (b - 1);
    // double n2 = -0.25 * (a + 1) * (b - 1) + 0.5 * (a + 1) * (b - 1) * (b + 1)
    // - 0.25 * (a + 1) * (a - 1) * (b - 1);
    double n1 = -(0.6666666666) * (a + 1) * (b - 1) * (b + 1);
    double n2 = 0.25 * (a + 1) * (b + 1) + (0.166666666) * (a + 1) * (b - 1) * (b + 1)
        + 0.25 * (a + 1) * (a - 1) * (b + 1);
    double n3 = -0.5 * (a - 1) * (a + 1) * (b + 1);
    double n4 = -0.25 * (a - 1) * (b + 1) - (0.166666666) * (a - 1) * (b - 1) * (b + 1)
        + 0.25 * (a + 1) * (a - 1) * (b + 1);
    double n5 = (0.6666666666) * (a - 1) * (b + 1) * (b - 1);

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
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
    double a = g[0];
    double b = g[1];

    IMatrix dl = new IMatrix(2, 6);

    // derivadas em relacao a xi (a = xi e b = eta)
    double dl0 = 0.25 * b - 0.25 * (b - 1) * (a + 1) - 0.25 * (a - 1) * (b - 1) - 0.5 * (b - 1) * (b + 1) - 0.25
        + 0.5 * (a - 1) * (b - 1) + 0.5 * (a + 1) * (b - 1) + 0.5 * (b - 1) * (b + 1) - 0.25 * (b - 1) * (a + 1)
        - 0.25 * (a - 1) * (b - 1) - 0.25 * b + 0.25;
    // double dl1 = 0.5 * (a - 1) * (b - 1) + 0.5 * (a + 1) * (b - 1);
    // double dl2 = 0.5 * (b - 1) * (b + 1) - 0.25 * (b - 1) * (a + 1) - 0.25 *
    // (a - 1) * (b - 1) - 0.25 * b + 0.25;

    double dl1 = -(0.6666666666) * (b - 1) * (b + 1);
    double dl2 = 0.25 * b + 0.25 * (b + 1) * (a + 1) + 0.25 * (a - 1) * (b + 1) + (0.166666666) * (b - 1) * (b + 1)
        + 0.25;
    double dl3 = -0.5 * (a + 1) * (b + 1) - 0.5 * (a - 1) * (b + 1);
    double dl4 = 0.25 * (b + 1) * (a + 1) + 0.25 * (a - 1) * (b + 1) - (0.166666666) * (b - 1) * (b + 1) - 0.25 * b
        - 0.25;
    double dl5 = (0.6666666666) * (b - 1) * (b + 1);

    // derivadas em relacao a eta (a = xi e b = eta)
    double dl8 = 0.25 * a - 0.25 * (a - 1) * (a + 1) - 0.5 * (b - 1) * (a - 1) - 0.5 * (b + 1) * (a - 1) - 0.25
        + 0.5 * (a - 1) * (a + 1) + 0.5 * (b - 1) * (a + 1) - 0.25 * (a - 1) * (a + 1) - 0.25 * a
        + 0.5 * (b + 1) * (a + 1) - 0.25;

    // double dl9 = 0.5 * (a - 1) * (a + 1);
    // double dl10 = 0.5 * (b - 1) * (a + 1) - 0.25 * (a - 1) * (a + 1) - 0.25 *
    // a + 0.5 * (b + 1) * (a + 1) - 0.25;

    double dl9 = -(0.6666666666) * (b - 1) * (a + 1) - (0.6666666666) * (b + 1) * (a + 1);
    double dl10 = 0.25 * a + 0.25 * (a - 1) * (a + 1) + (0.166666666) * (b - 1) * (a + 1)
        + (0.166666666) * (b + 1) * (a + 1) + 0.25;
    double dl11 = -0.5 * (a - 1) * (a + 1);
    double dl12 = 0.25 * (a - 1) * (a + 1) - 0.25 * a - (0.166666666) * (b - 1) * (a - 1)
        - (0.166666666) * (b + 1) * (a - 1) + 0.25;
    double dl13 = (0.6666666666) * (b - 1) * (a - 1) + (0.6666666666) * (b + 1) * (a - 1);

    // derivadas em relacao a xi na linha 0 da IMatrix
    dl.setElement(0, 0, dl0);
    dl.setElement(0, 1, dl1);
    dl.setElement(0, 2, dl2);
    dl.setElement(0, 3, dl3);
    dl.setElement(0, 4, dl4);
    dl.setElement(0, 5, dl5);
    // dl.setElement(0, 6, dl6);
    // dl.setElement(0, 7, dl7);
    // derivadas em relacao a eta na linha 1 da IMatrix
    dl.setElement(1, 0, dl8);
    dl.setElement(1, 1, dl9);
    dl.setElement(1, 2, dl10);
    dl.setElement(1, 3, dl11);
    dl.setElement(1, 4, dl12);
    dl.setElement(1, 5, dl13);
    // dl.setElement(1, 6, dl14);
    // dl.setElement(1, 7, dl15);

    return (dl);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getNaturalNodalCoords() {
    IMatrix natCoords = new IMatrix(2, 6);

    // coordenadas naturais de xi
    natCoords.setElement(0, 0, 0);
    natCoords.setElement(0, 1, 0.5);
    natCoords.setElement(0, 2, 1.0);
    natCoords.setElement(0, 3, 0);
    natCoords.setElement(0, 4, -1.0);
    natCoords.setElement(0, 5, -0.5);
    // natCoords.setElement(0, 6, -1);
    // natCoords.setElement(0, 7, -1);

    // coodenadas naturais de eta
    natCoords.setElement(1, 0, -1.0);
    natCoords.setElement(1, 1, -0.5);
    natCoords.setElement(1, 2, 1.0);
    natCoords.setElement(1, 3, 1.0);
    natCoords.setElement(1, 4, 1.0);
    natCoords.setElement(1, 5, -0.5);
    // natCoords.setElement(1, 6, 1);
    // natCoords.setElement(1, 7, -0.55);

    return natCoords;
  }

  /** {@inheritDoc} */
  @Override
  public String getType() {
    return "Q8QPC";
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getLineShape() {
    return new L3();
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getAreaShape() {
    return new Q8QPC();
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getVolumeShape() {
    return new Q8QPC();
  }

  /** {@inheritDoc} */
  @Override
  public int getIntegrationOrder() {
    return 3;
  }

  /** {@inheritDoc} */
  @Override
  public int[] getDerivedIntegrationOrder() {
    int[] a = { 3, 3 };
    return a;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfNodes() {
    return 6;
  }

}
