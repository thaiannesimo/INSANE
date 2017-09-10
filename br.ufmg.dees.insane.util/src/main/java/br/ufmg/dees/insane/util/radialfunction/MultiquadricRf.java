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

/**
 * A class representing a multiquadric radial function expressed by 
 * (see, Hardy, R.L., 1990, Theory and applications of the multiquadric-biharmonic 
 * method 20 years of discovery 1968–1988)
 * 
 * R = (r² + C²)^q
 * 
 * with the shape parameters C (sharpness) and q (exponent).
 * 
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class MultiquadricRf extends RadialFunction {

  /**
   * The parameter defining the sharpness of the 
   * radial function.
   */
  private double sharpness;
  
  /**
   * The exponent appearing in the expression of the 
   * radial function.
   */
  private double exp;
  
  /**
   * Construct and empty multiquadric radial function
   */
  public MultiquadricRf() {
  }

  /**
   * Construct a multiquadric radial function and set its 
   * sharpness factor and exponent.
   * @param sharpness the sharpness factor
   * @param exp the exponent
   */
  public MultiquadricRf(double sharpness, double exp) {
    super();
    this.sharpness = sharpness;
    this.exp = exp;
  }

  @Override
  public double getRadialFunction(IPoint3d point, IPoint3d center) { 
    double radius = this.computeRadius(point, center);    
    return Math.pow((Math.pow(radius, 2.0) + Math.pow(this.sharpness, 2.0)), this.exp);
  }

  @Override
  public double getDerivedRadialFunction(IPoint3d point, IPoint3d center) {
    double radius = this.computeRadius(point, center);
    return 2.0 * radius * this.getExp() * Math.pow((Math.pow(radius, 2.0) + Math.pow(this.sharpness, 2.0)), this.getExp() - 1.0);
//    return 2.0 * this.getExp() * (Math.pow(radius, 2.0) + Math.pow(this.sharpness, 2.0));
  }

  /**
   * Returns the parameter defining the sharpness of this 
   * radial function.
   * @return the parameter defining the sharpness of this radial function
   */
  public double getSharpness() {
    return sharpness;
  }

  /** Set the parameter defining the sharpness of this 
   * radial function.
   * @param sharpness the sharpness parameter to set
   */
  public void setSharpness(double sharpness) {
    this.sharpness = sharpness;
  }

  /**
   * Returns the exponent of this radial function.
   * @return the exponent of this radial function
   */
  public double getExp() {
    return exp;
  }

  /**
   * Set the exponent of this radial function.
   * @param exp the exponent to set
   */
  public void setExp(double exp) {
    this.exp = exp;
  }

}
