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
 * A class representing shape referring to the triangular plate-bending element
 * nonconforming of three nodes developed by Cheung, King and Zienkiewicz called
 * CKZ triangle.
 * 
 * @author Samir Silva
 * @since 18/08/2006
 */
public class CKZ extends NCSTriangular implements Serializable {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN) {
    double a = g[0];
    double b = g[1];
    double c = 1 - a - b;

    double x1 = cN.getElement(0, 0);
    double x2 = cN.getElement(1, 0);
    double x3 = cN.getElement(2, 0);

    double y1 = cN.getElement(0, 1);
    double y2 = cN.getElement(1, 1);
    double y3 = cN.getElement(2, 1);

    double a1 = -(x2 - x3);
    double a2 = -(x3 - x1);
    double a3 = -(x1 - x2);

    double b1 = (y2 - y3);
    double b2 = (y3 - y1);
    double b3 = (y1 - y2);

    IVector n = new IVector(9);

    double n0 = a + a * a * b + a * a * c - a * b * b - a * c * c;
    double n1 = a3 * (a * a * b + (0.5 * a * b * c)) - a2 * (a * a * c + (0.5 * a * b * c));
    double n2 = b3 * (a * a * b + (0.5 * a * b * c)) - b2 * (a * a * c + (0.5 * a * b * c));

    double n3 = b + b * b * c + b * b * a - b * c * c - b * a * a;
    double n4 = a1 * (b * b * c + (0.5 * a * b * c)) - a3 * (a * b * b + (0.5 * a * b * c));
    double n5 = b1 * (b * b * c + (0.5 * a * b * c)) - b3 * (a * b * b + (0.5 * a * b * c));

    double n6 = c + c * c * a + c * c * b - c * a * a - c * b * b;
    double n7 = a2 * (c * c * a + (0.5 * a * b * c)) - a1 * (b * c * c + (0.5 * a * b * c));
    double n8 = b2 * (c * c * a + (0.5 * a * b * c)) - b1 * (b * c * c + (0.5 * a * b * c));

    n.setElement(0, n0);
    n.setElement(1, n1);
    n.setElement(2, -n2);
    n.setElement(3, n3);
    n.setElement(4, n4);
    n.setElement(5, -n5);
    n.setElement(6, n6);
    n.setElement(7, n7);
    n.setElement(8, -n8);

    return (n);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
    // Utilizado as 1as. derivadas do elemento T3.

    // Derivadas do elemento parametrico de 3 nos (T3)
    IMatrix dl = new IMatrix(2, 3);

    // derivadas em relacao a xi_1 (a = xi_1 e b = xi_2)
    double dl0 = (1);
    double dl1 = (0);
    double dl2 = (-1);
    // derivadas em relacao a xi_2 (a = xi_1 e b = xi_2)
    double dl3 = (0);
    double dl4 = (1);
    double dl5 = (-1);

    // derivadas em relacao a xi_1 na linha 0 da IMatrix
    dl.setElement(0, 0, dl0);
    dl.setElement(0, 1, dl1);
    dl.setElement(0, 2, dl2);
    // derivadas em relacao a xi_2 na linha 1 da IMatrix
    dl.setElement(1, 0, dl3);
    dl.setElement(1, 1, dl4);
    dl.setElement(1, 2, dl5);

    return (dl);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getSecondDerivedShapeFunction(double[] g, IMatrix cN) {
    double a = g[0];
    double b = g[1];
    double c = 1 - a - b;

    double x1 = cN.getElement(0, 0);
    double x2 = cN.getElement(1, 0);
    double x3 = cN.getElement(2, 0);

    double y1 = cN.getElement(0, 1);
    double y2 = cN.getElement(1, 1);
    double y3 = cN.getElement(2, 1);

    double a1 = -(x2 - x3);
    double a2 = -(x3 - x1);
    double a3 = -(x1 - x2);

    double b1 = (y2 - y3);
    double b2 = (y3 - y1);
    double b3 = (y1 - y2);

    double aa = 0.5 * (x2 * y3 + x3 * y1 + x1 * y2 - (x2 * y1 + x1 * y3 + x3 * y2));

    IMatrix dll = new IMatrix(3, 9);

    double dll0 = 0.5 * (b1 * b1 * b + b1 * b1 * c + 2 * b1 * b2 * a - 2 * b1 * b2 * b + 2 * b1 * b3 * a
        - 2 * b1 * b3 * c - b2 * b2 * a - b3 * b3 * a) / (aa * aa);
    double dll1 = 0.5 * (a1 * a1 * b + a1 * a1 * c + 2 * a1 * a2 * a - 2 * a1 * a2 * b + 2 * a1 * a3 * a
        - 2 * a1 * a3 * c - a2 * a2 * a - a3 * a3 * a) / (aa * aa);
    double dll2 = 0.5 * (b1 * a1 * b + b1 * a1 * c + b1 * a2 * a - b1 * a2 * b + b1 * a3 * a - b1 * a3 * c + b2 * a1 * a
        - b2 * a1 * b - b2 * a2 * a + b3 * a1 * a - b3 * a1 * c - b3 * a3 * a) / (aa * aa);

    double dll3 = -0.25
        * (-2 * b1 * b1 * a3 * b + 2 * b1 * b1 * a2 * c - 4 * b1 * b2 * a3 * a - b1 * b2 * a3 * c + b1 * b2 * a2 * c
            - b1 * b3 * a3 * b + 4 * b1 * b3 * a2 * a + b1 * b3 * a2 * b - b2 * b3 * a3 * a + b2 * b3 * a2 * a)
        / (aa * aa);
    double dll4 = -0.25 * (-2 * a1 * a1 * a3 * b + 2 * a1 * a1 * a2 * c - a1 * a2 * a3 * c + a1 * a2 * a2 * c
        - a1 * a3 * a3 * b + a1 * a3 * a2 * b - a2 * a3 * a3 * a + a2 * a2 * a3 * a) / (aa * aa);
    double dll5 = -0.125 * (-4 * a1 * a3 * b1 * b + 4 * a1 * a2 * b1 * c - a2 * b1 * a3 * c + a2 * a2 * b1 * c
        - a3 * a3 * b1 * b + a2 * a3 * b1 * b - 4 * a1 * a3 * b2 * a - a1 * a3 * b2 * c + a1 * a2 * b2 * c
        - a3 * a3 * b2 * a + a2 * a3 * b2 * a - a1 * a3 * b3 * b + 4 * a1 * a2 * b3 * a + a1 * a2 * b3 * b
        - a2 * a3 * b3 * a + a2 * a2 * b3 * a) / (aa * aa);

    double dll6 = -0.25 * (-2 * b1 * b1 * b3 * b + 2 * b1 * b1 * b2 * c - b1 * b2 * b3 * c + b1 * b2 * b2 * c
        - b1 * b3 * b3 * b + b1 * b3 * b2 * b - b2 * b3 * b3 * a + b2 * b2 * b3 * a) / (aa * aa);
    double dll7 = -0.25
        * (-2 * a1 * a1 * b3 * b + 2 * a1 * a1 * b2 * c - 4 * a1 * a2 * b3 * a - a1 * a2 * b3 * c + a1 * a2 * b2 * c
            - a1 * a3 * b3 * b + 4 * a1 * a3 * b2 * a + a1 * a3 * b2 * b - a2 * a3 * b3 * a + a2 * a3 * b2 * a)
        / (aa * aa);
    double dll8 = -0.125 * (-4 * b1 * b3 * a1 * b + 4 * b1 * b2 * a1 * c - 4 * b1 * b3 * a2 * a - b1 * b3 * a2 * c
        + b1 * b2 * a2 * c - b1 * b3 * a3 * b + 4 * b1 * b2 * a3 * a + b1 * b2 * a3 * b - b2 * b3 * a1 * c
        + b2 * b2 * a1 * c - b2 * b3 * a3 * a + b2 * b2 * a3 * a - b3 * b3 * a1 * b + b2 * b3 * a1 * b
        - b3 * b3 * a2 * a + b2 * b3 * a2 * a) / (aa * aa);

    double dll9 = -0.5 * (b1 * b1 * b - 2 * b1 * b2 * b + 2 * b1 * b2 * a - b2 * b2 * c - b2 * b2 * a - 2 * b2 * b3 * b
        + 2 * b2 * b3 * c + b3 * b3 * b) / (aa * aa);
    double dll10 = -0.5 * (a1 * a1 * b - 2 * a1 * a2 * b + 2 * a1 * a2 * a - a2 * a2 * c - a2 * a2 * a - 2 * a2 * a3 * b
        + 2 * a2 * a3 * c + a3 * a3 * b) / (aa * aa);
    double dll11 = -0.5 * (b1 * a1 * b - b1 * a2 * b + b1 * a2 * a - b2 * a1 * b + b2 * a1 * a - b2 * a2 * c
        - b2 * a2 * a - b2 * a3 * b + b2 * a3 * c - b3 * a2 * b + b3 * a2 * c + b3 * a3 * b) / (aa * aa);

    double dll12 = 0.25
        * (b1 * b2 * a1 * c - 4 * b1 * b2 * a3 * b - b1 * b2 * a3 * c + b1 * b3 * a1 * b - b1 * b3 * a3 * b
            + 2 * b2 * b2 * a1 * c - 2 * b2 * b2 * a3 * a + 4 * b2 * b3 * a1 * b + b2 * b3 * a1 * a - b2 * b3 * a3 * a)
        / (aa * aa);
    double dll13 = 0.25 * (a1 * a1 * a2 * c - a1 * a2 * a3 * c + a1 * a1 * a3 * b - a1 * a3 * a3 * b
        + 2 * a1 * a2 * a2 * c - 2 * a2 * a2 * a3 * a + a2 * a1 * a3 * a - a2 * a3 * a3 * a) / (aa * aa);
    double dll14 = 0.125 * (a1 * a2 * b1 * c - 4 * a2 * a3 * b1 * b - a2 * b1 * a3 * c + a1 * a3 * b1 * b
        - a3 * a3 * b1 * b + a1 * a1 * b2 * c - a1 * a3 * b2 * c + 4 * a1 * a2 * b2 * c - 4 * a2 * a3 * b2 * a
        + a1 * a3 * b2 * a - a3 * a3 * b2 * a + a1 * a1 * b3 * b - a1 * a3 * b3 * b + 4 * a1 * a2 * b3 * b
        + a1 * a2 * b3 * a - a2 * a3 * b3 * a) / (aa * aa);

    double dll15 = 0.25 * (b1 * b1 * b2 * c - b1 * b2 * b3 * c + b1 * b1 * b3 * b - b1 * b3 * b3 * b
        + 2 * b1 * b2 * b2 * c - 2 * b2 * b2 * b3 * a + b2 * b1 * b3 * a - b2 * b3 * b3 * a) / (aa * aa);
    double dll16 = 0.25
        * (a1 * a2 * b1 * c - 4 * a1 * a2 * b3 * b - a1 * a2 * b3 * c + a1 * a3 * b1 * b - a1 * a3 * b3 * b
            + 2 * a2 * a2 * b1 * c - 2 * a2 * a2 * b3 * a + 4 * a2 * a3 * b1 * b + a2 * b1 * a3 * a - a2 * a3 * b3 * a)
        / (aa * aa);
    double dll17 = 0.125 * (b1 * b1 * a2 * c - b1 * b3 * a2 * c + b1 * b1 * a3 * b - b1 * b3 * a3 * b + b1 * b2 * a1 * c
        - 4 * b2 * b3 * a1 * b - b2 * b3 * a1 * c + 4 * b1 * b2 * a2 * c - 4 * b2 * b3 * a2 * a + 4 * b1 * b2 * a3 * b
        + b1 * b2 * a3 * a - b2 * b3 * a3 * a + b1 * b3 * a1 * b - b3 * b3 * a1 * b + b1 * b3 * a2 * a
        - b3 * b3 * a2 * a) / (aa * aa);

    double dll18 = -0.5 * (b1 * b1 * c - 2 * b1 * b3 * c + 2 * b1 * b3 * a + b2 * b2 * c - 2 * b2 * b3 * c
        + 2 * b2 * b3 * b - b3 * b3 * a - b3 * b3 * b) / (aa * aa);
    double dll19 = -0.5 * (a1 * a1 * c - 2 * a1 * a3 * c + 2 * a1 * a3 * a + a2 * a2 * c - 2 * a2 * a3 * c
        + 2 * a2 * a3 * b - a3 * a3 * a - a3 * a3 * b) / (aa * aa);
    double dll20 = -0.5 * (b1 * a1 * c - b1 * a3 * c + b1 * a3 * a + b2 * a2 * c - b2 * a3 * c + b2 * a3 * b
        - b3 * a1 * c + b3 * a1 * a - b3 * a2 * c + b3 * a2 * b - b3 * a3 * a - b3 * a3 * b) / (aa * aa);

    double dll21 = -0.25
        * (-b1 * b2 * a2 * c + b1 * b2 * a1 * c - 4 * b1 * b3 * a2 * c - b1 * b3 * a2 * b + b1 * b3 * a1 * b
            - b2 * b3 * a2 * a + 4 * b2 * b3 * a1 * c + b2 * b3 * a1 * a - 2 * b3 * b3 * a2 * a + 2 * b3 * b3 * a1 * b)
        / (aa * aa);
    double dll22 = -0.25 * (-a1 * a2 * a2 * c + a1 * a1 * a2 * c - a1 * a3 * a2 * b + a1 * a1 * a3 * b
        - a2 * a2 * a3 * a + a2 * a1 * a3 * a - 2 * a2 * a3 * a3 * a + 2 * a1 * a3 * a3 * b) / (aa * aa);
    double dll23 = -0.125 * (-a2 * a2 * b1 * c + a1 * a2 * b1 * c - 4 * a2 * b1 * a3 * c - a2 * a3 * b1 * b
        + a1 * a3 * b1 * b - a1 * a2 * b2 * c + a1 * a1 * b2 * c - a2 * a3 * b2 * a + 4 * a1 * a3 * b2 * c
        + a1 * a3 * b2 * a - a1 * a2 * b3 * b + a1 * a1 * b3 * b - a2 * a2 * b3 * a + a1 * a2 * b3 * a
        - 4 * a2 * a3 * b3 * a + 4 * a1 * a3 * b3 * b) / (aa * aa);

    double dll24 = -0.25 * (-b1 * b2 * b2 * c + b1 * b1 * b2 * c - b1 * b3 * b2 * b + b1 * b1 * b3 * b
        - b2 * b2 * b3 * a + b2 * b1 * b3 * a - 2 * b2 * b3 * b3 * a + 2 * b1 * b3 * b3 * b) / (aa * aa);
    double dll25 = -0.25
        * (-a1 * a2 * b2 * c + a1 * a2 * b1 * c - 4 * a1 * a3 * b2 * c - a1 * a3 * b2 * b + a1 * a3 * b1 * b
            - a2 * a3 * b2 * a + 4 * a2 * b1 * a3 * c + a2 * b1 * a3 * a - 2 * a3 * a3 * b2 * a + 2 * a3 * a3 * b1 * b)
        / (aa * aa);
    double dll26 = -0.125 * (-b1 * b2 * a2 * c + b1 * b1 * a2 * c - b1 * b2 * a3 * b + b1 * b1 * a3 * b
        - b2 * b2 * a1 * c + b1 * b2 * a1 * c - b2 * b2 * a3 * a + b1 * b2 * a3 * a - 4 * b2 * b3 * a1 * c
        - b2 * b3 * a1 * b + b1 * b3 * a1 * b - b2 * b3 * a2 * a + 4 * b1 * b3 * a2 * c + b1 * b3 * a2 * a
        - 4 * b2 * b3 * a3 * a + 4 * b1 * b3 * a3 * b) / (aa * aa);

    dll.setElement(0, 0, dll0);
    dll.setElement(0, 1, dll3);
    dll.setElement(0, 2, -dll6);
    dll.setElement(1, 0, dll1);
    dll.setElement(1, 1, dll4);
    dll.setElement(1, 2, -dll7);
    dll.setElement(2, 0, dll2);
    dll.setElement(2, 1, dll5);
    dll.setElement(2, 2, -dll8);

    dll.setElement(0, 3, dll9);
    dll.setElement(0, 4, dll12);
    dll.setElement(0, 5, -dll15);
    dll.setElement(1, 3, dll10);
    dll.setElement(1, 4, dll13);
    dll.setElement(1, 5, -dll16);
    dll.setElement(2, 3, dll11);
    dll.setElement(2, 4, dll14);
    dll.setElement(2, 5, -dll17);

    dll.setElement(0, 6, dll18);
    dll.setElement(0, 7, dll21);
    dll.setElement(0, 8, -dll24);
    dll.setElement(1, 6, dll19);
    dll.setElement(1, 7, dll22);
    dll.setElement(1, 8, -dll25);
    dll.setElement(2, 6, dll20);
    dll.setElement(2, 7, dll23);
    dll.setElement(2, 8, -dll26);

    return (dll);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getNaturalNodalCoords() {
    IMatrix natCoords = new IMatrix(2, 3);

    // coordenadas naturais de xi_1
    natCoords.setElement(0, 0, 1);
    natCoords.setElement(0, 1, 0);
    natCoords.setElement(0, 2, 0);

    // coordenadas naturais de xi_2
    natCoords.setElement(1, 0, 0);
    natCoords.setElement(1, 1, 1);
    natCoords.setElement(1, 2, 0);

    return natCoords;
  }

  /** {@inheritDoc} */
  @Override
  public String getType() {
    return "CKZ";
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getLineShape() {
    return new L2();
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getAreaShape() {
    return new T3();
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getVolumeShape() {
    return new T3();
  }

  /** {@inheritDoc} */
  @Override
  public int[] getDerivedIntegrationOrder() {
    int[] a = { 3 };
    return a;
  }

  /** {@inheritDoc} */
  @Override
  public int getIntegrationOrder() {
    return 3;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfNodes() {
    return 3;
  }

}
