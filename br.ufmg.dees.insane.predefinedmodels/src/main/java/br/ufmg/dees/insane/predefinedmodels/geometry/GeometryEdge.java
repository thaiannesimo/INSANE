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

package br.ufmg.dees.insane.predefinedmodels.geometry;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**  */
public abstract class GeometryEdge extends Geometry {

  private GeometryCorner pi;
  private GeometryCorner pf;

  public static final String ETA = "ETA";
  
  
  public GeometryEdge() {
    
  }

  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------

  /** @return The initial GeometryCorner. */
  public GeometryCorner getPi() {
    return pi;
  }

  /** @return The final GeometryCorner. */
  public GeometryCorner getPf() {
    return pf;
  }

  /** @param pi The initial GeometryCorner. */
  public void setPi(GeometryCorner pi) {
    this.pi = pi;
  }

  /** @param pf The final GeometryCorner. */
  public void setPf(GeometryCorner pf) {
    this.pf = pf;
  }

  /**
   * @param eta The natural coordinate eta (0 <= eta <= 1. ).
   * @return The x Cartesian coordinate.
   */
  public abstract double getXCoordAt(double eta);

  /**
   * @param eta The natural coordinate eta (0 <= eta <= 1. ).
   * @return The y Cartesian coordinate.
   */
  public abstract double getYCoordAt(double eta);

  /**
   * @param eta The natural coordinate eta (0 <= eta <= 1. ).
   * @return The z Cartesian coordinate.
   */
  public abstract double getZCoordAt(double eta);

  /**
   * @param p A Point.
   * @return The eta natural coordinate (0 <= eta <= 1. ).
   */
  public abstract double getPointLocation(IPoint3d p);

  /** @return The length. */
  public abstract double getPerimeterPart();

  


  
  
  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------

}
