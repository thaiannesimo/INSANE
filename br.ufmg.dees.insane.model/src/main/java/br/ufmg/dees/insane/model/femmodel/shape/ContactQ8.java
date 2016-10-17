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
 * A class representing a shape function for quadrilateral element ContactQ8.
 * 
 * @author Saulo silvestre, Samuel Penna, Roque Pitangueira
 * @since September 20012
 */
public class ContactQ8 extends Q8 implements Serializable {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN) {
    double a = g[0];
    double b = g[1];

    IVector n = new IVector(16);

    double n0 = ((-0.25) * (1 - a) * (1 - b) * (1 + a + b));
    double n1 = ((0.5) * (1 - (a * a)) * (1 - b));
    double n2 = ((0.25) * (1 + a) * (1 - b) * (a - b - 1));
    double n3 = ((0.5) * (1 + a) * (1 - (b * b)));
    double n4 = ((-0.25) * (1 + a) * (1 + b) * (1 - a - b));
    double n5 = ((0.5) * (1 - (a * a)) * (1 + b));
    double n6 = ((-0.25) * (1 - a) * (1 + b) * (1 + a - b));
    double n7 = ((0.5) * (1 - a) * (1 - (b * b)));

    // alinhamento i
    n.setElement(0, n0);
    n.setElement(1, n1);
    n.setElement(2, n2);
    n.setElement(3, n3);
    n.setElement(4, n4);
    n.setElement(5, n5);
    n.setElement(6, n6);
    n.setElement(7, n7);

    // alinhamento j
    n.setElement(8, n0);
    n.setElement(9, n1);
    n.setElement(10, n2);
    n.setElement(11, n3);
    n.setElement(12, n4);
    n.setElement(13, n5);
    n.setElement(14, n6);
    n.setElement(15, n7);

    return (n);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
    double a = g[0];
    double b = g[1];

    IMatrix dl = new IMatrix(2, 16);

    // derivadas em relacao a xi (a = xi e b = eta)
    double dl0 = (0.25) * (1 - b) * ((2 * a) + b);
    double dl1 = (-1) * (1 - b) * (a);
    double dl2 = (0.25) * (1 - b) * ((2 * a) - b);
    double dl3 = (0.5) * (1 - (b * b));
    double dl4 = (0.25) * (1 + b) * ((2 * a) + b);
    double dl5 = (-1) * (1 + b) * (a);
    double dl6 = (0.25) * (1 + b) * ((2 * a) - b);
    double dl7 = (-0.5) * (1 - (b * b));
    // derivadas em relacao a eta (a = xi e b = eta)
    double dl8 = (0.25) * (1 - a) * (a + (2 * b));
    double dl9 = (-0.5) * (1 - (a * a));
    double dl10 = (-0.25) * (1 + a) * (a - (2 * b));
    double dl11 = (-1) * (1 + a) * (b);
    double dl12 = (0.25) * (1 + a) * (a + (2 * b));
    double dl13 = (0.5) * (1 - (a * a));
    double dl14 = (-0.25) * (1 - a) * (a - (2 * b));
    double dl15 = (-1) * (1 - a) * (b);

    // derivadas em relacao a xi na linha 0 da IMatrix

    // Alinhamento i
    dl.setElement(0, 0, dl0);
    dl.setElement(0, 1, dl1);
    dl.setElement(0, 2, dl2);
    dl.setElement(0, 3, dl3);
    dl.setElement(0, 4, dl4);
    dl.setElement(0, 5, dl5);
    dl.setElement(0, 6, dl6);
    dl.setElement(0, 7, dl7);

    // Alinhamento j
    dl.setElement(0, 8, dl0);
    dl.setElement(0, 9, dl1);
    dl.setElement(0, 10, dl2);
    dl.setElement(0, 11, dl3);
    dl.setElement(0, 12, dl4);
    dl.setElement(0, 13, dl5);
    dl.setElement(0, 14, dl6);
    dl.setElement(0, 15, dl7);

    // derivadas em relacao a eta na linha 1 da IMatrix
    // Alinhamento i
    dl.setElement(1, 0, dl8);
    dl.setElement(1, 1, dl9);
    dl.setElement(1, 2, dl10);
    dl.setElement(1, 3, dl11);
    dl.setElement(1, 4, dl12);
    dl.setElement(1, 5, dl13);
    dl.setElement(1, 6, dl14);
    dl.setElement(1, 7, dl15);

    // Alinhamento j
    dl.setElement(1, 8, dl8);
    dl.setElement(1, 9, dl9);
    dl.setElement(1, 10, dl10);
    dl.setElement(1, 11, dl11);
    dl.setElement(1, 12, dl12);
    dl.setElement(1, 13, dl13);
    dl.setElement(1, 14, dl14);
    dl.setElement(1, 15, dl15);

    return (dl);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getNaturalNodalCoords() {
    IMatrix natCoords = new IMatrix(2, 16);

    // coordenadas naturais de xi
    // alinhamento i
    natCoords.setElement(0, 0, -1);
    natCoords.setElement(0, 1, 0);
    natCoords.setElement(0, 2, 1);
    natCoords.setElement(0, 3, 1);
    natCoords.setElement(0, 4, 1);
    natCoords.setElement(0, 5, 0);
    natCoords.setElement(0, 6, -1);
    natCoords.setElement(0, 7, -1);

    // alinhamento j
    natCoords.setElement(0, 8, -1);
    natCoords.setElement(0, 9, 0);
    natCoords.setElement(0, 10, 1);
    natCoords.setElement(0, 11, 1);
    natCoords.setElement(0, 12, 1);
    natCoords.setElement(0, 13, 0);
    natCoords.setElement(0, 14, -1);
    natCoords.setElement(0, 15, -1);

    // coodenadas naturais de eta
    // alinhamento i
    natCoords.setElement(1, 0, -1);
    natCoords.setElement(1, 1, -1);
    natCoords.setElement(1, 2, -1);
    natCoords.setElement(1, 3, 0);
    natCoords.setElement(1, 4, 1);
    natCoords.setElement(1, 5, 1);
    natCoords.setElement(1, 6, 1);
    natCoords.setElement(1, 7, 0);

    // alinhamento j
    natCoords.setElement(1, 8, -1);
    natCoords.setElement(1, 9, -1);
    natCoords.setElement(1, 10, -1);
    natCoords.setElement(1, 11, 0);
    natCoords.setElement(1, 12, 1);
    natCoords.setElement(1, 13, 1);
    natCoords.setElement(1, 14, 1);
    natCoords.setElement(1, 15, 0);

    return natCoords;
  }

  /** {@inheritDoc} */
  @Override
  public String getType() {
    return "ContactQ8";
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getLineShape() {
    return new ContactL3();
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getAreaShape() {
    return new ContactQ8();
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getVolumeShape() {
    return new ContactQ8();
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfNodes() {
    return 16;
  }

  /** {@inheritDoc} */
  public int getNumberOfNaturalCoords() {
    return 2;
  }

}
