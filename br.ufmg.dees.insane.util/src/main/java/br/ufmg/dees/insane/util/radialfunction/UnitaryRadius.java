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
 * The class {@link UnitaryRadius} is the superclass for a set of 
 * radial functions that consider a unitary radius in their expressions. 
 * With respect to the other classes for radial functions, it possesses 
 * an attribute of type {@link Double} representing the support size 
 * of the function. 
 * @author Lapo Gori
 * @since january 2018
 *
 */
public abstract class UnitaryRadius extends RadialFunction {

  /**
   * The support size of this unitary radial function.
   */
  private double supportSize = 1.0;

  /**
   * Returns the support size of this unitary radial function.
   * @return a {@link Double} value
   */
  public double getSupportSize() {
    return supportSize;
  }

  /**
   * Set the support size of this unitary radial function.
   * @param supportSize a {@link Double} value
   */
  public void setSupportSize(double supportSize) {
    this.supportSize = supportSize;
  }
  
  

}
