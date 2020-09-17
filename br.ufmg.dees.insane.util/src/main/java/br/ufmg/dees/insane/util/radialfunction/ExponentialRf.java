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

/**
 * A class representing an exponential radial function, expressed by 
 * R = exp(-c r^2)
 * where c is a shape parameter.
 * 
 * @author Lapo Gori
 * @since october 2017
 */
public class ExponentialRf extends RadialFunction {

  private double cParameter;
  
  /**
   * Default constructor.
   */
  public ExponentialRf() {
  }

  /**
   * Construct the radial function and set its shape parameters.
   * @param cParameter the shape parameter
   */
  public ExponentialRf(double cParameter) {
    super();
    this.cParameter = cParameter;
  }



  @Override
  public double getRadialFunction(double radius) {
    return Math.exp(- this.cParameter * Math.pow(radius, 2.0));
  }

  @Override
  public double getDerivedRadialFunction(double radius) {
    return -2.0 * this.cParameter * radius * Math.exp(- this.cParameter * Math.pow(radius, 2.0));
  }

  /**
   * Returns the shape parameter.
   * @return the shape parameter
   */
  public double getcParameter() {
    return cParameter;
  }

  /**
   * Set the shape parameter.
   * @param cParameter the shape parameter to set
   */
  public void setcParameter(double cParameter) {
    this.cParameter = cParameter;
  }

}
