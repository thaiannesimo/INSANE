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

import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.weightfunction.WeightFunction;

/**
 * A class representing an Influence Domain's tensorial-type geometry.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since September 2009, last modified October 2009
 */

public abstract class Tensorial extends Geometry implements InfluenceDomain {

  // private static final double ZERO = 1.0e-15;

  /**
   * The tensorial-type influence domain's half length sides.
   */
  private IVector side;

  /**
   * The tensorial-type label.
   */
  private String label;

  /**
   * Default tensorial-type constructor.
   */
  public Tensorial() {
    // System.out.println("Tensorial constructor");
    side = new IVector(3);
    setDomain(3);
  }

  /** {@inheritDoc} */
  public void setLabel(String label) {
    this.label = label;
  }

  /** {@inheritDoc} */
  public String getLabel() {
    return this.label;
  }

  // /**
  // * Gets the influence domain sides.
  // * @param i the index.
  // * @return the half length of the i-th side of the geometry of this
  // influence domain.
  // */
  // public abstract double getSide(int i);
  //
  // /**
  // * Sets the i-th side's half length of this influence domain.
  // * @param i The index.
  // * @param length The half length of the i-th side of this influence domain.
  // */
  // public abstract void setSide(int i, double length);
  //
  // /**
  // * Gets the influence domain side along x-axis.
  // * @return the half length of the side X of the geometry of this influence
  // domain.
  // */
  // public abstract double getSideX();
  //
  // /**
  // * Sets the half length of the x-axis of this influence domain.
  // * @param sideX The half length of side X of this influence domain.
  // */
  // public abstract void setSideX(double sideX);
  //
  // /**
  // * Gets the influence domain side along y-axis.
  // * @return the half length of the side Y of the geometry of this influence
  // domain.
  // */
  // public abstract double getSideY();
  //
  // /**
  // * Sets the length of the y-axis of this influence domain.
  // * @param sideY The half length of side y of this influence domain.
  // */
  // public abstract void setSideY(double sideY);
  //
  // /**
  // * Gets the influence domain side along Z-axis.
  // * @return the half length of the side Z of the geometry of this influence
  // domain.
  // */
  // public abstract double getSideZ();
  //
  // /**
  // * Sets the length of the z-axis of this influence domain.
  // * @param sideZ The half length of side z of this influence domain.
  // */
  // public abstract void setSideZ(double sideZ);

  /**
   * Gets the influence domain sides.
   * 
   * @param i the index.
   * @return the half length of the i-th side of the geometry of this influence
   *         domain.
   */
  public double getSide(int i) {
    return this.side.getElement(i);
  }

  /**
   * Sets the i-th side's half length of this influence domain.
   * 
   * @param i The index.
   * @param length The half length of the i-th side of this influence domain.
   */
  public void setSide(int i, double length) {
    this.side.setElement(i, length);
  }

  /**
   * Gets the influence domain side along x-axis.
   * 
   * @return the half length of the side X of the geometry of this influence
   *         domain.
   */
  public double getSideX() {
    return this.side.getElement(0);
  }

  /**
   * Sets the half length of the x-axis of this influence domain.
   * 
   * @param sideX The half length of side X of this influence domain.
   */
  public void setSideX(double sideX) {
    side.setElement(0, sideX);
  }

  /**
   * Gets the influence domain side along y-axis.
   * 
   * @return the half length of the side Y of the geometry of this influence
   *         domain.
   */
  public double getSideY() {
    return this.side.getElement(1);
  }

  /**
   * Sets the length of the y-axis of this influence domain.
   * 
   * @param sideY The half length of side y of this influence domain.
   */
  public void setSideY(double sideY) {
    side.setElement(1, sideY);
  }

  /**
   * Gets the influence domain side along Z-axis.
   * 
   * @return the half length of the side Z of the geometry of this influence
   *         domain.
   */
  public double getSideZ() {
    return this.side.getElement(2);
  }

  /**
   * Sets the length of the z-axis of this influence domain.
   * 
   * @param sideZ The half length of side z of this influence domain.
   */
  public void setSideZ(double sideZ) {
    this.side.setElement(2, sideZ);
  }

  /** {@inheritDoc} */
  public double getRho(int i) {
    return this.getSide(i) * getAlpha();
  }

  /** {@inheritDoc} */
  public double getRhoX() {
    return this.getSide(0) * getAlpha();
  }

  /** {@inheritDoc} */
  public double getRhoY() {
    return this.getSide(1) * getAlpha();
  }

  /** {@inheritDoc} */
  public double getRhoZ() {
    return this.getSide(2) * getAlpha();
  }

  /** {@inheritDoc} */
  public boolean isInside(IPoint3d x, IPoint3d center) {
    double[] c = center.getCoords();
    double[] b = x.getCoords();
    boolean inside = true;

    // TODO Which criteria should be used? Border cases
    // loops over each side
    for (int i = 0; i < getDomain(); i++) {
      // inside = inside && ((getSide(i) - Math.abs(b[i] - c[i])) >= 1.0e-16);
      inside = (inside && (Math.abs(b[i] - c[i]) <= getSide(i)));
    }
    return inside;
  }

  /** {@inheritDoc} */
  public double getPointWeight(IPoint3d x, MfreeNode center) {
    double r;
    double w = 1.0;
    WeightFunction wf = center.getInfluenceDomain().getWeightFunction();
    double[] b = x.getCoords();
    double[] c = center.getCoords();

    for (int i = 0; i < getDomain(); i++) {
      if (getSide(i) > 0) {
        // r = Math.abs(b[i] - c[i]) / getSide(i);
        r = Math.abs(b[i] - c[i]) / getRho(i);
        w *= wf.getValue(r);
      } else {
        w = 0;
      }
    }
    return (w);
  }

  /** {@inheritDoc} */
  public IVector getPointWeightFirstDerivative(IPoint3d x, MfreeNode center) {
    double d;
    double ad;
    double jac;
    double r;
    WeightFunction wf = center.getInfluenceDomain().getWeightFunction();
    int n = getDomain();
    IVector w = new IVector(n);
    IVector tw = new IVector(n);
    IVector dw = new IVector(n);
    double[] b = x.getCoords();
    double[] c = center.getCoords();

    for (int i = 0; i < n; i++) {
      // r = Math.abs(b[i] - c[i]) / getSide(i);
      r = Math.abs(b[i] - c[i]) / getRho(i);
      w.setElement(i, wf.getValue(r));
      tw.setElement(i, 1.0);
    }

    for (int i = 0; i < n; i++) {
      for (int j = 0; j < n; j++) {
        if (i != j) {
          tw.setElement(i, tw.getElement(i) * w.getElement(j));
        }
      }
    }

    for (int i = 0; i < n; i++) {
      d = b[i] - c[i];
      ad = Math.abs(d);
      // if (ad <= ZERO) {
      if (ad == 0.0) {
        jac = 0.0;
      } else {
        // jac = (d / ad) / getSide(i);
        jac = (d / ad) / getRho(i);
      }
      // r = ad / getSide(i);
      r = ad / getRho(i);
      dw.setElement(i, tw.getElement(i) * wf.getFirstDerivativeValue(r) * jac);
    }
    return (dw);
  }

  /** {@inheritDoc} */
  public IPoint3d getPointShift(IPoint3d x, MfreeNode center) {
    double[] b = x.getCoords();
    double[] c = center.getCoords();
    double[] s = { 0, 0, 0 };
    for (int i = 0; i < getDomain(); i++) {
      // s.setElement(i, (b[i] - c[i]) / getSide(i));
      // s[i] = (b[i] - c[i]) / getSide(i);
      s[i] = (b[i] - c[i]) / getRho(i);
    }
    return new IPoint3d(s);
  }

  /** {@inheritDoc} */
  public double getRho() {
    double sum = 0.0;
    for (int i = 0; i < getDomain(); i++) {
      sum += getSide(i);
    }
    return (sum / getDomain());
  }
}
