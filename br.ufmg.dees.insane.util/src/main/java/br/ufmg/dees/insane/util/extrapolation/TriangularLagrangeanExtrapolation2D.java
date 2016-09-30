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

package br.ufmg.dees.insane.util.extrapolation;

import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.ArrayList;

/**
 * The class represents an extrapolation of values in two dimension.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since novenber 2006
 */
public class TriangularLagrangeanExtrapolation2D extends LagrangeanExtrapolation {

  /**
   * The default's constructor.
   */
  public TriangularLagrangeanExtrapolation2D() {

  }

  /**
   * Initializes the lagrangean extrapolation to it values and it coords.
   * 
   * @param natCoords
   *          natural coords
   * @param values
   *          values
   */
  public TriangularLagrangeanExtrapolation2D(ArrayList<INaturalCoords> natCoords, ArrayList<Double> values) {
    super(natCoords, values);
  }

  /**
   * The method return the qsi terms matrix of lagrangean's polynomial
   * respective to it natural coords.
   * 
   * @param p
   *          The natural coords.
   * @return fiQsi The matrix with qsi terms.
   */
  @Override
  protected IMatrix fiQsi(INaturalCoords p) {
    int num = this.getNaturalCoords().size();
    IMatrix fiQsi = new IMatrix(1, num);

    switch (num) {
    case 1:
      fiQsi.setElement(0, 0, 1);
      break;
    case 3:
      fiQsi.setElement(0, 0, 1);
      fiQsi.setElement(0, 1, p.getCsi1());
      fiQsi.setElement(0, 2, p.getCsi2());
      break;
    case 4:
      fiQsi.setElement(0, 0, 1);
      fiQsi.setElement(0, 1, p.getCsi1());
      fiQsi.setElement(0, 2, p.getCsi2());
      fiQsi.setElement(0, 3, p.getCsi1() * p.getCsi2());
      break;
    case 6:
      fiQsi.setElement(0, 0, 1);
      fiQsi.setElement(0, 1, p.getCsi1());
      fiQsi.setElement(0, 2, p.getCsi2());
      fiQsi.setElement(0, 3, p.getCsi1() * p.getCsi1());
      fiQsi.setElement(0, 5, p.getCsi1() * p.getCsi2());
      fiQsi.setElement(0, 4, p.getCsi2() * p.getCsi2());
      break;
    case 7:
      fiQsi.setElement(0, 0, 1);
      fiQsi.setElement(0, 1, p.getCsi1());
      fiQsi.setElement(0, 2, p.getCsi2());
      fiQsi.setElement(0, 3, p.getCsi1() * p.getCsi1());
      fiQsi.setElement(0, 4, p.getCsi1() * p.getCsi2());
      fiQsi.setElement(0, 5, p.getCsi2() * p.getCsi2());
      fiQsi.setElement(0, 6, p.getCsi1() * p.getCsi1() * p.getCsi2() * p.getCsi2());
      break;
    case 13:
      fiQsi.setElement(0, 0, 1);
      fiQsi.setElement(0, 1, p.getCsi1());
      fiQsi.setElement(0, 2, p.getCsi2());
      fiQsi.setElement(0, 3, p.getCsi1() * p.getCsi1());
      fiQsi.setElement(0, 4, p.getCsi1() * p.getCsi2());
      fiQsi.setElement(0, 5, p.getCsi2() * p.getCsi2());
      fiQsi.setElement(0, 6, p.getCsi1() * p.getCsi1() * p.getCsi1());
      fiQsi.setElement(0, 7, p.getCsi1() * p.getCsi1() * p.getCsi2());
      fiQsi.setElement(0, 8, p.getCsi1() * p.getCsi2() * p.getCsi2());
      fiQsi.setElement(0, 9, p.getCsi2() * p.getCsi2() * p.getCsi2());
      fiQsi.setElement(0, 10, p.getCsi1() * p.getCsi1() * p.getCsi1() * p.getCsi2());
      fiQsi.setElement(0, 11, p.getCsi1() * p.getCsi1() * p.getCsi2() * p.getCsi2());
      fiQsi.setElement(0, 12, p.getCsi1() * p.getCsi2() * p.getCsi2() * p.getCsi2());
      break;
    default:
      break;
    }

    return fiQsi;
  }

  /** {@inheritDoc} */
  @Override
  protected IMatrix fi(INaturalCoords p) {
    return fiQsi(p);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix mountG() {
    int num = this.getNaturalCoords().size();
    IMatrix g = new IMatrix(num, num);
    int cont = 0;
    for (int i = 0; i < num; i++) {
      for (int j = 0; j < num; j++) {
        g.setElement(i, j, fi(this.getNaturalCoords().get(cont)).getElement(0, j));
      }
      cont++;
    }
    return g;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix invG() {
    IMatrix invG = this.mountG().pseudoInverse();
    return invG;
  }

  /** {@inheritDoc} */
  @Override
  public double extrapolateTo(IPoint3d p) {
    INaturalCoords in = new INaturalCoords();
    in.setCsi1(p.getX());
    in.setCsi2(p.getY());
    in.setCsi3(p.getZ());
    double value = 0.0;
    IMatrix fi = this.fi(in);
    IMatrix invG = this.invG();
    IMatrix values = this.valuesMatrix();
    IMatrix aux = invG;
    aux.mul(values);
    fi.mul(aux);
    value = fi.getElement(0, 0);
    return value;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix valuesMatrix() {
    int num = this.getValues().size();
    IMatrix valuesMatrix = new IMatrix(num, 1);
    for (int i = 0; i < num; i++) {
      valuesMatrix.setElement(i, 0, this.getValues().get(i));
    }
    return valuesMatrix;
  }

}
