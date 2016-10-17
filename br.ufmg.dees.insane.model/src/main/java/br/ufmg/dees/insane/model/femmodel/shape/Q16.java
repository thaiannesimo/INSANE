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
 * A class representing a shape function for the quadrilateral element Q16.
 * 
 * @author Lapo Gori, Débora Cordeiro, Marcella Andrade, Carolina Coelho
 * @since November 2014
 */
public class Q16 extends NCSQuadrilateral implements Serializable {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN) {
    // xi
    double a = g[0];
    // eta
    double b = g[1];

    IVector n = new IVector(16);

    double n0 = ((0.00390625) * (1 - a) * (1 - b) * (1 - 9 * (a * a)) * (1 - 9 * (b * b)));
    double n1 = ((-0.03515625) * (1 - b) * (1 - 3 * a) * (1 - (a * a)) * (1 - 9 * (b * b)));
    double n2 = ((-0.03515625) * (1 - b) * (1 + 3 * a) * (1 - (a * a)) * (1 - 9 * (b * b)));
    double n3 = ((0.00390625) * (1 + a) * (1 - b) * (1 - 9 * (a * a)) * (1 - 9 * (b * b)));
    double n4 = ((-0.03515625) * (1 + a) * (1 - 3 * b) * (1 - 9 * (a * a)) * (1 - (b * b)));
    double n5 = ((-0.03515625) * (1 + a) * (1 + 3 * b) * (1 - 9 * (a * a)) * (1 - (b * b)));
    double n6 = ((0.00390625) * (1 + a) * (1 + b) * (1 - 9 * (a * a)) * (1 - 9 * (b * b)));
    double n7 = ((-0.03515625) * (1 + 3 * a) * (1 + b) * (1 - (a * a)) * (1 - 9 * (b * b)));
    double n8 = ((-0.03515625) * (1 - 3 * a) * (1 + b) * (1 - (a * a)) * (1 - 9 * (b * b)));
    double n9 = ((0.00390625) * (1 - a) * (1 + b) * (1 - 9 * (a * a)) * (1 - 9 * (b * b)));
    double n10 = ((-0.03515625) * (1 - a) * (1 + 3 * b) * (1 - 9 * (a * a)) * (1 - (b * b)));
    double n11 = ((-0.03515625) * (1 - a) * (1 - 3 * b) * (1 - 9 * (a * a)) * (1 - (b * b)));
    double n12 = ((0.31640625) * (1 - 3 * a) * (1 - 3 * b) * (1 - (a * a)) * (1 - (b * b)));
    double n13 = ((0.31640625) * (1 + 3 * a) * (1 - 3 * b) * (1 - (a * a)) * (1 - (b * b)));
    double n14 = ((0.31640625) * (1 + 3 * a) * (1 + 3 * b) * (1 - (a * a)) * (1 - (b * b)));
    double n15 = ((0.31640625) * (1 - 3 * a) * (1 + 3 * b) * (1 - (a * a)) * (1 - (b * b)));

    n.setElement(0, n0);
    n.setElement(1, n1);
    n.setElement(2, n2);
    n.setElement(3, n3);
    n.setElement(4, n4);
    n.setElement(5, n5);
    n.setElement(6, n6);
    n.setElement(7, n7);
    n.setElement(8, n8);
    n.setElement(9, n9);
    n.setElement(10, n10);
    n.setElement(11, n11);
    n.setElement(12, n12);
    n.setElement(13, n13);
    n.setElement(14, n14);
    n.setElement(15, n15);

    return (n);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
    double a = g[0]; // g[0] refere-se a coordenada xi
    double b = g[1]; // g[1] refere-se a coordenada eta

    IMatrix dl = new IMatrix(2, 16);

    // derivadas em relacao a xi (a = xi e b = eta)
    double dl0 = ((-0.00390625) * (1 - (9 * (a * a))) * (1 - b) * (1 - (9 * (b * b))))
        - ((0.0703125) * a * (1 - a) * (1 - b) * (1 - (9 * (b * b))));
    double dl1 = ((0.10546875) * (1 - (a * a)) * (1 - b) * (1 - (9 * (b * b))))
        + ((0.0703125) * a * (1 - (3 * a)) * (1 - b) * (1 - (9 * (b * b))));
    double dl2 = ((-0.10546875) * (1 - (a * a)) * (1 - b) * (1 - (9 * (b * b))))
        + ((0.0703125) * a * (1 + (3 * a)) * (1 - b) * (1 - (9 * (b * b))));
    double dl3 = ((0.00390625) * (1 - (9 * (a * a))) * (1 - b) * (1 - (9 * (b * b))))
        - ((0.0703125) * a * (1 + a) * (1 - b) * (1 - (9 * (b * b))));
    double dl4 = ((-0.03515625) * (1 - (9 * (a * a))) * (1 - (3 * b)) * (1 - (b * b)))
        + ((0.6328125) * a * (1 + a) * (1 - (3 * b)) * (1 - (b * b)));
    double dl5 = ((-0.03515625) * (1 - (9 * (a * a))) * (1 + (3 * b)) * (1 - (b * b)))
        + ((0.6328125) * a * (1 + a) * (1 + (3 * b)) * (1 - (b * b)));
    double dl6 = ((0.00390625) * (1 - (9 * (a * a))) * (1 + b) * (1 - (9 * (b * b))))
        - ((0.0703125) * a * (1 + a) * (1 + b) * (1 - (9 * (b * b))));
    double dl7 = ((-0.10546875) * (1 - (a * a)) * (1 + b) * (1 - (9 * (b * b))))
        + ((0.0703125) * a * (1 + (3 * a)) * (1 + b) * (1 - (9 * (b * b))));
    double dl8 = ((0.10546875) * (1 - (a * a)) * (1 + b) * (1 - (9 * (b * b))))
        + ((0.0703125) * (1 - (3 * a)) * a * (1 + b) * (1 - (9 * (b * b))));
    double dl9 = ((-0.00390625) * (1 - (9 * (a * a))) * (1 + b) * (1 - (9 * (b * b))))
        - ((0.0703125) * a * (1 - a) * (1 + b) * (1 - (9 * (b * b))));
    double dl10 = ((0.03515625) * (1 - (9 * (a * a))) * (1 + (3 * b)) * (1 - (b * b)))
        + ((0.6328125) * (1 - a) * a * (1 + (3 * b)) * (1 - (b * b)));
    double dl11 = ((0.03515625) * (1 - (9 * (a * a))) * (1 - (3 * b)) * (1 - (b * b)))
        + ((0.6328125) * (1 - a) * a * (1 - (3 * b)) * (1 - (b * b)));
    double dl12 = ((-0.94921875) * (1 - (a * a)) * (1 - (3 * b)) * (1 - (b * b)))
        - ((0.6328125) * (1 - (3 * a)) * a * (1 - (3 * b)) * (1 - (b * b)));
    double dl13 = ((0.94921875) * (1 - (a * a)) * (1 - (3 * b)) * (1 - (b * b)))
        - ((0.6328125) * (1 + (3 * a)) * a * (1 - (3 * b)) * (1 - (b * b)));
    double dl14 = ((0.94921875) * (1 - (a * a)) * (1 + (3 * b)) * (1 - (b * b)))
        - ((0.6328125) * (1 + (3 * a)) * a * (1 + (3 * b)) * (1 - (b * b)));
    double dl15 = ((-0.94921875) * (1 - (a * a)) * (1 + (3 * b)) * (1 - (b * b)))
        - ((0.6328125) * (1 - (3 * a)) * a * (1 + (3 * b)) * (1 - (b * b)));

    // derivadas em relacao a eta (a = xi e b = eta)
    double dl16 = ((-0.00390625) * (1 - a) * (1 - (9 * (a * a))) * (1 - (9 * (b * b))))
        - ((0.0703125) * (1 - a) * (1 - (9 * (a * a))) * (1 - b) * b);
    double dl17 = ((0.03515625) * (1 - (3 * a)) * (1 - (a * a)) * (1 - (9 * (b * b))))
        + ((0.6328125) * (1 - (3 * a)) * (1 - (a * a)) * (1 - b) * b);
    double dl18 = ((0.03515625) * (1 + (3 * a)) * (1 - (a * a)) * (1 - (9 * (b * b))))
        + ((0.6328125) * (1 + (3 * a)) * (1 - (a * a)) * (1 - b) * b);
    double dl19 = ((-0.00390625) * (1 + a) * (1 - (9 * (a * a))) * (1 - (9 * (b * b))))
        - ((0.0703125) * (1 + a) * (1 - (9 * (a * a))) * (1 - b) * b);
    double dl20 = ((0.10546875) * (1 + a) * (1 - (9 * (a * a))) * (1 - (b * b)))
        + ((0.0703125) * (1 + a) * (1 - (9 * (a * a))) * (1 - (3 * b)) * b);
    double dl21 = ((-0.10546875) * (1 + a) * (1 - (9 * (a * a))) * (1 - (b * b)))
        + ((0.0703125) * (1 + a) * (1 - (9 * (a * a))) * (1 + (3 * b)) * b);
    double dl22 = ((0.00390625) * (1 + a) * (1 - (9 * (a * a))) * (1 - (9 * (b * b))))
        - ((0.0703125) * (1 + a) * (1 - (9 * (a * a))) * (1 + b) * b);
    double dl23 = ((-0.03515625) * (1 + (3 * a)) * (1 - (a * a)) * (1 - (9 * (b * b))))
        + ((0.6328125) * (1 + (3 * a)) * (1 - (a * a)) * (1 + b) * b);
    double dl24 = ((-0.03515625) * (1 - (3 * a)) * (1 - (a * a)) * (1 - (9 * (b * b))))
        + ((0.6328125) * (1 - (3 * a)) * (1 - (a * a)) * (1 + b) * b);
    double dl25 = ((0.00390625) * (1 - a) * (1 - (9 * (a * a))) * (1 - (9 * (b * b))))
        - ((0.0703125) * (1 - a) * (1 - (9 * (a * a))) * (1 + b) * b);
    double dl26 = ((-0.10546875) * (1 - a) * (1 - (9 * (a * a))) * (1 - (b * b)))
        + ((0.0703125) * (1 - a) * (1 - (9 * (a * a))) * (1 + (3 * b)) * b);
    double dl27 = ((0.10546875) * (1 - a) * (1 - (9 * (a * a))) * (1 - (b * b)))
        + ((0.0703125) * (1 - a) * (1 - (9 * (a * a))) * (1 - (3 * b)) * b);
    double dl28 = ((-0.94921875) * (1 - (3 * a)) * (1 - (a * a)) * (1 - (b * b)))
        - ((0.6328125) * (1 - (3 * a)) * (1 - (a * a)) * (1 - (3 * b)) * b);
    double dl29 = ((-0.94921875) * (1 + (3 * a)) * (1 - (a * a)) * (1 - (b * b)))
        - ((0.6328125) * (1 + (3 * a)) * (1 - (a * a)) * (1 - (3 * b)) * b);
    double dl30 = ((0.94921875) * (1 + (3 * a)) * (1 - (a * a)) * (1 - (b * b)))
        - ((0.6328125) * (1 + (3 * a)) * (1 - (a * a)) * (1 + (3 * b)) * b);
    double dl31 = ((0.94921875) * (1 - (3 * a)) * (1 - (a * a)) * (1 - (b * b)))
        - ((0.6328125) * (1 - (3 * a)) * (1 - (a * a)) * (1 + (3 * b)) * b);

    // derivadas em relacao a xi na linha 0 da IMatrix
    dl.setElement(0, 0, dl0);
    dl.setElement(0, 1, dl1);
    dl.setElement(0, 2, dl2);
    dl.setElement(0, 3, dl3);
    dl.setElement(0, 4, dl4);
    dl.setElement(0, 5, dl5);
    dl.setElement(0, 6, dl6);
    dl.setElement(0, 7, dl7);
    dl.setElement(0, 8, dl8);
    dl.setElement(0, 9, dl9);
    dl.setElement(0, 10, dl10);
    dl.setElement(0, 11, dl11);
    dl.setElement(0, 12, dl12);
    dl.setElement(0, 13, dl13);
    dl.setElement(0, 14, dl14);
    dl.setElement(0, 15, dl15);

    // derivadas em relacao a eta na linha 1 da IMatrix
    dl.setElement(1, 0, dl16);
    dl.setElement(1, 1, dl17);
    dl.setElement(1, 2, dl18);
    dl.setElement(1, 3, dl19);
    dl.setElement(1, 4, dl20);
    dl.setElement(1, 5, dl21);
    dl.setElement(1, 6, dl22);
    dl.setElement(1, 7, dl23);
    dl.setElement(1, 8, dl24);
    dl.setElement(1, 9, dl25);
    dl.setElement(1, 10, dl26);
    dl.setElement(1, 11, dl27);
    dl.setElement(1, 12, dl28);
    dl.setElement(1, 13, dl29);
    dl.setElement(1, 14, dl30);
    dl.setElement(1, 15, dl31);

    return (dl);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getNaturalNodalCoords() {
    IMatrix natCoords = new IMatrix(2, 16);

    // coordenadas naturais de xi
    natCoords.setElement(0, 0, -1);
    natCoords.setElement(0, 1, -(0.333333333333333333));
    natCoords.setElement(0, 2, (0.333333333333333333));
    natCoords.setElement(0, 3, 1);
    natCoords.setElement(0, 4, 1);
    natCoords.setElement(0, 5, 1);
    natCoords.setElement(0, 6, 1);
    natCoords.setElement(0, 7, (0.333333333333333333));
    natCoords.setElement(0, 8, -(0.333333333333333333));
    natCoords.setElement(0, 9, -1);
    natCoords.setElement(0, 10, -1);
    natCoords.setElement(0, 11, -1);
    natCoords.setElement(0, 12, -(0.333333333333333333));
    natCoords.setElement(0, 13, (0.333333333333333333));
    natCoords.setElement(0, 14, (0.333333333333333333));
    natCoords.setElement(0, 15, -(0.333333333333333333));

    // coodenadas naturais de eta
    natCoords.setElement(1, 0, -1);
    natCoords.setElement(1, 1, -1);
    natCoords.setElement(1, 2, -1);
    natCoords.setElement(1, 3, -1);
    natCoords.setElement(1, 4, -(0.333333333333333333));
    natCoords.setElement(1, 5, (0.333333333333333333));
    natCoords.setElement(1, 6, 1);
    natCoords.setElement(1, 7, 1);
    natCoords.setElement(1, 8, 1);
    natCoords.setElement(1, 9, 1);
    natCoords.setElement(1, 10, (0.333333333333333333));
    natCoords.setElement(1, 11, -(0.333333333333333333));
    natCoords.setElement(1, 12, -(0.333333333333333333));
    natCoords.setElement(1, 13, -(0.333333333333333333));
    natCoords.setElement(1, 14, (0.333333333333333333));
    natCoords.setElement(1, 15, (0.333333333333333333));

    return natCoords;
  }

  /** {@inheritDoc} */
  @Override
  public String getType() {
    return "Q16";
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getLineShape() {
    return new L4();
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getAreaShape() {
    return new Q16();
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getVolumeShape() {
    return new Q16();
  }

  /** {@inheritDoc} */
  @Override
  public int getIntegrationOrder() {
    return 4;
  }

  /** {@inheritDoc} */
  @Override
  public int[] getDerivedIntegrationOrder() {
    int[] a = { 4, 4 };
    return a;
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