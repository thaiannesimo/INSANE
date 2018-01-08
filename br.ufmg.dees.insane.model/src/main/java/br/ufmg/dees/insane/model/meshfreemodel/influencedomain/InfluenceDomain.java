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
import br.ufmg.dees.insane.util.weightfunction.WeightFunction;

/**
 * A class representing an influence domain for a meshfree node.
 * @author Lapo Gori
 * @since august 2017
 */
public abstract class InfluenceDomain {

  /**
   * The label of this influence domain.
   */
  private String label;
  
  /**
   * The weight function associated to this influence domain.
   */
  private WeightFunction weightFunction;
  
  /**
   * Returns the value of the weight function associated to the informed centre 
   * at the informed point.
   * @param point a point
   * @param centre the centre of the influence domain
   * @return the value of the weigth function
   */
  public abstract double evaluateWeigthFunction(IPoint3d point, IPoint3d centre);
  
  /**
   * Returns the value of the first derivative of the weight function 
   * associated to the informed centre at the informed point.
   * @param point a point 
   * @param centre the centre of the influence domain
   * @return a vector containing the weight function derivatives
   */
  public abstract double evaluateWeightFunctionDerivative(IPoint3d point, IPoint3d centre);
  
  /**
   * Return true is the informed point is inside this influence 
   * domain centered at the informed centre.
   * @param point a point
   * @param centre the centre of the influence domain
   * @return true if the point is inside, false otherwise
   */
  public abstract boolean isInside(IPoint3d point, IPoint3d centre);
  
  /**
   * Returns the label.
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * Set the label.
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns the weight function.
   * @return the weight function
   */
  public WeightFunction getWeightFunction() {
    return weightFunction;
  }

  /**
   * Set the weight function.
   * @param weightFunction the weight function to set
   */
  public void setWeightFunction(WeightFunction weightFunction) {
    this.weightFunction = weightFunction;
  }
  
  public static InfluenceDomain createInstance(String st) {
    if (st.equals(Radial.class.getSimpleName())) {
      return new Radial();
    }
    return null;
  }
}
