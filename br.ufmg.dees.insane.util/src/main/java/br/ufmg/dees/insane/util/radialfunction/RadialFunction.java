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
 * A class representing a radial function.
 * 
 * @author Lapo Gori
 * @since june 2017
 *
 */
public abstract class RadialFunction {

  /**
   * Returns the value of this radial function for the informed 
   * radius.
   * @param radius the radius 
   * @return the value of the radial function
   */
  public abstract double getRadialFunction(double radius);

  /**
   * Returns the first derivative of the radial function with respect 
   * to the radius.
   * @param radius the radius for which the function must be evaluated
   * @return the values of the derivatives of this radial function
   */
  public abstract double getDerivedRadialFunction(double radius);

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
    if (st.equals(ExponentialRf.class.getSimpleName())) {
      return new ExponentialRf();
    }
    if (st.equals(Wendland2d3dC0.class.getSimpleName())) {
      return new Wendland2d3dC0();
    }
    if (st.equals(Wendland2d3dC2.class.getSimpleName())) {
      return new Wendland2d3dC2();
    }
    if (st.equals(TrigonometricRf.class.getSimpleName())) {
      return new TrigonometricRf();
    }
    return null;

  }

}
