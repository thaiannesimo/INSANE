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

package br.ufmg.dees.insane.model.mfreemodel.influencedomain;

/**
 * A class representing an Influence Domain geometry.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since September 2009, last modified September 2009
 */

public class Rectangle extends Tensorial {

  /**
   * Default constructor for a unit square also setting its domain dimension.
   */
  public Rectangle() {
    // System.out.println("Rectangle default constructor");
    setSideX(1.0);
    setSideY(1.0);
    setDomain(2);
  }

  /**
   * Constructs a rectangle also setting its domain dimension.
   * 
   * @param sideX x-axis half length.
   * @param sideY y-axis half length.
   */
  public Rectangle(double sideX, double sideY) {
    // System.out.println("Rectangle constructor");
    setSideX(sideX);
    setSideY(sideY);
    setDomain(2);
  }

  // /** {@inheritDoc} */
  // @Override
  // public double getSide(int i) {
  // return this.side.getElement(i);
  // }
  //
  // /** {@inheritDoc} */
  // @Override
  // public void setSide(int i, double length) {
  // this.side.setElement(i, length);
  // }
  //
  // /** {@inheritDoc} */
  // @Override
  // public double getSideX() {
  // return this.side.getElement(0);
  // }
  //
  // /** {@inheritDoc} */
  // @Override
  // public void setSideX(double sideX) {
  // side.setElement(0, sideX);
  // }
  //
  // /** {@inheritDoc} */
  // @Override
  // public double getSideY() {
  // return this.side.getElement(1);
  // }
  //
  // /** {@inheritDoc} */
  // @Override
  // public void setSideY(double sideY) {
  // side.setElement(1, sideY);
  // }

  /** {@inheritDoc} */
  @Override
  public double getSideZ() {
    return 0;
  }

  /** {@inheritDoc} */
  @Override
  public void setSideZ(double sideZ) {

  }

  // /** {@inheritDoc} */
  // public boolean isInside(IPoint3d x, IPoint3d xI) {
  // double [] a = xI.getCoords();
  // double [] b = x.getCoords();
  // boolean inside = true;
  //
  // // loops over each side
  // for (int i = 0; i < getDomain(); i++) {
  // inside = (inside && (Math.abs(b[i] - a[i]) <= getSide(i)));
  // }
  // return inside;
  // }
  //
  // /** {@inheritDoc} */
  // public double getPointWeight(IPoint3d xq, MfreeNode xI) {
  // double r;
  // double w = 1.0;
  // WeightFunction wf = xI.getWeightFunction();
  // double[] xqCoord = xq.getCoords();
  // double[] xICoord = xI.getCoords();
  //
  // for (int i = 0; i < getDomain(); i++) {
  // r = Math.abs(xqCoord[i] - xICoord[i]) / getSide(i);
  // w *= wf.getValue(r);
  // }
  // return (w);
  // }
  //
  // /** {@inheritDoc} */
  // public IVector getPointWeightFirstDerivative(IPoint3d xq, MfreeNode xI) {
  // double d;
  // double ad;
  // double jac;
  // double r;
  // WeightFunction wf = xI.getWeightFunction();
  // int n = getDomain();
  // IVector w = new IVector(n);
  // IVector tw = new IVector(n);
  // IVector dw = new IVector(n);
  // double[] xqCoord = xq.getCoords();
  // double[] xICoord = xI.getCoords();
  //
  // for (int i = 0; i < n; i++) {
  // r = Math.abs(xqCoord[i] - xICoord[i]) / getSide(i);
  // w.setElement(i, wf.getValue(r));
  // tw.setElement(i, 1.0);
  // }
  //
  // for (int i = 0; i < n; i++) {
  // for (int j = 0; j < n; j++) {
  // if (i != j) {
  // tw.setElement(i, tw.getElement(i) * w.getElement(j));
  // }
  // }
  // }
  //
  // for (int i = 0; i < n; i++) {
  // d = xqCoord[i] - xICoord[i];
  // ad = Math.abs(d);
  // if (ad <= ZERO) {
  // jac = 0.0;
  // } else {
  // jac = (d / ad) / getSide(i);
  // }
  // r = ad / getSide(i);
  // dw.setElement(i, tw.getElement(i) * wf.getFirstDerivativeValue(r) * jac);
  // }
  // return (dw);
  // }
}
