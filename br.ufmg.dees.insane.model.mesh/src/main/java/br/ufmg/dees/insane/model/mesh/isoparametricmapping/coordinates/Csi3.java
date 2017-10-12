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

package br.ufmg.dees.insane.model.mesh.isoparametricmapping.coordinates;

/**
 * A class to represent a point in the local coordinate system for triangles.
 * 
 * @author Gabriel Neves Alves Ferreira, Gabriel de Oliveira Ribeiro, Roque Luiz da Silva Pitangueira.
 * @since March, 2014.
 */
public class Csi3 {

  private double csi1 = 0.0;
  private double csi2 = 0.0;
  private double csi3 = 0.0;
  private int id = 0;

  /**
   * Returns csi1.
   * @return csi1
   */
  public double getCsi1() {
    return this.csi1;
  }

  /**
   * Sets csi1.
   * @param csi1 The csi1 to be set.
   */
  public void setCsi1(double csi1) {
    this.csi1 = csi1;
  }

  /**
   * Returns csi2.
   * @return csi2
   */
  public double getCsi2() {
    return this.csi2;
  }

  /**
   * Sets csi2.
   * @param csi2 The csi2 to be set.
   */
  public void setCsi2(double csi2) {
    this.csi2 = csi2;
  }

  /**
   * Returns csi3.
   * @return csi3
   */
  public double getCsi3() {
    return this.csi3;
  }

  /**
   * Sets csi3.
   * @param csi3 The csi3 to be set.
   */
  public void setCsi3(double csi3) {
    this.csi3 = csi3;
  }

  /**
   * Returns id.
   * @return id
   */
  public int getId() {
    return this.id;
  }

  /**
   * Sets id.
   * @param id The id to be set.
   */
  public void setId(int id) {
    this.id = id;
  }

  /**
   * The default constructor.
   * 
   * @param csi1 The csi1 to be set.
   * @param csi2 The csi2 to be set.
   * @param csi3 The csi3 to be set.
   * @param id The id to be set.
   */
  public Csi3(double csi1, double csi2, double csi3, int id) {
    super();
    this.csi1 = csi1;
    this.csi2 = csi2;
    this.csi3 = csi3;
    this.id = id;
  }

  /**
   * A method that calculates the form function related do the first vertex of
   * the triangle at a point p.
   * 
   * @param p The point at which the form function will be calculated.
   * @return The value of the form function at p.
   */
  public static double formFunction1(Csi3 p) {
    double csi1 = p.getCsi1();
    return csi1;
  }

  /**
   * A method that calculates the form function related do the second vertex of
   * the triangle at a point p.
   * 
   * @param p the point at which the form function will be calculated
   * @return The value of the form function at p.
   */
  public static double formFunction2(Csi3 p) {
    double csi2 = p.getCsi2();
    return csi2;
  }

  /**
   * A method that calculates the form function related do the third vertex of
   * the triangle at a point p.
   * 
   * @param p the point at which the form function will be calculated
   * @return The value of the form function at p.
   */
  public static double formFunction3(Csi3 p) {
    double csi3 = p.getCsi3();
    return csi3;
  }

}
