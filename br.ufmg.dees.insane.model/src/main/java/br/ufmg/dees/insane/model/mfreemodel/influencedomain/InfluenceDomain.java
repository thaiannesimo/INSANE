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
 * An interface representing a mesh free's influence domain.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified September 2009
 */

public interface InfluenceDomain {

  // /**
  // * The point at which a weight function is centered.
  // */
  // private MfreeNode center;
  //
  // /**
  // * The weight function.
  // */
  // private WeightFunction wf;
  //
  // /**
  // * The geometry of this Influence Domain.
  // */
  // private Geometry geom;
  //
  // /**
  // * Returns the geometry of this Influence Domain.
  // * @return the geometry of this Influence Domain.
  // */
  // public Geometry getGeometry() {
  // return this.geom;
  // }
  //
  // /**
  // * Sets the geometry of this Influence Domain.
  // * @param idGeom the geometry of this Influence Domain to set.
  // */
  // public void setGeometry(Geometry idGeom) {
  // this.geom = idGeom;
  // }
  //
  // /**
  // * Sets the influence domain's center.
  // * @param xq the point to be set.
  // */
  // public void setCenter(MfreeNode xq) {
  // this.center = xq;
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
  // /**
  // * @param weightFunction the weight function to set.
  // */
  // public void setWeightFunction(WeightFunction weightFunction) {
  // this.wf = weightFunction;
  // }
  //
  // /**
  // * @return The weight function.
  // */
  // public WeightFunction getWeightFunction() {
  // return this.wf;
  // }

  /**
   * Sets The influence domain's label.
   * 
   * @param label The influence domain's label.
   */
  public abstract void setLabel(String label);

  /**
   * Gets The influence domain's label.
   * 
   * @return Returns the label of this influence domain.
   */
  public abstract String getLabel();

  /**
   * Sets the weight function.
   * 
   * @param wf The weight function to set.
   */
  public abstract void setWeightFunction(WeightFunction wf);

  /**
   * Gets the weight function.
   * 
   * @return The weight function.
   */
  public abstract WeightFunction getWeightFunction();

  /**
   * Returns the weight function value for node center at point x.
   * 
   * @param x The Cartesian coordinates of point x.
   * @param center The field node at which the influence domain is centered.
   * @return The weight function value.
   */
  public abstract double getPointWeight(IPoint3d x, MfreeNode center);

  /**
   * Returns the first derivative of the weight function value for node center
   * at point x.
   * 
   * @param x The Cartesian coordinate of point x.
   * @param center The field node at which the influence domain is centered.
   * @return The value of the derived weight function.
   */
  public abstract IVector getPointWeightFirstDerivative(IPoint3d x, MfreeNode center);

  /**
   * Asks whether point x is inside the influence domain of the current free
   * node (center).
   * 
   * @param x A point.
   * @param center The field node at which the influence domain is centered.
   * @return true or false.
   */
  public abstract boolean isInside(IPoint3d x, IPoint3d center);

  /**
   * Gets the shifted point = (x - center) / rho, where rho is defined by this
   * node influence domain.
   * 
   * @param x The point x.
   * @param center The field node at which the influence domain is centered.
   * @return The shifted point corresponding to this node.
   */
  public abstract IPoint3d getPointShift(IPoint3d x, MfreeNode center);

  /**
   * Gets rho.
   * 
   * @return rho.
   */
  public abstract double getRho();

  /**
   * Gets rho in x direction.
   * 
   * @return rho_x.
   */
  public abstract double getRhoX();

  /**
   * Gets rho in y direction.
   * 
   * @return rho_y.
   */
  public abstract double getRhoY();

  /**
   * Gets rho in z direction.
   * 
   * @return rho_z.
   */
  public abstract double getRhoZ();

  /**
   * Gets rho in "dir" direction.
   * 
   * @param dir dir.
   * @return rho_dir.
   */
  public abstract double getRho(int dir);
}
