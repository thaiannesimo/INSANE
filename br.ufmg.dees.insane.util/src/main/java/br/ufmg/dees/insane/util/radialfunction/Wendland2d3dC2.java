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
 * The class {@link Wendland2d3dC2} represents a Wendland's function 
 * for two- and three-dimensional domains, of class C2.
 * @author Lapo Gori
 * @since january 2018
 *
 */
public class Wendland2d3dC2 extends UnitaryRadius {

  @Override
  public double getRadialFunction(double radius) {
    //The scaled radius
    double scaledRadius = radius / this.getSupportSize();
    
    if (scaledRadius <= 1) {
      return Math.pow(1.0 - scaledRadius, 4.0) * (4.0 * scaledRadius + 1.0);
    } else {
      return 0;
    }
  }

  @Override
  public double getDerivedRadialFunction(double radius) {
    //The scaled radius
    double scaledRadius = radius / this.getSupportSize();
    
    if (scaledRadius <= 1) {
      return (-4.0 * Math.pow(1.0 - scaledRadius, 3.0) * (4.0 * scaledRadius + 1.0) 
          + 4.0 * Math.pow(1.0 - scaledRadius, 4.0)) / this.getSupportSize();
    } else {
      return 0;
    }
  }

}
