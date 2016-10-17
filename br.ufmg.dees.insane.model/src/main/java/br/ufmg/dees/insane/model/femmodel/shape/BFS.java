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
 * A class representing shape referring to the rectangular plate-bending element
 * conforming of four node developed by Bogner, Fox and Schmit, called BFS.
 * 
 * @author Samir Silva
 * @since 01/06/2006
 */
public class BFS extends NCSQuadrilateral implements Serializable {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN) {
    IMatrix j = this.getJacobian(getDerivedShapeFunction(g, cN), cN);
    double a = this.getCte(Math.abs(j.getElement(0, 0)), Math.abs(j.getElement(1, 0)));
    double b = this.getCte(Math.abs(j.getElement(0, 1)), Math.abs(j.getElement(1, 1)));

    double x = g[0]; // x = xi = (x-xo)/a
    double e = g[1]; // e = eta = (y-yo)/b

    IVector n = new IVector(16);

    double h1x = 0.25 * (2 - 3 * x + x * x * x);
    double h2x = 0.25 * (1 - x - x * x + x * x * x) * a;
    double h3x = 0.25 * (2 + 3 * x - x * x * x);
    double h4x = 0.25 * (-1 - x + x * x + x * x * x) * a;

    double h1y = 0.25 * (2 - 3 * e + e * e * e);
    double h2y = 0.25 * (1 - e - e * e + e * e * e) * b;
    double h3y = 0.25 * (2 + 3 * e - e * e * e);
    double h4y = 0.25 * (-1 - e + e * e + e * e * e) * b;

    double n0 = h1x * h1y;
    double n1 = h2x * h1y;
    double n2 = h1x * h2y;
    double n3 = h2x * h2y;

    double n4 = h3x * h1y;
    double n5 = h4x * h1y;
    double n6 = h3x * h2y;
    double n7 = h4x * h2y;

    double n8 = h3x * h3y;
    double n9 = h4x * h3y;
    double n10 = h3x * h4y;
    double n11 = h4x * h4y;

    double n12 = h1x * h3y;
    double n13 = h2x * h3y;
    double n14 = h1x * h4y;
    double n15 = h2x * h4y;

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
    // Utilizado as 1as. derivadas do elemento Q4, uma vez que este elemento
    // deve ser utilizado somente na forma retangular.

    double x = g[0];
    double e = g[1];

    IMatrix dl = new IMatrix(2, 4);

    // derivadas em relacao a xi (x = xi e e = eta)
    double dl0 = ((0.25) * (-1 + e));
    double dl1 = ((0.25) * (1 - e));
    double dl2 = ((0.25) * (1 + e));
    double dl3 = ((0.25) * (-1 - e));

    // derivadas em relacao a eta (x = xi e e = eta)
    double dl9 = ((0.25) * (-1 + x));
    double dl10 = ((0.25) * (-1 - x));
    double dl11 = ((0.25) * (1 + x));
    double dl12 = ((0.25) * (1 - x));

    // derivadas em relacao a xi na linha 0 da IMatrix
    dl.setElement(0, 0, dl0);
    dl.setElement(0, 1, dl1);
    dl.setElement(0, 2, dl2);
    dl.setElement(0, 3, dl3);

    // derivadas em relacao a eta na linha 1 da IMatrix
    dl.setElement(1, 0, dl9);
    dl.setElement(1, 1, dl10);
    dl.setElement(1, 2, dl11);
    dl.setElement(1, 3, dl12);

    return (dl);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getSecondDerivedShapeFunction(double[] g, IMatrix cN) {
    IMatrix j = this.getJacobian(getDerivedShapeFunction(g, cN), cN);
    double a = this.getCte(Math.abs(j.getElement(0, 0)), Math.abs(j.getElement(1, 0)));
    double b = this.getCte(Math.abs(j.getElement(0, 1)), Math.abs(j.getElement(1, 1)));

    double x = g[0]; // x = xi = (x-xo)/a
    double e = g[1]; // e = eta = (y-yo)/b

    IMatrix dll = new IMatrix(3, 16);

    double dll0 = (3 / (2 * a * a)) * x * (0.5 - 0.75 * e + 0.25 * e * e * e);
    double dll1 = (3 / (2 * b * b)) * (0.5 - 0.75 * x + 0.25 * x * x * x) * e;
    double dll2 = (1 / (a * b)) * (-0.75 + 0.75 * x * x) * (-0.75 + 0.75 * e * e);

    double dll3 = (1 / a) * (-0.5 + 1.5 * x) * (0.5 - 0.75 * e + 0.25 * e * e * e);
    double dll4 = (3 / (2 * b * b)) * (0.25 - 0.25 * x - 0.25 * x * x + 0.25 * x * x * x) * a * e;
    double dll5 = (1 / b) * (-0.25 - 0.5 * x + 0.75 * x * x) * (-0.75 + 0.75 * e * e);

    double dll6 = (3 / (2 * a * a)) * x * (0.25 - 0.25 * e - 0.25 * e * e + 0.25 * e * e * e) * b;
    double dll7 = (1 / b) * (0.5 - 0.75 * x + 0.25 * x * x * x) * (-0.5 + 1.5 * e);
    double dll8 = (1 / a) * (-0.75 + 0.75 * x * x) * (-0.25 - 0.5 * e + 0.75 * e * e);

    double dll9 = (1 / a) * (-0.5 + 1.5 * x) * (0.25 - 0.25 * e - 0.25 * e * e + 0.25 * e * e * e) * b;
    double dll10 = (1 / b) * (0.25 - 0.25 * x - 0.25 * x * x + 0.25 * x * x * x) * a * (-0.5 + 1.5 * e);
    double dll11 = (-0.25 - 0.5 * x + 0.75 * x * x) * (-0.25 - 0.5 * e + 0.75 * e * e);

    double dll12 = (-3 / (2 * a * a)) * x * (0.5 - 0.75 * e + 0.25 * e * e * e);
    double dll13 = (3 / (2 * b * b)) * (0.5 + 0.75 * x - 0.25 * x * x * x) * e;
    double dll14 = (1 / (a * b)) * (0.75 - 0.75 * x * x) * (-0.75 + 0.75 * e * e);

    double dll15 = (1 / a) * (0.5 + 1.5 * x) * (0.5 - 0.75 * e + 0.25 * e * e * e);
    double dll16 = (3 / (2 * b * b)) * (-0.25 - 0.25 * x + 0.25 * x * x + 0.25 * x * x * x) * a * e;
    double dll17 = (1 / b) * (-0.25 + 0.5 * x + 0.75 * x * x) * (-0.75 + 0.75 * e * e);

    double dll18 = (-3 / (2 * a * a)) * x * (0.25 - 0.25 * e - 0.25 * e * e + 0.25 * e * e * e) * b;
    double dll19 = (1 / b) * (0.5 + 0.75 * x - 0.25 * x * x * x) * (-0.5 + 1.5 * e);
    double dll20 = (1 / a) * (0.75 - 0.75 * x * x) * (-0.25 - 0.5 * e + 0.75 * e * e);

    double dll21 = (1 / a) * (0.5 + 1.5 * x) * (0.25 - 0.25 * e - 0.25 * e * e + 0.25 * e * e * e) * b;
    double dll22 = (1 / b) * (-0.25 - 0.25 * x + 0.25 * x * x + 0.25 * x * x * x) * a * (-0.5 + 1.5 * e);
    double dll23 = (-0.25 + 0.5 * x + 0.75 * x * x) * (-0.25 - 0.5 * e + 0.75 * e * e);

    double dll24 = (-3 / (2 * a * a)) * x * (0.5 + 0.75 * e - 0.25 * e * e * e);
    double dll25 = (-3 / (2 * b * b)) * (0.5 + 0.75 * x - 0.25 * x * x * x) * e;
    double dll26 = (1 / (a * b)) * (0.75 - 0.75 * x * x) * (0.75 - 0.75 * e * e);

    double dll27 = (1 / a) * (0.5 + 1.5 * x) * (0.5 + 0.75 * e - 0.25 * e * e * e);
    double dll28 = (-3 / (2 * b * b)) * (-0.25 - 0.25 * x + 0.25 * x * x + 0.25 * x * x * x) * a * e;
    double dll29 = (1 / b) * (-0.25 + 0.5 * x + 0.75 * x * x) * (0.75 - 0.75 * e * e);

    double dll30 = (-3 / (2 * a * a)) * x * (-0.25 - 0.25 * e + 0.25 * e * e + 0.25 * e * e * e) * b;
    double dll31 = (1 / b) * (0.5 + 0.75 * x - 0.25 * x * x * x) * (0.5 + 1.5 * e);
    double dll32 = (1 / a) * (0.75 - 0.75 * x * x) * (-0.25 + 0.5 * e + 0.75 * e * e);

    double dll33 = (1 / a) * (0.5 + 1.5 * x) * (-0.25 - 0.25 * e + 0.25 * e * e + 0.25 * e * e * e) * b;
    double dll34 = (1 / b) * (-0.25 - 0.25 * x + 0.25 * x * x + 0.25 * x * x * x) * a * (0.5 + 1.5 * e);
    double dll35 = (-0.25 + 0.5 * x + 0.75 * x * x) * (-0.25 + 0.5 * e + 0.75 * e * e);

    double dll36 = (3 / (2 * a * a)) * x * (0.5 + 0.75 * e - 0.25 * e * e * e);
    double dll37 = (-3 / (2 * b * b)) * (0.5 - 0.75 * x + 0.25 * x * x * x) * e;
    double dll38 = (1 / (a * b)) * (-0.75 + 0.75 * x * x) * (0.75 - 0.75 * e * e);

    double dll39 = (1 / a) * (-0.5 + 1.5 * x) * (0.5 + 0.75 * e - 0.25 * e * e * e);
    double dll40 = (-3 / (2 * b * b)) * (0.25 - 0.25 * x - 0.25 * x * x + 0.25 * x * x * x) * a * e;
    double dll41 = (1 / b) * (-0.25 - 0.5 * x + 0.75 * x * x) * (0.75 - 0.75 * e * e);

    double dll42 = (3 / (2 * a * a)) * x * (-0.25 - 0.25 * e + 0.25 * e * e + 0.25 * e * e * e) * b;
    double dll43 = (1 / b) * (0.5 - 0.75 * x + 0.25 * x * x * x) * (0.5 + 1.5 * e);
    double dll44 = (1 / a) * (-0.75 + 0.75 * x * x) * (-0.25 + 0.5 * e + 0.75 * e * e);

    double dll45 = (1 / a) * (-0.5 + 1.5 * x) * (-0.25 - 0.25 * e + 0.25 * e * e + 0.25 * e * e * e) * b;
    double dll46 = (1 / b) * (0.25 - 0.25 * x - 0.25 * x * x + 0.25 * x * x * x) * a * (0.5 + 1.5 * e);
    double dll47 = (-0.25 - 0.5 * x + 0.75 * x * x) * (-0.25 + 0.5 * e + 0.75 * e * e);

    dll.setElement(0, 0, dll0);
    dll.setElement(0, 1, dll3);
    dll.setElement(0, 2, dll6);
    dll.setElement(0, 3, dll9);
    dll.setElement(1, 0, dll1);
    dll.setElement(1, 1, dll4);
    dll.setElement(1, 2, dll7);
    dll.setElement(1, 3, dll10);
    dll.setElement(2, 0, dll2);
    dll.setElement(2, 1, dll5);
    dll.setElement(2, 2, dll8);
    dll.setElement(2, 3, dll11);

    dll.setElement(0, 4, dll12);
    dll.setElement(0, 5, dll15);
    dll.setElement(0, 6, dll18);
    dll.setElement(0, 7, dll21);
    dll.setElement(1, 4, dll13);
    dll.setElement(1, 5, dll16);
    dll.setElement(1, 6, dll19);
    dll.setElement(1, 7, dll22);
    dll.setElement(2, 4, dll14);
    dll.setElement(2, 5, dll17);
    dll.setElement(2, 6, dll20);
    dll.setElement(2, 7, dll23);

    dll.setElement(0, 8, dll24);
    dll.setElement(0, 9, dll27);
    dll.setElement(0, 10, dll30);
    dll.setElement(0, 11, dll33);
    dll.setElement(1, 8, dll25);
    dll.setElement(1, 9, dll28);
    dll.setElement(1, 10, dll31);
    dll.setElement(1, 11, dll34);
    dll.setElement(2, 8, dll26);
    dll.setElement(2, 9, dll29);
    dll.setElement(2, 10, dll32);
    dll.setElement(2, 11, dll35);

    dll.setElement(0, 12, dll36);
    dll.setElement(0, 13, dll39);
    dll.setElement(0, 14, dll42);
    dll.setElement(0, 15, dll45);
    dll.setElement(1, 12, dll37);
    dll.setElement(1, 13, dll40);
    dll.setElement(1, 14, dll43);
    dll.setElement(1, 15, dll46);
    dll.setElement(2, 12, dll38);
    dll.setElement(2, 13, dll41);
    dll.setElement(2, 14, dll44);
    dll.setElement(2, 15, dll47);

    return (dll);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getNaturalNodalCoords() {
    IMatrix natCoords = new IMatrix(2, 4);

    // natural coods xi
    natCoords.setElement(0, 0, -1);
    natCoords.setElement(0, 1, 1);
    natCoords.setElement(0, 2, 1);
    natCoords.setElement(0, 3, -1);

    // natural coods eta
    natCoords.setElement(1, 0, -1);
    natCoords.setElement(1, 1, -1);
    natCoords.setElement(1, 2, 1);
    natCoords.setElement(1, 3, 1);

    return natCoords;
  }

  /** {@inheritDoc} */
  @Override
  public String getType() {
    return "BFS";
  }

  /**
   * Returns the jacobian matrix.
   * 
   * @param dl The matrix of local derivates.
   * @param cN The matrix of nodal coordinates.
   * @return dl * cN The jacobian matrix.
   */
  private IMatrix getJacobian(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(dl.getNumRow(), cN.getNumCol());
    jacobian.mul(dl, cN);
    return (jacobian);
  }

  /**
   * 
   * @param x x
   * @param y y
   * @return cte
   */
  private double getCte(double x, double y) {
    if (x > y) {
      return x;
    } else {
      return y;
    }
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getLineShape() {
    return new L2();
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getAreaShape() {
    return new Q4();
  }

  /** {@inheritDoc} */
  @Override
  public NaturalCoordsShape getVolumeShape() {
    return new Q4();
  }

  /** {@inheritDoc} */
  @Override
  public int[] getDerivedIntegrationOrder() {
    int[] a = { 4, 4 };
    return a;
  }

  /** {@inheritDoc} */
  @Override
  public int getIntegrationOrder() {
    return 4;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfNodes() {
    return 4;
  }

}
