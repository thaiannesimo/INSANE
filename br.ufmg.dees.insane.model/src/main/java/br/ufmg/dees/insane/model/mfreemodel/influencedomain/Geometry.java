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

import br.ufmg.dees.insane.util.weightfunction.WeightFunction;

/**
 * A class representing an Influence Domain's geometry.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since September 2009, last modified September 2009
 *
 */

public abstract class Geometry {

  /**
   * The influence domain's dimension.
   */
  private int domain = 1;

  /**
   * Returns the influence domain's dimension.
   * 
   * @return the influence domain's dimension.
   */
  public int getDomain() {
    return this.domain;
  }

  /**
   * Sets the influence domain's dimension.
   * 
   * @param d The influence domain's dimension.
   */
  public void setDomain(int d) {
    this.domain = d;
  }

  // /**
  // * The point at which a weight function is centered.
  // */
  // private MfreeNode center;
  //
  /**
   * The weight function.
   */
  private WeightFunction wf;

  // /**
  // * Sets the influence domain's center.
  // * @param center the point to be set.
  // */
  // public void setCenter(MfreeNode center) {
  // this.center = center;
  // }
  //
  // /**
  // * Gets the influence domain's center.
  // * @return center the influence domain's center.
  // */
  // public MfreeNode getCenter() {
  // return this.center;
  // }
  //
  /** {@inheritDoc} */
  public void setWeightFunction(WeightFunction weightFunction) {
    this.wf = weightFunction;
  }

  /** {@inheritDoc} */
  public WeightFunction getWeightFunction() {
    return this.wf;
  }

  // /** The scaling parameter of this weight function. */
  // private double alpha = 2.0;

  /**
   * Gets alpha, the scaling parameter.
   * 
   * @return alpha the scaling parameter.
   */

  public double getAlpha() {
    return this.wf.getAlpha();
  }

  // /**
  // * Gets alpha, the scaling parameter.
  // * @return alpha the scaling parameter.
  // */
  //
  // public void setAlpha(double alpha) {
  // this.alpha = alpha;
  // }

  //
  // /**
  // * Asks whether point xq is inside the influence domain of
  // * the current free node.
  // * @param center The center of this geometric object.
  // * @param xq A point.
  // * @return true or false.
  // */
  // public abstract boolean isInside(IPoint3d center, IPoint3d xq);

}
