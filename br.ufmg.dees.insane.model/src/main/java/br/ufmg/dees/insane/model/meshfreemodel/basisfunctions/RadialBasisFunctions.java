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

package br.ufmg.dees.insane.model.meshfreemodel.basisfunctions;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A class representing a generic radial basis function.
 * @author Lapo Gori
 * @since june 2017
 *
 */
public abstract class RadialBasisFunctions extends BasisFunctions {
  
  /**
   * The central point of this radial basis function.
   */
  private IPoint3d center;

  /**
   * Construct an empty radial basis function.
   */
  public RadialBasisFunctions() {
    super();
  }

  /**
   * Construct a generic radial basis function and set 
   * its central point.
   * @param center the center of this rbf
   */
  public RadialBasisFunctions(IPoint3d center) {
    super();
    this.center = center;
  }

  /**
   * Returns the center of this radial basis function.
   * @return the center of this radial basis function
   */
  public IPoint3d getCenter() {
    return center;
  }

  /**
   * Set the center of this radial basis function.
   * @param center the center to set
   */
  public void setCenter(IPoint3d center) {
    this.center = center;
  }
  
  /**
   * Computes the radius of this radial basis function.
   * @param point the point at which the radius is evaluated
   * @return the radius
   */
  protected double computeRadius(IPoint3d point) {
    
    double x = point.getX();
    double y = point.getY();
    double z = point.getZ();
    
    double xc = this.center.getX();
    double yc = this.center.getY();
    double zc = this.center.getZ();
 
    return Math.sqrt(Math.pow((x - xc), 2.0) + Math.pow((y - yc), 2.0) + Math.pow((z - zc), 2.0));
  }

}
