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

package br.ufmg.dees.insane.model.meshfreemodel.influencedomain;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A class represening a radial influence domain.
 * @author Lapo Gori
 * @since august 2017
 */
public class Radial extends InfluenceDomain {
 
  /**
   * The radius of this radial influence domain.
   */
  private double radius;
  
  /**
   * The ratio between the length at which the weight function is 
   * zero and the radius. If smoothingLengthFactor > 0, the weight 
   * function is positive at the influence domain boundary.
   */
  private double smoothingLengthFactor;
  
  /**
   * Empty constructor.
   */
  public Radial() {
  }

  @Override
  public double evaluateWeigthFunction(IPoint3d point, IPoint3d centre) {
    double r = (point.distance(centre)) / this.computeSmoothingLength();
    return this.getWeightFunction().getValue(r);
  }

  @Override
  public double evaluateWeightFunctionDerivative(IPoint3d point, IPoint3d centre) {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public boolean isInside(IPoint3d point, IPoint3d centre) {
    double distance = point.distance(centre);
    if (distance < this.radius) {
      return true;
    }
    return false;
  }

  /**
   * Compute the smoothing length, i.e., the length at which the 
   * weight function is zero.
   * @return the length at which the smoothing function is zero
   */
  public double computeSmoothingLength() {
    return this.radius * this.smoothingLengthFactor;
  }
  
  /**
   * Returns the radius of this radial influence domain.
   * @return the radius
   */
  public double getRadius() {
    return radius;
  }

  /**
   * Set the radius of this influence domain.
   * @param radius the radius to set
   */
  public void setRadius(double radius) {
    this.radius = radius;
  }

  /**
   * Returns the smoothing length factor.
   * @return the smoothing length Factor
   */
  public double getSmoothingLengthFactor() {
    return smoothingLengthFactor;
  }

  /**
   * Set the the smoothing length factor.
   * @param smoothingLengthFactor the smoothing length factor to set
   */
  public void setSmoothingLengthFactor(double smoothingLengthFactor) {
    this.smoothingLengthFactor = smoothingLengthFactor;
  }

}
