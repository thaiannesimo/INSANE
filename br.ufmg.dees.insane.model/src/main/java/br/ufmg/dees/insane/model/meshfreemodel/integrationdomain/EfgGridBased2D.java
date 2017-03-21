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

package br.ufmg.dees.insane.model.meshfreemodel.integrationdomain;

/**
 * A class representing a regular grid-based integration domains 
 * strategy for two-dimensional EFG models.
 * 
 * @author Lapo Gori
 * @since march 2017
 *
 */
public class EfgGridBased2D extends IntegrationDomainStrategy {

  /**
   * The spacing of the grid in the x direction.
   */
  private double xspacing;
  
  /**
   * The spacing of the grid in the y direction.
   */
  private double yspacing;
  
  /**
   * Construct a grid based integration domains strategy for 
   * two-dimensional EFG models.
   * 
   */
  public EfgGridBased2D() {
    super();
  }
  
  /**
   * Construct a grid based integration domains strategy for 
   * two-dimensional EFG models, and set the grid spacing.
   * 
   * @param xsp the grid spacing in the x direction
   * @param ysp the grid spacing in the y direction
   */
  public EfgGridBased2D(double xsp, double ysp) {
    super();
    this.xspacing = xsp;
    this.yspacing = xsp;
  }

  /**
   * Returns the x spacing of the grid.
   * @return the x spacing of the grid
   */
  public double getxSpacing() {
    return xspacing;
  }

  /**
   * Set the x spacing of the grid.
   * @param xsp the spacing to set
   */
  public void setxSpacing(double xsp) {
    this.xspacing = xsp;
  }

  /**
   * Returns the y spacing of the grid.
   * @return the y spacing of the grid
   */
  public double getySpacing() {
    return yspacing;
  }

  /**
   * Set the y spacing of the grid.
   * @param ysp the spacing to set
   */
  public void setySpacing(double ysp) {
    this.yspacing = ysp;
  }

  @Override
  public void generateIntegrationDomains() {
    // TODO Auto-generated method stub
    
    //Evaluating the extensions of the domain
    

  }

}
