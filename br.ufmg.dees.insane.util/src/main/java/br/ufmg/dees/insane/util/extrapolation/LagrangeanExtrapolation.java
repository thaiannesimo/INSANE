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
 * The class represents an lagrangean extrapolation.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since novenber 2006
 */
public abstract class LagrangeanExtrapolation {

  /** The natural coords of all known points. */
  private ArrayList<INaturalCoords> naturalCoords;

  /** The known values to respective points. */
  private ArrayList<Double> values;

  /**
   * The default's constructor.
   */
  public LagrangeanExtrapolation() {

  }

  /**
   * Initializes the lagrangean extrapolation to it values and it coords.
   * 
   * @param natCoords
   *          natCoords
   * @param values
   *          values
   */
  public LagrangeanExtrapolation(ArrayList<INaturalCoords> natCoords, ArrayList<Double> values) {
    this.naturalCoords = new ArrayList<INaturalCoords>();
    this.values = new ArrayList<Double>();
    this.naturalCoords = natCoords;
    this.values = values;
  }

  /**
   * The method return the qsi terms matrix of lagrangean's polynomial
   * respective to it natural coords.
   * 
   * @param p
   *          The natural coords.
   * @return fiQsi The matrix with qsi terms.
   */
  protected IMatrix fiQsi(INaturalCoords p) {
    int num = (int) Math.sqrt(this.naturalCoords.size());
    IMatrix fiQsi = new IMatrix(1, num);
    for (int i = 0; i < num; i++) {
      fiQsi.setElement(0, i, Math.pow(p.getCsi1(), i));
    }
    return fiQsi;
  }

  /**
   * The method return the eta terms matrix of lagrangean's polynomial
   * respective to it natural coords.
   * 
   * @param p
   *          The natural coords.
   * @return fiEta The matrix with eta terms.
   */
  protected IMatrix fiEta(INaturalCoords p) {
    int num = (int) Math.sqrt(this.naturalCoords.size());
    IMatrix fiEta = new IMatrix(1, num);
    for (int i = 0; i < num; i++) {
      fiEta.setElement(0, i, Math.pow(p.getCsi2(), i));
    }
    return fiEta;
  }

  /**
   * The method return the zeta terms matrix of lagrangean's polynomial
   * respective to it natural coords.
   * 
   * @param p
   *          The natural coords.
   * @return fiZeta The matrix with zeta terms.
   */
  protected IMatrix fiZeta(INaturalCoords p) {
    int num = (int) Math.sqrt(this.naturalCoords.size());
    IMatrix fiZeta = new IMatrix(1, num);
    for (int i = 0; i < num; i++) {
      fiZeta.setElement(0, i, Math.pow(p.getCsi3(), i));
    }
    return fiZeta;
  }

  /**
   * The method return the terms of lagrangean's polynomial respective to it
   * natural coords.
   * 
   * @param p
   *          natural coords
   * @return fi
   */
  protected abstract IMatrix fi(INaturalCoords p);

  /**
   * The method compute the G matrix.
   * 
   * @return g The G matrix of 1D extrapolation.
   */
  public IMatrix mountG() {
    int num = this.naturalCoords.size();
    IMatrix g = new IMatrix(num, num);
    int cont = 0;
    for (int i = 0; i < num; i++) {
      for (int j = 0; j < num; j++) {
        IMatrix fi = fi(this.naturalCoords.get(cont));
        g.setElement(i, j, fi.getElement(0, j));
      }
      cont++;
    }
    return g;
  }

  /**
   * The method compute the inverse of G matrix.
   * 
   * @return invG The inverse of G matrix of 1D extrapolation;
   */
  public IMatrix invG() {
    IMatrix invG = this.mountG().pseudoInverse();
    return invG;
  }

  /**
   * The extrapolatede values of a point.
   * 
   * @param p
   *          The coords of a the point
   * @return value The extrapolated value.
   */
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

  /**
   * The method return the matrix of values.
   * 
   * @return valuesMatrix The Value matrix of this extrapolation.
   */
  public IMatrix valuesMatrix() {
    int num = this.values.size();
    IMatrix valuesMatrix = new IMatrix(num, 1);
    for (int i = 0; i < num; i++) {
      valuesMatrix.setElement(i, 0, this.values.get(i));
    }
    return valuesMatrix;
  }

  /**
   * @return the naturalCoords
   */
  public ArrayList<INaturalCoords> getNaturalCoords() {
    return naturalCoords;
  }

  /**
   * @param naturalCoords
   *          the naturalCoords to set
   */
  public void setNaturalCoords(ArrayList<INaturalCoords> naturalCoords) {
    this.naturalCoords = naturalCoords;
  }

  /**
   * @return the values
   */
  public ArrayList<Double> getValues() {
    return values;
  }

  /**
   * @param values
   *          the values to set
   */
  public void setValues(ArrayList<Double> values) {
    this.values = values;
  }

}
