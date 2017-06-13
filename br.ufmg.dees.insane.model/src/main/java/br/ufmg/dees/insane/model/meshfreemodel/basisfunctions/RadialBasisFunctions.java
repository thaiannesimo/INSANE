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

import java.util.ArrayList;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.radialfunction.RadialFunction;

/**
 * A class representing a generic radial basis function.
 * @author Lapo Gori
 * @since june 2017
 *
 */
public abstract class RadialBasisFunctions extends BasisFunctions {
  
  /**
   * The radial function used to compose this base.
   */
  private RadialFunction rf;
  
  /**
   * The central points of this radial basis function.
   */
  private ArrayList<IPoint3d> centers = new ArrayList<>();

  /**
   * Returns the radial function of this basis.
   * @return the radial function of this basis
   */
  public RadialFunction getRf() {
    return rf;
  }

  /**
   * Set the radial function of this basis
   * @param rf the radial function to set
   */
  public void setRf(RadialFunction rf) {
    this.rf = rf;
  }

  /**
   * Returns the list of centers for this radial basis function.
   * @return the centers for this radial basis function
   */
  public ArrayList<IPoint3d> getCenters() {
    return centers;
  }

  /**
   * Set the list of centers for this radial basis function.
   * @param centers the the list of centers for this radial basis function to set
   */
  public void setCenters(ArrayList<IPoint3d> centers) {
    this.centers = centers;
  }
  
  

}
