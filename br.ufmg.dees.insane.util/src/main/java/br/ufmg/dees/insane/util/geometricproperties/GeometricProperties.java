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

package br.ufmg.dees.insane.util.geometricproperties;

/**
 * A interface representing GeometricProperties.
 * 
 * @author Marcos Fonseca, Roque Pitangueira, Jamile Fuina
 * @since 22/11/2006
 */
public interface GeometricProperties {

  /**
   * Returns the area of this Degeneration.
   * 
   * @return the area of this Degeneration.
   */
  public double getArea();

  /**
   * Returns the inertia y of this Degeneration.
   * 
   * @return the inertia y of this Degeneration.
   */
  public double getInertiaY();

  /**
   * Returns the inertia z of this Degeneration.
   * 
   * @return the inertia z of this Degeneration.
   */
  public double getInertiaZ();

  /**
   * Returns the inertia x of this Degeneration.
   * 
   * @return the inertia x of this Degeneration.
   */
  public double getInertiaX();

  /**
   * Returns the thickness of this Degeneration.
   * 
   * @return the thickness of this Degeneration.
   */
  public double getThickness();

  /**
   * Returns the form factor related to displament in y direction of this
   * Degeneration.
   * 
   * @return the form factor related to displament in y direction of this
   *         Degeneration.
   */
  public double getFormFactorY();

  /**
   * Returns the form factor related to displament in z direction of this
   * Degeneration.
   * 
   * @return the form factor related to displament in z direction of this
   *         Degeneration.
   */
  public double getFormFactorZ();

}
