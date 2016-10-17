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
 * The class represents the parallel projections axonometrics. of a geometric
 * form in a plane
 * 
 * @author Ferraz, Rafaela & Penna, Samuel
 * @version 1.0
 */
public class Axonometric extends Orthographics implements Serializable {

  private static final long serialVersionUID = 1L;
  private double angle1;
  private double angle2;

  /**
   * The constructor.
   * 
   * @param angle1 The first angle
   * @param angle2 The second angle
   * 
   */
  public Axonometric(double angle1, double angle2) {
    this.angle1 = angle1;
    this.angle2 = angle2;
  }

  /**
   * @return t the matrix of a axonometric projection
   */
  @Override
  public IMatrix getMatrix() {
    IMatrix t = new IMatrix(4, 4);
    t.setElement(0, 0, Math.cos(Math.toRadians(angle1)));
    t.setElement(0, 1, Math.sin(Math.toRadians(angle1)) * Math.sin(Math.toRadians(angle2)));
    t.setElement(1, 1, Math.cos(Math.toRadians(angle2)));
    t.setElement(2, 0, Math.sin(Math.toRadians(angle1)));
    t.setElement(2, 2, 1.0);
    t.setElement(2, 1, -Math.cos(Math.toRadians(angle1)) * Math.sin(Math.toRadians(angle2)));
    t.setElement(3, 3, 1.0);

    return t;
  }

  /**
   * The method return the getAngle1.
   * 
   * @return the angle1
   */
  public double getAngle1() {
    return angle1;
  }

  /**
   * The method sets the double.
   * 
   * @param angle1 the angle1 to set
   */
  public void setAngle1(double angle1) {
    this.angle1 = angle1;
  }

  /**
   * The method return the getAngle2.
   * 
   * @return the angle2
   */
  public double getAngle2() {
    return angle2;
  }

  /**
   * The method sets the double.
   * 
   * @param angle2 the angle2 to set
   */
  public void setAngle2(double angle2) {
    this.angle2 = angle2;
  }

} // end of this class
