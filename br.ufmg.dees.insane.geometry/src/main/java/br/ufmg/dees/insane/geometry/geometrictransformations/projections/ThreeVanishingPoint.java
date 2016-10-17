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

package br.ufmg.dees.insane.geometry.geometrictransformations.projections;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.Serializable;

/**
 * This class represents a vanish point projection.
 * 
 * @author Ferraz, Rafaela & Penna, Samuel
 * @version 1.0
 */
public class ThreeVanishingPoint extends Perspective implements Serializable {

  /**
   * 
   */
  private static final long serialVersionUID = 1L;

  private double fx;
  private double fy;
  private double fz;

  /**
   * The Constructor method for this class.
   */
  public ThreeVanishingPoint() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param fx The fx factor.
   * @param fy The fy factor.
   * @param fz The fz factor.
   */
  public ThreeVanishingPoint(double fx, double fy, double fz) {
    this.fx = fx;
    this.fy = fy;
    this.fz = fz;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getMatrix() {
    IMatrix t = new IMatrix(4, 4);
    t.setElement(0, 0, 1.0);
    t.setElement(0, 3, -1.0 / fx);
    t.setElement(1, 1, 1.0);
    t.setElement(1, 3, -1.0 / fy);
    t.setElement(2, 2, 1.0);
    t.setElement(2, 3, -1.0 / fz);
    t.setElement(3, 3, 1.0);
    return t;
  }

  /**
   * The method return the getFx.
   * 
   * @return the fx
   */
  public double getFx() {
    return fx;
  }

  /**
   * The method sets the double.
   * 
   * @param fx the fx to set
   */
  public void setFx(double fx) {
    this.fx = fx;
  }

  /**
   * The method return the getFy.
   * 
   * @return the fy
   */
  public double getFy() {
    return fy;
  }

  /**
   * The method sets the double.
   * 
   * @param fy the fy to set
   */
  public void setFy(double fy) {
    this.fy = fy;
  }

  /**
   * The method return the getFz.
   * 
   * @return the fz
   */
  public double getFz() {
    return fz;
  }

  /**
   * The method sets the double.
   * 
   * @param fz the fz to set
   */
  public void setFz(double fz) {
    this.fz = fz;
  }

} // end of this class
