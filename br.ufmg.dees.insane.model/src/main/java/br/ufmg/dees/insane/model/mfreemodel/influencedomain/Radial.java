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
 * A class representing an Influence Domain geometry.
 * 
 * @author Ramon Silva, Roque Pitangueira
 * @since September 2009, last modified October 2009
 * 
 */

public abstract class Radial extends Geometry implements InfluenceDomain {

  // private static final double ZERO = 1.0e-15;

  /**
   * The radial-type label.
   */
  private String label;

  /**
   * The radial influence domain's sides length.
   */
  private double radius;

  /**
   * Gets the influence domain radius.
   * 
   * @return the radius of this influence domain.
   */
  public double getRadius() {
    return radius;
  }

  /**
   * Sets the radius of this influence domain.
   * 
   * @param r The radius of this influence domain.
   */
  public void setRadius(double r) {
    this.radius = r;
  }

  /** {@inheritDoc} */
  public void setLabel(String label) {
    this.label = label;
  }

  /** {@inheritDoc} */
  public String getLabel() {
    return this.label;
  }

  /** {@inheritDoc} */
  public double getPointWeight(IPoint3d x, MfreeNode center) {
    // double radius = getRadius();
    // double[] b = x.getCoords();
    // double[] c = center.getCoords();
    // double r = x.distance(center) / getRadius();

    // double alpha =
    // center.getInfluenceDomain().getWeightFunction().getAlpha();
    // double r = Math.sqrt(Math.pow(x.getX() - center.getX(), 2) +
    // Math.pow(x.getY() - center.getY(), 2)) / (getRadius() * alpha);
    double r = Math.sqrt(Math.pow(x.getX() - center.getX(), 2) + Math.pow(x.getY() - center.getY(), 2)) / getRho();
    // for (int i = 0; i < getDomain(); i++) {
    // r += (b[i] - c[i]) * (b[i] - c[i]);
    // }

    // return
    // center.getInfluenceDomain().getWeightFunction().getValue(Math.sqrt(r)
    // / radius);
    return center.getInfluenceDomain().getWeightFunction().getValue(r);
  }

  /** {@inheritDoc} */
  public IVector getPointWeightFirstDerivative(IPoint3d x, MfreeNode center) {
    double[] b = x.getCoords();
    double[] c = center.getCoords();
    int n = getDomain();
    double d;
    double jac;

    WeightFunction wf = center.getInfluenceDomain().getWeightFunction();
    // double alpha = wf.getAlpha();
    // double r = x.distance(center) / getRadius();
    double r = Math.sqrt(Math.pow(x.getX() - center.getX(), 2) + Math.pow(x.getY() - center.getY(), 2)) / getRho();
    // double r = Math.sqrt(Math.pow(x.getX() - center.getX(), 2) +
    // Math.pow(x.getY() - center.getY(), 2)) / (getRadius() * alpha);
    // double r = Math.sqrt(Math.pow(x.getX() - center.getX(), 2) +
    // Math.pow(x.getY() - center.getY(), 2));
    double dwdr = wf.getFirstDerivativeValue(r);
    IVector dw = new IVector(n);

    for (int i = 0; i < n; i++) {
      d = b[i] - c[i];
      // if (r <= ZERO) {
      if (r == 0.0) {
        jac = 0.0;
      } else {
        // jac = d / (r * Math.pow(getRadius() * alpha, 2) );
        jac = d / (r * Math.pow(getRho(), 2));
      }
      dw.setElement(i, jac * dwdr);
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
      // s[i] = (b[i] - c[i]) / getRadius();
      s[i] = (b[i] - c[i]) / getRho();
    }
    return new IPoint3d(s);
  }

  /** {@inheritDoc} */
  public double getRho() {
    return getRadius() * this.getAlpha();
  }

  /** {@inheritDoc} */
  public double getRho(int i) {
    return this.getRadius() * this.getAlpha();
  }

  /** {@inheritDoc} */
  public double getRhoX() {
    return this.getRadius() * this.getAlpha();
  }

  /** {@inheritDoc} */
  public double getRhoY() {
    return this.getRadius() * this.getAlpha();
  }

  /** {@inheritDoc} */
  public double getRhoZ() {
    return this.getRadius() * this.getAlpha();
  }
}
