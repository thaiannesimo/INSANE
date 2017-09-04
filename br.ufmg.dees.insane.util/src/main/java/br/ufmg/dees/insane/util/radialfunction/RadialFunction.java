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

package br.ufmg.dees.insane.util.radialfunction;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a radial function.
 * 
 * @author Lapo Gori
 * @since june 2017
 *
 */
public abstract class RadialFunction {

  /**
   * Returns the value of this radial function at the 
   * informed point and center.
   * @param point the point at which the radial function is evaluated
   * @param center the center of this radial function
   * @return the value of the radial function
   */
  public abstract double getRadialFunction(IPoint3d point, IPoint3d center);
  
  /**
   * Returns the first derivative of the radial function with respect 
   * to the radius, at the informed point and center.
   * 
   * @param point the point at which the radial function is evaluated
   * @param center the center of this radial function
   * @return the values of the derivatives of this radial function
   */
  public abstract double getDerivedRadialFunction(IPoint3d point, IPoint3d center);
  
  /**
   * Computes the radius of this radial function.
   * @param point the point at which the radius is evaluated
   * @param center the center of this radial function
   * @return the radius
   */
  protected double computeRadius(IPoint3d point, IPoint3d center) {
    
    double x = point.getX();
    double y = point.getY();
    double z = point.getZ();
    
    double xc = center.getX();
    double yc = center.getY();
    double zc = center.getZ();
 
    return Math.sqrt(Math.pow((x - xc), 2.0) + Math.pow((y - yc), 2.0) + Math.pow((z - zc), 2.0));
  }
  
  /**
   * Returns an instance of the class RadialFunction according to the informed 
   * string.
   * @param st a string defining the class to be instanciated
   * @return an instance of the class RadialFunction
   */
  public static RadialFunction createInstance(String st) {
	  
	  if (st.equals(MultiquadricRf.class.getSimpleName())) {
		  return new MultiquadricRf();
	  }
	  return null;
	  
  }

}
